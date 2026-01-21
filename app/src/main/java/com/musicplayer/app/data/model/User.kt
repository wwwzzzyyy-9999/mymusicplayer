package com.musicplayer.app.data.model

import com.musicplayer.app.data.local.entity.UserEntity

/**
 * 用户业务模型
 *
 * 用于 UI 层展示的用户数据模型（不包含密码）
 */
data class User(
    val id: Long,
    val username: String,
    val createdAt: Long,
    val lastLoginAt: Long?
) {
    companion object {
        /**
         * 从 Entity 转换为业务模型
         */
        fun fromEntity(entity: UserEntity): User = User(
            id = entity.id,
            username = entity.username,
            createdAt = entity.createdAt,
            lastLoginAt = entity.lastLoginAt
        )
    }
}
