package com.musicplayer.app.ui.player

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.pointer.consumeAllChanges
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import coil3.compose.AsyncImage
import com.musicplayer.app.data.model.PlayMode
import com.musicplayer.app.ui.components.HomeIndicator
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.SplashGradientEnd
import com.musicplayer.app.ui.theme.SplashGradientStart
import com.musicplayer.app.ui.theme.Typography
import com.musicplayer.app.utils.TimeUtils

// 播放主页专用颜色
private val PlayerGradientStart = Color(0xFF1A2A3A)
private val PlayerGradientEnd = Color(0xFF0D1520)
private val PlayerTextPrimary = Color.White
private val PlayerTextSecondary = Color(0x80FFFFFF)
private val PlayerIconPrimary = Color.White
private val PlayerIconSecondary = Color(0x80FFFFFF)
private val PlayerProgressBackground = Color(0x33FFFFFF)
private val PlayerProgressFill = Color.White

/**
 * 播放主页
 *
 * 展示当前播放歌曲的封面、信息、控制和进度
 */
@Composable
fun PlayerScreen(
    viewModel: PlayerViewModel,
    onNavigateBack: () -> Unit = {},
    onNavigateToQueue: () -> Unit = {}
) {
    val playerState by viewModel.playerState.collectAsState()

    // 本地进度状态（用于拖动时实时更新）
    var isDragging by remember { mutableFloatStateOf(0f) }
    var localProgress by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(PlayerGradientStart, PlayerGradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // 导航栏（右上角改为播放队列按钮）
            PlayerNavBar(
                onBackClick = onNavigateBack,
                onQueueClick = onNavigateToQueue
            )

            // 封面区域
            CoverSection(
                coverUrl = playerState.currentMusic?.coverPath,
                title = playerState.currentMusic?.title ?: "未知歌曲",
                artist = playerState.currentMusic?.artist ?: "未知歌手",
                modifier = Modifier.weight(1f)
            )

            // 播放模式区域（三个独立按钮）
            PlayModeSection(
                currentMode = playerState.playMode,
                onSetPlayMode = viewModel::setPlayMode
            )

            // 进度条区域
            ProgressSection(
                progress = if (isDragging > 0f) localProgress else playerState.progress,
                currentPosition = if (isDragging > 0f) {
                    (localProgress * playerState.duration).toLong()
                } else {
                    playerState.currentPosition
                },
                duration = playerState.duration,
                onProgressChange = { progress ->
                    localProgress = progress
                    isDragging = 1f
                },
                onProgressChangeFinished = {
                    viewModel.seekToProgress(localProgress)
                    isDragging = 0f
                }
            )

            // 播放控制区域
            ControlsSection(
                isPlaying = playerState.isPlaying,
                onPreviousClick = viewModel::previous,
                onPlayPauseClick = viewModel::togglePlayPause,
                onNextClick = viewModel::next
            )

            // Home Indicator
            HomeIndicator(
                modifier = Modifier.padding(
                    top = Dimens.Spacing2xl,
                    bottom = Dimens.SpacingLg
                ),
                color = PlayerTextSecondary
            )
        }
    }
}

/**
 * 播放主页导航栏
 */
@Composable
private fun PlayerNavBar(
    onBackClick: () -> Unit,
    onQueueClick: () -> Unit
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
                tint = PlayerIconPrimary
            )
        }

        // 标题
        Text(
            text = "正在播放",
            style = Typography.bodyMedium,
            color = PlayerTextSecondary
        )

        // 播放队列按钮
        IconButton(
            onClick = onQueueClick,
            modifier = Modifier.size(Dimens.Icon2xl)
        ) {
            Icon(
                painter = painterResource(id = AppIcons.QueueMusic),
                contentDescription = "播放队列",
                modifier = Modifier.size(Dimens.IconSm),
                tint = PlayerIconPrimary
            )
        }
    }
}

/**
 * 封面区域
 */
