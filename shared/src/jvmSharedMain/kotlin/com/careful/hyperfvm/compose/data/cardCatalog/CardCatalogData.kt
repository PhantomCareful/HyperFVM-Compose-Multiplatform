package com.careful.hyperfvm.compose.data.cardCatalog

import com.careful.hyperfvm.compose.platform.Logs
import com.careful.hyperfvm.compose.platform.createHanTransliterator
import java.text.Normalizer
import java.util.Locale

/**
 * 防御卡的一个形态：一个名字 + 一张 40×50 的卡图。
 *
 * 每个形态的名字各自独立存储，不把「主名以外的名字」拼成一条共享常量
 * （拿 "-" 拼接还会和名字里自带的 "·" 打架）。展示层要几行、
 * 用什么分隔符，当场决定。
 *
 * @param name 形态名，目录页第二行展示的就是它。
 * @param image 该形态的卡图 id（数据包 images/ 下的文件名），必须是 `x11*`。
 */
internal data class CardForm(
    val name: String,
    // 数据包内的图片 id：文件在运行时从本地数据包加载，随包安装包不再包含图片。
    val image: String,
)

/**
 * 一张防御卡，对应目录页里的一个入口。
 *
 * 数据表里只要按顺序列出全部 [CardForm]，拼音排序、所属分类排序与搜索索引全部由
 * [CardCatalog] 推导：增删改卡只改数据表。
 *
 * @param forms 全部形态，第一个是主名（拼音排序、字母分节与同分类内兜底排序都按主名拼音）；至少一个。
 * @param keywords 额外的搜索词，原文与拼音都会被索引：别名、简称，或者直接写拼音。
 * @param pinyin 主名读音的纠正（无声调，音节可用空格分隔）。只在 ICU 读错多音字时用，
 *   例如「弹弹鸡」应写 `"tan tan ji"`。
 */
internal class DefenseCard(
    vararg forms: CardForm,
    val keywords: List<String> = emptyList(),
    val pinyin: String? = null,
) {
    /** 全部形态，顺序即目录页右侧卡图的排列顺序。 */
    val forms: List<CardForm> = forms.toList()

    init {
        require(this.forms.isNotEmpty()) { "DefenseCard 至少要有一个形态" }
    }

    /** 目录页第一行：主名。 */
    val primaryName: String get() = forms.first().name

    /** 目录页第二行：其余形态名用 " / " 连接；单一形态卡为空串。 */
    val aliasText: String get() = forms.drop(1).joinToString(" / ") { it.name }
}

/**
 * 目录页的一个分节。
 *
 * @param label 分节标题：拼音顺序模式下是 "0"、单个大写字母或 "#"；
 *   数据表类别顺序模式下是完整的所属分类名（如「管线类/水管类」）。
 * @param cards 该分节下的卡片：拼音模式按主名拼音顺序，类别模式按 [CardCategoryOrder]
 *   的登记顺序与详情库登记顺序。
 */
internal data class CardSection(
    val label: String,
    val cards: List<DefenseCard>,
)

/**
 * 目录页的筛选类型，对应顶栏筛选菜单的六个选项。
 *
 * 各类型就是四张静态卡表本身；生肖卡表最前面混着星座卡（12 星座 + 雅典娜守护，
 * 恰为前 [CardCatalog.ConstellationCount] 张），按固定张数切开，
 * 生肖卡与星座卡各算各的，互不重复。
 */
internal enum class CardKind(val label: String) {
    All("全部卡片"),
    Normal("普通卡"),
    Fusion("融合卡"),
    Golden("金卡"),
    Zodiac("生肖卡"),
    Constellation("星座卡"),
}

/**
 * 目录页的数据源：把 4 张静态卡表拼起来，给搜索建索引，并同时提供两套排序分节：
 * - 拼音顺序（默认）：按主名拼音排，按首字母 `0 / A-Z / #` 分节，见 [sectionsOf]；
 * - 数据表类别顺序：先按 [CardCategoryOrder] 登记的分类顺序排，同一分类内按详情库
 *   `CardLibrary.cards` 的登记顺序排，按所属分类分节，见 [categorySectionsOf]。
 *
 * 拼音来自系统 ICU（`Han-Latin; Latin-ASCII`），不引入第三方拼音库；ICU 不可用时
 * 退化为原文比较，功能不崩。所有推导结果都在第一次访问时算好并缓存。
 */
