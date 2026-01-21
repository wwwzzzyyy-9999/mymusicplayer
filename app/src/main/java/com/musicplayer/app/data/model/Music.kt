package com.musicplayer.app.data.model

import com.musicplayer.app.data.local.entity.MusicEntity

/**
 * 音乐业务模型
 *
 * 用于 UI 层展示的音乐数据模型
 */
data class Music(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String?,
    val duration: Long,
    val filePath: String,
    val coverPath: String?,
    val fileSize: Long,
    val importedAt: Long,
    val lastPlayedAt: Long?,
    val playCount: Int
) {
    companion object {
        /**
         * 从 Entity 转换为业务模型
         */
        fun fromEntity(entity: MusicEntity): Music = Music(
            id = entity.id,
            title = entity.title,
            artist = entity.artist,
            album = entity.album,
            duration = entity.duration,
            filePath = entity.filePath,
            coverPath = entity.coverPath,
            fileSize = entity.fileSize,
            importedAt = entity.importedAt,
            lastPlayedAt = entity.lastPlayedAt,
            playCount = entity.playCount
        )
    }

    /**
     * 转换为 Entity
     */
    fun toEntity(): MusicEntity = MusicEntity(
        id = id,
        title = title,
        artist = artist,
        album = album,
        duration = duration,
        filePath = filePath,
        coverPath = coverPath,
        fileSize = fileSize,
        importedAt = importedAt,
        lastPlayedAt = lastPlayedAt,
        playCount = playCount
    )
}
