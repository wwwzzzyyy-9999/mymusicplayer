package com.musicplayer.app.ui.home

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.musicplayer.app.data.model.Music
import com.musicplayer.app.data.repository.MusicSortOrder
import com.musicplayer.app.ui.components.MiniPlayer
import com.musicplayer.app.ui.components.MusicListItem
import com.musicplayer.app.ui.components.PrimaryButton
import com.musicplayer.app.ui.components.SearchBar
import com.musicplayer.app.ui.theme.Accent
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Background
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.IconPrimary
import com.musicplayer.app.ui.theme.SurfaceVariant
import com.musicplayer.app.ui.theme.TextHint
import com.musicplayer.app.ui.theme.TextPrimary
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography
import com.musicplayer.app.utils.TimeUtils

/**
 * 音乐首页
 *
 * 展示本地音乐列表，支持搜索、排序、快捷播放
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToImport: () -> Unit = {},
    onNavigateToPlayer: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val playerState by viewModel.playerState.collectAsState()
    val sheetState = rememberModalBottomSheetState()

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
            HomeHeader(
                onImportClick = onNavigateToImport,
                onLogoutClick = { viewModel.logout(onLogout) }
            )

            // 搜索框
            SearchBar(
                value = uiState.searchQuery,
                onValueChange = viewModel::onSearchQueryChange,
                placeholder = "搜索本地音乐",
                modifier = Modifier.padding(horizontal = Dimens.SpacingXxl)
            )

            // 筛选排序区域
            FilterSection(
                musicCount = uiState.musicList.size,
                sortOrderText = viewModel.getSortOrderText(uiState.sortOrder),
                onSortClick = viewModel::showSortSheet
            )

            // 音乐列表或空状态
            if (uiState.musicList.isEmpty() && !uiState.isLoading) {
                EmptyState(
                    onImportClick = onNavigateToImport,
                    modifier = Modifier.weight(1f)
                )
            } else {
                MusicList(
                    musicList = uiState.musicList,
                    currentMusic = playerState.currentMusic,
                    isPlaying = playerState.isPlaying,
                    onMusicClick = viewModel::playMusic,
                    onDeleteClick = viewModel::deleteMusic,
                    modifier = Modifier.weight(1f),
                    bottomPadding = if (playerState.currentMusic != null) Dimens.MiniPlayerHeight else 0.dp
                )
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
                onNextClick = viewModel::playNext,
                onClick = onNavigateToPlayer,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }

        // 排序底部弹窗
        if (uiState.showSortSheet) {
            SortBottomSheet(
                sheetState = sheetState,
                currentSortOrder = uiState.sortOrder,
                onSortOrderSelect = viewModel::onSortOrderChange,
                onDismiss = viewModel::hideSortSheet
            )
        }
    }
}

/**
 * 首页头部
 */
@Composable
private fun HomeHeader(
    onImportClick: () -> Unit,
    onLogoutClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = Dimens.SpacingXxl,
                end = Dimens.SpacingXxl,
                top = Dimens.SpacingMd,
                bottom = Dimens.SpacingLg
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "本地音乐",
            style = Typography.headlineMedium,
            color = TextPrimary
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSm),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 导入按钮
            IconButton(
                onClick = onImportClick,
                modifier = Modifier.size(Dimens.Icon2xl)
            ) {
                Icon(
                    painter = painterResource(id = AppIcons.Download),
                    contentDescription = "导入音乐",
                    modifier = Modifier.size(Dimens.IconSm),
                    tint = IconPrimary
                )
            }

            // 退出登录按钮
            IconButton(
                onClick = onLogoutClick,
                modifier = Modifier.size(Dimens.Icon2xl)
            ) {
                Icon(
                    painter = painterResource(id = AppIcons.Logout),
                    contentDescription = "退出登录",
                    modifier = Modifier.size(Dimens.IconSm),
                    tint = IconPrimary
                )
            }
        }
    }
}

/**
 * 筛选排序区域
 */
