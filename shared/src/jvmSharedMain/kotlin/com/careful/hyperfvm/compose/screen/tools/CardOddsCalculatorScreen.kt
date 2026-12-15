package com.careful.hyperfvm.compose.screen.tools

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.component.image.RemoteItemImage
import com.careful.hyperfvm.compose.data.cardOdds.CardOddsData
import com.careful.hyperfvm.compose.platform.KeyValueStore
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppCardSummaryAlpha
import com.careful.hyperfvm.compose.ui.AppDropdownPreference
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.isTabletLandscape
import com.careful.hyperfvm.compose.ui.isTabletLayout
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.basic.Check
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.glass.ListView as GlassListView
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import java.math.BigDecimal
import java.math.RoundingMode

/** 各组选中值持久化用的文件名，对应 Java 版 activity 私有的 SharedPreferences。 */
private const val CardOddsPrefsName = "card_odds_calculator"

// 各组选中状态的保存键，键名与 Java 版完全一致
private const val KeyMain = "state_selected_main_card"
private const val KeySub1 = "state_selected_sub_1"
private const val KeySub1Category = "state_selected_sub_1_category"
private const val KeySub2 = "state_selected_sub_2"
private const val KeySub2Category = "state_selected_sub_2_category"
private const val KeySub3 = "state_selected_sub_3"
private const val KeySub3Category = "state_selected_sub_3_category"
private const val KeyClover = "state_selected_four_leaf_clover"
private const val KeyVip = "state_selected_vip"
private const val KeyConsortia = "state_selected_consortia"
private const val KeyPreset = "state_selected_preset"

/** 图标组菜单的首项：逻辑值 -1，展示位上显示占位图。 */
private const val NotSelect = "不选"

/** 公会合成屋未选中时展示位上的文字。 */
private const val NoneText = "无"

/** 副卡类型菜单顺序（好卡/中卡/差卡），对应逻辑值 2/1/0。 */
private val CategoryLabels = listOf("好卡", "中卡", "差卡")

private const val CategoryTips =
    "副卡类型分为好卡、中卡、差卡3种，相同星级下的成功率：好卡>中卡>差卡。您可以在防御卡全能数据库中查询卡片的副卡类型。"

private const val GuaranteeTips =
    "启用保险金进行强化时会激活保底机制，当强化失败的累积概率（等号右边的值）超过120%后，下一次强化（无论是否启用保险金）必成。\n利用保底机制，您可以在强化高星级卡片时节省一次保险金费用。"

/**
 * 数值展示的缩字策略：Java 版每次 setText 后按可用宽度等比缩小字号让文案单行放下，
 * 这里交给 miuix Text 的 StepBased 自动适配（10sp 下限，20sp 原始字号）。
 */
private val ValueAutoSize = TextAutoSize.StepBased(
    minFontSize = 10.sp,
    maxFontSize = 20.sp,
    stepSize = 0.5.sp,
)

/**
 * 结果区显隐的弹簧规格：直接用 miuix 的 [folmeSpring]（MIUI 弹簧），
 * 参数取 miuix 组件内部的常用组合——展开 1.0/0.35、收起 0.95/0.2。
 */
private val ResultRevealAlpha = folmeSpring<Float>(damping = 1.0f, response = 0.35f)
private val ResultRevealSize = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)
private val ResultHideAlpha = folmeSpring<Float>(damping = 0.95f, response = 0.2f)
private val ResultHideSize = folmeSpring<IntSize>(damping = 0.95f, response = 0.2f)

/**
 * 计算器的 10 组选中值 + 生效预设下标。
 *
 * 逻辑值语义与 Java 版 `DropdownGroup` 一致：图标组 -1=不选，副卡类型 0=差卡 / 1=中卡 / 2=好卡。
 * 状态直接挂在类上（mutableIntStateOf），任意一组变化都会驱动读取它的界面重组，
 * 不再需要 Java 版那样手动调用 recalculate。
 */
