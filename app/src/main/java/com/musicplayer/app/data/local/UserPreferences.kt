package com.musicplayer.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.musicplayer.app.data.model.PlayMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * DataStore 扩展属性
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "music_player_prefs")

/**
 * 用户偏好存储管理器
 *
 * 使用 DataStore 存储用户登录状态和播放器设置
 */
class UserPreferences(private val context: Context) {

    companion object {
        // 登录状态相关
        private val KEY_IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        private val KEY_LOGGED_IN_USER_ID = longPreferencesKey("logged_in_user_id")
        private val KEY_LOGGED_IN_USERNAME = stringPreferencesKey("logged_in_username")

        // 播放器设置相关
        private val KEY_PLAY_MODE = intPreferencesKey("play_mode")
        private val KEY_LAST_PLAYED_MUSIC_ID = longPreferencesKey("last_played_music_id")
        private val KEY_LAST_PLAYED_POSITION = longPreferencesKey("last_played_position")
    }

    private val dataStore = context.dataStore

    // ==================== 登录状态 ====================

    /**
     * 是否已登录
     */
    val isLoggedIn: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[KEY_IS_LOGGED_IN] ?: false
    }

    /**
     * 当前登录用户 ID
     */
    val loggedInUserId: Flow<Long?> = dataStore.data.map { prefs ->
        prefs[KEY_LOGGED_IN_USER_ID]
    }

    /**
     * 当前登录用户名
     */
    val loggedInUsername: Flow<String?> = dataStore.data.map { prefs ->
        prefs[KEY_LOGGED_IN_USERNAME]
    }

    /**
     * 保存登录状态
     *
     * @param userId 用户 ID
     * @param username 用户名
     */
    suspend fun saveLoginState(userId: Long, username: String) {
        dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = true
            prefs[KEY_LOGGED_IN_USER_ID] = userId
            prefs[KEY_LOGGED_IN_USERNAME] = username
        }
    }

    /**
     * 清除登录状态（退出登录）
     */
    suspend fun clearLoginState() {
        dataStore.edit { prefs ->
            prefs[KEY_IS_LOGGED_IN] = false
            prefs.remove(KEY_LOGGED_IN_USER_ID)
            prefs.remove(KEY_LOGGED_IN_USERNAME)
        }
    }

    // ==================== 播放器设置 ====================

    /**
     * 播放模式
     */
    val playMode: Flow<PlayMode> = dataStore.data.map { prefs ->
        val ordinal = prefs[KEY_PLAY_MODE] ?: PlayMode.SEQUENTIAL.ordinal
        PlayMode.entries.getOrElse(ordinal) { PlayMode.SEQUENTIAL }
    }

    /**
     * 保存播放模式
     *
     * @param mode 播放模式
     */
    suspend fun savePlayMode(mode: PlayMode) {
        dataStore.edit { prefs ->
            prefs[KEY_PLAY_MODE] = mode.ordinal
        }
    }

    /**
     * 最后播放的音乐 ID
     */
    val lastPlayedMusicId: Flow<Long?> = dataStore.data.map { prefs ->
        prefs[KEY_LAST_PLAYED_MUSIC_ID]
    }

    /**
     * 最后播放的位置（毫秒）
     */
    val lastPlayedPosition: Flow<Long> = dataStore.data.map { prefs ->
        prefs[KEY_LAST_PLAYED_POSITION] ?: 0L
    }

    /**
     * 保存最后播放状态
     *
     * @param musicId 音乐 ID
     * @param position 播放位置（毫秒）
     */
    suspend fun saveLastPlayedState(musicId: Long, position: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_LAST_PLAYED_MUSIC_ID] = musicId
            prefs[KEY_LAST_PLAYED_POSITION] = position
        }
    }

    /**
     * 清除最后播放状态
     */
    suspend fun clearLastPlayedState() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_LAST_PLAYED_MUSIC_ID)
            prefs.remove(KEY_LAST_PLAYED_POSITION)
        }
    }
}
