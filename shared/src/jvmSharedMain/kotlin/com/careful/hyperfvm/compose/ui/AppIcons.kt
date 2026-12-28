package com.careful.hyperfvm.compose.ui

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Add
import top.yukonga.miuix.kmp.icon.symbol.Album1
import top.yukonga.miuix.kmp.icon.symbol.AccountsSync
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Backup
import top.yukonga.miuix.kmp.icon.symbol.Blocklist
import top.yukonga.miuix.kmp.icon.symbol.BookCourseSchedule
import top.yukonga.miuix.kmp.icon.symbol.ChevronBackward
import top.yukonga.miuix.kmp.icon.symbol.ChevronForward
import top.yukonga.miuix.kmp.icon.symbol.Close1
import top.yukonga.miuix.kmp.icon.symbol.Computer
import top.yukonga.miuix.kmp.icon.symbol.ContactsCircle
import top.yukonga.miuix.kmp.icon.symbol.CoolFeatures
import top.yukonga.miuix.kmp.icon.symbol.Copy
import top.yukonga.miuix.kmp.icon.symbol.Create
import top.yukonga.miuix.kmp.icon.symbol.Delete
import top.yukonga.miuix.kmp.icon.symbol.Document
import top.yukonga.miuix.kmp.icon.symbol.Download
import top.yukonga.miuix.kmp.icon.symbol.Email
import top.yukonga.miuix.kmp.icon.symbol.Filter
import top.yukonga.miuix.kmp.icon.symbol.Hide
import top.yukonga.miuix.kmp.icon.symbol.HomeScreen
import top.yukonga.miuix.kmp.icon.symbol.Image
import top.yukonga.miuix.kmp.icon.symbol.Link
import top.yukonga.miuix.kmp.icon.symbol.ListView
import top.yukonga.miuix.kmp.icon.symbol.Next
import top.yukonga.miuix.kmp.icon.symbol.Notes
import top.yukonga.miuix.kmp.icon.symbol.Ok
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.icon.symbol.Search
import top.yukonga.miuix.kmp.icon.symbol.SelectAll
import top.yukonga.miuix.kmp.icon.symbol.Settings
import top.yukonga.miuix.kmp.icon.symbol.Show
import top.yukonga.miuix.kmp.icon.symbol.Sort1
import top.yukonga.miuix.kmp.icon.symbol.Tags
import top.yukonga.miuix.kmp.icon.symbol.Timer
import top.yukonga.miuix.kmp.icon.symbol.Tune
import top.yukonga.miuix.kmp.icon.symbol.Update
import top.yukonga.miuix.kmp.icon.symbol.Weeks
import top.yukonga.miuix.kmp.symbol.SymbolWeights
import top.yukonga.miuix.kmp.symbol.VariableSymbol
import top.yukonga.miuix.kmp.symbol.toImageVector

/**
 * 应用内统一使用的 Miuix 图标（ImageVector 形式）。
 *
 * 图标由可变字重符号库 miuix-icons-symbol 提供（MiuixIcons.Symbol.<Name>）。
 * 这里按用途缓存成 ImageVector：
 * - 基础图标（24dp）给轻透磨砂界面与普通组件；
 * - `Glass` 前缀的 28dp 版本给柔光玻璃界面（玻璃顶栏按钮是 44dp 圆钮、按 28dp 画布设计）。
 *
 * 每个图标首次使用时才解码符号轮廓，之后复用同一个 ImageVector，避免反复重组时重复构建。
 */
object AppIcons {

    private fun icon(
        symbol: VariableSymbol,
        size: Dp,
        weight: Float = SymbolWeights.Regular,
    ): ImageVector = symbol.toImageVector(weight = weight, defaultSize = size)

    // ===== 基础 24dp 图标 =====

    val AccountsSync: ImageVector by lazy { icon(MiuixIcons.Symbol.AccountsSync, 24.dp) }
    val Add: ImageVector by lazy { icon(MiuixIcons.Symbol.Add, 24.dp) }

