package com.musicplayer.app.ui.localimport

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.musicplayer.app.ui.components.HomeIndicator
import com.musicplayer.app.ui.components.PrimaryButton
import com.musicplayer.app.ui.theme.Accent
import com.musicplayer.app.ui.theme.AppIcons
import kotlin.math.cos
import kotlin.math.sin
import com.musicplayer.app.ui.theme.Background
import com.musicplayer.app.ui.theme.BorderOutline
import com.musicplayer.app.ui.theme.CardShadow
import com.musicplayer.app.ui.theme.CheckboxBorder
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.Divider
import com.musicplayer.app.ui.theme.IconPrimary
import com.musicplayer.app.ui.theme.Primary
import com.musicplayer.app.ui.theme.SplashGradientEnd
import com.musicplayer.app.ui.theme.SplashGradientStart
import com.musicplayer.app.ui.theme.Surface
import com.musicplayer.app.ui.theme.SurfaceVariant
import com.musicplayer.app.ui.theme.TextHint
import com.musicplayer.app.ui.theme.TextOnDark
import com.musicplayer.app.ui.theme.TextOnDarkSecondary
import com.musicplayer.app.ui.theme.TextPrimary
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 本地导入页
 *
 * 扫描并导入设备中的音乐文件
 */
@Composable
fun ImportScreen(
    viewModel: ImportViewModel,
    onNavigateBack: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var hasPermission by remember { mutableStateOf(false) }

    // 权限请求
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasPermission = isGranted
        if (isGranted) {
            viewModel.scanLocalMusic()
        }
    }

    // 文件选择器（支持多选）
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addManuallySelectedFiles(uris)
        }
    }

    // 导入成功后返回
    LaunchedEffect(uiState.importSuccess) {
        if (uiState.importSuccess) {
            viewModel.resetImportSuccess()
            onNavigateBack()
        }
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
            ImportHeader(
                onBackClick = onNavigateBack
            )

            // 可滚动内容
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 160.dp)
            ) {
                // 扫描区域
                item {
                    ScanSection(
                        isScanning = uiState.isScanning,
                        onScanClick = {
                            val permission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                Manifest.permission.READ_MEDIA_AUDIO
                            } else {
                                Manifest.permission.READ_EXTERNAL_STORAGE
                            }
                            permissionLauncher.launch(permission)
                        },
                        onManualImportClick = {
                            // 打开文件选择器，支持多种音频格式
                            filePickerLauncher.launch(
                                arrayOf(
                                    "audio/mpeg",      // MP3
                                    "audio/flac",      // FLAC
                                    "audio/wav",       // WAV
                                    "audio/x-wav",     // WAV
                                    "audio/aac",       // AAC
                                    "audio/ogg",       // OGG
                                    "audio/*"          // 其他音频格式
                                )
                            )
                        }
                    )
                }

                // 文件列表区域
                if (uiState.scannedFiles.isNotEmpty()) {
                    item {
                        FileListHeader(
                            isAllSelected = uiState.isAllSelected,
                            onToggleSelectAll = viewModel::toggleSelectAll
                        )
                    }

                    item {
                        // 文件列表容器
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Dimens.SpacingXxl)
                                .shadow(
                                    elevation = Dimens.CardElevation,
                                    shape = RoundedCornerShape(Dimens.RadiusXl),
                                    spotColor = CardShadow
                                )
                                .clip(RoundedCornerShape(Dimens.RadiusXl))
                                .background(Surface)
                        ) {
                            uiState.scannedFiles.forEachIndexed { index, file ->
                                FileItem(
                                    file = file,
                                    onClick = { viewModel.toggleFileSelection(index) }
                                )
                                if (index < uiState.scannedFiles.size - 1) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(1.dp)
                                            .padding(horizontal = Dimens.SpacingLg)
                                            .background(Divider)
                                    )
                                }
                            }
                        }
                    }
                }

                // 提示信息
                item {
                    TipsSection()
                }
            }
        }

        // 底部操作区
        if (uiState.scannedFiles.isNotEmpty()) {
            BottomSection(
                selectedCount = uiState.selectedCount,
                selectedSizeText = uiState.selectedSizeText,
                canImport = uiState.canImport,
                isImporting = uiState.isImporting,
                onImportClick = viewModel::importSelectedFiles,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

/**
 * 头部区域
 */
@Composable
private fun ImportHeader(
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = Dimens.SpacingXxl,
                end = Dimens.SpacingXxl,
                top = Dimens.SpacingMd,
                bottom = Dimens.SpacingXxl
            )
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

        Spacer(modifier = Modifier.height(Dimens.SpacingLg))

        // 标题
        Text(
            text = "本地导入",
            style = Typography.headlineMedium,
            color = TextPrimary
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingSm))

        // 副标题
        Text(
            text = "扫描并导入设备中的音乐文件",
            style = Typography.bodyMedium,
            color = TextSecondary
        )
    }
}

