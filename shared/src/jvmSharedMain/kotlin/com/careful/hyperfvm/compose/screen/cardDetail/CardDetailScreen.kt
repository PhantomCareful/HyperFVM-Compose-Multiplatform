package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.captionBar
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.WarningCard
import com.careful.hyperfvm.compose.component.card.strongAccentCardColors
import com.careful.hyperfvm.compose.component.dialog.openUrl
import com.careful.hyperfvm.compose.component.image.AnimatedCardImage
import com.careful.hyperfvm.compose.component.image.GameCardImage
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.component.liquid.rememberCombinedBackdrop
import com.careful.hyperfvm.compose.data.cardanim.CardAnimState
import com.careful.hyperfvm.compose.data.cardanim.CardAnimations
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierAdjustment
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierRef
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierRoster
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSelection
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierStack
import com.careful.hyperfvm.compose.data.cardDetail.AttackInputs
import com.careful.hyperfvm.compose.data.cardDetail.CalculationBonus
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardServiceConfig
import com.careful.hyperfvm.compose.data.cardDetail.CardServiceConfigStore
import com.careful.hyperfvm.compose.data.cardDetail.CardServiceConfigs
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.cards.GrainHarvestCard
import com.careful.hyperfvm.compose.data.cardDetail.CarrySelection
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.CrystalSelection
import com.careful.hyperfvm.compose.data.cardDetail.FusionSelection
import com.careful.hyperfvm.compose.data.cardDetail.GoldenSupportSelection
import com.careful.hyperfvm.compose.data.cardDetail.ProductionInputs
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemSelection
import com.careful.hyperfvm.compose.data.cardDetail.affectsAttackCalculation
import com.careful.hyperfvm.compose.data.cardDetail.affectsAttackSpeedCalculation
import com.careful.hyperfvm.compose.data.cardDetail.affectsProductionCalculation
import com.careful.hyperfvm.compose.data.cardDetail.affectsWeaponGemCalculation
import com.careful.hyperfvm.compose.data.cardDetail.amplifiedFixedAttack
import com.careful.hyperfvm.compose.data.cardDetail.amplifiedSingleValue
import com.careful.hyperfvm.compose.data.cardDetail.amplifierBonus
import com.careful.hyperfvm.compose.data.cardDetail.amplifierValue
import com.careful.hyperfvm.compose.data.cardDetail.amplifierValues
import com.careful.hyperfvm.compose.data.cardDetail.applyCooldownReduction
import com.careful.hyperfvm.compose.data.cardDetail.applyHealthScale
import com.careful.hyperfvm.compose.data.cardDetail.calculationBonus
import com.careful.hyperfvm.compose.data.cardDetail.calculationSources
import com.careful.hyperfvm.compose.data.cardDetail.carriedAttack
import com.careful.hyperfvm.compose.data.cardDetail.formatStatNumber
import com.careful.hyperfvm.compose.data.cardDetail.grainHarvestStackSlot
import com.careful.hyperfvm.compose.data.cardDetail.hasActiveService
import com.careful.hyperfvm.compose.data.cardDetail.hasCalculationItems
import com.careful.hyperfvm.compose.data.cardDetail.isSpecialCooldown
import com.careful.hyperfvm.compose.data.cardDetail.isSpecialHealth
import com.careful.hyperfvm.compose.data.cardDetail.toNoteSections
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.data.settings.AppSettings
import com.careful.hyperfvm.compose.data.settings.CardCatalogOrderMode
import com.careful.hyperfvm.compose.data.settings.CardFormCanvasMode
import com.careful.hyperfvm.compose.data.settings.CardFormImageMode
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.data.settings.isLiquidGlassBar
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.navigation.rememberNavExpansionTarget
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.platform.bilibiliVideoBvid
import com.careful.hyperfvm.compose.platform.rememberComposableImageRenderer
import com.careful.hyperfvm.compose.platform.supportsExpansionTransition
import com.careful.hyperfvm.compose.screen.cardCatalog.LocalCardCatalogFilter
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppBottomBar
import com.careful.hyperfvm.compose.ui.AppBottomBarItem
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.BubbleTags
import com.careful.hyperfvm.compose.ui.LocalBlurBackdrop
import com.careful.hyperfvm.compose.ui.MarkdownText
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.bottomBarIconSize
import com.careful.hyperfvm.compose.ui.emphasizedText
import com.careful.hyperfvm.compose.ui.floatingBottomBarHeight
import com.careful.hyperfvm.compose.ui.isTabletLayout
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.anim.folmeSpring
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.FloatingActionButton
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.GlassFloatingActionButton
import top.yukonga.miuix.kmp.nav.core.NavReplaceDirection
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PagerNavigationSpringSpec
import top.yukonga.miuix.kmp.utils.PressFeedbackType
import top.yukonga.miuix.kmp.utils.springAnimateToPage

/** 内容区的左右边距：卡片与整块内容（大图区）共用，卡片内部再留 16dp。 */
internal val ContentSidePadding = 12.dp

/** 大图单张的最大宽度（180dp）。 */
private val BigImageMaxWidth = 180.dp

/** 大图宽高比：数据包里的 `_big` 图统一是 200×175。 */
private const val BigImageAspectRatio = 200f / 175f

/**
 * 动态图画布从静态占位比例展开到实际比例时的弹簧：临界阻尼无回弹，
 * 参数沿用项目里结果区显隐的 miuix 弹簧常用组合。
 */
private val FormCanvasExpandSpec = folmeSpring<Float>(damping = 1.0f, response = 0.35f)

/** 形态小图按原始尺寸显示：数据包里的卡图本身就是 40×50，与目录页的 DefenseCardRow 一致。 */
internal val FormThumbWidth = 40.dp
internal val FormThumbHeight = 50.dp

/** 转职凭证图同样是原始尺寸（44×44）。 */
private val CertificateImageSize = 44.dp

/**
 * 大图下方形态名的字号区间：整组统一取「最长名字放得下」的那一档，
 * 不让某一张缩字、旁边的还是 20sp，一行里字号参差。
 */
private val FormNameMaxSize = 20.sp
private val FormNameMinSize = 12.sp

/** 强调属性卡上标题的透明度：比数值淡一档，保住「次要标题 + 主数值」的层次。 */
private const val ProfileTitleAlpha = 0.7f

/** 售后服务选择的落盘防抖：滑杆拖动会连着触发，等手停一小会儿再写。 */
private const val ServiceConfigWriteDelayMillis = 250L

/** 详情页的两个版块。 */
private enum class CardDetailTab(val label: String) {
    Base("基本资料"),
    Stats("各种数据"),
}

/**
 * 底栏的两项：基本资料用 Album，各种数据用 Notes。
 * 图标与主界面同一套（基础 24dp + 玻璃 28dp），换主题时底栏样式完全一致。
 */
private val CardDetailBottomBarItems: List<AppBottomBarItem> = listOf(
    AppBottomBarItem(CardDetailTab.Base.label, AppIcons.Album, AppIcons.GlassAlbum),
    AppBottomBarItem(CardDetailTab.Stats.label, AppIcons.Notes, AppIcons.GlassNotes),
)

/** 贴底底栏模式的翻页按钮与底栏、屏幕边缘的间距：与 miuix Scaffold 的 FAB 默认位置一致。 */
private val FlipButtonEdgeSpacing = 12.dp

/** 贴底底栏模式的翻页按钮直径：沿用 miuix FAB 默认尺寸（60dp）。 */
private val FlatFlipButtonSize = 60.dp

/**
 * 非玻璃翻页按钮的自绘投影。
 *
 * miuix [FloatingActionButton] 默认用 graphicsLayer 的高度投影，方向取决于系统光源位置与所在图层；
 * 转场期间页面被 graphicsLayer / 圆角裁剪层包裹，光照参考系变化会让阴影方向看起来突然左右翻转。
 * 改用 Compose 的 dropShadow 后由本地位图模糊绘制，方向固定且与屏幕位置、图层无关。
 */
private val FlipButtonShadowRadius = 8.dp
private val FlipButtonShadowOffsetY = 2.dp
private const val FlipButtonShadowAlpha = 0.18f

/**
 * 贴底底栏模式翻页按钮的显隐弹簧：与合集页回顶 FAB 同一套。
 * 只做缩放、不叠淡入淡出：透明度会建离屏合成层，把阴影沿矩形裁掉。
 */
private val FlipButtonEnterSpec = folmeSpring<Float>(damping = 1f, response = 0.35f)
private val FlipButtonExitSpec = folmeSpring<Float>(damping = 0.95f, response = 0.2f)

/**
 * 悬浮底栏的底部安全区高度：翻页按钮的底边距取这个值，才能与底栏胶囊底边对齐。
 *
 * 各档取值与 miuix 组件及 [IosLiquidGlassNavigationBar] 的内部公式保持一致（见 GlassNavigationBar /
 * FloatingNavigationBar）：柔光玻璃与轻透磨砂悬浮胶囊都取 `max(24dp, 系统底部避让)`，
 * 液态玻璃有系统导航栏时 `8dp + 导航栏高度`、否则 36dp。悬浮底栏的胶囊底边距屏幕底部
 * 正好是这一段安全区。
 */
@Composable
private fun floatingBottomBarBottomMargin(settings: AppSettings): Dp {
    val density = LocalDensity.current
    val navigationBarBottom = with(density) { WindowInsets.navigationBars.getBottom(this).toDp() }
    // 液态玻璃：有系统导航栏时 8dp + 导航栏高度，否则 36dp。
    if (settings.isLiquidGlassBar) {
        return if (navigationBarBottom != 0.dp) 8.dp + navigationBarBottom else 36.dp
    }
    // 柔光玻璃（OS4 玻璃胶囊）与轻透磨砂悬浮胶囊共用 miuix 的底部避让公式：至少 24dp，
    // 取导航栏、displayCutout、captionBar 三者的最大值。
    val displayCutoutBottom = with(density) { WindowInsets.displayCutout.getBottom(this).toDp() }
    val captionBarBottom = with(density) { WindowInsets.captionBar.getBottom(this).toDp() }
    return maxOf(24.dp, maxOf(navigationBarBottom, displayCutoutBottom, captionBarBottom))
}

/**
 * 详情页的上一张 / 下一张按钮：玻璃主题用 [GlassFloatingActionButton]，其余用 [FloatingActionButton]。
 *
 * [buttonSize] 是按钮直径：悬浮底栏时取底栏胶囊高度，与底栏同高对齐；贴底底栏时取 [FlatFlipButtonSize]。
 * 两个 miuix 组件都支持自定尺寸（普通 FAB 用 minWidth / minHeight，玻璃 FAB 用 size）。
 * [iconSize] 是内部图标尺寸，由调用方按当前底栏样式传入（见 [bottomBarIconSize]）。
 *
 * [modifier] 里的对齐与边距由调用方给；非玻璃样式在这里叠一层固定偏移的自绘投影（代替高度投影，
 * 避免转场期间阴影方向跳变），一镜到底的源挂在投影之后、按钮表面之前，
 * 锚点只含按钮本体，新页面从按钮轮廓展开。
 */