    val Album: ImageVector by lazy { icon(MiuixIcons.Symbol.Album1, 24.dp) }

    val ArrowRight: ImageVector by lazy { icon(MiuixIcons.Symbol.Next, 24.dp) }

    val Back: ImageVector by lazy { icon(MiuixIcons.Symbol.Back, 24.dp) }
    val Backup: ImageVector by lazy { icon(MiuixIcons.Symbol.Backup, 24.dp) }
    val Blocklist: ImageVector by lazy { icon(MiuixIcons.Symbol.Blocklist, 24.dp) }
    val BookCourseSchedule: ImageVector by lazy { icon(MiuixIcons.Symbol.BookCourseSchedule, 24.dp) }

    val Check: ImageVector by lazy { icon(MiuixIcons.Symbol.Ok, 24.dp) }

    val ChevronBackward: ImageVector by lazy { icon(MiuixIcons.Symbol.ChevronBackward, 24.dp) }
    val ChevronForward: ImageVector by lazy { icon(MiuixIcons.Symbol.ChevronForward, 24.dp) }

    val Close: ImageVector by lazy { icon(MiuixIcons.Symbol.Close1, 24.dp) }

    val Computer: ImageVector by lazy { icon(MiuixIcons.Symbol.Computer, 24.dp) }
    val ContactsCircle: ImageVector by lazy { icon(MiuixIcons.Symbol.ContactsCircle, 24.dp) }
    val CoolFeatures: ImageVector by lazy { icon(MiuixIcons.Symbol.CoolFeatures, 24.dp) }
    val Copy: ImageVector by lazy { icon(MiuixIcons.Symbol.Copy, 24.dp) }
    val Create: ImageVector by lazy { icon(MiuixIcons.Symbol.Create, 24.dp) }
    val Delete: ImageVector by lazy { icon(MiuixIcons.Symbol.Delete, 24.dp) }
    val Document: ImageVector by lazy { icon(MiuixIcons.Symbol.Document, 24.dp) }
    val Download: ImageVector by lazy { icon(MiuixIcons.Symbol.Download, 24.dp) }
    val Email: ImageVector by lazy { icon(MiuixIcons.Symbol.Email, 24.dp) }
    val Filter: ImageVector by lazy { icon(MiuixIcons.Symbol.Filter, 24.dp) }

    val Hide: ImageVector by lazy { icon(MiuixIcons.Symbol.Hide, 24.dp) }

    val Home: ImageVector by lazy { icon(MiuixIcons.Symbol.HomeScreen, 24.dp) }

    val Image: ImageVector by lazy { icon(MiuixIcons.Symbol.Image, 24.dp) }
    val Link: ImageVector by lazy { icon(MiuixIcons.Symbol.Link, 24.dp) }
    val ListView: ImageVector by lazy { icon(MiuixIcons.Symbol.ListView, 24.dp) }
    val Notes: ImageVector by lazy { icon(MiuixIcons.Symbol.Notes, 24.dp) }
    val Ok: ImageVector by lazy { icon(MiuixIcons.Symbol.Ok, 24.dp) }

    /** Demibold 字重版本（权限页「已授予」打勾）。 */
    val OkDemibold: ImageVector by lazy { icon(MiuixIcons.Symbol.Ok, 24.dp, SymbolWeights.Demibold) }

    val Refresh: ImageVector by lazy { icon(MiuixIcons.Symbol.Refresh, 24.dp) }
    val Search: ImageVector by lazy { icon(MiuixIcons.Symbol.Search, 24.dp) }
    val SelectAll: ImageVector by lazy { icon(MiuixIcons.Symbol.SelectAll, 24.dp) }
    val Settings: ImageVector by lazy { icon(MiuixIcons.Symbol.Settings, 24.dp) }
    val Show: ImageVector by lazy { icon(MiuixIcons.Symbol.Show, 24.dp) }

    val Sort: ImageVector by lazy { icon(MiuixIcons.Symbol.Sort1, 24.dp) }

