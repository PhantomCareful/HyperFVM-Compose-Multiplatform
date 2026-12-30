package com.careful.hyperfvm.compose.data.vip

import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageRepository
import com.careful.hyperfvm.compose.data.configPackage.ConfigPackageState
import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.dashboard.XmlDom
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.IndexParse
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.w3c.dom.Element

/**
 * VIP 等级的数据源：官方配置包 `config.data` 里的 `activity_award.xml`。
 *
 * 只读其中的 `<vip_award>` 块：一条 `<vip_level level growValue day_libao_id vip_libao_id content>`
 * 是一个 VIP 等级。当前配置有 16 级、之后还会继续加，页面不写死级数，
 * 有多少级就生成多少个 Tab。
 *
 * content 是整段 HTML 片段：`<br>` 分行、行首带「N.」序号，礼包内容再包一层
 * `<font>`；这里把它拆成逐条福利，并剔除页面上单独展示的「每日签到…成长值」
 * 与「可获得 VIPX 级大礼包」两句（见 [VipLevel.benefits]）。
 * 福利里的加成（「属性名+数值%」）再拆成单条 [VipBenefit.Stat]：配置里有的
 * 一行挤着几条、有的用逗号分隔、有的各占一行，页面要一条一行地展示。
 *
 * 解析结果按来源标记落盘（[VipCache]）：包没换时下次启动读盘命中，
 * 不再重新解析；换包后的第一次真解析登记到 [DataIndexBuilding]，
 * 与道具表、合集共用仪表盘顶部的「正在构建数据索引」卡。
 * 启动预热与主界面刷新都会调 [warmUp]。
 */
object VipRepository {

    /** 配置文件名（config.data 包内条目名）。 */
    private const val FileName = "activity_award.xml"

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "vip"

