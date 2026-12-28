package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.accentCardColors
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierAdjustment
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierLane
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierPick
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSelection
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierStack
import com.careful.hyperfvm.compose.data.cardDetail.CalculationSource
import com.careful.hyperfvm.compose.data.cardDetail.CardAmplifyToggle
import com.careful.hyperfvm.compose.data.cardDetail.CardCarry
import com.careful.hyperfvm.compose.data.cardDetail.CardCrossRowBoost
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardFusion
import com.careful.hyperfvm.compose.data.cardDetail.CardGoldenSupport
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.cardDetail.CardStackAmplify
import com.careful.hyperfvm.compose.data.cardDetail.CarrySelection
import com.careful.hyperfvm.compose.data.cardDetail.CollectionSourceGroup
import com.careful.hyperfvm.compose.data.cardDetail.CookerySourceGroup
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalSelection
import com.careful.hyperfvm.compose.data.cardDetail.FusionSelection
import com.careful.hyperfvm.compose.data.cardDetail.GoldenSupportSelection
import com.careful.hyperfvm.compose.data.cardDetail.GrainHarvestStackResult
import com.careful.hyperfvm.compose.data.cardDetail.StarLevel
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemKind
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemPick
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemSelection
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemSide
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemWeapon
import com.careful.hyperfvm.compose.data.cardDetail.affectsAttack
import com.careful.hyperfvm.compose.data.cardDetail.allowedFormIndices
import com.careful.hyperfvm.compose.data.cardDetail.amplifierBlock
import com.careful.hyperfvm.compose.data.cardDetail.amplifierBonus
import com.careful.hyperfvm.compose.data.cardDetail.amplifierValue
import com.careful.hyperfvm.compose.data.cardDetail.formOf
import com.careful.hyperfvm.compose.data.cardDetail.formatStatNumber
import com.careful.hyperfvm.compose.data.cardDetail.inFormulaOrder
import com.careful.hyperfvm.compose.data.cardDetail.rowAtStage
import com.careful.hyperfvm.compose.data.cardDetail.selectedRef
import com.careful.hyperfvm.compose.data.cardDetail.stackedGrainHarvestValue
import com.careful.hyperfvm.compose.data.cardDetail.starLevelCount
import com.careful.hyperfvm.compose.data.cardDetail.tierNumeral
import com.careful.hyperfvm.compose.data.settings.CardServiceSheetHeightMode
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppCardSummaryAlpha
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.MarkdownText
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.desktopHorizontalScroll
import com.careful.hyperfvm.compose.ui.sheetCardColor
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.pressable

/**
 * 弹层内容与面板左右缘的留白：本弹层的 `insideMargin` 设为 0，横滑的 chip 行才能铺到面板两侧，
 * 所以每个小节自己补这个边距。
 */
private val SheetContentInset = 24.dp

/** 弹层内分节标题的边距：内容留白 + SmallTitle 自己的 16dp，与其它弹层（insideMargin 24dp）视觉一致。 */
private val SheetSectionTitleMargin = PaddingValues(horizontal = SheetContentInset + 16.dp, vertical = 8.dp)

/** 弹层内容卡之间的标准间距。 */
private val SheetCardBottomPadding = 10.dp

/**
 * 卡片文字行数变化时的高度过渡：与显隐展开同一套弹簧（[folmeSpring]：阻尼 1.0、响应 0.35s），
 * 挂在 [clipToBounds] 之后，裁剪边缘跟着最新尺寸走。
 */
private val SheetCardResizeSpec = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)

/**
 * 显隐展开的透明度 / 尺寸弹簧：miuix 组件内部的常用组合（展开 1.0 / 0.35s，收起 0.95 / 0.2s）。
 * 售后服务里所有开关展开、卡片显隐都共用这一组规格，快慢一致。
 */
private val SheetRevealAlphaSpec = folmeSpring<Float>(damping = 1.0f, response = 0.35f)
private val SheetRevealSizeSpec = folmeSpring<IntSize>(damping = 1.0f, response = 0.35f)
private val SheetHideAlphaSpec = folmeSpring<Float>(damping = 0.95f, response = 0.2f)
private val SheetHideSizeSpec = folmeSpring<IntSize>(damping = 0.95f, response = 0.2f)

/** 统一的显隐过渡：高度与透明度同起同落（[AnimatedVisibility] 的 enter / exit）。 */
private val SheetRevealEnter = expandVertically(animationSpec = SheetRevealSizeSpec) +
    fadeIn(animationSpec = SheetRevealAlphaSpec)
private val SheetRevealExit = shrinkVertically(animationSpec = SheetHideSizeSpec) +
    fadeOut(animationSpec = SheetHideAlphaSpec)

/** 「叠加增幅」小节的标题：五谷丰登一转 / 二转的叠加与元气牛自卡的同名小节同一叫法。 */
private const val AmplifierStackSection = "叠加增幅"

/** 叠加增幅小节里「没选第二张卡」的状态行。 */
private const val AmplifierStackEmptyText = "未选叠加卡，不叠加倍率"

/** 食神谱缩略图：数据包里的食神谱图是 44×44，与凭证图同规格。 */
internal val CookeryThumbSize = 44.dp

/**
 * 攻击力公式卡的标题与正文（[FormulaTipsCard]）：涉及攻击力计算的卡，售后服务最顶上挂这一张。
 *
 * 正文按 Markdown 无序列表写成每条一行（[MarkdownText] 不支持有序列表），
 * 第二段的顺序就是售后版块与拐槽的排列顺序；「无需考虑战旗马是否同台」是游戏规则的说明，
 * 计算器直接把数据表里的值代入，不另设排除条件。
 */
internal const val AttackFormulaTitle = "攻击力计算公式"
internal const val AttackFormulaMarkdown =
    "- **总攻击力** = ((基础攻击力 × 自身叠加倍率 + 品阶附加攻击力) × 食神谱加成 × 真爱结晶加成 × 图鉴加成 + 金卡援护) × 副武器宝石增幅倍率。" +
        "其中，每一步乘法运算都需要对结果向下取整。\n" +
        "- **最终攻击力** = (总攻击力 × 名单类增幅卡倍率 + 布丁反弹增伤) × 子弹类增幅卡倍率 + 总攻击力 × 战旗马增幅倍率。" +
        "此公式无需考虑战旗马是否和其他增幅卡同台的情况，直接将数据表中的值代入计算即可。\n" +
        "- **副武器宝石增幅倍率** = 房主增伤宝石与房客增伤宝石的 (1 + 攻击增幅) 全部连乘：" +
        "双人组队时优先计算房主的倍率加成，后计算房客的倍率加成，为倍乘关系；" +
        "同一把副武器的多颗增伤宝石（如玫瑰之护与玫瑰之心）同样逐颗连乘。" +
        "所有宝石先连乘成这一个倍率，再按第 1 条乘进总攻击力并向下取整（宝石之间不取整）。"

/**
 * 攻速计算机制卡（[FormulaTipsCard]）的标题与正文：售后服务里挂着攻速加成的卡，在攻击力公式之后挂这一张。
 *
 * 与攻击力公式分开：攻速不乘倍率，而是把秒换成帧、算「帧数缩减量」再换回秒。
 * 多条加成叠加后的实际表现没有可靠的参考公式（食神谱里就可能同时挂着两条攻速加成），
 * 所以只写「按帧衡量」这一条口径，并注明结果仅供参考，不给出取整与先后顺序的规则。
 */
internal const val AttackSpeedTitle = "攻速计算机制"
internal const val AttackSpeedMarkdown =
    "- 由于游戏帧率为20帧，因此不能直接通过秒数来计算，而是需要转换为帧数。\n" +
        "- 通过“帧数的缩减量”来衡量各种加成对攻速提升的效果。" +
        "由于目前没有任何可供参考的计算公式，因此计算结果可能和实际表现不同，仅供参考。"

/**
 * 产火公式小抄：涉及产能计算的卡（产火卡与产能增幅卡：炎焱兔 / 防萤草灯笼二转），售后服务最顶上挂这一张。
 *
 * 与攻击力公式分开：火苗产量是固定加值（结晶 / 援护）先加、百分比（食谱）再乘、
 * 最后乘产能增幅卡倍率（炎焱兔按星级表，防萤草灯笼二转固定 ×1.3），每一步向下取整，
 * 与攻击力的内部四段不是同一套链条。
 * 储能卡（烈火虎）没有一轮产量技能行，第 1 步直接用固定单朵值。
 */
internal const val ProductionFormulaTips = "产火计算公式：\n" +
    "1.火苗单值 = 一轮产量 / 产火朵数（固定产量的储能卡直接用单朵值）。\n" +
    "2.增幅后火苗单值 = (火苗单值 + 真爱结晶附加 + 金卡援护附加) × 食神谱产量加成 × 产能增幅卡倍率" +
    "（炎焱兔 / 防萤草灯笼二转）。每一步乘法运算都需要对结果向下取整。\n" +
    "3.增幅后一轮产量 = 增幅后火苗单值 × 产火朵数。"

/**
 * 公式说明卡：仿附加说明的样式（20dp 圆角卡片），把公式拆成上下两个 [BasicComponent]。
 *
 * 第一个 [BasicComponent] 只放标题，右侧是 show / hide 图标按钮，点一下切换下方正文的显隐；
 * 第二个 [BasicComponent] 放 [MarkdownText] 正文。正文显隐走 [SheetRevealEnter] / [SheetRevealExit]
 * 弹簧过渡，与其它售后卡展开同一套规格。
 *
 * 卡片自身不带外边距（与 [NoteSectionCard] 同一约定）：弹层里由调用方补版心与卡片间距；
 * 展开状态由调用方提升到弹层层级（默认收起），列表项滚出屏幕被回收再滚回来不会丢；
 * 导出图的静态长图固定传 `expanded = true` 直接展开打印。
 */