    val Tags: ImageVector by lazy { icon(MiuixIcons.Symbol.Tags, 24.dp) }
    val Timer: ImageVector by lazy { icon(MiuixIcons.Symbol.Timer, 24.dp) }
    val Tune: ImageVector by lazy { icon(MiuixIcons.Symbol.Tune, 24.dp) }
    val Update: ImageVector by lazy { icon(MiuixIcons.Symbol.Update, 24.dp) }
    val Weeks: ImageVector by lazy { icon(MiuixIcons.Symbol.Weeks, 24.dp) }

    // ===== 柔光玻璃 28dp 图标 =====

    val GlassAdd: ImageVector by lazy { icon(MiuixIcons.Symbol.Add, 28.dp) }
    val GlassAlbum: ImageVector by lazy { icon(MiuixIcons.Symbol.Album1, 28.dp) }
    val GlassBackup: ImageVector by lazy { icon(MiuixIcons.Symbol.Backup, 28.dp) }
    val GlassBlocklist: ImageVector by lazy { icon(MiuixIcons.Symbol.Blocklist, 28.dp) }
    val GlassChevronBackward: ImageVector by lazy { icon(MiuixIcons.Symbol.ChevronBackward, 28.dp) }
    val GlassClose: ImageVector by lazy { icon(MiuixIcons.Symbol.Close1, 28.dp) }
    val GlassCoolFeatures: ImageVector by lazy { icon(MiuixIcons.Symbol.CoolFeatures, 28.dp) }
    val GlassContactsCircle: ImageVector by lazy { icon(MiuixIcons.Symbol.ContactsCircle, 28.dp) }
    val GlassCopy: ImageVector by lazy { icon(MiuixIcons.Symbol.Copy, 28.dp) }
    val GlassCreate: ImageVector by lazy { icon(MiuixIcons.Symbol.Create, 28.dp) }
    val GlassDelete: ImageVector by lazy { icon(MiuixIcons.Symbol.Delete, 28.dp) }
    val GlassEmail: ImageVector by lazy { icon(MiuixIcons.Symbol.Email, 28.dp) }
    val GlassFilter: ImageVector by lazy { icon(MiuixIcons.Symbol.Filter, 28.dp) }

    val GlassHome: ImageVector by lazy { icon(MiuixIcons.Symbol.HomeScreen, 28.dp) }

    val GlassImage: ImageVector by lazy { icon(MiuixIcons.Symbol.Image, 28.dp) }

    val GlassLink: ImageVector by lazy { icon(MiuixIcons.Symbol.Link, 28.dp) }
    val GlassListView: ImageVector by lazy { icon(MiuixIcons.Symbol.ListView, 28.dp) }

    val GlassNext: ImageVector by lazy { icon(MiuixIcons.Symbol.Next, 28.dp) }

    val GlassNotes: ImageVector by lazy { icon(MiuixIcons.Symbol.Notes, 28.dp) }

    val GlassOk: ImageVector by lazy { icon(MiuixIcons.Symbol.Ok, 28.dp) }

    val GlassRefresh: ImageVector by lazy { icon(MiuixIcons.Symbol.Refresh, 28.dp) }
    val GlassSearch: ImageVector by lazy { icon(MiuixIcons.Symbol.Search, 28.dp) }
    val GlassSelectAll: ImageVector by lazy { icon(MiuixIcons.Symbol.SelectAll, 28.dp) }

    val GlassSettings: ImageVector by lazy { icon(MiuixIcons.Symbol.Settings, 28.dp) }

    val GlassShow: ImageVector by lazy { icon(MiuixIcons.Symbol.Show, 28.dp) }
    val GlassSort: ImageVector by lazy { icon(MiuixIcons.Symbol.Sort1, 28.dp) }
    val GlassTimer: ImageVector by lazy { icon(MiuixIcons.Symbol.Timer, 28.dp) }
    val GlassTune: ImageVector by lazy { icon(MiuixIcons.Symbol.Tune, 28.dp) }
    val GlassWeeks: ImageVector by lazy { icon(MiuixIcons.Symbol.Weeks, 28.dp) }
}
