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
import androidx.compose.ui.platform.LocalWindowInfo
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
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierValue
import com.careful.hyperfvm.compose.data.cardDetail.CalculationBonus
import com.careful.hyperfvm.compose.data.cardDetail.CardGoldenSupport
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.StarLevel
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.StatValue
import com.careful.hyperfvm.compose.data.cardDetail.amplified
import com.careful.hyperfvm.compose.data.cardDetail.attackSeries
import com.careful.hyperfvm.compose.data.cardDetail.formatStatNumber
import com.careful.hyperfvm.compose.data.cardDetail.tierNumeral
import com.careful.hyperfvm.compose.ui.AppCard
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

/** 数据包里的品阶徽章是 80×60 的横幅，表格里画 40dp 宽、等比缩放进格子。 */
private val StatTierImageSize = 40.dp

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

/** 技能表首列（等级格）的表头标题：手机端首列表头、PAD 端左上角都用这个词。 */
private const val SkillLevelHeader = "技能等级"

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
 * 「各种数据」版块：星级数据 → 品阶数据 → 攻击力计算 → 金卡援护 → 技能数据 → 分解兑换。
 *
 * 各节按数据有无自动显隐：品阶数据只有融合卡的 `star_fusion` 才有（目前是刺梨烧烤盘），
 * 攻击力计算只有登记了攻击路线的卡才有（管线类的 8 张），金卡援护只有金卡才有；
 * 其余卡上这几节整块不出现。不支持技能的卡保留技能节，只换成一句说明。
 *
 * 星级 / 品阶是同一套结构（[StatBlock]），共用 [StatTable]；技能数据是等级做行，
 * 技能数值与技能点各占一列（技能点列写「这一级升到下一级」的消耗，四段小计的
 * 口径与 Java 版一致），等级格左侧带这一级升级用的技能书，表下方再放一张总计卡。
 *
 * 各节无论手机竖屏还是 PAD 布局都从上到下单列排下来，不与旁边的表挤在半屏里。
 * 表格方向随屏幕转：手机竖屏时星级做行、每条数据一列；PAD 布局上整表转置，
 * 星级图横排成第一行的列头，每条数据各占一行、行首写数据名（见 [TransposedStatTable]）。
 *
 * [amplifyBonus] 是「售后服务」里选出来的增幅加值（毛血旺这类食神谱项的 +0.1、
 * 品阶选出来的融合附加倍率、真爱结晶与四转攻击力提升）：只加在增幅倍率表的每一格上，
 * 攻击力表不跟着变；品阶表展示的是这张卡自己的原始曲线，不重复叠加。
 *
 * [bonus] 是食神谱与图鉴算出的倍率：[CalculationBonus.healthScale] 只乘在星级表的体力行上
 * （体力是「可强化」的卡真实数值只在这张表里），[CalculationBonus.cooldownReduction] 只在
 * 技能表的目标是冷却时间时从每格减掉（减到 0 为止），[CalculationBonus.cookeryAttack] 与
 * [CalculationBonus.collectionAttack] 则进入攻击力计算表的内部四段倍率。
 *
 * [amplifiers] 是「售后服务」里增幅源小节选出来的拐卡数值，按类别索引；
 * 攻击力计算表用它算每一路的最终攻击力。
 */