@Composable
internal fun FormulaTipsCard(
    title: String,
    markdown: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier,
        cornerRadius = 20.dp,
        insideMargin = PaddingValues(0.dp),
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        // 右侧留 8dp：IconButton 自带 40dp 的最小红钮，图标到卡片右缘的视觉留白正好与左侧 16dp 对齐，
        // 上下各留 8dp 让这一行正好是 56dp 的最小高度。
        BasicComponent(
            title = title,
            insideMargin = PaddingValues(start = 16.dp, top = 8.dp, end = 8.dp, bottom = 8.dp),
            endActions = {
                IconButton(onClick = { onExpandedChange(!expanded) }) {
                    Icon(
                        imageVector = if (expanded) AppIcons.Hide else AppIcons.Show,
                        contentDescription = if (expanded) "隐藏$title" else "显示$title",
                        tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                    )
                }
            },
        )
        AnimatedVisibility(
            visible = expanded,
            enter = SheetRevealEnter,
            exit = SheetRevealExit,
        ) {
            // 正文紧贴在标题行下面，顶部不留额外空白，左右与标题文字对齐 16dp。
            BasicComponent(
                insideMargin = PaddingValues(start = 16.dp, end = 16.dp, top = 0.dp, bottom = 16.dp),
            ) {
                MarkdownText(
                    markdown = markdown,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

/** 图鉴标识图（数据包里的 handbook）：114×55 的横幅，按图片原始像素尺寸显示。 */
internal const val HandbookImageId = "handbook"
internal val HandbookBadgeWidth = 114.dp
internal val HandbookBadgeHeight = 55.dp

/**
 * 计算项弹层（标题按需求叫「售后服务」）：这张卡所有可开关的计算项，按来源分组逐项列出。
 *
 * 增幅卡不会被别的增幅卡增幅，所以来源里只有食神谱与图鉴；开关默认全关，只有打开的项
 * 才参与「各种数据」与基础资料里的计算。
 *
 * 版块顺序与攻击力公式一致：品阶 → 档位增幅（叠加/跨行）→ 食神谱 → 真爱结晶 →
 * 图鉴加成 → 金卡援护 → 副武器宝石 → 承载 → 增幅类别 → 其他独立开关。品阶选出来的附加倍率与食神谱项
 * 一样会叠到星级倍率表上，灵魂融合的附加攻击力则进攻击力公式的「品阶附加攻击力」
 * （[fusion] 为 null，或该融合卡的品阶没有可调计算项时整段不出现——火炉菠萝面包的品阶
 * 攻击力行在品阶表里常驻现算，售后服务不出品阶卡）；品阶小节在品阶卡下方挂一张可选的提示卡
 * （[CardFusion.tips]，目前只有脆心死神大炮：附加攻击力是额外的物理伤害、击杀灰烬）；
 * 档位增幅乘在基础攻击力上，所以排在食神谱之前；
 * 有真爱结晶的卡在食神谱之后单列一节（同样叠到倍率表上）；游戏内实测不生效的结晶
 * （巧克力大炮）开关固定禁用、标题与摘要换成不可用提示，也不参与计算；
 * 有独立规则开关的卡（阿斯特神使的「四转攻击力提升」）排在最后。
 *
 * 与攻击力计算有关的卡（自己走攻击路线，或会作为攻击拐参与别人的计算）在最顶上多一张
 * 攻击力公式卡（[FormulaTipsCard]，[AttackFormulaTitle] / [AttackFormulaMarkdown]）；纯辅助卡不挂。
 * 公式卡默认只露标题行，点右侧 show 图标才展开 Markdown 正文。售后服务里挂着攻速加成的卡
 * 再跟一张攻速计算机制卡（[AttackSpeedTitle] / [AttackSpeedMarkdown]）：攻速按帧算，与攻击力公式不是同一套口径，
 * 叠加后的实际结果没有可靠公式，提示里只说明换帧口径并注明仅供参考。
 * 涉及产火计算的卡（产火卡与产能增幅卡：炎焱兔 / 防萤草灯笼二转）仍挂一张产火公式 TipsCard（[ProductionFormulaTips]），
 * 它走的是「固定加值 → 食谱百分比 → 增幅倍率」另一条链条。
 *
 * 攻击卡（管线类的 8 张）在金卡援护之后按增幅类别逐节列出：这张卡能吃的每一类增幅
 * （平射 / 五向 / 全能 / 反弹）各一个小标题、一个槽位，按公式顺序排（名单类 → 反弹 → 子弹类 → 全能）；
 * 盖亚神使、导弹蛇同时吃投掷增幅与追踪增幅，把两类候选并进同一个槽位（小标题
 * 「投掷增幅&追踪增幅」，[AmplifierSlot.title]），同一排 chip 单选，游戏里只取倍率最高的一张，
 * 选中的那一枚按自己的类别落进公式（投掷进子弹类、追踪进名单类）；
 * 每个槽位里把候选拐卡的**全部形态**平铺成一排，点哪枚就用哪张卡的哪个形态，再调拐卡星级；
 * 这一节选出来的数值直接算进「各种数据」星级表里的攻击力列，与上面的开关项互不影响。
 * 长按选中的拐卡可以打开它自己的售后服务（[onOpenAmplifierService]），用来细调拐卡的倍率；
 * 回调带上本槽位的增幅类别与这枚 chip 的形态下标，弹层标题跟着它报名字（三转就写三转的卡名，
 * 不是整张卡的不转名）。长按欧若拉神使 / 弗雷神使 / 塔利亚神使的终转时，那层弹层多一节
 * 档位增幅（[crossRowBoost]）：开关决定用星级表的叠满行（「终转×1.4」「终转叠加两次」
 * 「终转叠加一次」）还是底倍率行（「四转倍率」；塔利亚是三转倍率）。
 * 攻击卡（里格神使 / 赫斯提亚神使 / 雪球兔）则在自卡的售后服务里多出同一节：开关只给增幅攻击力里
 * 补出的「四转/终转」「终转」「一转」那一列乘上倍率（叠满口径）——叠加生效形态的增幅前攻击力
 * 与基础行相同，星级表不加行，这一列本身常驻展示，不因开关出现或消失。
 *
 * 五谷丰登作为拐卡、且长按的是一转或二转形态时，这一层再多一节「叠加增幅」
 * （[amplifierStackSlot]）：布局与拐卡小节一致，选第二张五向增幅卡（龙须面 / 同阶段五谷丰登 /
 * 五行蛇 / 弗雷神使不转、三转、四转），它的倍率与五谷自己的倍率相加后再减 1；
 * 第二张卡同样可拖星级，长按它的 chip 再叠一层它自己的售后服务（[onOpenAmplifierStackService]）。
 *
 * 金卡在图鉴与拐之间有一节「金卡援护」：两张原材料卡的技能等级各一把滑杆，拖到几级
 * 就看几级的援护加值，完整的数据表不铺给用户看。
 *
 * 会走攻击力公式的卡（[showWeaponGem]）在金卡援护之后多出「房主副武器」「房客副武器」两节：
 * 每节一枚副武器 chip（单选四把能提供增伤宝石的副武器，或「不选」），选中后每颗增伤宝石
 * 一张卡（携带开关 + 0~15 级滑杆 + 有衰减的宝石附「位于外圈」开关）；荆棘玫瑰的玫瑰之护与
 * 玫瑰之心可同时携带、逐颗连乘。双人组队时先算房主、后算房客，为倍乘关系，
 * 合并倍率乘在总攻击力上（[AttackFactors.weaponGem]）。
 *
 * 国王小笼包在拐之前多一节「承载」（[carry]）：开关 + 被承载卡的星级滑杆，算出的
 * 总攻击力直接加在增幅攻击力之后；长按说明行打开被承载卡自己的售后服务（拐卡小节留空），
 * 细调它的食神谱 / 结晶（[onOpenCarryService]）。
 *
 * 弹层也可以直接套在一张拐卡上（[title] 换成拐卡名）：长按拐卡时用同一套弹层
 * 编辑那张拐卡自己的计算项。从另一层售后服务里调出来的弹层只列会影响攻击力的
 * 食神谱 / 图鉴（[attackSourcesOnly]），公式小抄也由调用方关掉：体力、冷却、攻速
 * 这些条目在那里没有可调的意义。
 *
 * 食神谱卡的上半截可点，点开直接跳到那条食神谱的详情页（[onOpenCookery] 传它的卡图 id）；
 * 弹层默认挂在本页的 Scaffold 上：跳过去时它会随本页一起被新页面盖住，
 * 退回来又原样还在，开关与滚动位置都不丢。
 *
 * 弹层高度由设置里的「售后服务显示高度」决定：默认半屏（列表再长也在半屏内自己滚，
 * 底下的卡片页始终露出半截），切成全屏时最高占满整屏。
 *
 * 弹层内容区的左右留白归零（[AppBottomSheet] 的 `insideMargin` 传 0）：横滑的 chip 行要铺到面板
 * 两侧，否则会在内容区边界被截断。各小节自己补 [SheetContentInset]，滑到两端时首尾 chip
 * 与其它卡片对齐。
 */
@Composable
internal fun CardCalculationSheet(
    show: Boolean,
    showAttackFormula: Boolean,
    showAttackSpeedFormula: Boolean,
    /** 涉及产火计算的卡（产火卡与产能增幅卡：炎焱兔 / 防萤草灯笼二转）挂一张产火公式小抄。 */
    showProductionFormula: Boolean = false,
    sources: List<CalculationSource>,
    enabled: Set<String>,
    /**
     * 只列出影响攻击力计算的食神谱 / 图鉴条目（[CalculationSource.affectsAttack]）。
     *
     * 从另一张卡的售后服务里调出来时传 true：那层弹层只用来调攻击力，
     * 体力、冷却、攻速这类加成没有意义，列出来只会干扰。
     */
    attackSourcesOnly: Boolean = false,
    fusion: CardFusion?,
    fusionSelection: FusionSelection,
    onFusionSelectionChange: (FusionSelection) -> Unit,
    crystal: CardCrystal?,
    crystalSelection: CrystalSelection,
    onCrystalSelectionChange: (CrystalSelection) -> Unit,
    amplifyToggle: CardAmplifyToggle?,
    amplifyToggleEnabled: Boolean,
    onAmplifyToggleChange: (Boolean) -> Unit,
    /**
     * 叠加增幅滑杆（元气牛专属）：场上同类卡的只数与回调，乘在基础攻击力上。
     *
     * 没有这一节的卡不出现这一小节；滑杆没有开关，停在 1 只时系数 ×1。
     */
    stackAmplify: CardStackAmplify? = null,
    stackCount: Int = 1,
    onStackCountChange: (Int) -> Unit = {},
    /**
     * 档位增幅开关（欧若拉神使的跨行增幅、弗雷神使与塔利亚神使的叠加增幅、
     * 里格神使 / 赫斯提亚神使 / 雪球兔的叠加增幅）：
     * 拐卡只有作为拐卡、且长按的正是终转形态时才非 null；攻击卡在自己卡的售后服务里直接用。
     *
     * 拐卡打开取星级表的叠满行（「终转×1.4」「终转叠加两次」「终转叠加一次」），
     * 关闭退回底倍率行（「四转倍率」；塔利亚是三转倍率）；攻击卡打开只给增幅攻击力里
     * 补出的那一列（列头为 [CardCrossRowBoost.attackLabel]）乘 [CardCrossRowBoost.attackMultiplier]，
     * 列本身常驻展示。开关状态存在槽位选择里（攻击卡则在自卡的服务配置里）。
     */
    crossRowBoost: CardCrossRowBoost?,
    crossRowBoostEnabled: Boolean,
    onCrossRowBoostChange: (Boolean) -> Unit,
    goldenSupport: CardGoldenSupport?,
    goldenSupportSelection: GoldenSupportSelection,
    onGoldenSupportSelectionChange: (GoldenSupportSelection) -> Unit,
    /**
     * 副武器增伤宝石（房主 / 房客两节）：倍率乘在总攻击力上，排在金卡援护之后、承载之前。
     *
     * 两节都只在 [showWeaponGem] 为 true（这张卡会走攻击力公式）时出现；默认关闭，
     * 拐卡 / 被承载卡的嵌套弹层不传这一组参数，自动没有这一节。
     */
    weaponGem: WeaponGemSelection = WeaponGemSelection(),
    onWeaponGemChange: (WeaponGemSelection) -> Unit = {},
    showWeaponGem: Boolean = false,
    carry: CardCarry?,
    carrySelection: CarrySelection,
    carryAttack: Int,
    onCarrySelectionChange: (CarrySelection) -> Unit,
    onOpenCarryService: () -> Unit,
    amplifierSlots: List<AmplifierSlot>,
    amplifierSelection: AmplifierSelection,
    onAmplifierSelectionChange: (AmplifierSelection) -> Unit,
    amplifierServices: Map<String, AmplifierAdjustment>,
    onOpenAmplifierService: (AmplifierCategory, String, Int) -> Unit,
    /**
     * 五谷丰登一转 / 二转的「叠加增幅」小节：第二张五向增幅卡的槽位（候选随形态限定）。
     *
     * 非 null 时在档位增幅之后插一节「叠加增幅」：布局与拐卡小节一致（状态行、chip 行、
     * 星级滑杆），选第二张五向增幅卡；长按选中的 chip 同样打开它自己的售后服务
     * （[onOpenAmplifierStackService]）。
     */
    amplifierStackSlot: AmplifierSlot? = null,
    amplifierStack: AmplifierStack = AmplifierStack(),
    /** 五谷丰登自己的当前倍率：叠加状态行用它算出「相加再减 1」后的结果。 */
    amplifierStackSelfValue: Double? = null,
    onAmplifierStackChange: (AmplifierStack) -> Unit = {},
    onOpenAmplifierStackService: (AmplifierCategory, String, Int) -> Unit = { _, _, _ -> },
    onToggle: (String, Boolean) -> Unit,
    onOpenCookery: (String) -> Unit,
    onDismissRequest: () -> Unit,
    title: String = "售后服务",
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 组顺序按来源顺序（先食神谱、后图鉴）：groupBy 用的是 LinkedHashMap。
    // 嵌套弹层只留攻击力相关的条目（体力、冷却、攻速在那里没有意义）。
    val groups = remember(sources, attackSourcesOnly) {
        sources.filter { !attackSourcesOnly || it.affectsAttack }.groupBy { it.group }
    }
    // 品阶小节只在融合卡的品阶有可调开关 / 滑杆时出现：火炉菠萝面包的攻击力行直接在
    // 品阶表里现算，没有开关可调，售后服务里整段不出品阶（见 [CardFusion.hasServiceItems]）。
    val serviceFusion = fusion?.takeIf { it.hasServiceItems }
    // 公式卡默认收起，展开状态放在弹层层级而不是列表项里：列表项滚出屏幕会被回收，
    // 放进去再滚回来就又收回去了。
    var attackFormulaExpanded by remember { mutableStateOf(false) }
    var attackSpeedFormulaExpanded by remember { mutableStateOf(false) }
    val settings = LocalAppSettings.current
    // 最高高度比例：默认半屏，弹层里都是逐条开关，铺满整屏反而把底下的卡片页盖没了；
    // 设置里切成全屏显示时放开到 1f。
    val maxHeightFraction = if (settings.cardServiceSheetHeightMode == CardServiceSheetHeightMode.Full) 1f else 0.5f
    AppBottomSheet(
        show = show,
        title = title,
        onDismissRequest = onDismissRequest,
        // 开关项不多，列表拖到尽头继续下滑就收起弹层，省得找关闭按钮。
        enableNestedScroll = true,
        maxHeightFraction = maxHeightFraction,
        // 左右留白交给各小节自己补：横滑的 chip 行要铺到面板两侧，只有 insideMargin 归零才做得到。
        insideMargin = DpSize(0.dp, 0.dp),
    ) {
        if (!showAttackFormula && !showAttackSpeedFormula && !showProductionFormula && groups.isEmpty() &&
            serviceFusion == null && crystal == null && amplifyToggle == null && stackAmplify == null &&
            crossRowBoost == null && amplifierStackSlot == null && goldenSupport == null &&
            !showWeaponGem && carry == null && amplifierSlots.isEmpty()
        ) {
            // 能量喵这类没有食神谱、没有图鉴也没有结晶的卡：说明为什么这里是空的。
            Text(
                text = "这张卡目前没有其它参与计算的项目",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetContentInset)
                    .padding(vertical = 32.dp),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                textAlign = TextAlign.Center,
            )
            return@AppBottomSheet
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            // 左右边距由各小节自己补（本弹层的 insideMargin 归零），这里只留上下。
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
        ) {
            // 版块顺序与攻击力公式一致：品阶 → 档位增幅（叠加/跨行）→ 叠加增幅（元气牛；
            // 五谷丰登的叠加在拐卡自己那一层）→ 食神谱 → 真爱结晶 → 图鉴加成 → 金卡援护
            // → 副武器宝石 → 承载 → 增幅类别 → 其他独立开关。
            // 跟攻击力计算有关的卡，最顶上先给一张公式小抄。
            if (showAttackFormula) {
                item(key = "attackFormula") {
                    FormulaTipsCard(
                        title = AttackFormulaTitle,
                        markdown = AttackFormulaMarkdown,
                        expanded = attackFormulaExpanded,
                        onExpandedChange = { attackFormulaExpanded = it },
                        // 内容区不再有左右边距，公式卡不自带外边距，这里把版心留白补回来。
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SheetContentInset)
                            .padding(bottom = SheetCardBottomPadding),
                    )
                }
            }
            // 攻速按帧算，与攻击力公式不是同一套口径，单独一张公式卡跟在后面。
            if (showAttackSpeedFormula) {
                item(key = "attackSpeedFormula") {
                    FormulaTipsCard(
                        title = AttackSpeedTitle,
                        markdown = AttackSpeedMarkdown,
                        expanded = attackSpeedFormulaExpanded,
                        onExpandedChange = { attackSpeedFormulaExpanded = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = SheetContentInset)
                            .padding(bottom = SheetCardBottomPadding),
                    )
                }
            }
            // 产火走「固定加值 → 食谱百分比 → 增幅倍率」另一条链条，再单列一张小抄。
            if (showProductionFormula) {
                item(key = "productionFormula") {
                    TipsCard(
                        tips = ProductionFormulaTips,
                        outerPadding = PaddingValues(
                            start = SheetContentInset,
                            end = SheetContentInset,
                            bottom = SheetCardBottomPadding,
                        ),
                    )
                }
            }
            if (serviceFusion != null) {
                item(key = "tierTitle") {
                    SmallTitle(text = "品阶", insideMargin = SheetSectionTitleMargin)
                }
                item(key = "tierCard") {
                    FusionCard(
                        fusion = serviceFusion,
                        selection = fusionSelection,
                        onSelectionChange = onFusionSelectionChange,
                    )
                }
                serviceFusion.tips?.let { tips ->
                    item(key = "tierTips") {
                        TipsCard(
                            tips = tips,
                            outerPadding = PaddingValues(
                                start = SheetContentInset,
                                end = SheetContentInset,
                                bottom = SheetCardBottomPadding,
                            ),
                        )
                    }
                }
            }
            if (crossRowBoost != null) {
                // 档位增幅乘在基础攻击力上，排在食神谱之前：欧若拉神使的「跨行增幅」、
                // 弗雷神使与塔利亚神使的「叠加增幅」选星级表用哪一行倍率；里格神使 /
                // 赫斯提亚神使 / 雪球兔的「叠加增幅」只给增幅攻击力里补出的那一列乘倍率。
                item(key = "crossRowBoostTitle") {
                    SmallTitle(text = crossRowBoost.section, insideMargin = SheetSectionTitleMargin)
                }
                item(key = "crossRowBoostCard") {
                    CrossRowBoostCard(
                        boost = crossRowBoost,
                        enabled = crossRowBoostEnabled,
                        onEnabledChange = onCrossRowBoostChange,
                    )
                }
            }
            if (amplifierStackSlot != null) {
                // 五谷丰登一转 / 二转的「叠加增幅」：第二张五向增幅卡的倍率与自己的倍率
                // 相加后再减 1。布局与拐卡小节完全一致（状态行、chip 行、星级滑杆）。
                item(key = "amplifierStackTitle") {
                    SmallTitle(text = AmplifierStackSection, insideMargin = SheetSectionTitleMargin)
                }
                item(key = "amplifierStackCard") {
                    AmplifierSlotCard(
                        slot = amplifierStackSlot,
                        pick = amplifierStack.pick,
                        // 第二张卡只有一份售后服务选择，按它当前选中的卡 id 索引。
                        services = amplifierStack.pick.cardId?.let {
                            mapOf(it to amplifierStack.adjustment)
                        }.orEmpty(),
                        onPickChange = { pick ->
                            onAmplifierStackChange(
                                amplifierStack.copy(
                                    pick = pick,
                                    // 换到另一张卡时清掉旧卡的售后服务选择。
                                    adjustment = if (pick.cardId == amplifierStack.pick.cardId) {
                                        amplifierStack.adjustment
                                    } else {
                                        AmplifierAdjustment()
                                    },
                                ),
                            )
                        },
                        // 长按选中的第二张卡：再叠一层它自己的售后服务。
                        onOpenService = onOpenAmplifierStackService,
                        // 状态行按「相加再减 1」的叠加口径，直接报叠加后的倍率。
                        stackSelfValue = amplifierStackSelfValue,
                    )
                }
            }
            if (stackAmplify != null) {
                // 叠加增幅乘在基础攻击力上，排在档位增幅之后、食神谱之前。
                item(key = "stackAmplifyTitle") {
                    SmallTitle(text = stackAmplify.section, insideMargin = SheetSectionTitleMargin)
                }
                item(key = "stackAmplifyCard") {
                    StackAmplifyCard(
                        stack = stackAmplify,
                        count = stackCount,
                        onCountChange = onStackCountChange,
                    )
                }
            }
            groups[CookerySourceGroup]?.let { cookerySources ->
                calculationGroup(CookerySourceGroup, cookerySources, enabled, onToggle, onOpenCookery)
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
            groups[CollectionSourceGroup]?.let { collectionSources ->
                calculationGroup(CollectionSourceGroup, collectionSources, enabled, onToggle, onOpenCookery)
            }
            if (goldenSupport != null) {
                item(key = "goldenSupportTitle") {
                    SmallTitle(text = "金卡援护", insideMargin = SheetSectionTitleMargin)
                }
                item(key = "goldenSupportCard") {
                    GoldenSupportCard(
                        goldenSupport = goldenSupport,
                        // 产能卡的援护加在火苗单值上，其余卡加在总攻击力上。
                        amountTitle = if (amplifierSlots.any { it.category == AmplifierCategory.Production }) {
                            "火苗单值提升"
                        } else {
                            "攻击力提升"
                        },
                        selection = goldenSupportSelection,
                        onSelectionChange = onGoldenSupportSelectionChange,
                    )
                }
            }
            if (showWeaponGem) {
                // 副武器增伤宝石：房主、房客各一节，倍率乘在总攻击力上（金卡援护之后、承载之前）。
                // 双人叠加时先房主、后房客，为倍乘关系；同一把副武器的两颗宝石逐颗连乘。
                WeaponGemSide.entries.forEach { side ->
                    item(key = "weaponGemTitle-${side.name}") {
                        SmallTitle(text = side.sectionTitle, insideMargin = SheetSectionTitleMargin)
                    }
                    item(key = "weaponGemCard-${side.name}") {
                        WeaponGemSlotCard(
                            pick = weaponGem.pickOf(side),
                            combinedMultiplier = weaponGem.multiplier,
                            onPickChange = { pick -> onWeaponGemChange(weaponGem.withPick(side, pick)) },
                        )
                    }
                }
            }
            if (carry != null) {
                item(key = "carryTitle") {
                    SmallTitle(text = "承载", insideMargin = SheetSectionTitleMargin)
                }
                item(key = "carryCard") {
                    CarryCard(
                        carry = carry,
                        selection = carrySelection,
                        attack = carryAttack,
                        onSelectionChange = onCarrySelectionChange,
                        onOpenService = onOpenCarryService,
                    )
                }
            }
            if (amplifierSlots.isNotEmpty()) {
                // 每类增幅自成一节：类别名做小标题，槽位按公式顺序排（名单类 → 反弹 → 子弹类 → 全能）。
                // 盖亚神使 / 导弹蛇的投掷增幅卡与追踪增幅卡并进同一个槽位（小标题「投掷增幅&追踪增幅」）：
                // 同一排 chip 单选，游戏里只取倍率最高的一张，选哪枚就按那枚的类别落进公式。
                // 一个槽位一列三张卡，状态、chip 行、星级滑杆各占一张。
                amplifierSlots.inFormulaOrder().forEach { slot ->
                    item(key = "amplifierSectionTitle-${slot.category.name}") {
                        SmallTitle(text = slot.sectionTitle, insideMargin = SheetSectionTitleMargin)
                    }
                    item(key = "amplifierSlot-${slot.category.name}") {
                        AmplifierSlotCard(
                            slot = slot,
                            pick = amplifierSelection.pickAt(slot.category),
                            services = amplifierServices,
                            onPickChange = { pick ->
                                onAmplifierSelectionChange(amplifierSelection.withPick(slot.category, pick))
                            },
                            // 长按选中的拐卡：用同一套弹层调它自己的售后服务。
                            onOpenService = onOpenAmplifierService,
                        )
                    }
                }
            }
            // 其他独立开关（如阿斯特神使的「四转攻击力提升」）排在最后。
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
            // 来源里如果有未预置的分组，跟在最后，不至于悄悄漏掉。
            groups.forEach { (group, groupSources) ->
                if (group != CookerySourceGroup && group != CollectionSourceGroup) {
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
                .padding(horizontal = SheetContentInset)
                .padding(bottom = SheetCardBottomPadding)
                // 文字行数变化时高度走弹簧过渡。
                .clipToBounds()
                .animateContentSize(animationSpec = SheetCardResizeSpec),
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
                    title = source.switchTitle ?: "启用图鉴加成",
                    summary = source.switchSummary ?: "将自动计算出启用后的数据",
                    checked = source.switchEnabled && source.id in enabled,
                    onCheckedChange = { checked -> onToggle(source.id, checked) },
                    enabled = source.switchEnabled,
                )
            }
        }
    }
}

/**
 * 品阶卡：按这张融合卡的品阶表决定出哪几个开关，再跟一条当前档位的状态行与带档位点的滑杆（I~XVI）。
 *
 * 刺梨烧烤盘有初级 / 灵魂两段附加倍率：先开初级，灵魂开关、状态行与滑杆才出现。
 * 雪芭煮蛋器只有灵魂融合的附加攻击力：灵魂开关直接当闸门，打开后才出滑杆。
 * 热狗耗油双菇与机枪咖啡杯有初级 / 深度 / 灵魂三段按行附加攻击力：逐级解锁——先开初级，
 * 深度融合开关才出现；再开深度融合，灵魂开关才出现。
 * 仙人球海星刺身是初级 / 灵魂两段附加攻击力、深度融合只有展示行：先开初级，灵魂开关才出现。
 * 子母三线酒架只有深度融合附加攻击力：没有第一段开关，深度融合开关直接当闸门，打开后才出滑杆。
 * 葡萄味软糖有两段体力附加（深度融合 / 灵魂融合），第一段是深度融合。
 * 麻辣负离子面包只有灵魂融合按行纯加值的附加攻击力：同样由灵魂开关直接当闸门。
 * 初始全部关、滑杆停在 I 级；关掉闸门时滑杆一起收起，选择回到默认值。
 * 状态行只写这次真的开了的几段（「总附加倍率：X」「附加攻击力：Y」「木盘体力附加：Z」）。
 */
@Composable
private fun FusionCard(
    fusion: CardFusion,
    selection: FusionSelection,
    onSelectionChange: (FusionSelection) -> Unit,
) {
    // 第一段：初级融合附加倍率（刺梨烧烤盘）、初级融合附加攻击力（热狗耗油双菇 / 机枪咖啡杯 /
    // 仙人球海星刺身）或深度融合附加体力（葡萄味软糖）。
    val hasFirstStage = fusion.hasPrimaryAmplify || fusion.hasPrimaryAttack || fusion.hasDeepHealth
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SheetContentInset)
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        if (hasFirstStage) {
            SwitchPreference(
                title = fusionStageTitle(fusion, firstStage = true),
                summary = "将自动计算出启用后的数据",
                checked = selection.primaryEnabled,
                onCheckedChange = { checked ->
                    onSelectionChange(if (checked) selection.copy(primaryEnabled = true) else FusionSelection())
                },
            )
        }
        // 深度融合段的按行附加攻击力（热狗耗油双菇 / 机枪咖啡杯 / 子母三线酒架）：
        // 有第一段的卡先开初级才出现；没有第一段的卡（子母三线酒架）直接出现。
        // 关掉它时把灵魂段一起复位（灵魂融合建立在深度融合之上）。
        if (fusion.hasDeepAttack) {
            AnimatedVisibility(
                visible = !hasFirstStage || selection.primaryEnabled,
                enter = SheetRevealEnter,
                exit = SheetRevealExit,
            ) {
                SwitchPreference(
                    title = "启用深度融合附加攻击力",
                    summary = "将自动计算出启用后的数据",
                    checked = selection.deepEnabled,
                    onCheckedChange = { checked ->
                        onSelectionChange(
                            selection.copy(
                                deepEnabled = checked,
                                soulEnabled = if (checked) selection.soulEnabled else false,
                            ),
                        )
                    },
                )
            }
        }
        if (fusion.hasSoulAmplify || fusion.hasSoulAttack || fusion.hasSoulAirAttack ||
            fusion.hasSoulSingleAttack || fusion.hasSoulRowAttack || fusion.hasSoulHealth
        ) {
            // 有第一段的卡先开第一段才轮到灵魂开关；有深度段的卡（热狗耗油双菇）
            // 还要再开深度融合；只有灵魂段的卡直接出开关。
            AnimatedVisibility(
                visible = (!hasFirstStage || selection.primaryEnabled) &&
                    (!fusion.hasDeepAttack || selection.deepEnabled),
                enter = SheetRevealEnter,
                exit = SheetRevealExit,
            ) {
                SwitchPreference(
                    title = fusionStageTitle(fusion, firstStage = false),
                    summary = "将自动计算出启用后的数据",
                    checked = selection.soulEnabled,
                    onCheckedChange = { checked -> onSelectionChange(selection.copy(soulEnabled = checked)) },
                )
            }
        }
        AnimatedVisibility(
            visible = selection.primaryEnabled || selection.deepEnabled || selection.soulEnabled,
            enter = SheetRevealEnter,
            exit = SheetRevealExit,
        ) {
            SliderPreference(
                value = selection.level.toFloat(),
                onValueChange = { value -> onSelectionChange(selection.copy(level = value.roundToInt())) },
                // 高度过渡只挂在滑杆自身上：外层卡片再挂 animateContentSize 会和这里的展开动画两级追帧。
                modifier = Modifier
                    .clipToBounds()
                    .animateContentSize(animationSpec = SheetCardResizeSpec),
                // 状态行直接当滑杆标题：与滑杆同属一个组件，间距最紧凑。
                title = "当前品阶：${tierNumeral(selection.level)}，${fusionActiveText(fusion, selection)}",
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

/**
 * 品阶开关的标题：「启用」后面接这张卡在这一段真的有的几项。
 *
 * 第一段是初级融合附加倍率 / 初级融合附加攻击力 / 深度融合附加体力，
 * 第二段是灵魂融合的附加倍率 / 附加攻击力（按行、不分行与麻辣负离子面包的
 * 按行纯加值都算）/ 附加体力；
 * 一张卡同时有好几项时用「与」拼起来（「启用灵魂融合附加倍率与附加体力」）。
 * 深度融合段的按行附加攻击力（热狗耗油双菇 / 机枪咖啡杯 / 子母三线酒架）有单独的开关，不走这里。
 */
internal fun fusionStageTitle(fusion: CardFusion, firstStage: Boolean): String = "启用" + buildList {
    if (firstStage) {
        if (fusion.hasPrimaryAmplify) add("初级融合附加倍率")
        if (fusion.hasPrimaryAttack) add("初级融合附加攻击力")
        if (fusion.hasDeepHealth) add("深度融合附加体力")
    } else {
        if (fusion.hasSoulAmplify) add("灵魂融合附加倍率")
        if (fusion.hasSoulAttack || fusion.hasSoulAirAttack || fusion.hasSoulSingleAttack ||
            fusion.hasSoulRowAttack
        ) {
            add("灵魂融合附加攻击力")
        }
        if (fusion.hasSoulHealth) add("灵魂融合附加体力")
    }
}.joinToString("与")

/** 品阶状态行里当前生效的几段数值：只列这次真的开了的。 */
internal fun fusionActiveText(fusion: CardFusion, selection: FusionSelection): String = buildList {
    if (fusion.hasPrimaryAmplify) add("总附加倍率：${formatStatNumber(fusion.amplifyAt(selection))}")
    // 分行附加攻击力按行逐条列：热狗耗油双菇是「对地附加攻击力：X，对空附加攻击力：Y」；
    // 机枪咖啡杯、仙人球海星刺身与子母三线酒架只有一行，各段按开关相加后写成「附加攻击力：X」。
    if ((fusion.hasPrimaryAttack && selection.primaryEnabled) ||
        (fusion.hasDeepAttack && selection.deepEnabled)
    ) {
        fusion.primaryAttackAt(selection).forEach { (row, value) ->
            add("${row.removeSuffix("攻击力")}附加攻击力：${formatStatNumber(value)}")
        }
    }
    if (fusion.hasSoulAttack && selection.soulEnabled) {
        add("附加攻击力：${formatStatNumber(fusion.attackAt(selection))}")
    }
    // 灵魂融合按行纯加值（麻辣负离子面包）：链接 / 电流附加逐行报数，
    // 写成「链接附加攻击力：X，电流附加攻击力：Y」。
    if (fusion.hasSoulRowAttack && selection.soulEnabled) {
        fusion.soulRowAttackAt(selection).forEach { (row, value) ->
            add("${row.removeSuffix("攻击力")}附加攻击力：${formatStatNumber(value)}")
        }
    }
    // 体力附加按路逐条列当前档位的合计：深度融合与灵魂融合两段会在同一个数里加起来。
    fusion.healthKinds.forEach { kind ->
        add("${kind.label}体力附加：${formatStatNumber(fusion.healthAt(selection, kind))}")
    }
}.joinToString("，")

/**
 * 真爱结晶卡：结晶说明 + 开关 + 带档位点的滑杆（0~16）。
 *
 * 开关默认关、滑杆停在 0 级；关掉时整段收起，选择回到默认值。
 * 当前等级状态行是滑杆的标题，与品阶卡同一套间距。
 * 结晶选出来的增幅倍率与品阶附加倍率同口径，叠在星级倍率表上。
 * 不参与计算的结晶（[CardCrystal.enabled] 为 false：巧克力大炮游戏内实测不生效，
 * 蛋蛋兔没有攻击力星级表）开关固定禁用，
 * 标题与摘要换成数据里写的不可用文案，滑杆收起，也不参与任何计算。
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
            .padding(horizontal = SheetContentInset)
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
            title = crystal.switchTitle,
            summary = crystal.switchSummary,
            checked = crystal.enabled && selection.enabled,
            onCheckedChange = { checked -> onSelectionChange(selection.copy(enabled = checked)) },
            enabled = crystal.enabled,
        )
        AnimatedVisibility(
            visible = crystal.enabled && selection.enabled,
            enter = SheetRevealEnter,
            exit = SheetRevealExit,
        ) {
            Column {
                SliderPreference(
                    value = selection.level.toFloat(),
                    onValueChange = { value -> onSelectionChange(selection.copy(level = value.roundToInt())) },
                    // 高度过渡只挂在滑杆自身上：外层卡片再挂 animateContentSize 会和这里的展开动画两级追帧。
                    modifier = Modifier
                        .clipToBounds()
                        .animateContentSize(animationSpec = SheetCardResizeSpec),
                    // 状态行直接当滑杆标题：与滑杆同属一个组件，间距最紧凑。
                    title = "当前等级：${selection.level}，${crystal.kind.label}提升：" +
                        crystalLevelValueText(crystal, selection.level),
                    enabled = crystal.enabled,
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
internal fun crystalLevelValueText(crystal: CardCrystal, level: Int): String {
    val value = formatStatNumber(crystal.valueAt(level))
    return if (crystal.kind == CrystalKind.Attack) "${value}倍" else value
}

/**
 * 独立开关小节卡：只有一条开关（如阿斯特神使的「四转攻击力提升」）。
 *
 * 打开后把固定加值叠到星级倍率表每一格上，与食神谱、结晶同一口径；
 * 卡片自己的固定规则只给一份文案，不按形态细分。
 */
@Composable
internal fun AmplifyToggleCard(
    toggle: CardAmplifyToggle,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    horizontalPadding: Dp = SheetContentInset,
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .padding(bottom = SheetCardBottomPadding)
            // 文字行数变化时高度走弹簧过渡。
            .clipToBounds()
            .animateContentSize(animationSpec = SheetCardResizeSpec),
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
 * 档位增幅开关卡：只有一条开关（欧若拉神使的「增幅倍率×1.4」、弗雷神使的「增幅倍率×3」、
 * 里格神使 / 赫斯提亚神使 / 雪球兔的「攻击力×1.45 / ×1.5 / ×1.64」）。
 *
 * 拐卡打开后改用星级表的叠满行（「终转×1.4」「终转叠加两次」），关闭退回「四转倍率」；
 * 攻击卡打开后只给增幅攻击力里补出的「四转/终转」「终转」「一转」列乘倍率，列本身常驻展示。
 * 与其它独立开关一样只给一份文案，不按形态细分（拐卡这一节本来就只在终转形态出现）。
 */
@Composable
internal fun CrossRowBoostCard(
    boost: CardCrossRowBoost,
    enabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    horizontalPadding: Dp = SheetContentInset,
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .padding(bottom = SheetCardBottomPadding)
            // 文字行数变化时高度走弹簧过渡。
            .clipToBounds()
            .animateContentSize(animationSpec = SheetCardResizeSpec),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        SwitchPreference(
            title = boost.title,
            summary = boost.summary,
            checked = enabled,
            onCheckedChange = onEnabledChange,
        )
    }
}

/**
 * 叠加增幅卡：说明 + 只数滑杆（1~maxCount），没有开关。
 *
 * 目前只有元气牛用：任何形态都参与叠加，场上每多 1 只同类卡伤害提升一次；
 * 滑杆停在 1 只时系数 ×1，等价于场上只有这一张。状态行写只数与当前系数，
 * 直接做滑杆标题（与结晶卡同一套间距）。存档里的只数可能超出当前卡数据的上限，
 * 显示与滑杆都夹在 `1..maxCount`。
 * 游戏内一定会放满的自身叠加（雪球兔）不做滑杆，改用 [CrossRowBoostCard] 的开关。
 */
@Composable
internal fun StackAmplifyCard(
    stack: CardStackAmplify,
    count: Int,
    onCountChange: (Int) -> Unit,
    horizontalPadding: Dp = SheetContentInset,
) {
    val current = count.coerceIn(1, stack.maxCount)
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .padding(bottom = SheetCardBottomPadding)
            // 文字行数变化时高度走弹簧过渡。
            .clipToBounds()
            .animateContentSize(animationSpec = SheetCardResizeSpec),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        BasicComponent(
            // 纯展示项：与结晶卡一样只补点按阴影，不挂点击语义。
            modifier = Modifier.pressable(
                interactionSource = null,
                indication = LocalIndication.current,
            ),
            title = stack.title,
            summary = stack.summary,
        )
        SliderPreference(
            value = current.toFloat(),
            onValueChange = { value -> onCountChange(value.roundToInt()) },
            // 状态行直接当滑杆标题：当前只数与叠出来的攻击力系数。
            title = "当前场上：${current} 只，攻击力×${formatStatNumber(stack.scaleAt(current))}",
            valueRange = 1f..stack.maxCount.toFloat(),
            // 1~maxCount 共 maxCount 档：两端之外再插 maxCount-2 个离散档位。
            steps = stack.maxCount - 2,
            showKeyPoints = true,
            keyPoints = (1..stack.maxCount).map { it.toFloat() },
        )
    }
}

/**
 * 拐卡槽位：三张独立的卡从上到下一列——当前选中的拐卡与倍率、可横滑的形态 chip 行、拐卡星级滑杆。
 * 增幅类别名由上一层的 [SmallTitle] 承载，顶部卡里不重复。
 *
 * 不合成一张大卡：轻透磨砂下弹层内容卡（[sheetCardColor]）与 chip 同取 secondaryContainer，
 * chip 叠在大卡里两层同色，边界就看不出来了；拆开后 chip 直接排在弹层底上，一枚一枚各自成卡。
 *
 * 一个槽位就是「这张卡能吃的一类增幅」（平射 / 五向 / 全能 / 反弹），chip 行把这一类里的
 * 全部拐卡的可用形态平铺出来（左图右文：卡名 + 形态）：玩家直接按自己手里
 * 那张卡的样子点，不用先选卡再选形态。槽位限定了形态的拐卡（丰饶神三转起才能增幅
 * 多向类卡）只列可增幅的那几种，更早的形态不给选。
 *
 * 同类互斥（游戏里同时出现只取倍率大的那张），所以一个槽位只能选一枚；不同类别互相独立，
 * 平射与五向可以同时挂。倍率按形态向下对应（见 `rowAtStage`）——只有「不转」「二转」
 * 两行倍率的卡，点一转形态也用不转倍率。
 *
 * chip 行的第一个是「不选」：清掉这一路的选择，攻击力表就只剩裸增幅攻击力那一列。
 *
 * 弹层重新打开时，chip 行会把已选中的那枚摆到视口正中（只在首次布局时定位一次，直接设
 * 滚动量、不带动画）：选过之后再进来不用从最左侧一路滑过去找，也不会看到一段自动滑动的过程。
 *
 * 长按选中的 chip 打开这张拐卡的「售后服务」（[onOpenService]）：传本槽位的增幅类别、
 * 卡 id 与这枚 chip 的形态下标，弹层标题跟着形态走；拐卡的食神谱、品阶、结晶、独立开关
 * 与跨行增幅开关会改它给出的倍率，改完直接叠到这一档上，与星级表同一套口径。
 *
 * 拐卡的倍率跟着自己的星级走，滑杆默认停在 0 星；金卡拐卡可拖到 Max / Ultra，
 * 普通卡只到 16 星。换到被上限规则归零的格子时，状态行直接写「不生效」而不是显示 0 倍
 * ——0 倍会把整条攻击力乘没。
 *
 * 叠加增幅小节（五谷丰登）复用同一套布局，只多一个 [stackSelfValue]：传入后状态行
 * 按「两张卡倍率相加再减 1」的口径，直接报叠加后的倍率。
 * 五谷丰登一转 / 二转作为拐卡出现在普通槽位里时，状态行也自动把「叠加增幅」选的
 * 第二张卡算进来（见 [stackedGrainHarvestValue]），与小节里那句互补：小节从第二张卡的角度写算式，
 * 槽位从五谷的角度报叠加后的总和。
 *
 * 投掷 / 追踪合并槽（盖亚神使、导弹蛇）沿用同一套布局：两类候选并进同一个槽位、同一排 chip
 * 单选，选中候选按自己的类别进公式（投掷进子弹类、追踪进名单类）。
 *
 * 固定倍率拐卡（防萤草灯笼二转，[AmplifierRef.fixedValue] 非 null）只列生效的转职形态：
 * 选中后隐藏底部拐卡星级卡片（倍率固定 ×1.3，不看星级也不叠拐卡自身加成），
 * 长按也不打开嵌套售后服务。
 */
@Composable
private fun AmplifierSlotCard(
    slot: AmplifierSlot,
    pick: AmplifierPick,
    services: Map<String, AmplifierAdjustment>,
    onPickChange: (AmplifierPick) -> Unit,
    onOpenService: (AmplifierCategory, String, Int) -> Unit,
    /**
     * 叠加增幅小节里第一张卡（五谷丰登）的当前倍率：非 null 时状态行换成
     * 「相加再减 1」的叠加口径，直接报叠加后的结果。
     */
    stackSelfValue: Double? = null,
) {
    // 拐卡自己的售后服务算出来的加值：长按调完直接作用在这一档上。
    val bonus = remember(pick.cardId, services) {
        val cardId = pick.cardId ?: return@remember 0.0
        CardLibrary.cardOf(cardId)?.amplifierBonus(services[cardId] ?: AmplifierAdjustment()) ?: 0.0
    }
    // 当前选中的拐卡与它在这一形态、这一星的数值；没选、或这一档被上限归零时为 null。
    val selectedRef = slot.selectedRef(pick)
    // 固定倍率拐卡（防萤草灯笼二转）：没有星级曲线，隐藏拐卡星级卡片，也不接长按售后服务。
    val fixed = selectedRef?.fixedValue != null
    val current = remember(pick, bonus, selectedRef) {
        selectedRef?.let { ref -> amplifierValue(ref, pick, bonus) }
    }
    // 五谷丰登一转 / 二转还会把「叠加增幅」的第二张五向增幅卡并进来：外层槽位的状态行
    // 直接报叠加后的倍率，与攻击力表里那一路的数值同一口径。
    // 叠加小节自己（stackSelfValue 非 null）不重复算，避免嵌套叠加。
    val ownStack = pick.cardId?.let { services[it]?.stack }
    val stackResult = remember(pick, current, ownStack, stackSelfValue) {
        if (stackSelfValue != null) return@remember null
        val card = pick.cardId?.let { CardLibrary.cardOf(it) } ?: return@remember null
        card.stackedGrainHarvestValue(pick, current ?: return@remember null, ownStack)
    }
    // 星级档数跟着选中的拐卡走：金卡多出 Max / Ultra 两档，没选时按普通卡算。
    val starCount = remember(pick.cardId) {
        pick.cardId?.let { CardLibrary.cardOf(it)?.starLevelCount } ?: StarLevel.Standard.size
    }
    val chipScrollState = rememberScrollState()
    // chip 行视口宽度（Row 是 fillMaxWidth，宽度就是可视区宽），居中换算要用。
    var chipViewportWidth by remember { mutableIntStateOf(0) }
    // 选中 chip 中心在内容行里的位置（加回了滚动量，换算成内容里的静态坐标）。
    var selectedChipCenter by remember { mutableStateOf<Float?>(null) }
    // chip 行从最左端起步：视口宽与选中 chip 中心都量到后，把它的中心对准视口正中。
    // 直接改滚动量、不带动画，且在布局回调里同步执行——chip 行刚出现在画面里的那一帧
    // 就已经是居中的，不会先闪一下左端再跳过去。两个 onGloballyPositioned 谁先回调
    // 都行，后到的那个把定位补上。
    var restoreSelection by remember { mutableStateOf(pick.cardId != null) }
    fun restoreChipPosition() {
        if (!restoreSelection) return
        val center = selectedChipCenter ?: return
        val viewport = chipViewportWidth
        if (viewport <= 0) return
        restoreSelection = false
        val target = (center - viewport / 2f).roundToInt().coerceIn(0, chipScrollState.maxValue)
        chipScrollState.dispatchRawDelta((target - chipScrollState.value).toFloat())
    }
    Column {
        // 顶部卡：当前选中的拐卡与倍率。类别名已经由外面的小标题承载，这里只写状态。
        // 状态行的文字行数会随星级与叠加变化，卡片高度跟着走弹簧过渡。
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SheetContentInset)
                .padding(bottom = SheetCardBottomPadding)
                .clipToBounds()
                .animateContentSize(animationSpec = SheetCardResizeSpec),
            cornerRadius = 20.dp,
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
        ) {
            BasicComponent(
                // 纯展示项：与图鉴加成卡一样只补点按阴影，不挂点击语义。
                modifier = Modifier.pressable(
                    interactionSource = null,
                    indication = LocalIndication.current,
                ),
                title = when {
                    stackSelfValue != null ->
                        stackedAmplifierStateText(slot, pick, bonus, current, stackSelfValue)
                    stackResult != null -> stackedSlotStateText(
                        slot = slot,
                        pick = pick,
                        bonus = bonus,
                        current = current,
                        stack = stackResult,
                        stackPick = ownStack?.pick,
                    )
                    else -> amplifierStateText(slot, pick, bonus, current)
                },
            )
        }
        // 中部：形态 chip 横排（每枚 chip 自己就是卡，不再套一层大卡）。
        // 本弹层的 insideMargin 归零，整排自然铺到面板两侧；首尾再补上同样的内容留白，
        // 滑到两端时第一枚 / 最后一枚 chip 正好与上面的卡片左右对齐。
        // 每张候选卡的每个形态各一枚，平射一类有二十多枚，整排横滑；桌面端摸不到
        // 触摸拖拽，由 [desktopHorizontalScroll] 补鼠标拖动与竖向滚轮。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                // 视口宽度要在 horizontalScroll 外面量：里面量到的是整排内容的宽度。
                .onGloballyPositioned {
                    chipViewportWidth = it.size.width
                    restoreChipPosition()
                }
                .padding(bottom = SheetCardBottomPadding)
                .desktopHorizontalScroll(chipScrollState)
                .horizontalScroll(chipScrollState)
                .padding(horizontal = SheetContentInset),
            horizontalArrangement = Arrangement.spacedBy(AmplifierChipGap),
        ) {
            AmplifierChip(
                image = PlaceholderCardImage,
                title = NoAmplifierLabel,
                summary = NoAmplifierSummary,
                selected = pick.cardId == null,
                // 换成不选时保留星级：再挂回来后不用重新拖一遍。
                onClick = { onPickChange(AmplifierPick(star = pick.star)) },
            )
            slot.candidates.forEach { ref ->
                val card = CardLibrary.cardOf(ref.cardId) ?: return@forEach
                // 槽位限定了形态的拐卡（丰饶神三转起才能增幅多向类卡）：更早的形态不列。
                val allowedForms = ref.allowedFormIndices(card)
                val selectedFormIndex = pick.formIndex ?: card.forms.lastIndex
                card.forms.forEachIndexed { index, form ->
                    if (index !in allowedForms) return@forEachIndexed
                    val selected = ref.cardId == pick.cardId && index == selectedFormIndex
                    AmplifierChip(
                        image = form.image,
                        title = form.name,
                        // 第二行：转职阶段写「一转形态」「终转形态」，融合卡直接用「深度融合」这类原名。
                        summary = form.stage.formText,
                        selected = selected,
                        onClick = {
                            onPickChange(
                                pick.copy(
                                    cardId = ref.cardId,
                                    formIndex = index,
                                    // 换到普通卡时把金卡专属的 Max / Ultra 档收回到 16 星。
                                    star = pick.star.coerceIn(0, card.starLevelCount - 1),
                                ),
                            )
                        },
                        // 只有选中的那枚才有可调的倍率：没选中的不接长按。
                        // 固定倍率拐卡没有自身倍率可调，不接长按售后服务。
                        // 长按带上这枚 chip 的形态下标，弹层标题才和选中的形态对得上。
                        onLongPress = if (selected && ref.fixedValue == null) {
                            { onOpenService(slot.category, ref.cardId, index) }
                        } else {
                            null
                        },
                        // 打开弹层时把当前选中的这枚摆到正中央：只定位一次，之后
                        // 用户自己滑动或换选都不打扰。
                        modifier = if (selected) {
                            Modifier.onGloballyPositioned { coordinates ->
                                // positionInParent 会随横滚平移，加回当前滚动量换算成内容里的
                                // 静态位置；首次回调时滚动量为 0，加不加都一样。
                                selectedChipCenter = coordinates.positionInParent().x +
                                    chipScrollState.value +
                                    coordinates.size.width / 2f
                                restoreChipPosition()
                            }
                        } else {
                            Modifier
                        },
                    )
                }
            }
        }
        // 底部卡：拐卡星级滑杆。固定倍率拐卡没有星级曲线，整张卡隐藏。
        AnimatedVisibility(
            visible = !fixed,
            enter = SheetRevealEnter,
            exit = SheetRevealExit,
        ) {
            AppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SheetContentInset)
                    .padding(bottom = SheetCardBottomPadding)
                    .clipToBounds()
                    .animateContentSize(animationSpec = SheetCardResizeSpec),
                cornerRadius = 20.dp,
                colors = CardDefaults.defaultColors(color = sheetCardColor()),
            ) {
                SliderPreference(
                    value = pick.star.toFloat(),
                    onValueChange = { value -> onPickChange(pick.copy(star = value.roundToInt())) },
                    title = "拐卡星级",
                    // 不选拐卡时滑杆禁用。
                    enabled = pick.cardId != null,
                    valueRange = 0f..(starCount - 1).toFloat(),
                    // 两端之外再插 count - 2 个离散档位：普通卡 17 档，金卡 19 档。
                    steps = starCount - 2,
                    // 每档画一个点：金卡末两点即 Max / Ultra。
                    showKeyPoints = true,
                    keyPoints = (0 until starCount).map { it.toFloat() },
                )
            }
        }
    }
}

