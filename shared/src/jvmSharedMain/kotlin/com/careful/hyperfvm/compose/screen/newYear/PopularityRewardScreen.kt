package com.careful.hyperfvm.compose.screen.newYear

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.data.itemQuery.ItemEntry
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.newYear.NewYearRepository
import com.careful.hyperfvm.compose.data.newYear.NewYearState
import com.careful.hyperfvm.compose.data.newYear.PopularityRewards
import com.careful.hyperfvm.compose.data.newYear.tipsText
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.screen.holidayDeals.RechargeFailedState
import com.careful.hyperfvm.compose.ui.isWideGridLayout
import com.careful.hyperfvm.compose.ui.rememberTopBarScrollSync
import com.careful.hyperfvm.compose.ui.topItemPosition
import kotlinx.coroutines.flow.collect
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior

/** 手势说明：与假期特惠的各二级页一致。 */
private const val PageSubtitle = "长按查看道具名称，点击查看详情"

/** 一次都没加载成功时的兜底文案（正常异常里自带更具体的信息）。 */
private const val DefaultErrorTips = "获取声望奖励配置失败，请检查网络后重试。"

/**
 * 「X年活动 · 声望奖励」页：一年内累计声望的 18 档奖励。
 *
 * 数据来自配置 `new_year.xml` 的 `<Popularity>`（见 [NewYearRepository]），
 * 每档一个「声望达到XXXX」的分节标题，标题下是这一档的 4 件道具。
 * 声望奖励全部是绑定道具，没有「绑定与否」的警示语境，卡片统一用常规底色。
 *
 * 列数沿用假期特惠：手机竖屏每行把一档的 4 件道具一次排完；手机横屏、平板与
 * 桌面按道具图的原始尺寸排成居中的换行块，档位标题的横线也收在块内。
 *
 * 刷新不在这页：内容直达目录每次进入都会核对一次配置，这里进入时内存里通常
 * 已有数据就直接渲染；进程被回收过才走磁盘缓存 / 联网兜底。
 */
@Composable
fun PopularityRewardScreen(onBack: () -> Unit) {
    val env = LocalAppEnv.current
    val scrollBehavior = MiuixScrollBehavior()
    val listState = rememberLazyListState()
    val topBarSync = rememberTopBarScrollSync(
        scrollBehavior = scrollBehavior,
        topItem = { listState.topItemPosition() },
    )

    // 内存里已有配置就先渲染；进程被回收过才重新读缓存 / 联网。
    var state by remember { mutableStateOf(NewYearRepository.cached()) }
    var loading by remember { mutableStateOf(state == null) }
    var error by remember { mutableStateOf<String?>(null) }
    // 失败页的「重新加载」要跳过磁盘缓存重新下载；首次进入则走 load 的缓存优先路径。
    var reloadToken by remember { mutableIntStateOf(0) }
    var retryRequested by remember { mutableStateOf(false) }

    // 目录页刷新成功后，正在显示的这页也跟着换数据。
    LaunchedEffect(Unit) {
        NewYearRepository.state.collect { ready ->
            if (ready != null) {
                state = ready
                error = null
            }
        }
    }

    LaunchedEffect(reloadToken) {
        val hasData = state?.config?.popularity != null
        if (!hasData) loading = true
        val result = if (retryRequested) {
            NewYearRepository.refresh(env)
        } else {
            NewYearRepository.load(env)
        }
        when (result) {
            is NewYearState.Ready -> {
                state = result
                error = null
            }

            is NewYearState.Failed -> if (!hasData) error = result.message
        }
        loading = false
        retryRequested = false
    }

    // 道具表一次索引好：长按提示要名称，详情弹层要整条记录。
    // 数据包缺失时降级为空表，提示里退回道具 id，不阻断整个页面。
    var itemsById by remember { mutableStateOf<Map<String, ItemEntry>>(emptyMap()) }
    LaunchedEffect(Unit) {
        itemsById = runCatching {
            ItemQueryRepository.indexById(ItemQueryRepository.ensureLoaded(env))
        }.getOrDefault(emptyMap())
    }

    // 详情弹层：收起动画期间内容还得在，所以关闭分成「请求关闭」与「收尾清空」两步。
    var detailItem by remember { mutableStateOf<RechargeItem?>(null) }
    var showDetail by remember { mutableStateOf(false) }

    val popularity = state?.config?.popularity
    val sections = remember(popularity) { popularity?.let(::popularitySections).orEmpty() }
    val wide = isWideGridLayout()
    val retry: () -> Unit = {
        if (!loading) {
            loading = true
            error = null
            retryRequested = true
            reloadToken += 1
        }
    }

    ScreenScaffold(
        title = "声望奖励",
        subtitle = PageSubtitle,
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
        scrollBehavior = scrollBehavior,
        contentScroll = topBarSync,
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize()) {
            when {
                popularity != null -> NewYearRewardList(
                    sections = sections,
                    itemsById = itemsById,
                    listState = listState,
                    padding = padding,
                    wide = wide,
                    // 声望奖励全是绑定道具，卡片统一用常规底色。
                    emphasized = false,
                    onItemClick = { item ->
                        detailItem = item
                        showDetail = true
                    },
                    header = {
                        TipsCard(tips = popularity.tipsText, outerPadding = PaddingValues(0.dp))
                    },
                )

                loading -> NewYearLoadingState(padding, "正在获取声望奖励配置")

                else -> RechargeFailedState(
                    padding = padding,
                    message = error.orEmpty().ifEmpty { DefaultErrorTips },
                    onRetry = retry,
                )
            }

            NewYearDetailSheet(
                show = showDetail,
                item = detailItem,
                itemsById = itemsById,
                onDismissRequest = { showDetail = false },
                onDismissFinished = { detailItem = null },
            )
        }
    }
}

/** 每档一个分节：标题写「声望达到[exp]」，与结算界面的说法一致。 */
private fun popularitySections(rewards: PopularityRewards): List<NewYearSection> =
    rewards.tiers.map { tier ->
        NewYearSection(
            key = "level/${tier.level}",
            title = "声望达到${tier.exp}",
            items = tier.items,
        )
    }
