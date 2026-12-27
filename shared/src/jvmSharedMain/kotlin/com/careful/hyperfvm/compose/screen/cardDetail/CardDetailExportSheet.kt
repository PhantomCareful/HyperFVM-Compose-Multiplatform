package com.careful.hyperfvm.compose.screen.cardDetail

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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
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
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

private const val Tag = "CardExport"

/**
 * 弹层内容与面板左右缘的留白：本弹层的 `insideMargin` 设为 0，
 * 分节标题（[SmallTitle] 自带 16dp 内边距）要与卡片内文字对齐，由条目自己补这个边距。
 */
private val ExportSheetContentInset = 24.dp

/** 弹层内分节标题的边距：内容留白 + SmallTitle 自己的 16dp，与其它弹层（insideMargin 24dp）视觉一致。 */
private val ExportSheetSectionTitleMargin = PaddingValues(horizontal = ExportSheetContentInset + 16.dp, vertical = 8.dp)

/** 弹层内容卡之间的标准间距。 */
private val ExportCardBottomPadding = 10.dp

/** 面板里同一时间只允许进行一项导出任务。 */
private enum class CardExportAction {
    Assets,
    Save,
    Share,
}

/**
 * 详情页右上角「导出为图片」入口拉起的操作面板（标题沿用「图片操作」）。
 *
 * 最顶上是导出图片素材（所有相关静态图 + 动图 GIF 打包成 zip 存到 Download/HyperFVM），
 * 下面「绘制数据详情页大图」分节接保存 / 分享：点这两项才按需离屏绘制大图，
 * 绘制与打包期间保持面板打开，被点的卡片右侧箭头换成 [InfiniteProgressIndicator]；
 * 完成后自动收起面板再执行保存 / 分享或给出结果提示。
 *
 * [onRenderImage] 由详情页提供：按当前售后服务选择离屏渲染数据详情页长图，失败返回 null。
 */
@Composable
internal fun CardDetailExportSheet(
    card: DefenseCard,
    show: Boolean,
    onDismiss: () -> Unit,
    onRenderImage: suspend () -> File?,
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val scope = rememberCoroutineScope()
    // 同一时间只跑一个动作；换卡时重置，上一张卡的任务状态不会带过来。
    var busyAction by remember(card) { mutableStateOf<CardExportAction?>(null) }
    // 面板最后一张卡下面要留出导航栏的高度（与数据图查看器的操作面板一致）。
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    fun startAction(action: CardExportAction, block: suspend () -> Unit) {
        if (busyAction != null) return
        busyAction = action
        scope.launch {
            try {
                block()
            } catch (e: CancellationException) {
                throw e
            } catch (t: Throwable) {
                env.log(Tag, "sheet action=$action failed: ${t.stackTraceToString()}")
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
        // 左右留白交给各条目自己补：分节标题要按卡片内文字缩进对齐。
        insideMargin = DpSize(0.dp, 0.dp),
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
        ) {
            item(key = "assets") {
                ExportSheetActionCard(
                    title = "导出图片素材",
                    summary = "将打包保存到Download/HyperFVM/${cardAssetZipFileName(card)}",
                    busy = busyAction == CardExportAction.Assets,
                    enabled = busyAction == null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ExportSheetContentInset)
                        .padding(bottom = ExportCardBottomPadding),
                    onClick = {
                        startAction(CardExportAction.Assets) {
                            val path = exportCardAssets(env, card)
                            if (path != null) {
                                onDismiss()
                                toaster.show("已保存到 $path")
                            } else {
                                toaster.show("导出失败，请稍后重试")
                            }
                        }
                    },
                )
            }
            item(key = "renderTitle") {
                SmallTitle(
                    text = "绘制数据详情页大图",
                    insideMargin = ExportSheetSectionTitleMargin,
                )
            }
            item(key = "save") {
                ExportSheetActionCard(
                    title = if (env.capabilities.saveAsFile) "另存为图片" else "保存图片",
                    summary = if (env.capabilities.saveAsFile) {
                        "选择保存位置与文件名"
                    } else {
                        "图片将保存到设备的 Pictures 文件夹"
                    },
                    busy = busyAction == CardExportAction.Save,
                    enabled = busyAction == null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ExportSheetContentInset)
                        .padding(bottom = ExportCardBottomPadding),
                    onClick = {
                        startAction(CardExportAction.Save) {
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
            // 桌面端的「分享」只是资源管理器定位文件，入口与数据图查看器一致地隐藏。
            if (!env.capabilities.saveAsFile) {
                item(key = "share") {
                    ExportSheetActionCard(
                        title = "分享图片",
                        summary = "拉起系统分享界面将图片传给他人",
                        busy = busyAction == CardExportAction.Share,
                        enabled = busyAction == null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = ExportSheetContentInset)
                            .padding(bottom = ExportCardBottomPadding),
                        onClick = {
                            startAction(CardExportAction.Share) {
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
 * 面板里的一行操作：独立 Card 承载，与预设组合的卡片同规格。
 *
 * 点击反馈只保留水波纹，不用 Sink（与数据图查看器的操作面板一致）。内层 [ArrowPreference]
 * 不传 onClick，否则它会再挂一层 clickable 把 Card 的反馈和点击都挡掉。
 * 忙碌时把内层换成 [BasicComponent]，右侧箭头换成进度环。
 */
@Composable
private fun ExportSheetActionCard(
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

/** 文件后缀决定 MIME：详情页大图导出为 PNG。 */
private fun mimeTypeOf(file: File): String =
    if (file.name.endsWith(".jpg", ignoreCase = true) || file.name.endsWith(".jpeg", ignoreCase = true)) {
        "image/jpeg"
    } else {
        "image/png"
    }