@Stable
private class CardOddsSelection(
    main: Int = -1,
    sub1: Int = -1,
    sub1Category: Int = 2,
    sub2: Int = -1,
    sub2Category: Int = 2,
    sub3: Int = -1,
    sub3Category: Int = 2,
    clover: Int = -1,
    vip: Int = -1,
    consortia: Int = -1,
    appliedPreset: Int = -1,
) {
    var main: Int by mutableIntStateOf(main)
        private set
    var sub1: Int by mutableIntStateOf(sub1)
        private set
    var sub1Category: Int by mutableIntStateOf(sub1Category)
        private set
    var sub2: Int by mutableIntStateOf(sub2)
        private set
    var sub2Category: Int by mutableIntStateOf(sub2Category)
        private set
    var sub3: Int by mutableIntStateOf(sub3)
        private set
    var sub3Category: Int by mutableIntStateOf(sub3Category)
        private set
    var clover: Int by mutableIntStateOf(clover)
        private set
    var vip: Int by mutableIntStateOf(vip)
        private set
    var consortia: Int by mutableIntStateOf(consortia)
        private set

    /** 当前生效的预设下标，-1 表示没有命中任何预设。 */
    var appliedPreset: Int by mutableIntStateOf(appliedPreset)
        private set

    fun selectMain(value: Int) = markCustom { main = value }

    fun selectSub1(value: Int) = markCustom { sub1 = value }

    fun selectSub1Category(value: Int) = markCustom { sub1Category = value }

    fun selectSub2(value: Int) = markCustom { sub2 = value }

    fun selectSub2Category(value: Int) = markCustom { sub2Category = value }

    fun selectSub3(value: Int) = markCustom { sub3 = value }

    fun selectSub3Category(value: Int) = markCustom { sub3Category = value }

    fun selectClover(value: Int) = markCustom { clover = value }

    fun selectVip(value: Int) = markCustom { vip = value }

    fun selectConsortia(value: Int) = markCustom { consortia = value }

    /** 手动改动任意一组后组合已偏离预设，清除预设命中标记（与 Java 版 selectByMenuIndex 一致）。 */
    private fun markCustom(block: () -> Unit) {
        block()
        appliedPreset = -1
    }

    /**
     * 套用预设：只写 8 个预设字段，VIP 与公会合成屋保持现状；
     * 类型字段越界时回退「好卡」（对应 Java 版 setLogic 的默认值兜底）。
     */
    fun applyPreset(index: Int) {
        val preset = CardOddsData.Presets.getOrNull(index) ?: return
        main = preset.main
        sub1 = preset.sub1
        sub1Category = sanitizeCategory(preset.sub1Category)
        sub2 = preset.sub2
        sub2Category = sanitizeCategory(preset.sub2Category)
        sub3 = preset.sub3
        sub3Category = sanitizeCategory(preset.sub3Category)
        clover = preset.clover
        appliedPreset = index
    }

    companion object {
        /** 界面重建（深浅色切换、旋转等）后恢复全部选中值与预设标记。 */
        val Saver = listSaver<CardOddsSelection, Int>(
            save = {
                listOf(
                    it.main, it.sub1, it.sub1Category, it.sub2, it.sub2Category,
                    it.sub3, it.sub3Category, it.clover, it.vip, it.consortia, it.appliedPreset,
                )
            },
            restore = {
                CardOddsSelection(
                    main = it[0],
                    sub1 = it[1],
                    sub1Category = it[2],
                    sub2 = it[3],
                    sub2Category = it[4],
                    sub3 = it[5],
                    sub3Category = it[6],
                    clover = it[7],
                    vip = it[8],
                    consortia = it[9],
                    appliedPreset = it[10],
                )
            },
        )
    }
}

/** 一次计算的完整结果：三段百分比（不含 %）、保底文案与按主卡等级取的消耗。 */
private data class CardOddsResult(
    val percentA: String,
    val percentB: String,
    val percentC: String,
    val guarantee: String,
    val coin: Int,
    val insurance: Int,
)

/**
 * 强卡成功率计算器：复刻 Java 版 `CardOddsCalculatorActivity`。
 *
 * 与 Java 版相比有两处不同：10 组选中值是 Compose 状态，任意一组变化都会自动重算，
 * 不再手动调用 recalculate；预设组合与各组选择器都改用 miuix 的 BottomSheet 承载，
 * 选择器弹层每行展示该选项带来的消耗或成功率变化。
 */
@Composable
fun CardOddsCalculatorScreen(onBack: () -> Unit) {
    val selection = rememberCardOddsSelection()
    // 直接读状态派生结果：任意一组选中值变化都会在这里重组并重新计算
    val values = selection.values()
    val result = computeCardOdds(values)
    var showPresets by rememberSaveable { mutableStateOf(false) }
    // 选择弹层挂在页面层：它是 LazyColumn 之外的浮层，不跟着列表项回收
    var selectorKind by remember { mutableStateOf<SelectorSheetKind?>(null) }
    var selectorVisible by remember { mutableStateOf(false) }

    ScreenScaffold(
        title = "强卡成功率计算器",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        actions = {
            AppTopBarIconButton(onClick = { showPresets = true }) {
                AppTopBarIcon(
                    base = MiuixIcons.ListView,
                    glass = MiuixIcons.Glass.GlassListView,
                    contentDescription = "预设组合",
                )
            }
        },
    ) { padding ->
        // 弹层文案按「是否平板」区分（竖屏平板横向也够宽）；双列布局只在平板横屏出现
        val tablet = isTabletLayout()
        val twoPane = isTabletLandscape()
        val openSelector: (SelectorSheetKind) -> Unit = { kind ->
            selectorKind = kind
            selectorVisible = true
        }
        val contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 12.dp,
            bottom = padding.calculateBottomPadding() + 12.dp,
        )
        if (twoPane) {
            // 双列各自独立滚动：左右列各一个 LazyColumn，互不影响对方的滚动位置
            Row(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentPadding = contentPadding,
                ) {
                    selectionAndResultItems(selection, result, openSelector)
                }
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentPadding = contentPadding,
                ) {
                    categoryAndGuaranteeItems(selection)
                }
            }
        } else {
            LazyColumn(
                // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，滚动与顶栏折叠才会响应。
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
            ) {
                selectionAndResultItems(selection, result, openSelector)
                categoryAndGuaranteeItems(selection)
            }
        }

        PresetSheet(
            show = showPresets,
            onDismissRequest = { showPresets = false },
            onSelect = { index ->
                selection.applyPreset(index)
                showPresets = false
            },
        )

        val kind = selectorKind
        if (kind != null) {
            val spec = selectorSheetSpec(kind, values, selection, tablet)
            SelectorSheet(
                show = selectorVisible,
                spec = spec,
                onDismissRequest = { selectorVisible = false },
                onDismissFinished = { if (!selectorVisible) selectorKind = null },
                // 选中后不自动收起：用户往往要连改几项，自行下拉或点外部关闭
                onSelect = { logic -> spec.onSelect(logic) },
            )
        }
    }
}

