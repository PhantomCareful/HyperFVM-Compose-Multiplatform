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
    /** 开关是否可用；false 时界面固定禁用，也不参与任何计算（图鉴加成没有必要参与计算）。 */
    val switchEnabled: Boolean = true,
    /** 开关标题；null 用分组默认文案（图鉴「启用图鉴加成」）。 */
    val switchTitle: String? = null,
    /** 开关摘要；null 用默认文案「将自动计算出启用后的数据」。 */
    val switchSummary: String? = null,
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

/**
 * 「攻击间隔减少1.5秒」：雷电长棍面包的面包家族与神农氏神使的米其林雀烧都走这个句式。
 *
 * 只认这一种写法：技能描述写「攻速降低0.6秒」（米其林雀烧）这类同义句式，
 * 加成文本统一改写为「攻击间隔减少X秒」，不在这里扩正则。
 * 直接按秒减在星级表的攻击间隔行上；与图鉴「攻速提升X%」按帧折算不是一回事。
 */
private val AttackIntervalReductionPattern = Regex("""攻击间隔减少(\d+(?:\.\d+)?)秒""")

/** 「增幅倍率提升0.1」：食神谱（毛血旺、塔拉萨神使）与图鉴都走这个句式。 */
private val AmplifyBonusPattern = Regex("""增幅倍率提升(\d+(?:\.\d+)?)""")

/**
 * 「攻击力提升10%」：食神谱（水煮鱼、菲丽水、川香冒菜）都走这个句式；图鉴用同一套加成文案，
 * 以后出现攻击力图鉴时同样按归属落到图鉴那一段。
 *
 * 与「攻速提升5%」不是一回事：攻速不能直接乘在秒数上，要按帧算（见 [attackInterval]）。
 */
private val AttackScalePattern = Regex("""攻击力提升(\d+(?:\.\d+)?)%""")

/**
 * 「攻速提升5%」：只出现在图鉴里（如阿瑞斯神使、呆呆鸡、哈士奇、天秤座精灵、激光汪等）。
 *
 * 数值是百分比，落到计算里要除以 100 换成比例，再交给 [attackInterval] 按帧折算；
 * 多列攻击间隔技能（香肠、糖人马、激光汪）的每一列都适用。
 */
private val AttackSpeedPattern = Regex("""攻速提升(\d+(?:\.\d+)?)%""")

/**
 * 「火苗产量提升30%」：目前只出现在产火卡的太阳饼食神谱上。
 *
 * 数值是百分比，乘在产火单值上：先加真爱结晶与金卡援护的固定加值，再乘这一项
 * （见 [ProductionInputs]）。
 */
private val ProductionScalePattern = Regex("""火苗产量提升(\d+(?:\.\d+)?)%""")

/**
 * 「生产时间减少2秒」：同样是太阳饼的产火加成。
 *
 * 产火卡的「生产时间」就是星级表的产火间隔，按秒直接减；与攻速按帧折算不是一回事。
 */
private val FireRateReductionPattern = Regex("""生产时间减少(\d+(?:\.\d+)?)秒""")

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
    val collectionStyle = collectionSwitch
    collections.forEachIndexed { index, line ->
        val separator = line.indexOf(CollectionSeparator)
        add(
            CalculationSource(
                id = "collection-$index",
                group = CollectionSourceGroup,
                // 原文没有逗号时整句都当加成、条件留空，总比丢掉这句强。
                title = if (separator > 0) line.substring(0, separator) else line,
                summary = if (separator > 0) line.substring(separator + 1) else "",
                switchEnabled = collectionStyle?.enabled ?: true,
                switchTitle = collectionStyle?.switchTitle,
                switchSummary = collectionStyle?.switchSummary,
            ),
        )
    }
}

/**
 * 这张卡的「售后服务」是否有可调内容：页面右上角入口与导出图的售后服务列都按这一口径判断。
 *
 * 只看真实存在的计算项（食神谱 / 图鉴、品阶、结晶、独立开关、档位增幅、叠加增幅、
 * 金卡援护、副武器宝石、承载、拐槽）。品阶只在存在可调开关 / 滑杆时才算（[CardFusion.hasServiceItems]）：
 * 火炉菠萝面包的品阶攻击力行直接在品阶表里现算，售后服务不出品阶卡，不算这一项。
 * 副武器增伤宝石按 [affectsWeaponGemCalculation] 判定：会走攻击力公式的卡（有攻击路线、
 * 固定形态攻击力、融合物理伤害行或按公式现算的品阶行）都能在售后服务里调房主 / 房客副武器。
 * [affectsAttackCalculation] 这类公式小抄只是已有计算项之后的附加提示，
 * 不能单独作为有售后服务的依据——像艾草粑粑只登记为反弹增幅卡，本身一项能调的都没有；
 * 拐卡的档位增幅只在长按嵌套的售后服务里出现（[crossRowBoost] 不带 [CardCrossRowBoost.attackMultiplier]），
 * 自卡这里同样不算。
 */