@Composable
private fun FilterSection(
    musicCount: Int,
    sortOrderText: String,
    onSortClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = Dimens.SpacingXxl,
                vertical = Dimens.SpacingLg
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 歌曲数量
        Text(
            text = buildAnnotatedString {
                append("共 ")
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = TextPrimary)) {
                    append(musicCount.toString())
                }
                append(" 首歌曲")
            },
            style = Typography.bodyMedium,
            color = TextSecondary
        )

        // 排序按钮
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(Dimens.RadiusSm))
                .background(SurfaceVariant)
                .clickable(onClick = onSortClick)
                .padding(
                    horizontal = Dimens.SpacingMdLg,
                    vertical = Dimens.SpacingSm
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingXs)
        ) {
            Icon(
                painter = painterResource(id = AppIcons.Sort),
                contentDescription = null,
                modifier = Modifier.size(Dimens.IconXxs),
                tint = TextPrimary
            )
            Text(
                text = sortOrderText,
                style = Typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}

/**
 * 音乐列表
 */
@Composable
private fun MusicList(
    musicList: List<Music>,
    currentMusic: Music?,
    isPlaying: Boolean,
    onMusicClick: (Music) -> Unit,
    onDeleteClick: (Music) -> Unit,
    modifier: Modifier = Modifier,
    bottomPadding: androidx.compose.ui.unit.Dp = 0.dp
) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(bottom = bottomPadding + Dimens.SpacingLg)
    ) {
        items(
            items = musicList,
            key = { it.id }
        ) { music ->
            MusicListItem(
                title = music.title,
                artist = music.artist,
                duration = TimeUtils.formatDuration(music.duration),
                coverUrl = music.coverPath,
                onClick = { onMusicClick(music) },
                isPlaying = currentMusic?.id == music.id && isPlaying,
                onDeleteClick = { onDeleteClick(music) }
            )
        }
    }
}

/**
 * 空状态
 */
@Composable
private fun EmptyState(
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = AppIcons.MusicNote),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = TextHint
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLg))

        Text(
            text = "暂无本地音乐",
            style = Typography.titleMedium,
            color = TextSecondary
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSm))

        Text(
            text = "导入设备中的音乐文件开始播放",
            style = Typography.bodyMedium,
            color = TextHint
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingXxl))

        PrimaryButton(
            text = "导入音乐",
            onClick = onImportClick,
            modifier = Modifier.width(160.dp)
        )
    }
}

/**
 * 排序底部弹窗
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SortBottomSheet(
    sheetState: androidx.compose.material3.SheetState,
    currentSortOrder: MusicSortOrder,
    onSortOrderSelect: (MusicSortOrder) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Background,
        shape = RoundedCornerShape(topStart = Dimens.RadiusXl, topEnd = Dimens.RadiusXl)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dimens.Spacing2xl)
        ) {
            // 标题
            Text(
                text = "排序方式",
                style = Typography.titleMedium,
                color = TextPrimary,
                modifier = Modifier.padding(
                    horizontal = Dimens.SpacingXxl,
                    vertical = Dimens.SpacingLg
                )
            )

            // 排序选项
            MusicSortOrder.entries.forEach { sortOrder ->
                SortOptionItem(
                    text = when (sortOrder) {
                        MusicSortOrder.IMPORT_TIME -> "按导入时间"
                        MusicSortOrder.TITLE -> "按名称排序"
                        MusicSortOrder.ARTIST -> "按歌手排序"
                        MusicSortOrder.RECENT_PLAYED -> "按最近播放"
                    },
                    isSelected = sortOrder == currentSortOrder,
                    onClick = { onSortOrderSelect(sortOrder) }
                )
            }
        }
    }
}

/**
 * 排序选项项
 */
@Composable
private fun SortOptionItem(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(
                horizontal = Dimens.SpacingXxl,
                vertical = Dimens.SpacingLg
            ),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text,
            style = Typography.bodyLarge,
            color = if (isSelected) Accent else TextPrimary
        )

        if (isSelected) {
            Icon(
                painter = painterResource(id = AppIcons.Check),
                contentDescription = "已选中",
                modifier = Modifier.size(Dimens.IconXs),
                tint = Accent
            )
        }
    }
}
