package com.musicplayer.app.data.repository

import com.musicplayer.app.data.local.dao.MusicDao
import com.musicplayer.app.data.local.entity.MusicEntity
import com.musicplayer.app.data.model.Music
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * 音乐排序方式
 */
enum class MusicSortOrder {
    /** 按导入时间（最新优先） */
    IMPORT_TIME,
    /** 按标题字母顺序 */
    TITLE,
    /** 按歌手字母顺序 */
    ARTIST,
    /** 按最近播放 */
    RECENT_PLAYED
}

/**
 * 音乐仓库
 *
 * 提供音乐相关的业务逻辑，包括增删改查和排序
 */
class MusicRepository(
    private val musicDao: MusicDao
) {
    /**
     * 获取所有音乐
     *
     * @param sortOrder 排序方式
     * @return 音乐列表 Flow
     */
    fun getAllMusic(sortOrder: MusicSortOrder = MusicSortOrder.IMPORT_TIME): Flow<List<Music>> {
        val entityFlow = when (sortOrder) {
            MusicSortOrder.IMPORT_TIME -> musicDao.getAllMusic()
            MusicSortOrder.TITLE -> musicDao.getAllMusicByTitle()
            MusicSortOrder.ARTIST -> musicDao.getAllMusicByArtist()
            MusicSortOrder.RECENT_PLAYED -> musicDao.getAllMusicByRecentPlayed()
        }
        return entityFlow.map { entities ->
            entities.map { Music.fromEntity(it) }
        }
    }

    /**
     * 搜索音乐
     *
     * @param query 搜索关键词
     * @return 音乐列表 Flow
     */
    fun searchMusic(query: String): Flow<List<Music>> {
        return musicDao.search(query).map { entities ->
            entities.map { Music.fromEntity(it) }
        }
    }

    /**
     * 根据 ID 获取音乐
     *
     * @param id 音乐 ID
     * @return 音乐（可能为空）
     */
    suspend fun getMusicById(id: Long): Music? {
        return musicDao.findById(id)?.let { Music.fromEntity(it) }
    }

    /**
     * 导入音乐
     *
     * @param musicList 音乐列表
     * @return 成功导入的音乐 ID 列表
     */
    suspend fun importMusic(musicList: List<MusicEntity>): List<Long> {
        return musicDao.insertAll(musicList)
    }

    /**
     * 导入单首音乐
     *
     * @param music 音乐实体
     * @return 音乐 ID
     */
    suspend fun importSingleMusic(music: MusicEntity): Long {
        return musicDao.insert(music)
    }

    /**
     * 删除音乐
     *
     * @param id 音乐 ID
     */
    suspend fun deleteMusic(id: Long) {
        musicDao.deleteById(id)
    }

    /**
     * 增加播放次数
     *
     * @param id 音乐 ID
     */
    suspend fun incrementPlayCount(id: Long) {
        musicDao.incrementPlayCount(id)
    }

    /**
     * 获取音乐总数
     *
     * @return 音乐数量
     */
    suspend fun getMusicCount(): Int {
        return musicDao.getMusicCount()
    }

    /**
     * 检查文件是否已导入
     *
     * @param filePath 文件路径
     * @return 是否已导入
     */
    suspend fun isFileImported(filePath: String): Boolean {
        return musicDao.isFilePathExists(filePath)
    }
}
