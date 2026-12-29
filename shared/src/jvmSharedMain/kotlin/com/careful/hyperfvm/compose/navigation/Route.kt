package com.careful.hyperfvm.compose.navigation

import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.NavReplaceAnimated
import top.yukonga.miuix.kmp.nav.core.NavReplaceDirection

/**
 * 应用内的全部导航目标。
 *
 * 五个一级界面在 [Main] 里由 Pager 承载，不参与压栈；这里只定义需要叠加在
 * 一级界面之上的二级页面。栈用 `navBackStackOf` 建在内存里，要跨 Activity 重建
 * 存活时靠 [com.careful.hyperfvm.compose.navigation.NavBackStackSaver] 存成 [id] 列表。
 */
sealed interface Route : NavKey {

    /** 主框架：仪表盘 / 防御卡 / 数据中心 / 内容直达 / 设置。 */
    data object Main : Route

    /**
     * 温馨礼包链接管理页：账号列表、添加链接、礼包清单与使用说明。
     *
     * 账号数据存在 [com.careful.hyperfvm.compose.data.meishi.MeishiAccounts] 里，
     * 路由不带参数；仪表盘卡片的领取结果也直接读同一份状态。
     */
    data object MeishiWechat : Route

    /**
     * 收件箱：云端通知的本地存档，入口在仪表盘顶栏左上角。
     *
     * 列表全部来自 [com.careful.hyperfvm.compose.data.notification.NotificationRepository]，
     * 路由不带参数；收件发生在启动与仪表盘刷新时，不在本页。
     */
    data object NotificationInbox : Route

    /** 关于页，同时也是「转场样式」设置的观察入口。 */
    data object About : Route

    /**
     * 主题设置页：配色模式（浅色 / 深色 / 跟随系统 / Monet）、主题风格与底栏外观。
     *
     * 设置页的「主题」卡只留一行入口，具体项都收在这里。
     */
    data object ThemeSettings : Route

    /** 授权检查页：四项系统授权的跳转入口与授予状态。 */
    data object Permission : Route

    /** 共建团页：致谢参与开发的同学名单。 */
    data object CoContributorTeam : Route

    /** 致谢页（游戏相关）。 */
    data object ThanksGame : Route

    /** 致谢页（App相关）。 */
    data object ThanksApp : Route

    /** 开源许可页：Apache License 2.0 全文与 NOTICE 声明。 */
    data object OpenSourceLicenses : Route

    /** 今日运势页：4 个不同速率播放的海星动图，定格算分。 */
    data object TodayLucky : Route

    /** 试衣间页：7 个槽位试穿全部途径获得的饰品，可保存搭配到衣橱。 */
    data object DressUp : Route

    /** 衣橱页：展示已保存的搭配组合，点卡片弹 BottomSheet 看每件饰品的图片和名字。 */
    data object Wardrobe : Route

    /** 资源储备计算器页：按道具数量折算威望 / 金币 / 礼券 / 魅力币的储备总量。 */
    data object ResourceCalculator : Route

    /** 强卡成功率计算器页：按主卡/副卡/四叶草/VIP/公会组合估算强化成功率。 */
    data object CardOddsCalculator : Route

    /** 分解兑换计算器目录页：星座卡 / 生肖卡 / 至尊金卡三页，点击卡片进入对应计算界面。 */
    data object DecomposeCalculatorIndex : Route

    /**
     * 分解兑换计算界面（星座卡 / 生肖卡 / 金卡）。
     *
     * 只存形态卡图 id：内容从静态的
     * [com.careful.hyperfvm.compose.data.cardDetail.CardLibrary] 里取，返回栈恢复时
     * 只要有这张图就能拿到同一张卡。
     * [fromDetail] 为 true 表示从卡片数据详情页进入（右上角 Tune 跳目录），
     * false 表示从目录页进入（右上角 Notes 跳该卡数据详情页，不带翻页）。
     */
    data class DecomposeCalculator(val image: String, val fromDetail: Boolean = false) : Route

    /** 概率公示合集目录页：宝箱概率 / 抽奖概率两页，按类别分列全部条目。 */
    data object OddsDisclosure : Route

    /**
     * 单个宝箱的概率公示详情页。
     *
     * 只存两个下标：内容从静态的
     * [com.careful.hyperfvm.compose.data.oddsDisclosure.OddsDataRepository] 里取，
     * 返回栈恢复时只要有下标就能拿到同一份数据。
     */
    data class OddsDisclosureInfo(val categoryIndex: Int, val boxIndex: Int) : Route

