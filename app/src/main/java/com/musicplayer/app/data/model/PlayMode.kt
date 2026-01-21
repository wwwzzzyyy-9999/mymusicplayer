package com.musicplayer.app.data.model

/**
 * 播放模式枚举
 *
 * 定义音乐播放器支持的播放模式
 */
enum class PlayMode {
    /** 顺序播放：按列表顺序播放，播完停止 */
    SEQUENTIAL,

    /** 列表循环：按列表顺序播放，播完从头开始 */
    LOOP_ALL,

    /** 单曲循环：重复播放当前歌曲 */
    LOOP_ONE,

    /** 随机播放：随机顺序播放列表中的歌曲 */
    SHUFFLE
}
