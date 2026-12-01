package com.careful.hyperfvm.compose.component.itemQuery

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.ItemIcon
import com.careful.hyperfvm.compose.data.itemQuery.BagEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemBag
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 卡片右上角的道具图尺寸：图床图标本身不大，64dp 已是两倍密度下的清晰尺寸。 */
private val ItemIconSize = 64.dp

/** 礼包候选行里的道具图尺寸：一行一个，比卡片主图小得多。 */
private val BagIconSize = 24.dp

/** 礼包候选行之间的间距。 */
private val BagRowGap = 6.dp

/**
 * 道具详情卡：首行是名称 / 类型标签 + 右上角道具图，描述与元信息从图片下方整宽铺开。
 *
 * 道具查询的检索结果与充值活动奖励的详情弹层共用这一张卡，同一个道具在两处
 * 看到的名称、图片与说明保持一致。
 */
@Composable
fun ItemDetailCard(entry: ItemEntry) {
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
                // 武器类（主武器 / 副武器 / 超级武器）取 0x24 高清图，其余按默认策略。
                preferHighRes = entry.type.contains("武器"),
                modifier = Modifier.size(ItemIconSize),
            )
        }
        val bag = entry.bag
        val description = entry.description
        if (bag != null) {
            Spacer(modifier = Modifier.size(6.dp))
            BagContent(bag = bag)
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
}

/**
 * 礼包（随机 / 概率 / 固定内容）的内容：首行说明（末尾的绑定说明并进括号里）+ 候选道具列表。
 *
 * 不再把「名称x数量」堆成一大段描述，每行拆成图标、名称与数量，长礼包也能一眼扫完。
 */
@Composable
private fun BagContent(bag: ItemBag) {
    val header = bag.header
    val note = bag.note
    // 有首行说明时把「道具绑定」并进标题括号里；没有说明的固定内容礼包，
    // 附注放到列表末尾，先看到的是内容而不是一句绑定声明。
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
        Spacer(modifier = Modifier.size(BagRowGap))
    }
    Column(verticalArrangement = Arrangement.spacedBy(BagRowGap)) {
        bag.entries.forEach { BagRow(entry = it) }
    }
    if (header == null && note != null) {
        Spacer(modifier = Modifier.size(BagRowGap))
        Text(
            text = note,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
        )
    }
}

/** 礼包的一行：道具图、名称、数量；道具表里查不到名字的行（如点券）只留名字。 */
@Composable
private fun BagRow(entry: BagEntry) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val itemId = entry.itemId
        if (itemId != null) {
            ItemIcon(
                id = itemId,
                preferHighRes = entry.isWeapon,
                modifier = Modifier.size(BagIconSize),
            )
        } else {
            // 空出图标位，后面的名字仍然对齐。
            Spacer(modifier = Modifier.size(BagIconSize))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = entry.name,
            modifier = Modifier.weight(1f),
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceContainer,
        )
        val quantity = entry.quantity
        if (quantity != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "×$quantity",
                style = MiuixTheme.textStyles.body2,
                color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                maxLines = 1,
            )
        }
    }
}

/** 元信息行：能量 / 体力有值才显示，两项都没有时整行不渲染。 */
private fun metaLine(entry: ItemEntry): String? = buildList {
    entry.energy?.let { add("耗能 $it") }
    entry.hp?.let { add("体力 $it") }
}.joinToString(" · ").takeIf { it.isNotEmpty() }