    /**
     * 单场抽奖的概率公示详情页。
     *
     * 与 [OddsDisclosureInfo] 同构：只存两个下标，内容从静态的
     * [com.careful.hyperfvm.compose.data.oddsDisclosure.OddsDataRepository] 里取，
     * 返回栈恢复时只要有下标就能拿到同一份数据。
     */
    data class LotteryOddsInfo(val categoryIndex: Int, val drawIndex: Int) : Route

    /**
     * 单张卡（防御卡 / 拐）的数据详情页。
     *
     * 只存形态卡图 id：详情内容从静态的
     * [com.careful.hyperfvm.compose.data.cardDetail.CardLibrary] 里取，返回栈恢复时
     * 只要有这张图就能拿到同一张卡。
     *
     * [fromCatalog] 标记本次进入来自防御卡目录（含目录内的筛选与排序），只有这类进入
     * 才在详情页提供按目录顺序的「上一张 / 下一张」翻页；从食神谱、相关卡片等入口进入
     * 不带该标记，因此不显示翻页按钮。
     * [replaceDirection] 只在详情页内翻页时由目标路由给出，决定这次栈顶替换播放哪种
     * 转场；它不参与路由 [id]，存档恢复后回到默认的 null（普通无动画替换）。
     */
    data class CardDetail(
        val image: String,
        override val instance: Long = 0L,
        val fromCatalog: Boolean = false,
        override val replaceDirection: NavReplaceDirection? = null,
    ) : Repeatable, NavReplaceAnimated {
        override val pageId: String get() = "$CardDetailIdPrefix$image"

        override fun withInstance(instance: Long): CardDetail = copy(instance = instance)
    }

    /**
     * 单个食神谱的数据详情页。
     *
     * 只存食神谱卡图 id：内容从静态的
     * [com.careful.hyperfvm.compose.data.cookery.CookeryData] 里取。
     */
    data class CookeryDetail(val image: String, override val instance: Long = 0L) : Repeatable {
        override val pageId: String get() = "$CookeryDetailIdPrefix$image"

        override fun withInstance(instance: Long): CookeryDetail = copy(instance = instance)
    }

    /**
     * 一张增幅卡或某一类增幅卡的增幅名单页：上方列增幅卡，下方列被它们增幅的防御卡。
     *
     * [key] 是名单标识：整类名单为 `category/类别名`（如 `category/Straight`），
     * 拐卡自身名单为 `card/拐卡 id`。名单全部从各卡的 amplifierSlots 自动推导
     * （见 [com.careful.hyperfvm.compose.data.cardDetail.AmplifierRoster]），
     * 不随路由携带；返回栈恢复后按 key 就能找回同一份。
     */
    data class AmplifierRoster(val key: String, override val instance: Long = 0L) : Repeatable {
        override val pageId: String get() = "$AmplifierRosterIdPrefix$key"

        override fun withInstance(instance: Long): AmplifierRoster = copy(instance = instance)
    }

    /**
     * 数据图的一个浏览页：单个分类，或分类内的一个分组（米鼠的图分氪金 / 资料两组）。
     *
     * 入口是内容直达「数据图合集」大卡下的气泡：只存分类 id 与分组名，图片目录与
     * 本地文件都从静态目录 [com.careful.hyperfvm.compose.data.image.DataImageCollections]
     * 与磁盘现读，返回栈恢复后按这两个值就能找回同一页。
     */
    data class DataImageCategory(val categoryId: String, val group: String? = null) : Route

    /**
     * 欢乐扭蛋的奖励清单页：按类别展示活动配置 `<ShowList>` 里的全部奖品。
     *
     * 不带参数：数据从
     * [com.careful.hyperfvm.compose.data.luckyEgg.LuckyEggRepository] 取，进程重建后
     * 自己重新加载一份。
     */
    data object LuckyEggRewards : Route

    /**
     * 欢乐扭蛋的累计好礼页：各档累计扭蛋次数对应的礼包内容。
     *
     * 不带参数：礼包 id 来自活动配置，具体内容去 card_desc.xml 里查。
     */
    data object LuckyEggAwards : Route

    /**
     * 数据包更新页：与首次更新共用同一套界面，只是标题与副标题不同。
     *
     * 由仪表盘的「数据包有新版本」提示卡进入；用户点下载之前可以返回，
     * 一旦开始下载就锁在本页，直到「开启新世界」才回到仪表盘。
     */
    data object DataPackUpdate : Route

