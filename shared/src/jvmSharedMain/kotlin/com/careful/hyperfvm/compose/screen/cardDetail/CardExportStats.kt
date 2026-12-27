package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.WarningCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardDetail.AttackInputs
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FusionEffect
import com.careful.hyperfvm.compose.data.cardDetail.FusionSelection
import com.careful.hyperfvm.compose.data.cardDetail.ProductionInputs
import com.careful.hyperfvm.compose.data.cardDetail.StarLevel
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.attackSeries
import com.careful.hyperfvm.compose.data.cardDetail.fusionAttackFinal
import com.careful.hyperfvm.compose.data.cardDetail.fusionTierAttackFinal
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 宽屏表格左侧行头列的宽度：升级到与数值格同档的字号后，长标题 / 说明也有足够空间。 */
private val ExportWideLabelWidth = 180.dp

/** 宽屏表格的格子间距：列多时收紧缝隙，把宽度留给数据格。 */
private val ExportWideCellGap = 4.dp

/** 宽屏表格的行高：与页面宽屏转置表的行高一致。 */
private val ExportWideRowHeight = StatTableRowHeight

/** 宽屏表格行头说明（形态 / 单位）的字号区间：最多折两行，过长时逐级缩字。 */
private val ExportWideLabelDetailMaxSize = 12.sp
private val ExportWideLabelDetailMinSize = 9.sp

/** 宽屏表格行头标题与列头卡文字（LvX、分解物品名）的缩字下限：与页面数据表表头的缩字下限一致。 */
private val ExportWideLabelTitleMinSize = 12.sp

/** 分解兑换块表每块并排的物品列数：金卡 18 项分 3 块、星座 / 生肖 12 项分 2 块。 */
private const val ExportWideDecomposeColumns = 6

/** 分解兑换块表里物品列头格的高度与图标尺寸。 */
private val ExportWideDecomposeHeaderHeight = 64.dp
private val ExportWideDecomposeImageSize = 32.dp

/** 技能表列头格里的技能书图标尺寸。 */
private val ExportWideSkillBookSize = 32.dp

/**
 * 「各种数据」一整节：星级数据 → 品阶数据 → 技能数据 → 分解兑换。
 *
 * 导出图整体是三栏宽屏布局，「各种数据」独占中间一列：每张表都按页面宽屏布局
 * （行方向转置）排——等级横排成列头行，每条数据各占一行、行首写数据名，
 * 所有等级一次性完整铺开，不再像手机竖屏那样把等级分成多块重复标签列。
 *
 * [showServiceDerived] 与详情页同一口径（[com.careful.hyperfvm.compose.data.cardDetail.hasActiveService]）：
 * 没开任何售后服务时直接不排「增幅攻击力」「增幅产量」这类派生行，导出图是静态渲染不分步动画。
 */
@Composable
internal fun ExportStatsSection(
    card: DefenseCard,
    amplifyBonus: Double,
    inputs: AttackInputs,
    productionInputs: ProductionInputs,
    fusionSelection: FusionSelection,
    showServiceDerived: Boolean,
) {
    LineSectionTitle(text = "各种数据", horizontalPadding = ContentSidePadding)
    if (card.blocks.isNotEmpty()) {
        ExportStarSection(card, amplifyBonus, inputs, fusionSelection, showServiceDerived)
    }
    if (card.tiers.isNotEmpty()) {
        ExportTierSection(card, inputs, fusionSelection)
    }
    ExportSkillSection(
        skill = card.skill,
        cooldownReduction = inputs.bonus.cooldownReduction,
        attackSpeeds = inputs.bonus.attackSpeeds,
        productionInputs = productionInputs,
        showServiceDerived = showServiceDerived,
    )
    card.decompose?.let { ExportDecomposeSection(it) }
}

/** 星级表的列数据与可见等级：导出渲染与「各种数据」列宽测量共用同一份推导。 */
private class ExportStarTable(val levels: List<Int>, val columns: List<StatColumn>)

/**
 * 星级表的全部列：列数据与页面同源（含攻击力路线与品阶体力附加），
 * 攻击力路线补出的「增幅攻击力」列接在卡片自己的数据列后面。
 */
