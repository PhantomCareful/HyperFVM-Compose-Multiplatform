package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.importantCardColors
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StarLevel
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.StatValue
import com.careful.hyperfvm.compose.data.cardDetail.amplified
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.isTabletLandscape
import kotlin.math.floor
import kotlin.math.round
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollHorizontal

/** 内容区的左右边距：与「基本资料」版块、页面其它卡片一致。 */
private val StatsSidePadding = 12.dp

/** 表格左侧星级列的宽度：放得下 32dp 的星级图与 M / U。 */
private val StatLevelWidth = 72.dp

/** 单元格之间的横向 / 纵向间隙：每个数据格单独一张卡，用缝隙把格子分开。 */
private val StatCellGap = 8.dp

/** 量格子宽度时在最长内容两侧预留的留白，避免文字贴着卡片边缘。 */
private val StatCellTextPadding = 10.dp

/** 格子最小宽度：内容都很短时也不至于窄得太碎。 */
private val StatCellMinWidth = 64.dp

/** 星级 / 技能表用 title4（18sp）字号，行高与表头相应加高。 */
private val StatTableHeaderHeight = 40.dp
private val StatTableRowHeight = 46.dp

/** 数据包里的星级图是 57×55，表格里画 32dp 就够看清星数。 */
private val StatStarImageSize = 32.dp

/** 物品图与物品名之间的间隔。 */
private val DecomposeNameGap = 10.dp

/** 量物品列宽度时给名称右侧留的余量，避免实测宽度的取整把最后一个字挤掉。 */
private val DecomposeNameSlack = 4.dp

/** 分解兑换的物品图：与 Java 版 `decompose_image_id_*` 一致，40dp 见方。 */
private val DecomposeImageSize = 40.dp

/** BasicComponent 的默认内边距：分解兑换的物品卡也按这个口径留白。 */
private val BasicComponentInsideMargin = 16.dp

/** 分解兑换的行高：物品图 + 上下各 16dp，右侧「分解 / 兑换」数值卡跟着用同一高度。 */
private val DecomposeRowHeight = DecomposeImageSize + BasicComponentInsideMargin * 2

/** 技能点列的列名：跟在技能数值列后面，写「从这一级升到下一级」要多少技能点。 */
private const val SkillCostHeader = "技能点"

/** 等级列里的技能书图标：与分解兑换表的物品图同为 40dp；图与 Lv 文字的间距也跟分解表一致。 */
private val SkillBookCellImageSize = DecomposeImageSize
private val SkillBookCellGap = DecomposeNameGap

/** 技能表的等级列比星级列宽：一本 40dp 技能书 + Lv 文字 + 两侧 16dp 留白。 */
private val SkillLevelWidth = 112.dp

/** 技能表的行高：技能书 40dp 上下各留 16dp，与分解兑换表同高，三列齐平。 */
private val SkillRowHeight = DecomposeImageSize + BasicComponentInsideMargin * 2

/** 居中标题两侧的分隔线：1dp 细线，颜色与 summary 文字一致。 */
private val SectionTitleLineThickness = 1.dp
private val SectionTitleLineGap = 12.dp

/**
 * 「各种数据」版块：星级数据 → 品阶数据 → 技能数据（含技能点）→ 分解兑换数据。
 *
 * 四节按数据有无自动显隐：28 张拐卡都没有品阶数据（品阶表只有融合卡的 `star_fusion`
 * 才有），这一节在这些卡上整块不出现；不支持技能的卡同样不出技能节。
 *
 * 星级 / 品阶是同一套结构（[StatBlock]），共用 [StatTable]；技能数据是等级做行，
 * 技能数值与技能点各占一列（技能点列写「这一级升到下一级」的消耗，四段小计的
 * 口径与 Java 版一致），等级格左侧带这一级升级用的技能书，表下方再放一张总计卡。
 *
 * PAD 横屏上四节改为两列并排：星级表行数最多，单独占左列；品阶 / 技能 / 分解兑换
 * 依次排进右列。两列共用同一份纵向滚动，不用一路往下翻；竖屏 PAD 保持单列
 * （与强卡计算器的分栏口径一致）。
 *
 * [amplifyBonus] 是「参与计算」里打开的加成（如毛血旺的「增幅倍率提升0.1」）：
 * 只加在增幅倍率表的每一格上，体力、攻击力这类表不跟着变。
 */
