package com.careful.hyperfvm.compose.data.dashboard

import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggRepository
import com.careful.hyperfvm.compose.data.meishi.MeishiAccounts
import com.careful.hyperfvm.compose.data.meishi.MeishiNetwork
import com.careful.hyperfvm.compose.data.meishi.isFailure
import com.careful.hyperfvm.compose.data.meishi.text
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * 仪表盘数据仓库：五个网络源并行拉取，加上每日签到这张纯本地卡片，合并成 id → 状态 的表。
 *
 * 每个源自己兜底（失败只是它对应的几张卡缺项），所以这里不需要 try：
 * 缺项由界面按 [DashboardStatus.Failed] 显示。月末提醒不在这里：它是一句固定文案，
 * 由卡片自己带着（同 Java 版）。
 *
 * 每次刷新都会建一份 [DashboardBackup]：成功拿到的原始报文存一份，连不上时拿上一次的
 * 报文重新解析（日期相关的状态按当天重算）。只要有源回退了，结果就标成本地模拟，
 * 仪表盘顶部会提示数据可能不准确；一次都没成功过时没有备份，卡片照旧显示「获取失败」。
 */
object DashboardRepository {

    /** 每日签到满 25 天后的状态，带状态卡绿底。 */
    private const val CheckInClaimable = "可以领奖"

    /** 上一次刷新出来的结果：切换 Tab 回来先用它渲染，不必等网络。 */
    @Volatile
    private var cache: DashboardSnapshot? = null

    fun cached(): DashboardSnapshot? = cache

    /** 全量刷新一次，返回值同时写进 [cache]。
     *
     * [env] 用于拿温馨礼包的账号表与本地备份目录：领取是刷新的一部分，与 Java 版一致——
     * 每次进页面的自动刷新手动刷新都会顺手把礼包领了。
     */
    suspend fun refresh(env: AppEnv): DashboardSnapshot = withContext(Dispatchers.IO) {
        val backup = DashboardBackup(env)
        val (merged, luckyEgg) = coroutineScope {
            // 六个请求各自独立，并行发出去。全部在 Dispatchers.IO 上跑，
            // 阻塞式的 HttpURLConnection 不会占用主线程。
            val gift = async { sweetGift(env) }
            val git = async { DashboardGitSource.fetch(backup) }
            val doubleExplosion = async { DashboardGameSources.doubleExplosion(backup) }
            val fertilization = async { DashboardGameSources.fertilization(backup) }
            val newYear = async { DashboardGameSources.newYear(backup) }
            val sweetIsland = async { DashboardGameSources.sweetIsland(backup) }
            // 欢乐扭蛋不属于卡片表，单独挂在快照上给仪表盘的扭蛋卡用；
            // 它强依赖数据包（与 card_desc.xml 同版），所以只读包内配置，不走网络。
            val egg = async { LuckyEggRepository.load(env) }
            val sources = listOf(
                gift.await(),
                git.await(),
                doubleExplosion.await(),
                fertilization.await(),
                newYear.await(),
                sweetIsland.await(),
            )
            val result = LinkedHashMap<DashboardCardId, DashboardEntry>()
            sources.forEach(result::putAll)
            result[DashboardCardId.DailyCheckIn] = dailyCheckIn()
            result to egg.await()
        }
        // 全部拿到再落盘：本轮成功的报文替换旧备份，失败的沿用旧值。
        backup.save()
        val snapshot = DashboardSnapshot(entries = merged, simulated = backup.simulated, luckyEgg = luckyEgg)
        cache = snapshot
        snapshot
    }

    /**
     * 温馨礼包：没有账号显示「暂无账号」，有账号就整批领取一次。
     *
     * 领取结果直接当卡片状态：失败时再带上 [DashboardEntry.error]，
     * 卡片会把右下角图标换成失败态。
     */
    private fun sweetGift(env: AppEnv): Map<DashboardCardId, DashboardEntry> {
        val accounts = MeishiAccounts.of(env).accounts
        val claim = MeishiNetwork.claim(accounts.map { it.openId })
        return mapOf(
            DashboardCardId.SweetGift to DashboardEntry(
                status = claim.text,
                error = claim.isFailure,
            ),
        )
    }

    /** 每日签到纯本地算：1-24 号显示月签道具进度，25 号起到本月结束是「可以领奖」。 */
    private fun dailyCheckIn(): DashboardEntry {
        val day = LocalDate.now().dayOfMonth
        return if (day in 1..24) {
            DashboardEntry("$day/25")
        } else {
            DashboardEntry(CheckInClaimable, style = DashboardStyle.Green)
        }
    }
}
