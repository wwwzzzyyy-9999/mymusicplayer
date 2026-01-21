package com.musicplayer.app.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.app.data.local.UserPreferences
import com.musicplayer.app.data.model.Music
import com.musicplayer.app.data.repository.MusicRepository
import kotlinx.coroutines.launch
import com.musicplayer.app.data.repository.MusicSortOrder
import com.musicplayer.app.service.player.PlayerManager
import com.musicplayer.app.service.player.PlayerState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

/**
 * 首页 UI 状态
 */
data class HomeUiState(
    val musicList: List<Music> = emptyList(),
    val searchQuery: String = "",
    val sortOrder: MusicSortOrder = MusicSortOrder.IMPORT_TIME,
    val isLoading: Boolean = true,
    val showSortSheet: Boolean = false
)

/**
 * 首页 ViewModel
 *
 * 管理音乐列表、搜索、排序等状态
 */
class HomeViewModel(
    private val musicRepository: MusicRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _sortOrder = MutableStateFlow(MusicSortOrder.IMPORT_TIME)
    private val _showSortSheet = MutableStateFlow(false)
    private val _isLoading = MutableStateFlow(true)

    /**
     * 播放状态
     */
    val playerState: StateFlow<PlayerState> = PlayerManager.state

    /**
     * 音乐列表（根据搜索和排序动态变化）
     */
    @OptIn(ExperimentalCoroutinesApi::class)
    private val _musicList = combine(
        _searchQuery,
        _sortOrder
    ) { query, sortOrder ->
        Pair(query, sortOrder)
    }.flatMapLatest { (query, sortOrder) ->
        _isLoading.value = true
        if (query.isBlank()) {
            musicRepository.getAllMusic(sortOrder)
        } else {
            musicRepository.searchMusic(query)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    /**
     * UI 状态
     */
    val uiState: StateFlow<HomeUiState> = combine(
        _musicList,
        _searchQuery,
        _sortOrder,
        _isLoading,
        _showSortSheet
    ) { musicList, searchQuery, sortOrder, isLoading, showSortSheet ->
        HomeUiState(
            musicList = musicList,
            searchQuery = searchQuery,
            sortOrder = sortOrder,
            isLoading = if (musicList.isNotEmpty()) false else isLoading,
            showSortSheet = showSortSheet
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HomeUiState()
    )

    /**
     * 更新搜索关键词
     */
    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    /**
     * 更新排序方式
     */
    fun onSortOrderChange(sortOrder: MusicSortOrder) {
        _sortOrder.value = sortOrder
        _showSortSheet.value = false
    }

    /**
     * 显示排序弹窗
     */
    fun showSortSheet() {
        _showSortSheet.value = true
    }

    /**
     * 隐藏排序弹窗
     */
    fun hideSortSheet() {
        _showSortSheet.value = false
    }

    /**
     * 播放指定音乐
     */
    fun playMusic(music: Music) {
        val currentList = _musicList.value
        val index = currentList.indexOf(music)
        if (index >= 0) {
            PlayerManager.setQueue(currentList, index)
        } else {
            PlayerManager.playMusic(music)
        }
    }

    /**
     * 播放/暂停切换
     */
    fun togglePlayPause() {
        PlayerManager.togglePlayPause()
    }

    /**
     * 下一曲
     */
    fun playNext() {
        PlayerManager.next()
    }

    /**
     * 获取排序方式显示文本
     */
    fun getSortOrderText(sortOrder: MusicSortOrder): String {
        return when (sortOrder) {
            MusicSortOrder.IMPORT_TIME -> "按导入时间"
            MusicSortOrder.TITLE -> "按名称排序"
            MusicSortOrder.ARTIST -> "按歌手排序"
            MusicSortOrder.RECENT_PLAYED -> "按最近播放"
        }
    }

    /**
     * 删除音乐
     *
     * @param music 要删除的音乐
     */
    fun deleteMusic(music: Music) {
        viewModelScope.launch {
            // 如果正在播放该音乐，先停止
            if (PlayerManager.state.value.currentMusic?.id == music.id) {
                PlayerManager.stop()
            }
            musicRepository.deleteMusic(music.id)
        }
    }

    /**
     * 退出登录
     *
     * @param onLogoutComplete 登出完成回调
     */
    fun logout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            userPreferences.clearLoginState()
            PlayerManager.stop()
            onLogoutComplete()
        }
    }
}
