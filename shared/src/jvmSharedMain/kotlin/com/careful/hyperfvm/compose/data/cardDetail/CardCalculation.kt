package com.careful.hyperfvm.compose.data.cardDetail

import kotlin.math.floor
import kotlin.math.round

/**
 * 「参与计算」列表里的一项。
 *
 * 目前只有食神谱与图鉴加成两类：增幅卡不会被别的增幅卡增幅，所以这里不放增幅来源；
 * 星级 / 品阶 / 技能是这张卡自己的主数据，不进这张列表。
 * 每一项带一个开关，默认全关；打开的项才参与「各种数据」与基础资料里的计算。
 */
internal class CalculationSource(
    /** 稳定 id，同时充当开关的 key：同名食神谱、同款图鉴都可能在一张卡上出现两次。 */
    val id: String,
    /** 分组名（「食神谱」「图鉴加成」），弹层里按它分卡展示。 */
    val group: String,
    /** 一项的标题：食神谱名 / 图鉴的加成（如「增幅倍率提升0.1」）。 */
    val title: String,
    /** 这一条的补充说明：食神谱效果 / 图鉴的激活条件（如「星座卡收集点≥42可激活」）；没有时为空串。 */
    val summary: String,
    /** 行尾缩略图的图片 id：食神谱带自己的卡图；图鉴没有图，为空串。 */
    val image: String = "",
)

/** 分组名：食神谱先列，品阶小节插在它后面，图鉴加成在最后。 */
internal const val CookerySourceGroup = "食神谱"
internal const val CollectionSourceGroup = "图鉴加成"

/** 图鉴新版是「增幅倍率提升0.1，星座卡收集点≥42可激活」：中文逗号前是加成，后是激活条件。 */
private const val CollectionSeparator = '，'

/** 食神谱的加成是固定句式：「体力提升20%」，数字允许小数。 */
private val HealthScalePattern = Regex("""体力提升(\d+(?:\.\d+)?)%""")

/** 「冷却时间减少1秒」；原文里是中文量词，数字允许小数。 */
private val CooldownReductionPattern = Regex("""冷却时间减少(\d+(?:\.\d+)?)秒""")

/** 「增幅倍率提升0.1」：食神谱（毛血旺、塔拉萨神使）与图鉴都走这个句式。 */
private val AmplifyBonusPattern = Regex("""增幅倍率提升(\d+(?:\.\d+)?)""")

/**
 * 「攻击力提升10%」：食神谱（水煮鱼、菲丽水、川香冒菜）与图鉴（阿瑞斯神使）都走这个句式。
 *
 * 与「攻速提升5%」不是一回事：攻速没有落地计算，不归这条正则管。
 */
private val AttackScalePattern = Regex("""攻击力提升(\d+(?:\.\d+)?)%""")

/**
 * 这张卡「参与计算」的全部条目：食神谱一条一项，图鉴一行一项。
 *
 * 顺序与基础资料版块一致：先食神谱，后图鉴。
 */
internal fun DefenseCard.calculationSources(): List<CalculationSource> = buildList {
    cookeries.forEachIndexed { index, cookery ->
        add(
            CalculationSource(
                id = "cookery-$index",
                group = CookerySourceGroup,
                title = cookery.name,
                summary = cookery.effect,
                image = cookery.image,
            ),
        )
    }
    collections.forEachIndexed { index, line ->
        val separator = line.indexOf(CollectionSeparator)
        add(
            CalculationSource(
                id = "collection-$index",
                group = CollectionSourceGroup,
                // 原文没有逗号时整句都当加成、条件留空，总比丢掉这句强。
                title = if (separator > 0) line.substring(0, separator) else line,
                summary = if (separator > 0) line.substring(separator + 1) else "",
            ),
        )
    }
}

/**
 * 「参与计算」里勾选出来的加成。
 *
 * 能落到界面上的有五类：体力倍率（基础资料的属性卡与星级表的体力行）、冷却时间减免
 * （基础资料的属性卡与技能表）、增幅倍率加值（「各种数据」的倍率表），以及两段攻击力倍率
 * （食神谱一段、图鉴一段，乘在「各种数据」里新加的攻击力计算表上）。
 *
 * 两段攻击力倍率必须分开存：游戏内的公式是先乘食神谱再乘图鉴，每一步都向下取整，
 * 合并成一个倍率会差出几点。
 */