@Composable
private fun CardFlipButton(
    onClick: () -> Unit,
    route: Route,
    isPrevious: Boolean,
    glassStyle: Boolean,
    buttonSize: Dp,
    iconSize: Dp,
    expansionActive: Boolean,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    val label = if (isPrevious) "上一张" else "下一张"
    val buttonModifier = modifier
        .then(
            if (!glassStyle) {
                Modifier.dropShadow(
                    shape = CircleShape,
                    shadow = Shadow(
                        radius = FlipButtonShadowRadius,
                        color = Color.Black,
                        alpha = FlipButtonShadowAlpha,
                        offset = DpOffset(0.dp, FlipButtonShadowOffsetY),
                    ),
                )
            } else {
                Modifier
            },
        )
        .then(
            if (expansionActive) {
                Modifier.navExpansionSource(
                    route = route,
                    cornerRadius = buttonSize / 2,
                    containerColor = containerColor,
                )
            } else {
                Modifier
            },
        )
    val content: @Composable () -> Unit = {
        Icon(
            imageVector = if (glassStyle) AppIcons.GlassNext else AppIcons.ArrowRight,
            contentDescription = label,
            // Next 是向右箭头，转 180° 得到「上一张」的左箭头。
            modifier = Modifier
                .size(iconSize)
                .then(if (isPrevious) Modifier.rotate(180f) else Modifier),
            tint = Color.White,
        )
    }
    if (glassStyle) {
        GlassFloatingActionButton(
            onClick = onClick,
            modifier = buttonModifier,
            backdrop = LocalBlurBackdrop.current,
            size = buttonSize,
        ) {
            content()
        }
    } else {
        FloatingActionButton(
            onClick = onClick,
            modifier = buttonModifier,
            minWidth = buttonSize,
            minHeight = buttonSize,
            // 投影改由上面的 dropShadow 画，关掉 miuix 的高度投影。
            shadowElevation = 0.dp,
        ) {
            content()
        }
    }
}

/**
 * 单张防御卡的数据详情页。
 *
 * 顶栏固定小标题，标题取自这张卡的不转 / 初级融合名；底栏切成
 * 「基本资料」与「各种数据」两版块。内容从 [CardLibrary] 按形态卡图 id 取，
 * 目录页点卡时只把这张图传进来。
 *
 * 「售后服务」里的全部选择按卡落盘（[CardServiceConfigStore]）：关掉弹层、
 * 换一张卡再回来、甚至重启 App 再进来，读到的都是上次停下的样子。
 *
 * [fromCatalog] 为 true 表示从防御卡目录进入：页面按目录当前的筛选与排序给出
 * 「上一张 / 下一张」按钮（设置里的「启用翻页功能」关掉时不显示），点击后用
 * [com.careful.hyperfvm.compose.navigation.Navigator.replace]
 * 替换栈顶，等同于跳到队列里相邻那张卡的详情页（新页面重新组合，自然回到「基本资料」
 * 且滚动在顶部）。从食神谱、相关卡片等入口进入时不带该标记，不显示翻页按钮。
 */
