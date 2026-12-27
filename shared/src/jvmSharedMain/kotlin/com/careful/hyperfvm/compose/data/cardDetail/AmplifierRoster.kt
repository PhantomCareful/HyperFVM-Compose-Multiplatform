package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 增幅名单的自动推导：卡详情页「相关卡片」里的入口与增幅名单页的数据。
 *
 * Java 版靠 `corresponding_auxiliary_card_name` 一列手工维护每张卡的增幅入口，
 * 再手工维护十份增幅名单。这里不再维护任何名单，全部从现有数据正向 / 反向推导：
 * - 正向：每张卡自己的 [DefenseCard.amplifierSlots] 声明了它吃哪些拐卡与形态限定，
 *   按它就能得到这张卡在相关卡片区要列出的入口；
 * - 反向：把全部卡的槽位候选按拐卡 / 类别归拢，就能得到拐卡或某类增幅卡的完整名单。
 *
 * 入口粒度：
 * - 槽位候选正好是 [AmplifierCards] 的整组（平射 / 投掷 / 五向 / 固定轨迹 / 产能）→
 *   出一个整类入口（「平射增幅卡」等）；该组的每张拐卡自己还各有一条
 *   「查看此卡片的增幅名单」入口，指向同一份整类名单；
 * - 逐个指定的拐卡（追踪 / 喷壶，以及多向 / 8 方向卡只吃部分五向卡的槽位）→
 *   每张拐卡各出一个单卡入口（标题用拐卡主名）；
 * - 全能增幅与反弹增伤几乎挂满所有攻击卡，不属于「增幅名单」的范畴，不进任何入口与名单；
 * - 自己就是增幅卡的页末尾追加「查看此卡片的增幅名单」（能量喵同时属于平射与投掷，
 *   按类别各出一条并带上类别名）。
 *
 * 形态限定（塔利亚四转起、丰饶神三转起、龙须面仅二转等）与固定倍率（防萤草灯笼
 * 二转 ×1.3）不写进摘要，而是拆成独立的第二行气泡标签（[Entry.tags] 与名单页的
 * [ListedAmplifier.tags] / [ListedTarget.tags]），文案直接取 [AmplifierRef.forms] /
 * [AmplifierRef.fixedValue] 自动生成，不在每页手工写注释。
 */
internal object AmplifierRoster {

    /**
     * 卡详情页「相关卡片」区的一条增幅名单入口。
     *
     * @param key 路由 key（`Route.AmplifierRoster` 只存它），[page] 凭它取回完整名单。
     * @param title 入口标题：整类入口写类别（「平射增幅卡」），单卡入口写拐卡主名
     *   （「塔利亚神使」），拐卡自身入口写「查看此卡片的增幅名单」。
     * @param summary 入口摘要：整类 / 单卡入口固定写「此类卡片增幅本卡片」（限定不写在这里，
     *   见 [tags]），拐卡自身入口写「点击跳转」。
     * @param image 右侧代表形态卡图；null 表示拐卡自身入口，界面用右箭头。
     * @param tags 气泡标签（「四转及以上形态」「固定 ×1.3」）：标题已是拐卡名，文案不再带卡名；
     *   不限形态且无固定倍率时为空。
     */
    class Entry(
        val key: String,
        val title: String,
        val summary: String,
        val image: String?,
        val tags: List<String>,
    )

    /** 名单页「增幅卡」区的一张增幅卡；[tags] 是这张拐卡整体受限时的第二行气泡标签，不限时为空。 */
    class ListedAmplifier(val card: DefenseCard, val tags: List<String>)

    /** 名单页「增幅名单」区的一张被增幅卡；[tags] 是它对本页增幅卡的限定气泡标签，不限时为空。 */
    class ListedTarget(val card: DefenseCard, val tags: List<String>)

    /** 一份完整的增幅名单页数据：顶部「增幅卡」区 + 下方「增幅名单」区。 */
    class Page(
        val title: String,
        val amplifiers: List<ListedAmplifier>,
        val targets: List<ListedTarget>,
    )

    /** 整类 / 单卡入口与卡片页目标行的公共摘要；限定说明另见各自的 tags。 */
    private const val AmplifiesSummary = "此类卡片增幅本卡片"

