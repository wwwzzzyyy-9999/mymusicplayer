package com.musicplayer.app.utils

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * 音乐封面工具
 */
object CoverUtils {

    /**
     * 获取专辑封面 URI
     *
     * @param albumId 专辑 ID
     * @return 封面 URI
     */
    fun getAlbumArtUri(albumId: Long): Uri {
        return ContentUris.withAppendedId(
            Uri.parse("content://media/external/audio/albumart"),
            albumId
        )
    }

    /**
     * 从 ContentResolver 获取专辑封面 Bitmap
     *
     * @param context 上下文
     * @param albumId 专辑 ID
     * @return Bitmap（可能为空）
     */
    suspend fun getAlbumArtBitmap(context: Context, albumId: Long): Bitmap? = withContext(Dispatchers.IO) {
        try {
            val uri = getAlbumArtUri(albumId)
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * 从音频文件提取嵌入的封面 Bitmap
     *
     * @param filePath 文件路径
     * @return Bitmap（可能为空）
     */
    suspend fun getEmbeddedCoverBitmap(filePath: String): Bitmap? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(filePath)
            val coverBytes = retriever.embeddedPicture
            if (coverBytes != null) {
                BitmapFactory.decodeByteArray(coverBytes, 0, coverBytes.size)
            } else {
                null
            }
        } catch (e: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    /**
     * 从音频文件提取嵌入的封面字节数组
     *
     * @param filePath 文件路径
     * @return 封面字节数组（可能为空）
     */
    suspend fun getEmbeddedCoverBytes(filePath: String): ByteArray? = withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(filePath)
            retriever.embeddedPicture
        } catch (e: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    /**
     * 优先从专辑封面获取，失败则从嵌入封面获取
     *
     * @param context 上下文
     * @param albumId 专辑 ID
     * @param filePath 文件路径
     * @return Bitmap（可能为空）
     */
    suspend fun getCoverBitmap(context: Context, albumId: Long?, filePath: String): Bitmap? {
        // 优先尝试专辑封面
        if (albumId != null && albumId > 0) {
            val albumArt = getAlbumArtBitmap(context, albumId)
            if (albumArt != null) return albumArt
        }

        // 尝试嵌入封面
        return getEmbeddedCoverBitmap(filePath)
    }

    /**
     * 获取封面 URI 或默认值
     *
     * @param coverPath 封面路径（可能为空）
     * @return URI 字符串
     */
    fun getCoverUriOrDefault(coverPath: String?): String? {
        return coverPath
    }
}
