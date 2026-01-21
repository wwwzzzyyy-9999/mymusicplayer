package com.musicplayer.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.musicplayer.app.data.local.entity.MusicEntity
import kotlinx.coroutines.flow.Flow

/**
 * 音乐数据访问对象
 *
 * 提供音乐表的 CRUD 操作
 */
@Dao
interface MusicDao {

    /**
     * 插入单首音乐
     *
     * @param music 音乐实体
     * @return 插入后的音乐 ID
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(music: MusicEntity): Long

    /**
     * 批量插入音乐
     *
     * @param musicList 音乐实体列表
     * @return 插入后的音乐 ID 列表
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(musicList: List<MusicEntity>): List<Long>

    /**
     * 更新音乐信息
     *
     * @param music 音乐实体
     */
    @Update
    suspend fun update(music: MusicEntity)

    /**
     * 删除音乐
     *
     * @param music 音乐实体
     */
    @Delete
    suspend fun delete(music: MusicEntity)

    /**
     * 根据 ID 删除音乐
     *
     * @param id 音乐 ID
     */
    @Query("DELETE FROM music WHERE id = :id")
    suspend fun deleteById(id: Long)

    /**
     * 获取所有音乐（按导入时间降序）
     *
     * @return 音乐列表 Flow
     */
    @Query("SELECT * FROM music ORDER BY importedAt DESC")
    fun getAllMusic(): Flow<List<MusicEntity>>

    /**
     * 获取所有音乐（按标题升序）
     *
     * @return 音乐列表 Flow
     */
    @Query("SELECT * FROM music ORDER BY title ASC")
    fun getAllMusicByTitle(): Flow<List<MusicEntity>>

    /**
     * 获取所有音乐（按歌手升序）
     *
     * @return 音乐列表 Flow
     */
    @Query("SELECT * FROM music ORDER BY artist ASC")
    fun getAllMusicByArtist(): Flow<List<MusicEntity>>

    /**
     * 获取所有音乐（按最近播放降序）
     *
     * @return 音乐列表 Flow
     */
    @Query("SELECT * FROM music ORDER BY lastPlayedAt DESC NULLS LAST")
    fun getAllMusicByRecentPlayed(): Flow<List<MusicEntity>>

    /**
     * 根据 ID 查询音乐
     *
     * @param id 音乐 ID
     * @return 音乐实体（可能为空）
     */
    @Query("SELECT * FROM music WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): MusicEntity?

    /**
     * 根据文件路径查询音乐
     *
     * @param filePath 文件路径
     * @return 音乐实体（可能为空）
     */
    @Query("SELECT * FROM music WHERE filePath = :filePath LIMIT 1")
    suspend fun findByFilePath(filePath: String): MusicEntity?

    /**
     * 搜索音乐（按标题或歌手）
     *
     * @param query 搜索关键词
     * @return 音乐列表 Flow
     */
    @Query("SELECT * FROM music WHERE title LIKE '%' || :query || '%' OR artist LIKE '%' || :query || '%' ORDER BY title ASC")
    fun search(query: String): Flow<List<MusicEntity>>

    /**
     * 更新播放信息
     *
     * @param id 音乐 ID
     * @param lastPlayedAt 最后播放时间
     * @param playCount 播放次数
     */
    @Query("UPDATE music SET lastPlayedAt = :lastPlayedAt, playCount = :playCount WHERE id = :id")
    suspend fun updatePlayInfo(id: Long, lastPlayedAt: Long, playCount: Int)

    /**
     * 增加播放次数
     *
     * @param id 音乐 ID
     */
    @Query("UPDATE music SET playCount = playCount + 1, lastPlayedAt = :timestamp WHERE id = :id")
    suspend fun incrementPlayCount(id: Long, timestamp: Long = System.currentTimeMillis())

    /**
     * 获取音乐总数
     *
     * @return 音乐数量
     */
    @Query("SELECT COUNT(*) FROM music")
    suspend fun getMusicCount(): Int

    /**
     * 检查文件路径是否已存在
     *
     * @param filePath 文件路径
     * @return 是否存在
     */
    @Query("SELECT EXISTS(SELECT 1 FROM music WHERE filePath = :filePath)")
    suspend fun isFilePathExists(filePath: String): Boolean
}
