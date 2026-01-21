package com.musicplayer.app.ui.queue

import androidx.lifecycle.ViewModel
import com.musicplayer.app.data.model.Music
import com.musicplayer.app.service.player.PlayerManager
import com.musicplayer.app.service.player.PlayerState
import kotlinx.coroutines.flow.StateFlow

/**
 * 播放队列页 ViewModel
 *
 * 管理播放队列显示、拖拽排序、移除歌曲等
 */
class QueueViewModel : ViewModel() {

    /**
     * 播放状态
     */
    val playerState: StateFlow<PlayerState> = PlayerManager.state

    /**
     * 播放/暂停切换
     */
    fun togglePlayPause() {
        PlayerManager.togglePlayPause()
    }

    /**
     * 下一曲
     */
    fun next() {
        PlayerManager.next()
    }

    /**
     * 播放指定索引的歌曲
     *
     * @param index 队列索引
     */
    fun playIndex(index: Int) {
        PlayerManager.getController().playIndex(index)
    }

    /**
     * 从队列移除歌曲
     *
     * @param index 队列索引
     */
    fun removeFromQueue(index: Int) {
        PlayerManager.removeFromQueue(index)
    }

    /**
     * 清空队列
     */
    fun clearQueue() {
        PlayerManager.clearQueue()
    }

    /**
     * 移动队列项位置（拖拽排序）
     *
     * @param fromIndex 原位置
     * @param toIndex 目标位置
     */
    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        PlayerManager.getController().moveQueueItem(fromIndex, toIndex)
    }
}
