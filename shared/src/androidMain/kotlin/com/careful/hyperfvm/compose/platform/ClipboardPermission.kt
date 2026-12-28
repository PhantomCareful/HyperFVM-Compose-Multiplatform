package com.careful.hyperfvm.compose.platform

import android.annotation.SuppressLint
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.core.net.toUri

/** 剪贴板读/写操作对应的 AppOps 名称（即 OP_READ_CLIPBOARD / OP_WRITE_CLIPBOARD）。 */
private const val OP_READ_CLIPBOARD = "android:read_clipboard"
private const val OP_WRITE_CLIPBOARD = "android:write_clipboard"

/**
 * 剪贴板读写权限：系统没有对应的运行时权限，经 AppOps 读/写操作码判定；
 * 厂商（MIUI/HyperOS 等）在「权限管理」里撤销时会把对应 AppOps 置为忽略/拒绝。
 */
internal fun isClipboardPermissionGranted(context: Context): Boolean {
    val appOps = context.getSystemService(AppOpsManager::class.java) ?: return true
    return isAppOpGranted(appOps, OP_READ_CLIPBOARD, context.packageName) &&
        isAppOpGranted(appOps, OP_WRITE_CLIPBOARD, context.packageName)
}

/** MODE_DEFAULT 表示系统未做限制，视为已授予。 */
private fun isAppOpGranted(appOps: AppOpsManager, op: String, packageName: String): Boolean {
    val mode = appOps.checkOpNoThrow(op, Process.myUid(), packageName)
    return mode == AppOpsManager.MODE_ALLOWED || mode == AppOpsManager.MODE_DEFAULT
}

/**
 * 跳转到能开关剪贴板权限的页面：米系设备进安全中心的权限管理页，其余设备退到应用详情页。
 *
 * 目标页解析不到时也退到应用详情页；全局环境只有 applicationContext，统一带 NEW_TASK。
 */
@SuppressLint("QueryPermissionsNeeded")
internal fun launchClipboardPermissionSettings(context: Context): Boolean = runCatching {
    val intent = if (isMIUIOrHyperOS()) {
        Intent("miui.intent.action.APP_PERM_EDITOR")
            .putExtra("extra_pkgname", context.packageName)
    } else {
        applicationDetailsIntent(context)
    }
    val target = if (intent.resolveActivity(context.packageManager) != null) {
        intent
    } else {
        applicationDetailsIntent(context)
    }
    context.startActivity(target.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}.isSuccess

private fun applicationDetailsIntent(context: Context): Intent =
    Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        "package:${context.packageName}".toUri(),
    )

/**
 * 是否 MIUI/HyperOS：先看品牌，再看特征系统属性（覆盖移植 ROM —— 设备不是小米系，
 * 但系统确实是 MIUI/HyperOS 时属性仍在）。
 */
private fun isMIUIOrHyperOS(): Boolean {
    val manufacturer = Build.MANUFACTURER.lowercase()
    if (manufacturer.contains("xiaomi") || manufacturer.contains("redmi")) {
        return true
    }
    return readSystemProperty("ro.miui.ui.version.name").isNotEmpty() ||
        readSystemProperty("ro.mi.os.version.name").isNotEmpty() ||
        readSystemProperty("ro.mi.os.version.code").isNotEmpty()
}

/** android.os.SystemProperties 是隐藏 API，只能反射读取，失败时返回空串。 */
@SuppressLint("PrivateApi")
private fun readSystemProperty(key: String): String = try {
    val clazz = Class.forName("android.os.SystemProperties")
    clazz.getMethod("get", String::class.java).invoke(null, key) as? String ?: ""
} catch (_: Exception) {
    ""
}
