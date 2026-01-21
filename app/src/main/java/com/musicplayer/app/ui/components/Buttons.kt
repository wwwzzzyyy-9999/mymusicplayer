package com.musicplayer.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.musicplayer.app.ui.theme.BorderOutline
import com.musicplayer.app.ui.theme.ButtonPrimary
import com.musicplayer.app.ui.theme.ButtonPrimaryText
import com.musicplayer.app.ui.theme.ButtonSecondary
import com.musicplayer.app.ui.theme.ButtonSecondaryText
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.IconOnDark
import com.musicplayer.app.ui.theme.IconPrimary
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 主按钮
 *
 * 深色背景，白色文字
 *
 * @param icon 图标资源 ID (使用 AppIcons 中的常量)
 */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: Int? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = enabled && !loading,
        shape = RoundedCornerShape(Dimens.RadiusLg),
        colors = ButtonDefaults.buttonColors(
            containerColor = ButtonPrimary,
            contentColor = ButtonPrimaryText,
            disabledContainerColor = ButtonPrimary.copy(alpha = 0.5f),
            disabledContentColor = ButtonPrimaryText.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(Dimens.ButtonPadding)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                color = ButtonPrimaryText,
                strokeWidth = 2.dp
            )
        } else {
            if (icon != null) {
                Icon(
                    painter = painterResource(id = icon),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = text,
                style = Typography.titleMedium
            )
        }
    }
}

/**
 * 次要按钮
 *
 * 浅灰背景，深色文字
 *
 * @param icon 图标资源 ID (使用 AppIcons 中的常量)
 */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Int? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(Dimens.RadiusLg),
        colors = ButtonDefaults.buttonColors(
            containerColor = ButtonSecondary,
            contentColor = ButtonSecondaryText,
            disabledContainerColor = ButtonSecondary.copy(alpha = 0.5f),
            disabledContentColor = ButtonSecondaryText.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(Dimens.ButtonPadding)
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = text,
            style = Typography.titleMedium
        )
    }
}

/**
 * 轮廓按钮
 *
 * 透明背景，深色边框和文字
 *
 * @param icon 图标资源 ID (使用 AppIcons 中的常量)
 */
@Composable
fun OutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: Int? = null
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        enabled = enabled,
        shape = RoundedCornerShape(Dimens.RadiusLg),
        border = BorderStroke(Dimens.BorderWidth, BorderOutline),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = ButtonSecondaryText,
            disabledContentColor = ButtonSecondaryText.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(Dimens.ButtonPadding)
    ) {
        if (icon != null) {
            Icon(
                painter = painterResource(id = icon),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = text,
            style = Typography.titleMedium
        )
    }
}

/**
 * 文字按钮
 *
 * 无背景，灰色文字
 */
@Composable
fun AppTextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    TextButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        colors = ButtonDefaults.textButtonColors(
            contentColor = TextSecondary,
            disabledContentColor = TextSecondary.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(Dimens.SpacingSm)
    ) {
        Text(
            text = text,
            style = Typography.bodyMedium
        )
    }
}

/**
 * 图标按钮
 *
 * 圆形，用于操作图标
 *
 * @param icon 图标资源 ID (使用 AppIcons 中的常量)
 */
@Composable
fun AppIconButton(
    icon: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    tint: Color = IconPrimary
) {
    IconButton(
        onClick = onClick,
        modifier = modifier.size(Dimens.MinTouchTarget),
        enabled = enabled,
        colors = IconButtonDefaults.iconButtonColors(
            contentColor = tint,
            disabledContentColor = tint.copy(alpha = 0.5f)
        )
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(Dimens.IconMd),
            tint = tint
        )
    }
}

/**
 * 圆形图标按钮（带背景）
 *
 * 圆形背景，用于播放控制等
 *
 * @param icon 图标资源 ID (使用 AppIcons 中的常量)
 */
@Composable
fun CircleIconButton(
    icon: Int,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    backgroundColor: Color = ButtonPrimary,
    iconTint: Color = IconOnDark,
    size: androidx.compose.ui.unit.Dp = Dimens.MinTouchTarget
) {
    Button(
        onClick = onClick,
        modifier = modifier.size(size),
        enabled = enabled,
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = iconTint,
            disabledContainerColor = backgroundColor.copy(alpha = 0.5f),
            disabledContentColor = iconTint.copy(alpha = 0.5f)
        ),
        contentPadding = PaddingValues(0.dp)
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = contentDescription,
            modifier = Modifier.size(Dimens.IconMd),
            tint = iconTint
        )
    }
}
