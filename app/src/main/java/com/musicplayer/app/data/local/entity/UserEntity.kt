package com.musicplayer.app.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 用户实体
 *
 * 存储本地注册用户的账号信息
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** 用户名（唯一） */
    val username: String,

    /** 密码哈希值（BCrypt 加密） */
    val passwordHash: String,

    /** 创建时间（时间戳） */
    val createdAt: Long = System.currentTimeMillis(),

    /** 最后登录时间（时间戳） */
    val lastLoginAt: Long? = null
)