internal fun DefenseCard.hasCalculationItems(sources: List<CalculationSource>): Boolean =
    sources.isNotEmpty() || fusion?.hasServiceItems == true || crystal != null || amplifyToggle != null ||
        stackAmplify != null || crossRowBoost?.attackMultiplier != null ||
        goldenSupport != null || affectsWeaponGemCalculation || carry != null || amplifierSlots.isNotEmpty()

/**
 * 「参与计算」里勾选出来的加成。
 *
 * 能落到界面上的有九类：体力倍率（基础资料的属性卡与星级表的体力行）、冷却时间减免
 * （基础资料的属性卡、星级表的冷却时间行与技能表）、攻击间隔减免（直接减星级表的攻击间隔行）、增幅倍率加值
 * （「各种数据」的倍率表）、两段攻击力倍率（食神谱一段、图鉴一段，乘在「各种数据」里
 * 新加的攻击力计算表上）、攻速加成（「各种数据」技能表里的攻击间隔列，按帧折算）、
 * 以及两段产火加成（火苗产量倍率乘在产火单值上、生产时间减免直接减星级表的产火间隔行）。
 *
 * 两段攻击力倍率必须分开存：游戏内的公式是先乘食神谱再乘图鉴，每一步都向下取整，
 * 合并成一个倍率会差出几点。攻速同理：每条来源单独取整（见 [attackInterval]）。
 */
internal class CalculationBonus(
    /** 体力倍率：「体力提升20%」→ 1.2；乘出来的体力结果向下取整。 */
    val healthScale: Double = 1.0,
    /** 冷却时间减免秒数：「冷却时间减少1秒」→ 1.0。 */
    val cooldownReduction: Double = 0.0,
    /** 攻击间隔减免秒数：「攻击间隔减少1.5秒」→ 1.5，从星级表的攻击间隔行减去。 */
    val attackIntervalReduction: Double = 0.0,
    /** 增幅倍率加值：「增幅倍率提升0.1」→ 0.1，直接加在倍率表每一格上。 */
    val amplify: Double = 0.0,
    /** 食神谱的攻击力倍率：「攻击力提升10%」→ 1.1，乘在攻击力公式的食神谱一段。 */
    val cookeryAttack: Double = 1.0,
    /** 图鉴的攻击力倍率：「攻击力提升5%」→ 1.05，乘在攻击力公式的图鉴一段。 */
    val collectionAttack: Double = 1.0,
    /**
     * 攻速加成：每条来源一个比例（「攻速提升5%」→ 0.05），按出现顺序排。
     *
     * 不能合并成一个比例：游戏按帧算缩减量、每一条都要向下取整，
     * 两条 5% 分开算与合并成 10% 会差出 1 帧（19 帧时 0.95 取整两次都是 0，
     * 合并成 1.9 则缩减 1 帧）。
     */
    val attackSpeeds: List<Double> = emptyList(),
    /** 产火单值倍率：「火苗产量提升25%」→ 1.25，乘在加了结晶 / 援护的单值上。 */
    val productionScale: Double = 1.0,
    /** 产火间隔减免秒数：「生产时间减少2秒」→ 2.0，从星级表的产火间隔行减去。 */
    val fireRateReduction: Double = 0.0,
) {
    /** 没有任何加成时不必重算，界面直接展示原文。 */
    val active: Boolean
        get() = healthScale != 1.0 || cooldownReduction != 0.0 || attackIntervalReduction != 0.0 ||
            amplify != 0.0 || cookeryAttack != 1.0 || collectionAttack != 1.0 ||
            attackSpeeds.isNotEmpty() || productionScale != 1.0 || fireRateReduction != 0.0

    /**
     * 把一条加成原文里的效果叠进来；这句解析不出相关效果时原样返回。
     *
     * [group] 是这条原文的归属（[CookerySourceGroup] / [CollectionSourceGroup]）：
     * 同一句「攻击力提升」落到攻击力公式的不同乘位上，只看原文区分不出来。
     */
    fun plus(effect: String, group: String): CalculationBonus {
        val health = HealthScalePattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val cooldown = CooldownReductionPattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val interval = AttackIntervalReductionPattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val amplify = AmplifyBonusPattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val attack = AttackScalePattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val speed = AttackSpeedPattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val production = ProductionScalePattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        val fireRate = FireRateReductionPattern.find(effect)?.groupValues?.get(1)?.toDoubleOrNull()
        if (health == null && cooldown == null && interval == null && amplify == null && attack == null &&
            speed == null && production == null && fireRate == null
        ) {
            return this
        }
        val attackScale = 1.0 + (attack ?: 0.0) / 100.0
        return CalculationBonus(
            // 多条「体力提升」按叠乘处理：这条卡集里还没出现过同卡两条体力加成，先立个口径。
            healthScale = healthScale * (1.0 + (health ?: 0.0) / 100.0),
            cooldownReduction = cooldownReduction + (cooldown ?: 0.0),
            attackIntervalReduction = attackIntervalReduction + (interval ?: 0.0),
            // 多条「增幅倍率提升」按加法叠加：0.1 + 0.05 就是 +0.15。
            amplify = this.amplify + (amplify ?: 0.0),
            cookeryAttack = if (group == CookerySourceGroup) cookeryAttack * attackScale else cookeryAttack,
            collectionAttack = if (group == CollectionSourceGroup) collectionAttack * attackScale else collectionAttack,
            attackSpeeds = if (speed == null) attackSpeeds else attackSpeeds + speed / 100.0,
            // 火苗产量是产火卡自己的口径：多条「火苗产量提升」按叠乘处理，与体力同一套口径。
            productionScale = productionScale * (1.0 + (production ?: 0.0) / 100.0),
            fireRateReduction = fireRateReduction + (fireRate ?: 0.0),
        )
    }
}

