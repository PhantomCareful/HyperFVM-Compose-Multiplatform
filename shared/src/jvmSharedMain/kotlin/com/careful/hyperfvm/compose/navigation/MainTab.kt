package com.careful.hyperfvm.compose.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import com.careful.hyperfvm.compose.ui.AppIcons

/**
 * 主界面中固定存在的一级导航版块（可选版块见 [MainTabSlot.Extra]）。
 * 枚举顺序只决定固定版块之间的相对顺序；主界面实际页序由 [MainTabSlots] 统一给出。
 *
 * [icon] 是基础 24dp 图标，给轻透磨砂的导航栏 / 侧栏；[glassIcon] 取 28dp 的 Glass 图标集，
 * 给柔光玻璃的底栏 / 侧栏——玻璃组件按 28dp 画布设计，塞 24dp 图标会显小。
 */
enum class MainTab(
    val label: String,
    val icon: ImageVector,
    val glassIcon: ImageVector,
) {
    Dashboard("主页", AppIcons.Home, AppIcons.GlassHome),
    DefenseCard("防御卡", AppIcons.Notes, AppIcons.GlassNotes),
    Tools("实用工具", AppIcons.Tune, AppIcons.GlassTune),
    Settings("设置", AppIcons.Settings, AppIcons.GlassSettings),
}

/**
 * 可选一级版块（完整包里「防御卡」与「实用工具」之间的那一页）的挂载接口。
 *
 * 实现放在 jvmSharedMain 的变体源集目录（shared/src/extraFull、shared/src/extraLite）里，
 * 由 shared/build.gradle.kts 按 Gradle 属性 hyperfvm.extraFeature 二选一参与编译：
 * 完整包编译真实实现，精简包只剩空实现，这个版块连同它的页面代码都不会进安装包。
 */
internal interface OptionalMainTab {
    val label: String
    val icon: ImageVector
    val glassIcon: ImageVector

    @Composable
    fun Content(contentPadding: PaddingValues)
}

/** 一级导航的一项：[Fixed] 是固定版块，[Extra] 是变体源集提供的可选版块。 */
internal sealed interface MainTabSlot {
    val label: String
    val icon: ImageVector
    val glassIcon: ImageVector

    data class Fixed(val tab: MainTab) : MainTabSlot {
        override val label: String get() = tab.label
        override val icon: ImageVector get() = tab.icon
        override val glassIcon: ImageVector get() = tab.glassIcon
    }

    data class Extra(val tab: OptionalMainTab) : MainTabSlot {
        override val label: String get() = tab.label
        override val icon: ImageVector get() = tab.icon
        override val glassIcon: ImageVector get() = tab.glassIcon
    }
}

/**
 * 主界面一级导航的全部页签，顺序即 Pager 页序与底栏 / 侧栏的排列顺序。
 *
 * [OptionalMainTabEntry] 由变体源集二选一提供：含可选版块的包在防御卡与实用工具之间
 * 多出这一页；精简包里它为 null，也就没有这一页。
 */
internal val MainTabSlots: List<MainTabSlot> = buildList {
    add(MainTabSlot.Fixed(MainTab.Dashboard))
    add(MainTabSlot.Fixed(MainTab.DefenseCard))
    OptionalMainTabEntry?.let { add(MainTabSlot.Extra(it)) }
    add(MainTabSlot.Fixed(MainTab.Tools))
    add(MainTabSlot.Fixed(MainTab.Settings))
}