    /**
     * App 自更新页（发现新版本）：展示更新日志并提供直链 / 网盘下载。
     *
     * 由仪表盘的「App 有新版本」提示卡进入；下载在进程级协程里继续，中途可返回。
     */
    data object AppUpdate : Route

    /**
     * 套装合集页：全部套装的瀑布流，顶栏筛选性别、下方搜索，
     * 点卡片在同一页的弹层里看基础信息与续费价格。
     */
    data object ClothingCollection : Route

    /**
     * 翅膀合集页：与套装合集同款布局，顶栏筛选性别、下方搜索，
     * 点卡片在弹层里看基础信息与续费价格。
     */
    data object WingCollection : Route

    /**
     * 成就徽章合集页：卡片是只放小图标的方卡，徽章没有性别，顶栏不提供筛选；
     * 点卡片在弹层里看类型、等级与逐行加成（徽章都是永久有效，没有续费信息）。
     */
    data object BadgeCollection : Route

    /**
     * 项链戒指合集页：与成就徽章合集同款的无性别方卡布局，收录 0x140 段的饰品、
     * 戒指与纪念指环；点卡片在弹层里看类型、等级与逐行加成。
     */
    data object NecklaceRingCollection : Route

    /**
     * 婚礼页：按婚礼规格分四节展示可选的婚礼套装，每张卡片放男女两件。
     * 点卡片在弹层里看两件套装的体力与描述。
     *
     * 不带参数：数据来自配置包 `wedding.xml`（见
     * [com.careful.hyperfvm.compose.data.wedding.WeddingRepository]），进程重建后自己重新加载一份。
     */
    data object Wedding : Route

    /**
     * VIP 等级福利页：按等级分 VIP1 ~ VIPMAX（当前 VIP16）若干个横向滑动的子页。
     *
     * 不带参数：数据来自官方配置包 `activity_award.xml` 的 `<vip_award>`
     * （见 [com.careful.hyperfvm.compose.data.vip.VipRepository]），等级数跟着配置走、
     * 追加新等级不用改代码；进程重建后自己重新加载一份。
     */
    data object Vip : Route

    /** 食神谱合集目录页：按上等佳肴 / 秘制佳肴 / 极品佳肴分组列出全部食神谱。 */
    data object CookeryIndex : Route

    /** 武器宝石全能数据库目录页：按主武器 / 副武器 / 超级武器分组列出全部武器宝石。 */
    data object WeaponGemIndex : Route

    /**
     * 单把武器的数据详情页。
     *
     * 只存武器图 id：详情内容从静态的
     * [com.careful.hyperfvm.compose.data.weaponGem.WeaponGemData] 里取，返回栈恢复时
     * 只要有这张图就能找回同一把武器。
     */
    data class WeaponGemDetail(val image: String, override val instance: Long = 0L) : Repeatable {
        override val pageId: String get() = "$WeaponGemDetailIdPrefix$image"

        override fun withInstance(instance: Long): WeaponGemDetail = copy(instance = instance)
    }

    /**
     * 查黑系统的骗子详情页。
     *
     * 只存 QQ 号：内容优先从 [com.careful.hyperfvm.compose.data.fraud.FraudRepository]
     * 的查询缓存取，进程回收后缓存为空时详情页会按这个号重查。
     */
    data class IcuFraud(val qq: String) : Route

    /**
     * 查黑系统的名单页：展示全部已标记的 QQ 号，在本地名单里搜索。
     *
     * 名单不随路由传递，进页时从 [com.careful.hyperfvm.compose.data.fraud.FraudRepository]
     * 拉取；详情页与名单页之间不互相携带数据。
     */
    data object FraudList : Route

    /**
     * 美食数据站：整页内嵌 https://msdzls.cn/，从仪表盘右上角的站点图标进入。
     *
     * 不带参数：页内的全部浏览都在同一个 WebView 里完成，不另开浏览页；
     * 横滑返回在注册处关掉，横向手势留给网页。桌面端没有可用的 WebView，
     * 该路由不可达：站点图标直接交给系统浏览器。
     */
    data object DataStation : Route

    /**
     * 通用内置浏览器页：在页内 WebView 里打开任意网页（公会资源站各入口等），
     * 点击入口直接进入，不弹二次确认。
     *
     * 只存初始地址 [url]；页内跳转都在同一个 WebView 里完成，不另开浏览页。
     * 横滑返回在注册处关掉，横向手势留给网页。桌面端没有可用的 WebView，
     * 该路由不可达：入口直接交给系统浏览器。
     */
    data class InAppBrowser(val url: String) : Route

