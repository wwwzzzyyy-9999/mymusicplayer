package com.musicplayer.app.service.player

import android.content.Context
import kotlinx.coroutines.flow.StateFlow

/**
 * 播放器管理器
 *
 * 单例模式，提供全局播放控制
 */
object PlayerManager {

    private var controller: PlayerController? = null

    /**
     * 初始化播放器
     *
     * @param context 应用上下文
     */
    fun initialize(context: Context) {
        if (controller == null) {
            controller = PlayerController(context.applicationContext)
        }
    }

    /**
     * 获取播放控制器
     */
    fun getController(): PlayerController {
        return controller ?: throw IllegalStateException("PlayerManager 未初始化，请先调用 initialize()")
    }

    /**
     * 获取播放状态 Flow
     */
    val state: StateFlow<PlayerState>
        get() = getController().state

    /**
     * 释放资源
     */
    fun release() {
        controller?.release()
        controller = null
    }

    // ==================== 便捷方法 ====================

    fun play() = getController().play()
    fun pause() = getController().pause()
    fun togglePlayPause() = getController().togglePlayPause()
    fun stop() = getController().stop()
    fun previous() = getController().previous()
    fun next() = getController().next()
    fun seekTo(position: Long) = getController().seekTo(position)
    fun seekToProgress(progress: Float) = getController().seekToProgress(progress)

    fun playMusic(music: com.musicplayer.app.data.model.Music) = getController().playMusic(music)
    fun setQueue(queue: List<com.musicplayer.app.data.model.Music>, startIndex: Int = 0) =
        getController().setQueue(queue, startIndex)

    fun addToQueue(music: com.musicplayer.app.data.model.Music) = getController().addToQueue(music)
    fun removeFromQueue(index: Int) = getController().removeFromQueue(index)
    fun clearQueue() = getController().clearQueue()

    fun togglePlayMode() = getController().togglePlayMode()
    fun setPlayMode(mode: com.musicplayer.app.data.model.PlayMode) = getController().setPlayMode(mode)

    fun handleCommand(command: PlayerCommand) = getController().handleCommand(command)
}