/**
 * 副武器槽位（房主 / 房客各一节）：三部分从上到下——当前增幅倍率、可横滑的副武器 chip 行、
 * 选中副武器后每颗增伤宝石一张调参卡。版块名由上一层的 [SmallTitle] 承载，顶部卡里不重复。
 *
 * chip 行仿照 [AmplifierSlotCard]：第一枚是「不选」，后面平铺四把能提供增伤宝石的副武器
 * （诸神之盾 → 永恒之源、主宰之盾 → 神护之眼、荆棘玫瑰 → 玫瑰之护 + 玫瑰之心、
 * 国王披萨盾 → 泡椒宝石），左图右文、单选一把。换选时保留各颗宝石上一次调好的
 * 等级 / 携带 / 内外圈（按宝石存，不按副武器存），换回来不用重新调。
 *
 * 荆棘玫瑰有两颗可同时携带的增伤宝石，各自一张卡、各自携带开关与滑杆，逐颗连乘进倍率；
 * 带外圈衰减的宝石（永恒之源、神护之眼、玫瑰之护）多一条「位于外圈」开关。
 *
 * 顶部状态行报这一侧副武器增伤宝石的倍率；双人组队时若另一侧也带了增伤宝石，
 * 摘要里再补上房主 × 房客合并后的总倍率，与攻击力公式里实乘上的倍率同口径。
 *
 * 弹层重新打开时与拐卡槽位一样，把当前选中的副武器摆到视口正中（只首次定位一次，不带动画）。
 * 选中的每颗增伤宝石各自一张卡，出现 / 收起按宝石逐颗独立过渡（换选副武器时离开的卡片也会收起）。
 */