internal object CardCatalog {

    /** 数字开头的分节标签（拼音顺序模式）。 */
    const val LabelDigit = "0"

    /** 无法归入 0-9 / A-Z 的分节标签（拼音顺序模式）。 */
    const val LabelOther = "#"

    /** 查不到详情卡分类时的兜底分节名（数据表类别顺序模式）。 */
    const val FallbackCategory = "未分类"

    /** 星座卡固定 13 张（12 星座 + 雅典娜守护），位于生肖卡表的最前面。 */
    const val ConstellationCount = 13

    /** 全部防御卡（四张卡表之和），顺序即各表内的登记顺序。 */
    val cards: List<DefenseCard> = NormalCards + FusionCards + GoldenCards + ZodiacCards

    /** 各筛选类型对应的卡表：生肖卡表前 [ConstellationCount] 张是星座卡，按张数切开。 */
    private val cardsByKind: Map<CardKind, List<DefenseCard>> = mapOf(
        CardKind.All to cards,
        CardKind.Normal to NormalCards,
        CardKind.Fusion to FusionCards,
        CardKind.Golden to GoldenCards,
        CardKind.Zodiac to ZodiacCards.drop(ConstellationCount),
        CardKind.Constellation to ZodiacCards.take(ConstellationCount),
    )

    /** 某一筛选类型下的全部卡（表内登记顺序）；筛选菜单里的张数也取自这里。 */
    fun cardsOf(kind: CardKind): List<DefenseCard> = cardsByKind.getValue(kind)

    /** 每张卡所属的卡表（[CardKind.All] 除外），多选筛选按它把卡片分流。 */
    private val kindOf: Map<DefenseCard, CardKind> by lazy {
        buildMap {
            cardsByKind.forEach { (kind, kindCards) ->
                if (kind != CardKind.All) kindCards.forEach { put(it, kind) }
            }
        }
    }

    /** 每张卡只算一次拼音与详情库排序信息，两套排序共用同一份。 */
    private val indexedCards: List<IndexedCard> by lazy { cards.map(::IndexedCard) }

    /** 拼音顺序的排序索引（默认目录顺序）。 */
    private val entries: List<IndexedCard> by lazy { indexedCards.sortedBy { it.sortKey } }

    /**
     * 数据表类别顺序的排序索引：先按 [CardCategoryOrder] 登记的分类顺序排，同一分类内按
     * 详情库登记顺序排，拼音兜底；分类名把未登记分类各自归拢，统一排在最后。
     */
    private val categoryEntries: List<IndexedCard> by lazy {
        // 详情库出现未登记顺序的新分类时只告警一次，这些分类仍排在目录最后。
        CardCategoryOrder.unknownCategories
        indexedCards.sortedWith(
            compareBy<IndexedCard> { it.categoryOrder }
                .thenBy { it.category }
                .thenBy { it.detailRank }
                .thenBy { it.sortKey },
        )
    }

    /**
     * 按排序模式取索引，再按多选筛选过滤：空集（或含 [CardKind.All]）表示全部卡片，
     * 否则只留所选卡表。共用同一份 [IndexedCard]，换筛选不需要重算拼音。
     */
    private fun entriesFor(kinds: Set<CardKind>, byCategory: Boolean = false): List<IndexedCard> {
        val source = if (byCategory) categoryEntries else entries
        return if (kinds.isEmpty() || CardKind.All in kinds) {
            source
        } else {
            source.filter { kindOf.getValue(it.card) in kinds }
        }
    }

    /**
     * 当前筛选与排序模式下的卡片列表，顺序与目录页展示顺序一致，
     * 供详情页「上一张 / 下一张」按目录顺序逐张翻页。
     */
    fun orderedCards(kinds: Set<CardKind> = emptySet(), byCategory: Boolean = false): List<DefenseCard> =
        entriesFor(kinds, byCategory).map { it.card }