@Composable
internal fun CardDetailScreen(
    image: String,
    fromCatalog: Boolean = false,
    onBack: () -> Unit,
) {
    val card = remember(image) { CardLibrary.cardOf(image) }
    // 售后服务的存档：先整份读出来，下面每个状态都从它起步。
    // 存储是进程内共享的（详情页可能叠好几层），重新进入时能直接拿到刚改过的值。
    val env = LocalAppEnv.current
    val serviceConfigStore = remember(env) { CardServiceConfigs.of(env) }
    val savedConfig = remember(card) { card?.let { serviceConfigStore.read(it.id) } ?: CardServiceConfig() }
    // 「售后服务」里的食神谱卡点开要进对应的食神谱详情页；弹层留在栈里不关。
    val navigator = LocalNavigator.current
    // 「参与计算」的条目：食神谱逐条、图鉴逐行；卡片没有任何可计算条目时为空列表。
    val calculationSources = remember(card) { card?.calculationSources().orEmpty() }
    val pagerState = rememberPagerState(pageCount = { CardDetailTab.entries.size })
    val scope = rememberCoroutineScope()
    // 导出：离屏渲染器与当前外观设置；打开「图片操作」面板后才按需绘制大图。
    val renderer = rememberComposableImageRenderer()
    val appSettings = LocalAppSettings.current
    var showExportActions by remember(image) { mutableStateOf(false) }
    // 参与计算弹层的开关：换卡（image 变化）时随 remember 一起重置。
    var showCalculation by remember(image) { mutableStateOf(false) }
    // 记录「打开」而不是「关掉」：没存过的卡就是空集合。
    var enabledSources by remember(image) { mutableStateOf(savedConfig.enabledSources) }
    // 打开的食神谱 / 图鉴里能落到界面上的加成：体力、冷却时间与增幅倍率。
    val bonus = remember(calculationSources, enabledSources) {
        calculationSources.calculationBonus(enabledSources)
    }
    // 融合卡的品阶选择：没存过的卡两个开关全关、滑杆停在 I 级；
    // 有结晶的卡另有自己的开关与滑杆。
    var fusionSelection by remember(image) { mutableStateOf(savedConfig.fusion) }
    var crystalSelection by remember(image) { mutableStateOf(savedConfig.crystal) }
    // 「四转攻击力提升」这类独立开关小节：打开后固定加值直接叠到星级倍率表。
    var amplifyToggleEnabled by remember(image) { mutableStateOf(savedConfig.amplifyToggle) }
    // 叠加增幅（元气牛）：场上同类卡的只数，1 只即系数 ×1；滑杆上限由卡数据决定。
    var stackCount by remember(image) { mutableStateOf(savedConfig.stackCount) }
    // 攻击卡自己的档位增幅（里格神使 / 赫斯提亚神使 / 雪球兔的叠加）：打开后只给补出的增幅列乘倍率。
    var crossRowBoostEnabled by remember(image) { mutableStateOf(savedConfig.crossRowBoost) }
    // 拐：这张卡能吃的每一类增幅（平射 / 五向 / 全能 / 反弹）各挑一枚形态。
    // 没存过的卡全部不选：星级表先给裸增幅攻击力，玩家按自己游戏里的实际配置逐项挂上。
    var amplifierSelection by remember(image) { mutableStateOf(savedConfig.amplifiers) }
    // 长按拐卡调出来的售后服务：按拐卡 id 存它自己的计算项选择，改完会叠到它给出的倍率上。
    var amplifierAdjustments by remember(image) { mutableStateOf(savedConfig.amplifierAdjustments) }
    // 正在调售后服务的那张拐卡与它的弹层开关：关掉后保留 target，下次长按同一张卡能接着调。
    var amplifierServiceTarget by remember(image) { mutableStateOf<DefenseCard?>(null) }
    // 长按的那枚 chip 是哪个形态：弹层标题跟着它报名字，而不是整张卡的不转名。
    var amplifierServiceForm by remember(image) { mutableStateOf(0) }
    // 长按的那枚 chip 属于哪一类增幅：跨行增幅开关要写回这一路的槽位选择。
    var amplifierServiceCategory by remember(image) { mutableStateOf<AmplifierCategory?>(null) }
    var showAmplifierService by remember(image) { mutableStateOf(false) }
    // 长按叠加增幅里的第二张五向增幅卡（五谷丰登一转 / 二转）：再叠一层它自己的售后服务。
    var amplifierStackTarget by remember(image) { mutableStateOf<DefenseCard?>(null) }
    var amplifierStackForm by remember(image) { mutableStateOf(0) }
    var showAmplifierStackService by remember(image) { mutableStateOf(false) }
    // 当前生效的拐，按类别索引：星级表里的增幅攻击力列用它算每一路的数值。
    val amplifiers = remember(card, amplifierSelection, amplifierAdjustments) {
        card?.amplifierValues(amplifierSelection, amplifierAdjustments).orEmpty()
    }
    // 金卡援护：两张原材料卡的技能等级（没存过时都是 0 级，援护加值为 0）。
    var goldenSupportSelection by remember(image) { mutableStateOf(savedConfig.goldenSupport) }
    // 副武器增伤宝石：房主 / 房客各一把副武器，选副武器并调增伤宝石的等级、是否携带与内外圈。
    var weaponGemSelection by remember(image) { mutableStateOf(savedConfig.weaponGem) }
    // 承载：国王体内那张小笼包的星级与它自己的非拐卡增幅；
    // 长按售后服务里的说明行再调出它自己的售后服务。
    var carrySelection by remember(image) { mutableStateOf(savedConfig.carry) }
    var carryAdjustment by remember(image) { mutableStateOf(savedConfig.carryAdjustment) }
    var showCarryService by remember(image) { mutableStateOf(false) }
    // 被承载卡的总攻击力：星级 + 它自己的食神谱 / 图鉴 / 结晶，不含任何拐卡增幅。
    val carryAttack = remember(card, carrySelection.star, carryAdjustment) {
        card?.carry?.card?.carriedAttack(carrySelection.star, carryAdjustment) ?: 0
    }
    // 上面这些状态的集合，就是这张卡售后服务的全部选择：任何一项变了都整份落盘。
    val serviceConfig = CardServiceConfig(
        enabledSources = enabledSources,
        fusion = fusionSelection,
        crystal = crystalSelection,
        amplifyToggle = amplifyToggleEnabled,
        crossRowBoost = crossRowBoostEnabled,
        amplifiers = amplifierSelection,
        amplifierAdjustments = amplifierAdjustments,
        goldenSupport = goldenSupportSelection,
        weaponGem = weaponGemSelection,
        carry = carrySelection,
        carryAdjustment = carryAdjustment,
        stackCount = stackCount,
    )
    // 首次组合只是读档，不算改动；之后 serviceConfig 每变一次都算动过。
    // 用「动过」而不是「与进页值不同」：改回原样也要再落盘一次，
    // 否则盘上会留着中途写过的那个值。没动过的页子退出时不写盘，
    // 同一张卡叠了好几层时不会拿旧值覆盖别处刚写入的更新。
    var touched by remember(card) { mutableStateOf(false) }
    LaunchedEffect(serviceConfig) {
        if (card == null) return@LaunchedEffect
        if (!touched) {
            touched = true
            return@LaunchedEffect
        }
        // 内存先记下最新值（切页 / 重进马上能读到），手停下后再落盘。
        serviceConfigStore.stage(card.id, serviceConfig)
        delay(ServiceConfigWriteDelayMillis)
        serviceConfigStore.flush(card.id)
    }
    DisposableEffect(card) {
        onDispose {
            // 退出页面（返回上一页、切到别的卡）把还没落盘的改动补写：
            // 防抖窗口里改的最后一下不会丢。
            if (touched) card?.let { serviceConfigStore.flush(it.id) }
            // 详情页关闭后这些图不再显示：释放本卡各形态的动图帧缓存与数据包图片缓存，
            // 避免离开后仍把解码位图留在内存里；磁盘上的帧与图片保留，下次进入按需重新解码。
            card?.let { CardAnimations.release(it.forms.map { form -> form.image }) }
            // 翻页替换时新详情页已经在返回栈里（旧页只是播完转场动画才销毁）：
            // 这时不能清图缓存，否则会把新页刚解码的图也清掉；真正离开详情页才清。
            if (navigator.backStack.none { it is Route.CardDetail }) {
                PackImages.clearCache()
            }
        }
    }
    // 星级倍率表实际叠的加值：食神谱 / 图鉴的增幅 + 品阶附加倍率 + 结晶的增幅倍率
    // + 独立开关小节的固定加值。
    val amplifyBonus = remember(bonus.amplify, card, fusionSelection, crystalSelection, amplifyToggleEnabled) {
        bonus.amplify +
            (card?.fusion?.amplifyAt(fusionSelection) ?: 0.0) +
            (card?.crystal?.amplifyBonusAt(crystalSelection) ?: 0.0) +
            (if (amplifyToggleEnabled) card?.amplifyToggle?.bonus ?: 0.0 else 0.0)
    }

    // 星级表里攻击力列的全部输入：食神谱 / 图鉴、真爱结晶、金卡援护、副武器宝石、品阶附加攻击力、承载与拐卡。
    val attackInputs = remember(
        bonus,
        card,
        fusionSelection,
        crystalSelection,
        goldenSupportSelection,
        weaponGemSelection,
        amplifiers,
        carrySelection.enabled,
        carryAttack,
        crossRowBoostEnabled,
        stackCount,
    ) {
        AttackInputs(
            bonus = bonus,
            // 融合卡灵魂融合的附加攻击力先加到基础攻击力上，再乘各段倍率；
            // 热狗耗油双菇的初级融合附加按行（对地 / 对空）加在对应的攻击力行上。
            tierBonus = card?.fusion?.attackAt(fusionSelection) ?: 0.0,
            tierBonusRows = card?.fusion?.primaryAttackAt(fusionSelection) ?: emptyMap(),
            crystal = card?.crystal?.attackScaleAt(crystalSelection) ?: 1.0,
            goldenSupport = card?.goldenSupport?.valueAt(
                goldenSupportSelection.horizontal,
                goldenSupportSelection.vertical,
            ) ?: 0.0,
            // 副武器增伤宝石：房主 × 房客的合并倍率，乘在总攻击力上（金卡援护之后）。
            weaponGem = weaponGemSelection.multiplier,
            amplifiers = amplifiers,
            // 承载的小笼包攻击力在增幅攻击力之后整体加上；关掉开关就是 0。
            carry = if (carrySelection.enabled) carryAttack else 0,
            crossRowBoost = crossRowBoostEnabled,
            // 叠加增幅滑杆（元气牛）：场上同类卡只数换算成基础攻击力系数（默认 1.0），
            // 星级表攻击力行与增幅攻击力列都乘它（见 attackSeries）。
            stackScale = card?.stackAmplify?.scaleAt(stackCount) ?: 1.0,
        )
    }

    // 技能表里产火增幅列的全部输入：火苗产量加成、真爱结晶、金卡援护与产能增幅卡倍率（炎焱兔 / 防萤草灯笼二转）。
    // 结晶只对生产型生效（固定加值），产能增幅卡从拐槽里取，没挂时为 1。
    val productionInputs = remember(
        bonus,
        card,
        crystalSelection,
        goldenSupportSelection,
        amplifiers,
    ) {
        ProductionInputs(
            bonus = bonus,
            crystal = card?.crystal?.productionBonusAt(crystalSelection) ?: 0.0,
            goldenSupport = card?.goldenSupport?.valueAt(
                goldenSupportSelection.horizontal,
                goldenSupportSelection.vertical,
            ) ?: 0.0,
            amplifier = amplifiers[AmplifierCategory.Production] ?: 1.0,
        )
    }

    // 售后服务里至少要有一项能调，右上角入口才有意义：食神谱 / 图鉴、品阶（有可调项时）、结晶、
    // 独立开关、金卡援护、副武器宝石、承载、拐。与导出图的售后服务列同一口径（公式小抄不算独立的售后服务项），
    // 一项都没有的卡（如能量喵、艾草粑粑）不显示按钮，否则点开只剩一句空态。
    val hasCalculationItems = card?.hasCalculationItems(calculationSources) == true
    // 售后服务里任何一项真的开启（按实际生效口径）：决定「各种数据」与导出图是否展示
    // 「增幅攻击力」「增幅产量」这类派生列；一项都没开时它们与原始列完全相同，不展示。
    val hasActiveService = remember(card, serviceConfig, calculationSources) {
        card != null && serviceConfig.hasActiveService(card, calculationSources)
    }

    // 从目录进入且启用了翻页功能时，按目录当前的筛选与排序生成翻页队列；
    // 其它入口或设置里关掉翻页功能都不给队列（不显示按钮）。
    val catalogFilter = LocalCardCatalogFilter.current
    val byCategory = appSettings.cardCatalogOrderMode == CardCatalogOrderMode.Category
    val flipQueue = remember(fromCatalog, catalogFilter.selectedKinds, byCategory, appSettings.cardPagingEnabled) {
        if (!fromCatalog || !appSettings.cardPagingEnabled) {
            emptyList()
        } else {
            CardCatalog.orderedCards(catalogFilter.selectedKinds, byCategory = byCategory)
                .map { it.forms.first().image }
                .filter { queueImage -> CardLibrary.cardOf(queueImage) != null }
        }
    }
    val flipIndex = remember(flipQueue, image) { flipQueue.indexOf(image) }
    val prevImage = if (flipIndex > 0) flipQueue[flipIndex - 1] else null
    val nextImage = if (flipIndex >= 0 && flipIndex < flipQueue.lastIndex) flipQueue[flipIndex + 1] else null
    // 一镜到底：无论上一张还是下一张，新页面都从按钮锚点展开（Forward）；
    // 默认 / 安卓原生：下一张按入栈转场、上一张按返回转场反向播放。
    val expansionActive = appSettings.navTransitionStyle == 2 && supportsExpansionTransition
    val prevDirection = if (expansionActive) NavReplaceDirection.Forward else NavReplaceDirection.Backward
    val prevRoute = remember(prevImage, prevDirection) {
        prevImage?.let {
            Route.CardDetail(
                image = it,
                fromCatalog = true,
                replaceDirection = prevDirection,
            )
        }
    }
    val nextRoute = remember(nextImage) {
        nextImage?.let {
            Route.CardDetail(
                image = it,
                fromCatalog = true,
                replaceDirection = NavReplaceDirection.Forward,
            )
        }
    }
    val floatingBarHeight = floatingBottomBarHeight(appSettings)
    val floatingBar = floatingBarHeight != null
    // 翻页按钮内的图标以当前底栏样式为基准（液态玻璃单独 28dp，见 [bottomBarIconSize]）。
    val flipIconSize = bottomBarIconSize(appSettings)
    // 贴底底栏时按钮跟随内容滚动显隐：进入页面默认显示（见 overlay 里的缩放动画）。
    val flipButtonsVisible = remember(image) { mutableStateOf(true) }
    // 替换动画期间旧页还在播退场，忽略重复点击（无长按连翻）。
    var flipPending by remember(image) { mutableStateOf(false) }
    val onFlip: (Route.CardDetail) -> Unit = { route ->
        if (!flipPending) {
            flipPending = true
            navigator.replace(route)
        }
    }
    val flipScrollConnection = remember(floatingBar, flipButtonsVisible) {
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                if (!floatingBar) {
                    // 手指上滑（查看下面的内容）时 consumed.y < 0 → 隐藏按钮；
                    // 手指下滑（回看上面的内容）时 consumed.y > 0 → 恢复显示。
                    if (consumed.y < 0f) {
                        flipButtonsVisible.value = false
                    } else if (consumed.y > 0f) {
                        flipButtonsVisible.value = true
                    }
                }
                return Offset.Zero
            }
        }
    }
    val flipContainerColor = MiuixTheme.colorScheme.primary

    // 导出图「各种数据」列的宽度由星级数据表实测决定：星级列多、数值带「秒」时自动撑宽。
    val exportStatsColumnWidth = rememberExportStatsColumnWidth(
        card = card,
        amplifyBonus = amplifyBonus,
        inputs = attackInputs,
        fusionSelection = fusionSelection,
        showServiceDerived = hasActiveService,
    )

    ScreenScaffold(
        title = card?.primaryName ?: "防御卡",
        // 两个版块各有一份滚动位置、顶栏状态却只有一份：固定小标题，
        // 切页后标题与模糊不会和内容位置对不上。
        compactTitle = true,
        persistentTopBarBlur = true,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        actions = {
            if (hasCalculationItems) {
                AppTopBarIconButton(onClick = { showCalculation = true }) {
                    AppTopBarIcon(
                        base = AppIcons.Tune,
                        glass = AppIcons.GlassTune,
                        contentDescription = "参与计算",
                    )
                }
            }
            if (card != null) {
                AppTopBarIconButton(onClick = { showExportActions = true }) {
                    AppTopBarIcon(
                        base = AppIcons.Image,
                        glass = AppIcons.GlassImage,
                        contentDescription = "导出为图片",
                    )
                }
            }
        },
        // 版块切换放底栏：单手也够得到，且跟随主题设置与主界面共用同一套底栏
        // （玻璃胶囊 / 液态玻璃 / 悬浮胶囊 / 贴底导航栏）。横滑翻页已在 Pager 上关闭，
        // 只能点底栏切换（点击仍走弹簧过渡）。
        //
        // 翻页按钮与底栏同一层级（BottomSheet 走 Scaffold 的 popupHost，画在它们之上）：
        // - 悬浮底栏：底栏只有两个版块、横向空间足够，按钮放进底栏槽位，与胶囊横向对齐，
        //   左右外边距与底边距都取底栏的底部安全区；
        // - 贴底底栏：底栏贴屏且占满整行，按钮改放在底栏上方（overlay，与 miuix FAB 默认位置
        //   同间距），随内容滚动显隐（见 flipScrollConnection）。
        //
        // 悬浮模式的按钮要组合在 AppBottomBar 之前：同一 Box 里后组合的画在上面，
        // 这样液态玻璃底栏长按触发的玻璃按压遮罩会盖住翻页按钮，符合按钮在底栏玻璃之下的层级。
        //
        // 液态玻璃的模糊与折射取样于 LocalBlurBackdrop，但它只录了 Scaffold 的内容区，
        // 底栏槽位里的翻页按钮不在其中，玻璃盖到按钮上时只能采到空白背景。
        // 这里把按钮单独录进 flipBackdrop，再与页面内容层合成为 CombinedBackdrop 传给底栏，
        // 玻璃胶囊与按压遮罩就能折射出下方的按钮本身。
        bottomBar = {
            val pageBackdrop = LocalBlurBackdrop.current
            val flipBackdrop = rememberLayerBackdrop()
            val barBackdrop = pageBackdrop?.let { rememberCombinedBackdrop(it, flipBackdrop) }
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.BottomCenter,
            ) {
                if (floatingBarHeight != null) {
                    val bottomMargin = floatingBottomBarBottomMargin(appSettings)
                    // matchParentSize 让这层不参与父 Box 测量（高度仍由 AppBottomBar 决定），
                    // 按钮对齐与边距相对同一区域计算，位置与之前完全一致。
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .layerBackdrop(flipBackdrop),
                    ) {
                        prevRoute?.let { route ->
                            CardFlipButton(
                                onClick = { onFlip(route) },
                                route = route,
                                isPrevious = true,
                                glassStyle = appSettings.isGlassStyle,
                                buttonSize = floatingBarHeight,
                                iconSize = flipIconSize,
                                expansionActive = expansionActive,
                                containerColor = flipContainerColor,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = bottomMargin, bottom = bottomMargin),
                            )
                        }
                        nextRoute?.let { route ->
                            CardFlipButton(
                                onClick = { onFlip(route) },
                                route = route,
                                isPrevious = false,
                                glassStyle = appSettings.isGlassStyle,
                                buttonSize = floatingBarHeight,
                                iconSize = flipIconSize,
                                expansionActive = expansionActive,
                                containerColor = flipContainerColor,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = bottomMargin, bottom = bottomMargin),
                            )
                        }
                    }
                }
                AppBottomBar(
                    items = CardDetailBottomBarItems,
                    selectedIndex = pagerState.targetPage,
                    onSelect = { index -> scope.launch { pagerState.springAnimateToPage(index) } },
                    backdrop = barBackdrop,
                )
            }
        },
        overlay = { padding ->
            // 显隐走 AnimatedVisibility 的缩放弹簧，与合集页回顶 FAB 同款；
            // 容器常驻，隐藏后仍保留退出动画，播完才移出组合。
            if (!floatingBar && (prevRoute != null || nextRoute != null)) {
                val bottom = padding.calculateBottomPadding() + FlipButtonEdgeSpacing
                Box(modifier = Modifier.fillMaxSize()) {
                    prevRoute?.let { route ->
                        AnimatedVisibility(
                            visible = flipButtonsVisible.value,
                            enter = scaleIn(animationSpec = FlipButtonEnterSpec),
                            exit = scaleOut(animationSpec = FlipButtonExitSpec),
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = FlipButtonEdgeSpacing, bottom = bottom),
                        ) {
                            CardFlipButton(
                                onClick = { if (flipButtonsVisible.value) onFlip(route) },
                                route = route,
                                isPrevious = true,
                                glassStyle = false,
                                buttonSize = FlatFlipButtonSize,
                                iconSize = flipIconSize,
                                expansionActive = expansionActive,
                                containerColor = flipContainerColor,
                            )
                        }
                    }
                    nextRoute?.let { route ->
                        AnimatedVisibility(
                            visible = flipButtonsVisible.value,
                            enter = scaleIn(animationSpec = FlipButtonEnterSpec),
                            exit = scaleOut(animationSpec = FlipButtonExitSpec),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(end = FlipButtonEdgeSpacing, bottom = bottom),
                        ) {
                            CardFlipButton(
                                onClick = { if (flipButtonsVisible.value) onFlip(route) },
                                route = route,
                                isPrevious = false,
                                glassStyle = false,
                                buttonSize = FlatFlipButtonSize,
                                iconSize = flipIconSize,
                                expansionActive = expansionActive,
                                containerColor = flipContainerColor,
                            )
                        }
                    }
                }
            }
        },
    ) { padding ->
        if (card == null) {
            // 目录页只在登记过的卡上跳转，这里兜住存档恢复失败之类的极端情况。
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "这张卡的数据还没有重制完成",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                )
            }
            return@ScreenScaffold
        }

        val flipScrollEnabled = !floatingBar && (prevRoute != null || nextRoute != null)
        Box(
            modifier = Modifier
                .fillMaxSize()
                // 贴底底栏的翻页按钮随内容滚动显隐：连接点挂在页面外层，收 LazyColumn 消费后的滚动量。
                .then(if (flipScrollEnabled) Modifier.nestedScroll(flipScrollConnection) else Modifier),
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                // 「各种数据」里的横向数据表会先一步接管手势，Pager 只靠 nested scroll 被推着走，
                // 原生 snap 会判反方向、边界回弹还会吃掉 fling 速度：横滑翻页在这里直接关掉，
                // 只保留底栏点击切换（程序化动画不受 userScrollEnabled 影响）。
                userScrollEnabled = false,
                flingBehavior = PagerDefaults.flingBehavior(
                    state = pagerState,
                    snapAnimationSpec = PagerNavigationSpringSpec,
                ),
                key = { it },
            ) { page ->
                when (CardDetailTab.entries[page]) {
                    CardDetailTab.Base -> CardBaseInfoTab(
                        card = card,
                        padding = padding,
                        // 食神谱开关的体力 / 冷却时间加成直接改这两张卡里的数值。
                        bonus = bonus,
                        // 人话解释里的「单朵XX」按产火公式换成增幅后的单值（储能卡专属）。
                        productionInputs = productionInputs,
                        // 人话解释里的「攻击力」按攻击力公式换成各形态的增幅攻击力（固定形态攻击力卡专属）。
                        attackInputs = attackInputs,
                    )
                    CardDetailTab.Stats -> CardStatsTab(
                        card = card,
                        padding = padding,
                        // 增幅倍率加成（毛血旺这类 + 品阶选出来的融合附加倍率）直接加在星级倍率表的每一格上。
                        amplifyBonus = amplifyBonus,
                        // 攻击力列：食神谱 / 图鉴、真爱结晶、金卡援护与拐卡都在这里面。
                        inputs = attackInputs,
                        // 产火增幅列：火苗产量加成、真爱结晶、金卡援护与产能增幅卡（炎焱兔 / 防萤草灯笼二转）。
                        productionInputs = productionInputs,
                        // 融合卡的体力附加：深度融合 / 灵魂融合选中的档位叠在星级表体力列上。
                        fusionSelection = fusionSelection,
                        // 售后服务是否开了任意一项：控制增幅攻击力 / 增幅产量这类派生列的显隐。
                        showServiceDerived = hasActiveService,
                    )
                }
            }
        }

        CardCalculationSheet(
            show = showCalculation,
            // 自己走攻击路线、或会作为拐参与别人计算的卡，弹层最顶上挂一张攻击力公式小抄。
            showAttackFormula = card.affectsAttackCalculation,
            // 售后服务里有攻速加成的卡（图鉴的「攻速提升」），再跟一张攻速计算机制小抄。
            showAttackSpeedFormula = card.affectsAttackSpeedCalculation,
            // 涉及产能计算的卡（产火卡与产能增幅卡：炎焱兔 / 防萤草灯笼二转）再挂一张产火公式小抄。
            showProductionFormula = card.affectsProductionCalculation,
            sources = calculationSources,
            enabled = enabledSources,
            fusion = card.fusion,
            fusionSelection = fusionSelection,
            onFusionSelectionChange = { fusionSelection = it },
            crystal = card.crystal,
            crystalSelection = crystalSelection,
            onCrystalSelectionChange = { crystalSelection = it },
            amplifyToggle = card.amplifyToggle,
            amplifyToggleEnabled = amplifyToggleEnabled,
            onAmplifyToggleChange = { amplifyToggleEnabled = it },
            // 叠加增幅滑杆（元气牛）：场上同类卡只数滑杆，系数乘在基础攻击力上。
            stackAmplify = card.stackAmplify,
            stackCount = stackCount,
            onStackCountChange = { stackCount = it },
            // 档位增幅：拐卡（欧若拉 / 弗雷 / 塔利亚）在长按拐卡的弹层里调；攻击卡（里格神使 /
            // 赫斯提亚神使 / 雪球兔）自己的叠加增幅（attackMultiplier）在自己卡的售后服务里调，
            // 打开后只给增幅攻击力里补出的那一列乘倍率，列本身常驻展示。
            crossRowBoost = card.crossRowBoost?.takeIf { it.attackMultiplier != null },
            crossRowBoostEnabled = crossRowBoostEnabled,
            onCrossRowBoostChange = { crossRowBoostEnabled = it },
            goldenSupport = card.goldenSupport,
            goldenSupportSelection = goldenSupportSelection,
            onGoldenSupportSelectionChange = { goldenSupportSelection = it },
            // 副武器增伤宝石：房主 / 房客各一节，倍率乘在总攻击力上（金卡援护之后、承载之前）。
            weaponGem = weaponGemSelection,
            onWeaponGemChange = { weaponGemSelection = it },
            showWeaponGem = card.affectsWeaponGemCalculation,
            carry = card.carry,
            carrySelection = carrySelection,
            carryAttack = carryAttack,
            onCarrySelectionChange = { carrySelection = it },
            // 长按承载的说明行：再叠一层被承载卡的售后服务，细调它的食神谱 / 结晶。
            onOpenCarryService = { showCarryService = true },
            amplifierSlots = card.amplifierSlots,
            amplifierSelection = amplifierSelection,
            onAmplifierSelectionChange = { amplifierSelection = it },
            amplifierServices = amplifierAdjustments,
            // 长按选中的拐卡：再叠一层售后服务弹层，细调那张拐卡自己的倍率。
            onOpenAmplifierService = { category, cardId, formIndex ->
                val target = CardLibrary.cardOf(cardId)
                amplifierServiceTarget = target
                amplifierServiceForm = formIndex
                amplifierServiceCategory = category
                // 换长按对象时把叠卡那一层关掉，不让上一张卡的弹层状态留着。
                showAmplifierStackService = false
                showAmplifierService = target != null
            },
            onToggle = { id, enabled ->
                enabledSources = if (enabled) enabledSources + id else enabledSources - id
            },
            // 跳到这条食神谱的详情页；弹层不跟着关（showCalculation 不动），
            // 从详情页退回来还停在原来的售后服务里。
            onOpenCookery = { cookeryImage -> navigator.push(Route.CookeryDetail(cookeryImage)) },
            onDismissRequest = { showCalculation = false },
        )

        // 长按拐卡调出来的售后服务：同一套弹层，换成那张拐卡自己的计算项。
        // 拐卡不会再吃别家的拐（拐槽留空），金卡援护也只属于金卡；
        // 这一层只用来调攻击力：公式小抄与非攻击力条目（体力 / 冷却 / 攻速）都收起来。
        amplifierServiceTarget?.let { amplifier ->
            val adjustment = amplifierAdjustments[amplifier.id] ?: AmplifierAdjustment()
            // 五谷丰登一转 / 二转的「叠加增幅」：第二张五向增幅卡的槽位随长按的形态变化，
            // 不转形态或其它拐卡这里为 null，弹层里不出现这一节。
            val stackStage = amplifier.forms.getOrNull(amplifierServiceForm)?.stage
            val stackSlot = if (amplifier === GrainHarvestCard &&
                (stackStage == CardStage.First || stackStage == CardStage.Second)
            ) {
                grainHarvestStackSlot(stackStage)
            } else {
                null
            }
            // 五谷丰登自己在五向槽里的倍率：叠加状态行用它算出「相加再减 1」的结果。
            val stackSelfValue = remember(
                amplifier,
                stackStage,
                amplifierSelection,
                amplifierAdjustments,
            ) {
                if (stackSlot == null) return@remember null
                val pick = amplifierSelection.pickAt(AmplifierCategory.FiveWay)
                val bonus = amplifierAdjustments[amplifier.id]?.let { amplifier.amplifierBonus(it) } ?: 0.0
                amplifierValue(AmplifierRef(amplifier.id, AmplifierCategory.FiveWay), pick, bonus)
            }
            CardCalculationSheet(
                show = showAmplifierService,
                showAttackFormula = false,
                showAttackSpeedFormula = false,
                sources = remember(amplifier) { amplifier.calculationSources() },
                enabled = adjustment.enabled,
                attackSourcesOnly = true,
                fusion = amplifier.fusion,
                fusionSelection = adjustment.fusion,
                onFusionSelectionChange = { selection ->
                    amplifierAdjustments = amplifierAdjustments +
                        (amplifier.id to adjustment.copy(fusion = selection))
                },
                crystal = amplifier.crystal,
                crystalSelection = adjustment.crystal,
                onCrystalSelectionChange = { selection ->
                    amplifierAdjustments = amplifierAdjustments +
                        (amplifier.id to adjustment.copy(crystal = selection))
                },
                amplifyToggle = amplifier.amplifyToggle,
                amplifyToggleEnabled = adjustment.amplifyToggle,
                onAmplifyToggleChange = { enabled ->
                    amplifierAdjustments = amplifierAdjustments +
                        (amplifier.id to adjustment.copy(amplifyToggle = enabled))
                },
                // 档位增幅（欧若拉神使的跨行、弗雷神使的叠加）：只有长按的正是终转形态才给这一节。
                // 开关状态存在这一路的槽位选择里，打开用叠满行，关闭退回「四转倍率」。
                // 攻击卡自己的叠加（里格神使）没有 boostedRow，不改变它给出的拐倍率，这里不列。
                crossRowBoost = amplifier.crossRowBoost?.takeIf {
                    it.boostedRow != null && amplifier.forms.getOrNull(amplifierServiceForm)?.stage == it.stage
                },
                crossRowBoostEnabled = amplifierServiceCategory?.let { amplifierSelection.pickAt(it) }
                    ?.crossRowBoost == true,
                onCrossRowBoostChange = { enabled ->
                    amplifierServiceCategory?.let { category ->
                        amplifierSelection = amplifierSelection.withPick(
                            category,
                            amplifierSelection.pickAt(category).copy(crossRowBoost = enabled),
                        )
                    }
                },
                goldenSupport = null,
                goldenSupportSelection = GoldenSupportSelection(),
                onGoldenSupportSelectionChange = {},
                // 拐卡自己不再承载其它卡。
                carry = null,
                carrySelection = CarrySelection(),
                carryAttack = 0,
                onCarrySelectionChange = {},
                onOpenCarryService = {},
                amplifierSlots = emptyList(),
                amplifierSelection = AmplifierSelection(),
                onAmplifierSelectionChange = {},
                amplifierServices = emptyMap(),
                onOpenAmplifierService = { _, _, _ -> },
                // 五谷丰登一转 / 二转的叠加增幅：选第二张五向增幅卡，
                // 它的倍率与五谷自己的倍率相加再减 1（第二张卡的星级与售后服务另调）。
                amplifierStackSlot = stackSlot,
                amplifierStack = adjustment.stack ?: AmplifierStack(),
                amplifierStackSelfValue = stackSelfValue,
                onAmplifierStackChange = { stack ->
                    amplifierAdjustments = amplifierAdjustments +
                        (amplifier.id to adjustment.copy(stack = stack))
                },
                onOpenAmplifierStackService = { _, cardId, formIndex ->
                    val target = CardLibrary.cardOf(cardId)
                    amplifierStackTarget = target
                    amplifierStackForm = formIndex
                    showAmplifierStackService = target != null
                },
                onToggle = { id, enabled ->
                    val next = if (enabled) adjustment.enabled + id else adjustment.enabled - id
                    amplifierAdjustments = amplifierAdjustments +
                        (amplifier.id to adjustment.copy(enabled = next))
                },
                // 食神谱卡同样能点进详情页：这层弹层不关，退回来接着调。
                onOpenCookery = { cookeryImage -> navigator.push(Route.CookeryDetail(cookeryImage)) },
                onDismissRequest = { showAmplifierService = false },
                // 标题按长按的那枚形态写：三转 / 四转 / 终转各报各的卡名。
                title = amplifier.forms.getOrNull(amplifierServiceForm)?.name ?: amplifier.primaryName,
            )
        }

        // 长按叠加增幅里的第二张五向增幅卡：用同一套弹层调它自己的食神谱 / 结晶，
        // 这些加成会叠到它给出的倍率上，再与五谷丰登的倍率相加。
        amplifierServiceTarget?.let { amplifier ->
            amplifierStackTarget?.let { stackCard ->
                val serviceAdjustment = amplifierAdjustments[amplifier.id] ?: AmplifierAdjustment()
                val stack = serviceAdjustment.stack
                if (stack != null) {
                    val stackAdjustment = stack.adjustment
                    fun updateStackAdjustment(next: AmplifierAdjustment) {
                        amplifierAdjustments = amplifierAdjustments +
                            (amplifier.id to serviceAdjustment.copy(
                                stack = stack.copy(adjustment = next),
                            ))
                    }
                    CardCalculationSheet(
                        show = showAmplifierStackService,
                        showAttackFormula = false,
                        showAttackSpeedFormula = false,
                        sources = remember(stackCard) { stackCard.calculationSources() },
                        enabled = stackAdjustment.enabled,
                        attackSourcesOnly = true,
                        fusion = stackCard.fusion,
                        fusionSelection = stackAdjustment.fusion,
                        onFusionSelectionChange = { selection ->
                            updateStackAdjustment(stackAdjustment.copy(fusion = selection))
                        },
                        crystal = stackCard.crystal,
                        crystalSelection = stackAdjustment.crystal,
                        onCrystalSelectionChange = { selection ->
                            updateStackAdjustment(stackAdjustment.copy(crystal = selection))
                        },
                        amplifyToggle = stackCard.amplifyToggle,
                        amplifyToggleEnabled = stackAdjustment.amplifyToggle,
                        onAmplifyToggleChange = { enabled ->
                            updateStackAdjustment(stackAdjustment.copy(amplifyToggle = enabled))
                        },
                        // 第二张卡只参与倍率相加：它自己不再叠第三张，档位增幅也用不上
                        // （弗雷神使的终转不在候选里）。
                        crossRowBoost = null,
                        crossRowBoostEnabled = false,
                        onCrossRowBoostChange = {},
                        goldenSupport = null,
                        goldenSupportSelection = GoldenSupportSelection(),
                        onGoldenSupportSelectionChange = {},
                        carry = null,
                        carrySelection = CarrySelection(),
                        carryAttack = 0,
                        onCarrySelectionChange = {},
                        onOpenCarryService = {},
                        amplifierSlots = emptyList(),
                        amplifierSelection = AmplifierSelection(),
                        onAmplifierSelectionChange = {},
                        amplifierServices = emptyMap(),
                        onOpenAmplifierService = { _, _, _ -> },
                        onToggle = { id, enabled ->
                            val next = if (enabled) {
                                stackAdjustment.enabled + id
                            } else {
                                stackAdjustment.enabled - id
                            }
                            updateStackAdjustment(stackAdjustment.copy(enabled = next))
                        },
                        // 食神谱卡同样能点进详情页：这层弹层不关，退回来接着调。
                        onOpenCookery = { cookeryImage ->
                            navigator.push(Route.CookeryDetail(cookeryImage))
                        },
                        onDismissRequest = { showAmplifierStackService = false },
                        // 标题按长按的那枚形态写：五谷丰登自身 / 龙须面 / 弗雷神使各报各的。
                        title = stackCard.forms.getOrNull(amplifierStackForm)?.name
                            ?: stackCard.primaryName,
                    )
                }
            }
        }

        // 长按「承载」说明行调出来的售后服务：被承载卡自己的计算项，拐卡小节留空——
        // （三向）小笼包直接放在国王体内，吃不到外面的拐；这一层同样只调攻击力，
        // 非攻击力条目与公式小抄都收起来，食神谱改了，滑杆标题里的附加攻击力跟着变。
        card.carry?.let { carry ->
            CardCalculationSheet(
                show = showCarryService,
                showAttackFormula = false,
                showAttackSpeedFormula = false,
                sources = remember(carry) { carry.card.calculationSources() },
                enabled = carryAdjustment.enabled,
                attackSourcesOnly = true,
                fusion = carry.card.fusion,
                fusionSelection = carryAdjustment.fusion,
                onFusionSelectionChange = { selection ->
                    carryAdjustment = carryAdjustment.copy(fusion = selection)
                },
                crystal = carry.card.crystal,
                crystalSelection = carryAdjustment.crystal,
                onCrystalSelectionChange = { selection ->
                    carryAdjustment = carryAdjustment.copy(crystal = selection)
                },
                amplifyToggle = carry.card.amplifyToggle,
                amplifyToggleEnabled = carryAdjustment.amplifyToggle,
                onAmplifyToggleChange = { enabled ->
                    carryAdjustment = carryAdjustment.copy(amplifyToggle = enabled)
                },
                // 被承载卡不会作为拐卡被长按，跨行增幅与这一层无关。
                crossRowBoost = null,
                crossRowBoostEnabled = false,
                onCrossRowBoostChange = {},
                goldenSupport = null,
                goldenSupportSelection = GoldenSupportSelection(),
                onGoldenSupportSelectionChange = {},
                carry = null,
                carrySelection = CarrySelection(),
                carryAttack = 0,
                onCarrySelectionChange = {},
                onOpenCarryService = {},
                amplifierSlots = emptyList(),
                amplifierSelection = AmplifierSelection(),
                onAmplifierSelectionChange = {},
                amplifierServices = emptyMap(),
                onOpenAmplifierService = { _, _, _ -> },
                onToggle = { id, enabled ->
                    carryAdjustment = carryAdjustment.copy(
                        enabled = if (enabled) {
                            carryAdjustment.enabled + id
                        } else {
                            carryAdjustment.enabled - id
                        },
                    )
                },
                // 食神谱卡同样能点进详情页：这层弹层不关，退回来接着调。
                onOpenCookery = { cookeryImage -> navigator.push(Route.CookeryDetail(cookeryImage)) },
                onDismissRequest = { showCarryService = false },
                title = carry.card.primaryName,
            )
        }
        CardDetailExportSheet(
            card = card,
            show = showExportActions,
            onDismiss = { showExportActions = false },
            onRenderImage = {
                exportCardImage(
                    renderer = renderer,
                    env = env,
                    settings = appSettings,
                    card = card,
                    bonus = bonus,
                    amplifyBonus = amplifyBonus,
                    inputs = attackInputs,
                    productionInputs = productionInputs,
                    calculationSources = calculationSources,
                    enabledSources = enabledSources,
                    fusionSelection = fusionSelection,
                    crystalSelection = crystalSelection,
                    amplifyToggleEnabled = amplifyToggleEnabled,
                    stackCount = stackCount,
                    crossRowBoostEnabled = crossRowBoostEnabled,
                    amplifierSelection = amplifierSelection,
                    amplifierAdjustments = amplifierAdjustments,
                    goldenSupportSelection = goldenSupportSelection,
                    weaponGem = weaponGemSelection,
                    carrySelection = carrySelection,
                    carryAttack = carryAttack,
                    showServiceDerived = hasActiveService,
                    statsColumnWidth = exportStatsColumnWidth,
                )
            },
        )
    }
}

