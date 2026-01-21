package com.musicplayer.app.ui.auth.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.musicplayer.app.data.local.UserPreferences
import com.musicplayer.app.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 登录页 UI 状态
 */
data class LoginUiState(
    val username: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val loginSuccess: Boolean = false
)

/**
 * 登录页 ViewModel
 *
 * 处理登录表单状态和登录逻辑
 */
class LoginViewModel(
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    /**
     * 更新用户名
     */
    fun updateUsername(value: String) {
        _uiState.update {
            it.copy(
                username = value,
                usernameError = null,
                generalError = null
            )
        }
    }

    /**
     * 更新密码
     */
    fun updatePassword(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                generalError = null
            )
        }
    }

    /**
     * 执行登录
     */
    fun login() {
        val currentState = _uiState.value

        // 清除之前的错误
        _uiState.update {
            it.copy(
                usernameError = null,
                passwordError = null,
                generalError = null
            )
        }

        // 表单验证
        var hasError = false
        var newUsernameError: String? = null
        var newPasswordError: String? = null

        if (currentState.username.isBlank()) {
            newUsernameError = "请输入账号"
            hasError = true
        }
        if (currentState.password.isBlank()) {
            newPasswordError = "请输入密码"
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    usernameError = newUsernameError,
                    passwordError = newPasswordError
                )
            }
            return
        }

        // 执行登录
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = userRepository.login(
                currentState.username.trim(),
                currentState.password
            )

            result.fold(
                onSuccess = { user ->
                    // 保存登录状态
                    userPreferences.saveLoginState(user.id, user.username)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginSuccess = true
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = error.message ?: "登录失败"
                        )
                    }
                }
            )
        }
    }

    /**
     * 登录成功处理完成后重置状态
     */
    fun onLoginSuccessHandled() {
        _uiState.update { it.copy(loginSuccess = false) }
    }
}
