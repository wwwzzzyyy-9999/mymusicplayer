package com.musicplayer.app.service.player

import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import com.musicplayer.app.data.model.Music
import com.musicplayer.app.data.model.PlayMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * 播放控制器
 *
 * 封装 ExoPlayer，提供统一的播放控制接口
 */
@OptIn(UnstableApi::class)
class PlayerController(context: Context) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    /** ExoPlayer 实例 */
    private val player: ExoPlayer = ExoPlayer.Builder(context).build()

    /** 播放状态 */
    private val _state = MutableStateFlow(PlayerState())
    val state: StateFlow<PlayerState> = _state.asStateFlow()

    /** 播放器事件 */
    private val _events = MutableSharedFlow<PlayerEvent>()
    val events = _events.asSharedFlow()

    /** 进度更新任务 */
    private var progressJob: Job? = null

    init {
        setupPlayerListener()
    }

    /**
     * 设置播放器监听器
     */
    private fun setupPlayerListener() {
        player.addListener(object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                _state.update { it.copy(isPlaying = isPlaying) }
                scope.launch { _events.emit(PlayerEvent.PlayingChanged(isPlaying)) }

                if (isPlaying) {
                    startProgressUpdates()
                } else {
                    stopProgressUpdates()
                }
            }

            override fun onPlaybackStateChanged(state: Int) {
                when (state) {
                    Player.STATE_READY -> {
                        _state.update {
                            it.copy(
                                isReady = true,
                                isBuffering = false,
                                duration = player.duration.coerceAtLeast(0)
                            )
                        }
                    }
                    Player.STATE_BUFFERING -> {
                        _state.update { it.copy(isBuffering = true) }
                    }
                    Player.STATE_ENDED -> {
                        handlePlaybackEnded()
                    }
                    Player.STATE_IDLE -> {
                        _state.update { it.copy(isReady = false) }
                    }
                }
            }

            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                updateCurrentMusic()
            }

            override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                val errorMessage = error.message ?: "播放出错"
                _state.update { it.copy(error = errorMessage) }
                scope.launch { _events.emit(PlayerEvent.Error(errorMessage)) }
            }
        })
    }

    /**
     * 处理播放结束
     */
    private fun handlePlaybackEnded() {
        scope.launch {
            _events.emit(PlayerEvent.PlaybackCompleted)

            when (_state.value.playMode) {
                PlayMode.LOOP_ONE -> {
                    // 单曲循环：重新播放当前曲目
                    player.seekTo(0)
                    player.play()
                }
                PlayMode.LOOP_ALL -> {
                    // 列表循环：播放下一曲，到末尾则回到开头
                    next()
                }
                PlayMode.SEQUENTIAL -> {
                    // 顺序播放：播放下一曲，到末尾则停止
                    if (_state.value.currentIndex < _state.value.queue.size - 1) {
                        next()
                    }
                }
                PlayMode.SHUFFLE -> {
                    // 随机播放：随机选择下一曲
                    playRandomNext()
                }
            }
        }
    }

    /**
     * 更新当前播放的音乐
     */
    private fun updateCurrentMusic() {
        val index = player.currentMediaItemIndex
        val queue = _state.value.queue

        if (index >= 0 && index < queue.size) {
            val music = queue[index]
            _state.update {
                it.copy(
                    currentMusic = music,
                    currentIndex = index,
                    duration = player.duration.coerceAtLeast(0)
                )
            }
            scope.launch { _events.emit(PlayerEvent.MusicChanged(music)) }
        }
    }

    /**
     * 开始进度更新
     */
    private fun startProgressUpdates() {
        stopProgressUpdates()
        progressJob = scope.launch {
            while (isActive) {
                val position = player.currentPosition.coerceAtLeast(0)
                _state.update { it.copy(currentPosition = position) }
                delay(200)  // 每 200ms 更新一次
            }
        }
    }

    /**
     * 停止进度更新
     */
    private fun stopProgressUpdates() {
        progressJob?.cancel()
        progressJob = null
    }

    // ==================== 播放控制 ====================

    /** 播放 */
    fun play() {
        player.play()
    }

    /** 暂停 */
    fun pause() {
        player.pause()
    }

    /** 播放/暂停切换 */
    fun togglePlayPause() {
        if (player.isPlaying) pause() else play()
    }

    /** 停止 */
    fun stop() {
        player.stop()
        _state.update {
            it.copy(
                isPlaying = false,
                currentPosition = 0,
                isReady = false
            )
        }
    }

    /** 上一曲 */
    fun previous() {
        val currentIndex = _state.value.currentIndex
        val queueSize = _state.value.queue.size

        if (queueSize == 0) return

        val newIndex = when {
            // 如果已播放超过 3 秒，重新播放当前曲目
            player.currentPosition > 3000 -> currentIndex
            // 否则播放上一曲
            currentIndex > 0 -> currentIndex - 1
            // 列表循环时，回到最后一首
            _state.value.playMode == PlayMode.LOOP_ALL -> queueSize - 1
            else -> 0
        }

        playIndex(newIndex)
    }

    /** 下一曲 */
    fun next() {
        val currentIndex = _state.value.currentIndex
        val queueSize = _state.value.queue.size

        if (queueSize == 0) return

        val newIndex = when {
            _state.value.playMode == PlayMode.SHUFFLE -> {
                // 随机模式
                (0 until queueSize).filter { it != currentIndex }.randomOrNull() ?: 0
            }
            currentIndex < queueSize - 1 -> currentIndex + 1
            _state.value.playMode == PlayMode.LOOP_ALL -> 0
            else -> currentIndex
        }

        playIndex(newIndex)
    }

    /** 随机播放下一曲 */
    private fun playRandomNext() {
        val queueSize = _state.value.queue.size
        if (queueSize == 0) return

        val currentIndex = _state.value.currentIndex
        val newIndex = (0 until queueSize).filter { it != currentIndex }.randomOrNull() ?: 0
        playIndex(newIndex)
    }

    /** 跳转到指定位置 */
    fun seekTo(position: Long) {
        player.seekTo(position.coerceIn(0, player.duration))
        _state.update { it.copy(currentPosition = position) }
    }

    /** 跳转到指定进度 */
    fun seekToProgress(progress: Float) {
        val position = (progress.coerceIn(0f, 1f) * player.duration).toLong()
        seekTo(position)
    }

    // ==================== 队列管理 ====================

    /** 设置播放队列 */
    fun setQueue(queue: List<Music>, startIndex: Int = 0) {
        _state.update { it.copy(queue = queue, currentIndex = startIndex) }
        scope.launch { _events.emit(PlayerEvent.QueueChanged(queue)) }

        // 转换为 MediaItem 并设置到播放器
        val mediaItems = queue.map { it.toMediaItem() }
        player.setMediaItems(mediaItems, startIndex, 0)
        player.prepare()
        player.play()
    }

    /** 播放指定音乐 */
    fun playMusic(music: Music) {
        val queue = _state.value.queue
        val existingIndex = queue.indexOfFirst { it.id == music.id }

        if (existingIndex >= 0) {
            // 音乐已在队列中，直接播放
            playIndex(existingIndex)
        } else {
            // 添加到队列并播放
            val newQueue = queue + music
            setQueue(newQueue, newQueue.size - 1)
        }
    }

    /** 播放指定索引 */
    fun playIndex(index: Int) {
        val queue = _state.value.queue
        if (index < 0 || index >= queue.size) return

        player.seekTo(index, 0)
        player.play()
    }

    /** 添加到队列 */
    fun addToQueue(music: Music) {
        val queue = _state.value.queue
        if (queue.any { it.id == music.id }) return  // 已存在则忽略

        val newQueue = queue + music
        _state.update { it.copy(queue = newQueue) }
        player.addMediaItem(music.toMediaItem())
        scope.launch { _events.emit(PlayerEvent.QueueChanged(newQueue)) }
    }

    /** 从队列移除 */
    fun removeFromQueue(index: Int) {
        val queue = _state.value.queue
        if (index < 0 || index >= queue.size) return

        val newQueue = queue.toMutableList().apply { removeAt(index) }
        val currentIndex = _state.value.currentIndex

        // 更新当前索引
        val newIndex = when {
            newQueue.isEmpty() -> -1
            index < currentIndex -> currentIndex - 1
            index == currentIndex && index >= newQueue.size -> newQueue.size - 1
            else -> currentIndex
        }

        _state.update { it.copy(queue = newQueue, currentIndex = newIndex) }
        player.removeMediaItem(index)
        scope.launch { _events.emit(PlayerEvent.QueueChanged(newQueue)) }
    }

    /** 清空队列 */
    fun clearQueue() {
        player.clearMediaItems()
        _state.update {
            it.copy(
                queue = emptyList(),
                currentMusic = null,
                currentIndex = -1,
                isPlaying = false,
                currentPosition = 0,
                duration = 0
            )
        }
        scope.launch { _events.emit(PlayerEvent.QueueChanged(emptyList())) }
    }

    /**
     * 更新队列顺序（用于拖拽排序）
     *
     * 保持当前播放状态，只更新队列顺序
     *
     * @param newQueue 新的队列顺序
     * @param newCurrentIndex 新的当前索引
     */
    fun updateQueueOrder(newQueue: List<Music>, newCurrentIndex: Int) {
        val wasPlaying = player.isPlaying
        val currentPosition = player.currentPosition

        // 更新状态
        _state.update {
            it.copy(
                queue = newQueue,
                currentIndex = newCurrentIndex,
                currentMusic = if (newCurrentIndex >= 0 && newCurrentIndex < newQueue.size) {
                    newQueue[newCurrentIndex]
                } else null
            )
        }

        // 重新设置播放器队列
        val mediaItems = newQueue.map { it.toMediaItem() }
        player.setMediaItems(mediaItems, newCurrentIndex, currentPosition)

        // 如果之前在播放，继续播放
        if (wasPlaying) {
            player.play()
        }

        scope.launch { _events.emit(PlayerEvent.QueueChanged(newQueue)) }
    }

    /**
     * 移动队列项位置（拖拽排序，不中断播放）
     *
     * @param fromIndex 原位置
     * @param toIndex 目标位置
     */
    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val queue = _state.value.queue.toMutableList()
        if (fromIndex < 0 || fromIndex >= queue.size ||
            toIndex < 0 || toIndex >= queue.size ||
            fromIndex == toIndex) {
            return
        }

        // 移动元素
        val item = queue.removeAt(fromIndex)
        queue.add(toIndex, item)

        // 计算新的当前索引
        val currentIndex = _state.value.currentIndex
        val newCurrentIndex = when {
            currentIndex == fromIndex -> toIndex
            fromIndex < currentIndex && toIndex >= currentIndex -> currentIndex - 1
            fromIndex > currentIndex && toIndex <= currentIndex -> currentIndex + 1
            else -> currentIndex
        }

        // 更新状态
        _state.update {
            it.copy(
                queue = queue,
                currentIndex = newCurrentIndex
            )
        }

        // 使用 ExoPlayer 的 moveMediaItem（不会中断播放）
        player.moveMediaItem(fromIndex, toIndex)

        scope.launch { _events.emit(PlayerEvent.QueueChanged(queue)) }
    }

    // ==================== 播放模式 ====================

    /** 切换播放模式 */
    fun togglePlayMode() {
        val modes = PlayMode.entries
        val currentIndex = modes.indexOf(_state.value.playMode)
        val newMode = modes[(currentIndex + 1) % modes.size]
        setPlayMode(newMode)
    }

    /** 设置播放模式 */
    fun setPlayMode(mode: PlayMode) {
        _state.update { it.copy(playMode = mode) }

        // 同步设置 ExoPlayer 的 repeatMode
        player.repeatMode = when (mode) {
            PlayMode.LOOP_ONE -> Player.REPEAT_MODE_ONE
            PlayMode.LOOP_ALL -> Player.REPEAT_MODE_ALL
            PlayMode.SEQUENTIAL, PlayMode.SHUFFLE -> Player.REPEAT_MODE_OFF
        }

        scope.launch { _events.emit(PlayerEvent.PlayModeChanged(mode)) }
    }

    // ==================== 处理命令 ====================

    /** 处理播放器命令 */
    fun handleCommand(command: PlayerCommand) {
        when (command) {
            PlayerCommand.Play -> play()
            PlayerCommand.Pause -> pause()
            PlayerCommand.TogglePlayPause -> togglePlayPause()
            PlayerCommand.Stop -> stop()
            PlayerCommand.Previous -> previous()
            PlayerCommand.Next -> next()
            is PlayerCommand.SeekTo -> seekTo(command.position)
            is PlayerCommand.SeekToProgress -> seekToProgress(command.progress)
            is PlayerCommand.PlayMusic -> playMusic(command.music)
            is PlayerCommand.PlayIndex -> playIndex(command.index)
            is PlayerCommand.SetQueue -> setQueue(command.queue, command.startIndex)
            is PlayerCommand.AddToQueue -> addToQueue(command.music)
            is PlayerCommand.RemoveFromQueue -> removeFromQueue(command.index)
            PlayerCommand.ClearQueue -> clearQueue()
            PlayerCommand.TogglePlayMode -> togglePlayMode()
            is PlayerCommand.SetPlayMode -> setPlayMode(command.mode)
        }
    }

    /** 释放资源 */
    fun release() {
        stopProgressUpdates()
        player.release()
    }
}

/**
 * Music 扩展：转换为 MediaItem
 */
private fun Music.toMediaItem(): MediaItem {
    val metadata = MediaMetadata.Builder()
        .setTitle(title)
        .setArtist(artist)
        .setAlbumTitle(album)
        .build()

    return MediaItem.Builder()
        .setUri(filePath)
        .setMediaMetadata(metadata)
        .build()
}
