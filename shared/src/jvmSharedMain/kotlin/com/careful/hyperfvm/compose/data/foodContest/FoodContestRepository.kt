package com.careful.hyperfvm.compose.data.foodContest

import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageState
import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.IndexParse
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.w3c.dom.Document
import org.w3c.dom.Element

/**
 * 美食大赛的数据源：`food_contest.xml` 里的大厨奖 / 食神奖 / 激活价格 / 晋级表，
 * `newtask.xml` 里的进阶任务与每周任务。
 *
 * 配置只读官方包 `config.data`；包不可用（首次启动没网、包还没下好）时返回
 * [FoodContestState.Failed]，界面给错误与重试入口。任务文件单独解析，读不到时
 * 奖励子页照常可用，只是任务子页空着。
 *
 * 启动预热与主界面刷新都会调 [warmUp]：包就绪后先在后台解析好，二级页直接读内存；
 * 解析结果按来源标记落盘（[FoodContestCache]），后续启动读盘命中，不再反复解析。
 * 只有包更新后的第一次解析登记到 [DataIndexBuilding]，与道具表、合集共用
 * 仪表盘顶部那张「正在构建数据索引」卡。
 *
 * 解析口径：
 * - `<cooker>` 与 `<cookerGod>` 各是一组 `<level id exp><item …/></level>`，每级一件奖励；
 *   两块的档位数可能不一致，按较多的那块编号，缺的一侧留空；
 * - `<cookerGodPrice price>` 是激活食神奖的点券数；
 * - `<buyExp>` 的每一项是「从 curLevel 升到 targetLevel 的花费」，按 curLevel 归到
 *   对应等级；最高一级没有下一级，取不到价格；
 * - itemid 统一成数据包与图床用的 `x` + 十六进制；
 * - `newtask.xml` 的 `<FoodContest>` 下：level 6 的 `<classify>` 是一个任务版块
 *   （击杀小怪 / 战斗挑战等），按 `startTime` 分周；level 7 是进阶任务，合并成一组。
 */
object FoodContestRepository {

    /** 奖励配置文件名（config.data 包内条目名）。 */
    private const val FileName = "food_contest.xml"

    /** 任务配置文件名。 */
    private const val TaskFileName = "newtask.xml"

    /** 读不到配置时的兜底文案（正常异常里自带更具体的信息）。 */
    private const val NoConfigMessage = "没有找到 food_contest.xml，请检查网络后重试"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "foodContest"

    /** 版块名要去掉的周号后缀。 */
    private val WeekSuffix = Regex("第\\d+周")

    /** 上一次读取的结果：进程重建后二级页自己再读一份，有缓存就直接用。 */
    @Volatile
    private var cache: FoodContestState? = null

    /** [cache] 对应的来源标记（见 [GameConfigSource]）：换包后自动重读。 */
    @Volatile
    private var cacheStamp: String? = null

    /** 预热与进页面并发要同一份配置时只解一次。 */
    private val mutex = Mutex()

    fun cached(): FoodContestState? = cache

    /**
     * 读并解析美食大赛配置，结果同时写进 [cache]。
     *
     * 先只算来源标记：包没换时直接返回上次的解析结果，不读两份 XML 正文。
     * 读不到文件（没网、包里没这条）不缓存：下次进页还能重试；
     * 解析失败按来源标记缓存，换包后才会重读。
     */
    suspend fun load(env: AppEnv): FoodContestState = withContext(Dispatchers.IO) {
        val packageState = ConfigPackageRepository.load(env)
        if (packageState !is ConfigPackageState.Ready) {
            return@withContext FoodContestState.Failed(NoConfigMessage)
        }
        // 快路径：来源标记只是两次 zip 条目名查找，命中就不必解压正文。
        packageStampOf(packageState)?.let { stamp ->
            cache?.let { if (cacheStamp == stamp) return@withContext it }
        }
        resolve(env, packageState)
    }

    /**
     * 启动预热：按已就绪的包把配置解析好，进页面直接读内存。
     *
     * 数据包就绪后的后台准备与主界面刷新都会带上这一步；换包后也靠这里重建，
     * 二级页不先转一圈「正在获取美食大赛配置」。只读手里的包，不联网。
     * 读盘命中（来源没换、磁盘缓存还能用）不算重建，不登记任务、不弹进度卡；
     * 只有换包后的第一次真解析才登记到 [DataIndexBuilding]。
     */
    suspend fun warmUp(env: AppEnv, packageState: ConfigPackageState.Ready) {
        withContext(Dispatchers.IO) {
            // 快路径：包没换时只查两次条目名，不读正文；主界面每次刷新都会走到这里。
            packageStampOf(packageState)?.let { stamp ->
                cache?.let { if (cacheStamp == stamp) return@withContext }
            }
            resolve(env, packageState)
        }
    }