    /** 拐卡自身入口的摘要。 */
    private const val SelfSummary = "点击跳转"

    /** 整类名单的路由 key 前缀，后面跟 [AmplifierCategory.name]。 */
    private const val CategoryKeyPrefix = "category/"

    /** 单卡名单（拐卡自身）的路由 key 前缀，后面跟拐卡 id。 */
    private const val CardKeyPrefix = "card/"

    /** 不属于「增幅名单」范畴的类别：全能增幅与反弹增伤几乎挂满所有攻击卡，不进任何入口与名单。 */
    private val ExcludedCategories = setOf(AmplifierCategory.Universal, AmplifierCategory.Rebound)

    /**
     * 卡详情页「相关卡片」区要展示的增幅名单入口：按槽位顺序列出整类 / 单卡入口，
     * 自己就是增幅卡时在末尾追加自身入口。
     */
    fun entriesOf(card: DefenseCard): List<Entry> {
        val pending = LinkedHashMap<String, PendingEntry>()
        card.amplifierSlots.forEach { slot ->
            // 合并槽（盖亚神使 / 导弹蛇的投掷&追踪）按候选自己的类别拆开：投掷整类一条、追踪逐卡各一条。
            slot.candidates
                .filter { it.category !in ExcludedCategories }
                .groupBy { it.category }
                .forEach { (category, refs) ->
                    val group = AmplifierCards.of(category)
                    if (group.isNotEmpty() && refs.map { it.cardId }.toSet() == group.map { it.id }.toSet()) {
                        val key = categoryKey(category)
                        pending.getOrPut(key) { PendingEntry.Category(category) }.refs += refs
                    } else {
                        refs.mapNotNull { ref -> CardLibrary.cardOf(ref.cardId)?.let { it to ref } }
                            .forEach { (amp, ref) ->
                                val key = cardKey(amp.id)
                                pending.getOrPut(key) { PendingEntry.Card(amp) }.refs += ref
                            }
                    }
                }
        }
        val entries = pending.entries.map { (_, item) ->
            when (item) {
                is PendingEntry.Category -> categoryEntry(item.category, item.refs)
                is PendingEntry.Card -> cardEntry(item.card, item.refs)
            }
        }.toMutableList()

        // 自己就是增幅卡：列出它能作为拐卡用到的全部类别（按类别枚举顺序）。
        val selfCategories = referencesByAmplifier[card.id].orEmpty()
            .map { it.ref.category }
            .filter { it !in ExcludedCategories }
            .distinct()
            .sortedBy { it.ordinal }
        // 用一份已用 key 集合同时挡住「槽位已有同名入口」与「多个无分组类别共用一份单卡名单」的重复。
        val usedKeys = pending.keys.toMutableSet()
        selfCategories.forEach { category ->
            // 分在整类名单里的拐卡直接指向整类名单；追踪 / 喷壶这类没有统一分组的拐卡各自一份单卡名单。
            val key = if (AmplifierCards.of(category).any { it === card }) {
                categoryKey(category)
            } else {
                cardKey(card.id)
            }
            if (!usedKeys.add(key)) return@forEach
            entries += Entry(
                key = key,
                title = if (selfCategories.size > 1) {
                    "查看此卡片的${category.label.removeSuffix("增幅")}增幅名单"
                } else {
                    "查看此卡片的增幅名单"
                },
                summary = SelfSummary,
                image = null,
                tags = emptyList(),
            )
        }
        return entries
    }

    /** 按路由 key 取完整的增幅名单页；key 不认识或名单为空时返回 null。 */
    fun page(key: String): Page? = when {
        key.startsWith(CategoryKeyPrefix) -> categoryPageOf(key.removePrefix(CategoryKeyPrefix))
        key.startsWith(CardKeyPrefix) -> cardPageOf(key.removePrefix(CardKeyPrefix))
        else -> null
    }