/**
 * 「基本资料」版块：警告提示（若有）→ 大图墙 → 基础信息（各形态 + 耗能）→ 转职凭证 → 固定属性 → 人话解释
 * → 相关卡片 → 小贴士。
 *
 * 警告提示放在最顶部（[WarningCard] 的标题 + 摘要版本）：标题取 [DefenseCard.warningTitle]
 * （默认「劝退提示」），CSV 原文作摘要，
 * 淡粉底 + 亮红字比小贴士里的正文显眼，用户一进页面就能看到。
 *
 * 人话解释里的「单朵35」这类固定产火数字由 [productionInputs] 换成增幅后的单值
 * （储能产火卡专属，结晶 / 食神谱 / 产能增幅卡都参与）；「攻击力」条目由 [attackInputs]
 * 按攻击力公式换成各形态的增幅攻击力（固定形态攻击力卡专属，拐卡与全能增幅都参与）。
 *
 * 食神谱的开关项在「售后服务」弹层（与图鉴、品阶放在一起按来源分组），
 * 这里不铺食神谱卡；图鉴加成也不在这里，留给「各种数据」版块。
 * 人话解释直接铺开正文；小贴士每个 `## ` 小节单独一张卡，按 Markdown 渲染。
 *
 * 相关卡片按合成关系的两个方向展示：金卡页列两张原材料（二转形态），原材料页反过来列
 * 它合成的那张金卡（不转形态）；融合卡页列四张材料卡（二转形态），材料卡页反过来列
 * 融合卡的对应形态。点击都进对应详情页。
 *
 * 相关卡片区还自动追加增幅名单入口（[AmplifierRoster.entriesOf]）：被平射 / 投掷 / 五向 /
 * 固定轨迹 / 产能增幅卡整类增幅的卡列一条整类入口，逐卡指定的追踪 / 喷壶增幅卡各列一条
 * 单卡入口（摘要写明形态限定）；自己就是增幅卡的页末尾多一条「查看此卡片的增幅名单」。
 * 名单从各卡自己的 amplifierSlots 推导，不再手工维护增幅名单。
 */
