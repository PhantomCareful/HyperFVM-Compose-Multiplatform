package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ScrollState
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.WarningCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardDetail.AttackInputs
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CottonLifetimeMinutes
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.FusionEffect
import com.careful.hyperfvm.compose.data.cardDetail.FusionHealthKind
import com.careful.hyperfvm.compose.data.cardDetail.FusionSelection
import com.careful.hyperfvm.compose.data.cardDetail.ProductionInputs
import com.careful.hyperfvm.compose.data.cardDetail.StarLevel
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.StatUnit
import com.careful.hyperfvm.compose.data.cardDetail.StatValue
import com.careful.hyperfvm.compose.data.cardDetail.amplified
import com.careful.hyperfvm.compose.data.cardDetail.amplifiedProductionAt
import com.careful.hyperfvm.compose.data.cardDetail.attackInterval
import com.careful.hyperfvm.compose.data.cardDetail.attackSeries
import com.careful.hyperfvm.compose.data.cardDetail.decomposeCurrencyIcon
import com.careful.hyperfvm.compose.data.cardDetail.formatStatNumber
import com.careful.hyperfvm.compose.data.cardDetail.fusionAttackFinal
import com.careful.hyperfvm.compose.data.cardDetail.fusionTierAttackFinal
import com.careful.hyperfvm.compose.data.cardDetail.tierNumeral
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.desktopHorizontalScroll
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardColors
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.overScrollHorizontal
import kotlin.math.floor
import kotlin.math.round

/** 内容区的左右边距：与「基本资料」版块、页面其它卡片一致。 */
internal val StatsSidePadding = 12.dp

/** 表格左侧星级列的宽度：放得下 32dp 的星级图与 M / U。 */
private val StatLevelWidth = 72.dp

/** 单元格之间的横向 / 纵向间隙：每个数据格单独一张卡，用缝隙把格子分开。 */
internal val StatCellGap = 8.dp

/** 量格子宽度时在最长内容两侧预留的留白，避免文字贴着卡片边缘（导出图按同一口径定宽）。 */
internal val StatCellTextPadding = 10.dp

/** 格子最小宽度：内容都很短时也不至于窄得太碎（导出图按同一口径定宽）。 */
internal val StatCellMinWidth = 64.dp

/** 星级 / 技能表用 title4（18sp）字号，行高与表头相应加高。 */
internal val StatTableHeaderHeight = 40.dp

/** 表头分两行时的高度：放得下 18sp 的数据名与 14sp 的限定说明。 */
private val StatTableHeaderTwoLineHeight = 52.dp

/** 表头分三行时的高度：数据名、限定说明、单位说明各一行（承载卡的「承受时长」）。 */
private val StatTableHeaderThreeLineHeight = 68.dp

/** 表头缩字的下限：数据名那一行不低于 12sp，第二行的限定说明不低于 10sp。 */
private val StatHeaderMinFontSize = 12.sp
private val StatHeaderDetailMinFontSize = 10.sp

internal val StatTableRowHeight = 46.dp

/** 吸顶表头与顶栏下沿的间距：与列表内容距顶栏的间距一致。 */
private val StatPinnedHeaderTopPadding = 12.dp

/**
 * 派生列（增幅攻击力 / 增幅产量）显隐过渡：与售后服务里开关展开同一套弹簧
 * （[folmeSpring]：展开阻尼 1.0、响应 0.35s；收起阻尼 0.95、响应 0.2s）。
 * 宽度、高度、透明度与表头高度 / 列宽都用这一组规格，竖屏列与 PAD 行同起同落。
 */
private val StatRevealAlphaSpec = folmeSpring<Float>(damping = 1.0f, response = 0.35f)
private val StatRevealSizeSpec = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)
private val StatRevealDpSpec = folmeSpring<Dp>(damping = 1.0f, response = 0.35f)
private val StatHideAlphaSpec = folmeSpring<Float>(damping = 0.95f, response = 0.2f)
private val StatHideSizeSpec = folmeSpring<IntSize>(damping = 0.95f, response = 0.2f)
private val StatHideDpSpec = folmeSpring<Dp>(damping = 0.95f, response = 0.2f)

/** 手机竖屏的派生列显隐：横向展开 / 收起，同时淡入淡出。 */
private val StatColumnRevealEnter = expandHorizontally(animationSpec = StatRevealSizeSpec) +
    fadeIn(animationSpec = StatRevealAlphaSpec)
private val StatColumnRevealExit = shrinkHorizontally(animationSpec = StatHideSizeSpec) +
    fadeOut(animationSpec = StatHideAlphaSpec)

/** PAD 布局转置表的派生行显隐：纵向展开 / 收起，同时淡入淡出。 */
private val StatRowRevealEnter = expandVertically(animationSpec = StatRevealSizeSpec) +
    fadeIn(animationSpec = StatRevealAlphaSpec)
private val StatRowRevealExit = shrinkVertically(animationSpec = StatHideSizeSpec) +
    fadeOut(animationSpec = StatHideAlphaSpec)

/** 数据包里的星级图是 57×55，表格里画 32dp 就够看清星数。 */
private val StatStarImageSize = 32.dp

/** 数据包里的品阶徽章是 80×60 的横幅，表格里画 40dp 宽、等比缩放进格子。 */
private val StatTierImageSize = 40.dp

/** 物品图与物品名之间的间隔。 */
private val DecomposeNameGap = 10.dp

/** 量物品列宽度时给名称右侧留的余量，避免实测宽度的取整把最后一个字挤掉。 */
private val DecomposeNameSlack = 4.dp

/** 分解兑换的物品图：40dp 见方。 */
private val DecomposeImageSize = 40.dp

/** BasicComponent 的默认内边距：分解兑换的物品卡也按这个口径留白。 */
private val BasicComponentInsideMargin = 16.dp

/** 分解兑换的行高：物品图 + 上下各 16dp，右侧「分解 / 兑换」数值卡跟着用同一高度。 */
private val DecomposeRowHeight = DecomposeImageSize + BasicComponentInsideMargin * 2

/** 技能点列的列名：跟在技能数值列后面，写「从这一级升到下一级」要多少技能点。 */
private const val SkillCostHeader = "技能点"

/** 技能表首列（等级格）的表头标题：手机端首列表头、PAD 端左上角都用这个词。 */
internal const val SkillLevelHeader = "技能等级"

/** 等级列里的技能书图标：与分解兑换表的物品图同为 40dp；图与 Lv 文字的间距也跟分解表一致。 */
private val SkillBookCellImageSize = DecomposeImageSize
private val SkillBookCellGap = DecomposeNameGap

/** 技能表的等级列比星级列宽：一本 40dp 技能书 + Lv 文字 + 两侧 16dp 留白。 */
private val SkillLevelWidth = 112.dp

/** 技能表的行高：技能书 40dp 上下各留 16dp，与分解兑换表同高，三列齐平。 */
internal val SkillRowHeight = DecomposeImageSize + BasicComponentInsideMargin * 2

/**
 * 「各种数据」版块：星级数据 → 品阶数据 → 技能数据 → 分解兑换。
 *
 * 各节按数据有无自动显隐：品阶数据只有融合卡的 `star_fusion` 才有（目前是刺梨烧烤盘、
 * 雪芭煮蛋器与葡萄味软糖）；不支持技能的卡保留技能节，只换成一句说明。
 *
 * 星级 / 品阶是同一套结构（[StatBlock]），共用 [StatTable]；有攻击路线的卡在星级表里
 * 直接接上「增幅攻击力」列（多路时分方向），不另开攻击力版块；
 * 金卡援护也不再铺表，两把滑杆在「售后服务」里调。技能数据是等级做行，
 * 技能数值与技能点各占一列（技能点列写「这一级升到下一级」的消耗，四段小计），
 * 等级格左侧带这一级升级用的技能书，表下方再放一张总计卡。
 *
 * 各节无论手机竖屏还是 PAD 布局都从上到下单列排下来，不与旁边的表挤在半屏里。
 * 表格方向随屏幕转：手机竖屏时星级做行、每条数据一列；PAD 布局上整表转置，
 * 星级图横排成第一行的列头，每条数据各占一行、行首写数据名（见 [TransposedStatTable]）。
 *
 * 手机竖屏的四张表都很长，滚下去表头会移出屏幕、分不清哪一列是什么数据：
 * 分节标题（含星级表可能带的警告卡）与表头行拼成一块表头块，表项本身照旧排布；
 * 表头块快滚到内容区顶时由覆盖层 [PinnedStatHeader] 整块钉在顶栏下方，
 * 数据行滑到表头下沿就被截断，不会穿到表头或顶栏后面；表尾滚出时表头块跟着表尾上推消失。
 * 表项与吸顶表头块共用同一份列宽 / 表头高度数据与同一个横向滚动位置。
 * 宽屏整表转置后行头列是冻结的，不需要吸顶。
 *
 * [amplifyBonus] 是「售后服务」里选出来的增幅加值（毛血旺这类食神谱项的 +0.1、
 * 品阶选出来的融合附加倍率、真爱结晶与四转攻击力提升）：只加在增幅倍率表的每一格上；
 * 品阶表展示的是这张卡自己的原始曲线，不重复叠加。
 *
 * [inputs] 是攻击力列的全部输入：食神谱 / 图鉴、真爱结晶、金卡援护与拐卡数值。
 * [productionInputs] 是产火增幅列的全部输入：火苗产量加成、真爱结晶、金卡援护与
 * 产能增幅卡倍率（炎焱兔 / 防萤草灯笼二转）。
 * [fusionSelection] 是品阶小节当前的开关与档位：葡萄味软糖的星级表体力列靠它
 * 叠上深度融合 / 灵魂融合选出来的附加体力；麻辣负离子面包的星级表「链接攻击力」
 * 与品阶表「电流攻击力」也靠它叠上灵魂融合按当前档位选出来的纯加值；
 * 火炉菠萝面包的品阶攻击力行没有开关，逐档按完整攻击力公式常驻现算（[fusionTierAttackFinal]），
 * 不依赖 [fusionSelection]。
 *
 * [showServiceDerived] 表示售后服务里有没有任何一项开启：为 false 时隐藏
 * 「增幅攻击力」「增幅产量」这类由售后服务派生出来的列（一项都没开时它们与原始列数值完全相同），
 * 开启任意一项后带着过渡动画展开，全部关掉时再收起。
 */
