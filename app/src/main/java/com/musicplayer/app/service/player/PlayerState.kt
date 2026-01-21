package com.musicplayer.app.service.player

import androidx.compose.runtime.Stable
import com.musicplayer.app.data.model.Music
import com.musicplayer.app.data.model.PlayMode

/**
 * 播放状态
 *
 * 包含当前播放的所有状态信息
 */
@Stable
data class PlayerState(
    /** 当前播放的音乐 */
    val currentMusic: Music? = null,

    /** 播放队列 */
    val queue: List<Music> = emptyList(),

    /** 当前播放位置（队列索引） */
    val currentIndex: Int = -1,

    /** 是否正在播放 */
    val isPlaying: Boolean = false,

    /** 当前播放进度（毫秒） */
    val currentPosition: Long = 0L,

    /** 总时长（毫秒） */
    val duration: Long = 0L,

    /** 播放模式 */
    val playMode: PlayMode = PlayMode.LOOP_ALL,

    /** 是否正在缓冲 */
    val isBuffering: Boolean = false,

    /** 是否已准备好 */
    val isReady: Boolean = false,

    /** 错误信息 */
    val error: String? = null
) {
    /** 播放进度（0-1） */
    val progress: Float
        get() = if (duration > 0) currentPosition.toFloat() / duration else 0f

    /** 是否有上一曲 */
    val hasPrevious: Boolean
        get() = queue.isNotEmpty() && (currentIndex > 0 || playMode == PlayMode.LOOP_ALL)

    /** 是否有下一曲 */
    val hasNext: Boolean
        get() = queue.isNotEmpty() && (currentIndex < queue.size - 1 || playMode == PlayMode.LOOP_ALL)

    /** 队列是否为空 */
    val isQueueEmpty: Boolean
        get() = queue.isEmpty()
}

/**
 * 播放器事件
 */
sealed class PlayerEvent {
    /** 播放状态改变 */
    data class PlayingChanged(val isPlaying: Boolean) : PlayerEvent()

    /** 音乐改变 */
    data class MusicChanged(val music: Music?) : PlayerEvent()

    /** 进度改变 */
    data class PositionChanged(val position: Long) : PlayerEvent()

    /** 播放模式改变 */
    data class PlayModeChanged(val mode: PlayMode) : PlayerEvent()

    /** 队列改变 */
    data class QueueChanged(val queue: List<Music>) : PlayerEvent()

    /** 播放完成 */
    data object PlaybackCompleted : PlayerEvent()

    /** 播放错误 */
    data class Error(val message: String) : PlayerEvent()
}

/**
 * 播放器命令
 */
sealed class PlayerCommand {
    /** 播放 */
    data object Play : PlayerCommand()

    /** 暂停 */
    data object Pause : PlayerCommand()

    /** 播放/暂停切换 */
    data object TogglePlayPause : PlayerCommand()

    /** 停止 */
    data object Stop : PlayerCommand()

    /** 上一曲 */
    data object Previous : PlayerCommand()

    /** 下一曲 */
    data object Next : PlayerCommand()

    /** 跳转到指定位置 */
    data class SeekTo(val position: Long) : PlayerCommand()

    /** 跳转到指定进度（0-1） */
    data class SeekToProgress(val progress: Float) : PlayerCommand()

    /** 播放指定音乐 */
    data class PlayMusic(val music: Music) : PlayerCommand()

    /** 播放指定索引的音乐 */
    data class PlayIndex(val index: Int) : PlayerCommand()

    /** 设置播放队列 */
    data class SetQueue(val queue: List<Music>, val startIndex: Int = 0) : PlayerCommand()

    /** 添加到队列 */
    data class AddToQueue(val music: Music) : PlayerCommand()

    /** 从队列移除 */
    data class RemoveFromQueue(val index: Int) : PlayerCommand()

    /** 清空队列 */
    data object ClearQueue : PlayerCommand()

    /** 切换播放模式 */
    data object TogglePlayMode : PlayerCommand()

    /** 设置播放模式 */
    data class SetPlayMode(val mode: PlayMode) : PlayerCommand()
}
