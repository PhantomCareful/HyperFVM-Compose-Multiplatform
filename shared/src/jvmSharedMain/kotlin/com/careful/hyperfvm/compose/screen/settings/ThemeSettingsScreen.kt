package com.careful.hyperfvm.compose.screen.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.settings.FloatingBarStyle
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.LocalUpdateSettings
import com.careful.hyperfvm.compose.data.settings.isGlassStyle
import com.careful.hyperfvm.compose.data.settings.isLiquidGlassBar
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDropdownPreference
import com.careful.hyperfvm.compose.ui.isWideLayout
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_SYSTEM
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_SYSTEM
import com.careful.hyperfvm.compose.ui.theme.KeyColorNames
import com.careful.hyperfvm.compose.ui.theme.isInDarkTheme
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.squircle.squircleBorder
import top.yukonga.miuix.kmp.squircle.squircleClip
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.ThemeColorSpec
import top.yukonga.miuix.kmp.theme.ThemePaletteStyle

private val PaletteStyleOptions = ThemePaletteStyle.entries.map { it.name }
private val ColorSpecOptions = ThemeColorSpec.entries.map { it.name }
private val ThemeStyleOptions = listOf("轻透磨砂", "柔光玻璃")
private val NavigationBarModeOptions = listOf("图标与文字", "仅图标", "选中项显示文字")

/** 高级材质关时两档：Q弹 也会退成滑块，所以不再单列。 */
private val FloatingBarStyleNamesOpaque = listOf("默认", "滑块")
private val FloatingBarStyleValuesOpaque = listOf(FloatingBarStyle.Default, FloatingBarStyle.LiquidGlass)

/** 高级材质 + 轻透磨砂三档，下标与 [FloatingBarStyleValuesBlurred] 一一对应。 */
private val FloatingBarStyleNamesBlurred = listOf("高光描边", "液态玻璃（常规）", "液态玻璃（Q弹）")
private val FloatingBarStyleValuesBlurred =
    listOf(FloatingBarStyle.Default, FloatingBarStyle.LiquidGlass, FloatingBarStyle.BouncyGlass)

/** 高级材质 + 柔光玻璃三档：默认就是 OS4 玻璃胶囊，液态玻璃两档照旧可选。 */
private val FloatingBarStyleNamesGlass = listOf("默认", "液态玻璃（常规）", "液态玻璃（Q弹）")
private val FloatingBarStyleValuesGlass =
    listOf(FloatingBarStyle.Default, FloatingBarStyle.LiquidGlass, FloatingBarStyle.BouncyGlass)

/** 底栏设置行出现的时长：切回轻透磨砂时展开。 */
private const val ThemeRowRevealMillis = 240

/** 底栏设置行消失的时长：切到柔光玻璃时收起，略快一点，免得顶栏已经换完样式这行还在往下坠。 */
private const val ThemeRowHideMillis = 180

/** 预览卡总宽上限：宽屏下两张卡收到这个宽度居中，插图不跟着页面一起铺满。 */
private val PreviewPairMaxWidth = 640.dp

/** 预览卡可用宽度超过这个值时，插图从正方形换成 2:1 的宽幅矩形。 */
private val PreviewWideThreshold = 480.dp

/** 宽屏插图的宽高比：手机上是正方形，宽屏上高度只取宽度的一半。 */
private const val PreviewWideAspect = 2f

/** 是否跟随系统明暗。 */
internal fun isFollowSystem(colorMode: Int): Boolean =
    colorMode == COLOR_MODE_SYSTEM || colorMode == COLOR_MODE_MONET_SYSTEM

/** 是否在用 Monet 动态取色。 */
internal fun isMonetColor(colorMode: Int): Boolean = colorMode >= COLOR_MODE_MONET_SYSTEM

/**
 * 把三件套（跟随系统 / 明暗 / Monet）合成 [colorMode] 的下标。
 *
 * 跟随系统时明暗交给平台，[dark] 只在关掉跟随时才有意义。
 */
