package com.musicplayer.app.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * 音乐播放器颜色定义
 */

// ==================== 主色 ====================
/** 深色主色 - 用于按钮、文字、图标 */
val Primary = Color(0xFF171C26)

/** 白色主色 - 用于背景、深色主题文字 */
val OnPrimary = Color(0xFFFFFFFF)

// ==================== 高亮色 ====================
/** 播放状态高亮色 - 绿色 */
val Accent = Color(0xFF22D453)

/** 错误色 - 删除、警告 */
val Error = Color(0xFFFF4757)

// ==================== 背景色 ====================
/** 页面背景 - 白色 */
val Background = Color(0xFFFFFFFF)

/** 页面背景 - 浅灰 */
val BackgroundGray = Color(0xFFF5F5F7)

/** 卡片/表面背景 */
val Surface = Color(0xFFFFFFFF)

/** 输入框/搜索框背景 - 5%透明度的深色 */
val SurfaceVariant = Color(0x0D171C26)  // rgba(23, 28, 38, 0.05)

/** 迷你播放栏背景 - 深色半透明 */
val MiniPlayerBackground = Color(0xF2091E2A)  // rgba(9, 30, 42, 0.95)

/** 启动页渐变起始色 */
val SplashGradientStart = Color(0xFF171C26)

/** 启动页渐变结束色 */
val SplashGradientEnd = Color(0xFF2D3A4A)

// ==================== 文字颜色 ====================
/** 主要文字颜色 */
val TextPrimary = Color(0xFF171C26)

/** 次要文字颜色 - 50%透明度 */
val TextSecondary = Color(0x80171C26)  // opacity: 0.5

/** 提示文字颜色 - 30%透明度 */
val TextHint = Color(0x4D171C26)  // opacity: 0.3

/** 深色背景上的主要文字 */
val TextOnDark = Color(0xFFFFFFFF)

/** 深色背景上的次要文字 */
val TextOnDarkSecondary = Color(0x80FFFFFF)  // opacity: 0.5

// ==================== 边框/分隔线 ====================
/** 输入框边框 - 10%透明度 */
val Border = Color(0x1A171C26)  // rgba(23, 28, 38, 0.1)

/** 输入框获焦边框 */
val BorderFocused = Color(0xFF171C26)

/** 轮廓按钮边框 - 20%透明度 */
val BorderOutline = Color(0x33171C26)  // rgba(23, 28, 38, 0.2)

/** 分隔线 - 8%透明度 */
val Divider = Color(0x14171C26)  // rgba(23, 28, 38, 0.08)

// ==================== 图标颜色 ====================
/** 图标主色 */
val IconPrimary = Color(0xFF171C26)

/** 图标次要色 - 50%透明度 */
val IconSecondary = Color(0x80171C26)

/** 深色背景上的图标 */
val IconOnDark = Color(0xFFFFFFFF)

// ==================== 按钮颜色 ====================
/** 主按钮背景 */
val ButtonPrimary = Color(0xFF171C26)

/** 主按钮文字 */
val ButtonPrimaryText = Color(0xFFFFFFFF)

/** 次要按钮背景 */
val ButtonSecondary = Color(0x0D171C26)

/** 次要按钮文字 */
val ButtonSecondaryText = Color(0xFF171C26)

// ==================== 阴影 ====================
/** 卡片阴影 - 8%透明度 */
val CardShadow = Color(0x14171C26)

/** 封面阴影 */
val CoverShadow = Color(0x4D333534)  // rgba(51, 53, 52, 0.3)

// ==================== 特殊状态 ====================
/** 按压状态背景 */
val Pressed = Color(0x08171C26)  // rgba(23, 28, 38, 0.03)

/** 复选框边框 */
val CheckboxBorder = Color(0x33171C26)  // rgba(23, 28, 38, 0.2)

/** 拖拽手柄 */
val DragHandle = Color(0x4D171C26)  // opacity: 0.3
