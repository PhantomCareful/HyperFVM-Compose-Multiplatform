package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardDetail.CalculationSource
import com.careful.hyperfvm.compose.data.cardDetail.CardAmplifyToggle
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardFusion
import com.careful.hyperfvm.compose.data.cardDetail.CollectionSourceGroup
import com.careful.hyperfvm.compose.data.cardDetail.CookerySourceGroup
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalSelection
import com.careful.hyperfvm.compose.data.cardDetail.FusionSelection
import com.careful.hyperfvm.compose.data.cardDetail.formatStatNumber
import com.careful.hyperfvm.compose.data.cardDetail.tierNumeral
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.MarkdownText
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.sheetCardColor
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.pressable

/**
 * 「查看卡片属性」弹层：一行一条属性。
 *
 * 属性名做成带底色的标签（与道具查询的类型标签同一枚 [TagLabel]），
 * 具体说明直接排在标签右侧，不用 Markdown——这里都是短句，标签 + 正文最清楚。
 */
@Composable
internal fun CardAttributesSheet(
    show: Boolean,
    attributes: List<CardAttribute>,
    onDismissRequest: () -> Unit,
) {
    // 弹层内容会一直铺到手势条底下，最后一行下面补出导航栏高度。
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    AppBottomSheet(
        show = show,
        title = "卡片属性",
        onDismissRequest = onDismissRequest,
        // 属性条数不多，列表拖到尽头继续下滑就收起弹层，不用长列表那套防护。
        enableNestedScroll = true,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp + navigationBarBottom),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 下标进 key：同一张卡可能出现同名属性小节，不能拿标题当 key。
            itemsIndexed(attributes, key = { index, _ -> "attribute-$index" }) { _, attribute ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    TagLabel(text = attribute.title)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = attribute.content,
                        modifier = Modifier.weight(1f),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainer,
                    )
                }
            }
        }
    }
}

/** 弹层内分节标题的边距，与合集、仪表盘、道具查询弹层保持一致。 */
private val SheetSectionTitleMargin = PaddingValues(horizontal = 16.dp, vertical = 8.dp)

/** 弹层内容卡之间的标准间距。 */
private val SheetCardBottomPadding = 10.dp

/** 食神谱缩略图：数据包里的食神谱图是 44×44，与凭证图同规格。 */
private val CookeryThumbSize = 44.dp

/** 图鉴标识图（数据包里的 handbook）：114×55 的横幅，按图片原始像素尺寸显示。 */
private const val HandbookImageId = "handbook"
private val HandbookBadgeWidth = 114.dp
private val HandbookBadgeHeight = 55.dp

/**
 * 计算项弹层（标题按需求叫「售后服务」）：这张卡所有可开关的计算项，按来源分组逐项列出。
 *
 * 增幅卡不会被别的增幅卡增幅，所以来源里只有食神谱与图鉴；开关默认全关，只有打开的项
 * 才参与「各种数据」与基础资料里的计算。融合卡的品阶小节固定夹在食神谱与图鉴之间
 * （[fusion] 为 null 时整段不出现）：品阶选出来的附加倍率与食神谱项一样会叠到星级倍率表上；
 * 有真爱结晶的增幅卡在品阶位置换成结晶小节（同样叠到倍率表上）；
 * 有独立规则开关的卡（阿斯特神使的「四转攻击力提升」）在结晶之后再加一节。
 *
 * 食神谱卡的上半截可点，点开直接跳到那条食神谱的详情页（[onOpenCookery] 传它的卡图 id）；
 * 弹层默认挂在本页的 Scaffold 上：跳过去时它会随本页一起被新页面盖住，
 * 退回来又原样还在，开关与滚动位置都不丢。
 *
 * 弹层最高只占半屏：列表再长也在半屏内自己滚，底下的卡片页始终露出半截。
 */
