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
 *
 * 徽章（成就徽章 / 爱情徽章）不展示原始编码描述，换成与成就徽章合集详情同款的样式：
 * 类型 / 等级两个气泡 + 逐行加成（属性名进气泡，加号与数值写在右侧）。
 */
@Composable
fun ItemDetailCard(entry: ItemEntry) {
    if (entry.type.contains("徽章")) {
        BadgeItemDetailCard(entry = entry)
        return
    }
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
 * 徽章详情卡：与成就徽章合集的详情弹层同款——名字与类型 / 等级气泡、右上角徽章图，
 * 加成逐行排列。徽章图只在 0x24 档上架，取图直接优先高清版。
 */
@Composable
private fun BadgeItemDetailCard(entry: ItemEntry) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        cornerRadius = 20.dp,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        // 与普通道具卡一致：只保留按下高亮，不做整卡下沉。
        showIndication = true,
        onClick = {},
    ) {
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
                // 徽章图只在 0x24 高清档上架，优先直接取高清版。
                preferHighRes = true,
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
    // 体力在源数据里本来就是「体力+30」这种整句，解析时已剥成纯数字；
    // 万一遇到没剥掉的写法（非纯数字），原样显示，不在「体力」上再叠一遍。
    entry.hp?.let { add(if (it.all(Char::isDigit)) "体力+$it" else it) }
}.joinToString(" · ").takeIf { it.isNotEmpty() }