private fun exportStarTable(
    card: DefenseCard,
    amplifyBonus: Double,
    inputs: AttackInputs,
    fusionSelection: FusionSelection,
): ExportStarTable {
    val blocks = card.blocks
    val fusion = card.fusion
    val levels = visibleLevels(blocks, StarLevel.Count)
    val attacks = card.attackSeries(inputs)
    val columns = buildColumns(
        blocks = blocks,
        levels = levels,
        amplifyBonus = amplifyBonus,
        healthScale = inputs.bonus.healthScale,
        attackScale = inputs.stackScale,
        fireRateReduction = inputs.bonus.fireRateReduction,
        attackIntervalReduction = inputs.bonus.attackIntervalReduction,
        cooldownReduction = inputs.bonus.cooldownReduction,
        fusionHealthBonus = { kind -> fusion?.healthAt(fusionSelection, kind) ?: 0.0 },
        // 品阶选中的不分行附加攻击力：只有标了 fusionAttack 的攻击力行会用到（脆心死神大炮），
        // 按攻击力公式吃真爱结晶与战旗马的全能增幅（[fusionAttackFinal]）。
        fusionAttackBonus = {
            fusionAttackFinal(fusion?.singleAttackAt(fusionSelection) ?: 0.0, inputs)
        },
        // 品阶选中的按行纯加值（麻辣负离子面包的灵魂链接附加）：按当前档位直接加在
        // 标了 fusionBonus 的行上，不乘任何倍率。
        fusionRowBonus = { effect -> fusion?.rowAttackBonusAt(fusionSelection, effect) ?: 0.0 },
    ) + attacks.map { series ->
        StatColumn(
            title = series.title,
            values = levels.map { level ->
                series.values.getOrNull(level).orEmpty().ifEmpty { MissingCellText }
            },
            amplified = series.amplified,
            detail = series.detail,
            // 售后服务派生列：没开任何售后服务时导出图同样不排这一行。
            serviceDerived = true,
        )
    }
    return ExportStarTable(levels = levels, columns = columns)
}

/** 星级数据一节：列数据与页面同源（含攻击力路线与品阶体力附加），只把表格换成不分块的静态排版。 */
@Composable
private fun ExportStarSection(
    card: DefenseCard,
    amplifyBonus: Double,
    inputs: AttackInputs,
    fusionSelection: FusionSelection,
    showServiceDerived: Boolean,
) {
    StatSectionTitle("星级数据")
    card.starTableWarning?.let { warning -> WarningCard(text = warning) }
    val table = exportStarTable(card, amplifyBonus, inputs, fusionSelection)
    ExportLevelTable(
        columns = if (showServiceDerived) table.columns else table.columns.filterNot { it.serviceDerived },
        levels = table.levels,
        levelHeader = "星级",
        levelCell = { level, modifier -> StatStarCell(StarLevel.of(level), modifier) },
    )
}

/**
 * 导出图「各种数据」列的逻辑宽度：由星级数据表决定。
 *
 * 星级数据最多有 19 个等级列，每格按导出字号（title4 Medium）实测最长数值，
 * 再加上文字留白与最小格宽；整列宽 = 版心留白 + 左侧行头列 + 各等级数据格 + 格子间距。
 * 星级表不需要那么宽时不低于 [ExportStatsColumnWidth]，保证技能表与分解表仍排得开；
 * 没有星级数据或卡还没就绪时同样退回 [ExportStatsColumnWidth]。
 * [showServiceDerived] 为 false 时派生列不参与测宽，与导出图实际排出的行同一口径。
 *
 * 测量固定用 1x 密度、1 倍字体缩放，与导出图自身「固定 3x、不随系统字体缩放」的口径一致。
 */
