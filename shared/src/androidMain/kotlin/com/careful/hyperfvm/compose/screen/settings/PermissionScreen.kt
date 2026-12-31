package com.careful.hyperfvm.compose.screen.settings

import android.Manifest
import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.careful.hyperfvm.compose.platform.AndroidAppUpdateSupportEntry
import com.careful.hyperfvm.compose.platform.isClipboardPermissionGranted
import com.careful.hyperfvm.compose.platform.launchClipboardPermissionSettings
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppIcons
import top.yukonga.miuix.kmp.basic.BasicComponent
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.pressable
import androidx.core.net.toUri

/**
 * 有系统状态可查的授权的当前授予情况。
 *
 * 「打开受支持的链接」没有可靠的公开查询接口（域名验证状态不可读），
 * 只作为跳转入口，不参与状态判定，所以不在这里。
 * 「软件包安装」只为 App 自更新服务：通用版显示该卡，Consortia 特供版不显示。
 */
internal data class PermissionStates(
    val notification: Boolean,
    val install: Boolean,
    val clipboard: Boolean,
)

/**
 * 读取四项授权的当前授予情况，并在回到前台（onResume）时重新读一遍。
 *
 * 跳系统设置页授权后返回时 Activity 只走 onResume，组合不会重建：
 * 必须监听生命周期事件，才能把状态刷新到最新。授权检查页与 OOBE 权限申请页共用。
 */
@Composable
internal fun rememberPermissionStates(): PermissionStates {
    val context = LocalContext.current
    // Activity 本身不是 LifecycleOwner，ComponentActivity 才是，所以统一取成 LifecycleOwner。
    val lifecycleOwner = remember(context) { context.findActivity() as? LifecycleOwner }
    var states by remember(context) { mutableStateOf(readPermissionStates(context)) }

    DisposableEffect(lifecycleOwner, context) {
        if (lifecycleOwner == null) return@DisposableEffect onDispose {}
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                states = readPermissionStates(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    return states
}

/**
 * 授权检查页：四项系统授权的跳转入口。
 *
 * 文案与跳转目标：
 * 通知走系统的应用通知页，安装走未知来源安装页，链接走「默认打开」页，
 * 剪贴板在米系设备上走安全中心的权限管理页、其余设备退到应用详情页。
 * 已授予的项在行尾显示对勾，未授予显示箭头。
 */
@Composable
actual fun PermissionScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val states = rememberPermissionStates()

    ScreenScaffold(
        title = "授权检查",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
    ) { padding ->
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，滚动与顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding(),
            ),
        ) {
            permissionCards(context, states)
        }
    }
}

/**
 * 四张授权卡（通知 / 安装 / 受支持的链接 / 剪贴板），授权检查页与 OOBE 权限申请页共用。
 *
 * 「软件包安装」只为 App 自更新服务：Consortia 特供版没有自更新，不显示这张卡。
 * 调用方决定列表的其余内容与底部留白。
 */
