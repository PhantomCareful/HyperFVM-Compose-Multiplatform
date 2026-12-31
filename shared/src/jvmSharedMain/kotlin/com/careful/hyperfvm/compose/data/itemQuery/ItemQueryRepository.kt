package com.careful.hyperfvm.compose.data.itemQuery

import com.careful.hyperfvm.compose.data.configPackage.GameConfigSource
import com.careful.hyperfvm.compose.data.index.DataIndexBuilding
import com.careful.hyperfvm.compose.data.index.IndexParse
import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield

/**
 * 道具查询的数据源：解析 card_desc.xml（游戏全量道具表）。
 *
 * 配置只读官方包 `config.data`（见 [GameConfigSource]）：这张表一周只维护一两次，
 * 包就能拿到最新版，不必随 App 数据包重发。
 *
 * 整表约 5 MB、一万五千余条，正则全表解析在桌面 JVM 上不到 100 ms，
 * 解析结果在进程内保留一份，之后的检索都是内存里的子串匹配。
 *
 * 解析结果还会由 [ItemQueryCache] 落一份到磁盘：来源没换时下次启动直接读回，
 * 不扫整份 XML；配置包更新后靠来源标记自动失效，下一次加载重建。
 * 按 id 的整表索引（[index]）也缓存在进程内：一万五千条记录只建一次，
 * 各页面共用同一份，不各自 associateBy 一遍。
 * 需要强制重建时调 [invalidate] 同时作废内存与磁盘缓存。
 *
 * 检索口径：只匹配道具名称（忽略大小写），结果保持源文件顺序；
 * 名称不含关键词的条目不返回。
 *
 * 礼包（描述首行提到「获得 / 开出」并以冒号结尾，如「打开有几率获得以下道具之一：」
 * 「随机开出以下物品之一:」）在解析时拆成 [ItemBag]，子项按名字反查道具表拿到图片 id，
 * 界面就能按「图标 + 名字 + 数量」逐行展示；行首的「0星」或括号里「（12星，30天，绑定）」
 * 这类星级标记只在反查道具时剥掉，展示名保留原文，另存进 [BagEntry.starLevel] 给礼包小卡叠星级角标；
 * 道具规范名本身就带「N星」前缀的功能道具（如「9星卡片随机大宝箱」「10星卡包<火山岛>」）不算标注，
 * 不会叠星级角标。
 * 子项默认一行一个，少数礼包把整串子项写在同一行、用顿号隔开（如「雅典娜守护宝藏A」），
 * 早先 VIP1~12 的升级礼包就是这种一行顿号的写法。
 *
 * 还有一类礼包根本不写「获得 / 开出」的说明，描述里直接就是内容清单（如「壮壮牛技能书箱」
 * 的四行「壮壮牛-初级技能书X1」），靠「连续多行都像道具」识别，见 [parseFixedBag]；
 * 清单只有一件道具（VIP12 的「威望币(10000)x1」）也照拆。
 *
 * card_desc 的描述偶尔和实际发放对不上（「礼券550」实为「礼券(500D)」+「礼券(50D)」），
 * 这时用发放端的 `market_goods.xml` 做定点修正，见 [MarketGoods] 与 [repairBag]。
 *
 * 礼包清单里写错道具名字（「9周年幸运扇」实为「9周年幸运草扇」、「青涩柿子」实为「青涩柿柿」）
 * 时按名字反查不到图标，这时查 Gitee 仓库维护的 `card_desc_fix` 纠正表兜底（见 [CardDescFix]），
 * 展示名也一并换成表里的正确名字；纠正表内容变了，解析缓存靠来源标记自动作废重建。
 *
 * 整表解析只在一处发生，预热与首次查询共用一把锁：整次解析跑在低优先级的单线程调度器上
 * （见 [IndexParse]），不跟界面抢 CPU；启动预热还会先延迟 2 s，避开首帧。
 */
object ItemQueryRepository {

    private const val CardDescFileName = "card_desc.xml"

    /** 发放端的礼包内容表：card_desc 描述认不出的子项靠它修正。 */
    private const val MarketGoodsFileName = "market_goods.xml"

