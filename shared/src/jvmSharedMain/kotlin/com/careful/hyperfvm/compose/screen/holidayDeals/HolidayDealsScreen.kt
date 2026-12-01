package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivity
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.rechargeDateTimeText
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.preference.ArrowPreference

/** 衣橱两张卡片的摘要，与原来数据中心里的写法一致。 */
private const val ClothingSummary = "查看全部套装的预览图、体力与续费价格"
private const val WingSummary = "查看全部翅膀的预览图、体力与续费价格"

/**
 * 内容直达的目录页（仪表盘入口原叫「假期特惠」）：三组入口。
 *
 * -「假期特惠」：周氪数据 / 单笔特惠 / 兑换清单，数据来自同一份 `rechargeActivity.xml`；
 * -「荣誉殿堂」：五个游戏内榜单，数据由榜单页按「每天 08:00 换榜」的周期自己加载；
 * -「衣橱」：套装合集 / 翅膀合集，条目与预览图在数据包安装时已经准备好。
 *
 * 刷新不在本页：周氪、单笔、兑换三页各自下拉（桌面端为顶栏刷新按钮），
 * 一次下载同时带回全部内容，本页三张卡的摘要跟着 [RechargeActivityRepository.state]
 * 自动更新。荣誉殿堂按自己的周期加载，衣橱随数据包整包更新，都不需要刷新。
 *
 * 每张卡同时是「一镜到底」转场的起点；榜单页只带榜单 id，其余目标路由不带参数。
 */
@Composable
fun HolidayDealsScreen(onBack: () -> Unit) {
    val navigator = LocalNavigator.current
    val env = LocalAppEnv.current
    val scrollBehavior = MiuixScrollBehavior()

    // 内存里已有这份配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var config by remember { mutableStateOf(RechargeActivityRepository.cached()?.config) }

    // 三个版块来自同一次下载：子页面刷新成功后，这里也跟着换成同一份新数据。
    LaunchedEffect(Unit) {
        launch { RechargeActivityRepository.load(env) }
        RechargeActivityRepository.state.collect { ready ->
            ready?.config?.let { config = it }
        }
    }

    ScreenScaffold(
        title = "内容直达",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
    ) { padding ->
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            item(key = "holidayTitle") {
                SmallTitle("假期特惠")
            }
            item(key = "weeklyRecharge") {
                DirectEntryCard(
                    route = Route.WeeklyRecharge,
                    title = "周氪数据",
                    summary = config?.weekly?.let(::activityRangeText).orEmpty(),
                    onClick = { navigator.push(Route.WeeklyRecharge) },
                )
            }
            item(key = "singleRecharge") {
                DirectEntryCard(
                    route = Route.SingleRecharge,
                    title = "单笔特惠",
                    // 配置里没有单笔那套时没有活动时间可写，摘要留空。
                    summary = config?.single?.let(::activityRangeText).orEmpty(),
                    onClick = { navigator.push(Route.SingleRecharge) },
                )
            }
            item(key = "exchangeList") {
                DirectEntryCard(
                    route = Route.ExchangeList,
                    title = "兑换清单",
                    summary = config?.fetchedAtEpochSecond
                        ?.takeIf { it > 0L }
                        ?.let { "刷新时间：${rechargeDateTimeText(it)}" }
                        .orEmpty(),
                    onClick = { navigator.push(Route.ExchangeList) },
                )
            }

            item(key = "honorHallTitle") {
                SmallTitle("荣誉殿堂")
            }
            items(items = HonorRankKind.entries, key = { "honor/${it.id}" }) { kind ->
                DirectEntryCard(
                    route = Route.HonorRank(kind.id),
                    title = kind.title,
                    summary = "",
                    onClick = { navigator.push(Route.HonorRank(kind.id)) },
                )
            }

            item(key = "wardrobeTitle") {
                SmallTitle("衣橱")
            }
            item(key = "clothing") {
                DirectEntryCard(
                    route = Route.ClothingCollection,
                    title = "套装合集",
                    summary = ClothingSummary,
                    onClick = { navigator.push(Route.ClothingCollection) },
                )
            }
            item(key = "wing") {
                DirectEntryCard(
                    route = Route.WingCollection,
                    title = "翅膀合集",
                    summary = WingSummary,
                    onClick = { navigator.push(Route.WingCollection) },
                )
            }
        }
    }
}

/** 卡片摘要里的活动时间，如「2026-11-25 10:00 至 2026-12-02 23:59」。 */
private fun activityRangeText(activity: RechargeActivity): String =
    "${rechargeDateTimeText(activity.startEpochSecond)} 至 ${rechargeDateTimeText(activity.endEpochSecond)}"

/**
 * 目录里的一张入口卡：标题 + 一行摘要，右侧箭头。
 *
 * 整张卡同时是「一镜到底」转场的起点；[summary] 为空时不占行，卡面只剩标题。
 */
@Composable
private fun DirectEntryCard(
    route: Route,
    title: String,
    summary: String,
    onClick: () -> Unit,
) {
    AboutContentCard(modifier = Modifier.navExpansionSource(route)) {
        ArrowPreference(
            title = title,
            summary = summary.ifEmpty { null },
            onClick = onClick,
        )
    }
}