    /**
     * 整类名单页：顶部「增幅卡」区是该类别的全部增幅卡（[AmplifierCards.of]），
     * 下方「增幅名单」区是全库所有在槽位里列出该类别候选的被增幅卡。
     *
     * 被增幅卡行的限定标签带上拐卡主名（「塔利亚神使 · 四转及以上形态」）：
     * 整类页里有多张拐卡，标签必须说清限定是谁的。
     */
    private fun categoryPageOf(name: String): Page? {
        val category = AmplifierCategory.entries.firstOrNull { it.name == name } ?: return null
        if (category in ExcludedCategories) return null
        val refs = referencesByCategory[category].orEmpty()
        if (refs.isEmpty()) return null
        val refsByAmp = refs.groupBy { it.ampCard.id }
        val amplifiers = AmplifierCards.of(category).map { amp ->
            ListedAmplifier(amp, blanketTags(amp, refsByAmp[amp.id].orEmpty().map { it.ref }))
        }
        val targets = refs.groupBy { it.target.id }.values.map { group ->
            val target = group.first().target
            val tags = group.flatMap { ref ->
                restrictionNotes(ref.ampCard, ref.ref).map { "${ref.ampCard.primaryName} · $it" }
            }.distinct()
            ListedTarget(target, tags)
        }
        return Page(
            title = "${category.label}卡",
            amplifiers = amplifiers,
            targets = targets,
        )
    }

    /**
     * 单卡名单页（拐卡自身）：顶部「增幅卡」区只有这一张拐卡，
     * 下方「增幅名单」区是所有把它列进槽位候选的被增幅卡。
     *
     * 整页只有这一张拐卡，被增幅卡行的限定标签不再重复卡名（直接写「四转及以上形态」）。
     */
    private fun cardPageOf(cardId: String): Page? {
        val amp = CardLibrary.cardOf(cardId) ?: return null
        val refs = referencesByAmplifier[amp.id].orEmpty().filter { it.ref.category !in ExcludedCategories }
        if (refs.isEmpty()) return null
        val targets = refs.groupBy { it.target.id }.values.map { group ->
            val target = group.first().target
            val notes = group.map { ref -> restrictionNotes(amp, ref.ref) }
            // 同一张被增幅卡只要有一条引用不限形态 / 无固定倍率，就不算受限，标签留空。
            val tags = if (notes.any { it.isEmpty() }) emptyList() else notes.flatten().distinct()
            ListedTarget(target, tags)
        }
        return Page(
            title = "${amp.primaryName}增幅名单",
            amplifiers = listOf(ListedAmplifier(amp, blanketTags(amp, refs.map { it.ref }))),
            targets = targets,
        )
    }

    /** 整类入口：代表卡优先取不限形态、无固定倍率的候选（产能组因此取炎焱兔而不是防萤草灯笼）。 */
    private fun categoryEntry(category: AmplifierCategory, refs: List<AmplifierRef>): Entry {
        val pairs = refs.mapNotNull { ref -> CardLibrary.cardOf(ref.cardId)?.let { it to ref } }
        val representative = pairs.firstOrNull { (amp, ref) -> restrictionNotes(amp, ref).isEmpty() }?.first
            ?: AmplifierCards.of(category).firstOrNull()
        return Entry(
            key = categoryKey(category),
            title = "${category.label}卡",
            summary = AmplifiesSummary,
            image = representative?.forms?.firstOrNull()?.image,
            tags = restrictionsOf(pairs),
        )
    }

    /** 单卡入口：全部引用都限定了形态 / 固定倍率时才出标签，缩略图取第一个允许形态的卡图（如塔利亚取四转图）。 */
    private fun cardEntry(amp: DefenseCard, refs: List<AmplifierRef>): Entry {
        val notes = refs.map { ref -> restrictionNotes(amp, ref) }
        val unrestricted = notes.any { it.isEmpty() }
        val image = if (unrestricted) {
            amp.forms.first().image
        } else {
            val formIndex = refs.firstNotNullOfOrNull { ref -> ref.allowedFormIndices(amp).minOrNull() } ?: 0
            amp.forms.getOrNull(formIndex)?.image ?: amp.forms.first().image
        }
        return Entry(
            key = cardKey(amp.id),
            title = amp.primaryName,
            summary = AmplifiesSummary,
            image = image,
            tags = if (unrestricted) emptyList() else notes.flatten().distinct(),
        )
    }

