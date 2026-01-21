package com.musicplayer.app.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.musicplayer.app.data.local.dao.MusicDao
import com.musicplayer.app.data.local.dao.PlayQueueDao
import com.musicplayer.app.data.local.dao.UserDao
import com.musicplayer.app.data.local.entity.MusicEntity
import com.musicplayer.app.data.local.entity.PlayQueueItemEntity
import com.musicplayer.app.data.local.entity.UserEntity

/**
 * 音乐播放器数据库
 *
 * Room 数据库配置，包含用户、音乐、播放队列三张表
 */
@Database(
    entities = [
        UserEntity::class,
        MusicEntity::class,
        PlayQueueItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class MusicPlayerDatabase : RoomDatabase() {

    /** 用户 DAO */
    abstract fun userDao(): UserDao

    /** 音乐 DAO */
    abstract fun musicDao(): MusicDao

    /** 播放队列 DAO */
    abstract fun playQueueDao(): PlayQueueDao

    companion object {
        private const val DATABASE_NAME = "music_player.db"

        @Volatile
        private var INSTANCE: MusicPlayerDatabase? = null

        /**
         * 获取数据库单例
         *
         * @param context 应用上下文
         * @return 数据库实例
         */
        fun getInstance(context: Context): MusicPlayerDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        private fun buildDatabase(context: Context): MusicPlayerDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                MusicPlayerDatabase::class.java,
                DATABASE_NAME
            )
                .build()
        }
    }
}