@Composable
internal fun CardCalculationSheet(
    show: Boolean,
    sources: List<CalculationSource>,
    enabled: Set<String>,
    fusion: CardFusion?,
    fusionSelection: FusionSelection,
    onFusionSelectionChange: (FusionSelection) -> Unit,
    crystal: CardCrystal?,
    crystalSelection: CrystalSelection,
    onCrystalSelectionChange: (CrystalSelection) -> Unit,
    amplifyToggle: CardAmplifyToggle?,
    amplifyToggleEnabled: Boolean,
    onAmplifyToggleChange: (Boolean) -> Unit,
    onToggle: (String, Boolean) -> Unit,
    onOpenCookery: (String) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 组顺序按来源顺序（先食神谱、后图鉴）：groupBy 用的是 LinkedHashMap。
    val groups = remember(sources) { sources.groupBy { it.group } }
    AppBottomSheet(
        show = show,
        title = "售后服务",
        onDismissRequest = onDismissRequest,
        // 开关项不多，列表拖到尽头继续下滑就收起弹层，省得找关闭按钮。
        enableNestedScroll = true,
        // 最高只占半屏：弹层里都是逐条开关，铺满整屏反而把底下的卡片页盖没了。
        maxHeightFraction = 0.5f,
    ) {
        if (sources.isEmpty() && fusion == null && crystal == null && amplifyToggle == null) {
            // 能量喵这类没有食神谱、没有图鉴也没有结晶的卡：说明为什么这里是空的。
            Text(
                text = "这张卡目前没有其它参与计算的项目",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                textAlign = TextAlign.Center,
            )
            return@AppBottomSheet
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            // 左右边距由弹层自己的 insideMargin 负责，这里只留上下。
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
        ) {
            // 食神谱 → 品阶 / 真爱结晶 → 独立开关小节 → 图鉴：前面几项都是这张卡自己的计算项。
            groups[CookerySourceGroup]?.let { cookerySources ->
                calculationGroup(CookerySourceGroup, cookerySources, enabled, onToggle, onOpenCookery)
            }
            if (fusion != null) {
                item(key = "tierTitle") {
                    SmallTitle(text = "品阶", insideMargin = SheetSectionTitleMargin)
                }
                item(key = "tierCard") {
                    FusionCard(
                        fusion = fusion,
                        selection = fusionSelection,
                        onSelectionChange = onFusionSelectionChange,
                    )
                }
            }
            if (crystal != null) {
                item(key = "crystalTitle") {
                    SmallTitle(text = "真爱结晶", insideMargin = SheetSectionTitleMargin)
                }
                item(key = "crystalCard") {
                    CrystalCard(
                        crystal = crystal,
                        selection = crystalSelection,
                        onSelectionChange = onCrystalSelectionChange,
                    )
                }
            }
            if (amplifyToggle != null) {
                item(key = "amplifyToggleTitle") {
                    SmallTitle(text = amplifyToggle.section, insideMargin = SheetSectionTitleMargin)
                }
                item(key = "amplifyToggleCard") {
                    AmplifyToggleCard(
                        toggle = amplifyToggle,
                        enabled = amplifyToggleEnabled,
                        onEnabledChange = onAmplifyToggleChange,
                    )
                }
            }
            groups.forEach { (group, groupSources) ->
                if (group != CookerySourceGroup) {
                    calculationGroup(group, groupSources, enabled, onToggle, onOpenCookery)
                }
            }
        }
    }
}