    /**
     * 单个排行榜页：平台 / 区服筛选与搜索都在页面内完成。
     *
     * 只存榜单 id（[com.careful.hyperfvm.compose.data.honorHall.HonorRankKind.id]）：
     * 榜单数据在打开 App 进入仪表盘时由主界面后台预取（按 08:00 换榜周期判定，本期还没刷过才联网），
     * 这里进入时直接读结果；返回栈恢复后按 id 就能找回同一个榜单。
     */
    data class HonorRank(val kindId: String) : Route

    /**
     * 数据图合集更新通知的跳转信号（占位路由，不压入返回栈）。
     *
     * 主框架收到本路由时退回主界面并切到「内容直达」页签，由主界面 / 内容直达页的预取与刷新逻辑接管；
     * 本路由没有对应界面，也不参与返回栈恢复。
     */
    data object HolidayDeals : Route

    /**
     * 周氪数据页：按档位展示累计充值奖励。
     *
     * 不带参数：数据从
     * [com.careful.hyperfvm.compose.data.rechargeActivity.RechargeActivityRepository]
     * 取，进程重建后自己重新加载一份。
     */
    data object WeeklyRecharge : Route

    /**
     * 单笔特惠页：按档位展示单笔充值的奖励。
     *
     * 不带参数：数据与周氪数据同源（同一份 `rechargeActivity.xml`），两套活动各自挑本期；
     * 进程重建后自己重新加载一份。
     */
    data object SingleRecharge : Route

    /**
     * 日氪数据页：每天按当日累计充值领取的 5 档奖励。
     *
     * 不带参数：数据与周氪、单笔同源（同一份 `rechargeActivity.xml` 的 `<daily_pay>`），
     * 节日期挑落在今天的那一期、其余日子用 0/0 默认期；进程重建后自己重新加载一份。
     */
    data object DailyRecharge : Route

    /**
     * 积分商城页：神秘商人 / 黑市商人两个分页，两个商人都按组每周四 11:00 轮换。
     *
     * 不带参数：数据来自游戏配置 `scoreshop.xml`（见
     * [com.careful.hyperfvm.compose.data.scoreShop.ScoreShopRepository]），
     * 当前在售的组由配置里的 group 数与锚点推算（游戏里这一项由服务器下发）；
     * 进程重建后自己重新加载一份。
     */
    data object ScoreShop : Route

    /**
     * 商城抢购页：限量抢购 / 限时抢购两个分页，只展示当前日期段。
     *
     * 不带参数：数据来自游戏配置 `limit_shop.xml`（见
     * [com.careful.hyperfvm.compose.data.limitShop.LimitShopRepository]），
     * 配置里的多个日期段按「今天」（北京时间）挑出正在进行的那一期；
     * 进程重建后自己重新加载一份。
     */
    data object LimitShop : Route

    /**
     * 兑换清单页：按节日 / 限时 / 长期 / 其他四个 Tab 展示有效期内的兑换项。
     *
     * 不带参数：数据与周氪、单笔同源（同一份 `rechargeActivity.xml`），
     * 进程重建后自己重新加载一份。
     */
    data object ExchangeList : Route

    /**
     * 累计充值页：24 档累充奖励的封面画廊与逐档奖品清单。
     *
     * 不带参数：数据来自配置 `pay_award.xml`（见
     * [com.careful.hyperfvm.compose.data.totalPay.TotalPayRepository]），
     * 奖品名称查配置包里的 card_desc.xml、图片走数据包；进程重建后自己重新加载一份。
     */
    data object TotalPay : Route

    /**
     * 年度声望奖励页：「X年活动」下的悬赏声望奖励，一年内累计声望换 18 档道具。
     *
     * 不带参数：数据来自配置 `new_year.xml` 的 `<Popularity>`（见
     * [com.careful.hyperfvm.compose.data.newYear.NewYearRepository]），
     * 进程重建后自己重新加载一份。
     */
    data object PopularityReward : Route

    /**
     * 百万消费页：「X年活动」下的累计消费奖励，三个大档位分 Tab。
     *
     * 不带参数：数据来自配置 `new_year.xml` 的 `<limit_reward>`（与声望奖励同源），
     * 进程重建后自己重新加载一份。
     */
    data object LimitedGift : Route

    /**
     * 幸运转转页：「X年活动」下的幸运转转 / 豪华转转两个分页。
     *
     * 不带参数：数据来自游戏配置 `dog_card.xml`（见
     * [com.careful.hyperfvm.compose.data.newYear.DogCardRepository]），
     * 进程重建后自己重新加载一份。
     */
    data object LuckyDraw : Route

