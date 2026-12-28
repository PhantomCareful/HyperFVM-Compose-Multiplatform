package com.careful.hyperfvm.compose.component.meishi

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.meishi.MeishiAccounts
import com.careful.hyperfvm.compose.data.meishi.MeishiBackup
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.isDesktopPlatform
import com.careful.hyperfvm.compose.platform.rememberBiometricGate
import com.careful.hyperfvm.compose.platform.rememberTextFilePicker
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import com.careful.hyperfvm.compose.ui.sheetCardColor
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.preference.ArrowPreference

/** 弹层里分节标题的内边距：与仪表盘详情弹层的分组标题一致，左端对齐卡片里的正文。 */
private val BackupSheetLabelMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 弹层内容默认的底部留白（导航栏安全区之外），与其它弹层一致。 */
private val BackupSheetBottomPadding = 16.dp

/** 弹层内容卡之间的标准间距。 */
private val BackupCardGap = 10.dp

/** 临时文件所在缓存子目录：提交给 [AppEnv.saveFileToDownloads] 前先在这里拼出整份备份。 */
private const val BackupCacheFolder = "meishi_backup"

/**
 * 导出确认弹窗里的目标路径提示：保持简短，不取桌面端的完整绝对路径；
 * 落点与 [AppEnv.saveFileToDownloads] 的约定一致。
 */
private val ExportPathHint: String
    get() = if (isDesktopPlatform) {
        "Downloads\\HyperFVM\\${MeishiBackup.ExportFileName}"
    } else {
        "Download/HyperFVM/${MeishiBackup.ExportFileName}"
    }

/**
 * 温馨礼包的「备份与还原」面板：剪贴板与文件两套、备份与还原四项。
 *
 * 点中某项后先收起面板，等退场动画播完（onDismissFinished）再执行动作——
 * 确认弹窗、系统文件选择器与生物认证提示都不该叠在面板退场动画上。
 * 各项的校验、提示文案与旧版保持一致，生成的 JSON 两边可以互相还原。
 */