@Composable
internal fun CardStatsTab(
    card: DefenseCard,
    padding: PaddingValues,
    amplifyBonus: Double,
    bonus: CalculationBonus,
    amplifiers: Map<AmplifierCategory, AmplifierValue>,
) {
    LazyColumn(
        // 铺满内容区：内容不满一屏时空白处的手势也能进列表，折叠与回弹才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 12.dp,
            // 末尾留白与一级页、「基本资料」版块一致：Scaffold 的 bottom padding 已含底栏高度。
            bottom = padding.calculateBottomPadding() + 12.dp,
        ),
    ) {
        if (card.blocks.isNotEmpty()) {
            item(key = "starSection") { StarSection(card.blocks, amplifyBonus, bonus.healthScale) }
        }
        if (card.tiers.isNotEmpty()) {
            item(key = "tierSection") { TierSection(card.tiers) }
        }
        if (card.attackRoutes.isNotEmpty()) {
            item(key = "attackSection") { AttackSection(card, bonus, amplifiers) }
        }
        val support = card.goldenSupport
        if (support != null) {
            item(key = "goldenSupportSection") { GoldenSupportSection(support) }
        }
        // 技能节始终保留：支持技能的卡铺表，不支持的卡显示一句说明。
        item(key = "skillSection") { SkillSection(card.skill, bonus.cooldownReduction) }
        if (card.decompose != null) {
            item(key = "decomposeSection") { DecomposeSection(card) }
        }
    }
}

/**
 * 数据表是否按行方向排（PAD 布局）：PAD 设备不分方向都用行方向，手机只有横屏用，
 * 只有手机竖屏保留列方向的表格。
 *
 * 转置后的表列头很多，需要足够的横向空间：平板竖屏与手机横屏都比手机竖屏宽，
 * 同样排得开，所以跟平板横屏归为一类。
 */
