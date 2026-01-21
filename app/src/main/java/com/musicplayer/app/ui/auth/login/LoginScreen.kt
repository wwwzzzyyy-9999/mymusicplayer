package com.musicplayer.app.ui.auth.login

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musicplayer.app.ui.components.AppTextField
import com.musicplayer.app.ui.components.PrimaryButton
import com.musicplayer.app.ui.components.SafeAreaColumn
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Background
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.SplashGradientEnd
import com.musicplayer.app.ui.theme.SplashGradientStart
import com.musicplayer.app.ui.theme.TextOnDark
import com.musicplayer.app.ui.theme.TextPrimary
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 登录页
 *
 * 账号密码登录、本地校验、跳转注册
 *
 * @param viewModel 登录页 ViewModel
 * @param onNavigateToRegister 跳转到注册页
 * @param onLoginSuccess 登录成功回调
 */
@Composable
fun LoginScreen(
    viewModel: LoginViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    // 处理登录成功导航
    LaunchedEffect(uiState.loginSuccess) {
        if (uiState.loginSuccess) {
            onLoginSuccess()
            viewModel.onLoginSuccessHandled()
        }
    }

    SafeAreaColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .imePadding()
        ) {
            // 头部区域
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = Dimens.Spacing3xl,
                        bottom = Dimens.Spacing2xl
                    ),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // 头部图标
                Box(
                    modifier = Modifier
                        .size(Dimens.HeaderIconSize)
                        .clip(RoundedCornerShape(Dimens.Radius3xl))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(SplashGradientStart, SplashGradientEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.Album),
                        contentDescription = null,
                        modifier = Modifier.size(Dimens.Icon2xl),
                        tint = TextOnDark
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.SpacingXxl))

                // 标题
                Text(
                    text = "账号密码登录",
                    style = Typography.headlineLarge,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingSm))

                // 副标题
                Text(
                    text = "欢迎回来，登录开始聆听",
                    style = Typography.bodyLarge,
                    color = TextSecondary
                )
            }

            // 表单区域
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.SpacingXxl)
                    .padding(top = Dimens.Spacing2xl)
            ) {
                // 账号输入框
                AppTextField(
                    value = uiState.username,
                    onValueChange = { viewModel.updateUsername(it) },
                    label = "账号",
                    placeholder = "请输入账号",
                    leadingIcon = AppIcons.Person,
                    isError = uiState.usernameError != null,
                    errorMessage = uiState.usernameError,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingXl))

                // 密码输入框
                AppTextField(
                    value = uiState.password,
                    onValueChange = { viewModel.updatePassword(it) },
                    label = "密码",
                    placeholder = "请输入密码",
                    leadingIcon = AppIcons.Lock,
                    isPassword = true,
                    isError = uiState.passwordError != null,
                    errorMessage = uiState.passwordError,
                    modifier = Modifier.fillMaxWidth()
                )

                // 通用错误提示
                if (uiState.generalError != null) {
                    Spacer(modifier = Modifier.height(Dimens.SpacingMd))
                    Text(
                        text = uiState.generalError!!,
                        style = Typography.bodyMedium,
                        color = com.musicplayer.app.ui.theme.Error,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.Spacing2xl))

                // 登录按钮
                PrimaryButton(
                    text = "登录",
                    onClick = { viewModel.login() },
                    loading = uiState.isLoading,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 底部注册链接
            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.Spacing3xl),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "还没有账号？",
                    style = Typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "立即注册",
                    style = Typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = TextPrimary,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onNavigateToRegister()
                        }
                )
            }
        }
    }
}
