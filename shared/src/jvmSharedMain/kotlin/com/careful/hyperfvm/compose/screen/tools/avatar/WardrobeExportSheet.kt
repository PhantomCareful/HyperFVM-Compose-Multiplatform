package com.careful.hyperfvm.compose.screen.tools.avatar

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.SaveResult
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.sheetCardColor
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.InfiniteProgressIndicator
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 弹层内容与面板左右缘的留白：本弹层的 `insideMargin` 设为 0，
 * 卡片自己补这个边距（与防御卡详情页的图片操作面板一致）。
 */
private val ExportSheetContentInset = 24.dp

/** 弹层内容卡之间的标准间距。 */
private val ExportCardBottomPadding = 10.dp

/** 面板里同一时间只允许进行一项导出任务。 */
private enum class WardrobeExportAction {
    Save,
    Share,
}

/**
 * 搭配详情的「图片操作」面板：保存 / 分享当前搭配详情大图，卡片格式与防御卡详情页的图片操作面板同一套。
 *
 * 点保存 / 分享才开始离屏绘制大图，绘制期间保持面板打开，被点的卡片右侧箭头换成
 * [InfiniteProgressIndicator]、两张卡都不可再点；绘制完成后自动收起面板再执行保存 / 分享或给出结果提示。
 *
 * [onRenderImage] 由衣橱页提供：把当前搭配离屏渲染成 PNG，失败返回 null。
 */
@Composable
internal fun WardrobeExportSheet(
    show: Boolean,
    onDismiss: () -> Unit,
    onRenderImage: suspend () -> File?,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    var busyAction by remember { mutableStateOf<WardrobeExportAction?>(null) }
    // 面板最后一张卡下面要留出导航栏的高度（与防御卡导出面板一致）。
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    fun startAction(action: WardrobeExportAction, block: suspend () -> Unit) {
        if (busyAction != null) return
        busyAction = action
        scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                env.log("WardrobeExport", "sheet action=$action failed: ${t.stackTraceToString()}")
                toaster.show("导出失败，请稍后重试")
            } finally {
                busyAction = null
            }
        }
    }

    AppBottomSheet(
        show = show,
        title = "图片操作",
        // 导出进行中不允许关闭面板：结果返回后由各动作自己 onDismiss 收起。
        onDismissRequest = { if (busyAction == null) onDismiss() },
        // 左右留白交给卡片自己补，与防御卡导出面板的卡片对齐方式一致。
        insideMargin = DpSize(0.dp, 0.dp),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
        ) {
            item(key = "save") {
                WardrobeExportActionCard(
                    title = if (env.capabilities.saveAsFile) "另存为图片" else "保存图片",
                    summary = if (env.capabilities.saveAsFile) {
                        "选择保存位置与文件名"
                    } else {
                        "图片将保存到设备的 Pictures 文件夹"
                    },
                    busy = busyAction == WardrobeExportAction.Save,
                    enabled = busyAction == null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ExportSheetContentInset)
                        .padding(bottom = ExportCardBottomPadding),
                    onClick = {
                        startAction(WardrobeExportAction.Save) {
                            val file = onRenderImage()
                            if (file == null) {
                                toaster.show("导出失败，请稍后重试")
                            } else {
                                onDismiss()
                                // 桌面的「另存为」要弹原生对话框，必须在界面线程调，不能下去 IO。
                                if (env.capabilities.saveAsFile) {
                                    when (env.saveImageAs(file, mimeTypeOf(file))) {
                                        SaveResult.Saved -> toaster.show("已保存")
                                        SaveResult.Cancelled -> Unit
                                        SaveResult.Failed -> toaster.show("保存失败，请稍后重试")
                                    }
                                } else {
                                    val mimeType = mimeTypeOf(file)
                                    val ok = withContext(Dispatchers.IO) {
                                        env.saveImageToGallery(file, mimeType)
                                    }
                                    toaster.show(
                                        if (ok) "已保存到 Pictures/HyperFVM" else "保存失败，请稍后重试",
                                    )
                                }
                            }
                        }
                    },
                )
            }
            // 桌面端的「分享」只是资源管理器定位文件，入口与防御卡导出面板一致地隐藏。
            if (!env.capabilities.saveAsFile) {
                item(key = "share") {
                    WardrobeExportActionCard(
                        title = "分享图片",
                        summary = "拉起系统分享界面将图片传给他人",
                        busy = busyAction == WardrobeExportAction.Share,
                        enabled = busyAction == null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ExportSheetContentInset)
                            .padding(bottom = ExportCardBottomPadding),
                        onClick = {
                            startAction(WardrobeExportAction.Share) {
                                val file = onRenderImage()
                                if (file == null) {
                                    toaster.show("导出失败，请稍后重试")
                                } else {
                                    onDismiss()
                                    if (!env.shareImage(file, mimeTypeOf(file))) {
                                        toaster.show("分享失败，请稍后重试")
                                    }
                                }
                            }
                        },
                    )
                }
            }
        }
    }
}

/**
 * 面板里的一行操作：独立 Card 承载，与防御卡导出面板的卡片同规格。
 *
 * 点击反馈只保留水波纹，不用 Sink。内层 [ArrowPreference] 不传 onClick，
 * 否则它会再挂一层 clickable 把 Card 的反馈和点击都挡掉。
 * 忙碌时把内层换成 [BasicComponent]，右侧箭头换成进度环。
 */
@Composable
private fun WardrobeExportActionCard(
    title: String,
    summary: String,
    busy: Boolean,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    AppCard(
        modifier = modifier,
        // 弹层是浅色圆角面板，与 Card 默认的 surface 同色，
        // 换成弹层内容卡底色才能在弹层里分辨出卡片边界。
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        showIndication = true,
        onClick = if (enabled && !busy) onClick else null,
    ) {
        if (busy) {
            BasicComponent(
                title = title,
                summary = summary,
                endActions = {
                    InfiniteProgressIndicator(
                        size = 20.dp,
                        color = MiuixTheme.colorScheme.onBackgroundVariant,
                    )
                },
            )
        } else {
            ArrowPreference(
                title = title,
                summary = summary,
                enabled = enabled,
            )
        }
    }
}

/** 文件后缀决定 MIME：搭配详情大图导出为 PNG。 */
private fun mimeTypeOf(file: File): String =
    if (file.name.endsWith(".jpg", ignoreCase = true) || file.name.endsWith(".jpeg", ignoreCase = true)) {
        "image/jpeg"
    } else {
        "image/png"
    }