/** 单列整页与横屏左列共用的 item：选择面板 + 计算结果。 */
private fun LazyListScope.selectionAndResultItems(
    selection: CardOddsSelection,
    result: CardOddsResult,
    onOpenSelector: (SelectorSheetKind) -> Unit,
) {
    item(key = "selectors") {
        SelectorSection(selection = selection, onOpenSelector = onOpenSelector)
    }
    item(key = "result") {
        // 主卡未选时没有可算的量：标题、结果卡与两张消耗卡一起收起，高度与透明度同步过渡
        AnimatedVisibility(
            visible = selection.main >= 0,
            enter = expandVertically(animationSpec = ResultRevealSize) +
                fadeIn(animationSpec = ResultRevealAlpha),
            exit = shrinkVertically(animationSpec = ResultHideSize) +
                fadeOut(animationSpec = ResultHideAlpha),
        ) {
            Column {
                SmallTitle("计算结果")
                ResultCard(result)
                CostRow(result)
            }
        }
    }
}

/** 单列整页与横屏右列共用的 item：副卡类型与保底说明。 */
private fun LazyListScope.categoryAndGuaranteeItems(selection: CardOddsSelection) {
    item(key = "categoryTitle") { SmallTitle("副卡类型") }
    item(key = "categoryTips") { TipsCard(CategoryTips) }
    item(key = "categoryCard") { CategoryCard(selection) }
    item(key = "guaranteeTitle") { SmallTitle("保底说明") }
    item(key = "guaranteeTips") { TipsCard(GuaranteeTips) }
}

/** 读取上次的选中值（越界记录回退默认值），并把每次变化写回键值存储。 */
@Composable
private fun rememberCardOddsSelection(): CardOddsSelection {
    val env = LocalAppEnv.current
    val prefs = remember(env) { env.prefs(CardOddsPrefsName) }
    val selection = rememberSaveable(saver = CardOddsSelection.Saver) {
        CardOddsSelection(
            main = prefs.readRange(KeyMain, -1, -1, 15),
            sub1 = prefs.readRange(KeySub1, -1, -1, 16),
            sub1Category = prefs.readRange(KeySub1Category, 2, 0, 2),
            sub2 = prefs.readRange(KeySub2, -1, -1, 16),
            sub2Category = prefs.readRange(KeySub2Category, 2, 0, 2),
            sub3 = prefs.readRange(KeySub3, -1, -1, 16),
            sub3Category = prefs.readRange(KeySub3Category, 2, 0, 2),
            clover = prefs.readRange(KeyClover, -1, -1, CardOddsData.FourLeafClover.lastIndex),
            vip = prefs.readRange(KeyVip, -1, -1, CardOddsData.Vip.lastIndex),
            consortia = prefs.readRange(KeyConsortia, -1, -1, CardOddsData.Consortia.lastIndex),
            appliedPreset = prefs.readRange(KeyPreset, -1, -1, CardOddsData.Presets.lastIndex),
        )
    }
    // 记住最近一次落盘的值：首次进入读到的状态还没变过，不必在转场帧里把
    // 11 个键和整个配置文件重写一遍；真正改动了选项之后才写盘。
    val persisted = remember {
        intArrayOf(
            selection.main, selection.sub1, selection.sub1Category,
            selection.sub2, selection.sub2Category, selection.sub3, selection.sub3Category,
            selection.clover, selection.vip, selection.consortia, selection.appliedPreset,
        )
    }
    LaunchedEffect(
        selection.main, selection.sub1, selection.sub1Category,
        selection.sub2, selection.sub2Category, selection.sub3, selection.sub3Category,
        selection.clover, selection.vip, selection.consortia, selection.appliedPreset,
    ) {
        val current = intArrayOf(
            selection.main, selection.sub1, selection.sub1Category,
            selection.sub2, selection.sub2Category, selection.sub3, selection.sub3Category,
            selection.clover, selection.vip, selection.consortia, selection.appliedPreset,
        )
        if (current.contentEquals(persisted)) return@LaunchedEffect
        prefs.putInt(KeyMain, selection.main)
        prefs.putInt(KeySub1, selection.sub1)
        prefs.putInt(KeySub1Category, selection.sub1Category)
        prefs.putInt(KeySub2, selection.sub2)
        prefs.putInt(KeySub2Category, selection.sub2Category)
        prefs.putInt(KeySub3, selection.sub3)
        prefs.putInt(KeySub3Category, selection.sub3Category)
        prefs.putInt(KeyClover, selection.clover)
        prefs.putInt(KeyVip, selection.vip)
        prefs.putInt(KeyConsortia, selection.consortia)
        prefs.putInt(KeyPreset, selection.appliedPreset)
        prefs.commit()
        current.copyInto(persisted)
    }
    return selection
}

/** 从持久化读取一个逻辑值，记录缺失或越界时回退 [default]。 */
private fun KeyValueStore.readRange(
    key: String,
    default: Int,
    min: Int,
    max: Int,
): Int = getInt(key, default).takeIf { it in min..max } ?: default