@Composable
internal fun CardStatsTab(
    card: DefenseCard,
    padding: PaddingValues,
    amplifyBonus: Double,
    inputs: AttackInputs,
    productionInputs: ProductionInputs,
    fusionSelection: FusionSelection,
    showServiceDerived: Boolean,
) {
    val rowDirection = useRowDirectionTable()
    val listState = rememberLazyListState()
    val topInset = padding.calculateTopPadding()
    // 手机竖屏的四张表各有一个横向滚动位置：表项与吸顶表头共用同一个。
    val starScrollState = rememberScrollState()
    val tierScrollState = rememberScrollState()
    val skillScrollState = rememberScrollState()
    val decomposeScrollState = rememberScrollState()
    // 四张表头块（分节标题 + 表头行）的实测高度（像素）：表项排好后量一次，供覆盖层钉住与上推用。
    val starBlockHeight = remember { mutableIntStateOf(0) }
    val tierBlockHeight = remember { mutableIntStateOf(0) }
    val skillBlockHeight = remember { mutableIntStateOf(0) }
    val decomposeBlockHeight = remember { mutableIntStateOf(0) }
    // 表的数据（列、表头高度、列宽）在这里一次算好，表项与吸顶表头共用同一份，
    // 列宽只测一次，两边逐列对得齐。
    val starTable = if (card.blocks.isNotEmpty()) {
        rememberStarTableData(card, amplifyBonus, inputs, fusionSelection, showServiceDerived)
    } else {
        null
    }
    val tierTable = if (card.tiers.isNotEmpty()) {
        rememberTierTableData(card, inputs, fusionSelection)
    } else {
        null
    }
    val skill = card.skill
    // 个别卡只记了技能数值、没记技能点，这时不铺最后一列与总计卡。
    val skillHasCosts = skill.costs.size == CardSkill.LevelCount - 1
    val skillTable = if (skill.supported) {
        rememberSkillTableData(
            skill = skill,
            showCosts = skillHasCosts,
            cooldownReduction = inputs.bonus.cooldownReduction,
            attackSpeeds = inputs.bonus.attackSpeeds,
            productionInputs = productionInputs,
            showServiceDerived = showServiceDerived,
        )
    } else {
        null
    }
    val decompose = card.decompose
    val decomposeTable = if (decompose != null) rememberDecomposeTableData(decompose) else null
    // 分解兑换计算器入口左侧的货币图：只有星座卡 / 生肖卡 / 金卡才有，其它卡种为 null。
    val calculatorCurrencyIcon = decomposeCurrencyIcon(card.kind)

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            // 铺满内容区：内容不满一屏时空白处的手势也能进列表，折叠与回弹才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = topInset + StatPinnedHeaderTopPadding,
                // 末尾留白与一级页、「基本资料」版块一致：Scaffold 的 bottom padding 已含底栏高度。
                bottom = padding.calculateBottomPadding() + 12.dp,
            ),
        ) {
            if (starTable != null) {
                // 分节标题（含可能带的警告卡）与表头行同在表项里：吸顶时整块钉住。
                item(key = "starTable") {
                    StatTable(
                        title = "星级数据",
                        warning = card.starTableWarning,
                        data = starTable,
                        scrollState = starScrollState,
                        onBlockHeight = { starBlockHeight.intValue = it },
                        showServiceDerived = showServiceDerived,
                        levelCell = { level ->
                            StatStarCell(StarLevel.of(level), modifier = Modifier.fillMaxWidth())
                        },
                    )
                }
            }
            if (tierTable != null) {
                item(key = "tierTable") {
                    StatTable(
                        title = "品阶数据",
                        data = tierTable,
                        scrollState = tierScrollState,
                        onBlockHeight = { tierBlockHeight.intValue = it },
                        // 品阶表没有售后服务派生列，全部行常驻显示。
                        showServiceDerived = true,
                        levelCell = { level ->
                            StatTierCell(level, modifier = Modifier.fillMaxWidth())
                        },
                    )
                }
            }
            if (skillTable == null) {
                // 不支持技能的卡不铺表，分节标题照旧单独占一行，后面跟一句说明。
                item(key = "skillTitle") { StatSectionTitle("技能数据") }
                item(key = "skillUnsupported") { SkillUnsupportedCard() }
            } else {
                item(key = "skillTable") {
                    SkillValueTable(
                        skill = skill,
                        title = "技能数据",
                        data = skillTable,
                        scrollState = skillScrollState,
                        onBlockHeight = { skillBlockHeight.intValue = it },
                        showServiceDerived = showServiceDerived,
                    )
                }
                // 多行技能已经按 series 在列头里逐行写名（产能卡、糖人马、星穹马、奥西里斯神使等）；
                // 单行技能若 `detail` 与 `title` 不同（如取整方式之类的补充说明），在表尾另起一段文字。
                if (skill.detail.isNotEmpty() && skill.detail != skill.title) {
                    item(key = "skillDetail") {
                        Text(
                            text = skill.detail,
                            modifier = Modifier
                                .padding(horizontal = StatsSidePadding)
                                .padding(bottom = 16.dp),
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                        )
                    }
                }
                if (skillHasCosts) {
                    item(key = "skillCost") { SkillCostCard(skill) }
                }
            }
            if (decomposeTable != null) {
                item(key = "decomposeTable") {
                    DecomposeTable(
                        card = card,
                        title = "分解兑换数据",
                        data = decomposeTable,
                        scrollState = decomposeScrollState,
                        onBlockHeight = { decomposeBlockHeight.intValue = it },
                    )
                }
            }
            // 分解兑换数据表下方的计算器入口：星座卡 / 生肖卡 / 金卡才有。
            if (decomposeTable != null && calculatorCurrencyIcon != null) {
                item(key = "decomposeCalculatorEntry") {
                    DecomposeCalculatorEntry(card = card, currencyIcon = calculatorCurrencyIcon)
                }
            }
        }
        // 手机竖屏的表头吸顶：宽屏整表转置后行头列本来就是冻结的，不需要。
        // 吸顶的是整块表头块（分节标题 + 表头行），与表项里的块是同一套组合。
        if (!rowDirection) {
            starTable?.let { data ->
                PinnedStatHeader(listState, "starTable", topInset, starBlockHeight.intValue) {
                    StatPinnedBlock(title = "星级数据", warning = card.starTableWarning) {
                        StatTableHeaderRow(data, starScrollState, showServiceDerived)
                    }
                }
            }
            tierTable?.let { data ->
                PinnedStatHeader(listState, "tierTable", topInset, tierBlockHeight.intValue) {
                    StatPinnedBlock(title = "品阶数据") {
                        StatTableHeaderRow(data, tierScrollState, showServiceDerived = true)
                    }
                }
            }
            skillTable?.let { data ->
                PinnedStatHeader(listState, "skillTable", topInset, skillBlockHeight.intValue) {
                    StatPinnedBlock(title = "技能数据") {
                        SkillTableHeaderRow(data, skillScrollState, showServiceDerived)
                    }
                }
            }
            decomposeTable?.let { data ->
                PinnedStatHeader(listState, "decomposeTable", topInset, decomposeBlockHeight.intValue) {
                    StatPinnedBlock(title = "分解兑换数据") {
                        DecomposeTableHeaderRow(data, decomposeScrollState)
                    }
                }
            }
        }
    }
}

/**
 * 分解兑换数据表下方的计算器入口卡：只出现在星座卡 / 生肖卡 / 金卡的数据详情页里。
 *
 * 左侧是这张卡对应的分解兑换货币图（星座水晶 / 生肖宝珠 / 神谕之石），点击直接进入
 * 这张卡的分解兑换计算界面；[Route.DecomposeCalculator.fromDetail] 为 true，
 * 界面右上角换成跳目录页的 Tune 按钮。
 */
@Composable
private fun DecomposeCalculatorEntry(
    card: DefenseCard,
    currencyIcon: String,
) {
    val navigator = LocalNavigator.current
    val route = remember(card) {
        Route.DecomposeCalculator(image = card.forms.first().image, fromDetail = true)
    }
    AboutContentCard(
        // 卡片自身作一镜到底的源：底色传卡片默认的 surfaceContainer，圆角与卡片一致。
        modifier = Modifier.navExpansionSource(
            route = route,
            containerColor = MiuixTheme.colorScheme.surfaceContainer,
        ),
    ) {
        ArrowPreference(
            title = "分解兑换计算器",
            summary = "顾名思义，自助求和",
            startAction = {
                PackImage(
                    id = currencyIcon,
                    // BasicComponent 在 startAction 与文字之间另有 8dp 间距：这里只补 8dp，
                    // 图文间距与卡片四边 insideMargin（16dp）一致，四边等距。
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .size(44.dp),
                    contentScale = ContentScale.Fit,
                )
            },
            onClick = { navigator.push(route) },
        )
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
internal fun useRowDirectionTable(): Boolean {
    val density = LocalDensity.current
    val size = LocalWindowInfo.current.containerSize
    return with(density) {
        val width = size.width.toDp()
        val height = size.height.toDp()
        minOf(width, height) >= 600.dp || width > height
    }
}

/** 小节标题：与其它页面共用横线分节标题，表格自带 12dp 版心，标题跟着缩进。 */
@Composable
internal fun StatSectionTitle(text: String) {
    LineSectionTitle(text = text, horizontalPadding = StatsSidePadding)
}

/**
 * 手机竖屏的表头块：分节标题 + 可能的警告卡 + 表头行，从上到下贴在一起。
 * 表项里直接造在数据行上方，吸顶时 [PinnedStatHeader] 再照原样重画一份；
 * 两处用同一套组合，尺寸一致，钉住后与未滚动时逐像素对得上。
 */
@Composable
private fun StatPinnedBlock(
    title: String,
    modifier: Modifier = Modifier,
    warning: String? = null,
    header: @Composable () -> Unit,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        StatSectionTitle(title)
        warning?.let { WarningCard(text = it) }
        header()
    }
}

/**
 * 吸顶表头块在内容区里的纵向范围（像素）：[coverTop] 是页面底色盖板的顶，
 * [headerTop] 是表头块顶的位置（被表尾推走时会小于内容区顶），
 * [coverBottom] 是页面底色要盖到的位置。
 */
private data class PinnedHeaderBounds(
    val coverTop: Int,
    val headerTop: Int,
    val coverBottom: Int,
)

/**
 * 手机竖屏的吸顶表头块：列表项本身照常排布（不改布局），表头块快滚到内容区顶时，
 * 在上面盖一块页面底色，并把同一套表头块（分节标题 + 表头行）画在顶栏下方固定位置。
 *
 * 不用 `stickyHeader`：吸顶项只能钉在列表容器顶（顶栏后面），要让它停在顶栏下方就得
 * 给吸顶项内塞顶栏高度；而带分节标题的表不是列表第一项，内塞的顶栏高度会把未滚动时的
 * 标题与表头往下顶一截，改变现有布局。覆盖层不动列表排布，未滚动时完全不介入。
 *
 * 盖板顶跟着表项顶（[PinnedHeaderBounds.coverTop]）向上扫：表项刚滚到内容区顶时只盖住
 * 它自然滚上去的那一条，随着继续滚动再把顶栏后方的上一节内容平滑顶出去，不会一下子整片消失；
 * 数据行滑到表头块下沿就被挡住，不会穿到表头或顶栏后面；表尾滚到表头块下沿时，
 * 表头块跟着表尾一起上推，直到完全滑出，不压住下一节。
 *
 * [itemKey] 是表格列表项的 key，[blockHeightPx] 是实测的表头块高度（像素），
 * [topInset] 是顶栏高度。
 */
@Composable
private fun PinnedStatHeader(
    listState: LazyListState,
    itemKey: String,
    topInset: Dp,
    blockHeightPx: Int,
    content: @Composable () -> Unit,
) {
    // 表项还没排过（没量到高度）时不介入。
    if (blockHeightPx <= 0) return
    val density = LocalDensity.current
    // 表头块固定位置：与列表内容距顶栏的间距（contentPadding.top）一致。
    val pinTopPx = with(density) { (topInset + StatPinnedHeaderTopPadding).roundToPx() }
    val bounds by remember(listState, itemKey, pinTopPx, blockHeightPx) {
        derivedStateOf {
            val info = listState.layoutInfo.visibleItemsInfo.firstOrNull { it.key == itemKey }
                ?: return@derivedStateOf null
            // 列表项的 offset 不含 contentPadding，补上才是它在内容区（含顶栏区域）里的实际 y。
            val itemTop = info.offset + pinTopPx
            val itemBottom = itemTop + info.size
            // 未滚到内容区顶、或表格已完全滚出屏幕时，不盖表头。
            if (itemTop >= pinTopPx || itemBottom <= 0) return@derivedStateOf null
            val headerTop = minOf(pinTopPx, itemBottom - blockHeightPx)
            // 盖板顶跟着表项顶向上扫，进入顶栏区域后也只随着滚动逐步盖住，不瞬间变一整片。
            val coverTop = maxOf(itemTop, 0)
            val coverBottom = minOf(pinTopPx + blockHeightPx, itemBottom)
            if (coverBottom <= coverTop) {
                null
            } else {
                PinnedHeaderBounds(coverTop = coverTop, headerTop = headerTop, coverBottom = coverBottom)
            }
        }
    }
    val visible = bounds ?: return
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .offset { IntOffset(0, visible.coverTop) }
            .height(with(density) { (visible.coverBottom - visible.coverTop).toDp() })
            .background(MiuixTheme.colorScheme.surface)
            .clipToBounds(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(0, visible.headerTop - visible.coverTop) }
                .height(with(density) { blockHeightPx.toDp() }),
        ) {
            content()
        }
    }
}

