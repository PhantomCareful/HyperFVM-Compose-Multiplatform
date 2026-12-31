package com.careful.hyperfvm.compose.data.dashboard

import com.careful.hyperfvm.compose.data.avatar.AvatarRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRefreshResult
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageState
import com.careful.hyperfvm.compose.data.foodContest.FoodContestRepository
import com.careful.hyperfvm.compose.data.image.DashboardDataImageSync
import com.careful.hyperfvm.compose.data.itemQuery.ItemQueryRepository
import com.careful.hyperfvm.compose.data.limitShop.LimitShopRepository
import com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggRepository
import com.careful.hyperfvm.compose.data.meishi.MeishiAccounts
import com.careful.hyperfvm.compose.data.meishi.MeishiNetwork
import com.careful.hyperfvm.compose.data.meishi.isFailure
import com.careful.hyperfvm.compose.data.meishi.text
import com.careful.hyperfvm.compose.data.newYear.ExchangeShopRepository
import com.careful.hyperfvm.compose.data.newYear.NewYearRepository
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository
import com.careful.hyperfvm.compose.data.scoreShop.ScoreShopRepository
import com.careful.hyperfvm.compose.data.totalPay.TotalPayRepository
import com.careful.hyperfvm.compose.data.vip.VipRepository
import com.careful.hyperfvm.compose.data.wedding.WeddingRepository
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate

