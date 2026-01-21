package com.musicplayer.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.musicplayer.app.ui.theme.Accent
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.Error
import com.musicplayer.app.ui.theme.IconSecondary
import com.musicplayer.app.ui.theme.Pressed
import com.musicplayer.app.ui.theme.SplashGradientEnd
import com.musicplayer.app.ui.theme.SplashGradientStart
import com.musicplayer.app.ui.theme.TextPrimary
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 音乐列表项
 */
@Composable
fun MusicListItem(
    title: String,
    artist: String,
    duration: String,
    coverUrl: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isPlaying: Boolean = false,
    onMoreClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(if (isPlaying) Pressed else Color.Transparent)
            .padding(
                horizontal = Dimens.SpacingXxl,
                vertical = Dimens.SpacingMd
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 封面
        MusicCover(
            coverUrl = coverUrl,
            size = Dimens.ListCoverSize
        )

        Spacer(modifier = Modifier.width(Dimens.SpacingLg))

        // 信息区域
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXxs)
        ) {
            Text(
                text = title,
                style = Typography.titleMedium,
                color = if (isPlaying) Accent else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "$artist · $duration",
                style = Typography.bodyMedium,
                color = if (isPlaying) Accent.copy(alpha = 0.7f) else TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 播放中指示器或更多按钮
        if (isPlaying) {
            PlayingIndicator()
        } else if (onDeleteClick != null || onMoreClick != null) {
            Box {
                IconButton(
                    onClick = {
                        if (onDeleteClick != null) {
                            showMenu = true
                        } else {
                            onMoreClick?.invoke()
                        }
                    },
                    modifier = Modifier.size(Dimens.IconLg)
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "更多",
                        tint = IconSecondary
                    )
                }

                // 下拉菜单
                if (onDeleteClick != null) {
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSm)
                                ) {
                                    Icon(
                                        painter = painterResource(id = AppIcons.Close),
                                        contentDescription = null,
                                        modifier = Modifier.size(Dimens.IconXs),
                                        tint = Error
                                    )
                                    Text(
                                        text = "删除",
                                        style = Typography.bodyMedium,
                                        color = Error
                                    )
                                }
                            },
                            onClick = {
                                showMenu = false
                                onDeleteClick()
                            }
                        )
                    }
                }
            }
        }
    }
}

/**
 * 音乐封面
 */
@Composable
fun MusicCover(
    coverUrl: String?,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = Dimens.ListCoverSize
) {
    if (coverUrl != null) {
        AsyncImage(
            model = coverUrl,
            contentDescription = "封面",
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(Dimens.RadiusMd)),
            contentScale = ContentScale.Crop
        )
    } else {
        // 默认封面渐变背景
        Box(
            modifier = modifier
                .size(size)
                .clip(RoundedCornerShape(Dimens.RadiusMd))
                .background(
                    brush = androidx.compose.ui.graphics.Brush.linearGradient(
                        colors = listOf(
                            SplashGradientStart,
                            SplashGradientEnd
                        )
                    )
                )
        )
    }
}

/**
 * 播放中指示器（音波动画）
 */
@Composable
fun PlayingIndicator(
    modifier: Modifier = Modifier,
    color: Color = Accent
) {
    val infiniteTransition = rememberInfiniteTransition(label = "playing")

    Row(
        modifier = modifier.height(16.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        repeat(4) { index ->
            val delay = index * 100
            val height by infiniteTransition.animateFloat(
                initialValue = 4f,
                targetValue = 16f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 500,
                        delayMillis = delay,
                        easing = LinearEasing
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar$index"
            )

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(height.dp)
                    .background(
                        color = color,
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}