/** 一组计算项：分节标题 + 每项一张开关卡。 */
private fun LazyListScope.calculationGroup(
    group: String,
    sources: List<CalculationSource>,
    enabled: Set<String>,
    onToggle: (String, Boolean) -> Unit,
    onOpenCookery: (String) -> Unit,
) {
    item(key = "group-$group") {
        SmallTitle(text = group, insideMargin = SheetSectionTitleMargin)
    }
    itemsIndexed(sources, key = { _, source -> source.id }) { _, source ->
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = SheetCardBottomPadding),
            cornerRadius = 20.dp,
            // 同其它弹层：换成弹层内容卡底色才能分辨出卡片边界。
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
        ) {
            if (group == CookerySourceGroup) {
                // 食神谱卡：上半截是这条食神谱本身（名字、增幅、卡图），下半截才是开关，
                // 「这是什么」与「要不要算进数据」在同一张卡里分开呈现。
                // 卡面上半截点一下进这条食神谱的详情页；弹层不跟着关，退回来还在原处。
                BasicComponent(
                    title = source.title,
                    summary = source.summary.ifBlank { null },
                    endActions = {
                        PackImage(
                            id = source.image,
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(CookeryThumbSize),
                            contentDescription = source.title,
                            contentScale = ContentScale.Fit,
                        )
                    },
                    onClick = { onOpenCookery(source.image) },
                )
                SwitchPreference(
                    title = "启用该食神谱",
                    summary = "将自动计算出启用后的数据",
                    checked = source.id in enabled,
                    onCheckedChange = { checked -> onToggle(source.id, checked) },
                )
            } else {
                // 图鉴：上半截是加成与激活条件（新版收集点口径），下半截才是开关；
                // 与食神谱卡同一结构，只是配图换成统一的图鉴标识、不能点开。
                BasicComponent(
                    // 纯展示项不能点开：用 pressable 补点按阴影，不挂 onClick 的点击语义。
                    modifier = Modifier.pressable(
                        interactionSource = null,
                        indication = LocalIndication.current,
                    ),
                    title = source.title,
                    summary = source.summary.ifBlank { null },
                    endActions = {
                        PackImage(
                            id = HandbookImageId,
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(width = HandbookBadgeWidth, height = HandbookBadgeHeight),
                            contentDescription = CollectionSourceGroup,
                            contentScale = ContentScale.Fit,
                        )
                    },
                )
                SwitchPreference(
                    title = "启用图鉴加成",
                    summary = "将自动计算出启用后的数据",
                    checked = source.id in enabled,
                    onCheckedChange = { checked -> onToggle(source.id, checked) },
                )
            }
        }
    }
}

/**
 * 品阶卡：初级 / 灵魂两个开关 + 当前档位的品阶与总附加倍率 + 带档位点的滑杆（I~XVI）。
 *
 * 初始两个开关全关、滑杆停在 I 级；关掉初级融合时灵魂开关、状态行与滑杆一起收起，
 * 选择回到默认值——再打开仍从 I 级、只开初级开始。灵魂融合是在初级之上再叠一份
 * 灵魂附加倍率，不开就只有初级那一段。
 */
@Composable
private fun FusionCard(
    fusion: CardFusion,
    selection: FusionSelection,
    onSelectionChange: (FusionSelection) -> Unit,
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        SwitchPreference(
            title = "启用初级融合附加倍率",
            summary = "将自动计算出启用后的数据",
            checked = selection.primaryEnabled,
            onCheckedChange = { checked ->
                onSelectionChange(if (checked) selection.copy(primaryEnabled = true) else FusionSelection())
            },
        )
        AnimatedVisibility(visible = selection.primaryEnabled) {
            Column {
                SwitchPreference(
                    title = "启用灵魂融合附加倍率",
                    summary = "将自动计算出启用后的数据",
                    checked = selection.soulEnabled,
                    onCheckedChange = { checked -> onSelectionChange(selection.copy(soulEnabled = checked)) },
                )
                SliderPreference(
                    value = selection.level.toFloat(),
                    onValueChange = { value -> onSelectionChange(selection.copy(level = value.roundToInt())) },
                    // 状态行直接当滑杆标题：与滑杆同属一个组件，间距最紧凑。
                    title = "当前品阶：${tierNumeral(selection.level)}，总附加倍率：" +
                        formatStatNumber(fusion.amplifyAt(selection)),
                    valueRange = 1f..fusion.maxLevel.toFloat(),
                    // 1~16 共 16 档：两端之外再插 14 个离散档位，拖动只能停在整档上。
                    steps = fusion.maxLevel - 2,
                    // 每档画一个点：16 个点与品阶 I~XVI 一一对应。
                    showKeyPoints = true,
                    keyPoints = (1..fusion.maxLevel).map { it.toFloat() },
                )
            }
        }
    }
}