/** 三个选中区的排列：副卡1 单独居中，副卡2/主卡/副卡3 一行，四叶草/公会/VIP 三等分。 */
@Composable
private fun SelectorSection(
    selection: CardOddsSelection,
    onOpenSelector: (SelectorSheetKind) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        IconSelector(
            title = "副卡1",
            imageId = starDrawable(selection.sub1),
            onClick = { onOpenSelector(SelectorSheetKind.Sub1) },
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconSelector(
                title = "副卡2",
                imageId = starDrawable(selection.sub2),
                onClick = { onOpenSelector(SelectorSheetKind.Sub2) },
            )
            Spacer(modifier = Modifier.width(20.dp))
            IconSelector(
                title = "主卡",
                imageId = starDrawable(selection.main),
                onClick = { onOpenSelector(SelectorSheetKind.Main) },
            )
            Spacer(modifier = Modifier.width(20.dp))
            IconSelector(
                title = "副卡3",
                imageId = starDrawable(selection.sub3),
                onClick = { onOpenSelector(SelectorSheetKind.Sub3) },
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            // 三列宽度各不相同，等分会让窄列被 Box 的默认左上对齐推向左侧；
            // 交给 SpaceEvenly 均匀分布，视觉上就是居中且间距一致。
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            IconSelector(
                title = "四叶草",
                imageId = cloverDrawable(selection.clover),
                onClick = { onOpenSelector(SelectorSheetKind.Clover) },
            )
            ConsortiaSelector(
                selection = selection,
                onClick = { onOpenSelector(SelectorSheetKind.Consortia) },
            )
            IconSelector(
                title = "VIP等级",
                imageId = vipDrawable(selection.vip),
                onClick = { onOpenSelector(SelectorSheetKind.Vip) },
            )
        }
    }
}

/**
 * 图标展示位 + 标题：整列是选择弹层的点击区，对应 Java 版的“标题+图片”整列。
 *
 * 点击本身不带视觉反馈（Java 版也没有），所以不用 IconButton 包裹：
 * 它的 indication 会出按压效果、圆角还会裁掉 55dp 展示图的四角，
 * 这里只保留无 indication 的 clickable。
 */
@Composable
private fun IconSelector(
    title: String,
    imageId: String,
    onClick: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            fontSize = MiuixTheme.textStyles.subtitle.fontSize,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(10.dp))
        RemoteItemImage(
            id = imageId,
            modifier = Modifier.size(55.dp),
            contentScale = ContentScale.Fit,
        )
    }
}

/** 公会合成屋展示位：没有对应图片，用 45sp 粗体数字（未选中显示“无”）撑起 55dp 占位。 */
@Composable
private fun ConsortiaSelector(selection: CardOddsSelection, onClick: () -> Unit) {
    val interactionSource = remember { MutableInteractionSource() }
    Column(
        modifier = Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            role = Role.Button,
            onClick = onClick,
        ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = "公会合成屋",
            fontSize = MiuixTheme.textStyles.subtitle.fontSize,
            fontWeight = FontWeight.Bold,
        )
        Spacer(modifier = Modifier.height(10.dp))
        Box(modifier = Modifier.size(55.dp), contentAlignment = Alignment.Center) {
            Text(
                text = if (selection.consortia >= 0) "${selection.consortia + 1}" else NoneText,
                fontSize = 45.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                autoSize = TextAutoSize.StepBased(
                    minFontSize = 20.sp,
                    maxFontSize = 45.sp,
                    stepSize = 1.sp,
                ),
                maxLines = 1,
            )
        }
    }
}

/** 选择弹层对应的选择器；同时用于把弹层状态提升到页面层。 */
private enum class SelectorSheetKind { Main, Sub1, Sub2, Sub3, Clover, Consortia, Vip }

/** 一个选项行：左侧图片（公会合成屋没有图，只有文字），中间标题/说明；logic = -1 表示「不选」。 */
private data class SelectorOption(
    val logic: Int,
    val imageId: String? = null,
    val title: String? = null,
    val summary: String? = null,
)

/** 一次弹层要展示的全部内容。 */
private class SelectorSheetSpec(
    val title: String,
    val options: List<SelectorOption>,
    val selectedLogic: Int,
    val onSelect: (Int) -> Unit,
)

/** 主卡最高 15 星（0~15），副卡最高 16 星（0~16）。 */
private const val MainCardMaxStar = 15
private const val SubCardMaxStar = 16

/** 弹层内容高度：整张弹层约占屏幕高度一半（扣掉手柄、标题与底部内边距），背面的组合面板始终可见。 */
private val SheetChromeHeight = 88.dp

/** 半屏高度：按窗口高度的一半再扣掉弹层自带的标题区，选择器与预设组合共用。 */
@Composable
private fun rememberHalfSheetHeight(): Dp {
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    return with(density) {
        (windowSize.height.toDp() / 2 - SheetChromeHeight).coerceAtLeast(240.dp)
    }
}

/** 按选择器类型生成弹层内容：标题、每行选项与当前选中值；[tablet] 决定选项文字的手机/PAD 拼法。 */
private fun selectorSheetSpec(
    kind: SelectorSheetKind,
    values: CardOddsValues,
    selection: CardOddsSelection,
    tablet: Boolean,
): SelectorSheetSpec = when (kind) {
    SelectorSheetKind.Main -> SelectorSheetSpec(
        title = "选择主卡星级",
        options = mainCardOptions(),
        selectedLogic = selection.main,
        onSelect = selection::selectMain,
    )
    SelectorSheetKind.Sub1 -> SelectorSheetSpec(
        title = "选择副卡1星级",
        options = subCardOptions(values, slot = 1, tablet = tablet),
        selectedLogic = selection.sub1,
        onSelect = selection::selectSub1,
    )
    SelectorSheetKind.Sub2 -> SelectorSheetSpec(
        title = "选择副卡2星级",
        options = subCardOptions(values, slot = 2, tablet = tablet),
        selectedLogic = selection.sub2,
        onSelect = selection::selectSub2,
    )
    SelectorSheetKind.Sub3 -> SelectorSheetSpec(
        title = "选择副卡3星级",
        options = subCardOptions(values, slot = 3, tablet = tablet),
        selectedLogic = selection.sub3,
        onSelect = selection::selectSub3,
    )
    SelectorSheetKind.Clover -> SelectorSheetSpec(
        title = "选择四叶草",
        options = cloverOptions(values),
        selectedLogic = selection.clover,
        onSelect = selection::selectClover,
    )
    SelectorSheetKind.Consortia -> SelectorSheetSpec(
        title = "选择公会合成屋等级",
        options = consortiaOptions(values),
        selectedLogic = selection.consortia,
        onSelect = selection::selectConsortia,
    )
    SelectorSheetKind.Vip -> SelectorSheetSpec(
        title = "选择VIP等级",
        options = vipOptions(values),
        selectedLogic = selection.vip,
        onSelect = selection::selectVip,
    )
}