internal class CalculationBonus(
    /** 体力倍率：「体力提升20%」→ 1.2。 */
    val healthScale: Double = 1.0,
    /** 冷却时间减免秒数：「冷却时间减少1秒」→ 1.0。 */
    val cooldownReduction: Double = 0.0,
    /** 增幅倍率加值：「增幅倍率提升0.1」→ 0.1，直接加在倍率表每一格上。 */
    val amplify: Double = 0.0,
    /** 食神谱的攻击力倍率：「攻击力提升10%」→ 1.1，乘在攻击力公式的食神谱一段。 */
    val cookeryAttack: Double = 1.0,
    /** 图鉴的攻击力倍率：「攻击力提升5%」→ 1.05，乘在攻击力公式的图鉴一段。 */
    val collectionAttack: Double = 1.0,
) {
    /** 没有任何加成时不必重算，界面直接展示原文。 */
    val active: Boolean
        get() = healthScale != 1.0 || cooldownReduction != 0.0 || amplify != 0.0 ||
            cookeryAttack != 1.0 || collectionAttack != 1.0

    /**
     * 把一条加成原文里的效果叠进来；这句解析不出相关效果时原样返回。
     *
     * [group] 是这条原文的归属（[CookerySourceGroup] / [CollectionSourceGroup]）：
     * 同一句「攻击力提升」落到攻击力公式的不同乘位上，只看原文区分不出来。
     */
    fun plus(effect: String, group: String): CalculationBonus {
        val health = HealthScalePattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val cooldown = CooldownReductionPattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val amplify = AmplifyBonusPattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val attack = AttackScalePattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        if (health == null && cooldown == null && amplify == null && attack == null) return this
        val attackScale = 1.0 + (attack ?: 0.0) / 100.0
        return CalculationBonus(
            // 多条「体力提升」按叠乘处理：这条卡集里还没出现过同卡两条体力加成，先立个口径。
            healthScale = healthScale * (1.0 + (health ?: 0.0) / 100.0),
            cooldownReduction = cooldownReduction + (cooldown ?: 0.0),
            // 多条「增幅倍率提升」按加法叠加：0.1 + 0.05 就是 +0.15。
            amplify = this.amplify + (amplify ?: 0.0),
            cookeryAttack = if (group == CookerySourceGroup) cookeryAttack * attackScale else cookeryAttack,
            collectionAttack = if (group == CollectionSourceGroup) collectionAttack * attackScale else collectionAttack,
        )
    }
}

/**
 * 统计所有打开（在 [enabled] 里）的条目带来的 [CalculationBonus]。
 *
 * 加成可能落在标题或摘要里（食神谱的效果在摘要，图鉴的加成在标题），两段都扫一遍；
 * 解析不出这几类效果的条目由 [CalculationBonus.plus] 直接跳过。
 */
internal fun List<CalculationSource>.calculationBonus(enabled: Set<String>): CalculationBonus =
    fold(CalculationBonus()) { bonus, source ->
        if (source.id in enabled) bonus.plus(source.title, source.group).plus(source.summary, source.group) else bonus
    }

/** 体力是「50/250/250」这种逐形态的写法：数字段逐个乘，非数字段原样保留。 */
internal fun String.applyHealthScale(scale: Double): String {
    if (scale == 1.0) return this
    return split('/').joinToString("/") { part ->
        val value = part.trim().toDoubleOrNull()
        if (value == null) part else formatAmount(value * scale)
    }
}

/** 冷却时间只有一个数字（「7」）；「可强化」这类文字原样保留，减到 0 就停在 0。 */
internal fun String.applyCooldownReduction(seconds: Double): String {
    if (seconds == 0.0) return this
    val value = trim().toDoubleOrNull() ?: return this
    return formatAmount((value - seconds).coerceAtLeast(0.0))
}

/** 保留两位小数，整数去掉小数点：60.0 → "60"、6.5 → "6.5"。 */
private fun formatAmount(value: Double): String {
    val rounded = round(value * 100) / 100
    return if (rounded == floor(rounded)) rounded.toLong().toString() else rounded.toString()
}

/**
 * 表格与附加倍率的数字：保留至多三位小数再收口。
 *
 * 加上「提升0.1」这类小数后 double 会带出 1.7999999999999998 这种尾巴，
 * 统一按三位小数收口（卡表里的小数最多三位）；整数去掉小数点。
 */
internal fun formatStatNumber(value: Double): String {
    val rounded = round(value * 1000) / 1000
    return if (rounded == floor(rounded)) rounded.toLong().toString() else rounded.toString()
}

/**
 * 体力展示值里任一段不是 50（基准值）就算特殊，对应卡片用强调底色。
 *
 * 体力是多形态用「/」连起来的（如「50/250」），只要有一段不是 50 就算偏离——
 * 火盆不转 50、二转 250，转职后体力翻了五倍，这种卡就该被指出来。
 */
internal fun String.isSpecialHealth(): Boolean =
    split('/').any { it.trim().toDoubleOrNull() != 50.0 }

/** 冷却展示值不是 7 秒（基准值）就算特殊；「可强化」这类转不成数字的同样算。 */
internal fun String.isSpecialCooldown(): Boolean = trim().toDoubleOrNull() != 7.0

/**
 * 倍率加成与强制归零。
 *
 * 0 表示这一格已经被上限修正过（如 16 星），不再往上叠加成，保持 0；
 * 加成后超过 [cap] 的格子同样按 0 展示（火盆 3.2 / 3.52、金牛座 6 / 7.2001）。
 * [cap] 为 null 表示这一行没有上限规则。
 */
internal fun amplified(value: Double, bonus: Double, cap: Double?): Double {
    if (value == 0.0) return 0.0
    val result = value + bonus
    return if (cap != null && result > cap) 0.0 else result
}
