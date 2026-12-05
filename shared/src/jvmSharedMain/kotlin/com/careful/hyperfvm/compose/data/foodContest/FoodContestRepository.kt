package com.careful.hyperfvm.compose.data.foodContest

import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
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

    /** 版块名要去掉的周号后缀。 */
    private val WeekSuffix = Regex("第\\d+周")

    /** 上一次读取的结果：进程重建后二级页自己再读一份，有缓存就直接用。 */
    @Volatile
    private var cache: FoodContestState? = null

    /** [cache] 对应的来源标记（见 [GameConfigSource]）：换包后自动重读。 */
    @Volatile
    private var cacheStamp: String? = null

    fun cached(): FoodContestState? = cache

    /**
     * 读并解析美食大赛配置，结果同时写进 [cache]。
     *
     * 读不到文件（没网、包里没这条）不缓存：下次进页还能重试；
     * 解析失败按来源标记缓存，换包后才会重读。
     */
    suspend fun load(env: AppEnv): FoodContestState = withContext(Dispatchers.IO) {
        val source = GameConfigSource.read(env, FileName)
            ?: return@withContext FoodContestState.Failed("没有找到 food_contest.xml，请检查网络后重试")
        // 任务配置是另一个文件：读不到时奖励照常展示，只是任务子页空着。
        val taskSource = GameConfigSource.read(env, TaskFileName)
        val stamp = source.stamp + "|" + (taskSource?.stamp ?: "no-tasks")
        cache?.let { if (cacheStamp == stamp) return@withContext it }
        val config = parse(source.body, taskSource?.body)
        val state = if (config == null) {
            FoodContestState.Failed("food_contest.xml 内容格式不对，请稍后重试")
        } else {
            FoodContestState.Ready(config)
        }
        cache = state
        cacheStamp = stamp
        state
    }

    /** 解析整份配置；两块奖励都缺失或等级编号对不上时返回 null。 */
    internal fun parse(body: String, taskBody: String? = null): FoodContestConfig? {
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
        val tasks = taskBody?.let { parseTasks(it) }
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
