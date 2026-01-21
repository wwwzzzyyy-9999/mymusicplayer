package com.musicplayer.app.ui.queue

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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.musicplayer.app.data.model.Music
import com.musicplayer.app.ui.components.MiniPlayer
import com.musicplayer.app.ui.theme.Accent
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Background
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.DragHandle
import com.musicplayer.app.ui.theme.Error
import com.musicplayer.app.ui.theme.IconPrimary
import com.musicplayer.app.ui.theme.SplashGradientEnd
import com.musicplayer.app.ui.theme.SplashGradientStart
import com.musicplayer.app.ui.theme.TextHint
import com.musicplayer.app.ui.theme.TextPrimary
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography
import com.musicplayer.app.utils.TimeUtils
import androidx.compose.foundation.lazy.rememberLazyListState
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState

/**
 * 播放队列页
 *
 * 展示当前播放列表，支持拖拽排序和移除歌曲
 */
@Composable
fun QueueScreen(
    viewModel: QueueViewModel,
    onNavigateBack: () -> Unit = {},
    onNavigateToPlayer: () -> Unit = {}
) {
    val playerState by viewModel.playerState.collectAsState()

    // 队列列表（排除当前播放的歌曲）
    val upNextQueue = remember(playerState.queue, playerState.currentIndex) {
        if (playerState.currentIndex >= 0 && playerState.currentIndex < playerState.queue.size) {
            playerState.queue.filterIndexed { index, _ -> index != playerState.currentIndex }
        } else {
            playerState.queue
        }
    }

    // Reorderable 状态
    val lazyListState = rememberLazyListState()
    val reorderableLazyListState = rememberReorderableLazyListState(lazyListState) { from, to ->
        // 计算实际索引（考虑当前播放的歌曲被排除）
        val actualFromIndex = getActualIndex(from.index, playerState.currentIndex)
        val actualToIndex = getActualIndex(to.index, playerState.currentIndex)
        viewModel.moveQueueItem(actualFromIndex, actualToIndex)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 头部区域
            QueueHeader(
                onBackClick = onNavigateBack,
                onClearClick = viewModel::clearQueue
            )

            // 正在播放区域
            if (playerState.currentMusic != null) {
                NowPlayingSection(
                    music = playerState.currentMusic!!,
                    isPlaying = playerState.isPlaying
                )
            }

            // 队列列表
            Column(modifier = Modifier.weight(1f)) {
                // 队列头部
                QueueListHeader(
                    count = upNextQueue.size
                )

                // 队列列表
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = Dimens.MiniPlayerHeight + Dimens.SpacingLg)
                ) {
                    itemsIndexed(
                        items = upNextQueue,
                        key = { _, music -> music.id }
                    ) { index, music ->
                        ReorderableItem(
                            state = reorderableLazyListState,
                            key = music.id
                        ) { isDragging ->
                            val actualIndex = getActualIndex(index, playerState.currentIndex)
                            QueueItem(
                                music = music,
                                isDragging = isDragging,
                                onRemoveClick = { viewModel.removeFromQueue(actualIndex) },
                                onClick = { viewModel.playIndex(actualIndex) },
                                modifier = Modifier.draggableHandle()
                            )
                        }
                    }
                }
            }
        }

        // 迷你播放栏
        if (playerState.currentMusic != null) {
            MiniPlayer(
                title = playerState.currentMusic?.title ?: "",
                artist = playerState.currentMusic?.artist ?: "",
                coverUrl = playerState.currentMusic?.coverPath,
                isPlaying = playerState.isPlaying,
                onPlayPauseClick = viewModel::togglePlayPause,
                onNextClick = viewModel::next,
                onClick = onNavigateToPlayer,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

/**
 * 计算实际索引
 *
 * 因为显示时排除了当前播放的歌曲，需要转换回实际索引
 */
private fun getActualIndex(displayIndex: Int, currentPlayingIndex: Int): Int {
    return if (displayIndex >= currentPlayingIndex) {
        displayIndex + 1
    } else {
        displayIndex
    }
}

/**
 * 队列页头部
 */
@Composable
private fun QueueHeader(
    onBackClick: () -> Unit,
    onClearClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl, vertical = Dimens.SpacingMd),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 返回按钮
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(Dimens.Icon2xl)
        ) {
            Icon(
                painter = painterResource(id = AppIcons.ArrowBack),
                contentDescription = "返回",
                modifier = Modifier.size(Dimens.IconSm),
                tint = IconPrimary
            )
        }

        // 标题
        Text(
            text = "当前播放列表",
            style = Typography.titleMedium,
            color = TextPrimary
        )

        // 清空按钮
        Text(
            text = "清空",
            style = Typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.clickable(onClick = onClearClick)
        )
    }
}

