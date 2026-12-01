package com.careful.hyperfvm.compose.screen.holidayDeals

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import top.yukonga.miuix.kmp.preference.ArrowPreference

/**
 * 假期特惠的目录页：周氪数据 / 单笔特惠 / 兑换清单三个版块。
 *
 * 三个版块的数据都来自同一份 `rechargeActivity.xml`，任一页刷新都会同时更新另外两页。
 *
 * 每张卡同时是「一镜到底」转场的起点，目标路由不带参数。
 */
@Composable
fun HolidayDealsScreen(onBack: () -> Unit) {
    val navigator = LocalNavigator.current

    ScreenScaffold(
        title = "假期特惠",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
    ) { padding ->
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，滚动与顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding() + 24.dp,
            ),
        ) {
            item(key = "tips") {
                TipsCard(
                    tips = "实时解析游戏内的周氪数据、单笔特惠、兑换清单，帮助您第一时间获取游戏资讯。",
                )
            }
            item(key = "weeklyRecharge") {
                AboutContentCard(
                    modifier = Modifier.navExpansionSource(Route.WeeklyRecharge),
                ) {
                    ArrowPreference(
                        title = "周氪数据",
                        onClick = { navigator.push(Route.WeeklyRecharge) },
                    )
                }
            }
            item(key = "singleRecharge") {
                AboutContentCard(
                    modifier = Modifier.navExpansionSource(Route.SingleRecharge),
                ) {
                    ArrowPreference(
                        title = "单笔特惠",
                        onClick = { navigator.push(Route.SingleRecharge) },
                    )
                }
            }
            item(key = "exchangeList") {
                AboutContentCard(
                    modifier = Modifier.navExpansionSource(Route.ExchangeList),
                ) {
                    ArrowPreference(
                        title = "兑换清单",
                        onClick = { navigator.push(Route.ExchangeList) },
                    )
                }
            }
        }
    }
}