/**
 * 真爱结晶卡：结晶说明 + 开关 + 带档位点的滑杆（0~16）。
 *
 * 开关默认关、滑杆停在 0 级；关掉时整段收起，选择回到默认值。
 * 当前等级状态行是滑杆的标题，与品阶卡同一套间距。
 * 结晶选出来的增幅倍率与品阶附加倍率同口径，叠在星级倍率表上。
 */
@Composable
private fun CrystalCard(
    crystal: CardCrystal,
    selection: CrystalSelection,
    onSelectionChange: (CrystalSelection) -> Unit,
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        BasicComponent(
            // 纯展示项：与图鉴加成卡一样只补点按阴影，不挂点击语义。
            modifier = Modifier.pressable(
                interactionSource = null,
                indication = LocalIndication.current,
            ),
            title = crystal.name,
            summary = crystal.summary,
            endActions = {
                PackImage(
                    id = crystal.image,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(CookeryThumbSize),
                    contentDescription = crystal.name,
                    contentScale = ContentScale.Fit,
                )
            },
        )
        SwitchPreference(
            title = "启用该结晶",
            summary = "将自动计算出启用后的数据",
            checked = selection.enabled,
            onCheckedChange = { checked -> onSelectionChange(selection.copy(enabled = checked)) },
        )
        AnimatedVisibility(visible = selection.enabled) {
            Column {
                SliderPreference(
                    value = selection.level.toFloat(),
                    onValueChange = { value -> onSelectionChange(selection.copy(level = value.roundToInt())) },
                    // 状态行直接当滑杆标题：与滑杆同属一个组件，间距最紧凑。
                    title = "当前结晶等级：${selection.level}，${crystal.kind.label}提升：" +
                        crystalLevelValueText(crystal, selection.level),
                    valueRange = 0f..(CardCrystal.LevelCount - 1).toFloat(),
                    // 0~16 共 17 档：两端之外再插 15 个离散档位。
                    steps = CardCrystal.LevelCount - 2,
                    // 每档画一个点：17 个点与 0~16 级一一对应。
                    showKeyPoints = true,
                    keyPoints = (0 until CardCrystal.LevelCount).map { it.toFloat() },
                )
            }
        }
    }
}

/** 状态行里的数值：攻击型是倍率，带上「倍」；其余两类是固定加值，直接写数。 */
private fun crystalLevelValueText(crystal: CardCrystal, level: Int): String {
    val value = formatStatNumber(crystal.valueAt(level))
    return if (crystal.kind == CrystalKind.Attack) "${value}倍" else value
}

/**
 * 独立开关小节卡：只有一条开关（如阿斯特神使的「四转攻击力提升」）。
 *
 * 打开后把固定加值叠到星级倍率表每一格上，与食神谱、结晶同一口径；
 * 卡片自己的固定规则只给一份文案，不再按形态细分。
 */
@Composable
private fun AmplifyToggleCard(
    toggle: CardAmplifyToggle,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        SwitchPreference(
            title = toggle.title,
            summary = toggle.summary,
            checked = enabled,
            onCheckedChange = onEnabledChange,
        )
    }
}

/**
 * 附加说明弹层（标题用「小贴士」）：不套卡，整段直接按 Markdown 渲染。
 *
 * 数据是 CSV 里第一个 🤔 标题往后的全部小节（含之后出现的其它小节），
 * 所以这里必须保留 `## 标题` 与列表结构，交给 [MarkdownText] 排版。
 */
@Composable
internal fun CardNotesSheet(
    show: Boolean,
    notes: String,
    onDismissRequest: () -> Unit,
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    AppBottomSheet(
        show = show,
        title = "小贴士",
        onDismissRequest = onDismissRequest,
        // 说明再长也不该一滑到底就把弹层带下去。
        enableNestedScroll = false,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp + navigationBarBottom),
        ) {
            item(key = "notes") {
                MarkdownText(markdown = notes, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