internal fun colorModeOf(followSystem: Boolean, dark: Boolean, monet: Boolean): Int = when {
    monet && followSystem -> COLOR_MODE_MONET_SYSTEM
    monet -> if (dark) COLOR_MODE_MONET_DARK else COLOR_MODE_MONET_LIGHT
    followSystem -> COLOR_MODE_SYSTEM
    dark -> COLOR_MODE_DARK
    else -> COLOR_MODE_LIGHT
}

/**
 * 主题设置页：配色、主题风格与底栏外观。
 *
 * 配色沿用 miuix demo 的新架构：顶部两张浅色 / 深色预览图直接选明暗，
 * 下面用「跟随系统」「Monet 动态取色」两个开关组合出原来那个六档下拉的全部取值。
 * 点预览图等于放弃「跟随系统」；跟随系统时选中框不消失，按系统实际明暗落在对应的一张上。
 */
@Composable
fun ThemeSettingsScreen(onBack: () -> Unit) {
    val settings = LocalAppSettings.current
    val update = LocalUpdateSettings.current
    val shaderSupported = isRuntimeShaderSupported()
    val isWide = isWideLayout()
    val dark = isInDarkTheme()
    val followSystem = isFollowSystem(settings.colorMode)
    val monet = isMonetColor(settings.colorMode)
    // 悬浮样式的名字与外观跟着「高级材质 + 主题风格」走：高级材质关或设备不支持着色器时
    // 落到「默认 / 滑块」，柔光玻璃下「默认」就是 OS4 玻璃胶囊。
    val advancedMaterial = settings.enableBlur && shaderSupported
    val glassStyle = settings.isGlassStyle
    val (barStyleNames, barStyleValues) = when {
        glassStyle -> FloatingBarStyleNamesGlass to FloatingBarStyleValuesGlass
        advancedMaterial -> FloatingBarStyleNamesBlurred to FloatingBarStyleValuesBlurred
        else -> FloatingBarStyleNamesOpaque to FloatingBarStyleValuesOpaque
    }
    // 历史编号（1 高光描边、3 滑块）不在表里时，按它所属的路线就近落下。
    val barStyleIndex = barStyleValues.indexOf(settings.floatingNavigationBarStyle)
        .takeIf { it >= 0 } ?: if (settings.isLiquidGlassBar) 1 else 0

    ScreenScaffold(
        title = "主题设置",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding(),
            ),
        ) {
            item(key = "preview") {
                ThemePreviewPair(
                    // 和 demo 一致：永远按实际明暗点亮一张。跟随系统时取系统当前明暗，
                    // 所以开关打开后选中框不会消失，只是跟着系统走。
                    selectedLight = !dark,
                    selectedDark = dark,
                    onSelect = { wantDark ->
                        // 点预览图视为手动指定明暗：跟随系统自动让位。
                        update { it.copy(colorMode = colorModeOf(followSystem = false, dark = wantDark, monet = monet)) }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp),
                )
            }

            item(key = "color") {
                SmallTitle("主题配色")
                AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                    SwitchPreference(
                        title = "跟随系统",
                        summary = "跟随系统深色模式设置自动切换",
                        checked = followSystem,
                        onCheckedChange = { follow ->
                            // 关掉跟随时把当前实际明暗固定下来，界面不会在这一下突然翻色。
                            update { it.copy(colorMode = colorModeOf(followSystem = follow, dark = dark, monet = monet)) }
                        },
                    )
                    SwitchPreference(
                        title = "使用Monet配色",
                        summary = "使用壁纸或种子色生成Material3配色，关闭则使用miuix默认配色",
                        checked = monet,
                        onCheckedChange = { enabled ->
                            update { it.copy(colorMode = colorModeOf(followSystem, dark, enabled)) }
                        },
                    )
                    AnimatedVisibility(visible = monet) {
                        Column {
                            AppDropdownPreference(
                                title = "强调色",
                                summary = "在使用Monet时自定义种子色",
                                items = KeyColorNames,
                                selectedIndex = settings.keyColorIndex,
                                onSelectedIndexChange = { index -> update { it.copy(keyColorIndex = index) } },
                            )
                            AnimatedVisibility(visible = settings.keyColorIndex > 0) {
                                Column {
                                    AppDropdownPreference(
                                        title = "调色板风格",
                                        summary = "用于推导Material3调色板的色调算法",
                                        items = PaletteStyleOptions,
                                        selectedIndex = settings.paletteStyle,
                                        onSelectedIndexChange = { index -> update { it.copy(paletteStyle = index) } },
                                    )
                                    AppDropdownPreference(
                                        title = "色彩规范",
                                        summary = "Material3色彩规范版本",
                                        items = ColorSpecOptions,
                                        selectedIndex = settings.colorSpec,
                                        onSelectedIndexChange = { index -> update { it.copy(colorSpec = index) } },
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 柔光玻璃依赖 RuntimeShader（Android 13 起），更早的系统上整组不出现。
            if (shaderSupported) {
                item(key = "style") {
                    SmallTitle("主题风格")
                    AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                        SwitchPreference(
                            title = "高级材质",
                            summary = "应用全局增加模糊等渲染效果，提供更细腻的视觉质感",
                            checked = settings.enableBlur,
                            onCheckedChange = { enabled -> update { it.copy(enableBlur = enabled) } },
                        )
                        // 材质风格依附于高级材质：关掉后整页回落到无模糊材质。
                        AnimatedVisibility(visible = settings.enableBlur) {
                            AppDropdownPreference(
                                title = "材质风格",
                                summary = "选择应用的材质风格",
                                items = ThemeStyleOptions,
                                selectedIndex = settings.themeStyle,
                                onSelectedIndexChange = { index -> update { it.copy(themeStyle = index) } },
                            )
                        }
                    }
                }
            }

            // 宽屏用左侧 NavigationRail，没有可调项，整组连标题一起收起。
            // 柔光玻璃固定用悬浮胶囊，也要展示悬浮底栏开关（只读）与样式下拉。
            item(key = "bottomBar") {
                AnimatedVisibility(
                    visible = !isWide,
                    enter = expandVertically(animationSpec = tween(ThemeRowRevealMillis)) +
                        fadeIn(animationSpec = tween(ThemeRowRevealMillis)),
                    exit = shrinkVertically(animationSpec = tween(ThemeRowHideMillis)) +
                        fadeOut(animationSpec = tween(ThemeRowHideMillis)),
                ) {
                    Column {
                        SmallTitle("底栏样式")
                        AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                            // 玻璃路线与悬浮底栏都固定用胶囊，不看「底栏样式」（图标与文字那档）。
                            val floating = glassStyle || settings.useFloatingNavigationBar
                            AnimatedVisibility(visible = !floating) {
                                AppDropdownPreference(
                                    title = "底栏样式",
                                    items = NavigationBarModeOptions,
                                    selectedIndex = settings.navigationBarMode,
                                    onSelectedIndexChange = { index -> update { it.copy(navigationBarMode = index) } },
                                )
                            }
                            SwitchPreference(
                                title = "悬浮底栏",
                                // 柔光玻璃固定使用 OS4 悬浮胶囊，这一行只展示状态、不给点。
                                summary = if (glassStyle) "柔光玻璃固定使用悬浮底栏" else null,
                                checked = floating,
                                enabled = !glassStyle,
                                onCheckedChange = { enabled -> update { it.copy(useFloatingNavigationBar = enabled) } },
                            )
                            AnimatedVisibility(visible = floating) {
                                AppDropdownPreference(
                                    title = "悬浮样式",
                                    items = barStyleNames,
                                    selectedIndex = barStyleIndex,
                                    onSelectedIndexChange = { index ->
                                        update { it.copy(floatingNavigationBarStyle = barStyleValues[index]) }
                                    },
                                )
                            }
                        }
                    }
                }
            }

            item(key = "bottomSpacer") {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

/** 预览卡里的壁纸渐变：两张卡共用同一屏底色，浅深只差蒙版黑白。 */
private val PreviewWallpaper = listOf(Color(0xFF406EFF), Color(0xFF55B9FA))

/**
 * 浅色 / 深色两张预览卡并排，各自是一张迷你主题快照。
 *
 * 画法与 miuix demo 对齐：蓝紫渐变壁纸上压两块半透明面板，浅色卡用白蒙版、
 * 深色卡用黑蒙版，面板里的两根文字条随之反色。图是手画的示意，不跟着当前主题翻色 ——
 * 两张卡要同屏对照，跟着翻色就失去参照意义了。
 */
@Composable
private fun ThemePreviewPair(
    selectedLight: Boolean,
    selectedDark: Boolean,
    onSelect: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    // 宽屏页宽是手机的好几倍，两张卡继续按权重铺满会把插图撑到整屏高：
    // 可用宽度超过阈值后切成宽幅矩形，总宽再收到 [PreviewPairMaxWidth] 居中。
    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        val wide = maxWidth > PreviewWideThreshold
        Row(
            modifier = Modifier.widthIn(max = PreviewPairMaxWidth).selectableGroup(),
            // 每张卡外侧还要留 6dp 给选中描边，视觉间距比这里的 4dp 要宽。
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            ThemePreviewCard(
                dark = false,
                wide = wide,
                isSelected = selectedLight,
                onClick = { onSelect(false) },
                modifier = Modifier.weight(1f),
            )
            ThemePreviewCard(
                dark = true,
                wide = wide,
                isSelected = selectedDark,
                onClick = { onSelect(true) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

/**
 * 单张预览卡。
 *
 * 结构照抄 miuix demo：透明 [Card] 自带点击与圆角，且默认不带按压反馈；
 * 内部先留 6dp 空位画选中描边，再缩进 6dp 才是插图。
 * 有没有描边都不改变插图尺寸，两张卡对齐不会跑。
 */
@Composable
private fun ThemePreviewCard(
    dark: Boolean,
    wide: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = MiuixTheme.colorScheme.primary
    Card(
        modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.RadioButton
            selected = isSelected
        },
        cornerRadius = 26.dp,
        insideMargin = PaddingValues(vertical = 6.dp),
        colors = CardDefaults.defaultColors(color = Color.Transparent),
        onClick = onClick,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .squircleBorder(
                    width = 3.dp,
                    color = if (isSelected) accent else Color.Transparent,
                    cornerRadius = 26.dp,
                )
                .padding(6.dp),
        ) {
            ThemePreviewIllustration(dark = dark, wide = wide)
        }
        Text(
            text = if (dark) "深色模式" else "浅色模式",
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            color = if (isSelected) accent else MiuixTheme.colorScheme.onSurfaceSecondary,
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center,
        )
    }
}

/**
 * 卡片里的迷你画面：渐变壁纸上两块半透明面板，各两根左对齐文字条。
 *
 * 画法照抄 miuix demo 的 Canvas：整张图按 680 见方的逻辑坐标系定位，
 * 换设备或列表宽度变化时观感不走样；宽屏下换成宽幅矩形，面板随之横向拉伸。
 */
@Composable
private fun ThemePreviewIllustration(dark: Boolean, wide: Boolean, modifier: Modifier = Modifier) {
    val panelColor = if (dark) Color.Black.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.2f)
    val lineColor = if (dark) Color.White.copy(alpha = 0.35f) else Color(0xFF285ABC).copy(alpha = 0.6f)
    val aspect = if (wide) PreviewWideAspect else 1f
    Canvas(modifier = modifier.fillMaxWidth().aspectRatio(aspect).squircleClip(20.dp)) {
        drawRect(brush = Brush.verticalGradient(PreviewWallpaper))
        val unitX = size.width / 680f
        val unitY = size.height / 680f
        val cornerUnit = minOf(unitX, unitY)
        for (top in listOf(148f, 356f)) {
            drawRoundRect(
                color = panelColor,
                topLeft = Offset(48f * unitX, top * unitY),
                size = Size(584f * unitX, 176f * unitY),
                cornerRadius = CornerRadius(44f * cornerUnit),
            )
            for ((offset, width) in listOf(52f to 460f, 100f to 312f)) {
                drawRoundRect(
                    color = lineColor,
                    topLeft = Offset(112f * unitX, (top + offset) * unitY),
                    size = Size(width * unitX, 24f * unitY),
                    cornerRadius = CornerRadius(12f * cornerUnit),
                )
            }
        }
    }
}
