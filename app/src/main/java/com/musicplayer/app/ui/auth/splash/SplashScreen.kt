package com.musicplayer.app.ui.auth.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.musicplayer.app.ui.components.LoadingSpinner
import com.musicplayer.app.ui.components.SafeAreaColumn
import com.musicplayer.app.ui.components.StatusIndicator
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.SplashGradientEnd
import com.musicplayer.app.ui.theme.SplashGradientStart
import com.musicplayer.app.ui.theme.TextOnDark
import com.musicplayer.app.ui.theme.TextOnDarkSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 启动页
 *
 * 品牌展示、自动登录检测、启动跳转分发
 *
 * @param viewModel 启动页 ViewModel
 * @param onNavigateToLogin 跳转到登录页
 * @param onNavigateToHome 跳转到首页
 */
@Composable
fun SplashScreen(
    viewModel: SplashViewModel,
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()

    // 处理导航
    LaunchedEffect(uiState.navigationTarget) {
        when (uiState.navigationTarget) {
            NavigationTarget.Login -> {
                onNavigateToLogin()
                viewModel.onNavigationComplete()
            }
            NavigationTarget.Home -> {
                onNavigateToHome()
                viewModel.onNavigationComplete()
            }
            null -> { /* 等待导航目标 */ }
        }
    }

    // 渐变背景
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(SplashGradientStart, SplashGradientEnd)
                )
            )
    ) {
        SafeAreaColumn(
            modifier = Modifier.fillMaxSize(),
            darkIcons = false
        ) {
            // 品牌展示区
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // 品牌 Logo
                Box(
                    modifier = Modifier
                        .size(Dimens.BrandLogoSize)
                        .clip(RoundedCornerShape(Dimens.Radius4xl))
                        .background(Color.White.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.Album),
                        contentDescription = "Logo",
                        modifier = Modifier.size(Dimens.Icon3xl),
                        tint = TextOnDark
                    )
                }

                Spacer(modifier = Modifier.height(Dimens.Spacing2xl))

                // 品牌名称
                Text(
                    text = "MUSE",
                    style = Typography.displayLarge,
                    color = TextOnDark
                )

                Spacer(modifier = Modifier.height(Dimens.SpacingMd))

                // 品牌口号
                Text(
                    text = "聆听你的音乐世界",
                    style = Typography.bodyLarge,
                    color = TextOnDarkSecondary
                )
            }

            // 加载区域
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.Spacing3xl),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLg)
            ) {
                // 加载旋转器
                LoadingSpinner(
                    color = TextOnDark,
                    size = 32.dp
                )

                // 加载文字
                Text(
                    text = uiState.statusText,
                    style = Typography.bodyMedium,
                    color = TextOnDarkSecondary
                )

                // 自动登录状态指示器
                if (uiState.showAutoLogin) {
                    StatusIndicator(text = "自动登录中")
                }
            }

            // 底部版本信息
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = Dimens.SpacingXxl),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Version 1.0.0",
                    style = Typography.labelSmall,
                    color = TextOnDark.copy(alpha = 0.3f)
                )
            }
        }
    }
}
