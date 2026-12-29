package com.careful.hyperfvm.compose.platform

import android.content.Context
import android.content.Intent
import com.careful.hyperfvm.compose.data.image.DataImageDownloadController
import com.careful.hyperfvm.compose.navigation.Route

/**
 * App 自更新在 Android 侧的挂载接口：安装权限、安装包落盘 / 查找 / 安装、下载前台服务与通知入口。
 *
 * 自更新只随通用版提供：真实实现与更新下载服务都放在 shared/src/extraLiteAndroid 下；
 * Consortia 特供版用 shared/src/extraFullAndroid 的同名空实现替换，入口为 null，
 * 自更新相关源码不参与编译、安装包里也不会有它们。
 */
internal interface AndroidAppUpdateSupport {

    /** 是否已授予「安装未知应用」权限（调起系统安装器前检查）。 */
    fun canRequestPackageInstalls(context: Context): Boolean

    /** 跳系统「安装未知应用」授权页；没有对应页面时退回应用详情页。 */
    fun openInstallPermissionSettings(context: Context): Boolean

    /** 打开安装包的流式写入目标（公共 `Download/HyperFVM`，MediaStore 两段式写入）。 */
    fun openUpdateApkSink(context: Context, fileName: String): UpdateApkSink?

    /** 在公共下载目录里查找已下载完整的安装包，返回后续校验 / 安装用的句柄。 */
    fun findUpdateApk(context: Context, fileName: String): String?

    /** 句柄对应的安装包是否仍存在且非空（用户可能已在文件管理器里删掉）。 */
    fun isUpdateApkAvailable(context: Context, handle: String): Boolean

    /** 调起系统默认安装器安装已下载的安装包。 */
    fun installUpdateApk(context: Context, handle: String): Boolean

    /** 启动更新下载的前台服务（保活并挂 Live Update 实时进度通知）。 */
    fun startDownloadService(context: Context)

    /** 撤下 App 更新留在通知栏的进度 / 结果通知。 */
    fun dismissNotification(context: Context)

    /** 把通知 Intent 翻译成更新页路由；不是更新通知时返回 null。 */
    fun routeForNotificationIntent(intent: Intent?, env: AppEnv): Route?
}

/**
 * 把外部入口的通知 Intent 翻译成一次导航路由：数据图合集与 App 自更新都在这里处理。
 *
 * 自更新只随通用版提供，Consortia 特供版里更新通知的分支恒为 null
 * （[AndroidAppUpdateSupportEntry] 为空实现），只剩数据图合集一种来源。
 *
 * @return 不是这些通知的 Intent 时返回 null
 */
fun notificationRouteForIntent(intent: Intent?, env: AppEnv): Route? {
    if (intent == null) return null
    if (intent.getBooleanExtra(AppLaunchTarget.ExtraOpenDataImages, false) == true) {
        // 点通知即视为已读：撤下完成态通知。
        // 任务还在跑时不动手——那条是前台服务的进度通知，撤了服务就没法继续更新。
        if (!DataImageDownloadController.state.value.isActive) {
            env.dismissBackgroundNotification()
        }
        // 数据图合集更新通知跳转到一级页签「内容直达」：
        // 路由只作为跳转信号，由主框架拦截后退回主界面再翻页。
        return Route.HolidayDeals
    }
    return AndroidAppUpdateSupportEntry?.routeForNotificationIntent(intent, env)
}