@Composable
private fun WeaponGemSlotCard(
    pick: WeaponGemPick,
    combinedMultiplier: Double,
    onPickChange: (WeaponGemPick) -> Unit,
) {
    val chipScrollState = rememberScrollState()
    // chip 行视口宽度（Row 是 fillMaxWidth，宽度就是可视区宽），居中换算要用。
    var chipViewportWidth by remember { mutableIntStateOf(0) }
    // 选中 chip 中心在内容行里的位置（加回了滚动量，换算成内容里的静态坐标）。
    var selectedChipCenter by remember { mutableStateOf<Float?>(null) }
    // chip 行从最左端起步：视口宽与选中 chip 中心都量到后，把它的中心对准视口正中。
    var restoreSelection by remember { mutableStateOf(pick.weapon != null) }
    fun restoreChipPosition() {
        if (!restoreSelection) return
        val center = selectedChipCenter ?: return
        val viewport = chipViewportWidth
        if (viewport <= 0) return
        restoreSelection = false
        val target = (center - viewport / 2f).roundToInt().coerceIn(0, chipScrollState.maxValue)
        chipScrollState.dispatchRawDelta((target - chipScrollState.value).toFloat())
    }
    Column {
        // 顶部卡：这一侧副武器增伤宝石的倍率与逐颗明细。
        // 状态行与摘要的文字行数会随选中的副武器与宝石等级变化，卡片高度跟着走弹簧过渡。
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = SheetContentInset)
                .padding(bottom = SheetCardBottomPadding)
                .clipToBounds()
                .animateContentSize(animationSpec = SheetCardResizeSpec),
            cornerRadius = 20.dp,
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
        ) {
            BasicComponent(
                // 纯展示项：与金卡援护卡一样只补点按阴影，不挂点击语义。
                modifier = Modifier.pressable(
                    interactionSource = null,
                    indication = LocalIndication.current,
                ),
                title = weaponGemStateText(pick),
                summary = weaponGemStateSummary(pick, combinedMultiplier),
            )
        }
        // 中部：副武器 chip 横排（每枚 chip 自己就是卡，不再套一层大卡）。
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned {
                    chipViewportWidth = it.size.width
                    restoreChipPosition()
                }
                .padding(bottom = SheetCardBottomPadding)
                .desktopHorizontalScroll(chipScrollState)
                .horizontalScroll(chipScrollState)
                .padding(horizontal = SheetContentInset),
            horizontalArrangement = Arrangement.spacedBy(AmplifierChipGap),
        ) {
            AmplifierChip(
                image = PlaceholderCardImage,
                title = NoAmplifierLabel,
                summary = NoAmplifierSummary,
                selected = pick.weapon == null,
                // 换成不选时保留各宝石的档位：再选回来不用重新调。
                onClick = { onPickChange(pick.copy(weapon = null)) },
            )
            WeaponGemWeapon.entries.forEach { weapon ->
                val selected = weapon == pick.weapon
                AmplifierChip(
                    image = weapon.image,
                    title = weapon.weaponName,
                    summary = weapon.gems.joinToString("、") { it.gemName },
                    selected = selected,
                    onClick = { onPickChange(pick.copy(weapon = weapon)) },
                    // 打开弹层时把当前选中的这枚摆到正中央：只定位一次。
                    modifier = if (selected) {
                        Modifier.onGloballyPositioned { coordinates ->
                            selectedChipCenter = coordinates.positionInParent().x +
                                chipScrollState.value +
                                coordinates.size.width / 2f
                            restoreChipPosition()
                        }
                    } else {
                        Modifier
                    },
                )
            }
        }
        // 底部：选中副武器的增伤宝石，每颗一张卡（携带开关 + 等级滑杆 + 外圈开关）。
        // 按宝石逐颗挂显隐：取消选中 / 换选副武器时，离开的那颗宝石也有独立的收起动画
        // （整段只套一个 AnimatedVisibility 的话，取消选中的瞬间内容就先变空，没有可收缩的卡片）；
        // 荆棘玫瑰的两颗宝石各自出现 / 收起，互不影响。
        // 收起过程中用上一次可见时的 pick 快照渲染（回调也不接），卡片不会先跳成「未携带」的摘要
        // 再消失；快照只在仍可见时更新，换选副武器时离开的旧卡不会被新选择覆盖。
        val gems = pick.weapon?.gems.orEmpty()
        WeaponGemKind.entries.forEach { gem ->
            val gemVisible = gem in gems
            var exitPick by remember { mutableStateOf(pick) }
            SideEffect { if (gemVisible) exitPick = pick }
            AnimatedVisibility(visible = gemVisible, enter = SheetRevealEnter, exit = SheetRevealExit) {
                WeaponGemGemCard(
                    gem = gem,
                    pick = if (gemVisible) pick else exitPick,
                    // 退出动画期间不接回调，避免对已离开的卡片操作又把选择写回来。
                    onPickChange = if (gemVisible) onPickChange else { _: WeaponGemPick -> },
                )
            }
        }
    }
}