    /**
     * 形态卡图 id → 所属防御卡。图片 id 在数据表内唯一，同一张图不会出现在两张卡里，
     * 所以可以拿任意形态的卡图反查出整张卡（含其余形态名与卡图）。
     */
    private val imageIndex: Map<String, DefenseCard> by lazy {
        buildMap {
            cards.forEach { card ->
                card.forms.forEach { form -> put(form.image, card) }
            }
        }
    }

    /** 按任意形态的卡图反查防御卡；未登记过的图返回 null。 */
    fun cardOf(image: String): DefenseCard? = imageIndex[image]

    /**
     * 按形态名精确查卡：仪表盘弹层里的名单写的是主名或别名，
     * 与目录页的模糊搜索不同，这里要求完全相等。
     */
    fun cardNamed(name: String): DefenseCard? {
        val key = name.trim()
        if (key.isEmpty()) return null
        return cards.firstOrNull { card -> card.forms.any { it.name == key } }
    }

    /**
     * 拼音顺序模式下某一筛选范围的分节：标签顺序 0 → A-Z → #，空桶不会出现；
     * 空集表示全部卡片。
     */
    fun sectionsOf(kinds: Set<CardKind> = emptySet()): List<CardSection> =
        if (kinds.isEmpty() || CardKind.All in kinds) {
            allSections
        } else {
            buildLetterSections(entriesFor(kinds))
        }

    private val allSections: List<CardSection> by lazy { buildLetterSections(entries) }

    /**
     * 数据表类别顺序模式下某一筛选范围的分节：顺序同 [CardCategoryOrder]，
     * 空分类不会出现；空集表示全部卡片。
     */
    fun categorySectionsOf(kinds: Set<CardKind> = emptySet()): List<CardSection> =
        if (kinds.isEmpty() || CardKind.All in kinds) {
            allCategorySections
        } else {
            buildCategorySections(entriesFor(kinds, byCategory = true))
        }

    private val allCategorySections: List<CardSection> by lazy { buildCategorySections(categoryEntries) }

    /** 把拼音排好序的索引按首字母分桶，桶按 0 → A-Z → # 排。 */
    private fun buildLetterSections(source: List<IndexedCard>): List<CardSection> {
        val buckets = LinkedHashMap<String, MutableList<DefenseCard>>()
        source.forEach { entry ->
            buckets.getOrPut(entry.label) { mutableListOf() }.add(entry.card)
        }
        return buckets.entries
            .sortedBy { labelOrder(it.key) }
            .map { (label, sectionCards) -> CardSection(label, sectionCards) }
    }

    /** 把分类排好序的索引按所属分类分桶；桶的先后由排序索引决定，分类内保持排序后的次序。 */
    private fun buildCategorySections(source: List<IndexedCard>): List<CardSection> {
        val buckets = LinkedHashMap<String, MutableList<DefenseCard>>()
        source.forEach { entry ->
            buckets.getOrPut(entry.category) { mutableListOf() }.add(entry.card)
        }
        return buckets.map { (category, sectionCards) -> CardSection(category, sectionCards) }
    }

    /**
     * 按关键词过滤：
     * - 原文：任意形态名或 [DefenseCard.keywords] 包含输入（忽略大小写）；
     * - 拼音：任意形态名或关键字的紧凑拼音包含输入的紧凑形式，
     *   所以「小笼」命中原文、「xiaolong」命中拼音。
     *
     * [kinds] 指定时只在所选卡表里搜（多选），与顶栏的筛选保持一致；
     * [byCategory] 决定结果顺序：false 按拼音顺序（默认），true 按数据表类别顺序。
     */
    fun search(
        query: String,
        kinds: Set<CardKind> = emptySet(),
        byCategory: Boolean = false,
    ): List<DefenseCard> {
        val text = query.trim().lowercase(Locale.ROOT)
        if (text.isEmpty()) return emptyList()
        val compact = compactOf(text)
        return entriesFor(kinds, byCategory)
            .filter { entry ->
                entry.nameKeys.any { it.contains(text) } ||
                    (compact.isNotEmpty() && entry.pinyinKeys.any { it.contains(compact) })
            }
            .map { it.card }
    }