@Composable
internal fun CardStatsTab(card: DefenseCard, padding: PaddingValues, amplifyBonus: Double) {
    // 布局判定要在组合里读：LazyColumn 的 content 块不是 @Composable 上下文。
    val tabletLandscape = isTabletLandscape()
    LazyColumn(
        // 铺满内容区：内容不满一屏时空白处的手势也能进列表，折叠与回弹才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 12.dp,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        if (tabletLandscape) {
            // 左列放行数最多的星级表，右列叠其它三节；整页仍只有一份纵向滚动。
            item(key = "tabletSections") { TabletStatsSections(card, amplifyBonus) }
        } else {
            if (card.blocks.isNotEmpty()) {
                item(key = "starSection") { StarSection(card.blocks, amplifyBonus) }
            }
            if (card.tiers.isNotEmpty()) {
                item(key = "tierSection") { TierSection(card.tiers, amplifyBonus) }
            }
            if (card.skill.supported) {
                item(key = "skillSection") { SkillSection(card.skill) }
            }
            if (card.decompose != null) {
                item(key = "decomposeSection") { DecomposeSection(card) }
            }
        }
    }
}

/** PAD 横屏的两列版块：左列星级表，右列品阶 / 技能 / 分解兑换。 */
@Composable
private fun TabletStatsSections(card: DefenseCard, amplifyBonus: Double) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.weight(1f)) {
            if (card.blocks.isNotEmpty()) StarSection(card.blocks, amplifyBonus)
        }
        Column(modifier = Modifier.weight(1f)) {
            if (card.tiers.isNotEmpty()) TierSection(card.tiers, amplifyBonus)
            if (card.skill.supported) SkillSection(card.skill)
            if (card.decompose != null) DecomposeSection(card)
        }
    }
}

/**
 * 小节标题：居中，字号 / 字重 / 颜色与 BasicComponent 的 title 一致
 * （headline1 字号 + Medium + onBackground），左右各带一条 1dp 细线
 * （颜色取 summary 文字的 onSurfaceVariantSummary），把不同版块从视觉上分开。
 */
@Composable
private fun StatSectionTitle(text: String) {
    val lineColor = MiuixTheme.colorScheme.onSurfaceVariantSummary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StatsSidePadding)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SectionTitleLine(color = lineColor)
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = SectionTitleLineGap),
            fontSize = MiuixTheme.textStyles.headline1.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onBackground,
            maxLines = 1,
        )
        SectionTitleLine(color = lineColor)
    }
}

/** 标题两侧的细分隔线：占满剩余宽度，与标题垂直居中。 */
@Composable
private fun RowScope.SectionTitleLine(color: Color) {
    Box(
        modifier = Modifier
            .weight(1f)
            .height(SectionTitleLineThickness)
            .background(color),
    )
}

/** 星级数据一节：居中标题 + 一张表。手机上按节拆成 LazyColumn 的 item。 */
@Composable
private fun StarSection(blocks: List<StatBlock>, amplifyBonus: Double) {
    StatSectionTitle("星级数据")
    StatTable(blocks, amplifyBonus)
}

/** 品阶数据一节，结构同星级数据。 */
@Composable
private fun TierSection(blocks: List<StatBlock>, amplifyBonus: Double) {
    StatSectionTitle("品阶数据")
    StatTable(blocks, amplifyBonus)
}

/** 分解兑换一节：居中标题 + 单元格表。 */
@Composable
private fun DecomposeSection(card: DefenseCard) {
    if (card.decompose == null) return
    StatSectionTitle("分解兑换数据")
    DecomposeTable(card)
}