internal fun LazyListScope.permissionCards(context: Context, states: PermissionStates) {
    item(key = "notification") {
        PermissionCard(
            title = "通知推送权限",
            summary = "授予通知权限后，您在App内的所有下载进度都将实时推送到设备的通知中心，这些通知还可以帮助App在后台继续执行任务，尽量避免被系统限制",
            granted = states.notification,
            // Android 12 及以下没有通知运行时权限，状态恒为已授予，也没有可跳转的通知页。
            onClick = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                {
                    openSystemSettings(
                        context,
                        Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                            .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName),
                    )
                }
            } else {
                null
            },
        )
    }

    if (AndroidAppUpdateSupportEntry != null) {
        item(key = "install") {
            PermissionCard(
                title = "软件包安装权限",
                summary = "授予安装权限后，当您在App内收到更新推送并下载好新版本安装包后，" +
                        "才能够自动调起系统的软件包安装程序进行升级",
                granted = states.install,
                onClick = {
                    openSystemSettings(
                        context,
                        Intent(
                            Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,
                            "package:${context.packageName}".toUri(),
                        ),
                    )
                },
            )
        }
    }

    item(key = "links") {
        // 域名验证状态没有公开接口，这张卡固定显示箭头。
        PermissionCard(
            title = "允许打开受支持的链接",
            summary = "允许App打开受支持的链接后，您在微信公众号-美食中心内选择“在浏览器中打开”，" +
                    "即可自动跳转到App，一步添加链接；您也可以在设备任意位置（如笔记、便签）长按选中链接，" +
                    "系统也会弹出使用App打开的选项（一个链接符号或者直接是App图标）",
            granted = null,
            onClick = {
                openSystemSettings(
                    context,
                    Intent(
                        Settings.ACTION_APP_OPEN_BY_DEFAULT_SETTINGS,
                        "package:${context.packageName}".toUri(),
                    ),
                )
            },
        )
    }

    item(key = "clipboard") {
        PermissionCard(
            title = "读取/写入剪贴板权限",
            summary = "授予剪贴板相关权限后，您可以更方便地备份/还原温馨礼包链接数据",
            granted = states.clipboard,
            onClick = {
                // 米系设备的权限管理页里才有剪贴板开关，其他设备只能进应用详情页手动找。
                launchClipboardPermissionSettings(context)
            },
        )
    }
}

/**
 * 单张授权卡：标题 + 说明 + 行尾状态图标。
 *
 * [granted] 为 null 表示这项没有可查的状态（受支持的链接），固定画箭头；
 * [onClick] 为 null 时不挂 clickable（Android 12 及以下的通知行），
 * 用 [pressable] 补上 [LocalIndication] 的点按阴影。
 */
@Composable
private fun PermissionCard(
    title: String,
    summary: String,
    granted: Boolean?,
    onClick: (() -> Unit)?,
) {
    AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
        BasicComponent(
            // 无点击的行不挂 clickable，只用 pressable 补点按阴影。
            modifier = if (onClick == null) {
                Modifier.pressable(
                    interactionSource = null,
                    indication = LocalIndication.current,
                )
            } else {
                Modifier
            },
            title = title,
            summary = summary,
            endActions = {
                val tint = MiuixTheme.colorScheme.onSurfaceVariantActions
                if (granted == true) {
                    Icon(
                        imageVector = AppIcons.OkDemibold,
                        contentDescription = "已授予",
                        modifier = Modifier.size(20.dp),
                        tint = tint,
                    )
                } else {
                    Icon(
                        imageVector = AppIcons.ArrowRight,
                        contentDescription = if (granted == false) "未授予" else null,
                        tint = tint,
                    )
                }
            },
            onClick = onClick,
        )
    }
}

/**
 * 跳转系统设置页；目标页解析不到时退到本应用详情页。
 */
@SuppressLint("QueryPermissionsNeeded")
private fun openSystemSettings(context: Context, intent: Intent) {
    val target = if (intent.resolveActivity(context.packageManager) != null) {
        intent
    } else {
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            "package:${context.packageName}".toUri(),
        )
    }
    context.startActivity(target)
}

private fun readPermissionStates(context: Context): PermissionStates = PermissionStates(
    notification = hasNotificationPermission(context),
    // 安装权限只在声明了 REQUEST_INSTALL_PACKAGES 的通用版存在：Consortia 特供版
    // 不声明该权限，直接调系统的 canRequestPackageInstalls() 会抛 SecurityException，
    // 统一走自更新入口的兼容封装（入口为 null 时按未授予处理）。
    install = AndroidAppUpdateSupportEntry?.canRequestPackageInstalls(context) ?: false,
    clipboard = isClipboardPermissionGranted(context),
)

/** Android 12 及以下默认拥有通知权限。 */
private fun hasNotificationPermission(context: Context): Boolean =
    Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
        context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

/**
 * 从可能被包装的 Context 里取出 Activity：监听 onResume 需要 Activity 的 Lifecycle。
 */
private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

