package com.musicplayer.app.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * 音乐播放器主题配置
 */

/** 亮色主题配色方案 */
private val LightColorScheme = lightColorScheme(
    // 主色
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = SurfaceVariant,
    onPrimaryContainer = TextPrimary,

    // 次要色
    secondary = TextSecondary,
    onSecondary = OnPrimary,
    secondaryContainer = ButtonSecondary,
    onSecondaryContainer = ButtonSecondaryText,

    // 第三色（高亮）
    tertiary = Accent,
    onTertiary = OnPrimary,

    // 错误色
    error = Error,
    onError = OnPrimary,

    // 背景
    background = Background,
    onBackground = TextPrimary,

    // 表面
    surface = Surface,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextSecondary,

    // 轮廓
    outline = Border,
    outlineVariant = Divider,

    // 反色表面（用于深色组件如迷你播放栏）
    inverseSurface = MiniPlayerBackground,
    inverseOnSurface = TextOnDark,
    inversePrimary = Accent
)

/** 深色主题配色方案（本应用暂不使用） */
private val DarkColorScheme = darkColorScheme(
    primary = OnPrimary,
    onPrimary = Primary,
    primaryContainer = MiniPlayerBackground,
    onPrimaryContainer = TextOnDark,

    secondary = TextOnDarkSecondary,
    onSecondary = Primary,

    tertiary = Accent,
    onTertiary = Primary,

    error = Error,
    onError = OnPrimary,

    background = Primary,
    onBackground = TextOnDark,

    surface = MiniPlayerBackground,
    onSurface = TextOnDark,
    surfaceVariant = SurfaceVariant,
    onSurfaceVariant = TextOnDarkSecondary,

    outline = BorderOutline,
    outlineVariant = Divider,

    inverseSurface = Surface,
    inverseOnSurface = TextPrimary,
    inversePrimary = Primary
)

/**
 * 音乐播放器主题
 *
 * @param darkTheme 是否使用深色主题（本应用默认使用亮色主题）
 * @param content 内容
 */
@Composable
fun MusicPlayerTheme(
    darkTheme: Boolean = false,  // 固定使用亮色主题
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            // 设置状态栏颜色为透明，实现沉浸式
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            // 根据主题设置状态栏图标颜色
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/** 为兼容原主题名称保留别名 */
@Composable
fun 音乐播放器Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MusicPlayerTheme(darkTheme = false, content = content)
}