/**
 * 一张星级 / 品阶表：星级做行，每条曲线做一列。
 *
 * 一个版块只出一张表：能量喵的平射 / 投手 / 体力这些 Block 的行全部摊平进同一张表，
 * 共用最左侧固定的星级列和同一个横向滚动位置，而不是每个 Block 各滚各的。
 *
 * 整张表不再包在一张大 Card 里：表头直接画在页面底色上，星级列与每个数据格
 * 各是一张 [AppCard]，带 Sink 按压反馈，看起来就像一格一格的单元格。
 * 星级列卡片与右侧第一列数据卡之间也留一个 8dp 的格子缝，与列内节奏一致。
 *
 * 格子宽度按整张表里最长的表头 / 数值实测，内容短就窄、内容长就宽，
 * 不会为了填满屏幕把卡片拉得很空。星级列固定在最左侧，画数据包里的
 * `star_image_0..16`（Max / Ultra 写 M / U）；数据列往屏幕右缘之外排开，
 * 超出屏幕的部分靠横向滑动查看，由 [overScrollHorizontal] 做越界回弹；
 * 内容末尾留 12dp，滑到最后一列时卡片不会贴住屏幕边缘。
 *
 * [amplifyBonus] 打开时，增幅倍率表的那几列换成 Important 强调配色。
 *
 * 块标题不再单独占一行：行标签自带「倍率 / 体力」这类词时直接当表头，只有
 * 「不转 / 二转」这种纯形态名才补上块标题（见 [columnLabel]）。
 */
@Composable
private fun StatTable(blocks: List<StatBlock>, amplifyBonus: Double) {
    val levels = remember(blocks) { visibleStars(blocks) }
    val columns = remember(blocks, levels, amplifyBonus) { buildColumns(blocks, levels, amplifyBonus) }
    val cellWidth = rememberStatCellWidth(
        labels = columns.map { it.label },
        values = columns.flatMap { it.values },
    )
    val scrollState = rememberScrollState()
    val normalColors = CardDefaults.defaultColors()
    val amplifiedColors = importantCardColors()
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            // 右侧不加外边距：数据列排到屏幕右缘之外，靠横滑查看；
            // 末尾的 12dp 写在横向滚动内部（见下），只有滑到最后一张卡时才会露出来。
            .padding(start = StatsSidePadding)
            .padding(bottom = 16.dp),
    ) {
        // 左列与数据列之间也留一个格子缝；数据列宽度要跟着扣掉这份间距。
        val dataWidth = maxWidth - StatLevelWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            Column(
                modifier = Modifier.width(StatLevelWidth),
                verticalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                // 星级列不写表头：右侧数据列的表头（「不转倍率」等）已经说明每列是什么，
                // 左边只留一段同高的空位，星级格与数据格仍然逐行对齐。
                Spacer(modifier = Modifier.fillMaxWidth().height(StatTableHeaderHeight))
                levels.forEach { level ->
                    StatStarCell(level, modifier = Modifier.fillMaxWidth())
                }
            }
            Row(
                modifier = Modifier
                    .width(dataWidth)
                    // 旧重载没有越界效果，ScrollableDefaults 在 1.13 又退回 AOSP 拉伸；
                    // 用 miuix 自己的 modifier 才能拿到和纵向列表一致的弹簧回弹。
                    .horizontalScroll(scrollState)
                    .overScrollHorizontal(
                        isEnabled = { scrollState.canScrollBackward || scrollState.canScrollForward },
                    )
                    // 末尾留出右边距：滑到最后一张卡时不贴住屏幕边缘。
                    // padding 写在横向滚动内侧，跟着内容一起滑走，不影响滑动中的右缘出血。
                    .padding(end = StatsSidePadding),
                horizontalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                columns.forEach { column ->
                    Column(
                        modifier = Modifier.width(cellWidth),
                        verticalArrangement = Arrangement.spacedBy(StatCellGap),
                    ) {
                        StatHeaderText(text = column.label, modifier = Modifier.fillMaxWidth())
                        column.values.forEach { text ->
                            StatValueCell(
                                text = text,
                                modifier = Modifier.fillMaxWidth(),
                                colors = if (column.amplified) amplifiedColors else normalColors,
                            )
                        }
                    }
                }
            }
        }
    }
}

/** 摊平后的一列：表头文字、逐星级的格子文字，以及这一列是否吃过增幅。 */
private class StatColumn(
    val label: String,
    val values: List<String>,
    val amplified: Boolean,
)

/** 把各 Block 的行按顺序摊平成列；增幅加成只作用在增幅倍率行上。 */
private fun buildColumns(
    blocks: List<StatBlock>,
    levels: List<StarLevel>,
    amplifyBonus: Double,
): List<StatColumn> = blocks.flatMap { block ->
    val bonus = if (block.kind == StatKind.Amplify) amplifyBonus else 0.0
    block.rows.map { row ->
        StatColumn(
            label = columnLabel(block, row),
            values = levels.map { level -> statText(row.valueAt(level), bonus, row.cap) },
            amplified = bonus != 0.0,
        )
    }
}

