package com.careful.hyperfvm.compose.screen.dataCenter.honorHall

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.data.honorHall.HonorRankKind
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.about.AboutContentCard
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.preference.ArrowPreference

/**
 * 荣誉殿堂的目录页：五个榜单各一张目录卡，卡内只有标题。
 *
 * 点击压栈到对应榜单页 [HonorRankScreen]；每张卡同时是「一镜到底」转场的起点，
 * 目标路由只带榜单 id，返回栈恢复后照样能定位到同一个榜单。
 */
@Composable
fun HonorHallScreen(onBack: () -> Unit) {
    val navigator = LocalNavigator.current

    ScreenScaffold(
        title = "荣誉殿堂",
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
                    tips = "榜单每天 08:00 更新，当天内再次进入直接读取上次结果；" +
                        "首次进入需要抓取三个平台的全部区服，请耐心等待。",
                )
            }
            item(key = "title") {
                SmallTitle("榜单目录")
            }
            items(items = HonorRankKind.entries, key = { it.id }) { kind ->
                AboutContentCard(
                    modifier = Modifier.navExpansionSource(Route.HonorRank(kind.id)),
                ) {
                    ArrowPreference(
                        title = kind.title,
                        onClick = { navigator.push(Route.HonorRank(kind.id)) },
                    )
                }
            }
        }
    }
}