    /**
     * 一组「拐卡 + 引用」整体受限时的标签：只要有一条不限形态且无固定倍率就返回空表，
     * 否则把全部限定合并去重。
     */
    private fun restrictionsOf(pairs: List<Pair<DefenseCard, AmplifierRef>>): List<String> {
        if (pairs.isEmpty()) return emptyList()
        val notes = pairs.map { (amp, ref) -> restrictionNotes(amp, ref) }
        if (notes.any { it.isEmpty() }) return emptyList()
        return notes.flatten().distinct()
    }

    /** 名单页「增幅卡」区一行的限定标签：该拐卡在本页的所有引用都受限时才显示。 */
    private fun blanketTags(amp: DefenseCard, refs: List<AmplifierRef>): List<String> =
        restrictionsOf(refs.map { amp to it })

    /**
     * 一条引用的限定标签：「四转及以上形态」「仅二转形态」「固定 ×1.3」；
     * 不限形态且无固定倍率时返回空表。
     */
    private fun restrictionNotes(amp: DefenseCard, ref: AmplifierRef): List<String> = listOfNotNull(
        amplifierFormLimitLabel(amp, ref.forms),
        ref.fixedValue?.let { "固定 ×${formatStatNumber(it)}" },
    )

    private fun categoryKey(category: AmplifierCategory): String = "$CategoryKeyPrefix${category.name}"

    private fun cardKey(cardId: String): String = "$CardKeyPrefix$cardId"

    /** 待生成的入口：同一 key 的引用合并到一起，保持第一次出现的顺序。 */
    private sealed interface PendingEntry {
        val refs: MutableList<AmplifierRef>

        class Category(val category: AmplifierCategory) : PendingEntry {
            override val refs: MutableList<AmplifierRef> = mutableListOf()
        }

        class Card(val card: DefenseCard) : PendingEntry {
            override val refs: MutableList<AmplifierRef> = mutableListOf()
        }
    }

    /** 一条「某张被增幅卡吃某个槽位候选」的反查记录。 */
    private class Reference(
        val target: DefenseCard,
        val ampCard: DefenseCard,
        val ref: AmplifierRef,
    )

    /** 全库反查表：遍历 [CardLibrary.cards] 与各卡的 amplifierSlots 得到，只算一次。 */
    private val references: List<Reference> by lazy {
        CardLibrary.cards.flatMap { target ->
            target.amplifierSlots.flatMap { slot ->
                slot.candidates.mapNotNull { ref ->
                    val ampCard = CardLibrary.cardOf(ref.cardId) ?: return@mapNotNull null
                    Reference(target, ampCard, ref)
                }
            }
        }
    }

    /** 拐卡 id → 吃这张拐卡的全部引用（保持 [CardLibrary.cards] 顺序）。 */
    private val referencesByAmplifier: Map<String, List<Reference>> by lazy {
        references.groupBy { it.ampCard.id }
    }

    /** 类别 → 吃这一类的全部引用（保持 [CardLibrary.cards] 顺序）。 */
    private val referencesByCategory: Map<AmplifierCategory, List<Reference>> by lazy {
        references.groupBy { it.ref.category }
    }
}

/**
 * 拐卡形态限定的文案（「四转及以上形态」「仅二转形态」）；不限形态时返回 null。
 *
 * [forms] 是 [AmplifierRef.forms]（允许生效的拐卡形态下标，空表示全部形态）。
 * 只允许一个形态写「仅X形态」；允许的形态连到最后一个形态写「X及以上形态」；
 * 其余情况逐阶段列出（「三转、四转形态」）。
 */
private fun amplifierFormLimitLabel(card: DefenseCard, forms: List<Int>): String? {
    if (forms.isEmpty()) return null
    val allowed = forms.filter { it in card.forms.indices }.distinct().sorted()
    if (allowed.isEmpty()) return null
    val all = card.forms.indices.toList()
    if (allowed == all) return null
    val firstStage = card.forms[allowed.first()].stage.label
    if (allowed.size == 1) return "仅${firstStage}形态"
    if (allowed == (allowed.first()..all.last()).toList()) return "${firstStage}及以上形态"
    return card.forms.filterIndexed { index, _ -> index in allowed }
        .joinToString("、") { it.stage.label } + "形态"
}