@Composable
private fun CoverSection(
    coverUrl: String?,
    title: String,
    artist: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // 封面图片
        Box(
            modifier = Modifier
                .size(280.dp)
                .shadow(
                    elevation = 20.dp,
                    shape = RoundedCornerShape(Dimens.Radius3xl),
                    spotColor = Color(0x80000000)
                )
        ) {
            if (coverUrl != null) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = "封面",
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(Dimens.Radius3xl)),
                    contentScale = ContentScale.Crop
                )
            } else {
                // 默认封面
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .clip(RoundedCornerShape(Dimens.Radius3xl))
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
                        modifier = Modifier.size(80.dp),
                        tint = PlayerTextSecondary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(Dimens.Spacing2xl))

        // 歌曲标题
        Text(
            text = title,
            style = Typography.headlineMedium,
            color = PlayerTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSm))

        // 歌手名
        Text(
            text = artist,
            style = Typography.bodyLarge,
            color = PlayerTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * 播放模式区域 - 三个独立按钮
 */
@Composable
private fun PlayModeSection(
    currentMode: PlayMode,
    onSetPlayMode: (PlayMode) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl, vertical = Dimens.SpacingLg),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 列表循环按钮
        PlayModeButton(
            icon = AppIcons.Repeat,
            contentDescription = "列表循环",
            isActive = currentMode == PlayMode.LOOP_ALL,
            onClick = { onSetPlayMode(PlayMode.LOOP_ALL) }
        )

        Spacer(modifier = Modifier.width(Dimens.Spacing2xl))

        // 单曲循环按钮
        PlayModeButton(
            icon = AppIcons.RepeatOne,
            contentDescription = "单曲循环",
            isActive = currentMode == PlayMode.LOOP_ONE,
            onClick = { onSetPlayMode(PlayMode.LOOP_ONE) }
        )

        Spacer(modifier = Modifier.width(Dimens.Spacing2xl))

        // 随机播放按钮
        PlayModeButton(
            icon = AppIcons.Shuffle,
            contentDescription = "随机播放",
            isActive = currentMode == PlayMode.SHUFFLE,
            onClick = { onSetPlayMode(PlayMode.SHUFFLE) }
        )
    }
}

/**
 * 播放模式单个按钮
 */
@Composable
private fun PlayModeButton(
    icon: Int,
    contentDescription: String,
    isActive: Boolean,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        modifier = Modifier
            .size(44.dp)
            .then(
                if (isActive) {
                    Modifier.background(
                        color = Color(0x1AFFFFFF),
                        shape = RoundedCornerShape(Dimens.RadiusLg)
                    )
                } else {
                    Modifier
                }
            )
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(Dimens.IconSm),
            tint = if (isActive) PlayerIconPrimary else PlayerIconSecondary
        )
    }
}

/**
 * 进度条区域
 */
@Composable
private fun ProgressSection(
    progress: Float,
    currentPosition: Long,
    duration: Long,
    onProgressChange: (Float) -> Unit,
    onProgressChangeFinished: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl)
    ) {
        ProgressSlider(
            progress = progress,
            onProgressChange = onProgressChange,
            onProgressChangeFinished = onProgressChangeFinished,
            modifier = Modifier.fillMaxWidth()
        )

        // 时间显示
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = TimeUtils.formatDuration(currentPosition),
                style = Typography.labelSmall,
                color = PlayerTextSecondary
            )
            Text(
                text = TimeUtils.formatDuration(duration),
                style = Typography.labelSmall,
                color = PlayerTextSecondary
            )
        }
    }
}