@Composable
private fun CardBaseInfoTab(
    card: DefenseCard,
    padding: PaddingValues,
    bonus: CalculationBonus,
    productionInputs: ProductionInputs,
    attackInputs: AttackInputs,
) {
    val explanationEntries = remember(card) { card.traits }
    val noteSections = remember(card) { card.notes.toNoteSections() }
    val amplifierEntries = remember(card) { AmplifierRoster.entriesOf(card) }
    val settings = LocalAppSettings.current
    val formImageMode = settings.cardFormImageMode
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val navigator = LocalNavigator.current
    // 小贴士里的链接：B 站视频只在 Android 端复用应用内播放页（桌面端 bilibiliVideoBvid 恒为 null），
    // 其余外链一律交给浏览器。
    val onNoteLinkClick: (String) -> Unit = { url ->
        val bvid = bilibiliVideoBvid(url)
        if (bvid != null) {
            navigator.push(Route.BilibiliVideo(bvid = bvid, title = "视频"))
        } else {
            openUrl(env, toaster, url)
        }
    }
    LazyColumn(
        // 铺满内容区：内容不满一屏时空白处的手势也能进列表，顶栏折叠与回弹才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 12.dp,
            // 末尾留白与一级页（目录页也是 12dp）一致：Scaffold 的 bottom padding
            // 已经含底栏高度，这里只补底栏与最后一张卡之间那一点缝隙。
            bottom = padding.calculateBottomPadding() + 12.dp,
        ),
    ) {
        if (card.warning.isNotBlank()) {
            item(key = "warning") { WarningCard(title = card.warningTitle, summary = card.warning) }
        }
        item(key = "gallery") {
            FormGallery(
                forms = card.forms,
                animated = formImageMode == CardFormImageMode.Animated,
                adaptiveCanvas = settings.cardFormCanvasMode == CardFormCanvasMode.Adaptive,
            )
        }
        item(key = "baseInfoTitle") { SmallTitle("基础信息") }
        item(key = "baseInfo") { FormListCard(card.forms, card.profile) }
        items(card.certificates, key = { "certificate-${it.title}" }) { certificate ->
            CertificateCard(certificate)
        }
        item(key = "profile") { ProfileCards(card.profile, bonus) }
        if (explanationEntries.isNotEmpty()) {
            item(key = "traitsTitle") { SmallTitle("人话解释") }
            // 人话解释的条目用下标进 key：同一张卡可能出现同名条目。
            itemsIndexed(
                explanationEntries,
                key = { index, trait -> "trait-$index-${trait.fullText}" },
            ) { _, trait ->
                TraitCard(
                    trait = trait,
                    card = card,
                    productionInputs = productionInputs,
                    attackInputs = attackInputs,
                )
            }
        }
        if (card.relatedCards.isNotEmpty() || amplifierEntries.isNotEmpty()) {
            item(key = "relatedCardsTitle") { SmallTitle("相关卡片") }
            // 一条一张卡：每张卡只放一个 BasicComponent，卡片之间的节奏与凭证、人话解释一致。
            items(card.relatedCards, key = { "related-${it.form.image}" }) { relation ->
                RelatedCardItem(relation)
            }
            // 增幅名单入口：整类 / 单卡入口带代表形态卡图，拐卡自身入口带右箭头。
            items(amplifierEntries, key = { "amplifier-${it.key}" }) { entry ->
                AmplifierRosterEntryItem(entry)
            }
        }
        if (noteSections.isNotEmpty()) {
            item(key = "notesTitle") { SmallTitle("小贴士") }
            // 每个 `## ` 小节单独一张卡，不把多段说明挤进同一张卡。
            itemsIndexed(noteSections, key = { index, _ -> "note-$index" }) { _, section ->
                NoteSectionCard(
                    section = section,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = ContentSidePadding)
                        .padding(bottom = 10.dp),
                    onLinkClick = onNoteLinkClick,
                )
            }
        }
    }
}

