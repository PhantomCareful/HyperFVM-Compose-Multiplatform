package com.careful.hyperfvm.compose.component.itemQuery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.data.itemQuery.BagEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemBag
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardAspectRatio
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardCornerRadius
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardInsideMargin
import com.careful.hyperfvm.compose.screen.holidayDeals.RewardCardNaturalWidth
import com.careful.hyperfvm.compose.screen.holidayDeals.StarBadgedItemIcon
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppTooltipBox
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.sheetCardColor
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.rememberTooltipState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 卡片右上角的道具图尺寸：图床图标本身不大，64dp 已是两倍密度下的清晰尺寸。 */
private val ItemIconSize = 64.dp

/** 礼包小卡网格窄屏每行固定张数：手机竖屏一行 4 张等宽铺满。 */
private const val BagGridColumns = 4

/**
 * 礼包小卡之间的行列间距。
 *
 * 手机竖屏四列时每张卡约 64dp，与宽屏按自然尺寸排卡时的 [RewardCardNaturalWidth]（65dp）几乎一致。
 */
private val BagGridSpacing = 8.dp

/** 礼包候选名字开头的星级前缀（如 `0星` / `11星`），小卡据此在图标左上角叠星级角标。 */
private val BagStarPrefixRegex = Regex("^\\d+星")

/**
 * 道具详情卡：首行是名称 / 类型标签 + 右上角道具图，描述与元信息从图片下方整宽铺开。
 *
 * 道具查询的检索结果、充值活动奖励的详情弹层与各页面的道具资料卡共用这一张卡，
 * 同一个道具在不同页面看到的名称、图片与说明保持一致。
 *
 * 礼包的内容是道具小卡网格（见 [BagContent]）：点其中一张小卡，直接弹出该子道具的
 * 详情弹层（与其它页面点击道具卡弹出的「道具详情」弹层同款，见 [ItemDetailSheet]）；
 * 子道具本身也是礼包时，弹层里的小卡还能继续点开下一层。
 *
 * 徽章（成就徽章 / 爱情徽章）不展示原始编码描述，换成与成就徽章合集详情同款的样式：
 * 类型 / 等级两个气泡 + 逐行加成（属性名进气泡，加号与数值写在右侧）。
 *
 * @param entry 要展示的道具。
 * @param itemsById 整表道具索引（键为小写 id）：礼包小卡据此找到子道具、点开详情弹层；
 *   默认为空表，此时小卡只展示内容、点不动。
 */
@Composable
fun ItemDetailCard(
    entry: ItemEntry,
    itemsById: Map<String, ItemEntry> = emptyMap(),
) {
    // 点礼包小卡弹出的子道具详情：收起动画期间内容还得在，
    // 所以关闭分成「请求关闭」与「收尾清空」两步。
    var childItem by remember(entry.id) { mutableStateOf<ItemEntry?>(null) }
    var showChild by remember(entry.id) { mutableStateOf(false) }
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        // 只保留按下时的高亮回应（showIndication），pressFeedbackType 仍用默认的 None：
        // Sink 会让整块卡片下沉，长卡片拖动时观感很差。
        showIndication = true,
        onClick = {},
    ) {
        if (entry.type.contains("徽章")) {
            BadgeDetailContent(entry = entry)
        } else {
            ItemDetailContent(
                entry = entry,
                itemsById = itemsById,
                onBagItemClick = { child ->
                    childItem = child
                    showChild = true
                },
            )
        }
    }
    val child = childItem
    if (child != null) {
        ItemDetailSheet(
            show = showChild,
            entry = child,
            itemsById = itemsById,
            onDismissRequest = { showChild = false },
            onDismissFinished = { childItem = null },
        )
    }
}

