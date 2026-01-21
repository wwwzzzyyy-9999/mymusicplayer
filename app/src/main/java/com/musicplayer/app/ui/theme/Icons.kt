package com.musicplayer.app.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.painterResource
import com.musicplayer.app.R

/**
 * 应用图标资源
 *
 * 使用 XML drawable 图标
 */
object AppIcons {

    /** 专辑图标 */
    val Album: Int = R.drawable.ic_album

    /** 用户图标 */
    val Person: Int = R.drawable.ic_person

    /** 锁图标 */
    val Lock: Int = R.drawable.ic_lock

    /** 返回箭头图标 */
    val ArrowBack: Int = R.drawable.ic_arrow_back

    /** 音符图标 */
    val MusicNote: Int = R.drawable.ic_music_note

    /** 搜索图标 */
    val Search: Int = R.drawable.ic_search

    /** 显示密码图标 */
    val Visibility: Int = R.drawable.ic_visibility

    /** 隐藏密码图标 */
    val VisibilityOff: Int = R.drawable.ic_visibility_off

    /** 播放图标 */
    val PlayArrow: Int = R.drawable.ic_play_arrow

    /** 暂停图标 */
    val Pause: Int = R.drawable.ic_pause

    /** 下一曲图标 */
    val SkipNext: Int = R.drawable.ic_skip_next

    /** 上一曲图标 */
    val SkipPrevious: Int = R.drawable.ic_skip_previous

    /** 列表循环图标 */
    val Repeat: Int = R.drawable.ic_repeat

    /** 单曲循环图标 */
    val RepeatOne: Int = R.drawable.ic_repeat_one

    /** 随机播放图标 */
    val Shuffle: Int = R.drawable.ic_shuffle

    /** 低音量图标 */
    val VolumeLow: Int = R.drawable.ic_volume_low

    /** 高音量图标 */
    val VolumeHigh: Int = R.drawable.ic_volume_high

    /** 播放队列图标 */
    val QueueMusic: Int = R.drawable.ic_queue_music

    /** 关闭/删除图标 */
    val Close: Int = R.drawable.ic_close

    /** 下载/导入图标 */
    val Download: Int = R.drawable.ic_download

    /** 排序图标 */
    val Sort: Int = R.drawable.ic_sort

    /** 更多（垂直三点）图标 */
    val MoreVert: Int = R.drawable.ic_more_vert

    /** 信息图标 */
    val Info: Int = R.drawable.ic_info

    /** 添加文件图标 */
    val FileAdd: Int = R.drawable.ic_file_add

    /** 选中图标 */
    val Check: Int = R.drawable.ic_check

    /** 退出登录图标 */
    val Logout: Int = R.drawable.ic_logout
}

/**
 * 获取图标 Painter
 */
@Composable
fun appIconPainter(iconRes: Int): Painter = painterResource(id = iconRes)