    /**
     * 幸运转转兑换商店页：「X年活动」下的兑换 / 分解 / 召唤三个分页。
     *
     * 不带参数：数据来自游戏配置 `animals_card.xml`（见
     * [com.careful.hyperfvm.compose.data.newYear.ExchangeShopRepository]），
     * 进程重建后自己重新加载一份。
     */
    data object ExchangeShop : Route

    /**
     * 美食大赛的奖励与任务清单页：奖励 / 进阶挑战 / 第 1~4 周六个 Tab。
     *
     * 不带参数：数据来自配置包 `food_contest.xml`（见
     * [com.careful.hyperfvm.compose.data.foodContest.FoodContestRepository]），
     * 入口在仪表盘美食大赛弹层的开始 / 结束日期卡下方。
     */
    data object FoodContest : Route

    /**
     * 更新公告页：在 App 内直接浏览云端仓库里那条 B 站图文公告。
     *
     * 不带参数：页面自己拉最新链接，同一期公告的正文与图片都有本地缓存。
     */
    data object Announcement : Route

    /**
     * 官方动态页：官方账号「美食大战老鼠官方」的图文动态与投稿视频（双页签）。
     *
     * 序列化 id 为 `announcementArchive`，返回栈恢复后仍对应本页；
     * 列表与正文都由页面自己拉，首页列表与视频详情有磁盘缓存。
     */
    data object AnnouncementArchive : Route

    /**
     * 合集里的某一期公告。
     *
     * 只存 cv 号：标题与正文由页面自己拉，进程回收后重新打开也能照常加载。
     */
    data class AnnouncementArticle(val cvId: String) : Route

    /**
     * 任意一条哔哩哔哩图文动态（opus）的阅读页，目前用于巅峰对决弹层里的
     * 「赛季规则 / 赛季奖励」。
     *
     * 正文复用更新公告那套解析与缓存；只存 opus id 与顶栏标题，进程回收后
     * 重新打开也能照常加载。
     */
    data class BilibiliOpus(val opusId: String, val title: String) : Route

    /**
     * 一条投稿视频的播放页：Android 端在 App 内播放，桌面端兜底交给浏览器打开。
     *
     * 只存 bvid 与顶栏标题，详情与播放地址由页面自己拉；进程回收后重新打开也能照常加载。
     */
    data class BilibiliVideo(val bvid: String, val title: String) : Route

    /**
     * 哔哩哔哩账号页：扫码登录 / 查看当前账号 / 退出登录。
     *
     * 不带参数：二维码与登录态都由页面自己管，进程回收后重新生成一张就行。
     */
    data object BiliLogin : Route

    /**
     * 允许在返回栈里同时存在多份的路由。
     *
     * 返回栈按 key 去重，同一张卡 / 同一张食神谱从不同路径点进来时会叠成多层，
     * [instance] 只用来保证 key 唯一，页面内容取决于其它参数；[pageId] 是去掉
     * 实例号之后的语义标识，恢复与「是不是同一个页面」的判断都用它。
     */
    sealed interface Repeatable : Route {
        /** 本次入栈的实例号，只用来保证 key 唯一。 */
        val instance: Long

        /** 同一页面的语义标识（不含实例号）。 */
        val pageId: String

        fun withInstance(instance: Long): Repeatable
    }