/**
 * 主卡选项：星级图 + 按该星级强化所需的金币与保险金。
 *
 * 手机与 PAD 都并成「金币 · 保险金」一行；保险金上万的数值按「X.YW」简写（75000 → 7.5W），
 * 手机上一行才放得下。
 */
private fun mainCardOptions(): List<SelectorOption> =
    List(MainCardMaxStar + 2) { index ->
        val logic = index - 1
        val coin = CardOddsData.Coin.getOrNull(logic)
        val insurance = CardOddsData.Insurance.getOrNull(logic)
        SelectorOption(
            logic = logic,
            imageId = starDrawable(logic),
            title = when {
                logic < 0 -> NotSelect
                coin == null || insurance == null -> null
                else -> "金币 $coin · 保险金 ${compactInsurance(insurance)}"
            },
        )
    }

/**
 * 副卡选项：星级图 + 换上本张卡后的成功率。
 *
 * 手机只列加数（基础成功率 + 加成），求和结果留给结果区；
 * PAD 直接显示完整等式。两端都走 title 样式，不再用 summary 小字。
 */
private fun subCardOptions(values: CardOddsValues, slot: Int, tablet: Boolean): List<SelectorOption> =
    List(SubCardMaxStar + 2) { index ->
        val logic = index - 1
        val preview = if (logic < 0) null else computeCardOdds(values.withSub(slot, logic))
        SelectorOption(
            logic = logic,
            imageId = starDrawable(logic),
            title = when {
                logic < 0 -> NotSelect
                tablet -> preview?.previewText()
                else -> preview?.addendText()
            },
        )
    }

/** 四叶草选项：两行显示倍率与添加后的成功率。 */
private fun cloverOptions(values: CardOddsValues): List<SelectorOption> =
    List(CardOddsData.CloverDrawables.size + 1) { index ->
        val logic = index - 1
        SelectorOption(
            logic = logic,
            imageId = cloverDrawable(logic),
            title = if (logic < 0) NotSelect else "提高强化成功率${cloverLabel(logic)}",
            summary = if (logic < 0) {
                null
            } else {
                computeCardOdds(values.copy(clover = logic)).previewText()
            },
        )
    }

/** 公会合成屋选项：两行显示等级加成与改为该等级后的成功率。 */
private fun consortiaOptions(values: CardOddsValues): List<SelectorOption> =
    List(CardOddsData.Consortia.size + 1) { index ->
        val logic = index - 1
        SelectorOption(
            logic = logic,
            title = if (logic < 0) {
                NotSelect
            } else {
                "${logic + 1}级（强化概率+${formatBonusPercent(CardOddsData.Consortia[logic])}%）"
            },
            summary = if (logic < 0) {
                null
            } else {
                computeCardOdds(values.copy(consortia = logic)).previewText()
            },
        )
    }

/** VIP 选项：两行显示加成与改为该等级后的成功率。 */
private fun vipOptions(values: CardOddsValues): List<SelectorOption> =
    List(CardOddsData.VipDrawables.size + 1) { index ->
        val logic = index - 1
        SelectorOption(
            logic = logic,
            imageId = vipDrawable(logic),
            title = if (logic < 0) {
                NotSelect
            } else {
                "强化概率+${formatBonusPercent(CardOddsData.Vip[logic])}%"
            },
            summary = if (logic < 0) {
                null
            } else {
                computeCardOdds(values.copy(vip = logic)).previewText()
            },
        )
    }

/** 替换指定副卡（1/2/3）的星级，其余选择保持不变。 */
private fun CardOddsValues.withSub(slot: Int, level: Int): CardOddsValues = when (slot) {
    1 -> copy(sub1 = level)
    2 -> copy(sub2 = level)
    else -> copy(sub3 = level)
}

/**
 * 一个选择弹层：标题 + 每行一张可点的卡，选中行整卡换成 强调Card 配色
 * （与增幅拐卡 chip 的选中态同一套：换底色 + contentColor 文字 + 对勾）。
 *
 * 打开时把当前选中项滚到顶部；选中后不收起，用户连改几项也没问题。
 */
@Composable
private fun SelectorSheet(
    show: Boolean,
    spec: SelectorSheetSpec,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    val hapticFeedback = LocalHapticFeedback.current
    val listState = rememberLazyListState()
    val selectedIndex = spec.options.indexOfFirst { it.logic == spec.selectedLogic }.coerceAtLeast(0)
    // 每次打开都定位到当前选中项；收起动画期间不滚动，避免看到列表跳动
    LaunchedEffect(show) {
        if (show) listState.scrollToItem(selectedIndex)
    }
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    AppBottomSheet(
        show = show,
        title = spec.title,
        onDismissRequest = onDismissRequest,
        onDismissFinished = onDismissFinished,
        // 选项数量超出半屏高度，下滑只滚列表，不把弹层拖下去
        enableNestedScroll = false,
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxWidth()
                .height(rememberHalfSheetHeight()),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            itemsIndexed(spec.options, key = { _, option -> option.logic }) { _, option ->
                SelectorRow(
                    option = option,
                    selected = option.logic == spec.selectedLogic,
                    onClick = {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                        onSelect(option.logic)
                    },
                )
            }
        }
    }
}

