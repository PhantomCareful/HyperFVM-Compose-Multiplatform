package com.careful.hyperfvm.compose.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import com.careful.hyperfvm.compose.ui.AppIcons

/**
 * 主界面的一级导航。顺序即 Pager 的页序，也是 NavigationBar / NavigationRail 的排列顺序。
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