/**
 * 整张表统一的格子宽度：把最长的表头与数值实测出来，再加上两侧文字留白。
 *
 * 宽度贴着内容走，数据短的表就不会出现一张很宽、中间只有一个数的空卡。
 */
@Composable
private fun rememberStatCellWidth(labels: List<String>, values: List<String>): Dp {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val fontSize = MiuixTheme.textStyles.title4.fontSize
    return remember(labels, values, density, fontSize) {
        // 表头用 Medium、数值用 Normal，按更宽的 Medium 量就同时覆盖两者。
        val style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.Medium)
        val widest = (labels + values).maxOfOrNull { text ->
            textMeasurer.measure(text, style, maxLines = 1).size.width
        } ?: 0
        with(density) { widest.toDp() } + StatCellTextPadding * 2
    }.coerceAtLeast(StatCellMinWidth)
}

/** 裸表头：数据名直接画在页面底色上，不包 Card，与下方数据格同宽对齐。 */
@Composable
private fun StatHeaderText(text: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.height(StatTableHeaderHeight),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = MiuixTheme.textStyles.title4.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            autoSize = rememberStatAutoSize(),
        )
    }
}

/**
 * 一个数据格：单独一张小卡，带 Sink 按压反馈；[colors] 传 Important 配色时
 * 表示这一列已经吃过增幅加成，底色跟着换成强调色。
 */
@Composable
private fun StatValueCell(
    text: String,
    modifier: Modifier = Modifier,
    colors: CardColors,
    height: Dp = StatTableRowHeight,
) {
    AppCard(
        modifier = modifier.height(height),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 12.dp,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 空 onClick 只为拿按压反馈：单元格本身没有跳转目标。
        onClick = {},
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                text = text,
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                color = colors.contentColor,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSize = rememberStatAutoSize(),
            )
        }
    }
}

/**
 * 星级格：0~16 星用星级图，Max / Ultra 用大写字母。
 *
 * 星级图与强卡成功率计算器同一套（`star_image_*`），不必另做图标。
 */