/**
 * 一颗增伤宝石的调参卡：携带开关（左侧挂宝石图）+ 0~15 级滑杆，带外圈衰减的宝石再跟一条「位于外圈」开关。
 *
 * 数据表第一格「无宝石」的基准用「不携带」表达（等级 0 本身仍有增幅）；
 * 关掉携带开关时滑杆与外圈开关禁用但仍显示，不收起，与其它售后卡一致。
 */
@Composable
private fun WeaponGemGemCard(
    gem: WeaponGemKind,
    pick: WeaponGemPick,
    onPickChange: (WeaponGemPick) -> Unit,
) {
    val carried = gem !in pick.uncarried
    val level = pick.levelOf(gem)
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SheetContentInset)
            .padding(bottom = SheetCardBottomPadding)
            // 摘要随内 / 外圈与携带状态变化，文字行数变化时高度走弹簧过渡。
            .clipToBounds()
            .animateContentSize(animationSpec = SheetCardResizeSpec),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        SwitchPreference(
            title = "携带${gem.gemName}",
            summary = weaponGemGemSummary(gem, pick),
            checked = carried,
            onCheckedChange = { checked ->
                onPickChange(
                    pick.copy(uncarried = if (checked) pick.uncarried - gem else pick.uncarried + gem),
                )
            },
            startAction = { WeaponGemThumb(gem = gem) },
        )
        SliderPreference(
            value = level.toFloat(),
            onValueChange = { value ->
                onPickChange(pick.copy(levels = pick.levels + (gem to value.roundToInt())))
            },
            title = "${gem.gemName}等级：Lv$level",
            enabled = carried,
            valueRange = 0f..WeaponGemKind.MaxLevel.toFloat(),
            // 0~15 共 16 档：两端之外再插 14 个离散档位。
            steps = WeaponGemKind.MaxLevel - 1,
            showKeyPoints = true,
            keyPoints = (0..WeaponGemKind.MaxLevel).map { it.toFloat() },
        )
        if (gem.hasOuter) {
            SwitchPreference(
                title = "位于外圈",
                summary = gem.outerSummary.orEmpty(),
                checked = pick.isOuter(gem),
                enabled = carried,
                onCheckedChange = { checked ->
                    onPickChange(pick.copy(outer = if (checked) pick.outer + gem else pick.outer - gem))
                },
            )
        }
    }
}