@Composable
internal fun rememberExportStatsColumnWidth(
    card: DefenseCard?,
    amplifyBonus: Double,
    inputs: AttackInputs,
    fusionSelection: FusionSelection,
    showServiceDerived: Boolean,
): Dp {
    if (card == null || card.blocks.isEmpty()) return ExportStatsColumnWidth
    val textMeasurer = rememberTextMeasurer()
    val fontSize = MiuixTheme.textStyles.title4.fontSize
    return remember(card, amplifyBonus, inputs, fusionSelection, showServiceDerived, fontSize) {
        val table = exportStarTable(card, amplifyBonus, inputs, fusionSelection)
        val baseDensity = Density(1f, 1f)
        // 数值格实际用常规字重渲染，按更宽的 Medium 量宽就同时覆盖两者。
        val style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.Medium)
        val widest = table.columns
            .filter { showServiceDerived || !it.serviceDerived }
            .flatMap { it.values }
            .maxOfOrNull { text ->
                textMeasurer.measure(
                    text = text,
                    style = style,
                    maxLines = 1,
                    softWrap = false,
                    density = baseDensity,
                ).size.width
            } ?: 0
        val cellWidth = (with(baseDensity) { widest.toDp() } + StatCellTextPadding * 2)
            .coerceAtLeast(StatCellMinWidth)
        val tableWidth = StatsSidePadding * 2 +
            ExportWideLabelWidth +
            cellWidth * table.levels.size +
            ExportWideCellGap * table.levels.size
        tableWidth.coerceAtLeast(ExportStatsColumnWidth)
    }
}

/**
 * 品阶数据一节：与页面一致，展示卡片自己的原始曲线，不叠售后服务里的倍率加值；
 * 标了 [com.careful.hyperfvm.compose.data.cardDetail.StatRow.fusionBonus] 的行
 * （麻辣负离子面包的「电流攻击力」）例外：灵魂融合的电流附加按 [fusionSelection]
 * 当前档位直接叠在原始值上；标了 [com.careful.hyperfvm.compose.data.cardDetail.StatRow.fusionTierAttack]
 * 的行（火炉菠萝面包的「攻击力 / 灵魂融合」）逐档按完整攻击力公式现算
 * （[fusionTierAttackFinal]，吃食神谱 / 结晶 / 图鉴 / 金卡援护与平射 / 反弹 / 全能增幅），
 * 不受品阶开关影响，与页面同一口径。
 */
@Composable
private fun ExportTierSection(card: DefenseCard, inputs: AttackInputs, fusionSelection: FusionSelection) {
    StatSectionTitle("品阶数据")
    val blocks = card.tiers
    val fusion = card.fusion
    val levels = visibleLevels(blocks, blocks.maxOf { block -> block.rows.maxOf { it.values.size } })
    val columns = buildColumns(
        blocks,
        levels,
        amplifyBonus = 0.0,
        healthScale = 1.0,
        fusionRowBonus = { effect -> fusion?.rowAttackBonusAt(fusionSelection, effect) ?: 0.0 },
        fusionTierAttack = { raw -> card.fusionTierAttackFinal(raw, inputs) },
    )
    ExportLevelTable(
        columns = columns,
        levels = levels,
        levelHeader = "品阶",
        levelCell = { level, modifier -> StatTierCell(level, modifier) },
    )
}

/**
 * 星级 / 品阶表的宽屏排版：第一行是「等级名 + 各等级列头格」，往下每条数据各占一行、
 * 行首写数据名；所有等级横向铺开，数据格与列头格逐列对齐。
 */
@Composable
private fun ExportLevelTable(
    columns: List<StatColumn>,
    levels: List<Int>,
    levelHeader: String,
    levelCell: @Composable (level: Int, modifier: Modifier) -> Unit,
) {
    if (columns.isEmpty() || levels.isEmpty()) return
    val normalColors = CardDefaults.defaultColors()
    val amplifiedColors = accentCardColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StatsSidePadding)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(ExportWideCellGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ExportWideCellGap),
        ) {
            StatHeaderText(
                text = levelHeader,
                modifier = Modifier.width(ExportWideLabelWidth),
                height = ExportWideRowHeight,
            )
            levels.forEach { level ->
                levelCell(level, Modifier.weight(1f))
            }
        }
        columns.forEach { column ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ExportWideCellGap),
            ) {
                ExportWideStatLabel(
                    title = column.title,
                    detail = column.detail,
                    unit = column.unit,
                    modifier = Modifier.width(ExportWideLabelWidth),
                )
                levels.indices.forEach { index ->
                    StatValueCell(
                        text = column.values.getOrElse(index) { MissingCellText },
                        modifier = Modifier.weight(1f),
                        colors = if (column.amplified) amplifiedColors else normalColors,
                    )
                }
            }
        }
    }
}