/** 一行选项：左侧图片，中间标题/说明；选中行换 Important 底色，未选中与弹层内容卡同色。
 *
 * 选中态的文字与增幅拐卡 chip 同一套：卡名用 `contentColor`，说明行用它的六成，
 * 两行主次才分得开。
 */
@Composable
private fun SelectorRow(
    option: SelectorOption,
    selected: Boolean,
    onClick: () -> Unit,
) {
    // 选中态与增幅卡 chip 用同一套 强调Card 配色：整卡换底色，卡名跟 contentColor 原色，
    // 说明行用 contentColor 的六成（[AppCardSummaryAlpha]）；
    // 未选中用弹层内容卡底色（与弹层背景同色，卡片边界才分得清）。
    val colors = if (selected) {
        accentCardColors()
    } else {
        CardDefaults.defaultColors(color = sheetCardColor())
    }
    // 标题以 headline1 字号封顶逐级缩小：窄屏也保证只占一行，不会折回两行
    val titleFontSize = MiuixTheme.textStyles.headline1.fontSize
    val titleAutoSize = remember(titleFontSize) {
        TextAutoSize.StepBased(minFontSize = 10.sp, maxFontSize = titleFontSize, stepSize = 0.5.sp)
    }
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
        cornerRadius = 20.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            option.imageId?.let { id ->
                RemoteItemImage(id = id, modifier = Modifier.size(40.dp))
                Spacer(modifier = Modifier.width(14.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                option.title?.let {
                    Text(
                        text = it,
                        fontSize = titleFontSize,
                        autoSize = titleAutoSize,
                        maxLines = 1,
                        fontWeight = FontWeight.Medium,
                        color = if (selected) {
                            colors.contentColor
                        } else {
                            MiuixTheme.colorScheme.onSurfaceContainer
                        },
                    )
                }
                option.summary?.let {
                    Text(
                        text = it,
                        fontSize = MiuixTheme.textStyles.body2.fontSize,
                        color = if (selected) {
                            colors.contentColor.copy(alpha = AppCardSummaryAlpha)
                        } else {
                            MiuixTheme.colorScheme.onSurfaceVariantSummary
                        },
                    )
                }
            }
            if (selected) {
                Icon(
                    imageVector = MiuixIcons.Basic.Check,
                    contentDescription = null,
                    modifier = Modifier
                        // 与 miuix 下拉菜单同规格：与文字相隔 12dp，图标 20dp
                        .padding(start = 12.dp)
                        .size(20.dp),
                    tint = colors.contentColor,
                )
            }
        }
    }
}

/** 完整预览文本：基础成功率 + 加成 = 总成功率（PAD 副卡与四叶草/公会/VIP 共用）。 */
private fun CardOddsResult.previewText(): String = "$percentA% + $percentB% = $percentC%"

/** 手机副卡预览：只给两个加数，求和结果留给结果区，避免小屏行内文字过长。 */
private fun CardOddsResult.addendText(): String = "$percentA% + $percentB%"

/** 保险金简写：上万的数值都是 X.Y 万，写成「7.5W」（75000 → 7.5W），供弹层单行显示。 */
private fun compactInsurance(value: Int): String =
    if (value < 10_000) {
        value.toString()
    } else {
        BigDecimal.valueOf(value.toLong(), 4)
            .setScale(1, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString() + "W"
    }

/** 加成值 → 百分比文本：0.01 → “1%”，0.07 → “7%”（顺带抹掉浮点误差）。 */
private fun formatBonusPercent(value: Double): String =
    BigDecimal.valueOf(value)
        .multiply(BigDecimal.valueOf(100))
        .setScale(2, RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()

/** 四叶草倍率文字：去掉小数末尾的 0（2.0 → “2倍”，1.2 → “1.2倍”），与 Java 版一致。 */
private fun cloverLabel(logic: Int): String =
    BigDecimal.valueOf(CardOddsData.FourLeafClover[logic])
        .stripTrailingZeros()
        .toPlainString() + "倍"

/** 星级逻辑值 → 展示图；未选中或越界显示占位图。 */
private fun starDrawable(logic: Int): String =
    if (logic in CardOddsData.StarDrawables.indices) {
        CardOddsData.StarDrawables[logic]
    } else {
        CardOddsData.PLACEHOLDER
    }

/** 四叶草逻辑值 → 展示图；未选中或越界显示占位图。 */
private fun cloverDrawable(logic: Int): String =
    if (logic in CardOddsData.CloverDrawables.indices) {
        CardOddsData.CloverDrawables[logic]
    } else {
        CardOddsData.PLACEHOLDER
    }

/** VIP 逻辑值 → 展示图；未选中或越界显示占位图。 */
private fun vipDrawable(logic: Int): String =
    if (logic in CardOddsData.VipDrawables.indices) {
        CardOddsData.VipDrawables[logic]
    } else {
        CardOddsData.PLACEHOLDER
    }

/** 结果卡：等式与保底写进同一张 强调Card，整行宽度与下方两张消耗卡对齐。 */
@Composable
private fun ResultCard(result: CardOddsResult) {
    val colors = accentCardColors()
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 10.dp),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
        cornerRadius = 20.dp,
        colors = colors,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "${result.percentA}% + ${result.percentB}% = ${result.percentC}%",
                color = colors.contentColor,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                autoSize = ValueAutoSize,
                maxLines = 1,
            )
            Text(
                text = result.guaranteeLabel,
                modifier = Modifier.padding(top = 6.dp),
                color = colors.contentColor,
                fontSize = MiuixTheme.textStyles.body2.fontSize,
                textAlign = TextAlign.Center,
            )
        }
    }
}