/**
 * 增伤宝石的缩略图：挂在「携带XX宝石」开关的 startAction 上。
 *
 * 与食神谱缩略图同规格（44dp、右侧 12dp 与标题文字隔开）；页面弹层与导出图共用这一份，
 * 两边的图尺寸与留白保持一致。
 */
@Composable
internal fun WeaponGemThumb(gem: WeaponGemKind) {
    PackImage(
        id = gem.image,
        modifier = Modifier
            .padding(end = 12.dp)
            .size(CookeryThumbSize),
        contentDescription = gem.gemName,
        contentScale = ContentScale.Fit,
    )
}

/**
 * 一枚形态 chip：左边卡图、右边两行文字（卡名 + 转职 / 融合形态），选中时换成 Important 强调色。
 *
 * 两行文字分两级：卡名用卡片自己的 `contentColor`，形态摘要用它的六成
 * （[AppCardSummaryAlpha]）——选中换 Important 底色时两行都跟着卡片配套色走，
 * 摘要始终比卡名淡一档。
 *
 * 宽度按内容自适应：短名字窄、长名字宽，不用统一宽度，名字完整显示不截断。
 *
 * 「不选」选项也用它：[image] 传数据包里的通用卡位图 `card_data_x`，第二行写「不计入」，
 * 与其它 chip 一样两行，一排 chip 的上下缘才齐平。
 *
 * [onLongPress] 只在选中的 chip 上传入：长按打开这张拐卡自己的售后服务；
 * 没选中的形态没有可调的倍率，不给这个手势。
 */