    /** 写进 Bundle 时用的稳定标识；新增页面必须在这里补一条。 */
    val id: String
        get() = when (this) {
            Main -> "main"
            MeishiWechat -> "meishiWechat"
            NotificationInbox -> "notificationInbox"
            About -> "about"
            ThemeSettings -> "themeSettings"
            Announcement -> "announcement"
            AnnouncementArchive -> "announcementArchive"
            is AnnouncementArticle -> "announcementArticle/$cvId"
            is BilibiliOpus -> "bilibiliOpus/$opusId/$title"
            is BilibiliVideo -> "bilibiliVideo/$bvid/$title"
            BiliLogin -> "biliLogin"
            Permission -> "permission"
            CoContributorTeam -> "coContributorTeam"
            ThanksGame -> "thanksGame"
            ThanksApp -> "thanksApp"
            OpenSourceLicenses -> "openSourceLicenses"
            TodayLucky -> "todayLucky"
            DressUp -> "dressUp"
            Wardrobe -> "wardrobe"
            ResourceCalculator -> "resourceCalculator"
            CardOddsCalculator -> "cardOddsCalculator"
            DecomposeCalculatorIndex -> "decomposeCalculatorIndex"
            is DecomposeCalculator -> if (fromDetail) "$DecomposeCalculatorDetailIdPrefix$image" else "$DecomposeCalculatorIdPrefix$image"
            OddsDisclosure -> "oddsDisclosure"
            is OddsDisclosureInfo -> "oddsDisclosureInfo/$categoryIndex/$boxIndex"
            is LotteryOddsInfo -> "lotteryOddsInfo/$categoryIndex/$drawIndex"
            is DataImageCategory -> "dataImageCategory/$categoryId/${group.orEmpty()}"
            LuckyEggRewards -> "luckyEggRewards"
            LuckyEggAwards -> "luckyEggAwards"
            DataPackUpdate -> "dataPackUpdate"
            AppUpdate -> "appUpdate"
            ClothingCollection -> "clothingCollection"
            WingCollection -> "wingCollection"
            BadgeCollection -> "badgeCollection"
            NecklaceRingCollection -> "necklaceRingCollection"
            Wedding -> "wedding"
            Vip -> "vip"
            CookeryIndex -> "cookeryIndex"
            WeaponGemIndex -> "weaponGemIndex"
            is IcuFraud -> "icuFraud/$qq"
            FraudList -> "fraudList"
            DataStation -> "dataStation"
            is InAppBrowser -> "inAppBrowser/$url"
            is HonorRank -> "honorRank/$kindId"
            HolidayDeals -> "holidayDeals"
            WeeklyRecharge -> "weeklyRecharge"
            SingleRecharge -> "singleRecharge"
            DailyRecharge -> "dailyRecharge"
            ScoreShop -> "scoreShop"
            LimitShop -> "limitShop"
            ExchangeList -> "exchangeList"
            TotalPay -> "totalPay"
            PopularityReward -> "popularityReward"
            LimitedGift -> "limitedGift"
            LuckyDraw -> "luckyDraw"
            ExchangeShop -> "exchangeShop"
            FoodContest -> "foodContest"
            is CardDetail -> repeatableId(if (fromCatalog) "$CardDetailCatalogIdPrefix$image" else pageId, instance)
            is CookeryDetail -> repeatableId(pageId, instance)
            is AmplifierRoster -> repeatableId(pageId, instance)
            is WeaponGemDetail -> repeatableId(pageId, instance)
        }