@Composable
private fun ProgressSlider(
    progress: Float,
    onProgressChange: (Float) -> Unit,
    onProgressChangeFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clampedProgress = progress.coerceIn(0f, 1f)
    val layoutDirection = LocalLayoutDirection.current
    val trackHeight = Dimens.PlayerProgressTrackHeight
    val thumbSize = Dimens.PlayerProgressThumbSize
    val minTouchHeight = if (Dimens.MinTouchTarget > thumbSize) Dimens.MinTouchTarget else thumbSize
    val density = LocalDensity.current
    val thumbRadiusPx = with(density) { thumbSize.toPx() / 2f }
    val trackHeightPx = with(density) { trackHeight.toPx() }
    val onProgressChangeState by rememberUpdatedState(onProgressChange)
    val onProgressChangeFinishedState by rememberUpdatedState(onProgressChangeFinished)

    fun positionToProgress(x: Float, width: Float): Float {
        val trackStart = thumbRadiusPx
        val trackEnd = (width - thumbRadiusPx).coerceAtLeast(trackStart)
        val trackWidth = (trackEnd - trackStart).coerceAtLeast(1f)
        val raw = if (layoutDirection == LayoutDirection.Rtl) {
            (trackEnd - x) / trackWidth
        } else {
            (x - trackStart) / trackWidth
        }
        return raw.coerceIn(0f, 1f)
    }

    Box(
        modifier = modifier
            .height(minTouchHeight)
            .semantics(mergeDescendants = true) {
                progressBarRangeInfo = ProgressBarRangeInfo(clampedProgress, 0f..1f)
                setProgress { targetValue ->
                    val newProgress = targetValue.coerceIn(0f, 1f)
                    onProgressChangeState(newProgress)
                    onProgressChangeFinishedState()
                    true
                }
            }
            .pointerInput(layoutDirection, thumbRadiusPx) {
                detectTapGestures { offset ->
                    val newProgress = positionToProgress(offset.x, size.width.toFloat())
                    onProgressChangeState(newProgress)
                    onProgressChangeFinishedState()
                }
            }
            .pointerInput(layoutDirection, thumbRadiusPx) {
                detectDragGestures(
                    onDragStart = { offset ->
                        val newProgress = positionToProgress(offset.x, size.width.toFloat())
                        onProgressChangeState(newProgress)
                    },
                    onDrag = { change, _ ->
                        val newProgress = positionToProgress(change.position.x, size.width.toFloat())
                        onProgressChangeState(newProgress)
                        change.consumeAllChanges()
                    },
                    onDragEnd = { onProgressChangeFinishedState() },
                    onDragCancel = { onProgressChangeFinishedState() }
                )
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val trackStart = thumbRadiusPx
            val trackEnd = (size.width - thumbRadiusPx).coerceAtLeast(trackStart)
            val trackWidth = (trackEnd - trackStart).coerceAtLeast(0f)
            val centerY = size.height / 2f
            val trackTop = centerY - trackHeightPx / 2f

            if (trackWidth <= 0f) return@Canvas

            drawRoundRect(
                color = PlayerProgressBackground,
                topLeft = Offset(trackStart, trackTop),
                size = Size(trackWidth, trackHeightPx),
                cornerRadius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
            )

            val thumbX = if (layoutDirection == LayoutDirection.Rtl) {
                trackEnd - clampedProgress * trackWidth
            } else {
                trackStart + clampedProgress * trackWidth
            }
            val activeStart = if (layoutDirection == LayoutDirection.Rtl) thumbX else trackStart
            val activeWidth = if (layoutDirection == LayoutDirection.Rtl) trackEnd - thumbX else thumbX - trackStart

            if (activeWidth > 0f) {
                drawRoundRect(
                    color = PlayerProgressFill,
                    topLeft = Offset(activeStart, trackTop),
                    size = Size(activeWidth, trackHeightPx),
                    cornerRadius = CornerRadius(trackHeightPx / 2f, trackHeightPx / 2f)
                )
            }

            drawCircle(
                color = PlayerProgressFill,
                radius = thumbRadiusPx,
                center = Offset(thumbX, centerY)
            )
        }
    }
}

/**
 * 播放控制区域
 */
@Composable
private fun ControlsSection(
    isPlaying: Boolean,
    onPreviousClick: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl, vertical = Dimens.SpacingLg),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 上一曲
        IconButton(
            onClick = onPreviousClick,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                painter = painterResource(id = AppIcons.SkipPrevious),
                contentDescription = "上一曲",
                modifier = Modifier.size(28.dp),
                tint = PlayerIconSecondary
            )
        }

        Spacer(modifier = Modifier.width(Dimens.Spacing2xl))

        // 播放/暂停
        IconButton(
            onClick = onPlayPauseClick,
            modifier = Modifier
                .size(72.dp)
                .background(PlayerTextPrimary, CircleShape)
        ) {
            Icon(
                painter = painterResource(id = if (isPlaying) AppIcons.Pause else AppIcons.PlayArrow),
                contentDescription = if (isPlaying) "暂停" else "播放",
                modifier = Modifier.size(32.dp),
                tint = PlayerGradientEnd
            )
        }

        Spacer(modifier = Modifier.width(Dimens.Spacing2xl))

        // 下一曲
        IconButton(
            onClick = onNextClick,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                painter = painterResource(id = AppIcons.SkipNext),
                contentDescription = "下一曲",
                modifier = Modifier.size(28.dp),
                tint = PlayerIconSecondary
            )
        }
    }
}