@Composable
internal fun MeishiBackupSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val settings = LocalAppSettings.current
    val biometricGate = rememberBiometricGate()
    val store = remember(env) { MeishiAccounts.of(env) }
    val scope = rememberCoroutineScope()
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // 点中某项后要执行的动作：面板收起动画结束才轮到它。
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showExportConfirm by remember { mutableStateOf(false) }
    var pendingExport by remember { mutableStateOf(false) }
    var showExportSuccess by remember { mutableStateOf(false) }
    var exportedPath by remember { mutableStateOf("") }

    /** 收起面板，退场后再执行 [action]。 */
    fun trigger(action: () -> Unit) {
        pendingAction = action
        onDismissRequest()
    }

    /** 剪贴板读写权限未授予时提示并跳权限设置页；返回能否继续操作剪贴板。 */
    fun ensureClipboardPermission(): Boolean {
        if (env.hasClipboardPermission()) return true
        toaster.show("请先授予剪贴板权限")
        env.openClipboardPermissionSettings()
        return false
    }

    /** 开了内容保护锁且设备支持时先验身份，验过才执行 [action]。 */
    fun runWithBiometricAuth(action: () -> Unit) {
        if (settings.contentBiometricAuth && biometricGate.available) {
            biometricGate.request(
                title = "确保那是你",
                subtitle = "验证您的身份以继续操作",
            ) { ok -> if (ok) action() }
        } else {
            action()
        }
    }

    /** 校验并入库：openid 已存在的跳过，只补新增，结果按条数提示。 */
    fun importFromJson(json: String) {
        val imported = MeishiBackup.parse(json)
        if (imported == null) {
            toaster.show("备份数据格式不正确")
            return
        }
        val (added, skipped) = store.importMissing(imported)
        toaster.show("导入完成：新增${added}条，跳过已存在${skipped}条")
    }

    /** 备份到剪贴板：数据非空 → 剪贴板权限 → 生物认证 → 写入剪贴板。 */
    fun exportToClipboard() {
        val accounts = store.accounts
        if (accounts.isEmpty()) {
            toaster.show("暂无已保存的账号数据")
            return
        }
        if (!ensureClipboardPermission()) return
        runWithBiometricAuth {
            val json = MeishiBackup.encode(accounts)
            if (env.copyToClipboard(json)) {
                toaster.show("已备份到剪贴板")
            } else {
                toaster.show("备份失败")
            }
        }
    }

    /** 从剪贴板还原：剪贴板权限 → 读取文本 → 格式校验入库。 */
    fun importFromClipboard() {
        if (!ensureClipboardPermission()) return
        val text = env.readClipboard()
        if (text == null) {
            toaster.show("剪贴板中没有可导入的数据")
            return
        }
        importFromJson(text)
    }

    /** 确认后的导出：编码与落盘下 IO 线程，成功弹「导出成功」，失败提示「导出失败」。 */
    fun performExport() {
        val json = MeishiBackup.encode(store.accounts)
        scope.launch {
            val path = withContext(Dispatchers.IO) { saveBackupFile(env, json) }
            if (path != null) {
                exportedPath = path
                showExportSuccess = true
            } else {
                toaster.show("导出失败")
            }
        }
    }

    /** 备份到文件：数据非空 → 生物认证 → 二次确认弹窗。 */
    fun exportToFile() {
        if (store.accounts.isEmpty()) {
            toaster.show("暂无已保存的账号数据")
            return
        }
        runWithBiometricAuth { showExportConfirm = true }
    }

    // 选中文件后按 UTF-8 读取：取消不回调；读取失败（null）提示「读取备份文件失败」。
    val pickFile = rememberTextFilePicker { text ->
        if (text == null) {
            toaster.show("读取备份文件失败")
        } else {
            importFromJson(text)
        }
    }

    AppBottomSheet(
        show = show,
        title = "备份与还原",
        onDismissRequest = onDismissRequest,
        // 内容可滚动：禁用下滑关闭，只保留拖手柄与返回手势，避免滑到尽头时误把面板拖下去。
        enableNestedScroll = false,
        onDismissFinished = {
            val action = pendingAction
            pendingAction = null
            action?.invoke()
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = BackupSheetBottomPadding + navigationBarBottom),
        ) {
            SmallTitle(text = "剪贴板", insideMargin = BackupSheetLabelMargin)
            BackupActionCard(
                title = "备份到剪贴板",
                summary = "将账号数据复制为文本，发送到其它设备即可还原",
                modifier = Modifier.fillMaxWidth(),
                onClick = { trigger { exportToClipboard() } },
            )
            Spacer(modifier = Modifier.height(BackupCardGap))
            BackupActionCard(
                title = "从剪贴板还原",
                summary = "读取剪贴板中的备份数据并导入",
                modifier = Modifier.fillMaxWidth(),
                onClick = { trigger { importFromClipboard() } },
            )
            Spacer(modifier = Modifier.height(BackupCardGap))
            SmallTitle(text = "文件", insideMargin = BackupSheetLabelMargin)
            BackupActionCard(
                title = "备份到文件",
                summary = "将账号数据保存为 JSON 文件到下载目录",
                modifier = Modifier.fillMaxWidth(),
                onClick = { trigger { exportToFile() } },
            )
            Spacer(modifier = Modifier.height(BackupCardGap))
            BackupActionCard(
                title = "从文件还原",
                summary = "选择备份文件并导入其中的账号",
                modifier = Modifier.fillMaxWidth(),
                onClick = { trigger { pickFile() } },
            )
        }
    }

    AppDialog(
        show = showExportConfirm,
        title = "导出温馨礼包数据",
        summary = "数据将保存到：\n$ExportPathHint",
        onDismissRequest = { showExportConfirm = false },
        onDismissFinished = {
            // 点「一键导出」才在退场后开始写文件；点取消、遮罩或返回什么都不做。
            if (pendingExport) {
                pendingExport = false
                performExport()
            }
        },
    ) {
        Row(horizontalArrangement = Arrangement.SpaceBetween) {
            AppDialogButton(
                text = "咱手滑了",
                onClick = { showExportConfirm = false },
                modifier = Modifier.weight(1f),
            )
            Spacer(Modifier.width(20.dp))
            AppDialogButton(
                text = "一键导出",
                onClick = {
                    pendingExport = true
                    showExportConfirm = false
                },
                modifier = Modifier.weight(1f),
                role = AppDialogButtonRole.Primary,
            )
        }
    }

    AppDialog(
        show = showExportSuccess,
        title = "导出成功",
        summary = "数据已保存到：\n$exportedPath",
        onDismissRequest = { showExportSuccess = false },
        onDismissFinished = { exportedPath = "" },
    ) {
        AppDialogButton(
            text = "好耶",
            onClick = { showExportSuccess = false },
            modifier = Modifier.fillMaxWidth(),
            role = AppDialogButtonRole.Primary,
        )
    }
}

/**
 * 面板里的一行备份 / 还原操作：独立 Card 承载，与「图片操作」面板的动作卡同规格。
 *
 * 点击反馈只保留水波纹，不用 Sink；内层 [ArrowPreference] 不传 onClick，
 * 否则它会再挂一层 clickable 把 Card 的反馈和点击都挡掉。
 */
@Composable
private fun BackupActionCard(
    title: String,
    summary: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        // 弹层面板与常规 Card 同色，换成弹层内容卡底色才能分辨出卡片边界。
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        showIndication = true,
        onClick = onClick,
    ) {
        ArrowPreference(
            title = title,
            summary = summary,
        )
    }
}

/**
 * 把备份 JSON 写成缓存目录里的临时文件，再交给 [AppEnv.saveFileToDownloads] 落到
 * 下载目录（同名覆盖），临时文件用完即删。
 *
 * 返回给用户看的保存路径（Android 是 `Download/HyperFVM/文件名`，桌面是完整绝对路径）；
 * 失败返回 null。调用方在 IO 线程执行。
 */
private fun saveBackupFile(env: AppEnv, json: String): String? {
    val dir = File(env.cacheDir, BackupCacheFolder).apply { mkdirs() }
    val temp = File(dir, MeishiBackup.ExportFileName)
    return try {
        temp.writeText(json, Charsets.UTF_8)
        env.saveFileToDownloads(temp, MeishiBackup.ExportFileName)
    } catch (_: Exception) {
        null
    } finally {
        temp.delete()
    }
}
