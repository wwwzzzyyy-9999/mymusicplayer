package com.musicplayer.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.musicplayer.app.data.local.entity.MusicEntity
import com.musicplayer.app.data.local.entity.PlayQueueItemEntity
import kotlinx.coroutines.flow.Flow

/**
 * 播放队列数据访问对象
 *
 * 提供播放队列表的 CRUD 操作
 */
@Dao
interface PlayQueueDao {

    /**
     * 添加歌曲到队列
     *
     * @param item 播放队列项
     * @return 插入后的 ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(item: PlayQueueItemEntity): Long

    /**
     * 批量添加歌曲到队列
     *
     * @param items 播放队列项列表
     * @return 插入后的 ID 列表
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<PlayQueueItemEntity>): List<Long>

    /**
     * 从队列中删除指定项
     *
     * @param id 队列项 ID
     */
    @Query("DELETE FROM play_queue WHERE id = :id")
    suspend fun deleteById(id: Long)

    /**
     * 从队列中删除指定音乐
     *
     * @param musicId 音乐 ID
     */
    @Query("DELETE FROM play_queue WHERE musicId = :musicId")
    suspend fun deleteByMusicId(musicId: Long)

    /**
     * 清空播放队列
     */
    @Query("DELETE FROM play_queue")
    suspend fun clearQueue()

    /**
     * 获取播放队列（按位置排序）
     *
     * @return 队列项列表 Flow
     */
    @Query("SELECT * FROM play_queue ORDER BY position ASC")
    fun getQueue(): Flow<List<PlayQueueItemEntity>>

    /**
     * 获取播放队列中的音乐列表（按位置排序）
     *
     * @return 音乐列表 Flow
     */
    @Query("""
        SELECT m.* FROM music m
        INNER JOIN play_queue q ON m.id = q.musicId
        ORDER BY q.position ASC
    """)
    fun getQueueWithMusic(): Flow<List<MusicEntity>>

    /**
     * 获取队列长度
     *
     * @return 队列中的歌曲数量
     */
    @Query("SELECT COUNT(*) FROM play_queue")
    suspend fun getQueueSize(): Int

    /**
     * 获取队列中的最大位置
     *
     * @return 最大位置（如果队列为空则返回 -1）
     */
    @Query("SELECT COALESCE(MAX(position), -1) FROM play_queue")
    suspend fun getMaxPosition(): Int

    /**
     * 更新队列项的位置
     *
     * @param id 队列项 ID
     * @param newPosition 新位置
     */
    @Query("UPDATE play_queue SET position = :newPosition WHERE id = :id")
    suspend fun updatePosition(id: Long, newPosition: Int)

    /**
     * 检查音乐是否在队列中
     *
     * @param musicId 音乐 ID
     * @return 是否存在
     */
    @Query("SELECT EXISTS(SELECT 1 FROM play_queue WHERE musicId = :musicId)")
    suspend fun isMusicInQueue(musicId: Long): Boolean

    /**
     * 获取指定位置的队列项
     *
     * @param position 位置
     * @return 队列项（可能为空）
     */
    @Query("SELECT * FROM play_queue WHERE position = :position LIMIT 1")
    suspend fun getItemAtPosition(position: Int): PlayQueueItemEntity?

    /**
     * 获取指定位置的音乐
     *
     * @param position 位置
     * @return 音乐实体（可能为空）
     */
    @Query("""
        SELECT m.* FROM music m
        INNER JOIN play_queue q ON m.id = q.musicId
        WHERE q.position = :position
        LIMIT 1
    """)
    suspend fun getMusicAtPosition(position: Int): MusicEntity?
}