/** 普通道具的内容：名称 / 类型 + 图片、礼包小卡网格或描述、元信息。 */
@Composable
private fun ItemDetailContent(
    entry: ItemEntry,
    itemsById: Map<String, ItemEntry>,
    onBagItemClick: (ItemEntry) -> Unit,
) {
    // 名字 / 类型与图片先排成一行，描述就能从图片下方整宽铺开，
    // 不会在图片左侧被挤成窄条；左侧文字比图片矮时以图片中线为准居中。
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.name,
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            if (entry.type.isNotEmpty()) {
                Spacer(modifier = Modifier.size(4.dp))
                TagLabel(text = entry.type)
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        ItemIcon(
            id = entry.id,
            modifier = Modifier.size(ItemIconSize),
        )
    }
    val bag = entry.bag
    val description = entry.description
    if (bag != null) {
        Spacer(modifier = Modifier.size(6.dp))
        BagContent(bag = bag, itemsById = itemsById, onItemClick = onBagItemClick)
    } else if (description != null) {
        Spacer(modifier = Modifier.size(6.dp))
        // 描述不限行数：部分道具的说明很长，按实际内容完整展示。
        Text(
            text = description,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        )
    }
    val meta = metaLine(entry)
    if (meta != null) {
        Spacer(modifier = Modifier.size(6.dp))
        Text(
            text = meta,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/**
 * 徽章道具的内容：与成就徽章合集的详情弹层同款——名字与类型 / 等级气泡、右上角徽章图，
 * 加成逐行排列。徽章图只在 0x24 档上架，取图由仓储层统一优先高清版。
 */
@Composable
private fun BadgeDetailContent(entry: ItemEntry) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = entry.name,
                style = MiuixTheme.textStyles.headline1,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            // type 形如「角色成就徽章|1级」：竖线前是类型、后面是等级。
            val category = entry.type.substringBefore('|').trim().takeIf { it.isNotEmpty() }
            val level = entry.type.substringAfter('|', "").trim().takeIf { it.isNotEmpty() }
            if (category != null || level != null) {
                Spacer(modifier = Modifier.size(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    category?.let { TagLabel(text = it) }
                    level?.let { TagLabel(text = it) }
                }
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        ItemIcon(
            id = entry.id,
            modifier = Modifier.size(ItemIconSize),
        )
    }
    val effects = badgeEffects(entry.description)
    when {
        effects.isNotEmpty() -> {
            Spacer(modifier = Modifier.size(6.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                effects.forEach { effect ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TagLabel(text = effect.label)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = effect.value,
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                        )
                    }
                }
            }
        }

        entry.description != null -> {
            // 编码格式意外的条目退回原文，信息不丢。
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = entry.description,
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        }

        else -> {
            Spacer(modifier = Modifier.size(6.dp))
            Text(
                text = "暂无描述",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
            )
        }
    }
}

/**
 * 徽章的一条加成：属性名进气泡，[value] 是带正号与百分号的数值（如「+20」「+15%」）。
 */
private data class BadgeEffect(val label: String, val value: String)

/**
 * 解析徽章的 desc：源数据是「属性_编号_数值」的竖线编码，进到 [ItemEntry] 时
 * `|` 已被换成换行（两种分隔都兼容）。中段是属性编号、没有展示意义，末段才是数值；
 * 体力为绝对值（+20），其余属性为百分比加成（+15%）。解析不出的行跳过。
 */
private fun badgeEffects(description: String?): List<BadgeEffect> =
    description.orEmpty().split('\n', '|').mapNotNull { line ->
        val segments = line.split('_')
        if (segments.size < 3) return@mapNotNull null
        val label = segments[0].trim()
        val value = segments[2].trim()
        if (label.isEmpty() || value.isEmpty()) return@mapNotNull null
        val percent = if (label == "体力" || label == "體力") "" else "%"
        BadgeEffect(label = label, value = "+$value$percent")
    }

/**
 * 礼包小卡点开的子道具详情弹层：与年活动、累计充值等页面的道具详情弹层同款——
 * 标题「道具详情」，内容整段可滚，底部补导航栏留白。
 *
 * 弹层内容仍是 [ItemDetailCard]：子道具本身也是礼包时，里面的小卡还能继续点开下一层。
 * 收起动画期间 [entry] 仍要有值，清空交给 [onDismissFinished]。
 */
@Composable
private fun ItemDetailSheet(
    show: Boolean,
    entry: ItemEntry,
    itemsById: Map<String, ItemEntry>,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit,
) {
    AppBottomSheet(
        show = show,
        title = "道具详情",
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
    ) {
        val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 16.dp + navigationBarBottom),
        ) {
            ItemDetailCard(entry = entry, itemsById = itemsById)
        }
    }
}

/**
 * 礼包（随机 / 概率 / 固定内容）的内容：首行说明（末尾的绑定说明并进括号里）+ 道具小卡网格。
 *
 * 不再把「名称x数量」堆成一大段描述或逐行文字：每个候选道具是一张与充值奖励卡同款的小卡
 * （上半道具图、下半居中数量），点小卡直接弹出该道具的详情弹层（见 [ItemDetailSheet]）。
 *
 * 窄屏（手机竖屏）每行固定 4 张等宽铺满；宽屏（手机横屏、平板与桌面窗口）
 * 按小卡自然宽度 [RewardCardNaturalWidth] 折行并整行居中。
 */
