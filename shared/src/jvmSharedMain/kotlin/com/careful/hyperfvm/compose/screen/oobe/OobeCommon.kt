package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode as ComposeBlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.effect.BgEffectBackground
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.shared.Res
import com.careful.hyperfvm.compose.shared.ic_rodent
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.rememberAppBlurBackdrop
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.blur.BlendColorEntry
import top.yukonga.miuix.kmp.blur.BlurBlendMode
import top.yukonga.miuix.kmp.blur.BlurColors
import top.yukonga.miuix.kmp.blur.BlurDefaults
import top.yukonga.miuix.kmp.blur.LayerBackdrop
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.textureBlur
import top.yukonga.miuix.kmp.theme.LocalContentColor
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** OOBE 全屏舞台的左右留白，与数据包引导页一致。 */
internal val OobeSidePadding = 24.dp

/** 品牌图标边长与圆角，沿用关于页 logo 的玻璃语言。 */
private val OobeIconSize = 100.dp
private val OobeIconCornerRadius = 24.dp

/** 大标题在 title1（32sp）基础上放大一档；与启动页同一口径。 */
private const val OobeTitleScale = 1.5f

/** 玻璃节点的取样半径，与数据包引导页标题 / 关于页 logo 同一口径。 */
private const val OobeBlurRadius = 150f

/**
 * 品牌图标与标题的混合参数：与启动页 / 数据包引导页 / 关于页同一套配方（Lab 通道参与混色）。
 */
private val OobeBlendLight = listOf(
    BlendColorEntry(Color(0xcc4a4a4a), BlurBlendMode.ColorBurn),
    BlendColorEntry(Color(0xff4f4f4f), BlurBlendMode.LinearLight),
    BlendColorEntry(Color(0xff1af200), BlurBlendMode.Lab),
)
private val OobeBlendDark = listOf(
    BlendColorEntry(Color(0xe6a1a1a1), BlurBlendMode.ColorDodge),
    BlendColorEntry(Color(0x4de6e6e6), BlurBlendMode.LinearLight),
    BlendColorEntry(Color(0xff1af500), BlurBlendMode.Lab),
)

/**
 * 玻璃按钮底板的混合配方：标题那套浅色末尾补一层薄黑，把横跨半屏的底板暗度压回标题水平；
 * 深色不补，避免色块左右摇摆时底板偏暗。与数据包引导页按钮同一口径。
 */
private val OobeButtonPlateBlendLight = OobeBlendLight + BlendColorEntry(Color.Black.copy(alpha = 0.15f))

/**
 * 玻璃按钮文字的混合配方：方向交叉（浅色底板配深色配方、深色底板配浅色配方），
 * 强度降到四成，让字身保留背景色相的变化而不被顶成纯白 / 纯黑。
 */
private val OobeButtonLabelBlendLight = listOf(
    BlendColorEntry(Color(0x5ca1a1a1), BlurBlendMode.ColorDodge),
    BlendColorEntry(Color(0x1fe6e6e6), BlurBlendMode.LinearLight),
    BlendColorEntry(Color(0x661af500), BlurBlendMode.Lab),
)
private val OobeButtonLabelBlendDark = listOf(
    BlendColorEntry(Color(0x524a4a4a), BlurBlendMode.ColorBurn),
    BlendColorEntry(Color(0x664f4f4f), BlurBlendMode.LinearLight),
    BlendColorEntry(Color(0x661af200), BlurBlendMode.Lab),
)

/**
 * OOBE 全屏玻璃舞台：miuix 动态色块背景 + 前景模糊取样层。
 *
 * 色块背景与颜色动画都跟「高级材质」开关，关掉后整页回到 surface 纯色底，取样层随之消失，
 * 玻璃节点自动退回静态样式；系统不支持着色器时 miuix 内部直接放行内容，外层已补 surface。
 * [content] 是取样层里背景效果的兄弟节点（不能落进 `bgModifier` 子树，否则录到自己会栈溢出），
 * 拿到的 `backdrop` 为 null 表示当前没有玻璃效果，`glassColors` 是品牌图标与标题的混合配色。
 */
@Composable
internal fun OobeGlassStage(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.(backdrop: LayerBackdrop?, glassColors: BlurColors) -> Unit,
) {
    val settings = LocalAppSettings.current
    val backdrop = rememberAppBlurBackdrop()
    val isInDark = isInDarkTheme()
    val blend = remember(isInDark) {
        if (isInDark) OobeBlendDark else OobeBlendLight
    }
    val glassColors = BlurDefaults.blurColors(blendColors = blend)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        BgEffectBackground(
            dynamicBackground = settings.enableBlur,
            effectBackground = settings.enableBlur,
            isOs3Effect = true,
            isFullSize = true,
            modifier = Modifier.fillMaxSize(),
            bgModifier = if (backdrop != null) Modifier.layerBackdrop(backdrop) else Modifier,
        ) {
            content(backdrop, glassColors)
        }
    }
}

/** 品牌图标：有取样层时走前景模糊玻璃质感（DstIn 取图标 alpha 当遮罩），否则退回主题色纯色图标。 */
@Composable
internal fun OobeBrandIcon(backdrop: LayerBackdrop?, colors: BlurColors, modifier: Modifier = Modifier) {
    val painter = painterResource(Res.drawable.ic_rodent)
    val tint = ColorFilter.tint(MiuixTheme.colorScheme.primary)
    Image(
        modifier = modifier
            .size(OobeIconSize)
            .then(
                if (backdrop != null) {
                    Modifier.textureBlur(
                        backdrop = backdrop,
                        shape = RoundedCornerShape(OobeIconCornerRadius),
                        blurRadius = OobeBlurRadius,
                        colors = colors,
                        contentBlendMode = ComposeBlendMode.DstIn,
                    )
                } else {
                    Modifier
                },
            ),
        painter = painter,
        contentDescription = null,
        colorFilter = tint,
    )
}