    /**
     * 用一份已就绪的包解析：内存 / 读盘命中直接返回，真解析才登记重建任务。
     *
     * 磁盘缓存按来源标记校验（[FoodContestCache]）：来源没换就是一次读盘，
     * 启动时不会因为「每次都重新解析」而反复弹「正在构建数据索引」卡。
     * 被取消（换包 / 退出）也要注销，否则进度卡会一直挂在仪表盘上。
     */
    private suspend fun resolve(env: AppEnv, packageState: ConfigPackageState.Ready): FoodContestState =
        mutex.withLock {
            val stamp = packageStampOf(packageState)
                ?: return@withLock FoodContestState.Failed(NoConfigMessage)
            cache?.let { if (cacheStamp == stamp) return@withLock it }
            // 来源没换：上次解析的结果直接读回，跳过两份 XML 的解析。
            FoodContestCache.read(env, stamp)?.let { config ->
                val ready = FoodContestState.Ready(config)
                cache = ready
                cacheStamp = stamp
                return@withLock ready
            }
            val award = GameConfigSource.read(packageState, FileName)
                ?: return@withLock FoodContestState.Failed(NoConfigMessage)
            // 任务配置是另一个文件：读不到时奖励照常展示，只是任务子页空着。
            val task = GameConfigSource.read(packageState, TaskFileName)
            val build = DataIndexBuilding.start(
                IndexBuildTaskKey,
                DataIndexBuilding.weightOf(award.body.length + (task?.body?.length ?: 0)),
            )
            val config = try {
                IndexParse.run { parse(award.body, task?.body) { build.progress(it) } }
            } finally {
                build.finish()
            }
            val state = if (config == null) {
                FoodContestState.Failed("food_contest.xml 内容格式不对，请稍后重试")
            } else {
                FoodContestCache.write(env, stamp, config)
                FoodContestState.Ready(config)
            }
            cache = state
            cacheStamp = stamp
            state
        }

    /** 组合来源标记（奖励 + 任务两份配置的包时间）。 */
    private fun stampOf(awardStamp: String, taskStamp: String?): String =
        awardStamp + "|" + (taskStamp ?: "no-tasks")

    /** 用已就绪的包只算来源标记，不读正文；包里缺文件时返回 null。 */
    private fun packageStampOf(packageState: ConfigPackageState.Ready): String? {
        val award = GameConfigSource.stamp(packageState, FileName) ?: return null
        return stampOf(award, GameConfigSource.stamp(packageState, TaskFileName))
    }

    /** 解析整份配置；两块奖励都缺失或等级编号对不上时返回 null。 */
    internal fun parse(
        body: String,
        taskBody: String? = null,
        onProgress: (Float) -> Unit = {},
    ): FoodContestConfig? {
        onProgress(0.1f)
        val document = XmlDom.parse(body) ?: return null
        val cookerAwards = parseAwards(document, "cooker")
        val cookerGodAwards = parseAwards(document, "cookerGod")
        if (cookerAwards.isEmpty() && cookerGodAwards.isEmpty()) return null
        val prices = parseUpgradePrices(document)
        val levelCount = maxOf(
            cookerAwards.keys.maxOrNull() ?: 0,
            cookerGodAwards.keys.maxOrNull() ?: 0,
        )
        if (levelCount <= 0) return null
        val levels = (1..levelCount).map { level ->
            FoodContestLevel(
                level = level,
                cookerAward = cookerAwards[level],
                cookerGodAward = cookerGodAwards[level],
                upgradePrice = prices[level],
            )
        }
        val activePrice = XmlDom.elements(document, "cookerGodPrice").firstOrNull()
            ?.let { XmlDom.attr(it, "price")?.trim()?.toIntOrNull() }
        onProgress(0.4f)
        val tasks = taskBody?.let { parseTasks(it) }
        onProgress(0.9f)
        return FoodContestConfig(
            activePrice = activePrice,
            upgradeTotalPrice = prices.values.sum(),
            levels = levels,
            weeks = tasks?.weeks.orEmpty(),
            advancedTasks = tasks?.advancedTasks.orEmpty(),
        )
    }

    /** 任务配置的解析结果：每周的任务与合并后的进阶任务。 */
    private data class FoodContestTasks(
        val weeks: List<FoodContestWeek>,
        val advancedTasks: List<FoodContestTask>,
    )

