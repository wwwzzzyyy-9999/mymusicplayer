package com.musicplayer.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/**
 * 音乐播放器字体定义
 */

/** 应用字体族 - 使用系统默认字体（Android 上会使用 Noto Sans） */
val AppFontFamily = FontFamily.Default

/**
 * Material 3 字体配置
 */
val Typography = Typography(
    // ==================== Display ====================
    displayLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 2.sp  // 品牌名 letter-spacing: 2px
    ),

    // ==================== Headline ====================
    /** 页面大标题 - font-size: 28px, font-weight: 700 */
    headlineLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),

    /** 页面标题 - font-size: 24px, font-weight: 700 */
    headlineMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),

    /** 导航栏标题 - font-size: 18px, font-weight: 600 */
    headlineSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp
    ),

    // ==================== Title ====================
    /** 状态栏时间 - font-size: 17px, font-weight: 600 */
    titleLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 17.sp,
        lineHeight = 22.sp
    ),

    /** 列表标题/按钮文字 - font-size: 16px, font-weight: 500 */
    titleMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp
    ),

    /** 迷你播放栏标题 - font-size: 15px, font-weight: 500 */
    titleSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 15.sp,
        lineHeight = 20.sp
    ),

    // ==================== Body ====================
    /** 正文/输入框 - font-size: 16px, font-weight: 400 */
    bodyLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),

    /** 副标题 - font-size: 14px, font-weight: 400/500 */
    bodyMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),

    /** 迷你播放栏歌手 - font-size: 13px, font-weight: 500 */
    bodySmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),

    // ==================== Label ====================
    /** 标签/徽章 - font-size: 12px, font-weight: 500 */
    labelLarge = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),

    /** 输入框标签 - font-size: 14px, font-weight: 500 */
    labelMedium = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 18.sp
    ),

    /** 版本号/最小文字 - font-size: 12px */
    labelSmall = TextStyle(
        fontFamily = AppFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)