/**
 * 星级数据表的数据：列（星级曲线 + 增幅攻击力列）、可见星级、表头高度与列宽。
 *
 * 标题与表格之间可能有张警告卡（[DefenseCard.starTableWarning]）：旋转喷壶类 6 张卡的
 * 星级数据都是一轮攻击的总伤害，CSV 的特别提示 / 附加说明收成一句话放在标题下方。
 *
 * 增幅攻击力列接在卡片自己的数据列后面，与它们共用同一批星级格子：
 * 有攻击路线的卡多出一列（多路时每路一列），没有的不出这几列；
 * 每一路独立判断强调色：这一路吃到任何一段增益（内部四段、反弹 / 全能，
 * 或这一路自己的名单类 / 子弹类增幅）就换强调色——平射增幅只点亮「水平」那一路，
 * 其余方向保持常规色。
 *
 * 融合卡的品阶体力附加也在这里叠：葡萄味软糖的两列体力各自按 [fusionSelection]
 * 选中的深度 / 灵魂档位加上附加体力，没开开关时与普通曲线一样；
 * 标了 [StatRow.fusionAttack] 的攻击力行（脆心死神大炮的「物理伤害」行）同理叠上
 * 品阶不分行附加攻击力，并按攻击力公式吃真爱结晶与战旗马全能增幅（[fusionAttackFinal]）；
 * 标了 [StatRow.fusionBonus] 的行（麻辣负离子面包的「链接攻击力」行）则叠上灵魂融合
 * 按当前档位选出来的纯加值，直接相加、不乘任何倍率，也不吃战旗马增幅。
 * 叠加增幅滑杆（元气牛，场上同类卡只数）乘在攻击力行上；
 * 自身叠加走开关的卡（里格神使 / 赫斯提亚神使 / 雪球兔）星级表不乘，只体现在增幅攻击力补出的那一列上。
 *
 * 攻击力列的表头分两行写：第一行固定「增幅攻击力」，第二行列宽只按较长的
 * 一行（「不转·水平」）量，不会被整串长标题把整列撑得很宽。
 */
@Composable
private fun rememberStarTableData(
    card: DefenseCard,
    amplifyBonus: Double,
    inputs: AttackInputs,
    fusionSelection: FusionSelection,
    showServiceDerived: Boolean,
): StatTableData {
    val blocks = card.blocks
    val fusion = card.fusion
    val levels = remember(blocks) { visibleLevels(blocks, StarLevel.Count) }
    // 攻击力列每格都按星级下标排满 19 格，缺数据的星级在这里补成「—」。
    val attacks = remember(card, inputs) { card.attackSeries(inputs) }
    val columns = remember(blocks, levels, amplifyBonus, inputs, attacks, fusion, fusionSelection) {
        buildColumns(
            blocks = blocks,
            levels = levels,
            amplifyBonus = amplifyBonus,
            healthScale = inputs.bonus.healthScale,
            // 叠加增幅滑杆（元气牛）：场上同类卡只数选出来的系数乘在攻击力行上（默认 1.0）。
            // 自身叠加走开关的卡（里格 / 赫斯提亚 / 雪球兔）星级表照常只展示原始曲线，
            // 系数只乘在增幅攻击力补出的那一列上（见 [CardCrossRowBoost]）。
            attackScale = inputs.stackScale,
            // 太阳饼的「生产时间减少2秒」直接减在产火间隔行上。
            fireRateReduction = inputs.bonus.fireRateReduction,
            // 面包家族（雷电长棍面包）的「攻击间隔减少1.5秒」与米其林雀烧对神农氏神使的
            // 「攻击间隔减少0.6秒」都直接减在攻击间隔行上。
            attackIntervalReduction = inputs.bonus.attackIntervalReduction,
            // 酒瓶炸弹「酒蒸鸡」与开水壶炸弹「茶叶蛋」的「冷却时间减少1秒」直接减在冷却时间行上。
            cooldownReduction = inputs.bonus.cooldownReduction,
            // 品阶选中的附加体力：只有标了 fusionHealth 的体力块会用到。
            fusionHealthBonus = { kind -> fusion?.healthAt(fusionSelection, kind) ?: 0.0 },
            // 品阶选中的不分行附加攻击力：只有标了 fusionAttack 的攻击力行会用到（脆心死神大炮），
            // 按攻击力公式吃真爱结晶与战旗马的全能增幅（[fusionAttackFinal]）。
            fusionAttackBonus = {
                fusionAttackFinal(fusion?.singleAttackAt(fusionSelection) ?: 0.0, inputs)
            },
            // 品阶选中的按行纯加值（麻辣负离子面包的灵魂链接附加）：只有标了 fusionBonus
            // 的行会用到，按当前档位直接加在格子原始值上。
            fusionRowBonus = { effect -> fusion?.rowAttackBonusAt(fusionSelection, effect) ?: 0.0 },
        ) +
            attacks.map { series ->
                StatColumn(
                    title = series.title,
                    values = levels.map { level ->
                        series.values.getOrNull(level).orEmpty().ifEmpty { MissingCellText }
                    },
                    // 强调色按路各自算：平射增幅只点亮水平那一路。
                    amplified = series.amplified,
                    // 表头第二行写形态与方向（「不转·水平」）：手机竖屏分两行、PAD 拼回一行。
                    detail = series.detail,
                    // 售后服务派生列：没开任何售后服务时隐藏（见 [CardServiceConfig.hasActiveService]）。
                    serviceDerived = true,
                )
            }
    }
    return rememberStatTableData(
        columns = columns,
        levels = levels,
        levelHeader = "星级",
        showServiceDerived = showServiceDerived,
    )
}

/**
 * 品阶数据表的数据，结构同星级数据，等级列换成品阶徽章。
 *
 * 品阶表的附加倍率是这张卡自己的原始曲线：售后服务里选中的倍率加值只叠在星级表上，
 * 这里再叠一遍就成了同一个倍率算两次。例外是标了 [StatRow.fusionBonus] 的行
 * （麻辣负离子面包的「电流攻击力」）：灵魂融合的电流附加是纯加值，
 * 按 [fusionSelection] 当前档位直接叠在这一行上；标了 [StatRow.fusionTierAttack] 的行
 * （火炉菠萝面包的「攻击力 / 灵魂融合」）逐档按完整攻击力公式现算
 * （[fusionTierAttackFinal]，吃食神谱 / 结晶 / 图鉴 / 金卡援护与平射 / 反弹 / 全能增幅），
 * 结果直接替代原始数值，不受品阶开关影响（这类卡没有品阶开关）。
 */
@Composable
private fun rememberTierTableData(
    card: DefenseCard,
    inputs: AttackInputs,
    fusionSelection: FusionSelection,
): StatTableData {
    val blocks = card.tiers
    val fusion = card.fusion
    // 品阶列数由数据行长度决定（目前 I~XVI 共 16 格）。
    val levels = remember(blocks) {
        visibleLevels(blocks, blocks.maxOf { block -> block.rows.maxOf { it.values.size } })
    }
    val columns = remember(blocks, levels, fusion, fusionSelection, inputs) {
        buildColumns(
            blocks,
            levels,
            amplifyBonus = 0.0,
            healthScale = 1.0,
            fusionRowBonus = { effect -> fusion?.rowAttackBonusAt(fusionSelection, effect) ?: 0.0 },
            fusionTierAttack = { raw -> card.fusionTierAttackFinal(raw, inputs) },
        )
    }
    return rememberStatTableData(
        columns = columns,
        levels = levels,
        levelHeader = "品阶",
        // 品阶表没有售后服务派生列，全部列常驻显示。
        showServiceDerived = true,
    )
}

/**
 * 一张星级 / 品阶表的数据：各列与可见等级，以及手机竖屏表头高度与统一的格子宽度。
 * 表项与吸顶表头共用同一份，表头高度与列宽只算一次，两边才对得齐。
 */
private class StatTableData(
    val columns: List<StatColumn>,
    val levels: List<Int>,
    val levelHeader: String,
    val headerHeight: Dp,
    val cellWidth: Dp,
)

@Composable
private fun rememberStatTableData(
    columns: List<StatColumn>,
    levels: List<Int>,
    levelHeader: String,
    showServiceDerived: Boolean,
): StatTableData {
    // 隐藏派生列时表头高度与列宽只按剩下的列量：否则收起增幅攻击力列后还会留着两行表头的高度。
    val visibleColumns = if (showServiceDerived) columns else columns.filterNot { it.serviceDerived }
    // 表头有三行（带单位说明）时最高、两行（攻击力列与带形态小标题的列）次之，否则单行；
    // 整张表一起统一高度，各行行首才能与右侧逐行对齐。
    val targetHeaderHeight = when {
        visibleColumns.any { it.unit.isNotEmpty() } -> StatTableHeaderThreeLineHeight
        visibleColumns.any { it.detail.isNotEmpty() } -> StatTableHeaderTwoLineHeight
        else -> StatTableHeaderHeight
    }
    // 列宽按表头的每一行分别量：三行各放各的，不把几段拼起来算成一串长文。
    val targetCellWidth = rememberStatCellWidth(
        labels = visibleColumns.flatMap { listOf(it.title, it.detail, it.unit) }.filter { it.isNotEmpty() },
        values = visibleColumns.flatMap { it.values },
    )
    // 列显隐的同时把表头高度与列宽一起缓动过去，不会瞬间跳成另一种尺寸。
    val headerHeight = rememberAnimatedStatMetric(targetHeaderHeight, showServiceDerived)
    val cellWidth = rememberAnimatedStatMetric(targetCellWidth, showServiceDerived)
    return remember(columns, levels, levelHeader, headerHeight, cellWidth) {
        StatTableData(columns, levels, levelHeader, headerHeight, cellWidth)
    }
}

/**
 * 表头高度 / 列宽这类尺寸随派生列显隐缓动：[reveal] 为 true 用展开弹簧、false 用收起弹簧，
 * 与列本身的显隐动画同一组规格；首次组合直接取目标值，进入页面时不会凭空播一遍过渡。
 */
@Composable
private fun rememberAnimatedStatMetric(target: Dp, reveal: Boolean): Dp =
    animateDpAsState(
        targetValue = target,
        animationSpec = if (reveal) StatRevealDpSpec else StatHideDpSpec,
        label = "statDerivedMetric",
    ).value