@Composable
private fun StatStarCell(level: StarLevel, modifier: Modifier = Modifier) {
    StatLabelCell(modifier = modifier) {
        when (level) {
            StarLevel.Max -> Text(
                text = "M",
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
            )
            StarLevel.Ultra -> Text(
                text = "U",
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onSurfaceContainer,
            )
            else -> PackImage(
                id = "star_image_${level.label}",
                modifier = Modifier.size(StatStarImageSize),
                contentDescription = "${level.label}星",
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/**
 * 左侧固定列（星级图 / 技能等级 / 分解物品）的单元格：与数值格同一套小卡，
 * 带 Sink 按压反馈，左右两列才像同一张表格里的格子。
 */
@Composable
private fun StatLabelCell(
    modifier: Modifier = Modifier,
    height: Dp = StatTableRowHeight,
    contentAlignment: Alignment = Alignment.Center,
    content: @Composable BoxScope.() -> Unit,
) {
    AppCard(
        modifier = modifier.height(height),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 12.dp,
        colors = CardDefaults.defaultColors(),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 空 onClick 只为拿按压反馈：左列格子和数值格一样没有跳转目标。
        onClick = {},
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = contentAlignment, content = content)
    }
}

/**
 * 表头文字：能直接看懂的标签原样用；只有「不转 / 二转」这种纯形态名才补块标题，
 * 否则能量喵的平射与投手两张表都会只剩「不转 / 二转」，分不清是哪一项。
 */
private fun columnLabel(block: StatBlock, row: StatRow): String {
    if (row.label == block.title) return block.title
    if (row.label in FormOnlyLabels) {
        return block.title.removeSuffix("倍率") + "·" + row.label
    }
    return row.label
}

/** star_detail 里只写形态、不写属性的行标签。 */
private val FormOnlyLabels = setOf("不转", "一转", "二转", "三转", "四转", "终转")

/** 表格里统一的阶梯字号：title4（18sp）封顶，列宽不够时逐级缩字，下限 12sp。 */
@Composable
private fun rememberStatAutoSize(): TextAutoSize {
    val fontSize = MiuixTheme.textStyles.title4.fontSize
    return remember(fontSize) {
        TextAutoSize.StepBased(minFontSize = 12.sp, maxFontSize = fontSize, stepSize = 0.5.sp)
    }
}

/**
 * 技能数据一节：等级做左侧固定列，右侧是技能数值与技能点两列，
 * 与星级表同一套单元格语言；技能点数据完整时，表下方再补一张总计卡。
 *
 * 表头直接用技能名（如「冷却时间」），不再另起「技能提升：xxx」一行——
 * 那行会和上面的「技能数据」小标题抢位置。
 */
@Composable
private fun SkillSection(skill: CardSkill) {
    StatSectionTitle("技能数据")
    // 个别卡只记了技能数值、没记技能点，这时不铺最后一列与总计卡。
    val hasCosts = skill.costs.size == CardSkill.LevelCount - 1
    SkillValueTable(skill = skill, showCosts = hasCosts)
    // 糖人马、星穹马这类一个技能提升两项，`skill_detail` 里逐行列出；
    // 表头只放得下一个名字，多出来的说明补在表尾。
    if (skill.detail != skill.title) {
        Text(
            text = skill.detail,
            modifier = Modifier
                .padding(horizontal = StatsSidePadding)
                .padding(bottom = 16.dp),
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
    if (hasCosts) SkillCostCard(skill)
}

/**
 * 技能数值表：Lv0~Lv8 从上到下一行一级，右侧依次是技能数值与技能点两列。
 * 与星级表一致：等级列卡片与右侧第一列数据卡之间留一个 8dp 的格子缝。
 *
 * 等级格里带着这一级升级用的技能书（Lv0 是起始等级、没有书，只写文字）；
 * 技能点格是「从这一级升到下一级」的消耗，Lv8 已经满级，画「—」。
 *
 * 行高跟分解兑换表一致（[SkillRowHeight] = 40dp 图 + 上下 16dp）：
 * 等级列里的技能书不贴卡片上下缘，三列格子逐行齐平。
 */
@Composable
private fun SkillValueTable(skill: CardSkill, showCosts: Boolean) {
    val values = remember(skill) { skill.values.map { statText(it) } }
    val valueWidth = rememberStatCellWidth(labels = listOf(skill.title), values = values)
    // Lv0~Lv7 是「升到下一级」的消耗，最后一行满级没有下一级。
    val costTexts = remember(skill, showCosts) {
        if (showCosts) skill.costs.map { it.toString() } + MissingCellText else emptyList()
    }
    val costWidth = rememberStatCellWidth(labels = listOf(SkillCostHeader), values = costTexts)
    val scrollState = rememberScrollState()
    val normalColors = CardDefaults.defaultColors()
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding)
            .padding(bottom = 16.dp),
    ) {
        // 与星级表一致：左列与数据列之间也留一个格子缝，数据列宽度扣掉这份间距。
        val dataWidth = maxWidth - SkillLevelWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            Column(
                modifier = Modifier.width(SkillLevelWidth),
                verticalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                // 与星级表一致：等级列表头留空，数值列的表头写技能名。
                Spacer(modifier = Modifier.fillMaxWidth().height(StatTableHeaderHeight))
                repeat(CardSkill.LevelCount) { level ->
                    StatLabelCell(modifier = Modifier.fillMaxWidth(), height = SkillRowHeight) {
                        SkillLevelCell(level = level, image = skillBookImageOf(skill, level))
                    }
                }
            }
            Row(
                modifier = Modifier
                    .width(dataWidth)
                    .horizontalScroll(scrollState)
                    .overScrollHorizontal(
                        isEnabled = { scrollState.canScrollBackward || scrollState.canScrollForward },
                    )
                    // 与星级表一致：窄屏放不下时滑到尽头，卡片不贴住屏幕右缘。
                    .padding(end = StatsSidePadding),
                horizontalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                Column(
                    modifier = Modifier.width(valueWidth),
                    verticalArrangement = Arrangement.spacedBy(StatCellGap),
                ) {
                    StatHeaderText(text = skill.title, modifier = Modifier.fillMaxWidth())
                    values.forEach { text ->
                        StatValueCell(
                            text = text,
                            modifier = Modifier.fillMaxWidth(),
                            colors = normalColors,
                            height = SkillRowHeight,
                        )
                    }
                }
                if (showCosts) {
                    Column(
                        modifier = Modifier.width(costWidth),
                        verticalArrangement = Arrangement.spacedBy(StatCellGap),
                    ) {
                        StatHeaderText(text = SkillCostHeader, modifier = Modifier.fillMaxWidth())
                        costTexts.forEach { text ->
                            StatValueCell(
                                text = text,
                                modifier = Modifier.fillMaxWidth(),
                                colors = normalColors,
                                height = SkillRowHeight,
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * 等级格：Lv1~Lv8 左侧带这一级升级用的技能书图，右边写 Lv 文字；
 * Lv0 是起始等级、不消耗技能书，只有文字。
 *
 * 技能书与分解兑换表的物品图同为 40dp，左右内边距用 BasicComponent 的 16dp；
 * 行高也用 [SkillRowHeight]，图在上下方向同样留 16dp。
 */
@Composable
private fun SkillLevelCell(level: Int, image: String?) {
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = BasicComponentInsideMargin),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (image != null) {
            PackImage(
                id = image,
                modifier = Modifier.size(SkillBookCellImageSize),
                contentDescription = "技能书",
                contentScale = ContentScale.Fit,
            )
            Spacer(modifier = Modifier.width(SkillBookCellGap))
        }
        Text(
            text = "Lv$level",
            fontSize = MiuixTheme.textStyles.title4.fontSize,
            fontWeight = FontWeight.Medium,
            color = MiuixTheme.colorScheme.onSurfaceContainer,
            maxLines = 1,
            autoSize = rememberStatAutoSize(),
        )
    }
}

/**
 * 某一级升级用的技能书图：`costs` 第 i 格是「Lv i → Lv i+1」的消耗，
 * 四段共用一本书，按 [SkillCostGroups] 反查。Lv0 是起始等级，没有书。
 */
private fun skillBookImageOf(skill: CardSkill, level: Int): String? {
    if (level <= 0) return null
    val group = SkillCostGroups.indexOfFirst { (level - 1) in it }
    return if (group >= 0) skill.costImages.getOrNull(group) else null
}

/** 没有数据的格子统一画这一横。 */
private const val MissingCellText = "—"

/** 表头只画有数据的星级行（取所有列的并集）；整块都没数据时退回 0~16 星。 */
private fun visibleStars(blocks: List<StatBlock>): List<StarLevel> {
    val levels = StarLevel.entries.filter { level ->
        blocks.any { block -> block.rows.any { row -> row.valueAt(level) !is StatValue.Missing } }
    }
    return levels.ifEmpty { StarLevel.Standard }
}

/**
 * 格子里的文字：能算的数字去掉多余的小数点（2.0 → 2、550.0 → 550），
 * 只有文案的格子原样展示（如「1%」），没有数据的格子画「—」。
 *
 * [amplifyBonus] 是倍率表专用的加成，非倍率表传入 0；[cap] 是这一行的强制归零上限，
 * 加成后超过上限的格子按 0 展示（火盆 3.2 / 3.52、金牛座 6 / 7.2001）。
 */
private fun statText(value: StatValue, amplifyBonus: Double = 0.0, cap: Double? = null): String = when (value) {
    is StatValue.Num -> formatStatNumber(amplified(value.value, amplifyBonus, cap))
    is StatValue.Text -> value.text
    StatValue.Missing -> "—"
}

/**
 * 表格里的数字：保留至多三位小数再收口。
 *
 * 加上「提升0.1」这类小数后 double 会带出 1.7999999999999998 这种尾巴，
 * 统一按三位小数收口（卡表里的小数最多三位）；整数去掉小数点。
 */
private fun formatStatNumber(value: Double): String {
    val rounded = round(value * 1000) / 1000
    return if (rounded == floor(rounded)) rounded.toLong().toString() else rounded.toString()
}

/**
 * 分解兑换表：物品做左侧固定列，分解 / 兑换两列各自是单元格。
 *
 * 与星级 / 技能表同一套语言：表头裸排，每一格（含物品图与名称）单独一张小卡。
 * 三列都按内容定宽，整表可横向滑动——左右缘与星级表一致留 12dp。
 *
 * 物品卡的内边距用 BasicComponent 的 16dp，行高随图（40dp）加到 72dp；
 * 右侧「分解 / 兑换」两列数值卡用同一高度，三列逐行齐平。
 *
 * 物品列不写表头（与星级、技能表一致，格子自己看得懂）；防御卡本体那几行不写卡名，
 * 直接写形态（不转 / 三转 / 终转）：卡名在列表页已经看过一遍，这里玩家要对照的是
 * 「这个阶段的卡值多少」。其余道具仍去掉前面重复的卡名
 * （「猪猪加强器-初级技能书」→「初级技能书」）。
 *
 * 分解、兑换都是 0 的行也照列：Java 版把数据里有的物品全部排出来、不按数值显隐，
 * 两条路都走不通的物品在格子里画 🚫。
 */
@Composable
private fun DecomposeTable(card: DefenseCard) {
    val decompose = card.decompose ?: return
    // 本体行的图与 forms 是同一套 id，能反查出这一行是哪个阶段；金卡第一形态就是
    // 「三转」，阶段不能按行号推，所以直接读形态自己的阶段。
    val labels = remember(decompose, card.forms) { decompose.entries.map { it.labelOf(card.forms) } }
    val values = remember(decompose) {
        decompose.entries.flatMap { entry ->
            listOf(decomposeText(entry.decompose), decomposeText(entry.exchange))
        }
    }
    val valueWidth = rememberStatCellWidth(labels = DecomposeHeaders, values = values)
    val itemWidth = rememberDecomposeItemWidth(labels)
    val scrollState = rememberScrollState()
    val normalColors = CardDefaults.defaultColors()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding)
            .padding(bottom = 16.dp)
            .horizontalScroll(scrollState)
            .overScrollHorizontal(
                isEnabled = { scrollState.canScrollBackward || scrollState.canScrollForward },
            )
            // 与星级表一致：内容末尾留 12dp，滑到最右时卡片不贴住屏幕边缘。
            .padding(end = StatsSidePadding),
        horizontalArrangement = Arrangement.spacedBy(StatCellGap),
    ) {
        Column(
            modifier = Modifier.width(itemWidth),
            verticalArrangement = Arrangement.spacedBy(StatCellGap),
        ) {
            // 物品列不写表头：图 + 名字本身就说明了这一列是什么。
            Spacer(modifier = Modifier.fillMaxWidth().height(StatTableHeaderHeight))
            decompose.entries.forEachIndexed { index, entry ->
                val name = labels[index]
                StatLabelCell(
                    modifier = Modifier.fillMaxWidth(),
                    height = DecomposeRowHeight,
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = BasicComponentInsideMargin),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PackImage(
                            id = entry.image,
                            modifier = Modifier.size(DecomposeImageSize),
                            contentDescription = name,
                            contentScale = ContentScale.Fit,
                        )
                        Text(
                            text = name,
                            modifier = Modifier.padding(start = DecomposeNameGap),
                            // 道具名用 BasicComponent 的 title 样式（headline1 字号 + Medium + onBackground）。
                            fontSize = MiuixTheme.textStyles.headline1.fontSize,
                            fontWeight = FontWeight.Medium,
                            color = MiuixTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            autoSize = rememberDecomposeNameAutoSize(),
                        )
                    }
                }
            }
        }
        DecomposeValueColumn("分解", decompose.entries.map { decomposeText(it.decompose) }, valueWidth, normalColors)
        DecomposeValueColumn("兑换", decompose.entries.map { decomposeText(it.exchange) }, valueWidth, normalColors)
    }
}

/** 分解 / 兑换的一列：裸表头 + 逐行数值格；格子高度与左列物品卡一致。 */
@Composable
private fun DecomposeValueColumn(
    header: String,
    values: List<String>,
    width: Dp,
    colors: CardColors,
) {
    Column(
        modifier = Modifier.width(width),
        verticalArrangement = Arrangement.spacedBy(StatCellGap),
    ) {
        StatHeaderText(text = header, modifier = Modifier.fillMaxWidth())
        values.forEach { text ->
            StatValueCell(
                text = text,
                modifier = Modifier.fillMaxWidth(),
                colors = colors,
                height = DecomposeRowHeight,
            )
        }
    }
}

/**
 * 物品列宽度：按最长展示名的 title 字号实测（Medium），再加上图片、图文间隔与卡片内边距。
 *
 * 物品列不撑满屏幕——与星级 / 技能表「内容短就窄」的口径一致，
 * 表格右侧因此会像其它表格那样留出空白，而不是一路顶到屏幕右边。
 */
@Composable
private fun rememberDecomposeItemWidth(labels: List<String>): Dp {
    val textMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val fontSize = MiuixTheme.textStyles.headline1.fontSize
    return remember(labels, density, fontSize) {
        // 名称的样式与 BasicComponent 的 title 一致，按 Medium 量宽。
        val style = TextStyle(fontSize = fontSize, fontWeight = FontWeight.Medium)
        val widest = labels.maxOfOrNull { label ->
            textMeasurer.measure(
                text = label,
                style = style,
                maxLines = 1,
            ).size.width
        } ?: 0
        with(density) { widest.toDp() } +
            DecomposeImageSize + DecomposeNameGap + DecomposeNameSlack + BasicComponentInsideMargin * 2
    }
}

/** 物品名的阶梯字号：按 BasicComponent 的 title 字号封顶，窄屏逐级缩到 11sp。 */
@Composable
private fun rememberDecomposeNameAutoSize(): TextAutoSize {
    val fontSize = MiuixTheme.textStyles.headline1.fontSize
    return remember(fontSize) {
        TextAutoSize.StepBased(minFontSize = 11.sp, maxFontSize = fontSize, stepSize = 0.5.sp)
    }
}

/** 分解兑换的两列表头。 */
private val DecomposeHeaders = listOf("分解", "兑换")

/** 分解 / 兑换的数量：0 表示这条路走不通，画禁止图标而不是 0。 */
private fun decomposeText(value: Int): String = if (value == 0) "🚫" else value.toString()

/**
 * 物品名的展示文本：去掉前面重复的卡名，只留道具本身。
 *
 * 「猪猪加强器-初级技能书」→「初级技能书」，「火神(三转凭证A)」→「三转凭证A」，
 * 「曙光女神欧若拉进化凭证」→「进化凭证」；防御卡各形态自身（「猪猪信号塔」）原样保留。
 */
private fun DecomposeEntry.displayName(): String = when {
    name.contains("(") -> name.substringAfter("(").removeSuffix(")")
    name.contains("（") -> name.substringAfter("（").removeSuffix("）")
    name.contains("-") -> name.substringAfterLast("-")
    name.endsWith("进化凭证") -> "进化凭证"
    else -> name
}

/**
 * 一行的展示名：防御卡本体写形态（不转 / 三转 / 终转），其余道具写去掉卡名后的名字。
 *
 * 本体的判定靠图片 id：分解表里卡本体行的图与 [CardForm] 是同一套，
 * 而金卡第一形态就是「三转」，不能按行号推，所以直接读形态自己的阶段。
 */
private fun DecomposeEntry.labelOf(forms: List<CardForm>): String =
    forms.firstOrNull { it.image == image }?.stage?.label ?: displayName()

/** 技能点的分段：与 Java 版一致，Lv0→3、Lv3→5、Lv5→7、Lv7→8 各一段。 */
private val SkillCostGroups = listOf(0..2, 3..4, 5..6, 7..7)

/**
 * 技能点总计卡：左侧「技能点」，summary 按四段小计写「1000 + 1500 + 2000 + 8000」，
 * 右侧写升满一共要多少。逐级消耗已经作为技能表的最后一列列出，这里只汇总；
 * 四段是 Java 版定下的口径（每段对应一本技能书）。
 *
 * 与表格里的格子一样带 Sink 按压反馈：整张卡按下时会轻缩一下。
 */
@Composable
private fun SkillCostCard(skill: CardSkill) {
    val groupSums = SkillCostGroups.map { group -> group.sumOf { skill.costs[it] } }
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = StatsSidePadding)
            .padding(bottom = 16.dp),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 20.dp,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // 空 onClick 只为拿按压反馈：这张卡没有跳转目标。
        onClick = {},
    ) {
        BasicComponent(
            title = "技能点",
            // 只列四段小计的加法，最终结果放右侧。
            summary = groupSums.joinToString(" + "),
            endActions = {
                Text(
                    text = skill.totalCost.toString(),
                    // 与左侧 title「技能点」同一套样式（headline1 字号 + Medium + onBackground），
                    // 两头的字看起来是同一级的标题。
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onBackground,
                )
            },
        )
    }
}