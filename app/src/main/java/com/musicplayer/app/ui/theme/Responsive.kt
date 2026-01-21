package com.musicplayer.app.ui.theme

import android.app.Activity
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.WindowHeightSizeClass
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 响应式适配规范
 */

/**
 * 屏幕尺寸类型
 */
enum class ScreenSize {
    /** 紧凑型 - 手机竖屏 (< 600dp) */
    COMPACT,

    /** 中等型 - 大手机/小平板 (600-840dp) */
    MEDIUM,

    /** 扩展型 - 平板/桌面 (> 840dp) */
    EXPANDED
}

/**
 * 响应式尺寸配置
 *
 * 根据屏幕尺寸提供不同的间距和尺寸值
 */
data class ResponsiveDimens(
    /** 页面水平内边距 */
    val screenPadding: Dp,

    /** 列表项内边距 */
    val listItemPadding: Dp,

    /** 封面尺寸 */
    val coverSize: Dp,

    /** 迷你播放栏封面尺寸 */
    val miniPlayerCoverSize: Dp,

    /** 迷你播放栏高度 */
    val miniPlayerHeight: Dp,

    /** 按钮内边距 */
    val buttonPadding: Dp,

    /** 最大内容宽度（用于大屏居中） */
    val maxContentWidth: Dp
)

/** 紧凑型屏幕尺寸配置（手机） */
val CompactDimens = ResponsiveDimens(
    screenPadding = 24.dp,
    listItemPadding = 12.dp,
    coverSize = 56.dp,
    miniPlayerCoverSize = 72.dp,
    miniPlayerHeight = 114.dp,
    buttonPadding = 16.dp,
    maxContentWidth = Dp.Infinity
)

/** 中等型屏幕尺寸配置（大手机/小平板） */
val MediumDimens = ResponsiveDimens(
    screenPadding = 32.dp,
    listItemPadding = 16.dp,
    coverSize = 64.dp,
    miniPlayerCoverSize = 80.dp,
    miniPlayerHeight = 120.dp,
    buttonPadding = 20.dp,
    maxContentWidth = 600.dp
)

/** 扩展型屏幕尺寸配置（平板/桌面） */
val ExpandedDimens = ResponsiveDimens(
    screenPadding = 48.dp,
    listItemPadding = 20.dp,
    coverSize = 72.dp,
    miniPlayerCoverSize = 88.dp,
    miniPlayerHeight = 128.dp,
    buttonPadding = 24.dp,
    maxContentWidth = 840.dp
)

/** CompositionLocal 用于提供响应式尺寸 */
val LocalResponsiveDimens = compositionLocalOf { CompactDimens }

/** CompositionLocal 用于提供屏幕尺寸类型 */
val LocalScreenSize = compositionLocalOf { ScreenSize.COMPACT }

/**
 * 计算当前屏幕尺寸类型
 */
@Composable
fun rememberScreenSize(): ScreenSize {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    return when {
        screenWidth < 600.dp -> ScreenSize.COMPACT
        screenWidth < 840.dp -> ScreenSize.MEDIUM
        else -> ScreenSize.EXPANDED
    }
}

/**
 * 根据屏幕尺寸获取响应式尺寸配置
 */
@Composable
fun rememberResponsiveDimens(): ResponsiveDimens {
    val screenSize = rememberScreenSize()
    return when (screenSize) {
        ScreenSize.COMPACT -> CompactDimens
        ScreenSize.MEDIUM -> MediumDimens
        ScreenSize.EXPANDED -> ExpandedDimens
    }
}

/**
 * 计算 WindowSizeClass（需要 Activity 上下文）
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun calculateWindowSizeClassCompat(): WindowSizeClass? {
    val context = LocalContext.current
    return if (context is Activity) {
        calculateWindowSizeClass(context)
    } else {
        null
    }
}

/**
 * 根据 WindowSizeClass 获取宽度分类
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun rememberWidthSizeClass(): WindowWidthSizeClass {
    val windowSizeClass = calculateWindowSizeClassCompat()
    return windowSizeClass?.widthSizeClass ?: WindowWidthSizeClass.Compact
}

/**
 * 根据 WindowSizeClass 获取高度分类
 */
@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
fun rememberHeightSizeClass(): WindowHeightSizeClass {
    val windowSizeClass = calculateWindowSizeClassCompat()
    return windowSizeClass?.heightSizeClass ?: WindowHeightSizeClass.Medium
}

/**
 * 响应式数值选择器
 *
 * @param compact 紧凑型屏幕的值
 * @param medium 中等型屏幕的值
 * @param expanded 扩展型屏幕的值
 */
@Composable
fun <T> responsiveValue(
    compact: T,
    medium: T = compact,
    expanded: T = medium
): T {
    val screenSize = rememberScreenSize()
    return when (screenSize) {
        ScreenSize.COMPACT -> compact
        ScreenSize.MEDIUM -> medium
        ScreenSize.EXPANDED -> expanded
    }
}
