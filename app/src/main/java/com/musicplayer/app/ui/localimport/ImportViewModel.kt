package com.musicplayer.app.ui.localimport

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.app.data.local.entity.MusicEntity
import com.musicplayer.app.data.repository.MusicRepository
import com.musicplayer.app.utils.MusicScanner
import com.musicplayer.app.utils.TimeUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 扫描到的音乐文件信息
 */
data class ScannedFile(
    val entity: MusicEntity,
    val fileName: String,
    val fileExtension: String,
    val fileSizeText: String,
    val filePath: String,
    val isSelected: Boolean = true,
    val isImported: Boolean = false
)

/**
 * 导入页 UI 状态
 */
data class ImportUiState(
    val scannedFiles: List<ScannedFile> = emptyList(),
    val isScanning: Boolean = false,
    val isImporting: Boolean = false,
    val scanError: String? = null,
    val importSuccess: Boolean = false,
    val importedCount: Int = 0
) {
    /** 已选择的文件数量 */
    val selectedCount: Int
        get() = scannedFiles.count { it.isSelected && !it.isImported }

    /** 已选择的文件总大小 */
    val selectedSize: Long
        get() = scannedFiles.filter { it.isSelected && !it.isImported }
            .sumOf { it.entity.fileSize }

    /** 已选择的文件总大小文本 */
    val selectedSizeText: String
        get() = TimeUtils.formatFileSize(selectedSize)

    /** 是否全选 */
    val isAllSelected: Boolean
        get() = scannedFiles.isNotEmpty() &&
                scannedFiles.filter { !it.isImported }.all { it.isSelected }

    /** 是否有可选择的文件 */
    val hasSelectableFiles: Boolean
        get() = scannedFiles.any { !it.isImported }

    /** 是否可以导入 */
    val canImport: Boolean
        get() = selectedCount > 0 && !isImporting
}

/**
 * 导入页 ViewModel
 *
 * 管理音乐扫描和导入逻辑
 */
class ImportViewModel(
    private val context: Context,
    private val musicRepository: MusicRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    /**
     * 扫描本地音乐
     */
    fun scanLocalMusic() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true, scanError = null) }

            try {
                val musicEntities = MusicScanner.scanLocalMusic(context)
                val scannedFiles = musicEntities.map { entity ->
                    val isImported = musicRepository.isFileImported(entity.filePath)
                    val fileName = entity.filePath.substringAfterLast("/")
                    val fileExtension = fileName.substringAfterLast(".").uppercase()
                    val parentPath = entity.filePath.substringBeforeLast("/")
                        .substringAfter("/storage/emulated/0")
                        .ifEmpty { "/" }

                    ScannedFile(
                        entity = entity,
                        fileName = fileName,
                        fileExtension = fileExtension,
                        fileSizeText = TimeUtils.formatFileSize(entity.fileSize),
                        filePath = parentPath,
                        isSelected = !isImported,
                        isImported = isImported
                    )
                }

                _uiState.update {
                    it.copy(
                        scannedFiles = scannedFiles,
                        isScanning = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        scanError = e.message ?: "扫描失败"
                    )
                }
            }
        }
    }

    /**
     * 切换文件选中状态
     */
    fun toggleFileSelection(index: Int) {
        _uiState.update { state ->
            val files = state.scannedFiles.toMutableList()
            if (index in files.indices && !files[index].isImported) {
                files[index] = files[index].copy(isSelected = !files[index].isSelected)
            }
            state.copy(scannedFiles = files)
        }
    }

    /**
     * 全选/取消全选
     */
    fun toggleSelectAll() {
        _uiState.update { state ->
            val shouldSelectAll = !state.isAllSelected
            val files = state.scannedFiles.map { file ->
                if (file.isImported) file else file.copy(isSelected = shouldSelectAll)
            }
            state.copy(scannedFiles = files)
        }
    }

    /**
     * 导入选中的文件
     */
    fun importSelectedFiles() {
        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true) }

            try {
                val selectedEntities = _uiState.value.scannedFiles
                    .filter { it.isSelected && !it.isImported }
                    .map { it.entity }

                if (selectedEntities.isNotEmpty()) {
                    musicRepository.importMusic(selectedEntities)

                    // 更新状态，标记已导入的文件
                    _uiState.update { state ->
                        val files = state.scannedFiles.map { file ->
                            if (file.isSelected && !file.isImported) {
                                file.copy(isSelected = false, isImported = true)
                            } else {
                                file
                            }
                        }
                        state.copy(
                            scannedFiles = files,
                            isImporting = false,
                            importSuccess = true,
                            importedCount = selectedEntities.size
                        )
                    }
                } else {
                    _uiState.update { it.copy(isImporting = false) }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isImporting = false,
                        scanError = e.message ?: "导入失败"
                    )
                }
            }
        }
    }

    /**
     * 重置导入成功状态
     */
    fun resetImportSuccess() {
        _uiState.update { it.copy(importSuccess = false, importedCount = 0) }
    }

    /**
     * 清除错误
     */
    fun clearError() {
        _uiState.update { it.copy(scanError = null) }
    }

    /**
     * 手动添加文件
     *
     * @param uris 用户选择的文件 URI 列表
     */
    fun addManuallySelectedFiles(uris: List<Uri>) {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }

            try {
                val newFiles = mutableListOf<ScannedFile>()
                val existingPaths = _uiState.value.scannedFiles.map { it.entity.filePath }.toSet()

                for (uri in uris) {
                    // 从 URI 获取文件路径
                    val filePath = getFilePathFromUri(uri) ?: continue

                    // 跳过已存在的文件
                    if (filePath in existingPaths) continue

                    // 获取音乐信息
                    val entity = MusicScanner.getMusicFromFile(context, filePath) ?: continue

                    val isImported = musicRepository.isFileImported(filePath)
                    val fileName = filePath.substringAfterLast("/")
                    val fileExtension = fileName.substringAfterLast(".").uppercase()
                    val parentPath = filePath.substringBeforeLast("/")
                        .substringAfter("/storage/emulated/0")
                        .ifEmpty { "/" }

                    newFiles.add(
                        ScannedFile(
                            entity = entity,
                            fileName = fileName,
                            fileExtension = fileExtension,
                            fileSizeText = TimeUtils.formatFileSize(entity.fileSize),
                            filePath = parentPath,
                            isSelected = !isImported,
                            isImported = isImported
                        )
                    )
                }

                _uiState.update { state ->
                    state.copy(
                        scannedFiles = state.scannedFiles + newFiles,
                        isScanning = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        scanError = e.message ?: "添加文件失败"
                    )
                }
            }
        }
    }

    /**
     * 从 URI 获取文件路径
     */
    private fun getFilePathFromUri(uri: Uri): String? {
        return try {
            // 对于 SAF（Storage Access Framework）URI，使用 ContentResolver 获取路径
            val cursor = context.contentResolver.query(uri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val columnIndex = it.getColumnIndex("_data")
                    if (columnIndex != -1) {
                        return it.getString(columnIndex)
                    }
                }
            }

            // 如果无法通过 _data 列获取，尝试直接获取路径
            uri.path?.let { path ->
                if (path.startsWith("/document/")) {
                    // 处理 document 类型的 URI
                    val documentPath = path.substringAfter("/document/")
                    if (documentPath.startsWith("primary:")) {
                        "/storage/emulated/0/${documentPath.substringAfter("primary:")}"
                    } else {
                        null
                    }
                } else {
                    path
                }
            }
        } catch (e: Exception) {
            null
        }
    }
}
