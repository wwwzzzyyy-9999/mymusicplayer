package com.musicplayer.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.musicplayer.app.ui.theme.AppIcons
import com.musicplayer.app.ui.theme.Border
import com.musicplayer.app.ui.theme.BorderFocused
import com.musicplayer.app.ui.theme.Dimens
import com.musicplayer.app.ui.theme.IconSecondary
import com.musicplayer.app.ui.theme.Surface
import com.musicplayer.app.ui.theme.SurfaceVariant
import com.musicplayer.app.ui.theme.TextHint
import com.musicplayer.app.ui.theme.TextPrimary
import com.musicplayer.app.ui.theme.TextSecondary
import com.musicplayer.app.ui.theme.Typography

/**
 * 带标签的输入框
 *
 * @param leadingIcon 前置图标资源 ID (使用 AppIcons 中的常量)
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    leadingIcon: Int? = null,
    isPassword: Boolean = false,
    enabled: Boolean = true,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    onImeAction: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    var passwordVisible by remember { mutableStateOf(false) }

    Column(modifier = modifier) {
        // 标签
        Text(
            text = label,
            style = Typography.labelMedium,
            color = TextSecondary,
            modifier = Modifier.padding(bottom = Dimens.SpacingSm)
        )

        // 输入框
        val borderColor = when {
            isError -> com.musicplayer.app.ui.theme.Error
            isFocused -> BorderFocused
            else -> Border
        }

        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(
                    width = Dimens.BorderWidth,
                    color = borderColor,
                    shape = RoundedCornerShape(Dimens.RadiusLg)
                )
                .background(
                    color = Surface,
                    shape = RoundedCornerShape(Dimens.RadiusLg)
                ),
            enabled = enabled,
            textStyle = Typography.bodyLarge.copy(color = TextPrimary),
            cursorBrush = SolidColor(TextPrimary),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onDone = { onImeAction() },
                onNext = { onImeAction() },
                onSearch = { onImeAction() }
            ),
            singleLine = true,
            visualTransformation = if (isPassword && !passwordVisible) {
                PasswordVisualTransformation()
            } else {
                VisualTransformation.None
            },
            interactionSource = interactionSource,
            decorationBox = { innerTextField ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = Dimens.ButtonPadding),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // 前置图标
                    if (leadingIcon != null) {
                        Icon(
                            painter = painterResource(id = leadingIcon),
                            contentDescription = null,
                            modifier = Modifier.size(Dimens.IconXs),
                            tint = TextHint
                        )
                        Spacer(modifier = Modifier.width(Dimens.SpacingMd))
                    }

                    // 输入框内容
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = Typography.bodyLarge,
                                color = TextHint
                            )
                        }
                        innerTextField()
                    }

                    // 密码可见性切换
                    if (isPassword) {
                        IconButton(
                            onClick = { passwordVisible = !passwordVisible },
                            modifier = Modifier.size(Dimens.MinTouchTarget)
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (passwordVisible) {
                                        AppIcons.VisibilityOff
                                    } else {
                                        AppIcons.Visibility
                                    }
                                ),
                                contentDescription = if (passwordVisible) "隐藏密码" else "显示密码",
                                modifier = Modifier.size(Dimens.IconXs),
                                tint = TextHint
                            )
                        }
                    }
                }
            }
        )

        // 错误提示
        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                style = Typography.labelSmall,
                color = com.musicplayer.app.ui.theme.Error,
                modifier = Modifier.padding(top = Dimens.SpacingXxs)
            )
        }
    }
}

/**
 * 搜索框
 */
@Composable
fun SearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "搜索",
    onSearch: () -> Unit = {}
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focusRequester = remember { FocusRequester() }

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(Dimens.RadiusLg))
            .background(SurfaceVariant)
            .focusRequester(focusRequester),
        textStyle = Typography.bodyLarge.copy(color = TextPrimary),
        cursorBrush = SolidColor(TextPrimary),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search
        ),
        keyboardActions = KeyboardActions(
            onSearch = { onSearch() }
        ),
        singleLine = true,
        interactionSource = interactionSource,
        decorationBox = { innerTextField ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Dimens.ButtonPadding),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(id = AppIcons.Search),
                    contentDescription = "搜索",
                    modifier = Modifier.size(Dimens.IconXs),
                    tint = IconSecondary
                )
                Spacer(modifier = Modifier.width(Dimens.SpacingMd))
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = Typography.bodyLarge,
                            color = TextHint
                        )
                    }
                    innerTextField()
                }
            }
        }
    )
}