@Composable
private fun BagContent(
    bag: ItemBag,
    itemsById: Map<String, ItemEntry>,
    onItemClick: (ItemEntry) -> Unit,
) {
    val header = bag.header
    val note = bag.note
    // 有首行说明时把「道具绑定」并进标题括号里；没有说明的固定内容礼包，
    // 附注放到网格末尾，先看到的是内容而不是一句绑定声明。
    val title = when {
        header != null && note != null -> "$header（$note）"
        else -> header
    }
    if (title != null) {
        Text(
            text = title,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        )
        Spacer(modifier = Modifier.size(BagGridSpacing))
    }
    // 先把每行对到道具表里的完整条目：查不到的行（点券这类货币）只展示文字、不能点。
    val tiles = bag.entries.map { entry ->
        entry to entry.itemId?.let { id -> itemsById[id.lowercase()] }
    }
    if (isWideGridLayout()) {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(
                space = BagGridSpacing,
                alignment = Alignment.CenterHorizontally,
            ),
            verticalArrangement = Arrangement.spacedBy(BagGridSpacing),
        ) {
            tiles.forEach { (entry, target) ->
                BagItemCard(
                    entry = entry,
                    target = target,
                    onItemClick = onItemClick,
                    modifier = Modifier.width(RewardCardNaturalWidth),
                )
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(BagGridSpacing),
        ) {
            tiles.chunked(BagGridColumns).forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(BagGridSpacing),
                ) {
                    row.forEach { (entry, target) ->
                        // weight 得挂在 Row 的直接子节点上：小卡自己包了一层工具提示，
                        // 打在卡片上不会被 Row 识别（同美食悬赏礼包区的窄屏排法）。
                        Box(modifier = Modifier.weight(1f)) {
                            BagItemCard(
                                entry = entry,
                                target = target,
                                onItemClick = onItemClick,
                            )
                        }
                    }
                    // 最后一行不满 4 张时补占位，卡片与上面各行保持等宽。
                    repeat(BagGridColumns - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
    if (header == null && note != null) {
        Spacer(modifier = Modifier.size(BagGridSpacing))
        Text(
            text = note,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        )
    }
}

/**
 * 礼包内容里的一张道具小卡：上半是道具图（带星级角标），下半是居中数量，
 * 尺寸与配色套用充值奖励卡那一套（常规卡底，不吃强调色）。
 *
 * [target] 是候选道具在道具表里的条目：有值时点击弹出子道具详情弹层；为 null 时
 * （点券这类货币行）小卡只展示名字、不响应点击。长按看完整名称（窄卡会截断长名字）。
 */
@Composable
private fun BagItemCard(
    entry: BagEntry,
    target: ItemEntry?,
    onItemClick: (ItemEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tooltipState = rememberTooltipState(isPersistent = false)
    val scope = rememberCoroutineScope()
    val colors = CardDefaults.defaultColors()
    val onClick = target?.let { item -> { onItemClick(item) } }
    val itemId = entry.itemId
    // 没有数量的候选（如「随机开出以下之一」的清单）语义是各 1 件，照奖励卡习惯写 ×1；
    // 货币行的数量已写在名字里（如「10点券」），不再另起数量行。
    val quantity = entry.quantity ?: if (itemId != null) "1" else null
    AppTooltipBox(
        text = entry.name,
        state = tooltipState,
        modifier = modifier,
    ) {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(RewardCardAspectRatio),
            cornerRadius = RewardCardCornerRadius,
            insideMargin = RewardCardInsideMargin,
            colors = colors,
            pressFeedbackType = if (onClick != null) PressFeedbackType.Sink else PressFeedbackType.None,
            showIndication = onClick != null,
            onClick = onClick,
            onLongPress = { scope.launch { tooltipState.show() } },
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (itemId != null) {
                    StarBadgedItemIcon(
                        itemId = itemId,
                        starLevel = bagStarLevel(entry.name),
                        contentDescription = entry.name,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                    )
                } else {
                    // 查不到道具表的行（如点券）没有图：名字排在图片位里居中显示。
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = entry.name,
                            style = MiuixTheme.textStyles.body2,
                            color = colors.contentColor,
                            textAlign = TextAlign.Center,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (quantity != null) {
                    // 数量单独占一行：压在图上会盖住道具图；×1 也照写，每张卡格式统一。
                    Text(
                        text = "×$quantity",
                        modifier = Modifier.fillMaxWidth(),
                        style = MiuixTheme.textStyles.body2,
                        color = colors.contentColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

/** 从礼包候选名字开头的星级前缀（如 `11星`）取等级；没有前缀时返回 0（不叠角标）。 */
private fun bagStarLevel(name: String): Int =
    BagStarPrefixRegex.find(name)?.value?.dropLast(1)?.toIntOrNull() ?: 0

/** 元信息行：能量 / 体力有值才显示，两项都没有时整行不渲染。 */
private fun metaLine(entry: ItemEntry): String? = buildList {
    entry.energy?.let { add("耗能 $it") }
    // 体力在源数据里本来就是「体力+30」这种整句，解析时已剥成纯数字；
    // 万一遇到没剥掉的写法（非纯数字），原样显示，不在「体力」上再叠一遍。
    entry.hp?.let { add(if (it.all(Char::isDigit)) "体力+$it" else it) }
}.joinToString(" · ").takeIf { it.isNotEmpty() }
