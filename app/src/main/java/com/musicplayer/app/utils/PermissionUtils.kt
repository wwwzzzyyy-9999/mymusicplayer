package com.musicplayer.app.utils

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat

/**
 * 权限管理工具
 */
object PermissionUtils {

    /**
     * 获取读取音频文件所需的权限
     *
     * Android 13+ 使用 READ_MEDIA_AUDIO
     * Android 10-12 使用 READ_EXTERNAL_STORAGE
     */
    val audioReadPermission: String
        get() = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

    /**
     * 检查是否有读取音频权限
     */
    fun hasAudioReadPermission(context: Context): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            audioReadPermission
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * 检查是否有通知权限（Android 13+）
     */
    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }
}

/**
 * 权限状态
 */
sealed class PermissionState {
    /** 已授权 */
    data object Granted : PermissionState()

    /** 未授权 */
    data object Denied : PermissionState()

    /** 需要显示权限说明 */
    data object ShouldShowRationale : PermissionState()
}

/**
 * Composable 权限请求钩子
 *
 * @param permission 需要请求的权限
 * @param onPermissionResult 权限结果回调
 */
@Composable
fun rememberPermissionState(
    permission: String,
    onPermissionResult: (Boolean) -> Unit = {}
): PermissionRequester {
    var permissionGranted by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        permissionGranted = isGranted
        onPermissionResult(isGranted)
    }

    return remember(permission) {
        PermissionRequester(
            permission = permission,
            isGranted = { permissionGranted },
            launch = { launcher.launch(permission) }
        )
    }
}

/**
 * 权限请求器
 */
class PermissionRequester(
    val permission: String,
    val isGranted: () -> Boolean,
    val launch: () -> Unit
)

/**
 * Composable 多权限请求钩子
 *
 * @param permissions 需要请求的权限列表
 * @param onPermissionsResult 权限结果回调
 */
@Composable
fun rememberMultiplePermissionsState(
    permissions: List<String>,
    onPermissionsResult: (Map<String, Boolean>) -> Unit = {}
): MultiplePermissionsRequester {
    var permissionsGranted by remember { mutableStateOf<Map<String, Boolean>>(emptyMap()) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        permissionsGranted = results
        onPermissionsResult(results)
    }

    return remember(permissions) {
        MultiplePermissionsRequester(
            permissions = permissions,
            areAllGranted = { permissionsGranted.values.all { it } },
            launch = { launcher.launch(permissions.toTypedArray()) }
        )
    }
}

/**
 * 多权限请求器
 */
class MultiplePermissionsRequester(
    val permissions: List<String>,
    val areAllGranted: () -> Boolean,
    val launch: () -> Unit
)