/** 品牌大标题：有取样层时字身是玻璃（shape 用矩形，圆角会切掉首尾字形的四角），否则退回纯色。 */
@Composable
internal fun OobeBrandTitle(backdrop: LayerBackdrop?, colors: BlurColors, modifier: Modifier = Modifier) {
    Text(
        text = "HyperFVM",
        modifier = modifier.then(
            if (backdrop != null) {
                Modifier.textureBlur(
                    backdrop = backdrop,
                    shape = RectangleShape,
                    blurRadius = OobeBlurRadius,
                    colors = colors,
                    contentBlendMode = ComposeBlendMode.DstIn,
                )
            } else {
                Modifier
            },
        ),
        color = MiuixTheme.colorScheme.onBackground,
        fontWeight = FontWeight.Bold,
        fontSize = MiuixTheme.textStyles.title1.fontSize * OobeTitleScale,
        textAlign = TextAlign.Center,
    )
}

/** 圆形下一步按钮的直径与箭头尺寸：对齐 Java 版 70dp 圆钮 + 30dp 箭头。 */
private val OobeCircleButtonSize = 70.dp
private val OobeCircleArrowSize = 30.dp

/**
 * OOBE 欢迎页底部的圆形下一步按钮：70dp 圆形底板内居中一枚右箭头。
 *
 * 有取样层时底板与箭头都走前景模糊（底板用圆形轮廓、箭头用 DstIn 取字形遮罩），
 * 否则退回 miuix 标准主色按钮。[onClick] 会带上按钮在根坐标里的矩形，
 * 供调用方做「一镜到底」展开转场的起点。
 */
@Composable
internal fun OobeGlassCircleButton(
    backdrop: LayerBackdrop?,
    onClick: (Rect) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String = "下一步",
) {
    val isInDark = isInDarkTheme()
    val plateBlend = remember(isInDark) {
        if (isInDark) OobeBlendDark else OobeButtonPlateBlendLight
    }
    val labelBlend = remember(isInDark) {
        if (isInDark) OobeButtonLabelBlendDark else OobeButtonLabelBlendLight
    }
    var bounds by remember { mutableStateOf(Rect.Zero) }
    Box(
        modifier = modifier
            .size(OobeCircleButtonSize)
            .onGloballyPositioned { bounds = it.boundsInRoot() }
            .then(
                if (backdrop != null) {
                    Modifier.textureBlur(
                        backdrop = backdrop,
                        shape = CircleShape,
                        blurRadius = OobeBlurRadius,
                        colors = BlurDefaults.blurColors(blendColors = plateBlend),
                    )
                } else {
                    Modifier
                },
            ),
    ) {
        Button(
            onClick = { onClick(bounds) },
            modifier = Modifier.fillMaxSize(),
            enabled = enabled,
            cornerRadius = OobeCircleButtonSize / 2,
            minWidth = 0.dp,
            minHeight = 0.dp,
            insideMargin = PaddingValues(0.dp),
            colors = if (backdrop != null) {
                // 模糊底板自己就是底色，按钮本体保持透明，只留按压反馈与箭头。
                ButtonDefaults.buttonColors(
                    color = Color.Transparent,
                    disabledColor = Color.Transparent,
                    contentColor = Color.Transparent,
                    disabledContentColor = Color.Transparent,
                )
            } else {
                ButtonDefaults.buttonColorsPrimary()
            },
        ) {
            Icon(
                imageVector = AppIcons.ArrowRight,
                contentDescription = contentDescription,
                modifier = Modifier
                    .size(OobeCircleArrowSize)
                    .then(
                        if (backdrop != null) {
                            // 箭头也走前景模糊：shape 用矩形，圆角会切掉箭头尖。
                            Modifier.textureBlur(
                                backdrop = backdrop,
                                shape = RectangleShape,
                                blurRadius = OobeBlurRadius,
                                colors = BlurDefaults.blurColors(blendColors = labelBlend),
                                contentBlendMode = ComposeBlendMode.DstIn,
                            )
                        } else {
                            Modifier
                        },
                    ),
                tint = if (backdrop != null) Color.White else LocalContentColor.current,
            )
        }
    }
}

/**
 * OOBE 引导内容页（介绍 / 权限 / 主题）的通用脚手架：顶栏带返回，底部常驻「下一步」。
 *
 * 与授权检查页同一套版式：独立舞台没有外层 Pager 底栏，顶部安全区由 Scaffold 自己吃；
 * 底栏存在时 miuix 不替它处理底部安全区，[OobeNextBar] 自己按三边等宽吃掉导航栏高度。
 */
@Composable
internal fun OobePageScaffold(
    title: String,
    onBack: () -> Unit,
    onNext: () -> Unit,
    content: LazyListScope.() -> Unit,
) {
    ScreenScaffold(
        title = title,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        bottomBar = { OobeNextBar(onNext) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding(),
            ),
        ) {
            content()
        }
    }
}

/** 底部「下一步」栏：左右下三边等宽（对齐 Java 版 InsetsUtil.setNavigationBarHeight）。 */
@Composable
private fun OobeNextBar(onNext: () -> Unit) {
    // 有导航栏时取「导航栏高度 + 12dp」，无导航栏时取 36dp，左右与底部都用同一个值。
    val navBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val edge = if (navBottom == 0.dp) 36.dp else navBottom + 12.dp
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = edge, end = edge, top = 8.dp, bottom = edge),
    ) {
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColorsPrimary(),
        ) {
            Text(text = "下一步", style = MiuixTheme.textStyles.button)
        }
    }
}