/** 游戏的帧率：20 帧 / 秒，攻速必须换到帧上算。 */
private const val FramesPerSecond = 20.0

/**
 * 把一条攻击间隔（秒）按攻速加成折算成新的攻击间隔。
 *
 * 攻速不能直接乘在秒数上：先把秒换成帧（游戏是 20 帧 / 秒），再按每一条加成算
 * 「帧数缩减量」，逐条从帧数里减去，最后换回秒。缩减量向下取整——不足 1 帧的加成
 * 不生效（19 帧的 5% 是 0.95 帧，取整后为 0）。
 *
 * 多条加成逐条取整而不是先合并比例：每一步计算都要向下取整。
 * 数据里的攻速都是 0.05 秒的倍数，换算下来本来就是整帧，取整只兜住浮点尾巴。
 */
internal fun attackInterval(seconds: Double, attackSpeeds: List<Double>): Double {
    if (attackSpeeds.isEmpty()) return seconds
    var frames = floor(seconds * FramesPerSecond + 1e-9)
    attackSpeeds.forEach { speed -> frames -= floor(frames * speed + 1e-9) }
    return frames / FramesPerSecond
}

/** 这一条计算项（标题或摘要）里有没有参与计算的攻速加成。 */
internal val CalculationSource.hasAttackSpeed: Boolean
    get() = AttackSpeedPattern.containsMatchIn(title) || AttackSpeedPattern.containsMatchIn(summary)

/**
 * 这一条计算项有没有能落进攻击力计算的加成：攻击力提升（食神谱 / 图鉴）或增幅倍率提升。
 *
 * 从另一张卡（拐 / 承载）的售后服务里调出来时只列这些条目：体力、冷却、攻速这类
 * 加成不影响攻击力，在那一层弹层里没有可调的意义。
 */
internal val CalculationSource.affectsAttack: Boolean
    get() = AttackScalePattern.containsMatchIn(title) || AttackScalePattern.containsMatchIn(summary) ||
        AmplifyBonusPattern.containsMatchIn(title) || AmplifyBonusPattern.containsMatchIn(summary)

/**
 * 统计所有打开（在 [enabled] 里）的条目带来的 [CalculationBonus]。
 *
 * 加成可能落在标题或摘要里（食神谱的效果在摘要，图鉴的加成在标题），两段都扫一遍；
 * 解析不出这几类效果的条目由 [CalculationBonus.plus] 直接跳过。
 * 开关已禁用（[CalculationSource.switchEnabled] 为 false）的条目不参与计算，
 * 即便旧存档里还留着勾选状态。
 */
internal fun List<CalculationSource>.calculationBonus(enabled: Set<String>): CalculationBonus =
    fold(CalculationBonus()) { bonus, source ->
        if (source.switchEnabled && source.id in enabled) {
            bonus.plus(source.title, source.group).plus(source.summary, source.group)
        } else {
            bonus
        }
    }

/** 体力是「50/250/250」这种逐形态的写法：数字段逐个乘，乘完向下取整，非数字段原样保留。 */
internal fun String.applyHealthScale(scale: Double): String {
    if (scale == 1.0) return this
    return split('/').joinToString("/") { part ->
        val value = part.trim().toDoubleOrNull()
        if (value == null) part else formatAmount(floor(value * scale + 1e-9))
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
