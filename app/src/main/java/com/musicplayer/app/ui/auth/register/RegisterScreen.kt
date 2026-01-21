package com.musicplayer.app.ui.auth.register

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.musicplayer.app.ui.components.AppIconButton
import com.musicplayer.app.ui.components.AppTextField
import com.musicplayer.app.ui.components.PrimaryButton
import com.musicplayer.app.ui.components.SafeAreaColumn
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Background
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.SurfaceVariant
import com.musicplayer.app.ui.theme.TextPrimary
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 注册页
 *
 * 账号注册、密码设置、注册成功跳转
 *
 * @param viewModel 注册页 ViewModel
 * @param onNavigateBack 返回上一页
 * @param onRegisterSuccess 注册成功回调
 */
@Composable
fun RegisterScreen(
    viewModel: RegisterViewModel,
    onNavigateBack: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberScrollState()

    // 处理注册成功导航
    LaunchedEffect(uiState.registerSuccess) {
        if (uiState.registerSuccess) {
            onRegisterSuccess()
            viewModel.onRegisterSuccessHandled()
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
                    .padding(horizontal = Dimens.SpacingXxl)
                    .padding(top = Dimens.SpacingXxl)
            ) {
                // 返回按钮
                AppIconButton(
                    icon = AppIcons.ArrowBack,
                    contentDescription = "返回",
                    onClick = onNavigateBack,
                    modifier = Modifier.padding(bottom = Dimens.SpacingXxl)
                )

                // 标题
                Text(
                    text = "账号注册",
                    style = Typography.headlineLarge,
                    color = TextPrimary
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingSm))

                // 副标题
                Text(
                    text = "创建账号，开启音乐之旅",
                    style = Typography.bodyLarge,
                    color = TextSecondary
                )
            }

            // 表单区域
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.SpacingXxl)
                    .padding(top = Dimens.SpacingXxl)
            ) {
                // 用户名输入框
                AppTextField(
                    value = uiState.username,
                    onValueChange = { viewModel.updateUsername(it) },
                    label = "用户名",
                    placeholder = "请输入用户名",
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
                    label = "密码设置",
                    placeholder = "请设置6-20位密码",
                    leadingIcon = AppIcons.Lock,
                    isPassword = true,
                    isError = uiState.passwordError != null,
                    errorMessage = uiState.passwordError,
                    modifier = Modifier.fillMaxWidth()
                )

                // 密码强度指示器
                if (uiState.password.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(Dimens.SpacingMd))

                    // 强度条
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSm)
                    ) {
                        repeat(4) { index ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(Dimens.ProgressBarHeight)
                                    .clip(RoundedCornerShape(Dimens.RadiusXxs))
                                    .background(
                                        if (index < uiState.passwordStrength.bars) {
                                            uiState.passwordStrength.color
                                        } else {
                                            SurfaceVariant
                                        }
                                    )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(Dimens.SpacingSm))

                    // 强度文字
                    Text(
                        text = "密码强度：${uiState.passwordStrength.label}",
                        style = Typography.labelSmall,
                        color = uiState.passwordStrength.color
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.SpacingXl))

                // 确认密码输入框
                AppTextField(
                    value = uiState.confirmPassword,
                    onValueChange = { viewModel.updateConfirmPassword(it) },
                    label = "确认密码",
                    placeholder = "请再次输入密码",
                    leadingIcon = AppIcons.Lock,
                    isPassword = true,
                    isError = uiState.confirmPasswordError != null,
                    errorMessage = uiState.confirmPasswordError,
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

                // 注册按钮
                PrimaryButton(
                    text = "注册",
                    onClick = { viewModel.register() },
                    loading = uiState.isLoading,
                    enabled = !uiState.isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // 底部登录链接
            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.Spacing3xl),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "已有账号？",
                    style = Typography.bodyMedium,
                    color = TextSecondary
                )
                Text(
                    text = "立即登录",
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
                            onNavigateBack()
                        }
                )
            }
        }
    }
}
