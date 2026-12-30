package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.data.settings.LocalUpdateSettings
import com.careful.hyperfvm.compose.screen.NavTransitionStyleNames
import com.careful.hyperfvm.compose.screen.ScaleDialog
import com.careful.hyperfvm.compose.screen.settings.themeSettingsItems
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppDropdownPreference
import kotlin.math.roundToInt
import top.yukonga.miuix.kmp.basic.SliderDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.preference.SliderPreference

/**
 * OOBE 主题设置页：完整复刻设置里的「主题设置」页全部内容（明暗预览、主题配色、
 * 主题风格与底栏样式），末尾再补一张「其他」卡：转场样式与界面缩放。
 *
 * 列表项直接复用 [themeSettingsItems]，与设置页同一套文案和交互；修改即时写入设置，
 * 后面的数据包页直接使用选好的主题。界面缩放的精确输入弹窗状态提到列表外，
 * 避免列表项回收时弹窗被一起销毁。
 */
@Composable
internal fun OobeThemePage(onBack: () -> Unit, onNext: () -> Unit) {
    val settings = LocalAppSettings.current
    val update = LocalUpdateSettings.current
    val shaderSupported = isRuntimeShaderSupported()
    var showScaleDialog by remember { mutableStateOf(false) }

    OobePageScaffold(title = "设置主题", onBack = onBack, onNext = onNext) {
        themeSettingsItems(shaderSupported)

        item(key = "others") {
            SmallTitle("其他")
            AppCard(modifier = Modifier.padding(horizontal = 12.dp).padding(bottom = 12.dp)) {
                AppDropdownPreference(
                    title = "转场样式",
                    summary = "页面切换时的动画",
                    items = NavTransitionStyleNames,
                    selectedIndex = settings.navTransitionStyle,
                    onSelectedIndexChange = { index -> update { it.copy(navTransitionStyle = index) } },
                )
                // 拖动期间只改本地状态，松手才落盘：密度一变整棵树都要重新解析 dp，
                // 每移动一像素就重组一次会明显掉帧（与设置页同一做法）。
                var scaleValue by remember(settings.uiScale) { mutableFloatStateOf(settings.uiScale) }
                SliderPreference(
                    title = "界面缩放",
                    summary = "调整全局显示比例",
                    value = scaleValue,
                    onValueChange = { scaleValue = it },
                    onValueChangeFinished = { update { it.copy(uiScale = scaleValue) } },
                    valueText = "${(scaleValue * 100).roundToInt()}%",
                    valueRange = 0.8f..1.1f,
                    showKeyPoints = true,
                    keyPoints = listOf(0.8f, 0.9f, 1f, 1.1f),
                    magnetThreshold = 0.01f,
                    hapticEffect = SliderDefaults.SliderHapticEffect.Step,
                    // 行末尾出现箭头，点击后弹出精确输入框。
                    onClick = { showScaleDialog = true },
                    holdDownState = showScaleDialog,
                )
            }
        }

        item(key = "bottomSpacer") {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    ScaleDialog(
        show = showScaleDialog,
        currentScale = settings.uiScale,
        onScaleChange = { value -> update { it.copy(uiScale = value) } },
        onDismissRequest = { showScaleDialog = false },
    )
}