/**
 * 顶部大图墙：每种形态一张 `_big` 大图，名称放在图下方居中。
 *
 * 1-3 种形态排一行，4 种（金卡）排两行。
 * 单张最大 180dp：一行放三张时按可用宽度等分，避免窄屏被裁掉。
 *
 * [animated] 为 true 时大图展示动态形象（加载失败回退静态图）；数据导出沿用默认的静态图。
 * [adaptiveCanvas] 默认为 false（与设置里的默认「固定尺寸」一致），仅在启用动态形象且为 true 时
 * 画布宽度固定、高度按公共画布比例自适应；否则动态图仍限制在 200×175 的固定画布里。
 * [horizontalPadding] 是左右边距：详情页用页面标准边距；放进自带左右留白的弹层面板时传 `0.dp`，
 * 避免两层缩进叠加。[showNames] 为 false 时不显示大图下方的形态名（调用方已用别处展示名称）。
 * [gameAssets] 为 true 时大图（及动态图的静态回退）直读官方 CDN 的游戏素材，不依赖 App 数据包，
 * 用于「本期新卡」这类必须第一时间看到内容的场景。
 */
@Composable
internal fun FormGallery(
    forms: List<CardForm>,
    animated: Boolean = false,
    adaptiveCanvas: Boolean = false,
    horizontalPadding: Dp = ContentSidePadding,
    showNames: Boolean = true,
    gameAssets: Boolean = false,
) {
    val rows = if (forms.size <= 3) listOf(forms) else forms.chunked(2)
    val nameMeasurer = rememberTextMeasurer()
    val density = LocalDensity.current
    // 名称的基础样式：与 Text 默认的 style 同源，测量和渲染用同一份（字距 / 行高一致）。
    val nameBaseStyle = MiuixTheme.textStyles.main
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding)
            .padding(bottom = 12.dp),
    ) {
        val gap = 8.dp
        // 按「最宽那一行」算单张宽度：4 形态时是一行两张，不能被 3 除。
        val perRow = rows.maxOf { it.size }
        val itemWidth = minOf(BigImageMaxWidth, (maxWidth - gap * (perRow - 1)) / perRow)
        // 整组形态名共用一档字号：按最长的那张算，算出来比 20sp 小就全部一起缩。
        val nameSize = remember(forms, itemWidth, density, nameBaseStyle, showNames) {
            if (showNames) {
                unifiedFormNameSize(
                    names = forms.map { it.name },
                    maxWidthPx = with(density) { itemWidth.toPx() }.roundToInt(),
                    baseStyle = nameBaseStyle,
                    measurer = nameMeasurer,
                )
            } else {
                FormNameMaxSize
            }
        }
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            rows.forEach { rowForms ->
                FormRow(
                    forms = rowForms,
                    itemWidth = itemWidth,
                    gap = gap,
                    nameSize = nameSize,
                    showNames = showNames,
                    animated = animated,
                    adaptiveCanvas = adaptiveCanvas,
                    gameAssets = gameAssets,
                )
            }
        }
    }
}

/**
 * 一行形态大图。
 *
 * 静态图模式与动态图的「固定尺寸」偏好沿用 200×175 固定画布；
 * 动态图选了「自适应」时不限制画布高度：宽度固定为 [itemWidth]，每个形态按公共画布宽高比
 * 算出自然高度，同一行统一取最高值当画布高度，较矮的动图靠下摆放，一行内底边与形态名对齐。
 */
@Composable
private fun FormRow(
    forms: List<CardForm>,
    itemWidth: Dp,
    gap: Dp,
    nameSize: TextUnit,
    showNames: Boolean,
    animated: Boolean,
    adaptiveCanvas: Boolean,
    gameAssets: Boolean,
) {
    // 只有动态图 + 自适应画布时才按公共画布宽高比放开高度，其余情况一律 200×175 固定画布。
    val adaptive = animated && adaptiveCanvas
    val aspectRatios = if (adaptive) {
        forms.map { form ->
            key(form.image) { rememberFormAnimAspectRatio(form.image) }
        }
    } else {
        List(forms.size) { BigImageAspectRatio }
    }
    // 固定宽度下高度 = 宽度 / 宽高比；取最小宽高比得到行内最高值。
    val imageHeight = aspectRatios.minOrNull()?.let { itemWidth / it } ?: (itemWidth / BigImageAspectRatio)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
    ) {
        forms.forEachIndexed { index, form ->
            FormPoster(
                form = form,
                width = itemWidth,
                imageHeight = imageHeight,
                imageAspectRatio = aspectRatios[index],
                nameSize = nameSize,
                showNames = showNames,
                animated = animated,
                gameAssets = gameAssets,
            )
        }
    }
}

/**
 * 形态动图公共画布的宽高比；加载中或不可用（回退静态图）时按静态大图比例占位。
 *
 * 动图就绪后比例变化用弹簧平滑过渡，避免首次加载完成时画布高度突然跳开。
 */
