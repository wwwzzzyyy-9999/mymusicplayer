package com.musicplayer.app.utils

import android.content.ContentUris
import android.content.Context
import android.database.Cursor
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.musicplayer.app.data.local.entity.MusicEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.MessageDigest

/**
 * 音乐文件扫描工具
 */
object MusicScanner {

    /**
     * 扫描设备上的所有 MP3 文件
     *
     * @param context 上下文
     * @return 音乐实体列表
     */
    suspend fun scanLocalMusic(context: Context): List<MusicEntity> = withContext(Dispatchers.IO) {
        val musicList = mutableListOf<MusicEntity>()

        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.SIZE,
            MediaStore.Audio.Media.ALBUM_ID
        )

        // 只查询 MP3 文件，时长大于 30 秒
        val selection = "${MediaStore.Audio.Media.MIME_TYPE} = ? AND ${MediaStore.Audio.Media.DURATION} > ?"
        val selectionArgs = arrayOf("audio/mpeg", "30000")
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            selectionArgs,
            sortOrder
        )?.use { cursor ->
            val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val albumColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
            val durationColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
            val dataColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
            val sizeColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE)
            val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idColumn)
                val title = cursor.getString(titleColumn) ?: "未知歌曲"
                val artist = cursor.getString(artistColumn) ?: "未知歌手"
                val album = cursor.getString(albumColumn)
                val duration = cursor.getLong(durationColumn)
                val filePath = cursor.getString(dataColumn) ?: continue
                val fileSize = cursor.getLong(sizeColumn)
                val albumId = cursor.getLong(albumIdColumn)

                val embeddedCoverPath = extractEmbeddedCover(filePath)
                    ?.let { saveEmbeddedCover(context, it) }
                val coverPath = embeddedCoverPath ?: getAlbumArtUri(albumId)?.toString()

                musicList.add(
                    MusicEntity(
                        title = title,
                        artist = artist,
                        album = album,
                        duration = duration,
                        filePath = filePath,
                        coverPath = coverPath,
                        fileSize = fileSize
                    )
                )
            }
        }

        musicList
    }

    /**
     * 从文件路径获取音乐信息
     *
     * @param context 上下文
     * @param filePath 文件路径
     * @return 音乐实体（可能为空）
     */
    suspend fun getMusicFromFile(context: Context, filePath: String): MusicEntity? = withContext(Dispatchers.IO) {
        val file = File(filePath)
        if (!file.exists() || !file.isFile) return@withContext null

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(filePath)

            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?: file.nameWithoutExtension
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?: "未知歌手"
            val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM)
            val durationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
            val duration = durationStr?.toLongOrNull() ?: 0L

            val embeddedCoverPath = saveEmbeddedCover(context, retriever.embeddedPicture)
            val albumCoverPath = if (embeddedCoverPath == null) {
                getAlbumIdByFilePath(context, filePath)?.let { getAlbumArtUri(it)?.toString() }
            } else {
                null
            }

            MusicEntity(
                title = title,
                artist = artist,
                album = album,
                duration = duration,
                filePath = filePath,
                coverPath = embeddedCoverPath ?: albumCoverPath,
                fileSize = file.length()
            )
        } catch (e: Exception) {
            null
        } finally {
            retriever.release()
        }
    }

    /**
     * 获取专辑封面 URI
     *
     * @param albumId 专辑 ID
     * @return 封面 URI
     */
    private fun getAlbumArtUri(albumId: Long): Uri? {
        return try {
            ContentUris.withAppendedId(
                Uri.parse("content://media/external/audio/albumart"),
                albumId
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun getAlbumIdByFilePath(context: Context, filePath: String): Long? {
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Audio.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(MediaStore.Audio.Media.ALBUM_ID)
        val selection = "${MediaStore.Audio.Media.DATA} = ?"
        val selectionArgs = arrayOf(filePath)

        return try {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                selectionArgs,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val albumIdColumn = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                    cursor.getLong(albumIdColumn).takeIf { it > 0 }
                } else {
                    null
                }
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun saveEmbeddedCover(context: Context, coverBytes: ByteArray?): String? {
        if (coverBytes == null || coverBytes.isEmpty()) return null

        return try {
            val coverDir = File(context.filesDir, "covers")
            if (!coverDir.exists() && !coverDir.mkdirs()) return null

            val hash = sha256(coverBytes)
            val coverFile = File(coverDir, "cover_$hash")
            if (!coverFile.exists()) {
                coverFile.writeBytes(coverBytes)
            }
            Uri.fromFile(coverFile).toString()
        } catch (e: Exception) {
            null
        }
    }

    private fun sha256(bytes: ByteArray): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(bytes)
        return digest.joinToString("") { "%02x".format(it) }
    }

    /**
     * 从音频文件提取嵌入的封面图片
     *
     * @param filePath 文件路径
     * @return 封面图片字节数组（可能为空）
     */
    suspend fun extractEmbeddedCover(filePath: String): ByteArray? = withContext(Dispatchers.IO) {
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
     * 验证文件是否为有效的 MP3 文件
     *
     * @param filePath 文件路径
     * @return 是否有效
     */
    fun isValidMp3File(filePath: String): Boolean {
        val file = File(filePath)
        if (!file.exists() || !file.isFile) return false

        // 检查文件扩展名
        if (!file.extension.equals("mp3", ignoreCase = true)) return false

        // 检查文件头（ID3 或 MP3 帧同步字）
        return try {
            file.inputStream().use { input ->
                val header = ByteArray(3)
                input.read(header)
                // ID3v2 标签头
                (header[0] == 'I'.code.toByte() && header[1] == 'D'.code.toByte() && header[2] == '3'.code.toByte()) ||
                // MP3 帧同步字 (0xFF 0xFB/0xFA/0xF3/0xF2)
                (header[0] == 0xFF.toByte() && (header[1].toInt() and 0xE0) == 0xE0)
            }
        } catch (e: Exception) {
            false
        }
    }
}
