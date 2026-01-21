package com.musicplayer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.musicplayer.app.ui.theme.Background
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.IconPrimary
import com.musicplayer.app.ui.theme.SurfaceVariant
import com.musicplayer.app.ui.theme.TextPrimary
import com.musicplayer.app.ui.theme.Typography

/**
 * 顶部导航栏
 */
@Composable
fun TopBar(
    title: String,
    modifier: Modifier = Modifier,
    backgroundColor: Color = Background,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .statusBarsPadding()
            .padding(
                horizontal = Dimens.SpacingXxl,
                vertical = Dimens.SpacingMd
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 返回按钮
        if (onBackClick != null) {
            IconButton(
                onClick = onBackClick,
                modifier = Modifier.size(Dimens.IconMd)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "返回",
                    tint = IconPrimary
                )
            }
            Spacer(modifier = Modifier.width(Dimens.SpacingLg))
        }

        // 标题
        Text(
            text = title,
            style = Typography.headlineSmall,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        // 右侧操作区
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingLg),
            content = actions
        )
    }
}

/**
 * 页面头部（带大标题）
 */
@Composable
fun PageHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                horizontal = Dimens.SpacingXxl,
                vertical = Dimens.SpacingMd
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 标题
        Text(
            text = title,
            style = Typography.headlineMedium,
            color = TextPrimary,
            modifier = Modifier.weight(1f)
        )

        // 右侧操作区
        Row(
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingLg),
            content = actions
        )
    }
}

/**
 * 排序/筛选按钮
 */
@Composable
fun FilterButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Row(
        modifier = modifier
            .background(
                color = SurfaceVariant,
                shape = RoundedCornerShape(Dimens.RadiusSm)
            )
            .clickable(onClick = onClick)
            .padding(
                horizontal = Dimens.SpacingMdLg,
                vertical = Dimens.SpacingSm
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingXs)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimens.IconXxs),
                tint = TextPrimary
            )
        }
        Text(
            text = text,
            style = Typography.bodyMedium,
            color = TextPrimary
        )
        Icon(
            imageVector = Icons.Default.ArrowDropDown,
            contentDescription = null,
            modifier = Modifier.size(Dimens.IconXs),
            tint = TextPrimary
        )
    }
}

/**
 * 分隔线
 */
@Composable
fun Divider(
    modifier: Modifier = Modifier,
    color: Color = com.musicplayer.app.ui.theme.Divider
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimens.SpacingXxl)
            .height(Dimens.BorderWidth / 2)
            .background(color)
    )
}