@Composable
private fun rememberFormAnimAspectRatio(formId: String): Float {
    val stateFlow = remember(formId) { CardAnimations.stateFlow(formId) }
    val state by stateFlow.collectAsState()
    val target = (state as? CardAnimState.Ready)?.animation?.let { animation ->
        if (animation.canvasWidth > 0 && animation.canvasHeight > 0) {
            animation.canvasWidth.toFloat() / animation.canvasHeight
        } else {
            BigImageAspectRatio
        }
    } ?: BigImageAspectRatio
    val aspectRatio by animateFloatAsState(
        targetValue = target,
        animationSpec = FormCanvasExpandSpec,
        label = "formAnimAspectRatio",
    )
    return aspectRatio
}

/**
 * 形态名的统一字号：从 20sp 逐级试到 12sp，取第一个「最长的名字也放得下」的档位。
 *
 * 用真实的测量器量单行自然宽度（不限宽度），口径与 Text 的渲染一致
 * （粗体、单行、同一份基础 TextStyle）。限宽测量会被截断成「永远放得下」，
 * 判不出超宽，长名字便不会缩字。
 */
private fun unifiedFormNameSize(
    names: List<String>,
    maxWidthPx: Int,
    baseStyle: TextStyle,
    measurer: TextMeasurer,
): TextUnit {
    val minSize = FormNameMinSize.value.toInt()
    var sizeSp = FormNameMaxSize.value.toInt()
    while (sizeSp > minSize) {
        val size = sizeSp.sp
        val style = baseStyle.copy(fontSize = size, fontWeight = FontWeight.Bold)
        val fits = names.all { name ->
            measurer.measure(
                text = name,
                style = style,
                maxLines = 1,
                softWrap = false,
            ).size.width <= maxWidthPx
        }
        if (fits) return size
        sizeSp -= 1
    }
    return FormNameMinSize
}

/**
 * 一张大图 + 形态名；[animated] 为 true 时大图走动态形象。
 *
 * 动态图模式下画布高度取本行统一值 [imageHeight]，动图按自身公共画布宽高比 [imageAspectRatio]
 * 算出实际高度，靠下摆放在画布里，与同行的其他形态底边对齐。
 * [gameAssets] 为 true 时大图与动态图的静态回退改走 [GameCardImage]（官方 CDN 游戏素材）。
 */
@Composable
private fun FormPoster(
    form: CardForm,
    width: Dp,
    imageHeight: Dp,
    imageAspectRatio: Float,
    nameSize: TextUnit,
    showNames: Boolean,
    animated: Boolean,
    gameAssets: Boolean,
) {
    Column(
        modifier = Modifier.width(width),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (animated) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(imageHeight),
                contentAlignment = Alignment.BottomCenter,
            ) {
                AnimatedCardImage(
                    formId = form.image,
                    staticImageId = form.bigImage,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(imageAspectRatio),
                    contentDescription = form.name,
                    gameAssets = gameAssets,
                )
            }
        } else {
            val imageModifier = Modifier
                .fillMaxWidth()
                .aspectRatio(BigImageAspectRatio)
            if (gameAssets) {
                GameCardImage(
                    id = form.bigImage,
                    modifier = imageModifier,
                    contentDescription = form.name,
                    contentScale = ContentScale.Fit,
                )
            } else {
                PackImage(
                    id = form.bigImage,
                    modifier = imageModifier,
                    contentDescription = form.name,
                    contentScale = ContentScale.Fit,
                )
            }
        }
        if (showNames) {
            Text(
                text = form.name,
                modifier = Modifier.padding(top = 4.dp),
                fontSize = nameSize,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                // 极端长名在 12sp 仍放不下时出省略号，而不是硬切掉。
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** 基础信息：一张卡里依次列出每个形态的名字、能力与卡图，末尾一行是耗能。 */
@Composable
internal fun FormListCard(forms: List<CardForm>, profile: CardProfile) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        cornerRadius = 20.dp,
    ) {
        forms.forEach { form ->
            BasicComponent(
                title = form.name,
                summary = form.ability.ifEmpty { null },
                // 空 onClick 只为拿按压反馈：这一行没有跳转目标。
                onClick = {},
                endActions = {
                    PackImage(
                        id = form.image,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(width = FormThumbWidth, height = FormThumbHeight),
                        contentDescription = form.name,
                        contentScale = ContentScale.Fit,
                    )
                },
            )
        }
        // 耗能跟着形态走（「10/15/20」），与凭证的总花费同一套左右排布。
        LabelValueRow(title = "耗能", value = profile.energy)
    }
}

/**
 * 相关卡片的一条：合成关系的入口，一条一张卡。
 *
 * 金卡页是两张原材料（二转形态），原材料页是合成出的那张金卡（不转形态）；
 * 融合卡页是四张材料卡（二转形态），材料卡页反过来是融合卡对应的融合形态（初级融合 / 深度融合 / 灵魂融合）。
 * 右侧是这一条要展示的形态卡图，点整行进它自己的数据详情页（新开一页，返回回到本卡）。
 * 点击与 Sink 按压反馈挂在卡片本身，与目录页的防御卡行同一套手感。
 */
@Composable
private fun RelatedCardItem(relation: RelatedCard) {
    val navigator = LocalNavigator.current
    val form = relation.form
    // 一镜到底的起点绑定这次入栈实际使用的 key：同一张卡已经在栈里时会换实例号。
    val target = rememberNavExpansionTarget(Route.CardDetail(form.image))
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp)
            // 「一镜到底」的起点直接挂在卡片上：一条一行，卡片本身就是那一行，圆角用默认的 20dp。
            .navExpansionSource(target),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = { navigator.push(target) },
        cornerRadius = 20.dp,
    ) {
        BasicComponent(
            title = form.name,
            summary = relation.summary,
            endActions = {
                PackImage(
                    id = form.image,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(width = FormThumbWidth, height = FormThumbHeight),
                    contentDescription = form.name,
                    contentScale = ContentScale.Fit,
                )
            },
        )
    }
}

/**
 * 相关卡片区的一条增幅名单入口，数据由 [AmplifierRoster.entriesOf] 自动推导。
 *
 * 整类 / 单卡增幅入口（[AmplifierRoster.Entry.image] 非空）第一行是主名 / 摘要与右侧
 * 代表形态卡图（单卡限定了形态时取第一个允许形态，如塔利亚限四转起就显示四转图），
 * 形态限定 / 固定倍率不混进摘要，拆成卡片第二行的气泡标签（[BubbleTags]：
 * 如「四转及以上形态」「固定 ×1.3」），与内容直达的入口气泡同色；整卡宽度自动折行，
 * 宽屏时多枚标签并排在同一行。排版与目录页的 `DefenseCardRow` 一致：16dp insideMargin、
 * headline1 Medium 标题、body2 摘要；不用 BasicComponent 是因为它的副标题塞不下额外的标签行。
 *
 * 拐卡自身入口（「查看此卡片的增幅名单」）没有对应卡图，用标准 `ArrowPreference` 布局，
 * 右箭头由它自己画。点整行进增幅名单页（新开一页，返回回到本卡），
 * 点击与 Sink 按压反馈挂在卡片本身，与目录页的防御卡行、相关卡片同一套手感。
 */
@Composable
private fun AmplifierRosterEntryItem(entry: AmplifierRoster.Entry) {
    val navigator = LocalNavigator.current
    // 一镜到底的起点绑定这次入栈实际使用的 key：同一份名单已经在栈里时会换实例号。
    val target = rememberNavExpansionTarget(Route.AmplifierRoster(entry.key))
    val image = entry.image
    if (image == null) {
        // 拐卡自身入口（「查看此卡片的增幅名单」）：与账号列表、查看器动作卡同一个写法，
        // 标题 / 摘要 / 右箭头全交给 ArrowPreference；点击与 Sink 按压反馈留给外层 AppCard，
        // 内层不传 onClick，否则它会再挂一层 clickable，把卡片的反馈和点击都挡掉。
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ContentSidePadding)
                .padding(bottom = 10.dp)
                .navExpansionSource(target),
            cornerRadius = 20.dp,
            pressFeedbackType = PressFeedbackType.Sink,
            showIndication = true,
            onClick = { navigator.push(target) },
        ) {
            ArrowPreference(
                title = entry.title,
                summary = entry.summary,
            )
        }
        return
    }
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp)
            .navExpansionSource(target),
        cornerRadius = 20.dp,
        insideMargin = BasicComponentDefaults.InsideMargin,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = { navigator.push(target) },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.title,
                    style = MiuixTheme.textStyles.headline1,
                    fontWeight = FontWeight.Medium,
                    color = MiuixTheme.colorScheme.onSurfaceContainer,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = entry.summary,
                    modifier = Modifier.padding(top = 4.dp),
                    style = MiuixTheme.textStyles.body2,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                )
            }
            PackImage(
                id = image,
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(width = FormThumbWidth, height = FormThumbHeight),
                contentDescription = entry.title,
                contentScale = ContentScale.Fit,
            )
        }
        BubbleTags(
            tags = entry.tags,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

/**
 * 转职凭证。只有普通卡有凭证，且只在 `transfer_certificate_info` 不是「无」时才展示。
 *
 * 手机与 PAD 两种排法：手机上凭证图在竖屏里横向排不开，换成一张凭证一行。
 */
@Composable
private fun CertificateCard(certificate: TransferCertificate) {
    if (isTabletLayout()) {
        CertificateCardTablet(certificate)
    } else {
        CertificateCardPhone(certificate)
    }
}

/**
 * PAD 版：左侧标题与「价格 / 解锁层数」，右侧并排这一步要用的几张凭证图。
 *
 * 宽度足够放下三张 44dp 的凭证，一张卡就能看全这一步的信息。
 */
@Composable
private fun CertificateCardTablet(certificate: TransferCertificate) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        cornerRadius = 20.dp,
    ) {
        BasicComponent(
            title = certificate.title,
            summary = "价格：${certificate.priceSummary}\n解锁层数：${certificate.layerSummary}",
            // 空 onClick 只为拿按压反馈：这一行没有跳转目标。
            onClick = {},
            endActions = {
                Row(
                    modifier = Modifier.padding(start = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    certificate.pieces.forEach { piece ->
                        PackImage(
                            id = piece.image,
                            modifier = Modifier.size(CertificateImageSize),
                            contentDescription = certificate.title,
                            contentScale = ContentScale.Fit,
                        )
                    }
                }
            },
        )
    }
}

/**
 * 手机版：一张凭证一条，最后一条单独说这一步的总花费。
 *
 * 三张图并排会把左侧文字挤成两三行；拆开之后每行只留一张 44dp 的图，
 * 价格与解锁层数也能各自完整显示。
 */
@Composable
internal fun CertificateCardPhone(certificate: TransferCertificate) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        cornerRadius = 20.dp,
    ) {
        certificate.pieces.forEachIndexed { index, piece ->
            val name = certificate.pieceName(index)
            BasicComponent(
                title = name,
                summary = "价格：${certificate.unitPrice}威望，解锁层数：${piece.layer}",
                // 空 onClick 只为拿按压反馈：这一行没有跳转目标。
                onClick = {},
                endActions = {
                    PackImage(
                        id = piece.image,
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(CertificateImageSize),
                        contentDescription = name,
                        contentScale = ContentScale.Fit,
                    )
                },
            )
        }
        // 末尾汇总一条：这一步一共要花多少威望。
        LabelValueRow(title = "总花费", value = "${certificate.totalPrice}威望")
    }
}

