package com.musicplayer.app.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.musicplayer.app.data.local.entity.UserEntity
import kotlinx.coroutines.flow.Flow

/**
 * 用户数据访问对象
 *
 * 提供用户表的 CRUD 操作
 */
@Dao
interface UserDao {

    /**
     * 插入新用户
     *
     * @param user 用户实体
     * @return 插入后的用户 ID
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    /**
     * 更新用户信息
     *
     * @param user 用户实体
     */
    @Update
    suspend fun update(user: UserEntity)

    /**
     * 根据用户名查询用户
     *
     * @param username 用户名
     * @return 用户实体（可能为空）
     */
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): UserEntity?

    /**
     * 根据 ID 查询用户
     *
     * @param id 用户 ID
     * @return 用户实体（可能为空）
     */
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): UserEntity?

    /**
     * 更新用户最后登录时间
     *
     * @param userId 用户 ID
     * @param timestamp 登录时间戳
     */
    @Query("UPDATE users SET lastLoginAt = :timestamp WHERE id = :userId")
    suspend fun updateLastLoginTime(userId: Long, timestamp: Long)

    /**
     * 检查用户名是否已存在
     *
     * @param username 用户名
     * @return 是否存在
     */
    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE username = :username)")
    suspend fun isUsernameExists(username: String): Boolean

    /**
     * 获取用户总数
     *
     * @return 用户数量
     */
    @Query("SELECT COUNT(*) FROM users")
    suspend fun getUserCount(): Int
}