/**
 * 正在播放区域
 */
@Composable
private fun NowPlayingSection(
    music: Music,
    isPlaying: Boolean
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingLg)
            .clip(RoundedCornerShape(Dimens.RadiusXl))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Accent.copy(alpha = 0.1f),
                        Accent.copy(alpha = 0.05f)
                    )
                )
            )
            .padding(Dimens.SpacingLg)
    ) {
        Column {
            // 标签
            Text(
                text = "正在播放",
                style = Typography.labelSmall,
                color = Accent,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(Dimens.SpacingMd))

            // 歌曲信息
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 封面
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(Dimens.RadiusMd),
                            spotColor = Accent.copy(alpha = 0.2f)
                        )
                ) {
                    if (music.coverPath != null) {
                        AsyncImage(
                            model = music.coverPath,
                            contentDescription = "封面",
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(Dimens.RadiusMd)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .clip(RoundedCornerShape(Dimens.RadiusMd))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(SplashGradientStart, SplashGradientEnd)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                painter = painterResource(id = AppIcons.MusicNote),
                                contentDescription = null,
                                modifier = Modifier.size(24.dp),
                                tint = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(Dimens.SpacingMdLg))

                // 歌曲信息
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = music.title,
                        style = Typography.bodyLarge,
                        color = Accent,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(Dimens.SpacingXxs))
                    Text(
                        text = "${music.artist} · ${TimeUtils.formatDuration(music.duration)}",
                        style = Typography.bodySmall,
                        color = Accent.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // 音波动画
                if (isPlaying) {
                    SoundWaveIndicator()
                }
            }
        }
    }
}

/**
 * 音波动画指示器
 */
@Composable
private fun SoundWaveIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "soundwave")

    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
        modifier = Modifier.height(20.dp)
    ) {
        repeat(4) { index ->
            val animatedHeight by infiniteTransition.animateFloat(
                initialValue = 4f,
                targetValue = 20f,
                animationSpec = infiniteRepeatable(
                    animation = tween(
                        durationMillis = 500,
                        easing = LinearEasing,
                        delayMillis = index * 100
                    ),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "bar$index"
            )

            Box(
                modifier = Modifier
                    .width(3.dp)
                    .height(animatedHeight.dp)
                    .background(
                        color = Accent,
                        shape = RoundedCornerShape(1.dp)
                    )
            )
        }
    }
}

/**
 * 队列列表头部
 */
@Composable
private fun QueueListHeader(
    count: Int
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = Dimens.SpacingXxl,
                vertical = Dimens.SpacingMd
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "接下来播放",
            style = Typography.bodyMedium,
            color = TextHint,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "$count 首歌曲",
            style = Typography.bodyMedium,
            color = TextHint
        )
    }
}

/**
 * 队列项
 */
@Composable
private fun QueueItem(
    music: Music,
    isDragging: Boolean,
    onRemoveClick: () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isDragging) {
                    Modifier
                        .shadow(
                            elevation = 4.dp,
                            shape = RoundedCornerShape(Dimens.RadiusLg)
                        )
                        .background(Background)
                } else {
                    Modifier
                }
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = Dimens.SpacingXxl,
                vertical = Dimens.SpacingMd
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 拖拽手柄
        Box(
            modifier = modifier.size(Dimens.IconSm),
            contentAlignment = Alignment.Center
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .width(16.dp)
                            .height(2.dp)
                            .background(
                                color = DragHandle,
                                shape = RoundedCornerShape(1.dp)
                            )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(Dimens.SpacingMd))

        // 封面
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(Dimens.RadiusSm))
        ) {
            if (music.coverPath != null) {
                AsyncImage(
                    model = music.coverPath,
                    contentDescription = "封面",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(SplashGradientStart, SplashGradientEnd)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = AppIcons.MusicNote),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = Color.White.copy(alpha = 0.5f)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.width(Dimens.SpacingMd))

        // 歌曲信息
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = music.title,
                style = Typography.bodyMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = "${music.artist} · ${TimeUtils.formatDuration(music.duration)}",
                style = Typography.bodySmall,
                color = TextHint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 删除按钮
        IconButton(
            onClick = onRemoveClick,
            modifier = Modifier.size(Dimens.IconXl)
        ) {
            Icon(
                painter = painterResource(id = AppIcons.Close),
                contentDescription = "移除",
                modifier = Modifier.size(Dimens.IconXs),
                tint = Error.copy(alpha = 0.6f)
            )
        }
    }
}
