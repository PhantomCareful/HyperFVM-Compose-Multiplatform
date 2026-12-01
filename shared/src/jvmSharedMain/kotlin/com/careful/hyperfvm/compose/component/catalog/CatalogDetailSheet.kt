package com.careful.hyperfvm.compose.component.catalog

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.data.catalog.CatalogImages
import com.careful.hyperfvm.compose.data.catalog.CatalogItem
import com.careful.hyperfvm.compose.data.catalog.CatalogRenewal
import com.careful.hyperfvm.compose.data.catalog.CatalogRepository
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 弹层内分节标题的边距，与仪表盘、食神谱弹层保持一致。 */
private val SheetSectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 弹层内容卡之间的标准间距。 */
private val SheetCardBottomPadding = 10.dp

/** 并排卡片之间的横向间距，与概览卡的卡间距一致。 */
private val SheetGridGap = 10.dp

/** 弹层内容卡统一圆角，与项目其它弹层一致。 */
private val SheetCardCornerRadius = 20.dp

/** 顶部预览图与下方「基础信息」之间的留白。 */
private val PreviewBottomPadding = 4.dp

/**
 * 合集条目的详情弹层：标题固定为条目名，内容从上到下是预览图、基础信息、续费信息。
 *
 * 基础信息是性别、体力两张日期卡加一整行描述；续费信息按 7天 / 30天 / 永久
 * 依次排进双列卡片，落单的「永久」与日期卡一样保持半宽。个别条目在
 * market_item.xml 里查不到（如 5级公会制服(男)），此时给一条提示卡。
 *
 * [show] 与 [item] 分开传：收起动画期间 [item] 仍需有值，
 * 内容先被清空的话弹层会在半空变空白再滑走。
 */
@Composable
fun CatalogDetailSheet(
    item: CatalogItem?,
    show: Boolean,
    onDismissRequest: () -> Unit,
    noun: String,
) {
    if (item == null) return
    AppBottomSheet(
        show = show,
        title = item.name,
        onDismissRequest = onDismissRequest,
    ) {
        CatalogDetailContent(item = item, noun = noun)
    }
}

/** 弹层内容：一屏放不下时整段滚动，标题行留给 miuix 的固定槽位。 */
@Composable
private fun CatalogDetailContent(item: CatalogItem, noun: String) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
    ) {
        item(key = "preview") { CatalogPreviewImage(item) }
        item(key = "base-title") { SheetSectionTitle("基础信息") }
        item(key = "base") { BaseInfoGrid(item) }
        item(key = "description") { DescriptionCard(item.description) }

        item(key = "renewal-title") { SheetSectionTitle("续费信息") }
        if (item.renewals.isEmpty()) {
            item(key = "renewal-empty") {
                TipsCard(
                    tips = "该${noun}在兑换商店里没有续费档位，暂未收录价格。",
                    outerPadding = PaddingValues(bottom = SheetCardBottomPadding),
                )
            }
        } else {
            item(key = "renewal") { RenewalGrid(item.renewals) }
        }
    }
}

/**
 * 弹层顶部的预览图：水平居中，按图片自身的像素尺寸排版（像素数当 dp 用），
 * 超过弹层可用宽度时等比缩小——各条目拿到的都是完整、不变形的一张原图，
 * 不会被固定比例的容器裁得一样大。
 *
 * 与列表卡共用同一份解码缓存：列表里刚看过的图，打开弹层即同步命中，不会闪白再出图。
 */
@Composable
private fun CatalogPreviewImage(item: CatalogItem) {
    val env = LocalAppEnv.current
    val imageFile = remember(item.id) { CatalogRepository.imageFile(env, item.id) }
    var bitmap by remember(imageFile) {
        mutableStateOf<ImageBitmap?>(CatalogImages.peek(imageFile))
    }
    LaunchedEffect(imageFile) {
        if (bitmap == null) bitmap = CatalogImages.load(imageFile)
    }
    val image = bitmap ?: return
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = PreviewBottomPadding),
        contentAlignment = Alignment.Center,
    ) {
        val width = image.width.dp
        // 图比弹层还宽时整体等比收窄，高度跟着缩，右侧不会溢出。
        val scale = if (width > maxWidth) maxWidth / width else 1f
        Image(
            bitmap = image,
            contentDescription = item.name,
            modifier = Modifier.size(width * scale, image.height.dp * scale),
            contentScale = ContentScale.Fit,
        )
    }
}

/** 弹层内的分节标题：边距与其它详情弹层一致。 */
@Composable
private fun SheetSectionTitle(text: String) {
    SmallTitle(text = text, insideMargin = SheetSectionTitleMargin)
}

/** 基础信息一行两张卡：性别、体力，行内按内容高度对齐。 */
@Composable
private fun BaseInfoGrid(item: CatalogItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding)
            .height(IntrinsicSize.Min),
        horizontalArrangement = Arrangement.spacedBy(SheetGridGap),
    ) {
        DetailFieldCard(
            label = "性别",
            value = item.sex.label,
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
        DetailFieldCard(
            label = "体力",
            value = "+${item.hp}",
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
        )
    }
}

/** 一张基础信息卡：body2 标签 + title3 加粗数值，与仪表盘弹层的日期卡同规格。 */
@Composable
private fun DetailFieldCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        cornerRadius = SheetCardCornerRadius,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 信息卡只有按压反馈，没有点击动作。
        onClick = {},
    ) {
        Column {
            Text(
                text = label,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
            )
        }
    }
}

/**
 * 描述卡：整行一段说明，样式与温馨礼包的「使用说明」卡一致
 * （body2、onBackground 色、弹层内容卡底色）。
 * 源数据里没有描述的条目显示一行变体色的「暂无描述」。
 */
@Composable
private fun DescriptionCard(description: String?) {
    val text = description?.takeIf { it.isNotBlank() }
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = SheetCardCornerRadius,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        Text(
            text = text ?: "暂无描述",
            style = MiuixTheme.textStyles.body2,
            color = if (text != null) {
                MiuixTheme.colorScheme.onBackground
            } else {
                MiuixTheme.colorScheme.onSurfaceContainerVariant
            },
        )
    }
}

/**
 * 续费双列：7天 / 30天 / 永久 依次排进两列，每行按内容高度对齐。
 * 三档落单时最后一张卡保持半宽，右侧补空位，不会被拉满一行。
 */
@Composable
private fun RenewalGrid(renewals: List<CatalogRenewal>) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        verticalArrangement = Arrangement.spacedBy(SheetGridGap),
    ) {
        renewals.chunked(2).forEach { row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(SheetGridGap),
            ) {
                row.forEach { renewal ->
                    RenewalCard(
                        renewal = renewal,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                    )
                }
                if (row.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}

/** 一档续费：body2 档位名 + title3 加粗售价。 */
@Composable
private fun RenewalCard(renewal: CatalogRenewal, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        cornerRadius = SheetCardCornerRadius,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
    ) {
        Column {
            Text(
                text = renewal.duration,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = renewal.price,
                style = MiuixTheme.textStyles.title3,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
            )
        }
    }
}