/**
 * 宽屏表格的行头文字：上半行写数据名，下半行写形态 / 单位说明（有才写）。
 *
 * 标题与数值格同档（title4 封顶、放不下时逐级缩字），不再固定用小号字；
 * 说明从 12sp 起步，最多折两行，不会把行头列撑宽或把行高撑高。
 */
@Composable
private fun ExportWideStatLabel(
    title: String,
    detail: String,
    unit: String,
    modifier: Modifier = Modifier,
) {
    val sub = listOf(detail, unit).filter { it.isNotEmpty() }.joinToString("，")
    val titleSize = MiuixTheme.textStyles.title4.fontSize
    Box(
        modifier = modifier.height(ExportWideRowHeight),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontSize = titleSize,
                lineHeight = 20.sp,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = ExportWideLabelTitleMinSize,
                    maxFontSize = titleSize,
                    stepSize = 0.5.sp,
                ),
            )
            if (sub.isNotEmpty()) {
                Text(
                    text = "（$sub）",
                    fontSize = ExportWideLabelDetailMaxSize,
                    lineHeight = 13.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    autoSize = TextAutoSize.StepBased(
                        minFontSize = ExportWideLabelDetailMinSize,
                        maxFontSize = ExportWideLabelDetailMaxSize,
                        stepSize = 0.5.sp,
                    ),
                )
            }
        }
    }
}

/** 技能数据一节：等级格带技能书、表格下方补技能说明与技能点总计，口径与页面一致。 */
@Composable
private fun ExportSkillSection(
    skill: CardSkill,
    cooldownReduction: Double,
    attackSpeeds: List<Double>,
    productionInputs: ProductionInputs,
    showServiceDerived: Boolean,
) {
    StatSectionTitle("技能数据")
    if (!skill.supported) {
        SkillUnsupportedCard()
        return
    }
    // 个别卡只记了技能数值、没记技能点，这时不铺技能点列与总计卡。
    val hasCosts = skill.costs.size == CardSkill.LevelCount - 1
    val columns = skillColumns(skill, hasCosts, cooldownReduction, attackSpeeds, productionInputs)
        .let { list -> if (showServiceDerived) list else list.filterNot { it.serviceDerived } }
    ExportSkillTable(skill, columns)
    if (skill.detail.isNotEmpty() && skill.detail != skill.title) {
        Text(
            text = skill.detail,
            modifier = Modifier
                .padding(horizontal = StatsSidePadding)
                .padding(bottom = 16.dp),
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
    if (hasCosts) {
        SkillCostCard(skill = skill, rowDirection = true)
    }
}

/**
 * 技能表的宽屏转置排版：第一行是「技能等级 + Lv0~Lv8 列头格」，
 * 往下每条技能各占一行、行首写技能名；所有等级横向铺开，不再分块重复行头。
 */
@Composable
private fun ExportSkillTable(skill: CardSkill, columns: List<SkillColumn>) {
    if (columns.isEmpty()) return
    val normalColors = CardDefaults.defaultColors()
    val amplifiedColors = accentCardColors()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StatsSidePadding)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(ExportWideCellGap),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(ExportWideCellGap),
        ) {
            StatHeaderText(
                text = SkillLevelHeader,
                modifier = Modifier.width(ExportWideLabelWidth),
                height = ExportWideRowHeight,
            )
            repeat(CardSkill.LevelCount) { level ->
                StatLabelCell(
                    modifier = Modifier.weight(1f),
                    height = ExportWideRowHeight,
                ) {
                    ExportWideSkillLevel(level = level, image = skillBookImageOf(skill, level))
                }
            }
        }
        columns.forEach { column ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(ExportWideCellGap),
            ) {
                ExportWideStatLabel(
                    title = column.title,
                    detail = column.detail,
                    unit = "",
                    modifier = Modifier.width(ExportWideLabelWidth),
                )
                repeat(CardSkill.LevelCount) { level ->
                    StatValueCell(
                        text = column.values.getOrElse(level) { MissingCellText },
                        modifier = Modifier.weight(1f),
                        colors = if (column.amplified) amplifiedColors else normalColors,
                    )
                }
            }
        }
    }
}

