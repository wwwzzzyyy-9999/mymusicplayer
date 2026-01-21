package com.musicplayer.app.data.repository

import at.favre.lib.crypto.bcrypt.BCrypt
import com.musicplayer.app.data.local.dao.UserDao
import com.musicplayer.app.data.local.entity.UserEntity
import com.musicplayer.app.data.model.User

/**
 * 用户仓库
 *
 * 提供用户相关的业务逻辑，包括注册、登录、密码验证等
 */
class UserRepository(
    private val userDao: UserDao
) {
    /**
     * 注册新用户
     *
     * @param username 用户名
     * @param password 明文密码
     * @return 注册结果（成功返回用户，失败返回错误信息）
     */
    suspend fun register(username: String, password: String): Result<User> {
        // 检查用户名是否已存在
        if (userDao.isUsernameExists(username)) {
            return Result.failure(Exception("用户名已存在"))
        }

        // 密码加密
        val passwordHash = BCrypt.withDefaults().hashToString(12, password.toCharArray())

        // 创建用户实体
        val userEntity = UserEntity(
            username = username,
            passwordHash = passwordHash
        )

        return try {
            val userId = userDao.insert(userEntity)
            val user = userDao.findById(userId)
            if (user != null) {
                Result.success(User.fromEntity(user))
            } else {
                Result.failure(Exception("注册失败"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * 用户登录
     *
     * @param username 用户名
     * @param password 明文密码
     * @return 登录结果（成功返回用户，失败返回错误信息）
     */
    suspend fun login(username: String, password: String): Result<User> {
        val userEntity = userDao.findByUsername(username)
            ?: return Result.failure(Exception("用户名或密码错误"))

        // 验证密码
        val result = BCrypt.verifyer().verify(password.toCharArray(), userEntity.passwordHash)
        if (!result.verified) {
            return Result.failure(Exception("用户名或密码错误"))
        }

        // 更新最后登录时间
        val currentTime = System.currentTimeMillis()
        userDao.updateLastLoginTime(userEntity.id, currentTime)

        // 返回更新后的用户信息
        val updatedUser = userEntity.copy(lastLoginAt = currentTime)
        return Result.success(User.fromEntity(updatedUser))
    }

    /**
     * 根据 ID 获取用户
     *
     * @param userId 用户 ID
     * @return 用户（可能为空）
     */
    suspend fun getUserById(userId: Long): User? {
        return userDao.findById(userId)?.let { User.fromEntity(it) }
    }

    /**
     * 检查用户名是否可用
     *
     * @param username 用户名
     * @return 是否可用
     */
    suspend fun isUsernameAvailable(username: String): Boolean {
        return !userDao.isUsernameExists(username)
    }
}