/**
 * 「标题在左、数值在右」的一行。
 *
 * 耗能在基础信息卡、总花费在凭证卡，两处放在页面不同位置，靠这一行保证排布一致：
 * 标题不带冒号，数值靠行尾对齐。
 *
 * 右侧直接用 BasicComponent 标题那套排版（headline1 字号 + Medium + onBackground），
 * 两边字号字重一模一样，看上去才是同一行的两半，而不是「标题 + 备注」。
 */
@Composable
private fun LabelValueRow(title: String, value: String) {
    BasicComponent(
        title = title,
        endActions = {
            Text(
                text = value,
                fontSize = MiuixTheme.textStyles.headline1.fontSize,
                fontWeight = FontWeight.Medium,
                color = MiuixTheme.colorScheme.onBackground,
                textAlign = TextAlign.End,
            )
        },
        // 空 onClick 只为拿按压反馈：这一行没有跳转目标。
        onClick = {},
    )
}

/**
 * 四张固定属性卡：体力 / 冷却时间 / 所属分类 / 作为副卡（耗能已并入基础信息卡）。
 *
 * 体力与冷却时间跟着「参与计算」里开着的食神谱变：体力逐形态乘倍率，冷却时间减秒数；
 * 关掉对应食神谱就恢复原文，关全部开关（[bonus] 无加成）时与卡本身的数据完全一致。
 *
 * 体力与冷却并排：两个值都短，并排后一眼就能对上；分类与副卡的文案更长，
 * 手机上一行一张，PAD 上宽度够，四张全部两列。长文案（如多行所属分类）不缩字，
 * 放不下就按原字号自然折行。
 *
 * 强调色跟着展示出来的数值走：开关把冷却从 7 秒减到 6 秒，这张卡就换成强调底色；
 * 关掉开关回到 7 秒又恢复。体力同理。
 */
@Composable
internal fun ProfileCards(profile: CardProfile, bonus: CalculationBonus, singleColumn: Boolean = false) {
    // 先算出实际展示的值，再拿它判断强调色，两处用的是同一份数。
    val healthValue = profile.health.applyHealthScale(bonus.healthScale)
    val cooldownValue = profile.cooldown.applyCooldownReduction(bonus.cooldownReduction)
    val health = ProfileEntry(
        title = "体力",
        value = healthValue,
        highlighted = healthValue.isSpecialHealth(),
    )
    val cooldown = ProfileEntry(
        title = "冷却时间",
        value = cooldownText(cooldownValue),
        highlighted = cooldownValue.isSpecialCooldown(),
    )
    val category = ProfileEntry(title = "所属分类", value = profile.category, highlighted = false)
    val subCard = ProfileEntry(title = "作为副卡", value = profile.subCard, highlighted = false)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ProfileCard(health, Modifier.weight(1f))
            ProfileCard(cooldown, Modifier.weight(1f))
        }
        // 导出图片按手机宽度渲染，没有窗口尺寸可读：singleColumn 强制分类与副卡各占一行。
        if (!singleColumn && isTabletLayout()) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ProfileCard(category, Modifier.weight(1f))
                ProfileCard(subCard, Modifier.weight(1f))
            }
        } else {
            ProfileCard(category, Modifier.fillMaxWidth())
            ProfileCard(subCard, Modifier.fillMaxWidth())
        }
    }
}

/** 属性卡的一行数据。 */
private class ProfileEntry(val title: String, val value: String, val highlighted: Boolean)

/**
 * 单张属性卡，样式与「需金币 / 保险金」一致；强调色的两张是体力与冷却。
 *
 * 强调时用特别强调Card（[strongAccentCardColors]）：底色与内容色成对，Monet + 深色下
 * tertiaryContainer 本身是亮色，常规内容色（浅白）压上去对比度很差，所以不能只换底。
 * 标题取配套内容色的 70%，数值直接用卡面内容色，层次与普通卡一致。
 */
@Composable
private fun ProfileCard(entry: ProfileEntry, modifier: Modifier = Modifier) {
    val colors = if (entry.highlighted) {
        strongAccentCardColors()
    } else {
        CardDefaults.defaultColors()
    }
    AppCard(
        modifier = modifier,
        insideMargin = BasicComponentDefaults.InsideMargin,
        colors = colors,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // showIndication = true 时必须给一个 onClick，按压反馈才会出现。
        onClick = {},
        cornerRadius = 20.dp,
    ) {
        Column {
            Text(
                text = entry.title,
                modifier = Modifier.padding(bottom = 2.dp),
                fontSize = 15.sp,
                color = if (entry.highlighted) {
                    colors.contentColor.copy(alpha = ProfileTitleAlpha)
                } else {
                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                },
            )
            // 值多长都完整显示：不缩字、不截断，放不下就按原字号自然折行。
            Text(
                text = entry.value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Unspecified,
            )
        }
    }
}

/** 人话解释里的固定单朵产量标记（「单朵35」）：储能产火卡按产火公式替换。 */
private val TraitSingleValuePattern = Regex("""单朵\d+(?:\.\d+)?""")

/**
 * 人话解释：每一条一张卡，冒号前的标题做成标签（[TagLabel]），
 * 正文排在标签右侧；标签在整行里垂直居中，正文折行时标签跟着落到中间，
 * 不会贴在第一行上缘显得偏高。
 *
 * 原文来自 CSV（如「- 体力：50/250/250」），去掉列表符号后由 [CardTrait] 拆成标题与正文；
 * 没有冒号的条目（如整句说明）只排正文。
 * 文案里的 `[寒气间隔]` 与 `**重点**` 是强调标记，
 * 由 [emphasizedText] 去掉标记、换成强调色。
 *
 * 有固定值的人话解释按当前售后服务算增幅，没开任何增益时与原值相同（见 [traitDisplayContent]）：
 * - [DefenseCard.productionSingle] 非空时（储能产火卡），正文里的「单朵XX」按产火公式
 *   （[amplifiedSingleValue]）换成增幅后的单值，结晶 / 食神谱 / 产能增幅卡都参与；
 * - [DefenseCard.fixedAttack] 非空时（导弹蛇），正文里按形态拼出的基础攻击力
 *   （「900/1200/1200」）按攻击力公式（[amplifiedFixedAttack]）换成各形态的增幅攻击力，
 *   拐卡与全能增幅都参与；吃到增益、数值有变化时包上 `**` 强调标记，
 *   由 [emphasizedText] 染成强调色（与星级表的增幅攻击力列同一套规则）。
 */
@Composable
internal fun TraitCard(
    trait: CardTrait,
    card: DefenseCard,
    productionInputs: ProductionInputs,
    attackInputs: AttackInputs,
) {
    val content = traitDisplayContent(trait, card, productionInputs, attackInputs)
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // showIndication = true 时必须给一个 onClick，按压反馈才会出现；这一条没有跳转目标。
        onClick = {},
        cornerRadius = 20.dp,
    ) {
        // 用 content 重载代替 title：标题换成带底色的标签，正文保持 17sp 的富文本。
        BasicComponent {
            // 标签最多占 60%：更长的标题在这里折行，正文仍留得下位置，不会被挤成一条缝。
            BoxWithConstraints {
                val tagMaxWidth = maxWidth * 0.6f
                Row(verticalAlignment = Alignment.CenterVertically) {
                    trait.title?.let { title ->
                        TagLabel(
                            text = title,
                            modifier = Modifier.widthIn(max = tagMaxWidth),
                            // 标题多长都完整显示：放不下就折行，不截断（TagLabel 默认单行会出省略号）。
                            maxLines = Int.MAX_VALUE,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                    }
                    Text(
                        text = emphasizedText(content),
                        modifier = Modifier.weight(1f),
                        fontSize = MiuixTheme.textStyles.headline1.fontSize,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onBackground,
                    )
                }
            }
        }
    }
}

/**
 * 人话解释的展示正文：带固定值的卡按当前售后服务替换成增幅后的数值，其余原样返回。
 *
 * - 储能产火卡（[DefenseCard.productionSingle]）：正文里的「单朵XX」换成按产火公式算的增幅单值；
 * - 固定形态攻击力卡（[DefenseCard.fixedAttack]）：正文里按形态拼出的基础攻击力串换成按攻击力公式
 *   算的各形态增幅攻击力；没开任何增益时与原文一致，数值有变化时包上 `**` 强调标记
 *   （[emphasizedText] 去掉标记并染成强调色）。
 */
private fun traitDisplayContent(
    trait: CardTrait,
    card: DefenseCard,
    productionInputs: ProductionInputs,
    attackInputs: AttackInputs,
): String {
    val single = card.productionSingle
    val base = if (single != null) {
        trait.content.replace(TraitSingleValuePattern) {
            "单朵" + amplifiedSingleValue(single, productionInputs)
        }
    } else {
        trait.content
    }
    val fixedAttack = card.fixedAttack
    val amplifiedAttack = card.amplifiedFixedAttack(attackInputs)
    if (fixedAttack == null || amplifiedAttack == null) return base
    val baseText = fixedAttack.joinToString("/") { formatStatNumber(it) }
    val amplifiedText = amplifiedAttack.joinToString("/") { it.toString() }
    // 没开增益（或数值没变）时原样返回，只有真的增幅了才换强调色。
    if (amplifiedText == baseText) return base
    return base.replace(baseText, "**$amplifiedText**")
}

/**
 * 小贴士：每个 `## ` 小节单独一张卡，标题行与列表结构原样交给 [MarkdownText] 排版。
 *
 * 导出图片复用同一张卡，页面与长图的视觉保持一致；卡片本身没有跳转目标，
 * 空 onClick 只为拿 Sink 按压与触摸反馈。[onLinkClick] 处理正文里的 `[文字](url)` 链接，
 * 导出图不传时链接只展示样式、不可点。
 *
 * 卡片自身不带外边距：单列调用方用 [modifier] 加版心与底部留白，放进瀑布流时由布局控宽。
 * [imageRenderer] 透传给 [MarkdownText]，给更新日志这类带远程图片的场景渲染独占行图片。
 */
@Composable
internal fun NoteSectionCard(
    section: String,
    modifier: Modifier = Modifier,
    onLinkClick: ((String) -> Unit)? = null,
    imageRenderer: (@Composable (alt: String, src: String) -> Unit)? = null,
) {
    AppCard(
        modifier = modifier,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        // showIndication = true 时必须给一个 onClick，按压反馈才会出现；这一条没有跳转目标。
        onClick = {},
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 20.dp,
    ) {
        MarkdownText(
            markdown = section,
            onLinkClick = onLinkClick,
            imageRenderer = imageRenderer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}

/** 冷却时间：数字补上「秒」；「可强化」「技能可提升」这类原样展示。 */
private fun cooldownText(cooldown: String): String =
    if (cooldown.toDoubleOrNull() != null) cooldown + "秒" else cooldown
