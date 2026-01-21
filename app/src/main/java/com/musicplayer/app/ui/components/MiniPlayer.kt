package com.musicplayer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.IconOnDark
import com.musicplayer.app.ui.theme.MiniPlayerBackground
import com.musicplayer.app.ui.theme.SplashGradientEnd
import com.musicplayer.app.ui.theme.SplashGradientStart
import com.musicplayer.app.ui.theme.TextOnDark
import com.musicplayer.app.ui.theme.TextOnDarkSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 迷你播放栏
 *
 * 底部常驻播放控制条
 */
@Composable
fun MiniPlayer(
    title: String,
    artist: String,
    coverUrl: String?,
    isPlaying: Boolean,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.MiniPlayerHeight)
            .background(MiniPlayerBackground)
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = Dimens.SpacingXxl),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 封面
            MiniPlayerCover(
                coverUrl = coverUrl,
                modifier = Modifier.size(Dimens.MiniPlayerCoverSize)
            )

            Spacer(modifier = Modifier.width(Dimens.SpacingMdLg))

            // 歌曲信息
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXs)
            ) {
                Text(
                    text = title,
                    style = Typography.titleSmall,
                    color = TextOnDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = artist,
                    style = Typography.bodySmall,
                    color = TextOnDarkSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // 播放控制
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingXl),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 下一曲
                IconButton(
                    onClick = onNextClick,
                    modifier = Modifier.size(Dimens.IconXl)
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.SkipNext),
                        contentDescription = "下一曲",
                        modifier = Modifier.size(Dimens.IconMd),
                        tint = IconOnDark
                    )
                }

                // 播放/暂停
                IconButton(
                    onClick = onPlayPauseClick,
                    modifier = Modifier.size(Dimens.IconXl)
                ) {
                    Icon(
                        painter = painterResource(id = if (isPlaying) AppIcons.Pause else AppIcons.PlayArrow),
                        contentDescription = if (isPlaying) "暂停" else "播放",
                        modifier = Modifier.size(30.dp),
                        tint = IconOnDark
                    )
                }
            }
        }

        // Home Indicator
        HomeIndicator(
            modifier = Modifier.padding(bottom = Dimens.SpacingSm)
        )
    }
}

/**
 * 迷你播放栏封面
 *
 * 带阴影效果，1:1 正方形
 */
@Composable
fun MiniPlayerCover(
    coverUrl: String?,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .aspectRatio(1f) // 确保 1:1 比例
            .shadow(
                elevation = Dimens.CoverElevation,
                shape = RoundedCornerShape(Dimens.RadiusSm),
                spotColor = Color(0x4D333534)
            )
    ) {
        if (coverUrl != null) {
            AsyncImage(
                model = coverUrl,
                contentDescription = "封面",
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(Dimens.RadiusSm)),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(Dimens.RadiusSm))
                    .background(
                        brush = androidx.compose.ui.graphics.Brush.linearGradient(
                            colors = listOf(
                                SplashGradientStart,
                                SplashGradientEnd
                            )
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = AppIcons.MusicNote),
                    contentDescription = null,
                    modifier = Modifier.size(Dimens.IconSm),
                    tint = TextOnDarkSecondary
                )
            }
        }
    }
}

/**
 * Home Indicator
 *
 * iOS 风格底部指示条
 */
@Composable
fun HomeIndicator(
    modifier: Modifier = Modifier,
    color: Color = TextOnDarkSecondary
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(Dimens.HomeIndicatorWidth)
                .height(Dimens.HomeIndicatorHeight)
                .background(
                    color = color,
                    shape = RoundedCornerShape(100.dp)
                )
        )
    }
}