    /** content 里的换行标签：`<br>` / `<br/>` / `<br />` 都见过。 */
    private val BreakRegex = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)

    /** content 里剩下的 HTML 标签（礼包括号那层 `<font>`）。 */
    private val HtmlTagRegex = Regex("</?[a-zA-Z][^<>]*>")

    /** 连续空白压成一个空格：XML 会把属性值里的换行折成空格。 */
    private val WhitespaceRegex = Regex("\\s+")

    /** 行首序号：`1.` / `2、`。 */
    private val LeadingNumberRegex = Regex("^\\d+[.、]\\s*")

    /**
     * 「每日签到可获取 XX 成长值」：VIP4 的写法是「VIP工资120礼券 每日签到300成长值」，
     * 所以不能只认「可获取」三个字。
     */
    private val DailyGrowthRegex = Regex("每日签到[^0-9]*?(\\d+)\\s*成长值")

    /** 「可获得 VIPX 级大礼包」：福利列表里剔除，礼包内容在等级礼包卡上单独展示。 */
    private val GiftLineRegex = Regex("^可获得VIP\\d+级大礼包")

    /**
     * content 里的一条加成：「属性名+数值%」，数值后可再跟「(共300%)」这种补充。
     * 属性名只由汉字 / 英文字母构成，不会把前面的数字或标点卷进来。
     */
    private val StatRegex = Regex(
        "([\u4E00-\u9FA5A-Za-z·]+)\\+([0-9]+(?:\\.[0-9]+)?%)(\\(共[0-9]+(?:\\.[0-9]+)?%\\))?",
    )

    /** 同一行内两条加成之间的分隔符：空格与全角 / 半角逗号。 */
    private val StatSeparatorRegex = Regex("[\\s，,、]+")

    /** 上一次读取的结果：页面与预热共用一份，来源变了重新读。 */
    @Volatile
    private var cache: VipState? = null

    /** [cache] 对应的来源标记（见 [GameConfigSource]）：换包后自动重读。 */
    @Volatile
    private var cacheStamp: String? = null

    /** 预热与进页面并发要同一份配置时只解一次。 */
    private val mutex = Mutex()

    fun cached(): VipState? = cache

    /**
     * 读并解析 VIP 配置，结果同时写进 [cache]。
     *
     * 包不可用、读取失败或格式对不上都归到 [VipState.Missing]：
     * 界面只区分「有配置」与「暂无配置」，失败时给重试入口。
     */
    suspend fun load(env: AppEnv): VipState = withContext(Dispatchers.IO) {
        val packageState = ConfigPackageRepository.load(env)
        if (packageState !is ConfigPackageState.Ready) {
            return@withContext VipState.Missing.also {
                cache = it
                cacheStamp = null
            }
        }
        GameConfigSource.stamp(packageState, FileName)?.let { stamp ->
            cache?.let { if (cacheStamp == stamp) return@withContext it }
        }
        resolve(env, packageState)
    }

    /**
     * 启动预热：按已就绪的包把配置解析好，进页面直接读内存。
     *
     * 数据包就绪后的后台准备与主界面刷新都会带上这一步；只读手里的包，不联网。
     * 读盘命中（来源没换、磁盘缓存还能用）不算重建，不登记任务、不弹进度卡。
     */
    suspend fun warmUp(env: AppEnv, packageState: ConfigPackageState.Ready) {
        withContext(Dispatchers.IO) {
            GameConfigSource.stamp(packageState, FileName)?.let { stamp ->
                cache?.let { if (cacheStamp == stamp) return@withContext }
            }
            resolve(env, packageState)
        }
    }

    /**
     * 用一份已就绪的包解析：内存 / 读盘命中直接返回，真解析才登记重建任务。
     *
     * 磁盘缓存按来源标记校验（[VipCache]）；只有解析成功才落盘，
     * 失败（格式对不上）按来源标记缓存到内存，换包后才会重读。
     */
    private suspend fun resolve(env: AppEnv, packageState: ConfigPackageState.Ready): VipState =
        mutex.withLock {
            val stamp = GameConfigSource.stamp(packageState, FileName)
                ?: return@withLock VipState.Missing.also {
                    cache = it
                    cacheStamp = null
                }
            cache?.let { if (cacheStamp == stamp) return@withLock it }
            VipCache.read(env, stamp)?.let { config ->
                return@withLock VipState.Ready(config).also {
                    cache = it
                    cacheStamp = stamp
                }
            }
            val body = GameConfigSource.read(packageState, FileName)?.body
                ?: return@withLock VipState.Missing
            val build = DataIndexBuilding.start(IndexBuildTaskKey, DataIndexBuilding.weightOf(body.length))
            val state = try {
                IndexParse.run { parse(body) }?.let { config ->
                    VipCache.write(env, stamp, config)
                    VipState.Ready(config)
                } ?: VipState.Missing
            } finally {
                build.finish()
            }
            cache = state
            cacheStamp = stamp
            state
        }

    /**
     * 解析整份配置里 `<vip_award>` 的等级；一个可用等级都没有时返回 null，
     * 由调用方按「暂无配置」处理。
     *
     * 等级按 `level` 升序排：配置的顺序不一定可靠，页面 Tab 要按级数从小到大
     * 排，未来追加新等级也不用改代码。缺 level / growValue / 两个礼包 id 的条目跳过。
     */
    internal fun parse(body: String): VipConfig? {
        val document = XmlDom.parse(body.removePrefix("\uFEFF")) ?: return null
        val levels = XmlDom.elements(document, "vip_level")
            .mapNotNull(::levelOf)
            .sortedBy { it.level }
        if (levels.isEmpty()) return null
        return VipConfig(levels)
    }

    /** 解析一个等级：五个字段缺一个都跳过，由页面按「暂无配置」处理。 */
    private fun levelOf(element: Element): VipLevel? {
        val level = XmlDom.attr(element, "level")?.trim()?.toIntOrNull()?.takeIf { it > 0 }
            ?: return null
        // growValue 写成「500.0」：截成整数，页面只展示数值。
        val requiredGrowth = XmlDom.attr(element, "growValue")?.trim()?.toDoubleOrNull()?.toLong()
            ?: return null
        val salaryItemId = XmlDom.itemIdOf(XmlDom.attr(element, "day_libao_id")) ?: return null
        val giftItemId = XmlDom.itemIdOf(XmlDom.attr(element, "vip_libao_id")) ?: return null
        val lines = benefitLinesOf(XmlDom.attr(element, "content").orEmpty())
        return VipLevel(
            level = level,
            requiredGrowth = requiredGrowth,
            dailyGrowth = lines.firstNotNullOfOrNull(::dailyGrowthOf),
            salaryItemId = salaryItemId,
            giftItemId = giftItemId,
            // 「每日签到…成长值」整行剔除：其中带的工资文案与每日工资卡重复。
            benefits = lines
                .filterNot { line ->
                    DailyGrowthRegex.containsMatchIn(line) || GiftLineRegex.containsMatchIn(line)
                }
                .flatMap(::benefitsOf),
        )
    }

    /** 把 content 拆成逐条福利：`<br>` 分行、去标签、压空白、去行首序号。 */
    private fun benefitLinesOf(content: String): List<String> =
        content.split(BreakRegex)
            .map { line ->
                line.replace(HtmlTagRegex, "")
                    .replace(WhitespaceRegex, " ")
                    .trim()
                    .replace(LeadingNumberRegex, "")
                    .trim()
            }
            .filter { it.isNotEmpty() }

    /** 从一条福利里取每日成长值；不是「每日签到…成长值」的行返回 null。 */
    private fun dailyGrowthOf(line: String): Int? =
        DailyGrowthRegex.find(line)?.groupValues?.getOrNull(1)?.toIntOrNull()

    /**
     * 把一行福利拆成单条：行内的每条「属性名+数值」各自成条，其余文字照旧是一条说明。
     *
     * 两条加成之间只隔空格 / 逗号时不算内容；若中间还夹着别的文字（现有配置没有，
     * 但格式随时会变），那几字作为普通说明插在两个加成之间，顺序不变。
     */
    private fun benefitsOf(line: String): List<VipBenefit> {
        val matches = StatRegex.findAll(line).toList()
        if (matches.isEmpty()) return listOf(VipBenefit.Text(line))
        val entries = mutableListOf<VipBenefit>()
        var cursor = 0
        matches.forEach { match ->
            line.substring(cursor, match.range.first).toGapText()?.let { entries += it }
            entries += VipBenefit.Stat(
                label = match.groupValues[1],
                value = "+" + match.groupValues[2] + match.groupValues[3],
            )
            cursor = match.range.last + 1
        }
        line.substring(cursor).toGapText()?.let { entries += it }
        return entries
    }

    /** 两条加成之间的文本：只有分隔符时返回 null，否则去掉首尾分隔符后作为普通说明。 */
    private fun String.toGapText(): VipBenefit.Text? {
        if (StatSeparatorRegex.replace(this, "").isEmpty()) return null
        val text = trim { it.isWhitespace() || it in "，,、" }
        return text.takeIf { it.isNotEmpty() }?.let { VipBenefit.Text(it) }
    }
}