/** 结果卡第二行的保底文案：“保底X次”；已必成时只写“本次必成”，不再叠加前缀。 */
private val CardOddsResult.guaranteeLabel: String
    get() = if (guarantee == "本次必成") guarantee else "保底 $guarantee"

/** 需金币 / 保险金两张 General 卡各占半行（保底已并入结果卡）。 */
@Composable
private fun CostRow(result: CardOddsResult) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CostCard(title = "需金币", value = result.coin.toString(), modifier = Modifier.weight(1f))
        CostCard(title = "保险金", value = result.insurance.toString(), modifier = Modifier.weight(1f))
    }
}

/** 单笔消耗卡：内边距跟随 BasicComponent，与 miuix 基础组件的行内边距一致。 */
@Composable
private fun CostCard(title: String, value: String, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        insideMargin = BasicComponentDefaults.InsideMargin,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
        cornerRadius = 20.dp,
    ) {
        Column {
            Text(
                text = title,
                modifier = Modifier.padding(bottom = 2.dp),
                fontSize = 15.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            )
            Text(
                text = value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                autoSize = ValueAutoSize,
                maxLines = 1,
            )
        }
    }
}

/** 三张副卡的类型选择，放在同一张 General 卡里。 */
@Composable
private fun CategoryCard(selection: CardOddsSelection) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .padding(bottom = 12.dp),
    ) {
        AppDropdownPreference(
            title = "副卡1",
            items = CategoryLabels,
            selectedIndex = categoryMenuIndex(selection.sub1Category),
            onSelectedIndexChange = { selection.selectSub1Category(categoryLogic(it)) },
        )
        AppDropdownPreference(
            title = "副卡2",
            items = CategoryLabels,
            selectedIndex = categoryMenuIndex(selection.sub2Category),
            onSelectedIndexChange = { selection.selectSub2Category(categoryLogic(it)) },
        )
        AppDropdownPreference(
            title = "副卡3",
            items = CategoryLabels,
            selectedIndex = categoryMenuIndex(selection.sub3Category),
            onSelectedIndexChange = { selection.selectSub3Category(categoryLogic(it)) },
        )
    }
}

/** 逻辑值 → 菜单下标：好卡 0 / 中卡 1 / 差卡 2。 */
private fun categoryMenuIndex(logic: Int): Int = (2 - logic).coerceIn(0, 2)

/** 菜单下标 → 逻辑值（概率表下标）。 */
private fun categoryLogic(menuIndex: Int): Int = (2 - menuIndex).coerceIn(0, 2)

/** 预设组合弹层：一行一条预设（标题 + 主卡/副卡1~3/四叶草预览图），点击即套用，不展示任何选中态。 */
@Composable
private fun PresetSheet(
    show: Boolean,
    onDismissRequest: () -> Unit,
    onSelect: (Int) -> Unit,
) {
    AppBottomSheet(
        show = show,
        title = "预设组合",
        onDismissRequest = onDismissRequest,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(rememberHalfSheetHeight()),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            itemsIndexed(CardOddsData.Presets) { index, preset ->
                PresetCard(
                    preset = preset,
                    onClick = { onSelect(index) },
                )
            }
        }
    }
}

/**
 * 一条预设：独立 Card 承载，可点击套用。
 *
 * 弹层背景是 `background`，与 Card 默认的 `surfaceContainer` 同色；
 * 按弹层内容卡的统一约定换成 [sheetCardColor]，卡片才能在弹层里分辨出来。
 */
@Composable
private fun PresetCard(preset: CardOddsData.Preset, onClick: () -> Unit) {
    AppCard(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 左半：概率值，右半：主卡/副卡1~3/四叶草预览图。
            // 中间用 weight 吃掉剩余宽度，两侧 20dp 边距才完全对等。
            Text(
                text = preset.title,
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
            )
            Spacer(modifier = Modifier.weight(1f))
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                PresetPreview(starDrawable(preset.main))
                PresetPreview(starDrawable(preset.sub1))
                PresetPreview(starDrawable(preset.sub2))
                PresetPreview(starDrawable(preset.sub3))
                PresetPreview(cloverDrawable(preset.clover))
            }
        }
    }
}

@Composable
private fun PresetPreview(id: String) {
    RemoteItemImage(
        id = id,
        modifier = Modifier.size(32.dp),
        contentScale = ContentScale.Fit,
    )
}

/**
 * 一次计算所需的全部选中值。
 *
 * 主界面与选择弹层的行内预览共用同一份入参：弹层只需 copy 一个字段就能算出「换成这个选项后」的结果。
 */
private data class CardOddsValues(
    val main: Int = -1,
    val sub1: Int = -1,
    val sub1Category: Int = 2,
    val sub2: Int = -1,
    val sub2Category: Int = 2,
    val sub3: Int = -1,
    val sub3Category: Int = 2,
    val clover: Int = -1,
    val vip: Int = -1,
    val consortia: Int = -1,
)

