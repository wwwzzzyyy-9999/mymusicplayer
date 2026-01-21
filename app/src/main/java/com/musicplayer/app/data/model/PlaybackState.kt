package com.musicplayer.app.data.model

/**
 * 播放状态
 *
 * 表示当前播放器的播放状态
 */
data class PlaybackState(
    /** 当前播放的音乐 ID（null 表示没有播放） */
    val currentMusicId: Long? = null,

    /** 是否正在播放 */
    val isPlaying: Boolean = false,

    /** 当前播放位置（毫秒） */
    val currentPosition: Long = 0L,

    /** 当前歌曲总时长（毫秒） */
    val duration: Long = 0L,

    /** 当前播放模式 */
    val playMode: PlayMode = PlayMode.SEQUENTIAL,

    /** 播放队列中当前歌曲的索引 */
    val currentQueueIndex: Int = -1
)