    /** 一条 `<item ... />`，与 [com.careful.hyperfvm.compose.data.catalog.CatalogRepository] 的解析口径一致。 */
    private val ItemTagRegex = Regex("<item\\s[^>]*/>")
    private val AttrRegex = Regex("([\\w-]+)=\"([^\"]*)\"")
    private val LineBreakRegex = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)

    /** 除换行外的其余 HTML 标签（如 `<font color=...>`），只保留里面的文字。 */
    private val HtmlTagRegex = Regex("</?[a-zA-Z][^<>]*>")

    /** XML 实体：命名实体（`&amp;`）与数字引用（`&#10;` / `&#x0a;`）。 */
    private val EntityRegex = Regex("&(#x?[0-9a-fA-F]+|[a-zA-Z][a-zA-Z0-9]*);")

    private val NamedEntities = mapOf(
        "lt" to "<",
        "gt" to ">",
        "amp" to "&",
        "quot" to "\"",
        "apos" to "'",
        "nbsp" to " ",
    )

    /** 实体最多解三层：源数据里既有 `&lt;br&gt;`，个别条目还多叠一层 `&amp;lt;br&amp;gt;`。 */
    private const val MaxDecodeLayers = 3

    /**
     * 礼包首行的关键字：说明「获得 / 开出」什么、并以冒号结尾，如
     * 「打开可随机获得以下道具之一：」「随机开出以下物品之一:」「可以获得图鉴专属徽章:」。
     */
    private val BagHeaderKeywords = listOf("获得", "开出")

    /** 首行长度上限：真实数据里最长的是「打开有几率获得雅典娜守护合成材料能量宝石或以下任意道具：」。 */
    private const val BagHeaderMaxLength = 40

    /**
     * 礼包行首的星级标记，如「0星四叶草」「2星四叶草」里的「0星」「2星」；
     * 星级不止 0 星，任意数字都可能出现。它只是礼包内的星级、不是道具名的一部分，
     * 反查道具时剥掉，展示时仍保留原文（道具规范名本身就以「N星」开头的如
     * 「9星卡片随机大宝箱」除外，见 [bagStarLevel]）。
     */
    private val StarPrefixRegex = Regex("^\\d+星")

    /**
     * 名字括号里标注的星级，如「章鱼烧（12星，30天，绑定）」「三线酒架(4星)」；
     * 反查道具时随末尾括号一起剥掉，展示名保留原文，星级由 [bagStarLevel] 另存。
     */
    private val BracketStarRegex = Regex("[（(]\\s*(\\d+)\\s*星")

    /** 末尾半截的左括号：数据里有「8周年蛋糕（30天，不绑」这种漏写右括号的写法。 */
    private val UnclosedQualifierRegex = Regex("[（(][^（）()]*$")

    /**
     * 礼包行尾的数量：`x1` / `X1` / `×1`，后面允许再跟 `（30天，绑定）` / `【男】` 这类后缀。
     *
     * 源数据的乘号并不统一：大写 `X` 甚至比小写 `x` 还多（一万六千余行），
     * 另有 120 行用乘号 `×`（如「随机九星卡牌包×1」），都得认；
     * 星号 `*` 不收——那 218 行全是「攻击范围扩大到5*7」这类数值描述，不是数量。
     */
    private val BagQuantityRegex = Regex(
        "^(.*?)[xX×](\\d+)\\s*(?:[（(][^（）()]*[）)]|[【\\[][^【】\\[\\]]*[】\\]])*$",
    )

    /** 货币行：`10点券` / `50礼券`，没有 `xN` 写法。 */
    private val BagCurrencyRegex = Regex("^\\d+(点券|礼券|金币)$")

    /** 候选之间的顿号：少数礼包不换行，把整串候选写在同一行（如「雅典娜守护宝藏A」）。 */
    private const val BagItemSeparator = '、'

    /** 括号与方括号：只有在这一层外面的顿号才是候选分隔符，`（11星，30天，绑定）` 里的不算。 */
    private const val BagOpenBrackets = "（(【["
    private const val BagCloseBrackets = "）)】]"

    /**
     * 句子标点：固定内容礼包没有首行说明，只能靠「每行都像道具」来认，
     * 名字里带这些标点的多是说明句（如「拥有该卡牌夹的人可消灭鼠军:6星三线酒架(30天)」）。
     */
    private const val BagProsePunctuation = ":：，。；"

    /** 道具名末尾的限定后缀，如 `(30天)`、`（35格）`、`(永久)`。 */
    private val TrailingQualifierRegex = Regex("[（(][^（）()]*[）)]\\s*$")

    /** 道具名末尾的方括号备注，如 `【男】`、`【2013端午纪念卡】`。 */
    private val TrailingBracketRegex = Regex("[【\\[][^【】\\[\\]]*[】\\]]\\s*$")

    /**
     * 体力属性的纯数值部分：源数据的 `hp` 本身就是一整句「体力+30」
     * （个别条目写成「体力 +15」，加号前有空格），只取加号后的数字，
     * 否则界面再拼一遍标签会变成「体力 体力+30」。
     */
    private val HpValueRegex = Regex("""\+\s*(\d+)""")

    /** 一次解析里最多剥几层装饰：星级 + 末尾括号 + 方括号 + 半截括号 + 冒号，剥完还查不到就是没这个道具。 */
    private const val MaxResolveSteps = 6

    /** 初始容量按实际条数给，避免整表解析时反复扩容。 */
    private const val EstimateCount = 16_000

    private val mutex = Mutex()

    @Volatile
    private var entries: List<ItemEntry>? = null

    /** [entries] 对应的来源标记：配置包换了就置空重读。 */
    @Volatile
    private var loadedStamp: String? = null

    /** 整表的 id → 条目索引：与 [entries] 一起缓存，各页面不各自重建。 */
    @Volatile
    private var index: Map<String, ItemEntry>? = null

    /** [index] 对应的来源标记：换包重解析后自动重建。 */
    @Volatile
    private var indexStamp: String? = null

    /**
     * 缓存代次：需要强制重建（[clear]）时 +1。
     *
     * 预热解析可能正好跨过清理，解析结束时发现代次变了就不写回缓存，
     * 避免把旧包的数据当成新包用。
     */
    @Volatile
    private var cacheEpoch = 0

    /** 进程级预热协程：不跟随页面生命周期，数据包就绪后就在后台把整表解析完。 */
    private val warmUpScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * 预热前的等待时间：启动瞬间要跑首帧、主题初始化、图片解码，整表解析再挤进来会掉帧。
     */
    private const val WarmUpDelayMillis = 2_000L

    /** 解析循环每多少条让出一次 CPU：换包 / 退出时能及时取消，也不长时间占满线程。 */
    private const val ParseYieldInterval = 2_000

    /** 进度更新间隔：每这么多条推一次进度，不必每一行都去写一次状态。 */
    private const val ParseProgressInterval = 500

    /** 没有 market_goods.xml 时标签扫描的进度占比；剩下的归礼包反查（见 [parse]）。 */
    private const val ItemIndexShare = 0.7f

    /** 有 market_goods.xml 时前两段（标签扫描 + 礼包内容表）合计的进度占比。 */
    private const val MarketStageEnd = 0.8f

    /** 重建台账里的任务 key（见 [DataIndexBuilding]）。 */
    private const val IndexBuildTaskKey = "itemQuery"

    /** 读并解析整张道具表；并发调用只解析一次，包里没有这张表时抛异常。 */
    suspend fun ensureLoaded(env: AppEnv): List<ItemEntry> = load(env)

    /**
     * 真正的加载：先看内存，再试磁盘缓存，最后才解析 XML。
     *
     * 磁盘缓存按 card_desc.xml 的来源标记校验（config.data 包时间），
     * 来源没换就是一次读盘；解析完成后再把结果写回去，下次启动继续受益。
     * 重解析统一跑在低优先级的单线程调度器上（见 [IndexParse]），
     * 无论预热还是用户点了查询，都不会和转场动画、列表滚动抢 CPU。
     */
    private suspend fun load(env: AppEnv): List<ItemEntry> = withContext(Dispatchers.IO) {
        // 纠正表参与来源标记：表里改了一条，礼包解析结果就要跟着重建。
        val fix = CardDescFix.load(env)
        // 先算来源标记：包没换时只是读一下内存里的包状态，不碰 5 MB 的 XML。
        val stamp = sourceStamp(env, fix)
        entries?.let { if (loadedStamp == stamp) return@withContext it }
        // 解析期间配置包可能被换掉（刷新完成）或缓存被清理：这份结果作废、不写回，
        // 释放锁后按新的来源重新加载；否则会把旧包的表当成当前包留在内存与磁盘缓存里。
        var loaded: List<ItemEntry>? = null
        while (loaded == null) {
            loaded = mutex.withLock {
                val currentStamp = sourceStamp(env, fix)
                entries?.let { if (loadedStamp == currentStamp) return@withLock it }
                val source = GameConfigSource.read(env, CardDescFileName)
                    ?: error("没有找到 card_desc.xml，请检查网络后重试")
                val epoch = cacheEpoch
                val cacheStamp = withFix(source.stamp, fix)
                // 来源没换：上次编好的索引直接读回，跳过整次 XML 解析。
                val cached = ItemQueryCache.read(env, cacheStamp)
                if (cached != null) {
                    if (epoch == cacheEpoch && GameConfigSource.stamp(env, CardDescFileName) == source.stamp) {
                        entries = cached
                        loadedStamp = cacheStamp
                        return@withLock cached
                    }
                    return@withLock null
                }
                // 礼包内容修正用发放端的 market_goods.xml：只在真要解析时读一次，
                // 命中磁盘缓存就完全不碰这份 12 MB 的配置。
                val market = GameConfigSource.read(env, MarketGoodsFileName)
                // 真解析：登记到重建台账，仪表盘顶部据此弹进度卡并暂时锁住卡片点击。
                // 解析可能被取消（换包 / 退出），finish 必须放 finally，否则卡会一直挂着。
                val build = DataIndexBuilding.start(
                    IndexBuildTaskKey,
                    DataIndexBuilding.weightOf(source.body.length + (market?.body?.length ?: 0)),
                )
                try {
                    val parsed = IndexParse.run {
                        parse(source.body, market?.body, fix.aliases) { build.progress(it) }
                    }
                    // 解析期间配置包被换掉（刷新完成）或被 clear：这份结果作废，也不写回缓存。
                    if (epoch == cacheEpoch && GameConfigSource.stamp(env, CardDescFileName) == source.stamp) {
                        entries = parsed
                        loadedStamp = cacheStamp
                        ItemQueryCache.write(env, cacheStamp, parsed)
                        return@withLock parsed
                    }
                    return@withLock null
                } finally {
                    build.finish()
                }
            }
        }
        // 循环只在拿到非空结果时退出。
        checkNotNull(loaded)
    }

    /** 当前配置包来源 + 纠正表指纹，合起来的标记用来比对内存与磁盘缓存。 */
    private suspend fun sourceStamp(env: AppEnv, fix: CardDescFix.Table): String? =
        GameConfigSource.stamp(env, CardDescFileName)?.let { withFix(it, fix) }

    /** 把纠正表指纹拼到配置包来源后面：任一变化都让磁盘缓存对不上、触发重建。 */
    private fun withFix(base: String, fix: CardDescFix.Table): String = "$base|fix:${fix.stamp}"

    /** 只按道具名称检索，忽略大小写；空白关键词返回空列表。 */
    fun search(all: List<ItemEntry>, keyword: String): List<ItemEntry> {
        val text = keyword.trim()
        if (text.isEmpty()) return emptyList()
        return all.filter { it.name.contains(text, ignoreCase = true) }
    }

    /**
     * 整表的 id → 条目索引，进程内只建一次。
     *
     * 键统一小写：配置里的 `itemID` 大小写不一定稳定，而条目 id 本身是小写十六进制。
     * 一万五千条记录建一次索引不是免费的（每页各建一遍在转场里能看出掉帧），结果按
     * [loadedStamp] 缓存：换包重新加载后自动重建，各页面共用同一份。
     */
    suspend fun index(env: AppEnv): Map<String, ItemEntry> = withContext(Dispatchers.Default) {
        var built: Map<String, ItemEntry>? = null
        while (built == null) {
            val all = ensureLoaded(env)
            val stamp = loadedStamp
            // ensureLoaded 返回后别的协程刚好换包重载：stamp 与 all 对不上，重新取一份。
            if (entries !== all || loadedStamp != stamp) continue
            val cached = index
            if (cached != null && indexStamp == stamp) {
                built = cached
            } else {
                val candidate = all.associateBy { it.id.lowercase() }
                // 构建期间配置包被换掉（loadedStamp 变了）：这份 index 作废，用新的表重新建。
                if (entries === all && loadedStamp == stamp) {
                    index = candidate
                    indexStamp = stamp
                    built = candidate
                }
            }
        }
        checkNotNull(built)
    }

    /**
     * 只清内存里的那份：磁盘缓存仍然有效。
     *
     * 配置包换了由来源标记自动作废，正常流程不需要手动清；这里留给强制重建的场景。
     */
    fun clear() {
        cacheEpoch++
        entries = null
        loadedStamp = null
        index = null
        indexStamp = null
    }

    /** 强制重建：内存与磁盘缓存一起作废，下次加载重新解析（正常换包靠来源标记自动失效）。 */
    fun invalidate(env: AppEnv) {
        clear()
        ItemQueryCache.delete(env)
    }

    /**
     * 后台预热：数据包就绪后调用，把「第一次查询才加载」提前到启动之后。
     *
     * 延迟 [WarmUpDelayMillis] 才开始（启动首帧不被抢 CPU）；解析本身在低优先级单线程上
     * 串行执行（见 [IndexParse]），不跟界面线程抢时间片。
     * 通常到这时只剩一次读盘；缓存缺失（系统清了缓存目录、刚加缓存功能）才会真解析。
     * 失败（如包内缺文件）静默忽略，留给真正的查询去报错；与 [ensureLoaded] 共用一把锁，不会重复解析。
     */
    fun warmUp(env: AppEnv) {
        warmUpScope.launch {
            delay(WarmUpDelayMillis)
            try {
                load(env)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // 失败（如包内缺文件）静默忽略，留给真正的查询去报错。
            }
        }
    }

    /**
     * 数据包刚装好时调用：在后台把整表加载完并写进磁盘缓存。
     *
     * 与 [warmUp] 的区别是不延迟：这里「反正马上会用到」，立即排队到解析线程上做完，
     * 就绪后第一次检索就是读盘命中，而不是等 2 s 后再后台补。
     * 失败（如包内缺文件）静默忽略，留给真正的查询去报错；取消照常抛出，
     * 让调用方的协程及时停下。
     */
    suspend fun prebuild(env: AppEnv) {
        try {
            load(env)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // 失败（如包内缺文件）静默忽略，留给真正的查询去报错。
        }
    }

    /**
     * 解析整份道具表。
     *
     * [marketXml] 是 `market_goods.xml` 的正文，给礼包内容做定点修正（见 [repairBag]）；
     * 包里没有这份配置时传 null，礼包只按描述拆。
     *
     * [fixes] 是 `card_desc_fix` 纠正表（「描述里的写法 → 道具表里的正确名字」）：
     * 正确名字能在道具表里找到的条目会挂成别名进名称索引，礼包里写错的名字也能反查到道具。
     *
     * [onProgress] 按实际扫描位置分三段报进度（0..1）：标签扫描 → 礼包内容表
     * [MarketGoods.parse]（12 MB，单独占一段）→ 礼包反查。有 market 时前两段合计到
     * [MarketStageEnd]，按两份正文的字符数分配占比；没有 market 时标签扫描占
     * [ItemIndexShare]，礼包反查占其余部分。各路径都按批次节流，不逐行推状态。
     */
    private suspend fun parse(
        xml: String,
        marketXml: String? = null,
        fixes: Map<String, String> = emptyMap(),
        onProgress: (Float) -> Unit = {},
    ): List<ItemEntry> {
        val result = ArrayList<ItemEntry>(EstimateCount)
        val length = xml.length.coerceAtLeast(1)
        val marketLength = marketXml?.length ?: 0
        val cardEnd: Float
        val marketEnd: Float
        if (marketLength > 0) {
            cardEnd = MarketStageEnd * (length.toFloat() / (length + marketLength))
            marketEnd = MarketStageEnd
        } else {
            cardEnd = ItemIndexShare
            marketEnd = ItemIndexShare
        }
        var index = 0
        for (match in ItemTagRegex.findAll(xml)) {
            // 整表解析要几十到几百毫秒，隔一段让出一次：换包 / 退出时能及时取消。
            if (index % ParseYieldInterval == 0) yield()
            if (index % ParseProgressInterval == 0) {
                onProgress(match.range.last.toFloat() / length * cardEnd)
            }
            index++
            val attrs = parseAttrs(match.value)
            val rawId = attrs["id"]?.trim()?.lowercase() ?: continue
            // 源数据里个别 id 带前导空格（如蟾宫仙子），trim 后统一成 x + 十六进制。
            val hex = rawId.removePrefix("0x")
            if (hex.isEmpty()) continue
            val name = attrs["name"]?.trim().orEmpty()
            if (name.isEmpty()) continue
            result += ItemEntry(
                id = "x$hex",
                name = name,
                description = cleanDescription(attrs["desc"]),
                type = attrs["type"]?.trim().orEmpty(),
                energy = attrs["energy"]?.trim()?.takeIf { it.isNotEmpty() },
                hp = hpValueOf(attrs["hp"]),
            )
        }
        // 礼包子项要按名字反查图片 id，先建一份名称索引（同名条目取先出现的那个）。
        val byName = HashMap<String, ItemEntry>(result.size)
        for (entry in result) byName.putIfAbsent(entry.name, entry)
        // card_desc_fix 纠正表挂成别名：描述里的错误写法直接指到正确条目；
        // 正确名字在道具表里找不到的条目（表里写错、道具还没上线）直接忽略，
        // 错误名本身已经是某个道具名时 putIfAbsent 保留原名、不覆盖。
        for ((wrong, right) in fixes) {
            val target = byName[right] ?: continue
            byName.putIfAbsent(wrong, target)
        }
        onProgress(cardEnd)
        // 发放端的礼包内容：按 id 索引，只给描述里认不出的子项做修正。
        val marketBags = if (marketXml != null) {
            MarketGoods.parse(marketXml, result.associateBy { entry -> entry.id.lowercase() }) { fraction ->
                onProgress(cardEnd + fraction * (marketEnd - cardEnd))
            }
        } else {
            null
        }
        onProgress(marketEnd)
        val size = result.size.coerceAtLeast(1)
        val withBags = ArrayList<ItemEntry>(result.size)
        for ((position, entry) in result.withIndex()) {
            // 第二段同样要定期让出：否则页面退出 / 换包的取消要等整段跑完才生效，
            // 解析会在后台继续跑完并写回结果，返回仪表盘时又看到一次构建。
            if (position % ParseYieldInterval == 0) yield()
            if (position % ParseProgressInterval == 0) {
                onProgress(marketEnd + position.toFloat() / size * (1f - marketEnd))
            }
            val bag = repairBag(parseBag(entry.description, byName), marketBags?.get(entry.id.lowercase()))
            withBags += entry.copy(bag = bag)
        }
        onProgress(1f)
        return withBags
    }

    /**
     * 体力属性剥成纯数字：源数据是「体力+30」这种整句，界面只用数字部分
     * （与合集详情同一个口径）。格式认不出时原样保留，至少不丢信息。
     */
    private fun hpValueOf(raw: String?): String? {
        val text = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        return HpValueRegex.find(text)?.groupValues?.get(1) ?: text
    }

    /**
     * 把一个礼包的描述拆成「首行 + 候选列表 + 末尾说明」。
     *
     * 两种来源：
     * - 首行提到「获得 / 开出」并以冒号结尾的随机 / 概率礼包，交给 [parseAnnouncedBag]；
     * - 不写任何说明、描述里直接就是内容清单的固定礼包（如「壮壮牛技能书箱」），
     *   交给 [parseFixedBag]。
     *
     * 一行道具都认不出来时返回 null，界面按普通描述展示。
     * 单行描述也照拆：VIP1~12 的升级礼包把整份清单写在一行、用顿号隔开。
     */
    private fun parseBag(description: String?, itemsByName: Map<String, ItemEntry>): ItemBag? {
        if (description == null) return null
        val lines = description
            .lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .toList()
        if (lines.isEmpty()) return null
        return if (isBagHeader(lines.first())) {
            parseAnnouncedBag(lines, itemsByName)
        } else {
            parseFixedBag(lines, itemsByName)
        }
    }

    /**
     * 有首行说明的礼包：首行不限固定句式，只要提到「获得 / 开出」并以冒号结尾就算
     * （实测共 46 种写法）。末尾说明从后往前识别：不像道具行的才当说明，因为 `钢钻`、
     * `永久保鲜袋` 这类真道具在礼包里可能没有 `xN`，只能拿名称索引区分。
     *
     * 候选默认一行一个，少数礼包把整串候选写在同一行、用顿号隔开，由 [splitBagLine] 拆开。
     */
    private fun parseAnnouncedBag(lines: List<String>, itemsByName: Map<String, ItemEntry>): ItemBag? {
        val header = lines.first()
        var lastItem = lines.lastIndex
        val notes = ArrayDeque<String>()
        while (lastItem >= 1 && !isBagItemLine(lines[lastItem], itemsByName)) {
            notes.addFirst(lines[lastItem])
            lastItem--
        }
        if (lastItem < 1) return null
        val entries = (1..lastItem).flatMap { parseBagEntries(lines[it], itemsByName) }
        // 只有一行候选、后面也没有说明时更像普通描述，不当礼包；带说明时仍按礼包处理，
        // 免得丢掉「打开可以获得：」+ 单件道具 + 绑定说明这类只有一个候选的真礼包。
        if (entries.size < 2 && lastItem == lines.lastIndex) return null
        return ItemBag(
            header = header,
            note = notes.joinToString("").takeIf { it.isNotEmpty() },
            entries = entries,
        )
    }

    /**
     * 没有首行说明的固定内容礼包：整段描述就是内容清单，如「壮壮牛技能书箱」的
     * 「壮壮牛-初级技能书X1 / 壮壮牛-高级技能书X1 / …」。
     *
     * 取最长的一段连续候选行：前面可能是「拥有该卡牌夹的人可消灭鼠军:…」这类说明，
     * 后面可能是「【总价值800点券】」「道具不绑定」这类附注。每行先按顿号拆开再判断
     * （VIP1~12 的升级礼包整份清单就一行）；单行描述只列一件道具（VIP12 的
     * 「威望币(10000)x1」）也算礼包，多行描述不行——武器描述末尾的「爆炸范围3x3」
     * 也长得像道具，不能当礼包拆。单件且认不出是什么、又没有 market 内容可修正时，
     * 由 [repairBag] 放弃拆分。
     */
    private fun parseFixedBag(lines: List<String>, itemsByName: Map<String, ItemEntry>): ItemBag? {
        var bestStart = -1
        var bestEnd = -1
        var index = 0
        while (index < lines.size) {
            if (!isFixedItemLine(lines[index], itemsByName)) {
                index++
                continue
            }
            var end = index
            while (end + 1 < lines.size && isFixedItemLine(lines[end + 1], itemsByName)) end++
            // 初值是 -1：第一段候选（哪怕只有一行）必须能选进来。
            if (bestStart < 0 || end - index > bestEnd - bestStart) {
                bestStart = index
                bestEnd = end
            }
            index = end + 1
        }
        if (bestStart < 0) return null
        val entries = (bestStart..bestEnd).flatMap { parseBagEntries(lines[it], itemsByName) }
        if (entries.isEmpty()) return null
        // 单件礼包只收单行描述，见上方注释（多行描述里的单行候选多是武器数值）。
        if (entries.size < 2 && lines.size > 1) return null
        return ItemBag(
            // 清单前面的说明当首行（如「拥有该卡牌夹的人可消灭鼠军:」），后面的当附注。
            header = lines.subList(0, bestStart).joinToString("").takeIf { it.isNotEmpty() },
            note = lines.subList(bestEnd + 1, lines.size).joinToString("").takeIf { it.isNotEmpty() },
            entries = entries,
        )
    }

    /** 固定礼包的一行候选：按顿号拆开后每一段都像道具（拆不开时就是整行）。 */
    private fun isFixedItemLine(line: String, itemsByName: Map<String, ItemEntry>): Boolean {
        val parts = splitBagLine(line, itemsByName)
        return parts.isNotEmpty() && parts.all { looksLikeFixedItem(it, itemsByName) }
    }

    /**
     * 用发放端配置修正礼包内容（[MarketGoods]）。
     *
     * 描述拆出来的子项里有认不出的（不在道具表、也不是货币行）才动手：
     * - 全部认不出：整份内容换成 market 的（「每日工资VIP13」的「礼券550」实为
     *   「礼券(500D)」+「礼券(50D)」，再加上「2小时双倍经验卡」）；
     * - 条数一致：只按位置替换认不出的行，认得出的保留原文（星级、「(30天)」这类
     *   描述里才有的信息 market 没有）；
     * - 条数对不上：不动，宁可留着原文也不拼出一份错位的内容。
     *
     * market 里没有这份礼包时，只处理「单行单件又认不出」这种弱证据的拆分：
     * 丢掉，按普通描述展示（如「打开可获得玛奇朵之星x1」这种整句描述）。
     */
    private fun repairBag(bag: ItemBag?, market: List<BagEntry>?): ItemBag? {
        if (bag == null) return null
        val unresolved = bag.entries.map { isUnresolvedEntry(it) }
        if (unresolved.none { it }) return bag
        val replacement = market.orEmpty()
        if (replacement.isEmpty()) {
            val looseSingle = bag.entries.size == 1 && bag.header == null && bag.note == null
            return if (looseSingle && unresolved.first()) null else bag
        }
        if (unresolved.all { it }) return bag.copy(entries = replacement)
        if (replacement.size != bag.entries.size) return bag
        val merged = bag.entries.mapIndexed { position, entry ->
            if (unresolved[position]) replacement[position] else entry
        }
        return bag.copy(entries = merged)
    }

    /** 认得出来的子项：反查到了道具 id，或者是「5000金币」这种货币行。 */
    private fun isUnresolvedEntry(entry: BagEntry): Boolean =
        entry.itemId == null && !BagCurrencyRegex.matches(entry.name)

    /** 首行是不是礼包说明：提到「获得 / 开出」并以冒号结尾，且不超过长度上限。 */
    private fun isBagHeader(line: String): Boolean =
        line.length <= BagHeaderMaxLength &&
            (line.endsWith('：') || line.endsWith(':')) &&
            BagHeaderKeywords.any { line.contains(it) }

    /** 礼包行是不是候选道具：按 [splitBagLine] 拆开后，每一段都像候选。 */
    private fun isBagItemLine(line: String, itemsByName: Map<String, ItemEntry>): Boolean =
        splitBagLine(line, itemsByName).all { looksLikeBagItem(it, itemsByName) }

    /** 一段文字像不像候选道具：带 `xN`、是货币、或者能在道具表里找到这个名字。 */
    private fun looksLikeBagItem(part: String, itemsByName: Map<String, ItemEntry>): Boolean =
        BagQuantityRegex.matches(part) ||
            BagCurrencyRegex.matches(part) ||
            resolveBagItem(part, itemsByName) != null

    /**
     * 固定内容礼包的一行：货币行，或「名字 + 数量」且名字不像句子。
     *
     * 这里不能用 [looksLikeBagItem]：它只要行尾是 `xN` 就算，因为随机礼包的候选区间已经由
     * 首行说明圈定；而固定礼包没有首行可依，只能自己判，把「拥有该卡牌夹的人可消灭鼠军:
     * 6星三线酒架(30天)x1」这种说明和道具写在同一行的也放进来就会拆出奇怪的名字。
     * 名字先试反查（能认出来就是道具，包含名字自带冒号的「食神谱：毛血旺」），
     * 认不出时要求不带句子标点——数据里的错别字（如「壮壮牛-终级技能书」）仍然当作道具。
     */
    private fun looksLikeFixedItem(line: String, itemsByName: Map<String, ItemEntry>): Boolean {
        if (BagCurrencyRegex.matches(line)) return true
        val name = BagQuantityRegex.matchEntire(line)?.groupValues?.get(1)?.trim() ?: return false
        if (name.isEmpty()) return false
        if (resolveBagItem(name, itemsByName) != null) return true
        return name.none { it in BagProsePunctuation }
    }

    /**
     * 把礼包的一行拆成若干候选。
     *
     * 默认一行一个；少数礼包不换行，把整串候选写在同一行、用顿号隔开，如
     * 「能量宝石x1、1级四叶草x1、…、终极古书箱Ax1」。同时满足两个条件才拆：顿号在
     * 括号外面（`（11星，30天，绑定）`、`（内含A、B）` 里的不算），且拆出来的每一段
     * 都像候选——否则「套装、武器、宝石不绑定」这类说明句、名字里真带顿号的道具都会被拆坏。
     */
    private fun splitBagLine(line: String, itemsByName: Map<String, ItemEntry>): List<String> {
        if (BagItemSeparator !in line) return listOf(line)
        val parts = ArrayList<String>(8)
        var depth = 0
        var start = 0
        line.forEachIndexed { index, ch ->
            when {
                ch in BagOpenBrackets -> depth++
                ch in BagCloseBrackets -> if (depth > 0) depth--
                ch == BagItemSeparator && depth == 0 -> {
                    line.substring(start, index).trim().takeIf { it.isNotEmpty() }?.let(parts::add)
                    start = index + 1
                }
            }
        }
        line.substring(start).trim().takeIf { it.isNotEmpty() }?.let(parts::add)
        if (parts.size < 2) return listOf(line)
        return if (parts.all { looksLikeBagItem(it, itemsByName) }) parts else listOf(line)
    }

    /** 拆一行候选道具：一行可能拆出多个（见 [splitBagLine]）。 */
    private fun parseBagEntries(line: String, itemsByName: Map<String, ItemEntry>): List<BagEntry> =
        splitBagLine(line, itemsByName).map { parseBagEntry(it, itemsByName) }

    /** 拆一行候选道具：展示名、数量 `xN`、对应道具 id 与星级。 */
    private fun parseBagEntry(line: String, itemsByName: Map<String, ItemEntry>): BagEntry {
        val quantity = BagQuantityRegex.matchEntire(line)
        val rawName = quantity?.groupValues?.get(1)?.trim() ?: line
        val item = resolveBagItem(rawName, itemsByName)
        return BagEntry(
            name = bagDisplayName(rawName, itemsByName),
            quantity = quantity?.groupValues?.get(2),
            itemId = item?.id,
            starLevel = bagStarLevel(rawName, item),
        )
    }

    /**
     * 礼包行标注的星级：行首「0星四叶草」或括号里「章鱼烧（12星，30天，绑定）」。
     * 没标返回 null（界面不叠角标）；「0星」照实返回 0（界面叠数据包的 0 星图）；
     * 超过 16 星原样返回，界面按数据包星级图（0~16）统一不叠。
     *
     * 行首的「N星」如果同时也是反查到的道具规范名自带的文字（如「9星卡片随机大宝箱」），
     * 说明那是道具名的一部分而不是礼包标注的星级，忽略它（仍可认括号里的标注）。
     */
    private fun bagStarLevel(rawName: String, item: ItemEntry?): Int? {
        val prefix = StarPrefixRegex.find(rawName)?.value
        val prefixIsItemName = prefix != null && item?.name?.startsWith(prefix) == true
        val digits = if (prefix != null && !prefixIsItemName) {
            prefix.dropLast(1)
        } else {
            BracketStarRegex.find(rawName)?.groupValues?.get(1) ?: return null
        }
        return digits.toIntOrNull()
    }

    /**
     * 列表里展示的名字：只截掉漏写右括号的半截说明与末尾方括号备注。
     *
     * 行首的星级前缀（`0星` / `2星` …）原样留着——它标的是这份礼包里开出的星级，
     * 反查道具时已在 [nextBagName] 里剥掉，展示时不能丢。
     *
     * 靠 `card_desc_fix` 别名才认出来的道具，把错误写法换成道具表里的正确名字
     * （「9周年幸运扇（0级，30天，不绑）」→「9周年幸运草扇（0级，30天，不绑）」），
     * 星级前缀、括号里的期限这些装饰原样保留。
     */
    private fun bagDisplayName(rawName: String, itemsByName: Map<String, ItemEntry>): String {
        var name = rawName.replace(UnclosedQualifierRegex, "").trim()
        name = name.replace(TrailingBracketRegex, "").trim()
        if (name.isEmpty()) return rawName
        var current = name
        repeat(MaxResolveSteps) {
            val item = itemsByName[current]
            if (item != null) {
                // 直接按原名查到的，当前这一段就是正确名字；名字对不上说明命中了纠正表别名。
                return if (item.name != current && current in name) name.replaceFirst(current, item.name) else name
            }
            current = nextBagName(current) ?: return name
        }
        return name
    }

    /**
     * 按名称找道具：依次剥掉礼包行里的装饰再匹配——行首「0星」、末尾「（30天，绑定）」、
     * 末尾「【男】」、漏写右括号的「（30天，不绑」，最后把半角冒号换成全角。
     * 一次只剥一种，避免把名字自带的括号也啃掉。
     * 找不到返回 null（如图标不存在的点券、其它区服道具），界面就不画图标。
     */
    private fun resolveBagItem(name: String, itemsByName: Map<String, ItemEntry>): ItemEntry? {
        var current = name
        repeat(MaxResolveSteps) {
            itemsByName[current]?.let { return it }
            current = nextBagName(current) ?: return null
        }
        return null
    }

    /**
     * 下一个候选名：按优先级依次尝试剥星级、末尾括号、方括号备注、半截括号、
     * 最后把半角冒号换成全角再试一次；没有可剥的返回 null。
     */
    private fun nextBagName(name: String): String? {
        val noStar = name.replace(StarPrefixRegex, "").trim()
        if (noStar != name && noStar.isNotEmpty()) return noStar
        val noQualifier = name.replace(TrailingQualifierRegex, "").trim()
        if (noQualifier != name && noQualifier.isNotEmpty()) return noQualifier
        val noBracket = name.replace(TrailingBracketRegex, "").trim()
        if (noBracket != name && noBracket.isNotEmpty()) return noBracket
        val noUnclosed = name.replace(UnclosedQualifierRegex, "").trim()
        if (noUnclosed != name && noUnclosed.isNotEmpty()) return noUnclosed
        // 道具表里「食神谱：毛血旺」是全角冒号，礼包里偶有写成半角的。
        if (name.contains(':')) {
            val fullWidth = name.replace(':', '：')
            if (fullWidth != name) return fullWidth
        }
        return null
    }

    private fun parseAttrs(tag: String): Map<String, String> =
        AttrRegex.findAll(tag).associate { it.groupValues[1] to it.groupValues[2] }

    /**
     * 把源数据里的 HTML 片段整理成纯文本：先解 XML 实体，再把 `<br>`（含 `&lt;br&gt;` 形式）
     * 与 `|` 换成换行，最后去掉其余标签（如 `<font>`），只留文字。
     */
    private fun cleanDescription(raw: String?): String? {
        val decoded = decodeEntities(raw ?: return null)
        return decoded
            .let { LineBreakRegex.replace(it, "\n") }
            .replace(HtmlTagRegex, "")
            .replace('|', '\n')
            .trim()
            .takeIf { it.isNotEmpty() }
    }

    /**
     * 逐层解 XML 实体，直到不再变化或达到 [MaxDecodeLayers] 上限。
     * 换行在源数据里写作 `&lt;br&gt;`，不先解码就会把实体原样显示出来。
     */
    private fun decodeEntities(text: String): String {
        var current = text
        repeat(MaxDecodeLayers) {
            val next = EntityRegex.replace(current) { decodeEntity(it) }
            if (next == current) return current
            current = next
        }
        return current
    }

    /** 解一个实体；不认识的实体（如 `&foo;`）原样保留。 */
    private fun decodeEntity(match: MatchResult): String {
        val body = match.groupValues[1]
        val decoded = when {
            body.startsWith("#x", ignoreCase = true) ->
                body.drop(2).toIntOrNull(16)?.let { codePointToString(it) }

            body.startsWith("#") -> body.drop(1).toIntOrNull()?.let { codePointToString(it) }
            else -> NamedEntities[body.lowercase()]
        }
        return decoded ?: match.value
    }

    /** 按码点转字符，兼容 BMP 之外的字符（如 emoji）。 */
    private fun codePointToString(codePoint: Int): String? =
        if (codePoint in 1..0x10FFFF) String(Character.toChars(codePoint)) else null
}
