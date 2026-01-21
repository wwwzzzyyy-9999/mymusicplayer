package com.musicplayer.app.data.repository

import com.musicplayer.app.data.local.dao.PlayQueueDao
import com.musicplayer.app.data.local.entity.PlayQueueItemEntity
import com.musicplayer.app.data.model.Music
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 播放队列仓库
 *
 * 提供播放队列相关的业务逻辑
 */
class PlayQueueRepository(
    private val playQueueDao: PlayQueueDao
) {
    /**
     * 获取播放队列
     *
     * @return 音乐列表 Flow
     */
    fun getQueue(): Flow<List<Music>> {
        return playQueueDao.getQueueWithMusic().map { entities ->
            entities.map { Music.fromEntity(it) }
        }
    }

    /**
     * 添加歌曲到队列末尾
     *
     * @param musicId 音乐 ID
     * @return 队列项 ID
     */
    suspend fun addToQueue(musicId: Long): Long {
        val maxPosition = playQueueDao.getMaxPosition()
        val item = PlayQueueItemEntity(
            musicId = musicId,
            position = maxPosition + 1
        )
        return playQueueDao.insert(item)
    }

    /**
     * 批量添加歌曲到队列
     *
     * @param musicIds 音乐 ID 列表
     * @return 队列项 ID 列表
     */
    suspend fun addAllToQueue(musicIds: List<Long>): List<Long> {
        val maxPosition = playQueueDao.getMaxPosition()
        val items = musicIds.mapIndexed { index, musicId ->
            PlayQueueItemEntity(
                musicId = musicId,
                position = maxPosition + 1 + index
            )
        }
        return playQueueDao.insertAll(items)
    }

    /**
     * 设置队列（替换当前队列）
     *
     * @param musicIds 音乐 ID 列表
     * @return 队列项 ID 列表
     */
    suspend fun setQueue(musicIds: List<Long>): List<Long> {
        playQueueDao.clearQueue()
        val items = musicIds.mapIndexed { index, musicId ->
            PlayQueueItemEntity(
                musicId = musicId,
                position = index
            )
        }
        return playQueueDao.insertAll(items)
    }

    /**
     * 从队列中移除歌曲
     *
     * @param musicId 音乐 ID
     */
    suspend fun removeFromQueue(musicId: Long) {
        playQueueDao.deleteByMusicId(musicId)
    }

    /**
     * 清空队列
     */
    suspend fun clearQueue() {
        playQueueDao.clearQueue()
    }

    /**
     * 获取队列长度
     *
     * @return 队列中的歌曲数量
     */
    suspend fun getQueueSize(): Int {
        return playQueueDao.getQueueSize()
    }

    /**
     * 获取指定位置的音乐
     *
     * @param position 位置
     * @return 音乐（可能为空）
     */
    suspend fun getMusicAtPosition(position: Int): Music? {
        return playQueueDao.getMusicAtPosition(position)?.let { Music.fromEntity(it) }
    }

    /**
     * 检查音乐是否在队列中
     *
     * @param musicId 音乐 ID
     * @return 是否在队列中
     */
    suspend fun isMusicInQueue(musicId: Long): Boolean {
        return playQueueDao.isMusicInQueue(musicId)
    }

    /**
     * 移动队列项位置（用于拖拽排序）
     *
     * @param fromPosition 原位置
     * @param toPosition 目标位置
     */
    suspend fun moveItem(fromPosition: Int, toPosition: Int) {
        // 简化实现：获取当前队列，重新设置位置
        // 实际生产环境可能需要更高效的实现
        val fromItem = playQueueDao.getItemAtPosition(fromPosition) ?: return
        val toItem = playQueueDao.getItemAtPosition(toPosition) ?: return

        playQueueDao.updatePosition(fromItem.id, toPosition)
        playQueueDao.updatePosition(toItem.id, fromPosition)
    }
}