/** 宽屏技能表的等级列头格：技能书图 + Lv 文字；格宽比手机端窄，图文间距收紧。 */
@Composable
private fun ExportWideSkillLevel(level: Int, image: String?) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (image != null) {
            PackImage(
                id = image,
                modifier = Modifier.size(ExportWideSkillBookSize),
                contentDescription = "技能书",
                contentScale = ContentScale.Fit,
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        val titleSize = MiuixTheme.textStyles.title4.fontSize
        Text(
            text = "Lv$level",
            fontSize = titleSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurfaceContainer,
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(
                minFontSize = ExportWideLabelTitleMinSize,
                maxFontSize = titleSize,
                stepSize = 0.5.sp,
            ),
        )
    }
}

/**
 * 分解兑换一节的宽屏转置块表：物品横排成列头行，分解 / 兑换各占一行、行首写行名；
 * 物品项较多时按 [ExportWideDecomposeColumns] 个一块分块横排，整表不横向滚动。
 */
@Composable
private fun ExportDecomposeSection(decompose: CardDecompose) {
    StatSectionTitle("分解兑换数据")
    val labels = decompose.labels
    val normalColors = CardDefaults.defaultColors()
    val chunks = decompose.entries.indices.chunked(ExportWideDecomposeColumns)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StatsSidePadding)
            .padding(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        chunks.forEach { chunk ->
            Column(verticalArrangement = Arrangement.spacedBy(ExportWideCellGap)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(ExportWideCellGap),
                ) {
                    StatHeaderText(
                        text = "物品类型",
                        modifier = Modifier.width(ExportWideLabelWidth),
                        height = ExportWideDecomposeHeaderHeight,
                    )
                    repeat(ExportWideDecomposeColumns) { slot ->
                        val index = chunk.getOrNull(slot)
                        if (index != null) {
                            val entry = decompose.entries[index]
                            ExportWideDecomposeItemCell(
                                entry = entry,
                                name = labels.getOrElse(index) { entry.image },
                                modifier = Modifier.weight(1f),
                            )
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
                DecomposeHeaders.forEachIndexed { row, header ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(ExportWideCellGap),
                    ) {
                        StatHeaderText(
                            text = header,
                            modifier = Modifier.width(ExportWideLabelWidth),
                            height = ExportWideRowHeight,
                        )
                        repeat(ExportWideDecomposeColumns) { slot ->
                            val index = chunk.getOrNull(slot)
                            if (index != null) {
                                val entry = decompose.entries[index]
                                StatValueCell(
                                    text = decomposeText(if (row == 0) entry.decompose else entry.exchange),
                                    modifier = Modifier.weight(1f),
                                    colors = normalColors,
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

/** 宽屏分解兑换表的物品列头格：物品图 + 展示名，窄格内逐级缩字，折不下就省略。 */
@Composable
private fun ExportWideDecomposeItemCell(
    entry: DecomposeEntry,
    name: String,
    modifier: Modifier = Modifier,
) {
    StatLabelCell(
        modifier = modifier,
        height = ExportWideDecomposeHeaderHeight,
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PackImage(
                id = entry.image,
                modifier = Modifier.size(ExportWideDecomposeImageSize),
                contentDescription = name,
                contentScale = ContentScale.Fit,
            )
            val titleSize = MiuixTheme.textStyles.title4.fontSize
            Text(
                text = name,
                modifier = Modifier.padding(start = 5.dp),
                fontSize = titleSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = ExportWideLabelTitleMinSize,
                    maxFontSize = titleSize,
                    stepSize = 0.5.sp,
                ),
            )
        }
    }
}