@Composable
internal fun AmplifierChip(
    image: String,
    title: String,
    summary: String,
    selected: Boolean,
    onClick: () -> Unit,
    onLongPress: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val colors = if (selected) {
        accentCardColors()
    } else {
        CardDefaults.defaultColors(color = sheetCardColor())
    }
    AppCard(
        modifier = modifier,
        cornerRadius = 14.dp,
        // 四边同宽 10dp：卡图到卡片左 / 上 / 下三边、文字到右边缘的间距都一样。
        insideMargin = PaddingValues(10.dp),
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
        onLongPress = onLongPress,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PackImage(
                id = image,
                modifier = Modifier.size(width = AmplifierChipImageWidth, height = AmplifierChipImageHeight),
                contentDescription = title,
                contentScale = ContentScale.Fit,
            )
            Spacer(modifier = Modifier.width(AmplifierChipTextGap))
            Column {
                Text(
                    text = title,
                    fontSize = MiuixTheme.textStyles.footnote1.fontSize,
                    color = colors.contentColor,
                    maxLines = 1,
                )
                Text(
                    text = summary,
                    fontSize = MiuixTheme.textStyles.footnote2.fontSize,
                    // 形态摘要用卡片内容色的六成：比卡名淡一档，选中时跟着卡片配套色走。
                    color = colors.contentColor.copy(alpha = AppCardSummaryAlpha),
                    maxLines = 1,
                )
            }
        }
    }
}

/**
 * 拐卡形态 chip 的卡图尺寸：数据包里的卡图是 4:5 的竖版（40×50），
 * 图框按这个比例定宽，Fit 才不会在左右各留一条 4dp 透明带——
 * 图到卡片左 / 上 / 下的间距才都能对上 10dp 的四边内边距。
 */
private val AmplifierChipImageWidth = 32.dp
private val AmplifierChipImageHeight = 40.dp
private val AmplifierChipTextGap = 8.dp
internal val AmplifierChipGap = 8.dp

/** 「不选」chip 的占位图：数据包里的通用卡位图 `card_data_x`。 */
internal const val PlaceholderCardImage = "card_data_x"

/** 「不选」chip 的文案。 */
internal const val NoAmplifierLabel = "不选"

/** 「不选」chip 的第二行：与其它 chip 两行对齐，同时说明这一路不计入。 */
internal const val NoAmplifierSummary = "不计入"

/**
 * 金卡援护卡：当前援护加值 + 两把技能等级滑杆。
 *
 * 援护加值由两张原材料卡的技能等级共同决定，第一行直接写「[amountTitle]：XX」——
 * 产能卡写「火苗单值提升」，攻击卡写「攻击力提升」；
 * 完整的数据表（CSV 的 `support_2` 是 9×9 的表）不铺给用户看，滑杆拖到几级就看几级的加值。
 *
 * 两把滑杆的标题取 `support_1` 的两条轴说明（如「天秤座技能等级」），拖动即改公式里
 * 金卡援护那一段的固定加值。
 */
@Composable
internal fun GoldenSupportCard(
    goldenSupport: CardGoldenSupport,
    amountTitle: String,
    selection: GoldenSupportSelection,
    onSelectionChange: (GoldenSupportSelection) -> Unit,
    horizontalPadding: Dp = SheetContentInset,
) {
    val value = goldenSupport.valueAt(selection.horizontal, selection.vertical)
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .padding(bottom = SheetCardBottomPadding)
            // 文字行数变化时高度走弹簧过渡。
            .clipToBounds()
            .animateContentSize(animationSpec = SheetCardResizeSpec),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        BasicComponent(
            // 纯展示项：与图鉴加成卡一样只补点按阴影，不挂点击语义。
            modifier = Modifier.pressable(
                interactionSource = null,
                indication = LocalIndication.current,
            ),
            title = "$amountTitle：${formatStatNumber(value)}",
        )
        GoldenSupportSlider(
            label = goldenSupport.horizontalLabel,
            level = selection.horizontal,
            maxLevel = goldenSupport.maxLevel,
            onLevelChange = { level -> onSelectionChange(selection.copy(horizontal = level)) },
        )
        GoldenSupportSlider(
            label = goldenSupport.verticalLabel,
            level = selection.vertical,
            maxLevel = goldenSupport.maxLevel,
            onLevelChange = { level -> onSelectionChange(selection.copy(vertical = level)) },
        )
    }
}

