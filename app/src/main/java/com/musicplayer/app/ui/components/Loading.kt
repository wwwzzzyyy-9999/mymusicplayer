package com.musicplayer.app.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.Primary
import com.musicplayer.app.ui.theme.SurfaceVariant
import com.musicplayer.app.ui.theme.TextHint
import com.musicplayer.app.ui.theme.TextOnDark
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 进度条
 */
@Composable
fun AppProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    backgroundColor: Color = SurfaceVariant,
    progressColor: Color = Primary
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.ProgressBarHeight)
            .background(
                color = backgroundColor,
                shape = RoundedCornerShape(Dimens.RadiusXxs)
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(Dimens.ProgressBarHeight)
                .background(
                    color = progressColor,
                    shape = RoundedCornerShape(Dimens.RadiusXxs)
                )
        )
    }
}

/**
 * 加载旋转器
 */
@Composable
fun LoadingSpinner(
    modifier: Modifier = Modifier,
    color: Color = TextOnDark,
    size: androidx.compose.ui.unit.Dp = 32.dp
) {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing)
        ),
        label = "rotation"
    )

    CircularProgressIndicator(
        modifier = modifier
            .size(size)
            .rotate(rotation),
        color = color,
        strokeWidth = 3.dp
    )
}

/**
 * 加载状态指示器（带文字）
 */
@Composable
fun LoadingIndicator(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = TextOnDark
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingLg)
    ) {
        LoadingSpinner(color = color)
        Text(
            text = text,
            style = Typography.bodyMedium,
            color = color.copy(alpha = 0.5f)
        )
    }
}

/**
 * 空状态视图
 *
 * 用于列表无数据时展示
 *
 * @param icon 图标资源 ID (使用 AppIcons 中的常量)
 */
@Composable
fun EmptyState(
    title: String,
    modifier: Modifier = Modifier,
    description: String? = null,
    icon: Int = AppIcons.MusicNote,
    action: @Composable (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(Dimens.Spacing3xl),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = TextHint
        )

        Spacer(modifier = Modifier.height(Dimens.SpacingLg))

        Text(
            text = title,
            style = Typography.titleMedium,
            color = TextSecondary
        )

        if (description != null) {
            Spacer(modifier = Modifier.height(Dimens.SpacingSm))
            Text(
                text = description,
                style = Typography.bodyMedium,
                color = TextHint
            )
        }

        if (action != null) {
            Spacer(modifier = Modifier.height(Dimens.SpacingXxl))
            action()
        }
    }
}

/**
 * 状态指示器（圆点 + 文字）
 */
@Composable
fun StatusIndicator(
    text: String,
    modifier: Modifier = Modifier,
    dotColor: Color = com.musicplayer.app.ui.theme.Accent
) {
    Box(
        modifier = modifier
            .background(
                color = Color.White.copy(alpha = 0.1f),
                shape = RoundedCornerShape(Dimens.Radius3xl)
            )
            .padding(
                horizontal = Dimens.SpacingXl,
                vertical = Dimens.SpacingMd
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingSm)
        ) {
            // 状态圆点
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        color = dotColor,
                        shape = CircleShape
                    )
            )
            // 状态文字
            Text(
                text = text,
                style = Typography.bodyMedium,
                color = TextOnDark.copy(alpha = 0.8f)
            )
        }
    }
}