/**
 * 一张星级 / 品阶表：星级做行，每条曲线做一列。
 *
 * 一个版块只出一张表：能量喵的平射 / 投手 / 体力这些 Block 的行全部摊平进同一张表，
 * 共用最左侧固定的星级列和同一个横向滚动位置，而不是每个 Block 各滚各的。
 *
 * 整张表不包在一张大 Card 里：表头直接画在页面底色上，星级列与每个数据格
 * 各是一张 [AppCard]，带 Sink 按压反馈，看起来就像一格一格的单元格。
 * 星级列卡片与右侧第一列数据卡之间也留一个 8dp 的格子缝，与列内节奏一致。
 *
 * 格子宽度按整张表里最长的表头 / 数值实测，内容短就窄、内容长就宽，
 * 不会为了填满屏幕把卡片拉得很空。星级列固定在最左侧，画数据包里的
 * `star_image_0..16`（Max / Ultra 写 M / U）；数据列往屏幕右缘之外排开，
 * 超出屏幕的部分靠横向滑动查看，由 [StatHorizontalScroll] 统一挂 miuix 的越界回弹；
 * 内容末尾留 12dp，滑到最后一列时卡片不会贴住屏幕边缘。
 *
 * [amplifyBonus] 打开时，增幅倍率表的那几列换成 Important 强调配色；
 * [healthScale] 同理，乘过体力倍率的体力列也换强调色。
 *
 * 块标题不再单独占一行：行标签自带「倍率 / 体力」这类词时直接当表头，只有
 * 「不转 / 二转」这种纯形态名才补上块标题（见 [columnLabel]）。
 *
 * 攻击力列的表头有两段：手机竖屏分两行写（一行「增幅攻击力」、一行「不转·水平」），
 * 列宽只按两行里较长的那行量；PAD 布局则一行写成「增幅攻击力（不转·水平）」。
 *
 * PAD 布局上整张表转置（见 [TransposedStatTable]）：星级图从左侧固定列变成
 * 顶行的列头，每条曲线从一列变成一行——宽屏上横着摆星级、竖着读一项项数据。
 *
 * [title] 是分节标题，与表头行拼成手机竖屏的表头块：表项里直接造在表头行上方，
 * 吸顶时整块由 [PinnedStatHeader] 钉住；[warning] 是标题下方可选的警告卡（星级表专有），
 * 也一并归入表头块；[onBlockHeight] 报告实测的表头块高度（像素）。
 * [data] 是已经算好的一整张表：列（[StatColumn]，星级 / 品阶表由 [buildColumns]
 * 摊平各个 Block 得到）、真正有数据的等级与手机竖屏的表头高度 / 列宽；
 * [levelCell] 画一格的等级标识：星级格画星级图，品阶格画品阶徽章。
 * [scrollState] 与吸顶表头（[StatTableHeaderRow]）共用，两边横滑同步。
 * [showServiceDerived] 控制售后服务派生列（[StatColumn.serviceDerived]）的显隐：
 * 手机竖屏横向展开 / 收起列，PAD 布局纵向展开 / 收起对应行，同时缓动表头高度与列宽。
 * 首列表头的标题（「星级」/「品阶」）写在 [StatTableData.levelHeader]：
 * 手机端写左列顶上，PAD 端写左上角。
 */
