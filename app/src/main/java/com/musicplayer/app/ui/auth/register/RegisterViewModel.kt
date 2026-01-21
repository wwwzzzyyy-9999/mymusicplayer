package com.musicplayer.app.ui.auth.register

import androidx.compose.ui.graphics.Color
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
 * 密码强度等级
 */
enum class PasswordStrength(val label: String, val color: Color, val bars: Int) {
    WEAK("弱", Color(0xFFFF4757), 1),
    FAIR("一般", Color(0xFFFFA502), 2),
    GOOD("良好", Color(0xFF22D453), 3),
    STRONG("强", Color(0xFF22D453), 4)
}

/**
 * 注册页 UI 状态
 */
data class RegisterUiState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val passwordStrength: PasswordStrength = PasswordStrength.WEAK,
    val isLoading: Boolean = false,
    val usernameError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val generalError: String? = null,
    val registerSuccess: Boolean = false
)

/**
 * 注册页 ViewModel
 *
 * 处理注册表单状态和注册逻辑
 */
class RegisterViewModel(
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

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
                passwordStrength = calculatePasswordStrength(value),
                passwordError = null,
                generalError = null
            )
        }
    }

    /**
     * 更新确认密码
     */
    fun updateConfirmPassword(value: String) {
        _uiState.update {
            it.copy(
                confirmPassword = value,
                confirmPasswordError = null,
                generalError = null
            )
        }
    }

    /**
     * 计算密码强度
     */
    private fun calculatePasswordStrength(password: String): PasswordStrength {
        if (password.isEmpty()) return PasswordStrength.WEAK

        var score = 0

        // 长度评分
        if (password.length >= 6) score++
        if (password.length >= 8) score++
        if (password.length >= 12) score++

        // 包含数字
        if (password.any { it.isDigit() }) score++

        // 包含小写字母
        if (password.any { it.isLowerCase() }) score++

        // 包含大写字母
        if (password.any { it.isUpperCase() }) score++

        // 包含特殊字符
        if (password.any { !it.isLetterOrDigit() }) score++

        return when {
            score <= 2 -> PasswordStrength.WEAK
            score <= 4 -> PasswordStrength.FAIR
            score <= 5 -> PasswordStrength.GOOD
            else -> PasswordStrength.STRONG
        }
    }

    /**
     * 执行注册
     */
    fun register() {
        val currentState = _uiState.value

        // 清除之前的错误
        _uiState.update {
            it.copy(
                usernameError = null,
                passwordError = null,
                confirmPasswordError = null,
                generalError = null
            )
        }

        // 表单验证
        var hasError = false
        var newUsernameError: String? = null
        var newPasswordError: String? = null
        var newConfirmPasswordError: String? = null

        if (currentState.username.isBlank()) {
            newUsernameError = "请输入用户名"
            hasError = true
        } else if (currentState.username.length < 3) {
            newUsernameError = "用户名至少3个字符"
            hasError = true
        } else if (currentState.username.length > 20) {
            newUsernameError = "用户名最多20个字符"
            hasError = true
        }

        if (currentState.password.isBlank()) {
            newPasswordError = "请设置密码"
            hasError = true
        } else if (currentState.password.length < 6) {
            newPasswordError = "密码至少6位"
            hasError = true
        } else if (currentState.password.length > 20) {
            newPasswordError = "密码最多20位"
            hasError = true
        }

        if (currentState.confirmPassword.isBlank()) {
            newConfirmPasswordError = "请确认密码"
            hasError = true
        } else if (currentState.confirmPassword != currentState.password) {
            newConfirmPasswordError = "两次输入的密码不一致"
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    usernameError = newUsernameError,
                    passwordError = newPasswordError,
                    confirmPasswordError = newConfirmPasswordError
                )
            }
            return
        }

        // 执行注册
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val result = userRepository.register(
                currentState.username.trim(),
                currentState.password
            )

            result.fold(
                onSuccess = { user ->
                    // 注册成功，自动登录
                    userPreferences.saveLoginState(user.id, user.username)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            registerSuccess = true
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            generalError = error.message ?: "注册失败"
                        )
                    }
                }
            )
        }
    }

    /**
     * 注册成功处理完成后重置状态
     */
    fun onRegisterSuccessHandled() {
        _uiState.update { it.copy(registerSuccess = false) }
    }
}