/** 把 10 组选中值快照成可复用的计算入参。 */
private fun CardOddsSelection.values(): CardOddsValues = CardOddsValues(
    main = main,
    sub1 = sub1,
    sub1Category = sub1Category,
    sub2 = sub2,
    sub2Category = sub2Category,
    sub3 = sub3,
    sub3Category = sub3Category,
    clover = clover,
    vip = vip,
    consortia = consortia,
)

/**
 * 按 Java 版的 recalculate 逐行移植：MAIN 定行、SUB 定列、副卡类型定表取出三路概率，
 * 合并成结果1（超过 100% 直接取 100%）→ 乘四叶草倍率并再次钳制 → 叠加 VIP 与公会加成得到结果2；
 * 三段显示值按字符串相加保证画面上的 A+B=C，保底按 120% 规则换算成次数。
 */
private fun computeCardOdds(values: CardOddsValues): CardOddsResult {
    val subSelected = intArrayOf(values.sub1, values.sub2, values.sub3)
    val categories = intArrayOf(
        values.sub1Category,
        values.sub2Category,
        values.sub3Category,
    )
    // 三路取数：任一依赖未选中时该路返回 NaN（不参与合并）
    val odds = DoubleArray(subSelected.size) { index ->
        fetchOdds(values.main, subSelected[index], categories[index])
    }

    var result1 = mergeValues(odds, subSelected)
    if (result1 > 1.0) result1 = 1.0

    if (values.clover in CardOddsData.FourLeafClover.indices) {
        result1 *= CardOddsData.FourLeafClover[values.clover]
    }
    if (result1 > 1.0) result1 = 1.0

    var bonus = 0.0
    if (values.vip in CardOddsData.Vip.indices) {
        bonus += CardOddsData.Vip[values.vip]
    }
    if (values.consortia in CardOddsData.Consortia.indices) {
        bonus += CardOddsData.Consortia[values.consortia]
    }
    val result2 = result1 * bonus

    val percentA = formatPercent(result1)
    val percentB = formatPercent(result2)
    // 用 A、B 的显示值相加，保证画面上的 A+B 恒等于 C
    val percentC = BigDecimal(percentA).add(BigDecimal(percentB)).toPlainString()

    val hasMainCost = values.main >= 0 &&
        values.main < CardOddsData.Coin.size &&
        values.main < CardOddsData.Insurance.size

    return CardOddsResult(
        percentA = percentA,
        percentB = percentB,
        percentC = percentC,
        guarantee = guaranteeText(percentA, percentC),
        coin = if (hasMainCost) CardOddsData.Coin[values.main] else 0,
        insurance = if (hasMainCost) CardOddsData.Insurance[values.main] else 0,
    )
}

/** 单路取数：主卡定行、副卡定列、类型定表；任一未选中或越界返回 NaN。 */
private fun fetchOdds(main: Int, sub: Int, category: Int): Double {
    if (main < 0 || sub < 0 || category < 0) return Double.NaN
    if (category >= CardOddsData.OddsTables.size) return Double.NaN
    val table = CardOddsData.OddsTables[category]
    if (main >= table.size || sub >= table[main].size) return Double.NaN
    return table[main][sub]
}

/**
 * 合并三路数据（NaN 为该路未取到，不参与）：
 * 只取到 1 个时它就是结果1；取到 2~3 个时，副卡下标最高且最先出现的那个保持原值，
 * 其余 ÷3 后求和；三路都没取到时为 0。
 */
private fun mergeValues(values: DoubleArray, subSelected: IntArray): Double {
    var firstMaxIndex = -1
    var maxSub = Int.MIN_VALUE
    values.forEachIndexed { index, value ->
        if (value.isNaN()) return@forEachIndexed
        // 仅严格更大才更新：并列最高时保留最先出现的那个
        if (firstMaxIndex < 0 || subSelected[index] > maxSub) {
            maxSub = subSelected[index]
            firstMaxIndex = index
        }
    }
    if (firstMaxIndex < 0) return 0.0

    var sum = 0.0
    values.forEachIndexed { index, value ->
        if (value.isNaN()) return@forEachIndexed
        sum += if (index == firstMaxIndex) value else value / 3
    }
    return sum
}

/** 百分比格式化：×100 后四舍五入保留两位小数（0.484 → 48.40）。 */
private fun formatPercent(value: Double): String =
    BigDecimal.valueOf(value)
        .multiply(BigDecimal.valueOf(100))
        .setScale(2, RoundingMode.HALF_UP)
        .toPlainString()

/**
 * 保底文案：成功率 A 达到 100% 时“本次必成”；合计为 0 时显示“—”；
 * 其余情况求首个严格超过 120% 的倍数 n，n+1 即保底次数。
 */
private fun guaranteeText(percentA: String, percentC: String): String {
    if (BigDecimal(percentA).compareTo(BigDecimal("100")) == 0) return "本次必成"
    val cValue = BigDecimal(percentC)
    if (cValue.compareTo(BigDecimal.ZERO) == 0) return "—"
    // 120 / percentC 向下取整 + 1 = 首个严格超过 120 的倍数（整除时 +1 保证 > 而非 =）
    val multiplier = BigDecimal.valueOf(120)
        .divide(cValue, 0, RoundingMode.DOWN)
        .add(BigDecimal.ONE)
        .toLong()
    return "${multiplier + 1} 次"
}

/** 预设里的类型字段越界（含缺失的 -1）时回退“好卡”，与 Java 版 setLogic 的默认值一致。 */
private fun sanitizeCategory(value: Int): Int = if (value in 0..2) value else 2