@Composable
private fun StatTable(
    title: String,
    data: StatTableData,
    scrollState: ScrollState,
    onBlockHeight: (Int) -> Unit,
    showServiceDerived: Boolean,
    levelCell: @Composable (level: Int) -> Unit,
    warning: String? = null,
) {
    val normalColors = CardDefaults.defaultColors()
    val amplifiedColors = accentCardColors()
    val columns = data.columns
    val levels = data.levels
    if (useRowDirectionTable()) {
        // PAD 布局：标题照旧在上，整表转置——星级图横排成列头行，每条曲线各占一行、行首写数据名。
        // 行首一行写完整表头（「增幅攻击力（不转·水平）」）：宽屏横向管够，不必拆行。
        val rowLabels = columns.map { it.oneLineLabel }
        // 隐藏派生行时行头列宽与数据列宽只按剩下的行量；切换时与行的显隐同一组弹簧缓动。
        val visibleRowLabels = if (showServiceDerived) {
            rowLabels
        } else {
            columns.filterNot { it.serviceDerived }.map { it.oneLineLabel }
        }
        val rowHeaderWidth = rememberAnimatedStatMetric(
            target = rememberStatCellWidth(labels = visibleRowLabels, values = emptyList()),
            reveal = showServiceDerived,
        )
        val columnWidth = rememberAnimatedStatMetric(
            target = rememberStatCellWidth(
                labels = emptyList(),
                values = columns.filter { showServiceDerived || !it.serviceDerived }.flatMap { it.values },
            ),
            reveal = showServiceDerived,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            StatSectionTitle(title)
            warning?.let { WarningCard(text = it) }
            TransposedStatTable(
                rowLabels = rowLabels,
                cornerTitle = data.levelHeader,
                rowHeaderWidth = rowHeaderWidth,
                // 列头是星级图：列宽只按数值量，星级图在格子里居中。
                columnWidth = columnWidth,
                headerHeight = StatTableRowHeight,
                rowHeight = StatTableRowHeight,
                columnCount = levels.size,
                rowVisible = { row -> !columns[row].serviceDerived || showServiceDerived },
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
        }
        return
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        // 表头块（分节标题 + 可选警告卡 + 表头行）一并量高，吸顶时由 PinnedStatHeader 整块钉住。
        StatPinnedBlock(
            title = title,
            warning = warning,
            modifier = Modifier.onSizeChanged { onBlockHeight(it.height) },
        ) {
            StatTableHeaderRow(data, scrollState, showServiceDerived)
        }
        // 表头与第一行之间的缝隙：与原来表头、数据行同列时的 spacedBy 一致。
        Spacer(modifier = Modifier.height(StatCellGap))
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
                    levels.forEach { level ->
                        levelCell(level)
                    }
                }
                StatHorizontalScroll(
                    scrollState = scrollState,
                    modifier = Modifier.width(dataWidth),
                    // 列间距挪进每一项内部：派生列收起时缝隙跟着一起收成 0，
                    // 不会在显隐切换的瞬间凭空多出 / 少掉一份 8dp 间距。
                    itemSpacing = 0.dp,
                    trailingPadding = StatsSidePadding - StatCellGap,
                ) {
                    columns.forEach { column ->
                        AnimatedVisibility(
                            visible = !column.serviceDerived || showServiceDerived,
                            enter = StatColumnRevealEnter,
                            exit = StatColumnRevealExit,
                        ) {
                            Box(modifier = Modifier.padding(end = StatCellGap)) {
                                Column(
                                    modifier = Modifier.width(data.cellWidth),
                                    verticalArrangement = Arrangement.spacedBy(StatCellGap),
                                ) {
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
        }
    }
}

/**
 * 手机竖屏星级 / 品阶表的表头行：吸顶时由 [PinnedStatHeader] 盖在列表上方重画。
 * 左列「星级 / 品阶」固定，右侧各列表头与表体共用同一个横向滚动位置（[scrollState]）。
 * 派生列的显隐动画与表体同一套（[showServiceDerived] 与表体同一份状态）。
 */
@Composable
private fun StatTableHeaderRow(
    data: StatTableData,
    scrollState: ScrollState,
    showServiceDerived: Boolean,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding),
    ) {
        val dataWidth = maxWidth - StatLevelWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            StatHeaderText(
                text = data.levelHeader,
                modifier = Modifier.width(StatLevelWidth),
                height = data.headerHeight,
            )
            StatHorizontalScroll(
                scrollState = scrollState,
                modifier = Modifier.width(dataWidth),
                itemSpacing = 0.dp,
                trailingPadding = StatsSidePadding - StatCellGap,
            ) {
                data.columns.forEach { column ->
                    AnimatedVisibility(
                        visible = !column.serviceDerived || showServiceDerived,
                        enter = StatColumnRevealEnter,
                        exit = StatColumnRevealExit,
                    ) {
                        Box(modifier = Modifier.padding(end = StatCellGap)) {
                            StatHeaderText(
                                text = column.title,
                                modifier = Modifier.width(data.cellWidth),
                                height = data.headerHeight,
                                detail = column.detail,
                                unit = column.unit,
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
 * [rowVisible] 控制第 `row` 行是否显示（默认全显示）：隐藏时整行纵向收起 / 展开，
 * 行头列与每个数据列同步，行间距写在每一项内部随行一起收缩。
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
    rowVisible: (row: Int) -> Boolean = { true },
) {
    val scrollState = rememberScrollState()
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding)
            // 行间距已挪进每一项内部：这 8dp 是给最后一行补的外边距，总留白仍为 16dp，
            // 隐藏最后一行时它自己的 8dp 缝隙跟着收起，不会留下多余空隙。
            .padding(bottom = 16.dp - StatCellGap),
    ) {
        // 与手机端一致：行头列与数据区之间也留一个格子缝。
        val dataWidth = maxWidth - rowHeaderWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            Column(modifier = Modifier.width(rowHeaderWidth)) {
                // 左上角格写首列标题；高度与列头行一致，行首的数据名才逐行对齐。
                Box(modifier = Modifier.padding(bottom = StatCellGap)) {
                    StatHeaderText(
                        text = cornerTitle,
                        modifier = Modifier.fillMaxWidth(),
                        height = headerHeight,
                    )
                }
                rowLabels.forEachIndexed { row, label ->
                    AnimatedVisibility(
                        visible = rowVisible(row),
                        enter = StatRowRevealEnter,
                        exit = StatRowRevealExit,
                    ) {
                        Box(modifier = Modifier.padding(bottom = StatCellGap)) {
                            StatHeaderText(
                                text = label,
                                modifier = Modifier.fillMaxWidth(),
                                height = rowHeight,
                            )
                        }
                    }
                }
            }
            StatHorizontalScroll(
                scrollState = scrollState,
                modifier = Modifier.width(dataWidth),
            ) {
                repeat(columnCount) { column ->
                    Column(modifier = Modifier.width(columnWidth)) {
                        Box(modifier = Modifier.padding(bottom = StatCellGap)) {
                            headerCell(column)
                        }
                        rowLabels.indices.forEach { row ->
                            AnimatedVisibility(
                                visible = rowVisible(row),
                                enter = StatRowRevealEnter,
                                exit = StatRowRevealExit,
                            ) {
                                Box(modifier = Modifier.padding(bottom = StatCellGap)) {
                                    dataCell(row, column)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 数据表的横向滑动区：外层 [Box] 挂 miuix 的越界回弹，内层 [Row] 自己横向滚动。
 *
 * 回弹必须挂在外层：`overScrollHorizontal` 靠 nested scroll 接住滚动容器没消费掉的
 * 位移与速度，得是滚动容器的祖先才能收到派发；与 `horizontalScroll` 串在同一个节点上、
 * 排在它后面会落进滚动容器的内层，收不到事件，滑到边缘就是硬停。
 * 内层自带的 Compose 拉伸效果同时关掉（`overscrollEffect = null`），
 * 否则会和弹簧回弹叠成两层。
 *
 * 末尾的 12dp 写在横滑内侧，跟着内容一起滑走：滑到最后一张卡时才露出来，
 * 不影响滑动中右缘的出血。桌面端摸不到触摸拖拽，鼠标拖动与竖向滚轮由
 * [desktopHorizontalScroll] 补上。
 *
 * [itemSpacing] / [trailingPadding] 默认是格子缝与末尾 12dp；需要把间距包进子项内部做显隐动画的
 * 表格（竖屏星级 / 技能表）会传 `0.dp` 与 `StatsSidePadding - StatCellGap`，
 * 自行在每一项末尾补 [StatCellGap]，滑到末列时的总留白保持不变。
 */
@Composable
internal fun StatHorizontalScroll(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    itemSpacing: Dp = StatCellGap,
    trailingPadding: Dp = StatsSidePadding,
    content: @Composable RowScope.() -> Unit,
) {
    Box(
        modifier = modifier.overScrollHorizontal(
            isEnabled = { scrollState.canScrollBackward || scrollState.canScrollForward },
        ),
    ) {
        Row(
            modifier = Modifier
                .desktopHorizontalScroll(scrollState)
                .horizontalScroll(scrollState, overscrollEffect = null)
                .padding(end = trailingPadding),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            content = content,
        )
    }
}

/**
 * 摊平后的一列：表头文字、逐星级的格子文字，以及这一列是否吃过增幅或体力倍率。
 *
 * 表头拆成 [title]、[detail]、[unit] 三段：普通列只有 [title]；攻击力列（「攻击力」+「紫红子弹」）
 * 与只写形态（「不转」「初级融合」）的列带 [detail] 作小标题；承载卡的「承受时长」列
 * 再带 [unit]（「单位为分钟」）作第三行——手机竖屏分三行写，[oneLineLabel] 再供 PAD 拼回一行。
 *
 * [serviceDerived] 标记这一列是由售后服务派生出来的（星级表的「增幅攻击力」、
 * 技能表的「增幅产量」）：一项售后服务都没开时与原始列数值完全相同，隐藏不显示；
 * 开启任意一项后才带过渡动画展开。
 */
internal class StatColumn(
    val title: String,
    val values: List<String>,
    val amplified: Boolean,
    val detail: String = "",
    val unit: String = "",
    val serviceDerived: Boolean = false,
) {
    /** PAD 布局一行放下的写法：「承受时长（不转·岩浆/海底，单位为分钟）」；没有后两段时只写标题。 */
    val oneLineLabel: String
        get() = when {
            detail.isEmpty() && unit.isEmpty() -> title
            unit.isEmpty() -> "$title（$detail）"
            detail.isEmpty() -> "$title（$unit）"
            else -> "$title（$detail，$unit）"
        }
}

/**
 * 把各 Block 的行按顺序摊平成列；增幅加成只作用在增幅倍率行，体力倍率只作用在体力行，
 * 叠加增幅系数（[attackScale]）只作用在攻击力行。
 *
 * 星级表只展示 CSV 的原始攻击力曲线；自身叠加走开关的卡（里格 / 赫斯提亚 / 雪球兔）
 * 不在这里乘系数，系数由 [attackSeries] 补进增幅攻击力那一列；元气牛任何形态都叠加，
 * 滑杆选出来的系数整块乘在攻击力行上。
 *
 * 产火间隔减免（[fireRateReduction]）只作用在产火间隔行，攻击间隔减免
 * （[attackIntervalReduction]）只作用在攻击间隔行，冷却时间减免（[cooldownReduction]）
 * 只作用在冷却时间行，都是按秒直接减。
 *
 * 时间 / 间隔类数值（[StatRow.valueUnit] 为 [StatUnit.Seconds]，默认跟随行类别）在数字格
 * 末尾补「秒」——冷却时间、攻击间隔、产火间隔，以及归入 [StatKind.Other] 但以秒计的
 * 准备时间；承受时长以分钟计（[StatBlock.unit]）、文案格（「∞」）与缺数据格（「—」）不补。
 *
 * [fusionHealthBonus] 按路取产品阶选中的体力附加：[StatRow.fusionHealth] 非空的体力行
 * 把它加在每一格上（先加附加、再乘食神谱的体力倍率）；标了 [StatRow.healthDrainPerSecond]
 * 的承受时长行再按棉花体力折算（体力 ÷ 每秒伤害，上限 [CottonLifetimeMinutes] 分钟）。
 *
 * [fusionAttackBonus] 取标了 [StatRow.fusionAttack] 的攻击力行（脆心死神大炮的「物理伤害」行）
 * 按攻击力公式算好的最终攻击力：品阶选中的不分行附加攻击力先经食神谱 / 真爱结晶 / 图鉴、
 * 金卡援护与战旗马这类全能增幅处理（[fusionAttackFinal]），再直接加在每一格上，
 * 不等同于攻击路线补出的「增幅攻击力」列。
 *
 * [fusionRowBonus] 取标了 [StatRow.fusionBonus] 的行（麻辣负离子面包的「链接攻击力」
 * 与「电流攻击力」行）：灵魂融合按当前档位选出来的附加量直接作为纯加值加在原始值上，
 * 不乘任何倍率、不吃战旗马增幅，也不进攻击力公式。
 *
 * [fusionTierAttack] 取标了 [StatRow.fusionTierAttack] 的品阶攻击力行（火炉菠萝面包的
 * 「攻击力 / 灵魂融合」行）：每格用该档原始值按完整攻击力公式现算，结果直接替代原始数值；
 * 与原值不同时该列换强调色。
 */
internal fun buildColumns(
    blocks: List<StatBlock>,
    levels: List<Int>,
    amplifyBonus: Double,
    healthScale: Double,
    attackScale: Double = 1.0,
    fireRateReduction: Double = 0.0,
    attackIntervalReduction: Double = 0.0,
    cooldownReduction: Double = 0.0,
    fusionHealthBonus: (FusionHealthKind) -> Double = { 0.0 },
    fusionAttackBonus: (StatRow) -> Double = { 0.0 },
    fusionRowBonus: (FusionEffect) -> Double = { 0.0 },
    fusionTierAttack: (Double) -> Double = { it },
): List<StatColumn> = run {
    // 承受时长由棉花体力折算：先找同一张卡里标了棉花的那一行当底稿。
    val cottonRow = blocks.firstNotNullOfOrNull { block ->
        block.rows.firstOrNull { it.fusionHealth == FusionHealthKind.Cotton }
    }
    val cottonBonus = cottonRow?.fusionHealth?.let(fusionHealthBonus) ?: 0.0
    blocks.flatMap { block ->
        val bonus = if (block.kind == StatKind.Amplify) amplifyBonus else 0.0
        val scale = if (block.kind == StatKind.Health) healthScale else 1.0
        // 太阳饼的「生产时间减少N秒」只作用在产火间隔行上，面包家族与米其林雀烧的
        // 「攻击间隔减少X秒」只作用在攻击间隔行上，酒瓶炸弹 / 开水壶炸弹的
        // 「冷却时间减少1秒」只作用在冷却时间行上，三类各管各的。
        val reduction = when (block.kind) {
            StatKind.FireRate -> fireRateReduction
            StatKind.AttackInterval -> attackIntervalReduction
            StatKind.Cooldown -> cooldownReduction
            else -> 0.0
        }
        block.rows.map { row ->
            // 叠加增幅乘在基础攻击力上：只作用在攻击力行，体力 / 倍率行不受影响。
            val attackFactor = if (block.kind == StatKind.Attack && row.kind == StatKind.Attack) {
                attackScale
            } else {
                1.0
            }
            val header = columnHeader(block, row)
            // 只有产品阶体力附加的行才加这一项：同一块表里的盘子 / 棉花行各算各的。
            val healthBonus = row.fusionHealth?.let(fusionHealthBonus) ?: 0.0
            // 只有标了 fusionAttack 的攻击力行才加品阶不分行附加：脆心死神大炮的三段合计
            // 已由调用方按攻击力公式算好（含真爱结晶与战旗马全能增幅）；
            // 标了 fusionBonus 的行再加灵魂融合按行附的纯加值（麻辣负离子面包）。
            val attackBonus = (if (row.fusionAttack) fusionAttackBonus(row) else 0.0) +
                (row.fusionBonus?.let(fusionRowBonus) ?: 0.0)
            val drain = row.healthDrainPerSecond
            // 时间 / 间隔类数值展示时在值后补「秒」：默认跟随行类别，准备时间单独标 Seconds。
            val seconds = row.valueUnit == StatUnit.Seconds
            // 品阶表攻击力行（火炉菠萝面包）按攻击力公式现算每一档：结果直接替代原始数值。
            var tierAttackChanged = false
            val values = levels.map { level ->
                val value = row.values.getOrNull(level) ?: StatValue.Missing
                val cotton = cottonRow?.values?.getOrNull(level)
                if (row.fusionTierAttack && value is StatValue.Num) {
                    val computed = fusionTierAttack(value.value)
                    if (computed != value.value) tierAttackChanged = true
                    formatStatNumber(computed)
                } else if (drain != null && cotton is StatValue.Num) {
                    // 承受时长 = 最终棉花体力 ÷ 每秒伤害，最多撑到棉花自动销毁的 20 分钟；
                    // 口径与体力列一致（先加附加、再乘食神谱的体力倍率并取整），保留两位小数展示。
                    val scaledCotton = (cotton.value + cottonBonus) * healthScale
                    val flooredCotton = if (healthScale == 1.0) {
                        scaledCotton
                    } else {
                        floor(scaledCotton + 1e-9)
                    }
                    val minutes = flooredCotton / drain / 60.0
                    formatStatNumber(round(minutes.coerceAtMost(CottonLifetimeMinutes) * 100) / 100)
                } else if (reduction > 0.0 && value is StatValue.Num) {
                    formatStatNumber((value.value - reduction).coerceAtLeast(0.0)) +
                        if (seconds) SecondsUnitSuffix else ""
                } else {
                    statText(
                        value = value,
                        amplifyBonus = bonus,
                        copies = row.copies,
                        cap = row.cap,
                        healthScale = scale,
                        healthBonus = healthBonus,
                        attackScale = attackFactor,
                        attackBonus = attackBonus,
                        seconds = seconds,
                    )
                }
            }
            StatColumn(
                title = header.title,
                values = values,
                // 折算列跟着体力列一起标强调色：附加体力或食神谱倍率改变了时长。
                amplified = if (drain != null) {
                    cottonBonus != 0.0 || healthScale != 1.0
                } else {
                    bonus != 0.0 || scale != 1.0 || reduction > 0.0 || healthBonus != 0.0 ||
                        attackFactor != 1.0 || attackBonus != 0.0 || tierAttackChanged
                },
                detail = header.detail,
                unit = header.unit,
            )
        }
    }
}

/**
 * 整张表统一的格子宽度：把最长的表头与数值实测出来，再加上两侧文字留白。
 *
 * 宽度贴着内容走，数据短的表就不会出现一张很宽、中间只有一个数的空卡。
 */
@Composable
internal fun rememberStatCellWidth(labels: List<String>, values: List<String>): Dp {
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
 * [detail] 是第二行的限定说明：攻击力列写形态 / 方向（「不转·水平」），
 * 只写形态的数据列写「初级融合」这类小标题，其余列留空、保持单行。
 * [unit] 是第三行的单位说明（承载卡的「承受时长」写「单位为分钟」），空着不占行。
 * 三行都不换行，放不下时各自按阶梯字号缩字；
 * [height] 要和同一张表的其它表头一致，否则列头高度不同、右侧逐行就不齐了；
 * 转置表里行首的数据名也用它画，传数据行高才能与右侧数值格逐行对齐。
 * 默认整行居中；武器数据表的宽屏行头传 [TextAlign.Start]，文字靠左与宝石图同一列。
 */
@Composable
internal fun StatHeaderText(
    text: String,
    modifier: Modifier = Modifier,
    height: Dp = StatTableHeaderHeight,
    detail: String = "",
    unit: String = "",
    textAlign: TextAlign = TextAlign.Center,
) {
    Box(
        modifier = modifier.height(height),
        contentAlignment = Alignment.Center,
    ) {
        if (detail.isEmpty() && unit.isEmpty()) {
            StatHeaderLine(
                text = text,
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                fontWeight = FontWeight.Medium,
                minFontSize = StatHeaderMinFontSize,
                textAlign = textAlign,
            )
        } else {
            // 两 / 三行：上行是数据名，下面小一号、常规字重，写限定范围（形态 / 方向）与单位。
            Column(
                horizontalAlignment = when (textAlign) {
                    TextAlign.Center -> Alignment.CenterHorizontally
                    TextAlign.End -> Alignment.End
                    else -> Alignment.Start
                },
            ) {
                StatHeaderLine(
                    text = text,
                    fontSize = MiuixTheme.textStyles.title4.fontSize,
                    fontWeight = FontWeight.Medium,
                    minFontSize = StatHeaderMinFontSize,
                    textAlign = textAlign,
                )
                if (detail.isNotEmpty()) {
                    StatHeaderLine(
                        text = detail,
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        fontWeight = FontWeight.Normal,
                        minFontSize = StatHeaderDetailMinFontSize,
                        textAlign = textAlign,
                    )
                }
                if (unit.isNotEmpty()) {
                    StatHeaderLine(
                        text = unit,
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        fontWeight = FontWeight.Normal,
                        minFontSize = StatHeaderDetailMinFontSize,
                        textAlign = textAlign,
                    )
                }
            }
        }
    }
}

/** 表头的一行：单行按 [textAlign] 对齐，放不下时按 [minFontSize] 封底逐级缩字。 */
@Composable
private fun StatHeaderLine(
    text: String,
    fontSize: TextUnit,
    fontWeight: FontWeight,
    minFontSize: TextUnit,
    textAlign: TextAlign = TextAlign.Center,
) {
    Text(
        text = text,
        fontSize = fontSize,
        fontWeight = fontWeight,
        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        textAlign = textAlign,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        autoSize = rememberStatAutoSize(maxFontSize = fontSize, minFontSize = minFontSize),
    )
}

/**
 * 一个数据格：单独一张小卡，带 Sink 按压反馈；[colors] 传 强调Card 配色时
 * 表示这一列已经吃过增幅加成，底色跟着换成强调色。
 */
@Composable
internal fun StatValueCell(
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
 * 星级图与强卡成功率计算器同一套（`star_image_*`），不必另做图标；
 * [height] 默认与星级表行高一致，武器数据表行高不同时按自己的行高传入。
 */
@Composable
internal fun StatStarCell(level: StarLevel, modifier: Modifier = Modifier, height: Dp = StatTableRowHeight) {
    StatLabelCell(modifier = modifier, height = height) {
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
internal fun StatTierCell(level: Int, modifier: Modifier = Modifier) {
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
internal fun StatLabelCell(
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

/** 一条数据列表头的三段：大标题、小标题与第三行说明（单位 / 「灵魂融合」）。 */
private data class StatHeaderParts(val title: String, val detail: String, val unit: String)

/**
 * 表头：块标题括号里只是「有哪几个形态」的备忘（「攻击力(不转、一转)」），大标题只取属性名；
 * 行标签能拆的再拆两段——大标题写属性名，小标题写形态 / 方向 / 子弹类型，
 * 手机竖屏分两行、PAD 拼回一行「攻击力（不转）」。
 *
 * 拆法按行标签的形态分六种：
 * 1. 行标签自带两段换行（「附加攻击力\n链接攻击力\n灵魂融合」）：按换行拆成三段，
 *    依次当大标题、小标题与第三行说明（麻辣负离子面包的两条灵魂融合附加）；
 * 2. 行标签自带一段换行（「易伤倍率\n不转」「易伤倍率\nBOSS·不转」）：按换行拆成上下两段，
 *    前段当大标题、后段当小标题（醉翁马的四条易伤倍率曲线）；
 * 3. 块带单位说明（[StatBlock.unit] 非空，「承受时长」写「单位为分钟」）：直接拿块名当大标题，
 *    行标签本身就是完整的限定说明（「不转·岩浆/海底」），单位由 [StatColumn.unit] 管；
 * 4. 纯形态名（「不转」「初级融合」），或形态 + 属性词（「不转攻击力」「不转倍率」「二转体力」）：
 *    去掉形态后留下的属性名当大标题；
 * 5. 攻击力块与增幅块里没有固定词尾的行（「紫红子弹」「其他方向」「终转×1.4」「终转叠加两次」）：
 *    大标题直接写块名，整段行标签进小标题；
 * 6. 其余块（「体力」「定身概率」这类行标签本身就能看懂）保持单行。
 *
 * 否则能量喵的平射与投手两张表都会只剩「不转 / 二转」，分不清是哪一项；
 * 雪芭煮蛋器的品阶表则会丢掉「定身概率」这类大标题。
 */
private fun columnHeader(block: StatBlock, row: StatRow): StatHeaderParts {
    val lines = row.label.split('\n')
    if (lines.size >= 3) return StatHeaderParts(lines[0], lines[1], lines[2])
    if (lines.size == 2) return StatHeaderParts(lines[0], lines[1], block.unit)
    val title = block.title.substringBefore('(')
    if (block.unit.isNotEmpty()) return StatHeaderParts(title, row.label, block.unit)
    if (row.label == title) return StatHeaderParts(title, "", "")
    if (row.label in FormOnlyLabels) return StatHeaderParts(title.removeSuffix("倍率"), row.label, "")
    val suffix = StatRowLabelSuffixes.firstOrNull { row.label.endsWith(it) && row.label.length > it.length }
    if (suffix != null) return StatHeaderParts(title, row.label.removeSuffix(suffix), "")
    if (block.kind == StatKind.Attack || block.kind == StatKind.Amplify) {
        return StatHeaderParts(title, row.label, "")
    }
    return StatHeaderParts(row.label, "", "")
}

/** 行标签里跟在形态后面的属性词（「不转攻击力」的「攻击力」），拆表头时去掉。 */
private val StatRowLabelSuffixes = listOf("攻击力", "反弹增伤", "体力", "倍率")

/** star_detail / star_fusion_detail 里只写形态、不写属性的行标签。 */
private val FormOnlyLabels = setOf(
    "不转", "一转", "二转", "三转", "四转", "终转",
    "初级融合", "深度融合", "灵魂融合",
)

/** 表格里统一的阶梯字号：title4（18sp）封顶，列宽不够时逐级缩字，下限 [minFontSize]。 */
@Composable
internal fun rememberStatAutoSize(
    maxFontSize: TextUnit = MiuixTheme.textStyles.title4.fontSize,
    minFontSize: TextUnit = StatHeaderMinFontSize,
): TextAutoSize {
    return remember(maxFontSize, minFontSize) {
        TextAutoSize.StepBased(minFontSize = minFontSize, maxFontSize = maxFontSize, stepSize = 0.5.sp)
    }
}

/** 技能表头写「冷却时间」时，食神谱的冷却减免才作用在这一列上。 */
private const val CooldownSkillTitle = "冷却时间"

/** 技能表头写「攻击间隔」时，图鉴的攻速加成才作用在这一列上。 */
private const val AttackIntervalSkillTitle = "攻击间隔"

/** 时间 / 间隔类数值后面的单位字：只在展示层补，原始数据与计算都保持纯秒数。 */
private const val SecondsUnitSuffix = "秒"

/**
 * 技能表的这一列是不是以秒计的时间 / 间隔数据。
 *
 * 单行技能看表头（标题写「时间」「间隔」），多行技能看行标签（「减伤时间」「攻击间隔」等）；
 * 「减伤次数」这类计数的列虽然与「减伤时间」同表，但不是时间，不补「秒」。
 */
private fun isTimeSkillColumn(skill: CardSkill, label: String): Boolean {
    if (label.contains("次数")) return false
    return label.contains("时间") || label.contains("间隔") ||
        skill.title.contains("时间") || skill.title.contains("间隔")
}

/**
 * 技能表的数据：各列（[skillColumns]）与手机竖屏的表头高度、统一的格子宽度。
 * 表项与吸顶表头共用同一份，表头高度与列宽只算一次，两边才对得齐。
 */
private class SkillTableData(
    val columns: List<SkillColumn>,
    val headerHeight: Dp,
    val cellWidth: Dp,
)

/**
 * 技能数据表的数据：等级做左侧固定列，右侧按行排开技能数值、产火增幅列与技能点，
 * 与星级表同一套单元格语言；技能点数据完整时，表下方再补一张总计卡。
 *
 * 表头直接用技能名（如「冷却时间」），不另起「技能提升：xxx」一行——
 * 那行会和上面的「技能数据」小标题抢位置。
 *
 * 冷却时间列叠食神谱的减免，攻击间隔列叠图鉴的攻速（按帧折算，[attackInterval]）；
 * 两列各管各的，不会串到对方的数值上。
 *
 * 产能卡的多行技能逐行各占一列：一轮产量行的表头拆成两段——
 * 第一行写产量类型（「一轮产量」），第二行只写形态（「不转 / 二转……」，
 * 大小火苗也放在第二行，写作「不转·大」）。
 * 该行后面再跟一列「增幅产量」（[amplifiedProductionAt]）；火苗单值行不再单独成列。
 *
 * [showServiceDerived] 与星级表同一口径：为 false 时隐藏「增幅产量」这类售后服务派生列，
 * 表头高度与列宽只按剩下的列量并用同一组弹簧缓动。
 *
 * 不支持技能的卡也保留这一节：标题照旧，内容换成一张提示卡（[SkillUnsupportedCard]）。
 */
@Composable
private fun rememberSkillTableData(
    skill: CardSkill,
    showCosts: Boolean,
    cooldownReduction: Double,
    attackSpeeds: List<Double>,
    productionInputs: ProductionInputs,
    showServiceDerived: Boolean,
): SkillTableData {
    val columns = remember(skill, showCosts, cooldownReduction, attackSpeeds, productionInputs) {
        skillColumns(skill, showCosts, cooldownReduction, attackSpeeds, productionInputs)
    }
    // 隐藏派生列时只按剩下的列量宽高，避免收起增幅产量列后还留着两行表头的高度。
    val visibleColumns = if (showServiceDerived) columns else columns.filterNot { it.serviceDerived }
    // 有分两行写的表头（增幅列）时整张表一起加高：各列逐行对齐。
    val targetHeaderHeight = if (visibleColumns.any { it.detail.isNotEmpty() }) {
        StatTableHeaderTwoLineHeight
    } else {
        StatTableHeaderHeight
    }
    // 所有列共用同一个宽度：与星级表一致，整表按最长的那一格定宽，不出现长的长短的短。
    val targetCellWidth = rememberStatCellWidth(
        labels = visibleColumns.flatMap { listOf(it.title, it.detail) }.filter { it.isNotEmpty() },
        values = visibleColumns.flatMap { it.values },
    )
    // 列显隐的同时把表头高度与列宽一起缓动过去，与星级表同一套弹簧。
    val headerHeight = rememberAnimatedStatMetric(targetHeaderHeight, showServiceDerived)
    val cellWidth = rememberAnimatedStatMetric(targetCellWidth, showServiceDerived)
    return remember(columns, headerHeight, cellWidth) {
        SkillTableData(columns = columns, headerHeight = headerHeight, cellWidth = cellWidth)
    }
}

/** 不支持技能的卡：与技能点总计卡同规格的一张单行卡，只写一句说明。 */
@Composable
internal fun SkillUnsupportedCard() {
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
 * 技能表的一列：表头两段与 Lv0~Lv8 的文字。
 *
 * [detail] 是第二行的限定说明（增幅列写它对应的一轮产量行名）；其余列留空。
 *
 * [serviceDerived] 标记这一列是由售后服务派生出来的（「增幅产量」）：
 * 一项售后服务都没开时与原始的一轮产量列数值完全相同，隐藏不显示；
 * 开启任意一项后才带过渡动画展开。
 */
internal class SkillColumn(
    val title: String,
    val detail: String,
    val values: List<String>,
    val amplified: Boolean,
    val serviceDerived: Boolean = false,
) {
    /** PAD 布局一行放下的写法：「增幅产量（不转）」；没有第二段时只写标题。 */
    val oneLineLabel: String get() = if (detail.isEmpty()) title else "$title（$detail）"
}

/** 增幅产量列的表头第一行；第二行写它对应的一轮产量行形态。 */
private const val AmplifiedProductionHeader = "增幅产量"

/** 产能技能行的产量类型词：行名里跟在形态后面的「一轮」。 */
private const val ProductionRoundMark = "一轮"

/** 产能技能行第一行的产量类型标题。 */
private const val ProductionRoundHeader = "一轮产量"

/** 火苗单值行只当数据底稿：产量行已经能反推出单值，表格里不再单独成列。 */
private const val SingleValueRowMark = "单值"

/** 产能技能行拆出来的两段表头：第一行是产量类型，第二行是形态。 */
private class ProductionSkillHeader(val type: String, val form: String)

/** 产能技能的形态前缀；「终转首轮」放在「终转」前面，否则会被抢先匹配。 */
private val SkillFormPrefixes = listOf("终转首轮", "不转", "一转", "二转", "三转", "四转", "终转")

/**
 * 把「不转一轮」「二转一轮(大)」「终转首轮」这类行名拆成 [ProductionSkillHeader]：
 * 第一行统一写「一轮产量」；形态给第二行，大小火苗也并进第二行写成「不转·大」。
 * 行名不是产能格式时返回 null，照旧按原标签单行显示。
 */
private fun productionSkillHeader(label: String): ProductionSkillHeader? {
    val form = SkillFormPrefixes.firstOrNull { label.startsWith(it) } ?: return null
    val rest = label.removePrefix(form)
    if (rest.isNotEmpty() && !rest.startsWith(ProductionRoundMark)) return null
    // 「一轮(大)」的大小火苗并到第二行：「不转(大)」→「不转·大」。
    val size = rest.removePrefix(ProductionRoundMark).removeSurrounding("(", ")").takeIf { it.isNotEmpty() }
    return ProductionSkillHeader(
        type = ProductionRoundHeader,
        form = if (size != null) "$form·$size" else form,
    )
}

/**
 * 技能表的全部列：每行技能数值一列（冷却时间叠减免、攻击间隔叠攻速），
 * 一轮产量行后面紧跟一列增幅后的火苗产量，最后是技能点列。
 *
 * 时间 / 间隔类列（[isTimeSkillColumn]：冷却时间、持续时间、准备时间、各类间隔等）
 * 的数字格末尾补「秒」；增幅产量列、技能点列与「次数」列不补，文案 / 缺数据格保持原样。
 */
internal fun skillColumns(
    skill: CardSkill,
    showCosts: Boolean,
    cooldownReduction: Double,
    attackSpeeds: List<Double>,
    productionInputs: ProductionInputs,
): List<SkillColumn> = buildList {
    // 只有存在产量行（能反推单值）时，火苗单值行才只当数据底稿；
    // 炸炸菇这类技能本身就是「火苗单值」的卡没有产量行，单值行必须照常成列。
    val hasProductionRows = skill.rows.any { it.productionCopies != null }
    skill.rows.forEach { row ->
        if (hasProductionRows && row.label.contains(SingleValueRowMark)) return@forEach
        // 食神谱的「冷却时间减少N秒」只作用在冷却时间这一行上，减到 0 就停住。
        val reduction = if (row.label.contains(CooldownSkillTitle)) cooldownReduction else 0.0
        // 图鉴的「攻速提升X%」只作用在攻击间隔这一行上：它按帧算，与冷却的直接减秒不是一回事。
        // 多列技能（香肠「对空间隔 / 对地间隔」、糖人马「糖人马间隔 / 小糖马间隔」、
        // 激光汪「1阶段 / 2/3阶段」）的列名不一定带「攻击间隔」，再看技能表头：
        // 表头写的是攻击间隔时，每一列都是攻击间隔。
        val isAttackInterval = row.label.contains(AttackIntervalSkillTitle) ||
            skill.title.contains(AttackIntervalSkillTitle)
        val speeds = if (isAttackInterval) attackSpeeds else emptyList()
        // 时间 / 间隔类列：数字格末尾补「秒」，次数列与产量列不补。
        val seconds = isTimeSkillColumn(skill, row.label)
        // 一轮产量行：第一行写产量类型，第二行只写形态。
        val productionHeader = productionSkillHeader(row.label)
        add(
            SkillColumn(
                title = productionHeader?.type ?: row.label,
                detail = productionHeader?.form.orEmpty(),
                values = row.values.map { value ->
                    when {
                        speeds.isNotEmpty() && value is StatValue.Num ->
                            formatStatNumber(attackInterval(value.value, speeds)) +
                                if (seconds) SecondsUnitSuffix else ""
                        reduction > 0.0 && value is StatValue.Num ->
                            formatStatNumber((value.value - reduction).coerceAtLeast(0.0)) +
                                if (seconds) SecondsUnitSuffix else ""
                        else -> statText(value, seconds = seconds)
                    }
                },
                amplified = reduction > 0.0 || speeds.isNotEmpty(),
            ),
        )
        // 一轮产量行后面紧跟增幅列：单值加结晶 / 援护、乘食谱与产能增幅卡倍率（炎焱兔 / 防萤草灯笼二转）后的一轮产量。
        if (row.productionCopies != null) {
            add(
                SkillColumn(
                    title = AmplifiedProductionHeader,
                    detail = productionHeader?.form ?: row.label,
                    values = row.values.indices.map { level ->
                        amplifiedProductionAt(row, level, productionInputs)?.toString()
                            ?: MissingCellText
                    },
                    amplified = productionInputs.hasBoost,
                    serviceDerived = true,
                ),
            )
        }
    }
    // Lv0~Lv7 是「升到下一级」的消耗，最后一行满级没有下一级。
    if (showCosts) {
        add(
            SkillColumn(
                title = SkillCostHeader,
                detail = "",
                values = skill.costs.map { it.toString() } + MissingCellText,
                amplified = false,
            ),
        )
    }
}

/**
 * 技能数值表：Lv0~Lv8 从上到下一行一级，右侧按列排开每一行技能数值、产火增幅列与技能点。
 * 与星级表一致：等级列卡片与右侧第一列数据卡之间留一个 8dp 的格子缝。
 *
 * 等级格里带着这一级升级用的技能书（Lv0 是起始等级、没有书，只写文字）；
 * 技能点格是「从这一级升到下一级」的消耗，Lv8 已经满级，画「—」。
 *
 * 行高跟分解兑换表一致（[SkillRowHeight] = 40dp 图 + 上下 16dp）：
 * 等级列里的技能书不贴卡片上下缘，各列格子逐行齐平。
 *
 * 所有数据列共用同一个宽度（按整表最长内容定宽），与星级表的列宽口径一致，
 * 不出现一列长一列短；冷却时间被减免、攻击间隔被攻速缩短、产火产量被增幅时，
 * 对应列换成 Important 强调色。
 *
 * PAD 布局上整张表转置（见 [TransposedStatTable]）：Lv0~Lv8 横排成列头行，
 * 每一列技能数据各占一行、行首写行名。
 *
 * [title] 是分节标题，与表头行拼成手机竖屏的表头块：表项里直接造在表头行上方，
 * 吸顶时整块由 [PinnedStatHeader] 钉住；[onBlockHeight] 报告实测的表头块高度（像素）。
 * [data] 是已经算好的一整张表：各列（[SkillColumn]）与手机竖屏的表头高度 / 列宽；
 * [scrollState] 与吸顶表头（[SkillTableHeaderRow]）共用，两边横滑同步。
 * [showServiceDerived] 控制售后服务派生列（[SkillColumn.serviceDerived]，即「增幅产量」）的显隐：
 * 手机竖屏横向展开 / 收起列，PAD 布局纵向展开 / 收起对应行，与星级表同一套动画。
 */
@Composable
private fun SkillValueTable(
    skill: CardSkill,
    title: String,
    data: SkillTableData,
    scrollState: ScrollState,
    onBlockHeight: (Int) -> Unit,
    showServiceDerived: Boolean,
) {
    val columns = data.columns
    val normalColors = CardDefaults.defaultColors()
    val amplifiedColors = accentCardColors()
    if (useRowDirectionTable()) {
        // PAD 布局：标题照旧在上，Lv0~Lv8 横排成列头行，每一列技能数据各占一行。
        val rowLabels = columns.map { it.oneLineLabel }
        // 隐藏派生行时行头列宽只按剩下的行量；切换时与行的显隐同一组弹簧缓动。
        val visibleRowLabels = if (showServiceDerived) {
            rowLabels
        } else {
            columns.filterNot { it.serviceDerived }.map { it.oneLineLabel }
        }
        val rowHeaderWidth = rememberAnimatedStatMetric(
            target = rememberStatCellWidth(labels = visibleRowLabels, values = emptyList()),
            reveal = showServiceDerived,
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            StatSectionTitle(title)
            TransposedStatTable(
                rowLabels = rowLabels,
                cornerTitle = SkillLevelHeader,
                rowHeaderWidth = rowHeaderWidth,
                columnWidth = SkillLevelWidth,
                headerHeight = SkillRowHeight,
                rowHeight = StatTableRowHeight,
                columnCount = CardSkill.LevelCount,
                rowVisible = { row -> !columns[row].serviceDerived || showServiceDerived },
                headerCell = { level ->
                    StatLabelCell(modifier = Modifier.fillMaxWidth(), height = SkillRowHeight) {
                        SkillLevelCell(level = level, image = skillBookImageOf(skill, level))
                    }
                },
                dataCell = { row, level ->
                    StatValueCell(
                        text = columns[row].values[level],
                        modifier = Modifier.fillMaxWidth(),
                        // 冷却减免 / 攻速 / 产火增幅列按开关算过，用强调色；技能点列始终普通色。
                        colors = if (columns[row].amplified) amplifiedColors else normalColors,
                    )
                },
            )
        }
        return
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        // 表头块（分节标题 + 表头行）一并量高，吸顶时由 PinnedStatHeader 整块钉住。
        StatPinnedBlock(
            title = title,
            modifier = Modifier.onSizeChanged { onBlockHeight(it.height) },
        ) {
            SkillTableHeaderRow(data, scrollState, showServiceDerived)
        }
        // 表头与第一行之间的缝隙：与原来表头、数据行同列时的 spacedBy 一致。
        Spacer(modifier = Modifier.height(StatCellGap))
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
                    repeat(CardSkill.LevelCount) { level ->
                        StatLabelCell(modifier = Modifier.fillMaxWidth(), height = SkillRowHeight) {
                            SkillLevelCell(level = level, image = skillBookImageOf(skill, level))
                        }
                    }
                }
                StatHorizontalScroll(
                    scrollState = scrollState,
                    modifier = Modifier.width(dataWidth),
                    // 与星级表一致：列间距挪进每一项内部，派生列收起时缝隙跟着一起收成 0。
                    itemSpacing = 0.dp,
                    trailingPadding = StatsSidePadding - StatCellGap,
                ) {
                    columns.forEach { column ->
                        AnimatedVisibility(
                            visible = !column.serviceDerived || showServiceDerived,
                            enter = StatColumnRevealEnter,
                            exit = StatColumnRevealExit,
                        ) {
                            Box(modifier = Modifier.padding(end = StatCellGap)) {
                                Column(
                                    modifier = Modifier.width(data.cellWidth),
                                    verticalArrangement = Arrangement.spacedBy(StatCellGap),
                                ) {
                                    column.values.forEach { text ->
                                        StatValueCell(
                                            text = text,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = if (column.amplified) amplifiedColors else normalColors,
                                            height = SkillRowHeight,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * 手机竖屏技能表的表头行：吸顶时由 [PinnedStatHeader] 盖在列表上方重画。
 * 左列「技能等级」固定，右侧各列表头与表体共用同一个横向滚动位置（[scrollState]）。
 * 派生列的显隐动画与表体同一套（[showServiceDerived] 与表体同一份状态）。
 */
@Composable
private fun SkillTableHeaderRow(
    data: SkillTableData,
    scrollState: ScrollState,
    showServiceDerived: Boolean,
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding),
    ) {
        val dataWidth = maxWidth - SkillLevelWidth - StatCellGap
        Row(horizontalArrangement = Arrangement.spacedBy(StatCellGap)) {
            StatHeaderText(
                text = SkillLevelHeader,
                modifier = Modifier.width(SkillLevelWidth),
                height = data.headerHeight,
            )
            StatHorizontalScroll(
                scrollState = scrollState,
                modifier = Modifier.width(dataWidth),
                itemSpacing = 0.dp,
                trailingPadding = StatsSidePadding - StatCellGap,
            ) {
                data.columns.forEach { column ->
                    AnimatedVisibility(
                        visible = !column.serviceDerived || showServiceDerived,
                        enter = StatColumnRevealEnter,
                        exit = StatColumnRevealExit,
                    ) {
                        Box(modifier = Modifier.padding(end = StatCellGap)) {
                            StatHeaderText(
                                text = column.title,
                                modifier = Modifier.width(data.cellWidth),
                                height = data.headerHeight,
                                detail = column.detail,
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
internal fun SkillLevelCell(level: Int, image: String?) {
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
internal fun skillBookImageOf(skill: CardSkill, level: Int): String? {
    if (level <= 0) return null
    val group = SkillCostGroups.indexOfFirst { (level - 1) in it }
    return if (group >= 0) skill.costImages.getOrNull(group) else null
}

/** 没有数据的格子统一画这一横。 */
internal const val MissingCellText = "—"

/** 表头只画有数据的等级列（取所有列的并集）；整块都没数据时退回全部等级。 */
internal fun visibleLevels(blocks: List<StatBlock>, levelCount: Int): List<Int> {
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
 * [healthScale] 是体力行专用的倍率（食神谱「体力提升40%」→ 1.4），其余行传入 1.0；
 * [healthBonus] 是品阶选出来的固定体力附加（葡萄味软糖的深度融合 / 灵魂融合），
 * 先加上它、再乘体力倍率并向下取整——附加的那部分体力同样吃食神谱的加成；
 * [attackScale] 是叠加增幅滑杆的攻击力系数（元气牛 1.0~2.0）；
 * 自身叠加走开关的卡（雪球兔）的倍率不进星级表，补在增幅攻击力列上（见 [attackSeries]）。
 * [attackBonus] 是标了 fusionAttack 的攻击力行（脆心死神大炮的「物理伤害」行）
 * 按攻击力公式算好的最终值，直接加在格子末尾。
 * [seconds] 为 true 时数字格末尾补「秒」（时间 / 间隔类数据）；文案格与「—」不补。
 */
private fun statText(
    value: StatValue,
    amplifyBonus: Double = 0.0,
    copies: Int = 1,
    cap: Double? = null,
    healthScale: Double = 1.0,
    healthBonus: Double = 0.0,
    attackScale: Double = 1.0,
    attackBonus: Double = 0.0,
    seconds: Boolean = false,
): String = when (value) {
    is StatValue.Num -> {
        val scaledHealth = (amplified(value.value, amplifyBonus * copies, cap) + healthBonus) * healthScale
        // 体力倍率（食神谱「体力提升20%」）乘完的结果向下取整，与基础资料体力卡同一口径。
        val flooredHealth = if (healthScale == 1.0) scaledHealth else floor(scaledHealth + 1e-9)
        formatStatNumber(flooredHealth * attackScale + attackBonus) +
            if (seconds) SecondsUnitSuffix else ""
    }
    is StatValue.Text -> value.text
    StatValue.Missing -> "—"
}

/**
 * 分解兑换表的数据：物品列展示名（[labels]）与手机竖屏的列宽。
 * 表项与吸顶表头共用同一份，列宽只测一次，两边逐列对得齐。
 */
private class DecomposeTableData(
    val labels: List<String>,
    val itemWidth: Dp,
    val valueWidth: Dp,
)

/**
 * 分解兑换表的数据：展示名、物品列与数值列的宽度。
 *
 * 展示名由卡种模板（goldenDecompose / constellationDecompose / zodiacDecompose）
 * 按行拼好：本体行取形态阶段，其余取卡种固定模板。
 */
@Composable
private fun rememberDecomposeTableData(decompose: CardDecompose): DecomposeTableData {
    val labels = remember(decompose) { decompose.labels }
    val values = remember(decompose) {
        decompose.entries.flatMap { entry ->
            listOf(decomposeText(entry.decompose), decomposeText(entry.exchange))
        }
    }
    val valueWidth = rememberStatCellWidth(labels = DecomposeHeaders, values = values)
    val itemWidth = rememberDecomposeItemWidth(labels)
    return remember(labels, itemWidth, valueWidth) {
        DecomposeTableData(labels = labels, itemWidth = itemWidth, valueWidth = valueWidth)
    }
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
 * 分解、兑换都是 0 的行也照列：数据里有的物品全部排出来、不按数值显隐，
 * 两条路都走不通的物品在格子里画 🚫。
 *
 * PAD 布局上整张表转置（见 [TransposedStatTable]）：物品横排成列头行，
 * 分解 / 兑换各占一行、行首写行名。
 *
 * [title] 是分节标题，与表头行拼成手机竖屏的表头块：表项里直接造在表头行上方，
 * 吸顶时整块由 [PinnedStatHeader] 钉住；[onBlockHeight] 报告实测的表头块高度（像素）。
 * [data] 是已经算好的展示名与手机竖屏的列宽；[scrollState] 与吸顶表头
 * （[DecomposeTableHeaderRow]）共用，两边横滑同步。
 */
@Composable
private fun DecomposeTable(
    card: DefenseCard,
    title: String,
    data: DecomposeTableData,
    scrollState: ScrollState,
    onBlockHeight: (Int) -> Unit,
) {
    val decompose = card.decompose ?: return
    val labels = data.labels
    val itemWidth = data.itemWidth
    val valueWidth = data.valueWidth
    val normalColors = CardDefaults.defaultColors()
    if (useRowDirectionTable()) {
        // PAD 布局：标题照旧在上，物品横排成列头行，分解 / 兑换各占一行。
        val rows = listOf(
            decompose.entries.map { decomposeText(it.decompose) },
            decompose.entries.map { decomposeText(it.exchange) },
        )
        Column(modifier = Modifier.fillMaxWidth()) {
            StatSectionTitle(title)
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
        }
        return
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        // 表头块（分节标题 + 表头行）一并量高，吸顶时由 PinnedStatHeader 整块钉住。
        StatPinnedBlock(
            title = title,
            modifier = Modifier.onSizeChanged { onBlockHeight(it.height) },
        ) {
            DecomposeTableHeaderRow(data, scrollState)
        }
        // 表头与第一行之间的缝隙：与原来表头、数据行同列时的 spacedBy 一致。
        Spacer(modifier = Modifier.height(StatCellGap))
        StatHorizontalScroll(
            scrollState = scrollState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = StatsSidePadding)
                .padding(bottom = 16.dp),
        ) {
            Column(
                modifier = Modifier.width(itemWidth),
                verticalArrangement = Arrangement.spacedBy(StatCellGap),
            ) {
                decompose.entries.forEachIndexed { index, entry ->
                    DecomposeItemCell(
                        entry = entry,
                        name = labels[index],
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            DecomposeValueColumn(decompose.entries.map { decomposeText(it.decompose) }, valueWidth, normalColors)
            DecomposeValueColumn(decompose.entries.map { decomposeText(it.exchange) }, valueWidth, normalColors)
        }
    }
}

/**
 * 手机竖屏分解兑换表的表头行：吸顶时由 [PinnedStatHeader] 盖在列表上方重画。
 * 三列表头与表体共用同一个横向滚动位置（[scrollState]），整表一起横滑。
 */
@Composable
private fun DecomposeTableHeaderRow(data: DecomposeTableData, scrollState: ScrollState) {
    StatHorizontalScroll(
        scrollState = scrollState,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = StatsSidePadding),
    ) {
        StatHeaderText(
            text = "物品类型",
            modifier = Modifier.width(data.itemWidth),
            height = StatTableHeaderHeight,
        )
        DecomposeHeaders.forEach { header ->
            StatHeaderText(
                text = header,
                modifier = Modifier.width(data.valueWidth),
                height = StatTableHeaderHeight,
            )
        }
    }
}

/**
 * 分解兑换表的一格物品卡：物品图 + 展示名，行高与右侧数值卡一致。
 *
 * 手机端排版在左列、内容左对齐；PAD 端整表转置后，它变成顶行列头的一格，
 * 内容居中放置（[centerContent]）。
 */
@Composable
internal fun DecomposeItemCell(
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
                // 道具名与左侧表头同一档字号（title4 + Medium），窄格再逐级缩字。
                fontSize = MiuixTheme.textStyles.title4.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                autoSize = rememberStatAutoSize(),
            )
        }
    }
}

/** 分解 / 兑换的一列：逐行数值格；格子高度与左列物品卡一致（表头在 [DecomposeTableHeaderRow] 里）。 */
@Composable
internal fun DecomposeValueColumn(
    values: List<String>,
    width: Dp,
    colors: CardColors,
) {
    Column(
        modifier = Modifier.width(width),
        verticalArrangement = Arrangement.spacedBy(StatCellGap),
    ) {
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
    val fontSize = MiuixTheme.textStyles.title4.fontSize
    return remember(labels, density, fontSize) {
        // 名称与左侧表头同一档字号，按更宽的 Medium 量宽。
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

/** 分解兑换的两列表头。 */
internal val DecomposeHeaders = listOf("分解", "兑换")

/** 分解 / 兑换的数量：0 表示这条路走不通，画禁止图标而不是 0。 */
internal fun decomposeText(value: Int): String = if (value == 0) "🚫" else value.toString()

/** 技能点的分段：Lv0→3、Lv3→5、Lv5→7、Lv7→8 各一段。 */
private val SkillCostGroups = listOf(0..2, 3..4, 5..6, 7..7)

/**
 * 技能点总计卡：左侧「技能点」，summary 按四段小计写「1000 + 1500 + 2000 + 8000」，
 * 右侧写升满一共要多少。逐级消耗已经作为技能表的最后一列列出，这里只汇总；
 * 四段各对应一本技能书。
 *
 * PAD 布局下右侧空间宽裕，把求和式子从 summary 移到右侧、与最终结果写成一行，
 * 整行用与标题同一套的 title 样式（「1000 + 1500 + 2000 + 8000 = 26500」）；
 * 手机竖屏仍是上下两行、式子在用 summary 样式。
 *
 * 与表格里的格子一样带 Sink 按压反馈：整张卡按下时会轻缩一下。
 */
@Composable
internal fun SkillCostCard(skill: CardSkill, rowDirection: Boolean = useRowDirectionTable()) {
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