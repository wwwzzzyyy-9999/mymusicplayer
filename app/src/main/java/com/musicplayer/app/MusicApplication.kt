package com.musicplayer.app

import android.app.Application
import com.musicplayer.app.service.player.PlayerManager

/**
 * 音乐播放器 Application
 */
class MusicApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // 初始化播放器
        PlayerManager.initialize(this)
    }

    override fun onTerminate() {
        super.onTerminate()

        // 释放播放器资源
        PlayerManager.release()
    }
}