    companion object {
        /** [OddsDisclosureInfo] 的 id 前缀，后面跟「类别下标/宝箱下标」。 */
        private const val OddsDisclosureInfoIdPrefix = "oddsDisclosureInfo/"

        /** [LotteryOddsInfo] 的 id 前缀，后面跟「类别下标/抽奖下标」。 */
        private const val LotteryOddsInfoIdPrefix = "lotteryOddsInfo/"

        /** [DataImageCategory] 的 id 前缀，后面跟「分类 id/分组名」（分组为空时留空）。 */
        private const val DataImageCategoryIdPrefix = "dataImageCategory/"

        /** [IcuFraud] 的 id 前缀，后面跟 QQ 号。 */
        private const val IcuFraudIdPrefix = "icuFraud/"

        /** [HonorRank] 的 id 前缀，后面跟榜单 id。 */
        private const val HonorRankIdPrefix = "honorRank/"

        /** [AnnouncementArticle] 的 id 前缀，后面跟 cv 号。 */
        private const val AnnouncementArticleIdPrefix = "announcementArticle/"

        /** [InAppBrowser] 的 id 前缀，后面跟完整地址（地址里可能带斜杠，解析时整段取回）。 */
        private const val InAppBrowserIdPrefix = "inAppBrowser/"

        /** [BilibiliOpus] 的 id 前缀，后面跟「opus id/标题」。 */
        private const val BilibiliOpusIdPrefix = "bilibiliOpus/"

        /** [BilibiliVideo] 的 id 前缀，后面跟「bvid/标题」。 */
        private const val BilibiliVideoIdPrefix = "bilibiliVideo/"

        /** [CardDetail] 的 id 前缀，后面跟形态卡图 id。 */
        private const val CardDetailIdPrefix = "cardDetail/"

        /** 从目录进入的 [CardDetail] 的 id 前缀：与普通进入区分，存档恢复后仍保留翻页能力。 */
        private const val CardDetailCatalogIdPrefix = "cardDetailC/"

        /** [DecomposeCalculator] 从目录进入的 id 前缀，后面跟形态卡图 id。 */
        private const val DecomposeCalculatorIdPrefix = "decomposeCalculator/"

        /** [DecomposeCalculator] 从卡片详情页进入的 id 前缀：与目录进入区分，恢复后右上角仍是 Tune。 */
        private const val DecomposeCalculatorDetailIdPrefix = "decomposeCalculatorD/"

        /** [CookeryDetail] 的 id 前缀，后面跟食神谱卡图 id。 */
        private const val CookeryDetailIdPrefix = "cookeryDetail/"

        /** [AmplifierRoster] 的 id 前缀，后面跟名单 key（`category/类别名` 或 `card/拐卡 id`，自身带斜杠，解析时整段取回）。 */
        private const val AmplifierRosterIdPrefix = "amplifierRoster/"

        /** [WeaponGemDetail] 的 id 前缀，后面跟武器图 id。 */
        private const val WeaponGemDetailIdPrefix = "weaponGemDetail/"

        /**
         * 可重复路由的存档标识：实例号为 0 时不带后缀，
         * 真实入栈的实例号都大于 0，拼在 `#` 后面。
         */
        private fun repeatableId(pageId: String, instance: Long): String =
            if (instance == 0L) pageId else "$pageId#$instance"

        /** 从 `pageId#instance` 里拆出实例号；没有 `#` 时按 0 处理。 */
        private fun splitInstance(rest: String): Pair<String, Long> {
            val args = rest.split('#', limit = 2)
            return args[0] to (args.getOrNull(1)?.toLongOrNull() ?: 0L)
        }

        fun fromId(id: String): Route? {
            // 带参数的页面得先把下标拆出来，不能像 data object 那样直接比字符串。
            if (id.startsWith(OddsDisclosureInfoIdPrefix)) {
                val args = id.removePrefix(OddsDisclosureInfoIdPrefix).split('/')
                val categoryIndex = args.getOrNull(0)?.toIntOrNull() ?: return null
                val boxIndex = args.getOrNull(1)?.toIntOrNull() ?: return null
                return OddsDisclosureInfo(categoryIndex, boxIndex)
            }
            if (id.startsWith(LotteryOddsInfoIdPrefix)) {
                val args = id.removePrefix(LotteryOddsInfoIdPrefix).split('/')
                val categoryIndex = args.getOrNull(0)?.toIntOrNull() ?: return null
                val drawIndex = args.getOrNull(1)?.toIntOrNull() ?: return null
                return LotteryOddsInfo(categoryIndex, drawIndex)
            }
            if (id.startsWith(DataImageCategoryIdPrefix)) {
                // 分组名本身就是单段文本，分组为空时留下空串。
                val args = id.removePrefix(DataImageCategoryIdPrefix).split('/', limit = 2)
                val categoryId = args.getOrNull(0)?.takeIf { it.isNotEmpty() } ?: return null
                val group = args.getOrNull(1)?.takeIf { it.isNotEmpty() }
                return DataImageCategory(categoryId, group)
            }
            if (id.startsWith(IcuFraudIdPrefix)) {
                val qq = id.removePrefix(IcuFraudIdPrefix)
                return qq.takeIf { it.isNotEmpty() }?.let(::IcuFraud)
            }
            if (id.startsWith(HonorRankIdPrefix)) {
                val kindId = id.removePrefix(HonorRankIdPrefix)
                return kindId.takeIf { it.isNotEmpty() }?.let(::HonorRank)
            }
            if (id.startsWith(AnnouncementArticleIdPrefix)) {
                val cvId = id.removePrefix(AnnouncementArticleIdPrefix)
                return cvId.takeIf { it.isNotEmpty() }?.let(::AnnouncementArticle)
            }
            if (id.startsWith(InAppBrowserIdPrefix)) {
                // 地址里可能带斜杠与查询串：前缀之后整段都是地址，不能再按 / 拆分。
                val url = id.removePrefix(InAppBrowserIdPrefix)
                return url.takeIf { it.isNotEmpty() }?.let(::InAppBrowser)
            }
            if (id.startsWith(BilibiliOpusIdPrefix)) {
                // 标题里万一带上斜杠，只拆第一段，剩下的整段还给标题。
                val args = id.removePrefix(BilibiliOpusIdPrefix).split('/', limit = 2)
                val opusId = args.getOrNull(0)?.takeIf { it.isNotEmpty() } ?: return null
                val title = args.getOrNull(1)?.takeIf { it.isNotEmpty() } ?: "哔哩哔哩"
                return BilibiliOpus(opusId = opusId, title = title)
            }
            if (id.startsWith(BilibiliVideoIdPrefix)) {
                // 标题里万一带上斜杠，只拆第一段，剩下的整段还给标题。
                val args = id.removePrefix(BilibiliVideoIdPrefix).split('/', limit = 2)
                val bvid = args.getOrNull(0)?.takeIf { it.isNotEmpty() } ?: return null
                val title = args.getOrNull(1)?.takeIf { it.isNotEmpty() } ?: "哔哩哔哩"
                return BilibiliVideo(bvid = bvid, title = title)
            }
            if (id.startsWith(CookeryDetailIdPrefix)) {
                val (image, instance) = splitInstance(id.removePrefix(CookeryDetailIdPrefix))
                return image.takeIf { it.isNotEmpty() }?.let { CookeryDetail(it, instance) }
            }
            if (id.startsWith(AmplifierRosterIdPrefix)) {
                // key 自身带斜杠（category/Straight、card/x11190141），前缀之后整段取回。
                val (key, instance) = splitInstance(id.removePrefix(AmplifierRosterIdPrefix))
                return key.takeIf { it.isNotEmpty() }?.let { AmplifierRoster(it, instance) }
            }
            if (id.startsWith(DecomposeCalculatorDetailIdPrefix)) {
                val image = id.removePrefix(DecomposeCalculatorDetailIdPrefix)
                return image.takeIf { it.isNotEmpty() }?.let { DecomposeCalculator(it, fromDetail = true) }
            }
            if (id.startsWith(DecomposeCalculatorIdPrefix)) {
                val image = id.removePrefix(DecomposeCalculatorIdPrefix)
                return image.takeIf { it.isNotEmpty() }?.let { DecomposeCalculator(it) }
            }
            if (id.startsWith(CardDetailCatalogIdPrefix)) {
                val (image, instance) = splitInstance(id.removePrefix(CardDetailCatalogIdPrefix))
                return image.takeIf { it.isNotEmpty() }?.let { CardDetail(it, instance, fromCatalog = true) }
            }
            if (id.startsWith(CardDetailIdPrefix)) {
                val (image, instance) = splitInstance(id.removePrefix(CardDetailIdPrefix))
                return image.takeIf { it.isNotEmpty() }?.let { CardDetail(it, instance) }
            }
            if (id.startsWith(WeaponGemDetailIdPrefix)) {
                val (image, instance) = splitInstance(id.removePrefix(WeaponGemDetailIdPrefix))
                return image.takeIf { it.isNotEmpty() }?.let { WeaponGemDetail(it, instance) }
            }
            return when (id) {
                "main" -> Main
                "meishiWechat" -> MeishiWechat
                "notificationInbox" -> NotificationInbox
                "about" -> About
                "themeSettings" -> ThemeSettings
                "announcement" -> Announcement
                "announcementArchive" -> AnnouncementArchive
                "biliLogin" -> BiliLogin
                "permission" -> Permission
                "coContributorTeam" -> CoContributorTeam
                "thanksGame" -> ThanksGame
                "thanksApp" -> ThanksApp
                "openSourceLicenses" -> OpenSourceLicenses
                "todayLucky" -> TodayLucky
                "dressUp" -> DressUp
                "wardrobe" -> Wardrobe
                "resourceCalculator" -> ResourceCalculator
                "cardOddsCalculator" -> CardOddsCalculator
                "decomposeCalculatorIndex" -> DecomposeCalculatorIndex
                "oddsDisclosure" -> OddsDisclosure
                "luckyEggRewards" -> LuckyEggRewards
                "luckyEggAwards" -> LuckyEggAwards
                "dataPackUpdate" -> DataPackUpdate
                "appUpdate" -> AppUpdate
                "clothingCollection" -> ClothingCollection
                "wingCollection" -> WingCollection
                "badgeCollection" -> BadgeCollection
                "necklaceRingCollection" -> NecklaceRingCollection
                "wedding" -> Wedding
                "vip" -> Vip
                "cookeryIndex" -> CookeryIndex
                "weaponGemIndex" -> WeaponGemIndex
                "fraudList" -> FraudList
                "dataStation" -> DataStation
                "weeklyRecharge" -> WeeklyRecharge
                "singleRecharge" -> SingleRecharge
                "dailyRecharge" -> DailyRecharge
                "scoreShop" -> ScoreShop
                "limitShop" -> LimitShop
                "exchangeList" -> ExchangeList
                "totalPay" -> TotalPay
                "popularityReward" -> PopularityReward
                "limitedGift" -> LimitedGift
                "luckyDraw" -> LuckyDraw
                "exchangeShop" -> ExchangeShop
                "foodContest" -> FoodContest
                else -> null
            }
        }
    }
}