/**
 * 仪表盘数据仓库：游戏配置统一读官方编码包 `config.data`（双爆 / 施肥 / 福利打卡 /
 * 欢乐假期 / 年活动 / 甜蜜岛 / 二转打折 / 结晶强化打折），Git 配置源走网络，再加上每日签到
 * 这张纯本地卡片，合并成 id → 状态 的表。
 *
 * 日氪（每日充值的节日期与默认期）不在 Git 报文里：时间与档位直接读包的
 * `rechargeActivity.xml`，见 [RechargeActivityRepository.dailyPay]；福利打卡同理，
 * 起止与关闭时间、本期新卡形态都读包的 `birthdayActivity.xml`，见
 * [DashboardGameSources.birthdayActivity]；欢乐假期也从
 * 包的 `NewActivityConfigXml.xml` 读时间与本期道具，弹层再去兑换清单里推兑换项
 * 与返场卡片名单，不依赖 Git 报文里手写的日期与名单。美食大赛同理：
 * 起止时间读同一份入口图标，返场卡片名单从兑换清单里的券兑换奖励里推。
 * 二转打折与结晶强化打折同样只看游戏配置（`compose.xml` / `crystone.xml`），
 * 没有起止时间：保险金落在打折区间内、或与正常价对不上就算在打折。
 *
 * 每个源自己兜底（失败只是它对应的几张卡缺项），所以这里不需要 try：
 * 缺项由界面按 [DashboardStatus.Failed] 显示。月末提醒不在这里：它是一句固定文案，
 * 由卡片自己带着。
 *
 * 配置包与内容直达各页共用同一份：一次 HEAD 探测确认换没换包，换包才重新下载，
 * 离线时用旧缓存兜底；Git 源仍走 [DashboardBackup] 的本地上次报文。任一来源回退，
 * 结果就标成本地模拟，仪表盘顶部会提示数据可能不准确。
 *
 * 内容直达各页不自己刷新：这里确认完包后，顺手把已经解析过的那几份配置
 * （假期特惠 / 累计充值 / 年活动 / 兑换商店）带着重新解析，二级页与三级页读到的
 * 都是这份新数据。美食大赛、欢乐扭蛋、婚礼、商城抢购与积分商城也在这里跟进：已解析过就按新包重建，
 * 没解析过就顺手预热（与道具表、合集共用仪表盘顶部那张「正在构建数据索引」进度卡）。
 * 确认换包时整张道具表的索引也在这里并行重建：进度卡要等它一起跑完才收起，
 * 否则卡片消失后内容直达各页的道具详情还读着旧包，查不到新出的道具。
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
     * [env] 用于拿温馨礼包的账号表与本地备份目录：领取是刷新的一部分——
     * 每次进页面的自动刷新与手动刷新都会顺手把礼包领了。
     */
    suspend fun refresh(env: AppEnv): DashboardSnapshot = withContext(Dispatchers.IO) {
        // 三岛兑换图与营地任务解谜图对时效性要求高，不走数据图整包更新，每次刷新顺手后台同步。
        DashboardDataImageSync.requestSync(env)
        val backup = DashboardBackup(env)
        // 游戏配置统一读官方包：与内容直达各页共用一次下载与同一条刷新基线。
        val refreshResult = ConfigPackageRepository.refresh(env)
        val packageState = when (refreshResult) {
            is ConfigPackageRefreshResult.Unchanged -> refreshResult.state
            is ConfigPackageRefreshResult.Updated -> refreshResult.state
            is ConfigPackageRefreshResult.Failed -> refreshResult.fallback
        }
        // 确实换了包：道具表索引必须跟着按新包重建，否则内容直达的配置解析完、
        // 进度卡收起后，各页的道具详情仍读到旧包甚至空表，查不到新出的道具。
        val packageUpdated = refreshResult is ConfigPackageRefreshResult.Updated

        fun packageEntry(name: String): String? = ConfigPackageRepository.entry(packageState, name)

        val (merged, luckyEgg) = coroutineScope {
            // 内容直达各页不自己刷新：主界面确认包换没换之后，把已经解析过的那几份
            // 配置跟着重新解析一遍，二级页与三级页读到的就是同一份新数据。
            val contentDirect = async {
                val ready = packageState ?: return@async
                // 并行登记：单线程的 IndexParse 仍是串行解析，但各任务在同一时刻全部
                // 进入台账，进度分母一开始就是整轮的权重，不会挨个加入导致前段虚快。
                coroutineScope {
                    launch { RechargeActivityRepository.syncPackage(env, ready) }
                    launch { TotalPayRepository.syncPackage(env, ready) }
                    launch { NewYearRepository.syncPackage(env, ready) }
                    launch { ExchangeShopRepository.syncPackage(env, ready) }
                    // 美食大赛 / 试衣间 / 扭蛋 / 婚礼 / 商城抢购 / 积分商城 / VIP 不单独做 sync：warmUp 自身按来源标记判断，
                    // 换包就重建、没解析过就预热，两种入口行为一致。
                    launch { FoodContestRepository.warmUp(env, ready) }
                    launch { AvatarRepository.warmUp(env, ready) }
                    launch { LuckyEggRepository.warmUp(env, ready) }
                    launch { WeddingRepository.warmUp(env, ready) }
                    launch { LimitShopRepository.warmUp(env, ready) }
                    launch { ScoreShopRepository.warmUp(env, ready) }
                    launch { VipRepository.warmUp(env, ready) }
                }
            }
            // 换包时与内容直达的配置并行重建整张道具表：解析会登记到重建台账，
            // 仪表盘顶部的进度卡要等它一起跑完才收起，期间卡片点击保持锁定，
            // 进入内容直达各页时道具详情就是现成的。
            val itemIndex = if (packageUpdated) {
                async { ItemQueryRepository.prebuild(env) }
            } else {
                null
            }
            // 各请求互相独立，并行发出去。全部在 Dispatchers.IO 上跑，
            // 阻塞式的 HttpURLConnection 不会占用主线程。
            val gift = async { sweetGift(env) }
            val git = async { DashboardGitSource.fetch(backup) }
            // 日氪不走 Git 源：时间与档位直接读配置包的 daily_pay 段。
            val daily = async { dailyRecharge(packageState) }
            val doubleExplosion = async { DashboardGameSources.doubleExplosion(packageEntry("activity.xml")) }
            val fertilization = async { DashboardGameSources.fertilization(packageEntry("newtask.xml")) }
            val birthdayActivity = async {
                DashboardGameSources.birthdayActivity(packageEntry("birthdayActivity.xml"))
            }
            val happyHoliday = async {
                DashboardGameSources.happyHoliday(packageEntry("NewActivityConfigXml.xml"))
            }
            val foodContest = async {
                DashboardGameSources.foodContest(packageEntry("NewActivityConfigXml.xml"))
            }
            val newYear = async { DashboardGameSources.newYear(packageEntry("new_year.xml")) }
            val sweetIsland = async { DashboardGameSources.sweetIsland(packageEntry("sweetisland.xml")) }
            // 二转与结晶打折没有起止时间：直接从游戏配置里读出正在打折的卡片与档位。
            val transferDiscount = async {
                DashboardGameSources.transferDiscount(packageEntry("compose.xml"))
            }
            val cryStoneDiscount = async {
                DashboardGameSources.cryStoneDiscount(packageEntry("crystone.xml"))
            }
            // 欢乐扭蛋不属于卡片表，单独挂在快照上给仪表盘的扭蛋卡用；
            // 它和 card_desc 一样只读 config.data 包，包里没有时卡片提示「暂无配置」。
            val egg = async { LuckyEggRepository.load(env) }
            val sources = listOf(
                gift.await(),
                git.await(),
                doubleExplosion.await(),
                fertilization.await(),
                birthdayActivity.await(),
                happyHoliday.await(),
                foodContest.await(),
                newYear.await(),
                sweetIsland.await(),
                transferDiscount.await(),
                cryStoneDiscount.await(),
            )
            val result = LinkedHashMap<DashboardCardId, DashboardEntry>()
            sources.forEach(result::putAll)
            // 日氪卡独立成项：Git 源网络异常不影响它，配置包解析失败也不影响其它卡。
            daily.await()?.let { result[DashboardCardId.DailyRecharge] = it }
            result[DashboardCardId.DailyCheckIn] = dailyCheckIn()
            contentDirect.await()
            itemIndex?.await()
            result to egg.await()
        }
        // 全部拿到再落盘：本轮成功的报文替换旧备份，失败的沿用旧值。
        backup.save()
        // 配置包只是超过保鲜期的旧缓存时，游戏卡的内容也可能不准确。
        val simulated = backup.simulated || packageState?.stale == true
        val snapshot = DashboardSnapshot(entries = merged, simulated = simulated, luckyEgg = luckyEgg)
        cache = snapshot
        snapshot
    }

    /**
     * 日氪：时间与状态直接读官方包的 `rechargeActivity.xml`（`<daily_pay>`），
     * 不依赖 Gitee 的日期。
     *
     * 处在节日活动期时状态按天画「第 n 天 / 共 m 天」；没有活动期的日子游戏用
     * startday=endday=0 的默认期，这时没有起止时间，文案写「每日重置」。
     * 点卡直接进内容直达的日氪页（[DashboardEntry.routeId]）：日期卡、各档奖励
     * 与兑换清单入口都收在那一页，不开弹层。
     */
    private suspend fun dailyRecharge(packageState: ConfigPackageState?): DashboardEntry? {
        val ready = packageState as? ConfigPackageState.Ready ?: return DashboardEntry(DashboardStatus.Failed)
        val activity = RechargeActivityRepository.dailyPay(ready) ?: return DashboardEntry(DashboardStatus.Failed)
        val start = activity.startDate
        val end = activity.endDate
        val status = if (start != null && end != null) {
            val today = DashboardDates.today()
            when {
                today.isBefore(start) -> "即将开始"
                // 缓存的旧期已结束：游戏里这时已回到默认期，文案跟着回。
                today.isAfter(end) -> "每日重置"
                else -> "${DashboardDates.daysBetween(start, today)}/${DashboardDates.daysBetween(start, end)}"
            }
        } else {
            "每日重置"
        }
        return DashboardEntry(status = status, routeId = "dailyRecharge")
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