/** 一条技能等级滑杆：标题写「XX技能等级：N」，0~上限逐级停。 */
@Composable
private fun GoldenSupportSlider(
    label: String,
    level: Int,
    maxLevel: Int,
    onLevelChange: (Int) -> Unit,
) {
    SliderPreference(
        value = level.toFloat(),
        onValueChange = { value -> onLevelChange(value.roundToInt()) },
        title = "$label：$level",
        valueRange = 0f..maxLevel.toFloat(),
        // 两端之外再插 maxLevel - 1 个离散档位：拖动只能停在整级上。
        steps = (maxLevel - 1).coerceAtLeast(0),
        showKeyPoints = true,
        keyPoints = (0..maxLevel).map { it.toFloat() },
    )
}

/**
 * 承载卡：一条可长按的说明（右侧挂被承载卡的卡图）、一个开关、一把被承载卡的星级滑杆。
 *
 * 开关默认关，打开后才出现滑杆；滑杆标题直接报这一档的附加攻击力（「Lv7：附加攻击力32」），
 * 数值已经算上被承载卡自己的食神谱 / 图鉴，但不含任何拐卡增幅——
 * 游戏里（三向）小笼包直接放进国王体内，碰不到外面的拐。
 *
 * 长按说明行打开被承载卡的售后服务（[onOpenService]）：那层弹层不列拐卡小节，
 * 用来细调它的食神谱等非拐卡增幅，滑杆标题里的附加攻击力跟着变。
 */
@Composable
private fun CarryCard(
    carry: CardCarry,
    selection: CarrySelection,
    attack: Int,
    onSelectionChange: (CarrySelection) -> Unit,
    onOpenService: () -> Unit,
) {
    // 指针输入不会跟着重组重启，长按回调包一层最新的引用。
    val currentOnOpenService by rememberUpdatedState(onOpenService)
    val haptic = LocalHapticFeedback.current
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SheetContentInset)
            .padding(bottom = SheetCardBottomPadding),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        BasicComponent(
            // 说明行点按不做事，长按才调出被承载卡的售后服务：pressable 只补按住时的阴影，
            // 长按手势由 pointerInput 单独识别。
            modifier = Modifier
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = {
                            // 不在 AppCard 里，振动得自己补：长按手势靠触觉确认已识别。
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            currentOnOpenService()
                        },
                    )
                }
                .pressable(
                    interactionSource = null,
                    indication = LocalIndication.current,
                ),
            title = carry.title,
            summary = carry.summary,
            endActions = {
                // 左侧文字、右侧卡图：与被承载卡的其他卡片同一排法；
                // 小笼包 / 三向小笼包都没有转职形态，取第一个形态的卡图即可。
                PackImage(
                    id = carry.card.forms.first().image,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(CookeryThumbSize),
                    contentDescription = carry.title,
                    contentScale = ContentScale.Fit,
                )
            },
        )
        SwitchPreference(
            title = "启用此承载加成",
            summary = "将自动计算出启用后的数据",
            checked = selection.enabled,
            onCheckedChange = { checked -> onSelectionChange(selection.copy(enabled = checked)) },
        )
        AnimatedVisibility(
            visible = selection.enabled,
            enter = SheetRevealEnter,
            exit = SheetRevealExit,
        ) {
            SliderPreference(
                value = selection.star.toFloat(),
                onValueChange = { value -> onSelectionChange(selection.copy(star = value.roundToInt())) },
                // 高度过渡只挂在滑杆自身上：外层卡片再挂 animateContentSize 会和这里的展开动画两级追帧。
                modifier = Modifier
                    .clipToBounds()
                    .animateContentSize(animationSpec = SheetCardResizeSpec),
                // 状态行直接当滑杆标题：与滑杆同属一个组件，间距最紧凑。
                title = "${StarLevel.of(selection.star).starText}：附加攻击力$attack",
                valueRange = 0f..(carry.card.starLevelCount - 1).toFloat(),
                // 0~16 共 17 档：两端之外再插 15 个离散档位。
                steps = carry.card.starLevelCount - 2,
                // 每档画一个点：17 个点与 0~16 星一一对应。
                showKeyPoints = true,
                keyPoints = (0 until carry.card.starLevelCount).map { it.toFloat() },
            )
        }
    }
}

private fun unselectedAmplifierText(slot: AmplifierSlot): String =
    if (slot.category == AmplifierCategory.Production) "未选拐卡，不计入火苗产量" else "未选拐卡，不计入攻击力"

/**
 * 槽位状态行：没选、这一形态没有这一项、这一档不生效、倍率 / 增伤 / 全能各一句。
 *
 * 选了拐卡时带上形态与拐卡自己的加成，一句话说清这一格是怎么来的。
 * 反弹写固定增伤；全能直接写附加小数值（0.76 即额外 76%）；其余写倍率。
 */
internal fun amplifierStateText(
    slot: AmplifierSlot,
    pick: AmplifierPick,
    bonus: Double,
    current: Double?,
): String {
    if (pick.cardId == null) return unselectedAmplifierText(slot)
    val ref = slot.selectedRef(pick) ?: return unselectedAmplifierText(slot)
    val card = CardLibrary.cardOf(ref.cardId) ?: return unselectedAmplifierText(slot)
    val form = card.formOf(pick)
    // 固定倍率拐卡（防萤草灯笼二转）不看星级，只写形态阶段；其余金卡拐卡的
    // Max / Ultra 直接写档位名，0~16 星写「Lv16」这种。
    val fixed = ref.fixedValue != null
    val head = if (fixed) form.stage.label else "${StarLevel.of(pick.star).starText}·${form.stage.label}"
    if (current == null) {
        // 形态本身没有这一项（樱桃布丁的反弹增伤只有二转有）：说清楚，别当成上限问题。
        val row = card.amplifierBlock(ref.category)?.rows?.rowAtStage(form.stage)
        return if (row == null) "$head：这一形态没有${ref.category.label}" else "$head：这一档已超过上限，不生效"
    }
    val value = formatStatNumber(current)
    val extra = if (fixed || bonus == 0.0) "" else "，含拐卡自身加成 ${formatStatNumber(bonus)}"
    return when (ref.category.lane) {
        AmplifierLane.Rebound -> "$head：反弹增伤 +$value$extra"
        // 全能增幅的数值是附加比例（0.76 即额外 76%），直接写原小数，不换算成百分比。
        AmplifierLane.Universal -> "$head：额外增幅 $value$extra"
        else -> "$head：增幅倍率 ${value} 倍$extra"
    }
}

/**
 * 叠加增幅小节的状态行：在拐卡状态行基础上补出「相加再减 1」的结果。
 *
 * 没选第二张卡、或这一档不生效（形态被限定掉 / 星级归零）时退回普通文案；
 * 选中且有效时直接报叠加后的倍率，与攻击力表里那一路的数值同一口径
 * （两张卡先按各自的星级与售后服务算出倍率，再相加减 1）。
 */
private fun stackedAmplifierStateText(
    slot: AmplifierSlot,
    pick: AmplifierPick,
    bonus: Double,
    current: Double?,
    selfValue: Double,
): String {
    if (pick.cardId == null) return AmplifierStackEmptyText
    val ref = slot.selectedRef(pick) ?: return AmplifierStackEmptyText
    val card = CardLibrary.cardOf(ref.cardId) ?: return AmplifierStackEmptyText
    if (current == null) return amplifierStateText(slot, pick, bonus, null)
    val head = "${StarLevel.of(pick.star).starText}·${card.formOf(pick).stage.label}"
    val total = selfValue + current - 1.0
    return "$head：增幅倍率 ${formatStatNumber(current)} 倍，" +
        "与五谷丰登 ${formatStatNumber(selfValue)} 倍相加再减 1，叠加后 ${formatStatNumber(total)} 倍"
}

/**
 * 外层拐卡槽位的状态行：五谷丰登一转 / 二转叠着第二张五向增幅卡时，倍率报叠加后的结果。
 *
 * 与「叠加增幅」小节里那句互补：那一层从第二张卡的角度写「与五谷丰登 X 倍相加再减 1」，
 * 这一层从五谷的角度写「与第二张卡 Y 倍相加再减 1」；两层报的叠加后总和一致，
 * 也与攻击力表里那一路的数值同口径（两张卡先各自按星级与售后服务算好，再相加减 1）。
 */
internal fun stackedSlotStateText(
    slot: AmplifierSlot,
    pick: AmplifierPick,
    bonus: Double,
    current: Double?,
    stack: GrainHarvestStackResult,
    stackPick: AmplifierPick?,
): String {
    if (current == null) return amplifierStateText(slot, pick, bonus, null)
    val ref = slot.selectedRef(pick) ?: return amplifierStateText(slot, pick, bonus, null)
    val card = CardLibrary.cardOf(ref.cardId) ?: return amplifierStateText(slot, pick, bonus, null)
    val head = "${StarLevel.of(pick.star).starText}·${card.formOf(pick).stage.label}"
    // 第二张卡取名字而不是「星级·阶段」：叠加小节里已经能调它的星级，这里只要认得出是哪张。
    val stackName = stackPick?.let { sp ->
        sp.cardId?.let { id -> CardLibrary.cardOf(id)?.formOf(sp)?.name }
    } ?: "叠加卡"
    return "$head：增幅倍率 ${formatStatNumber(current)} 倍，" +
        "与$stackName ${formatStatNumber(stack.value)} 倍相加再减 1，叠加后 ${formatStatNumber(stack.total)} 倍"
}

/** 副武器槽位的状态行：没选副武器 / 选了但没携带宝石 / 这一侧的增幅倍率。 */
internal fun weaponGemStateText(pick: WeaponGemPick): String {
    val weapon = pick.weapon ?: return "未选副武器，不计入攻击力"
    if (pick.carriedGems.isEmpty()) return "已选${weapon.weaponName}，未携带增伤宝石，不计入攻击力"
    return "副武器增幅倍率 ${formatStatNumber(pick.multiplier)} 倍"
}

/**
 * 副武器槽位的摘要：逐颗列携带的增伤宝石（等级、内外圈与增幅）；
 * 双人叠加时另一侧也带了宝石，再补上房主 × 房客合并后的总倍率。
 */
internal fun weaponGemStateSummary(pick: WeaponGemPick, combinedMultiplier: Double): String? {
    if (pick.carriedGems.isEmpty()) return null
    val gems = pick.carriedGems.joinToString("；") { gem ->
        val level = pick.levelOf(gem)
        val outer = pick.isOuter(gem)
        val position = when {
            !gem.hasOuter -> ""
            outer -> "·外圈"
            else -> "·内圈"
        }
        "${gem.gemName} Lv$level$position：+${formatStatNumber(gem.rateAt(level, outer) * 100)}%"
    }
    return if (combinedMultiplier != pick.multiplier) {
        "$gems；双人叠加总倍率 ${formatStatNumber(combinedMultiplier)} 倍"
    } else {
        gems
    }
}

/** 一颗增伤宝石的摘要：没携带时说明不计入，携带时写内外圈与当前增幅。 */
internal fun weaponGemGemSummary(gem: WeaponGemKind, pick: WeaponGemPick): String {
    if (gem !in pick.carriedGems) return "未携带，不计入攻击力"
    val outer = pick.isOuter(gem)
    val rate = gem.rateAt(pick.levelOf(gem), outer)
    val position = when {
        !gem.hasOuter -> ""
        outer -> "外圈："
        else -> "内圈："
    }
    return "${position}攻击增幅 +${formatStatNumber(rate * 100)}%"
}
