package com.musicplayer.app.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 播放队列项实体
 *
 * 存储当前播放队列中的歌曲及其顺序
 */
@Entity(
    tableName = "play_queue",
    foreignKeys = [
        ForeignKey(
            entity = MusicEntity::class,
            parentColumns = ["id"],
            childColumns = ["musicId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["musicId"])]
)
data class PlayQueueItemEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 关联的音乐 ID */
    val musicId: Long,

    /** 在队列中的位置（用于排序） */
    val position: Int,

    /** 添加到队列的时间（时间戳） */
    val addedAt: Long = System.currentTimeMillis()
)
