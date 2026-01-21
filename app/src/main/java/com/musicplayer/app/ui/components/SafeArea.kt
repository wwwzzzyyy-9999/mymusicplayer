package com.musicplayer.app.ui.components

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemBars
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 安全区域工具
 *
 * 处理刘海屏、圆角、手势导航区域、键盘遮挡等
 */
object SafeArea {

    /**
     * 获取状态栏高度
     */
    @Composable
    fun statusBarHeight(): Dp {
        return WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    }

    /**
     * 获取导航栏高度
     */
    @Composable
    fun navigationBarHeight(): Dp {
        return WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    }

    /**
     * 获取刘海区域高度
     */
    @Composable
    fun displayCutoutHeight(): Dp {
        return WindowInsets.displayCutout.asPaddingValues().calculateTopPadding()
    }

    /**
     * 获取键盘高度
     */
    @Composable
    fun imeHeight(): Dp {
        return WindowInsets.ime.asPaddingValues().calculateBottomPadding()
    }

    /**
     * 获取安全绘制区域内边距
     */
    @Composable
    fun safeDrawingPadding(): PaddingValues {
        return WindowInsets.safeDrawing.asPaddingValues()
    }

    /**
     * 获取系统栏内边距（状态栏 + 导航栏）
     */
    @Composable
    fun systemBarsPadding(): PaddingValues {
        return WindowInsets.systemBars.asPaddingValues()
    }

    /**
     * 获取顶部安全区域高度（状态栏 + 刘海）
     */
    @Composable
    fun topSafeHeight(): Dp {
        val statusBar = statusBarHeight()
        val cutout = displayCutoutHeight()
        return maxOf(statusBar, cutout)
    }

    /**
     * 获取底部安全区域高度（导航栏或键盘）
     */
    @Composable
    fun bottomSafeHeight(): Dp {
        val navBar = navigationBarHeight()
        val ime = imeHeight()
        return maxOf(navBar, ime)
    }

    /**
     * 检查键盘是否显示
     */
    @Composable
    fun isKeyboardVisible(): Boolean {
        return imeHeight() > 0.dp
    }
}

/**
 * WindowInsets 扩展：获取 WindowInsets 为 Dp 值
 */
@Composable
fun WindowInsets.topDp(): Dp = asPaddingValues().calculateTopPadding()

@Composable
fun WindowInsets.bottomDp(): Dp = asPaddingValues().calculateBottomPadding()

@Composable
fun WindowInsets.startDp(): Dp = with(LocalDensity.current) {
    getLeft(this, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp()
}

@Composable
fun WindowInsets.endDp(): Dp = with(LocalDensity.current) {
    getRight(this, androidx.compose.ui.unit.LayoutDirection.Ltr).toDp()
}

/**
 * 安全区域 Column
 *
 * 自动处理状态栏和导航栏的内边距
 *
 * @param modifier 修饰符
 * @param darkIcons 是否使用深色状态栏图标（浅色背景使用 true，深色背景使用 false）
 * @param content 内容
 */
@Composable
fun SafeAreaColumn(
    modifier: Modifier = Modifier,
    darkIcons: Boolean = true,
    content: @Composable androidx.compose.foundation.layout.ColumnScope.() -> Unit
) {
    val topPadding = SafeArea.topSafeHeight()
    val bottomPadding = SafeArea.bottomSafeHeight()

    androidx.compose.foundation.layout.Column(
        modifier = modifier.padding(top = topPadding, bottom = bottomPadding),
        content = content
    )
}
