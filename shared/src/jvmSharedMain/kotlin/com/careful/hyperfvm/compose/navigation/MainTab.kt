package com.careful.hyperfvm.compose.navigation

import androidx.compose.ui.graphics.vector.ImageVector
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.GridView
import top.yukonga.miuix.kmp.icon.extended.Home
import top.yukonga.miuix.kmp.icon.extended.Notes
import top.yukonga.miuix.kmp.icon.extended.Settings
import top.yukonga.miuix.kmp.icon.extended.Tune
import top.yukonga.miuix.kmp.icon.glass.GridView as GlassGridView
import top.yukonga.miuix.kmp.icon.glass.HomeOutline
import top.yukonga.miuix.kmp.icon.glass.NotesOutline
import top.yukonga.miuix.kmp.icon.glass.SettingsOutline
import top.yukonga.miuix.kmp.icon.glass.Tune as GlassTune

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
    Dashboard("仪表盘", MiuixIcons.Home, MiuixIcons.Glass.HomeOutline),
    DefenseCard("防御卡", MiuixIcons.Notes, MiuixIcons.Glass.NotesOutline),
    DataCenter("数据中心", MiuixIcons.GridView, MiuixIcons.Glass.GlassGridView),
    Tools("实用工具", MiuixIcons.Tune, MiuixIcons.Glass.GlassTune),
    Settings("设置", MiuixIcons.Settings, MiuixIcons.Glass.SettingsOutline),
}