/**
 * 扫描区域
 */
@Composable
private fun ScanSection(
    isScanning: Boolean,
    onScanClick: () -> Unit,
    onManualImportClick: () -> Unit
) {
    // 旋转动画（角度 0-360）
    val infiniteTransition = rememberInfiniteTransition(label = "scan")
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    // 公转半径（图标围绕圆心转动的半径）
    val orbitRadius = 8f
    // 计算图标的偏移位置（角度转弧度）
    val angleRad = Math.toRadians(rotationAngle.toDouble())
    val offsetX = (cos(angleRad) * orbitRadius).toFloat()
    val offsetY = (sin(angleRad) * orbitRadius).toFloat()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl)
            .padding(bottom = Dimens.SpacingXxl)
            .clip(RoundedCornerShape(Dimens.Radius2xl))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(SplashGradientStart, SplashGradientEnd)
                )
            )
            .padding(Dimens.SpacingXxl)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 搜索图标（扫描时旋转）
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(Dimens.Radius2xl))
                    .background(Color.White.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = AppIcons.Search),
                    contentDescription = null,
                    modifier = Modifier
                        .size(36.dp)
                        .graphicsLayer {
                            // 公转动画：图标围绕圆心移动，但自身不旋转
                            if (isScanning) {
                                translationX = offsetX
                                translationY = offsetY
                            }
                        },
                    tint = TextOnDark
                )
            }

            Spacer(modifier = Modifier.height(Dimens.SpacingLg))

            // 标题
            Text(
                text = if (isScanning) "正在扫描..." else "扫描本地音乐",
                style = Typography.titleMedium,
                color = TextOnDark,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(modifier = Modifier.height(Dimens.SpacingSm))

            // 描述
            Text(
                text = if (isScanning) "请稍候，正在搜索设备中的音乐文件" else "自动搜索设备中的MP3、FLAC、WAV等音频文件",
                style = Typography.bodyMedium,
                color = TextOnDarkSecondary
            )

            Spacer(modifier = Modifier.height(Dimens.SpacingXl))

            // 按钮区域
            Row(
                horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMd)
            ) {
                // 开始扫描按钮
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dimens.RadiusLg))
                        .background(Color.White)
                        .clickable(enabled = !isScanning, onClick = onScanClick)
                        .padding(horizontal = Dimens.SpacingLg, vertical = Dimens.SpacingMdLg)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingXs)
                    ) {
                        Icon(
                            painter = painterResource(id = AppIcons.Search),
                            contentDescription = null,
                            modifier = Modifier
                                .size(Dimens.IconXs)
                                .graphicsLayer {
                                    // 按钮中的小图标也使用公转动画
                                    if (isScanning) {
                                        translationX = offsetX * 0.5f
                                        translationY = offsetY * 0.5f
                                    }
                                },
                            tint = Primary
                        )
                        Text(
                            text = if (isScanning) "扫描中..." else "开始扫描",
                            style = Typography.titleSmall,
                            color = Primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // 手动导入按钮
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(Dimens.RadiusLg))
                        .background(Color.White.copy(alpha = 0.15f))
                        .border(
                            width = Dimens.BorderWidth,
                            color = Color.White.copy(alpha = 0.3f),
                            shape = RoundedCornerShape(Dimens.RadiusLg)
                        )
                        .clickable(onClick = onManualImportClick)
                        .padding(horizontal = Dimens.SpacingLg, vertical = Dimens.SpacingMdLg)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingXs)
                    ) {
                        Icon(
                            painter = painterResource(id = AppIcons.FileAdd),
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.IconXs),
                            tint = TextOnDark
                        )
                        Text(
                            text = "手动导入",
                            style = Typography.titleSmall,
                            color = TextOnDark,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

/**
 * 文件列表头部
 */
@Composable
private fun FileListHeader(
    isAllSelected: Boolean,
    onToggleSelectAll: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl)
            .padding(bottom = Dimens.SpacingLg),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "已发现的文件",
            style = Typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = if (isAllSelected) "取消全选" else "全选",
            style = Typography.bodyMedium,
            color = TextSecondary,
            modifier = Modifier.clickable(onClick = onToggleSelectAll)
        )
    }
}