    /**
     * 解析 `newtask.xml` 的 `<FoodContest>`：level 6 是每周的环任务（一个
     * `<classify>` 一个版块），level 7 是进阶任务。任务文件格式不对时返回 null，
     * 调用方按「没有任务数据」处理。
     */
    private fun parseTasks(body: String): FoodContestTasks? {
        val document = XmlDom.parse(body) ?: return null
        val contest = XmlDom.elements(document, "FoodContest").firstOrNull() ?: return null
        var weeks: List<FoodContestWeek> = emptyList()
        var advanced: List<FoodContestTask> = emptyList()
        contest.childElements("tasklevel").forEach { level ->
            val classifies = level.childElements("classify")
            when (XmlDom.attr(level, "level")?.trim()?.toIntOrNull()) {
                6 -> weeks = parseWeeks(classifies)
                7 -> advanced = classifies.flatMap { collectTasks(it) }
            }
        }
        return FoodContestTasks(weeks, advanced)
    }

    /**
     * 每周任务：`<classify>` 按 `startTime` 分组，组内保持配置顺序（小怪 / BOSS /
     * 战斗 / 趣味 / 挑战任务的先后就是配置里写的顺序）；没有任务的版块直接跳过。
     */
    private fun parseWeeks(classifies: List<Element>): List<FoodContestWeek> {
        val byStart = LinkedHashMap<Long, MutableList<FoodContestSection>>()
        classifies.forEach { classify ->
            val tasks = collectTasks(classify)
            if (tasks.isEmpty()) return@forEach
            val start = XmlDom.attr(classify, "startTime")?.trim()?.toLongOrNull() ?: 0L
            byStart.getOrPut(start) { mutableListOf() } += FoodContestSection(
                name = sectionNameOf(tasks),
                tasks = tasks,
            )
        }
        return byStart.entries
            .sortedBy { it.key }
            .mapIndexed { index, entry -> FoodContestWeek(index + 1, entry.value) }
    }

    /**
     * 版块名：任务标题去掉「第 N 周」后缀。
     *
     * 个别任务标题会写错周号（如第 4 周的趣味挑战写成「第 3 周」），去掉后缀后
     * 各周版块名仍然一致；一个标题里找不到周号时退回原标题。
     */
    private fun sectionNameOf(tasks: List<FoodContestTask>): String {
        val title = tasks.firstOrNull()?.title?.trim().orEmpty()
        return title.replace(WeekSuffix, "").trim().ifEmpty { title.ifEmpty { "任务" } }
    }

    /** 一个版块里的全部任务，顺序与配置一致。 */
    private fun collectTasks(classify: Element): List<FoodContestTask> =
        classify.childElements("task").map { task ->
            FoodContestTask(
                id = XmlDom.attr(task, "id").orEmpty(),
                title = XmlDom.attr(task, "title").orEmpty(),
                story = XmlDom.attr(task, "taskstory").orEmpty(),
            )
        }.filter { it.story.isNotEmpty() || it.title.isNotEmpty() }

    /** 一块奖励表：level id → 该级的第一件奖励道具。 */
    private fun parseAwards(document: Document, tag: String): Map<Int, RechargeItem> {
        val container = XmlDom.elements(document, tag).firstOrNull() ?: return emptyMap()
        return container.childElements("level").mapNotNull { level ->
            val index = XmlDom.attr(level, "id")?.trim()?.toIntOrNull() ?: return@mapNotNull null
            val item = level.childElements("item").firstOrNull() ?: return@mapNotNull null
            val itemId = itemIdOf(XmlDom.attr(item, "itemid")) ?: return@mapNotNull null
            index to RechargeItem(
                itemId = itemId,
                level = XmlDom.attr(item, "level")?.trim()?.toIntOrNull() ?: 0,
                num = XmlDom.attr(item, "num")?.trim()?.toIntOrNull() ?: 1,
                bound = XmlDom.attr(item, "isBind")?.trim() == "1",
            )
        }.toMap()
    }

    /** 晋级表：curLevel → 升到下一级的花费。 */
    private fun parseUpgradePrices(document: Document): Map<Int, Int> {
        val container = XmlDom.elements(document, "buyExp").firstOrNull() ?: return emptyMap()
        return container.childElements("item").mapNotNull { item ->
            val level = XmlDom.attr(item, "curLevel")?.trim()?.toIntOrNull() ?: return@mapNotNull null
            val price = XmlDom.attr(item, "price")?.trim()?.toIntOrNull() ?: return@mapNotNull null
            level to price
        }.toMap()
    }

    /** 配置里的 itemid（`0x14d04710`）统一成数据包与图床用的 `x14d04710`。 */
    private fun itemIdOf(raw: String?): String? {
        val id = raw?.trim()?.lowercase() ?: return null
        if (id.isEmpty()) return null
        if (id.startsWith('x')) return id
        val hex = id.removePrefix("0x")
        return if (hex.isEmpty()) null else "x$hex"
    }

    /** 按标签名取直接子元素，顺序与配置一致。 */
    private fun Element.childElements(tag: String): List<Element> {
        val nodes = childNodes
        return (0 until nodes.length).mapNotNull { nodes.item(it) as? Element }.filter { it.tagName == tag }
    }
}
