package com.musicplayer.app.ui.auth.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.app.data.local.UserPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * 启动页 UI 状态
 */
data class SplashUiState(
    val statusText: String = "正在检测登录状态...",
    val showAutoLogin: Boolean = false,
    val navigationTarget: NavigationTarget? = null
)

/**
 * 导航目标
 */
sealed class NavigationTarget {
    data object Login : NavigationTarget()
    data object Home : NavigationTarget()
}

/**
 * 启动页 ViewModel
 *
 * 处理启动页逻辑：检测登录状态、控制导航
 */
class SplashViewModel(
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(SplashUiState())
    val uiState: StateFlow<SplashUiState> = _uiState.asStateFlow()

    init {
        checkLoginState()
    }

    /**
     * 检测登录状态并决定导航目标
     */
    private fun checkLoginState() {
        viewModelScope.launch {
            // 获取登录状态
            val isLoggedIn = userPreferences.isLoggedIn.first()

            // 模拟加载延迟，展示启动页效果
            delay(1500)

            if (isLoggedIn) {
                // 已登录，显示自动登录状态
                _uiState.value = _uiState.value.copy(
                    statusText = "欢迎回来",
                    showAutoLogin = true
                )
                delay(800)
                _uiState.value = _uiState.value.copy(
                    navigationTarget = NavigationTarget.Home
                )
            } else {
                // 未登录，跳转到登录页
                _uiState.value = _uiState.value.copy(
                    statusText = "即将跳转..."
                )
                delay(500)
                _uiState.value = _uiState.value.copy(
                    navigationTarget = NavigationTarget.Login
                )
            }
        }
    }

    /**
     * 导航完成后重置状态
     */
    fun onNavigationComplete() {
        _uiState.value = _uiState.value.copy(navigationTarget = null)
    }
}
