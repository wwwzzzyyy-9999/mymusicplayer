package com.musicplayer.app.ui.player

import android.content.Context
import android.media.AudioManager
import androidx.lifecycle.ViewModel
import com.musicplayer.app.data.model.PlayMode
import com.musicplayer.app.service.player.PlayerManager
import com.musicplayer.app.service.player.PlayerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * 播放主页 UI 状态
 */
data class PlayerUiState(
    val volume: Float = 0.7f,
    val maxVolume: Int = 15,
    val currentVolume: Int = 10
)

/**
 * 播放主页 ViewModel
 *
 * 管理播放控制、进度、音量等状态
 */
class PlayerViewModel(
    private val context: Context
) : ViewModel() {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    /**
     * 播放状态
     */
    val playerState: StateFlow<PlayerState> = PlayerManager.state

    /**
     * UI 状态
     */
    private val _uiState = MutableStateFlow(PlayerUiState())
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    init {
        // 初始化音量状态
        updateVolumeState()
    }

    /**
     * 更新音量状态
     */
    private fun updateVolumeState() {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
        _uiState.value = _uiState.value.copy(
            maxVolume = maxVolume,
            currentVolume = currentVolume,
            volume = currentVolume.toFloat() / maxVolume
        )
    }

    /**
     * 播放/暂停切换
     */
    fun togglePlayPause() {
        PlayerManager.togglePlayPause()
    }

    /**
     * 上一曲
     */
    fun previous() {
        PlayerManager.previous()
    }

    /**
     * 下一曲
     */
    fun next() {
        PlayerManager.next()
    }

    /**
     * 跳转到指定进度
     *
     * @param progress 进度值 (0-1)
     */
    fun seekToProgress(progress: Float) {
        PlayerManager.seekToProgress(progress)
    }

    /**
     * 切换播放模式
     */
    fun togglePlayMode() {
        PlayerManager.togglePlayMode()
    }

    /**
     * 设置指定播放模式
     *
     * @param mode 播放模式
     */
    fun setPlayMode(mode: PlayMode) {
        PlayerManager.setPlayMode(mode)
    }

    /**
     * 设置音量
     *
     * @param volume 音量值 (0-1)
     */
    fun setVolume(volume: Float) {
        val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
        val newVolume = (volume * maxVolume).toInt().coerceIn(0, maxVolume)
        audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, newVolume, 0)
        _uiState.value = _uiState.value.copy(
            currentVolume = newVolume,
            volume = volume.coerceIn(0f, 1f)
        )
    }

    /**
     * 获取播放模式图标
     */
    fun getPlayModeIcon(playMode: PlayMode): Int {
        return when (playMode) {
            PlayMode.SEQUENTIAL -> com.musicplayer.app.R.drawable.ic_repeat
            PlayMode.LOOP_ALL -> com.musicplayer.app.R.drawable.ic_repeat
            PlayMode.LOOP_ONE -> com.musicplayer.app.R.drawable.ic_repeat_one
            PlayMode.SHUFFLE -> com.musicplayer.app.R.drawable.ic_shuffle
        }
    }

    /**
     * 获取播放模式描述
     */
    fun getPlayModeDescription(playMode: PlayMode): String {
        return when (playMode) {
            PlayMode.SEQUENTIAL -> "顺序播放"
            PlayMode.LOOP_ALL -> "列表循环"
            PlayMode.LOOP_ONE -> "单曲循环"
            PlayMode.SHUFFLE -> "随机播放"
        }
    }

    /**
     * 判断播放模式是否激活（高亮显示）
     */
    fun isPlayModeActive(playMode: PlayMode): Boolean {
        return playMode != PlayMode.SEQUENTIAL
    }
}