    /** 分节排序：0 在最前，# 在最后，中间是 A-Z。 */
    private fun labelOrder(label: String): Int = when (label) {
        LabelDigit -> -1
        LabelOther -> 26
        else -> label[0] - 'A'
    }
}

/**
 * 一张卡的排序与搜索索引。
 *
 * 拼音在构造时一次算完（按 1062 个形态名 + 关键字），之后搜索与排序都是纯字符串比较，
 * 输入时不会再有 ICU 开销。
 */
private class IndexedCard(val card: DefenseCard) {

    /** 详情库里的排序信息：所属分类取 `profile.category` 第一行，登记下标决定同分类内的顺序。 */
    private val detailEntry: CardCategoryOrder.DetailEntry? = CardCategoryOrder.detailEntryOf(card)

    /** 所属分类的展示顺序下标；未登记的分类排到最后。 */
    val categoryOrder: Int = CardCategoryOrder.orderOf(detailEntry?.category)

    /** 所属分类分组键（类别模式的分节标题）。 */
    val category: String = detailEntry?.category ?: CardCatalog.FallbackCategory

    /** 详情库登记下标；查不到详情卡时排到同分类最后。 */
    val detailRank: Int = detailEntry?.rank ?: Int.MAX_VALUE

    /** 原文键：全部形态名 + 额外关键词，小写。 */
    val nameKeys: List<String> = (card.forms.map { it.name } + card.keywords)
        .map { it.lowercase(Locale.ROOT) }
        .distinct()

    /** 拼音键：主名用卡片自带的读音纠正，其余文本交给 ICU。 */
    val pinyinKeys: List<String> =
        card.forms.mapIndexed { index, form ->
            pinyinOf(form.name, if (index == 0) card.pinyin else null)
        } + card.keywords.map { pinyinOf(it, null) }

    /** 排序键：主名拼音的大写紧凑形式；主名没有字母数字时为空串。 */
    val sortKey: String = pinyinOf(card.primaryName, card.pinyin).uppercase(Locale.ROOT)

    /** 拼音模式的分节标签：0、单个大写字母或 #。 */
    val label: String = when {
        sortKey.isEmpty() -> CardCatalog.LabelOther
        sortKey[0] in '0'..'9' -> CardCatalog.LabelDigit
        sortKey[0] in 'A'..'Z' -> sortKey[0].toString()
        else -> CardCatalog.LabelOther
    }
}

private const val LogTag = "CardCatalog"

/**
 * 汉字 → 无声调拼音的 ICU 转写器。
 *
 * `Han-Latin` 负责逐字转写（带声调），`Latin-ASCII` 把声调符号折叠掉；
 * TinyPinyin 之类的第三方库因此不再需要。平台实现（[createHanTransliterator]）
 * 保证返回的转写函数是线程安全的。
 */
private val hanToLatin: ((String) -> String)? by lazy {
    createHanTransliterator().also { created ->
        if (created == null) {
            Logs.w(LogTag, "ICU 拼音转写不可用，拼音排序与搜索将退化为原文比较")
        }
    }
}

/** 文本 → 小写紧凑拼音。主名可以带 [override] 直接返回，其余文本走 ICU。 */
private fun pinyinOf(text: String, override: String?): String {
    if (override != null) return compactOf(override)
    val transliterate = hanToLatin ?: return compactOf(text)
    return compactOf(transliterate(text))
}

/**
 * 归一化成「小写 + 只留字母数字」：空格、连字符、间隔号、声调符号全部去掉，
 * 这样「xiǎo lóng bāo」「xiao-long-bao」都会变成同一个键。
 */
private fun compactOf(text: String): String {
    val decomposed = Normalizer.normalize(text, Normalizer.Form.NFD)
    return buildString(decomposed.length) {
        decomposed.forEach { char ->
            when {
                // Latin-ASCII 被系统裁掉时声调会留在文本里，这里再兜一道。
                Character.getType(char) == Character.NON_SPACING_MARK.toInt() -> Unit
                char.isLetterOrDigit() -> append(char.lowercaseChar())
            }
        }
    }
}
