package com.musicplayer.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 音乐实体
 *
 * 存储本地导入的 MP3 音乐文件信息
 */
@Entity(tableName = "music")
data class MusicEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 歌曲标题 */
    val title: String,

    /** 歌手/艺术家 */
    val artist: String,

    /** 专辑名称 */
    val album: String? = null,

    /** 时长（毫秒） */
    val duration: Long,

    /** 文件路径 */
    val filePath: String,

    /** 封面图片路径（可为空） */
    val coverPath: String? = null,

    /** 文件大小（字节） */
    val fileSize: Long,

    /** 导入时间（时间戳） */
    val importedAt: Long = System.currentTimeMillis(),

    /** 最后播放时间（时间戳） */
    val lastPlayedAt: Long? = null,

    /** 播放次数 */
    val playCount: Int = 0
)
