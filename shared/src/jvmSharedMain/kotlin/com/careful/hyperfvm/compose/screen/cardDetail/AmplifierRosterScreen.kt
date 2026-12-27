package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.DefenseCardRow
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierRoster
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.navigation.rememberNavExpansionTarget
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.BubbleTags
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 内容卡之间、卡与分节标题之间的标准间距，与食神谱详情页一致。 */
private val RosterCardBottomPadding = 10.dp

/** 页面内容区的左右边距，与食神谱详情页、防御卡详情页一致。 */
private val RosterSidePadding = 12.dp

/**
 * 增幅名单页：顶部列增幅卡，下方列被这几张增幅卡增幅的防御卡，点任意一行进对应卡详情页。
 *
 * 两份名单都由 [AmplifierRoster] 从各卡的 amplifierSlots 自动推导，不维护手工名单：
 * - 整类入口（平射增幅卡等）列出该类别全部增幅卡与全部被增幅卡；
 * - 拐卡自身入口（塔利亚神使等）列出这一张增幅卡与它增幅的卡。
 * 形态限定与固定倍率不混进卡名 / 摘要，而是做成卡片第二行的气泡标签
 * （「四转及以上形态」「仅二转形态」「固定 ×1.3」），与摘要和卡图分开、一眼就能看到，
 * 宽屏时多枚标签并排在同一行；整类页的标签带上拐卡主名，
 * 单卡页整页只有这一张拐卡，标签直接写限定本身。
 *
 * 与食神谱详情页的结构一致：固定小标题、整页 LazyColumn、
 * 名单行与目录页共用 [DefenseCardRow]；点中一行按 [Route.CardDetail] 入栈，
 * 同一张卡允许叠多层，一镜到底的起点绑定这次实际入栈的 key。
 */
@Composable
internal fun AmplifierRosterScreen(key: String, onBack: () -> Unit) {
    val page = remember(key) { AmplifierRoster.page(key) }
    ScreenScaffold(
        title = page?.title ?: "增幅名单",
        outerPadding = PaddingValues(0.dp),
        // 固定小标题：与食神谱、防御卡详情页一致，标题不随滚动折叠。
        compactTitle = true,
        onBack = onBack,
    ) { padding ->
        if (page == null) {
            // 入口只会从 [AmplifierRoster.entriesOf] 生成的 key 跳转，这里兜住存档恢复失败之类的极端情况。
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "这份增幅名单不存在",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                )
            }
            return@ScreenScaffold
        }

        AmplifierRosterContent(page = page, padding = padding)
    }
}

/** 页面内容：一屏放不下时整段滚动，顶部留给顶栏。 */
@Composable
private fun AmplifierRosterContent(page: AmplifierRoster.Page, padding: PaddingValues) {
    val navigator = LocalNavigator.current
    val openCard = { target: Route.CardDetail -> navigator.push(target) }
    LazyColumn(
        // 铺满内容区：内容不满一屏时空白处的手势也能进列表，顶栏折叠与回弹才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 4.dp,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        item(key = "amplifiersTitle") { SmallTitle("增幅卡") }
        itemsIndexed(
            items = page.amplifiers,
            key = { index, item -> "amplifier-$index-${item.card.id}" },
        ) { _, item ->
            RosterCardRow(card = item.card, tags = item.tags, onOpenCard = openCard)
        }

        item(key = "targetsTitle") { SmallTitle("增幅名单") }
        if (page.targets.isEmpty()) {
            // 兜底提示：目前所有名单页都至少有一张被增幅卡；用 fillMaxWidth 而不是 fillMaxSize，
            // 免得把列表的剩余高度撑满、影响滚动。
            item(key = "targetsEmpty") {
                Text(
                    text = "暂无被增幅的卡片",
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = RosterSidePadding, vertical = 24.dp),
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                )
            }
        } else {
            itemsIndexed(
                items = page.targets,
                key = { index, item -> "target-$index-${item.card.id}" },
            ) { _, item ->
                RosterCardRow(card = item.card, tags = item.tags, onOpenCard = openCard)
            }
        }
    }
}

/**
 * 名单里的一张卡：与防御卡目录页、食神谱的增幅名单共用 [DefenseCardRow]。
 *
 * 详情库里的卡与目录卡 1:1 对应，这里用主形态图反查出目录卡来展示全部形态名与卡图；
 * 目录里查不到（目前不存在）时才回退到一张同名的单行文字卡。点整行进那张卡的详情页。
 *
 * [tags] 是这张卡在本次名单里的形态限定 / 固定倍率气泡标签，直通 [DefenseCardRow]，
 * 排在整卡第二行；空表表示无附加条件。
 */
@Composable
private fun RosterCardRow(
    card: DefenseCard,
    tags: List<String>,
    onOpenCard: (Route.CardDetail) -> Unit,
) {
    val image = card.forms.first().image
    val catalogCard = remember(image) { CardCatalog.cardOf(image) }
    // 一镜到底的起点绑定这次入栈实际使用的 key：同一张卡已经在栈里时会换实例号。
    val target = rememberNavExpansionTarget(Route.CardDetail(image))
    if (catalogCard != null) {
        DefenseCardRow(
            card = catalogCard,
            tags = tags,
            modifier = Modifier
                .padding(horizontal = RosterSidePadding)
                .padding(bottom = RosterCardBottomPadding)
                .navExpansionSource(target),
            onClick = { onOpenCard(target) },
        )
    } else {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = RosterSidePadding)
                .padding(bottom = RosterCardBottomPadding)
                .navExpansionSource(target),
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = { onOpenCard(target) },
            cornerRadius = 20.dp,
            insideMargin = BasicComponentDefaults.InsideMargin,
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = card.primaryName,
                        style = MiuixTheme.textStyles.headline1,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurfaceContainer,
                    )
                }
                PackImage(
                    id = image,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(width = 40.dp, height = 50.dp),
                    contentScale = ContentScale.Fit,
                )
            }
            BubbleTags(
                tags = tags,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