@Composable
private fun useRowDirectionTable(): Boolean {
    val density = LocalDensity.current
    val size = LocalWindowInfo.current.containerSize
    return with(density) {
        val width = size.width.toDp()
        val height = size.height.toDp()
        minOf(width, height) >= 600.dp || width > height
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

/** 星级数据一节：居中标题 + 一张表，按节拆成 LazyColumn 的 item。 */
@Composable
private fun StarSection(blocks: List<StatBlock>, amplifyBonus: Double, healthScale: Double) {
    StatSectionTitle("星级数据")
    val levels = remember(blocks) { visibleLevels(blocks, StarLevel.Count) }
    val columns = remember(blocks, levels, amplifyBonus, healthScale) {
        buildColumns(blocks, levels, amplifyBonus, healthScale)
    }
    StatTable(
        columns = columns,
        levels = levels,
        levelHeader = "星级",
        levelCell = { level ->
            StatStarCell(StarLevel.of(level), modifier = Modifier.fillMaxWidth())
        },
    )
}

/** 品阶数据一节，结构同星级数据，等级列换成品阶徽章。 */
@Composable
private fun TierSection(blocks: List<StatBlock>) {
    StatSectionTitle("品阶数据")
    // 品阶列数由数据行长度决定（目前 I~XVI 共 16 格）。
    val levels = remember(blocks) {
        visibleLevels(blocks, blocks.maxOf { block -> block.rows.maxOf { it.values.size } })
    }
    val columns = remember(blocks, levels) {
        // 品阶表的附加倍率是这张卡自己的原始曲线：售后服务里选中的加值
        // 只叠在星级表上，这里再叠一遍就成了同一个倍率算两次。
        buildColumns(blocks, levels, amplifyBonus = 0.0, healthScale = 1.0)
    }
    StatTable(
        columns = columns,
        levels = levels,
        levelHeader = "品阶",
        levelCell = { level ->
            StatTierCell(level, modifier = Modifier.fillMaxWidth())
        },
    )
}

/**
 * 攻击力计算一节：星级做行，「总攻击力」与每一路的「最终攻击力」各做一列。
 *
 * 内部两段式公式在 [attackSeries] 里完成：先按基础攻击力 × 食神谱 × 图鉴算总攻击力，
 * 再按这一路的增幅源算最终攻击力；所有列都是算出来的结果，整列用 Important 强调色，
 * 与星级表里吃过加成的格子同一套语言。
 *
 * 没有攻击路线的卡（`attackRoutes` 为空）整节不出现。
 */
@Composable
private fun AttackSection(
    card: DefenseCard,
    bonus: CalculationBonus,
    amplifiers: Map<AmplifierCategory, AmplifierValue>,
) {
    val series = remember(card, bonus, amplifiers) { card.attackSeries(bonus, amplifiers) }
    if (series.isEmpty()) return
    StatSectionTitle("攻击力计算")
    // 星级列只画有一路算出数值的等级：没有数据的星级（只有 0~16 星的卡）不出格。
    val levels = remember(series) {
        (0 until StarLevel.Count)
            .filter { index -> series.any { it.values.getOrNull(index).orEmpty().isNotEmpty() } }
            .ifEmpty { (0 until StarLevel.Count).toList() }
    }
    val columns = remember(series) {
        series.map { StatColumn(label = it.label, values = it.values, amplified = true) }
    }
    StatTable(
        columns = columns,
        levels = levels,
        levelHeader = "星级",
        levelCell = { level ->
            StatStarCell(StarLevel.of(level), modifier = Modifier.fillMaxWidth())
        },
    )
}

/**
 * 金卡援护一节：两条轴说明 + 一张加值表。
 *
 * 横轴是其中一张材料卡的技能等级（0~8）、纵轴是另一张，格子里是加在总攻击力上的固定值。
 * 九列数据在手机竖屏上放不下，手机与 PAD 都用转置表（[TransposedStatTable]）：
 * 纵轴等级做行、横轴等级横排成列头，两轴都靠横滑查看。
 *
 * 表上还只是展示：援护加值要先知道两张材料卡各自的技能等级，两个选择器还没做，不并入计算。
 */
@Composable
private fun GoldenSupportSection(support: CardGoldenSupport) {
    StatSectionTitle("金卡援护数据")
    if (support.axisNotes.isNotEmpty()) {
        Text(
            text = support.axisNotes.joinToString("；"),
            modifier = Modifier
                .padding(horizontal = StatsSidePadding)
                .padding(bottom = 8.dp),
            fontSize = MiuixTheme.textStyles.body2.fontSize,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
    val normalColors = CardDefaults.defaultColors()
    // 第 0 格是左上角的空角，数据从第 1 格开始。
    val dataValues = remember(support) {
        support.header.drop(1) + support.rows.flatMap { it.drop(1) }
    }
    TransposedStatTable(
        rowLabels = support.rowLabels,
        cornerTitle = "纵轴\\横轴",
        rowHeaderWidth = rememberStatCellWidth(labels = support.rowLabels, values = emptyList()),
        columnWidth = rememberStatCellWidth(labels = emptyList(), values = dataValues),
        headerHeight = StatTableHeaderHeight,
        rowHeight = StatTableRowHeight,
        columnCount = support.columnCount,
        headerCell = { column ->
            StatValueCell(
                text = support.header[column + 1],
                modifier = Modifier.fillMaxWidth(),
                colors = normalColors,
            )
        },
        dataCell = { row, column ->
            StatValueCell(
                text = support.rows[row][column + 1],
                modifier = Modifier.fillMaxWidth(),
                colors = normalColors,
            )
        },
    )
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
 * [amplifyBonus] 打开时，增幅倍率表的那几列换成 Important 强调配色；
 * [healthScale] 同理，乘过体力倍率的体力列也换强调色。
 *
 * 块标题不再单独占一行：行标签自带「倍率 / 体力」这类词时直接当表头，只有
 * 「不转 / 二转」这种纯形态名才补上块标题（见 [columnLabel]）。
 *
 * PAD 布局上整张表转置（见 [TransposedStatTable]）：星级图从左侧固定列变成
 * 顶行的列头，每条曲线从一列变成一行——宽屏上横着摆星级、竖着读一项项数据。
 *
 * [columns] 是已经算好的一列列数据（[StatColumn]）：星级 / 品阶表由 [buildColumns]
 * 摊平各个 Block 得到，攻击力表直接传入 [attackSeries] 的结果。
 * [levels] 是这一版块真正有数据的等级（星级 0~18、品阶 0~15），[levelCell] 画一格的等级
 * 标识：星级格画星级图，品阶格画品阶徽章。
 *
 * [levelHeader] 是首列表头的标题（「星级」/「品阶」）：手机端写左列顶上，PAD 端写左上角。
 */
@Composable
private fun StatTable(
    columns: List<StatColumn>,
    levels: List<Int>,
    levelHeader: String,
    levelCell: @Composable (level: Int) -> Unit,
) {
    val normalColors = CardDefaults.defaultColors()
    val amplifiedColors = importantCardColors()
    if (useRowDirectionTable()) {
        // PAD 布局：整表转置——星级图横排成列头行，每条曲线各占一行、行首写数据名。
        TransposedStatTable(
            rowLabels = columns.map { it.label },
            cornerTitle = levelHeader,
            rowHeaderWidth = rememberStatCellWidth(labels = columns.map { it.label }, values = emptyList()),
            // 列头是星级图：列宽只按数值量，星级图在格子里居中。
            columnWidth = rememberStatCellWidth(labels = emptyList(), values = columns.flatMap { it.values }),
            headerHeight = StatTableRowHeight,
            rowHeight = StatTableRowHeight,
            columnCount = levels.size,
            headerCell = { column -> levelCell(levels[column]) },
            dataCell = { row, column ->
                val statColumn = columns[row]
                StatValueCell(
                    text = statColumn.values[column],
                    modifier = Modifier.fillMaxWidth(),
                    colors = if (statColumn.amplified) amplifiedColors else normalColors,
                )
            },
        )
        return
    }
    val cellWidth = rememberStatCellWidth(
        labels = columns.map { it.label },
        values = columns.flatMap { it.values },
    )
    val scrollState = rememberScrollState()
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
                // 首列表头写「星级」/「品阶」：PAD 转置后左上角也是这个词，两种布局互相呼应。
                StatHeaderText(text = levelHeader, modifier = Modifier.fillMaxWidth())
                levels.forEach { level ->
                    levelCell(level)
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

/**
 * 转置后的单元格表（PAD 布局）：每一行放一项数据，第一行放原来的左列内容。
 *
 * 手机竖屏的表格是「星级做行、每条数据一列」；宽屏上横向空间富余，整张表横过来——
 * 星级图 / 等级 / 物品横排成第一行的列头，原来的每一列在这里变成一个数据行，
 * 行首写数据名。行头列固定在最左侧不动，数据列向右排开、超出屏幕时横向滑动，
 * 与手机端「左列固定 + 数据区横滑」的手感一致。
 *
 * [cornerTitle] 是左上角格的标题（即手机端首列表头的文字），
 * [rowHeaderWidth] 是行首数据名那一列的宽度，[columnWidth] 是每个数据列的宽度，
 * [headerHeight] 是列头行（星级格 / 等级格 / 物品格）的高度，
 * [rowHeight] 是数据行的高度；[headerCell] 画第 `column` 个列头格，
 * [dataCell] 画第 `row` 行第 `column` 列的数据格。
 */
@Composable
private fun TransposedStatTable(
    rowLabels: List<String>,
    cornerTitle: String,
    rowHeaderWidth: Dp,
    columnWidth: Dp,
    headerHeight: Dp,
    rowHeight: Dp,
    columnCount: Int,
    headerCell: @Composable (column: Int) -> Unit,
    dataCell: @Composable (row: Int, column: Int) -> Unit,
) {
    val scrollState = rememberScrollState()
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding)
            .padding(bottom = 16.dp),
    ) {
        // 与手机端一致：行头列与数据区之间也留一个格子缝。
        val dataWidth = maxWidth - rowHeaderWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            Column(
                modifier = Modifier.width(rowHeaderWidth),
                verticalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                // 左上角格写首列标题；高度与列头行一致，行首的数据名才逐行对齐。
                StatHeaderText(
                    text = cornerTitle,
                    modifier = Modifier.fillMaxWidth(),
                    height = headerHeight,
                )
                rowLabels.forEach { label ->
                    StatHeaderText(
                        text = label,
                        modifier = Modifier.fillMaxWidth(),
                        height = rowHeight,
                    )
                }
            }
            Row(
                modifier = Modifier
                    .width(dataWidth)
                    .horizontalScroll(scrollState)
                    .overScrollHorizontal(
                        isEnabled = { scrollState.canScrollBackward || scrollState.canScrollForward },
                    )
                    // 末尾留出右边距：滑到最后一列时不贴住屏幕边缘。
                    .padding(end = StatsSidePadding),
                horizontalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                repeat(columnCount) { column ->
                    Column(
                        modifier = Modifier.width(columnWidth),
                        verticalArrangement = Arrangement.spacedBy(StatCellGap),
                    ) {
                        headerCell(column)
                        rowLabels.indices.forEach { row -> dataCell(row, column) }
                    }
                }
            }
        }
    }
}

/** 摊平后的一列：表头文字、逐星级的格子文字，以及这一列是否吃过增幅或体力倍率。 */
private class StatColumn(
    val label: String,
    val values: List<String>,
    val amplified: Boolean,
)

/** 把各 Block 的行按顺序摊平成列；增幅加成只作用在增幅倍率行，体力倍率只作用在体力行。 */
private fun buildColumns(
    blocks: List<StatBlock>,
    levels: List<Int>,
    amplifyBonus: Double,
    healthScale: Double,
): List<StatColumn> = blocks.flatMap { block ->
    val bonus = if (block.kind == StatKind.Amplify) amplifyBonus else 0.0
    val scale = if (block.kind == StatKind.Health) healthScale else 1.0
    block.rows.map { row ->
        StatColumn(
            label = columnLabel(block, row),
            values = levels.map { level ->
                statText(
                    value = row.values.getOrNull(level) ?: StatValue.Missing,
                    amplifyBonus = bonus,
                    copies = row.copies,
                    cap = row.cap,
                    healthScale = scale,
                )
            },
            amplified = bonus != 0.0 || scale != 1.0,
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

/**
 * 裸表头：数据名直接画在页面底色上，不包 Card，与下方数据格同宽对齐。
 *
 * [height] 默认是手机端表头那一行的高度；转置表里行首的数据名也用它画，
 * 传数据行高才能与右侧数值格逐行对齐。
 */
@Composable
private fun StatHeaderText(text: String, modifier: Modifier = Modifier, height: Dp = StatTableHeaderHeight) {
    Box(
        modifier = modifier.height(height),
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
 * 品阶格：品阶 I~XVI 画数据包里的 `fusion_image_1..16`，与卡面的品阶徽章同一套图。
 * 品阶目前只到 XVI，没有星级那样的 M / U 文字回退。
 */
@Composable
private fun StatTierCell(level: Int, modifier: Modifier = Modifier) {
    StatLabelCell(modifier = modifier) {
        PackImage(
            id = "fusion_image_${level + 1}",
            modifier = Modifier.size(StatTierImageSize),
            contentDescription = "品阶${tierNumeral(level + 1)}",
            contentScale = ContentScale.Fit,
        )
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

/** 技能表头写「冷却时间」时，食神谱的冷却减免才作用在这一列上。 */
private const val CooldownSkillTitle = "冷却时间"

/**
 * 技能数据一节：等级做左侧固定列，右侧是技能数值与技能点两列，
 * 与星级表同一套单元格语言；技能点数据完整时，表下方再补一张总计卡。
 *
 * 表头直接用技能名（如「冷却时间」），不再另起「技能提升：xxx」一行——
 * 那行会和上面的「技能数据」小标题抢位置。
 *
 * 不支持技能的卡也保留这一节：标题照旧，内容换成一张提示卡（[SkillUnsupportedCard]）。
 */
@Composable
private fun SkillSection(skill: CardSkill, cooldownReduction: Double) {
    StatSectionTitle("技能数据")
    if (!skill.supported) {
        SkillUnsupportedCard()
        return
    }
    // 个别卡只记了技能数值、没记技能点，这时不铺最后一列与总计卡。
    val hasCosts = skill.costs.size == CardSkill.LevelCount - 1
    SkillValueTable(skill = skill, showCosts = hasCosts, cooldownReduction = cooldownReduction)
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

/** 不支持技能的卡：与技能点总计卡同规格的一张单行卡，只写一句说明。 */
@Composable
private fun SkillUnsupportedCard() {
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
        BasicComponent(title = "该防御卡不支持技能")
    }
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
 *
 * 两列数据共用同一个宽度（按整表最长内容定宽），与星级表的列宽口径一致，
 * 不出现一列长一列短；冷却时间被减免时，数值列换成 Important 强调色。
 *
 * PAD 布局上整张表转置（见 [TransposedStatTable]）：Lv0~Lv8 横排成列头行，
 * 技能数值与技能点各占一行、行首写行名。
 */
@Composable
private fun SkillValueTable(skill: CardSkill, showCosts: Boolean, cooldownReduction: Double) {
    // 食神谱的「冷却时间减少N秒」只作用在冷却时间这一列上，减到 0 就停住。
    val reduction = if (skill.title.contains(CooldownSkillTitle)) cooldownReduction else 0.0
    val values = remember(skill, reduction) {
        skill.values.map { value ->
            if (reduction > 0.0 && value is StatValue.Num) {
                formatStatNumber((value.value - reduction).coerceAtLeast(0.0))
            } else {
                statText(value)
            }
        }
    }
    // Lv0~Lv7 是「升到下一级」的消耗，最后一行满级没有下一级。
    val costTexts = remember(skill, showCosts) {
        if (showCosts) skill.costs.map { it.toString() } + MissingCellText else emptyList()
    }
    val normalColors = CardDefaults.defaultColors()
    // 冷却被减免时，数值列换成 Important 强调色：与星级表里吃过增幅的格子同一套语言，
    // 一眼看出这一列是按开关算过的结果；技能点列从未参与运算，始终用普通色。
    val valueColors = if (reduction > 0.0) importantCardColors() else normalColors
    if (useRowDirectionTable()) {
        // PAD 布局：Lv0~Lv8 横排成列头行，技能数值与技能点各占一行。
        val rows = if (showCosts) listOf(values, costTexts) else listOf(values)
        val rowLabels = if (showCosts) listOf(skill.title, SkillCostHeader) else listOf(skill.title)
        TransposedStatTable(
            rowLabels = rowLabels,
            cornerTitle = SkillLevelHeader,
            rowHeaderWidth = rememberStatCellWidth(labels = rowLabels, values = emptyList()),
            columnWidth = SkillLevelWidth,
            headerHeight = SkillRowHeight,
            rowHeight = StatTableRowHeight,
            columnCount = CardSkill.LevelCount,
            headerCell = { level ->
                StatLabelCell(modifier = Modifier.fillMaxWidth(), height = SkillRowHeight) {
                    SkillLevelCell(level = level, image = skillBookImageOf(skill, level))
                }
            },
            dataCell = { row, level ->
                StatValueCell(
                    text = rows[row][level],
                    modifier = Modifier.fillMaxWidth(),
                    // 第 0 行是技能数值（冷却时间这一列按开关算过），第 1 行是技能点。
                    colors = if (row == 0) valueColors else normalColors,
                )
            },
        )
        return
    }
    // 两列共用同一个宽度：与星级表一致，整表按最长的那一格定宽，不出现长的长短的短。
    val cellWidth = rememberStatCellWidth(
        labels = listOf(skill.title, SkillCostHeader),
        values = values + costTexts,
    )
    val scrollState = rememberScrollState()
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
                // 首列表头写「技能等级」；数值列的表头仍是技能名。
                StatHeaderText(text = SkillLevelHeader, modifier = Modifier.fillMaxWidth())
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
                    modifier = Modifier.width(cellWidth),
                    verticalArrangement = Arrangement.spacedBy(StatCellGap),
                ) {
                    StatHeaderText(text = skill.title, modifier = Modifier.fillMaxWidth())
                    values.forEach { text ->
                        StatValueCell(
                            text = text,
                            modifier = Modifier.fillMaxWidth(),
                            colors = valueColors,
                            height = SkillRowHeight,
                        )
                    }
                }
                if (showCosts) {
                    Column(
                        modifier = Modifier.width(cellWidth),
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

/** 表头只画有数据的等级列（取所有列的并集）；整块都没数据时退回全部等级。 */
private fun visibleLevels(blocks: List<StatBlock>, levelCount: Int): List<Int> {
    val levels = (0 until levelCount).filter { index ->
        blocks.any { block -> block.rows.any { row -> row.hasValueAt(index) } }
    }
    return levels.ifEmpty { (0 until levelCount).toList() }
}

/** 这一行在第 [index] 级是否有数据：缺格与越界都算没有。 */
private fun StatRow.hasValueAt(index: Int): Boolean {
    val value = values.getOrNull(index) ?: return false
    return value !is StatValue.Missing
}

/**
 * 格子里的文字：能算的数字去掉多余的小数点（2.0 → 2、550.0 → 550），
 * 只有文案的格子原样展示（如「1%」），没有数据的格子画「—」。
 *
 * [amplifyBonus] 是倍率表专用的加成，非倍率表传入 0；[copies] 是这一行叠了几份，
 * 加起来是「先把每份的增幅算完，再相乘/相加」：两份叠加时加成也要算两份；
 * [cap] 是这一行的强制归零上限，加成后超过上限的格子按 0 展示
 * （火盆 3.2 / 3.52、金牛座 6 / 7.2001）。
 *
 * [healthScale] 是体力行专用的倍率（食神谱「体力提升40%」→ 1.4），其余行传入 1.0。
 */
private fun statText(
    value: StatValue,
    amplifyBonus: Double = 0.0,
    copies: Int = 1,
    cap: Double? = null,
    healthScale: Double = 1.0,
): String = when (value) {
    is StatValue.Num -> formatStatNumber(amplified(value.value, amplifyBonus * copies, cap) * healthScale)
    is StatValue.Text -> value.text
    StatValue.Missing -> "—"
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
 *
 * PAD 布局上整张表转置（见 [TransposedStatTable]）：物品横排成列头行，
 * 分解 / 兑换各占一行、行首写行名。
 */
@Composable
private fun DecomposeTable(card: DefenseCard) {
    val decompose = card.decompose ?: return
    // 展示名由卡种模板（goldenDecompose / constellationDecompose / zodiacDecompose）
    // 按行拼好：本体行取形态阶段，其余取卡种固定模板。
    val labels = remember(decompose) { decompose.labels }
    val values = remember(decompose) {
        decompose.entries.flatMap { entry ->
            listOf(decomposeText(entry.decompose), decomposeText(entry.exchange))
        }
    }
    val valueWidth = rememberStatCellWidth(labels = DecomposeHeaders, values = values)
    val itemWidth = rememberDecomposeItemWidth(labels)
    val normalColors = CardDefaults.defaultColors()
    if (useRowDirectionTable()) {
        // PAD 布局：物品横排成列头行，分解 / 兑换各占一行。
        val rows = listOf(
            decompose.entries.map { decomposeText(it.decompose) },
            decompose.entries.map { decomposeText(it.exchange) },
        )
        TransposedStatTable(
            rowLabels = DecomposeHeaders,
            cornerTitle = "物品类型",
            rowHeaderWidth = rememberStatCellWidth(labels = DecomposeHeaders, values = emptyList()),
            columnWidth = itemWidth,
            headerHeight = DecomposeRowHeight,
            rowHeight = StatTableRowHeight,
            columnCount = decompose.entries.size,
            headerCell = { index ->
                DecomposeItemCell(
                    entry = decompose.entries[index],
                    name = labels[index],
                    modifier = Modifier.fillMaxWidth(),
                    // PAD 布局：道具名称卡的内容居中放置，与转置后的行列节奏一致。
                    centerContent = true,
                )
            },
            dataCell = { row, column ->
                StatValueCell(
                    text = rows[row][column],
                    modifier = Modifier.fillMaxWidth(),
                    colors = normalColors,
                )
            },
        )
        return
    }
    val scrollState = rememberScrollState()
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
            // 首列表头写「物品类型」：图 + 名字自解释，表头给整列一个名字。
            StatHeaderText(text = "物品类型", modifier = Modifier.fillMaxWidth())
            decompose.entries.forEachIndexed { index, entry ->
                DecomposeItemCell(
                    entry = entry,
                    name = labels[index],
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        DecomposeValueColumn("分解", decompose.entries.map { decomposeText(it.decompose) }, valueWidth, normalColors)
        DecomposeValueColumn("兑换", decompose.entries.map { decomposeText(it.exchange) }, valueWidth, normalColors)
    }
}

/**
 * 分解兑换表的一格物品卡：物品图 + 展示名，行高与右侧数值卡一致。
 *
 * 手机端排版在左列、内容左对齐；PAD 端整表转置后，它变成顶行列头的一格，
 * 内容居中放置（[centerContent]）。
 */
@Composable
private fun DecomposeItemCell(
    entry: DecomposeEntry,
    name: String,
    modifier: Modifier = Modifier,
    centerContent: Boolean = false,
) {
    StatLabelCell(
        modifier = modifier.height(DecomposeRowHeight),
        contentAlignment = if (centerContent) Alignment.Center else Alignment.CenterStart,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = BasicComponentInsideMargin),
            horizontalArrangement = if (centerContent) Arrangement.Center else Arrangement.Start,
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

/** 技能点的分段：与 Java 版一致，Lv0→3、Lv3→5、Lv5→7、Lv7→8 各一段。 */
private val SkillCostGroups = listOf(0..2, 3..4, 5..6, 7..7)

/**
 * 技能点总计卡：左侧「技能点」，summary 按四段小计写「1000 + 1500 + 2000 + 8000」，
 * 右侧写升满一共要多少。逐级消耗已经作为技能表的最后一列列出，这里只汇总；
 * 四段是 Java 版定下的口径（每段对应一本技能书）。
 *
 * PAD 布局下右侧空间宽裕，把求和式子从 summary 移到右侧、与最终结果写成一行，
 * 整行用与标题同一套的 title 样式（「1000 + 1500 + 2000 + 8000 = 26500」）；
 * 手机竖屏仍是上下两行、式子在用 summary 样式。
 *
 * 与表格里的格子一样带 Sink 按压反馈：整张卡按下时会轻缩一下。
 */
@Composable
private fun SkillCostCard(skill: CardSkill) {
    val groupSums = SkillCostGroups.map { group -> group.sumOf { skill.costs[it] } }
    val rowDirection = useRowDirectionTable()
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
            // PAD 布局把式子移到右侧跟结果写在一起；手机竖屏仍是左侧第二行。
            summary = if (rowDirection) null else groupSums.joinToString(" + "),
            endActions = {
                if (rowDirection) {
                    // 式子与结果用同一套 title 样式写成一行：相当于把 summary 直接并进了标题。
                    Text(
                        text = groupSums.joinToString(" + ") + " = " + skill.totalCost,
                        fontSize = MiuixTheme.textStyles.headline1.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onBackground,
                    )
                } else {
                    Text(
                        text = skill.totalCost.toString(),
                        // 与左侧 title「技能点」同一套样式（headline1 字号 + Medium + onBackground），
                        // 两头的字看起来是同一级的标题。
                        fontSize = MiuixTheme.textStyles.headline1.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onBackground,
                    )
                }
            },
        )
    }
}