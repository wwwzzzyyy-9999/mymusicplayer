package com.musicplayer.app.utils

import java.util.Locale
import java.util.concurrent.TimeUnit

/**
 * 时间格式化工具
 */
object TimeUtils {

    /**
     * 将毫秒转换为 mm:ss 格式
     *
     * @param millis 毫秒数
     * @return 格式化后的时间字符串 (如 "3:45")
     */
    fun formatDuration(millis: Long): String {
        if (millis < 0) return "0:00"

        val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(millis)
        val minutes = totalSeconds / 60
        val seconds = totalSeconds % 60

        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
    }

    /**
     * 将毫秒转换为 hh:mm:ss 格式（用于超长音频）
     *
     * @param millis 毫秒数
     * @return 格式化后的时间字符串 (如 "1:23:45")
     */
    fun formatDurationLong(millis: Long): String {
        if (millis < 0) return "0:00:00"

        val totalSeconds = TimeUnit.MILLISECONDS.toSeconds(millis)
        val hours = totalSeconds / 3600
        val minutes = (totalSeconds % 3600) / 60
        val seconds = totalSeconds % 60

        return if (hours > 0) {
            String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, seconds)
        } else {
            String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
        }
    }

    /**
     * 将秒转换为 mm:ss 格式
     *
     * @param seconds 秒数
     * @return 格式化后的时间字符串
     */
    fun formatSeconds(seconds: Long): String {
        return formatDuration(seconds * 1000)
    }

    /**
     * 格式化文件大小
     *
     * @param bytes 字节数
     * @return 格式化后的大小字符串 (如 "3.5 MB")
     */
    fun formatFileSize(bytes: Long): String {
        if (bytes < 0) return "0 B"

        val units = arrayOf("B", "KB", "MB", "GB")
        var size = bytes.toDouble()
        var unitIndex = 0

        while (size >= 1024 && unitIndex < units.size - 1) {
            size /= 1024
            unitIndex++
        }

        return if (unitIndex == 0) {
            String.format(Locale.getDefault(), "%.0f %s", size, units[unitIndex])
        } else {
            String.format(Locale.getDefault(), "%.1f %s", size, units[unitIndex])
        }
    }

    /**
     * 格式化相对时间（用于"最近播放"等场景）
     *
     * @param timestamp 时间戳（毫秒）
     * @return 相对时间字符串 (如 "刚刚", "5分钟前", "昨天")
     */
    fun formatRelativeTime(timestamp: Long): String {
        val now = System.currentTimeMillis()
        val diff = now - timestamp

        return when {
            diff < TimeUnit.MINUTES.toMillis(1) -> "刚刚"
            diff < TimeUnit.HOURS.toMillis(1) -> {
                val minutes = TimeUnit.MILLISECONDS.toMinutes(diff)
                "${minutes}分钟前"
            }
            diff < TimeUnit.DAYS.toMillis(1) -> {
                val hours = TimeUnit.MILLISECONDS.toHours(diff)
                "${hours}小时前"
            }
            diff < TimeUnit.DAYS.toMillis(2) -> "昨天"
            diff < TimeUnit.DAYS.toMillis(7) -> {
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                "${days}天前"
            }
            else -> {
                val days = TimeUnit.MILLISECONDS.toDays(diff)
                if (days < 30) {
                    "${days}天前"
                } else if (days < 365) {
                    "${days / 30}个月前"
                } else {
                    "${days / 365}年前"
                }
            }
        }
    }
}