/**
 * 文件列表项
 */
@Composable
private fun FileItem(
    file: ScannedFile,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !file.isImported, onClick = onClick)
            .padding(Dimens.SpacingMdLg),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMdLg)
    ) {
        // 复选框
        Checkbox(
            isChecked = file.isSelected,
            isEnabled = !file.isImported
        )

        // 音乐封面
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(Dimens.RadiusMd))
                .background(SurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            val coverPath = file.entity.coverPath
            if (coverPath != null) {
                AsyncImage(
                    model = coverPath,
                    contentDescription = "封面",
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(Dimens.RadiusMd)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Icon(
                    painter = painterResource(id = AppIcons.MusicNote),
                    contentDescription = null,
                    modifier = Modifier.size(22.dp),
                    tint = TextSecondary
                )
            }
        }

        // 文件信息
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXxs)
        ) {
            Text(
                text = file.fileName,
                style = Typography.titleSmall,
                color = if (file.isImported) TextHint else TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "${file.fileExtension} · ${file.fileSizeText} · ${file.filePath}",
                style = Typography.bodySmall,
                color = TextHint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // 已导入标记
        if (file.isImported) {
            Text(
                text = "已导入",
                style = Typography.bodySmall,
                color = Accent
            )
        }
    }
}

/**
 * 复选框
 */
@Composable
private fun Checkbox(
    isChecked: Boolean,
    isEnabled: Boolean = true
) {
    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(RoundedCornerShape(Dimens.RadiusXs))
            .background(if (isChecked && isEnabled) Primary else Color.Transparent)
            .border(
                width = Dimens.CheckboxBorderWidth,
                color = if (isChecked && isEnabled) Primary else CheckboxBorder,
                shape = RoundedCornerShape(Dimens.RadiusXs)
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isChecked && isEnabled) {
            Icon(
                painter = painterResource(id = AppIcons.Check),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = Color.White
            )
        }
    }
}

/**
 * 提示信息区域
 */
@Composable
private fun TipsSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl)
            .padding(top = Dimens.SpacingXxl)
            .clip(RoundedCornerShape(Dimens.RadiusLg))
            .background(Accent.copy(alpha = 0.08f))
            .padding(Dimens.SpacingLg),
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingMd)
    ) {
        Icon(
            painter = painterResource(id = AppIcons.Info),
            contentDescription = null,
            modifier = Modifier.size(Dimens.IconXs),
            tint = Accent
        )
        Text(
            text = "支持的格式：MP3、FLAC、WAV、AAC、OGG。导入后的音乐将显示在本地音乐列表中。",
            style = Typography.bodySmall,
            color = TextSecondary,
            lineHeight = Typography.bodySmall.lineHeight * 1.5f
        )
    }
}

/**
 * 底部操作区
 */
@Composable
private fun BottomSection(
    selectedCount: Int,
    selectedSizeText: String,
    canImport: Boolean,
    isImporting: Boolean,
    onImportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 8.dp,
                shape = RoundedCornerShape(0.dp),
                spotColor = CardShadow
            )
            .background(Background)
            .padding(horizontal = Dimens.SpacingXxl)
            .padding(top = Dimens.SpacingLg)
            .navigationBarsPadding()
    ) {
        // 统计信息
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Dimens.SpacingLg),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = buildAnnotatedString {
                    append("已选择 ")
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, color = Accent)) {
                        append(selectedCount.toString())
                    }
                    append(" 个文件")
                },
                style = Typography.bodyMedium,
                color = TextPrimary
            )

            Text(
                text = "共 $selectedSizeText",
                style = Typography.bodyMedium,
                color = TextSecondary
            )
        }

        // 导入按钮
        PrimaryButton(
            text = "批量导入",
            onClick = onImportClick,
            enabled = canImport,
            loading = isImporting,
            icon = AppIcons.Download
        )

        // Home Indicator
        HomeIndicator(
            modifier = Modifier.padding(
                top = Dimens.SpacingMd,
                bottom = Dimens.SpacingSm
            ),
            color = TextHint
        )
    }
}
