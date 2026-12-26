package com.careful.hyperfvm.compose.data.cardDetail

/** 等级档数：0~15 级共 16 档（数据表第一格「无宝石」基准不在其中）。 */
private const val WeaponGemLevelCount = 16

/** 最高等级。 */
private const val WeaponGemMaxLevel = WeaponGemLevelCount - 1

/**
 * 副武器增伤宝石：0~15 级的攻击增幅，以及带外圈衰减的宝石放在外圈时的增幅。
 *
 * 数值来自武器数据表的「攻击增幅」行（`WeaponGemData`）：表格第一格是「无宝石」基准（0），
 * 后面 16 格是 0~15 级，这里的 [inner] / [outer] 只存 0~15 级这 16 格。
 * 外圈只在 5×5 范围有衰减的宝石上存在：永恒之源、神护之眼外圈统一 ×0.5；
 * 玫瑰之护外圈 0~10 级 ×0.5、11 级起 ×0.75；玫瑰之心（5×7）与泡椒宝石（无衰减）没有外圈。
 */
internal enum class WeaponGemKind(
    /** 宝石名（如「永恒之源」）。 */
    val gemName: String,
    /** 宝石图 id：数据表里增伤宝石都是 0x14 低清图。 */
    val image: String,
    /** 内圈 0~15 级的攻击增幅（0.05 即 +5%）。 */
    val inner: List<Double>,
    /** 外圈 0~15 级的攻击增幅；null 表示没有外圈衰减。 */
    val outer: List<Double>? = null,
    /** 外圈规则说明（外圈开关的摘要）；没有外圈时为 null。 */
    val outerSummary: String? = null,
) {
    SourceOfEternal(
        gemName = "永恒之源",
        image = "x14838010",
        inner = listOf(
            0.05, 0.06, 0.07, 0.09, 0.11, 0.13, 0.16, 0.19,
            0.22, 0.26, 0.3, 0.32, 0.34, 0.36, 0.38, 0.4,
        ),
        outer = listOf(
            0.025, 0.03, 0.035, 0.045, 0.055, 0.065, 0.08, 0.095,
            0.11, 0.13, 0.15, 0.16, 0.17, 0.18, 0.19, 0.2,
        ),
        outerSummary = "5×5 外圈：增幅衰减 50%",
    ),
    GodHuEye(
        gemName = "神护之眼",
        image = "x14838011",
        inner = listOf(
            0.07, 0.08, 0.09, 0.11, 0.14, 0.17, 0.2, 0.23,
            0.26, 0.29, 0.32, 0.35, 0.38, 0.42, 0.46, 0.5,
        ),
        outer = listOf(
            0.035, 0.04, 0.045, 0.055, 0.07, 0.085, 0.1, 0.115,
            0.13, 0.145, 0.16, 0.175, 0.19, 0.21, 0.23, 0.25,
        ),
        outerSummary = "5×5 外圈：增幅衰减 50%",
    ),
    RosesProtection(
        gemName = "玫瑰之护",
        image = "x14843211",
        inner = listOf(
            0.24, 0.26, 0.28, 0.3, 0.32, 0.35, 0.38, 0.41,
            0.44, 0.47, 0.5, 0.55, 0.6, 0.65, 0.7, 0.75,
        ),
        outer = listOf(
            0.12, 0.13, 0.14, 0.15, 0.16, 0.175, 0.19, 0.205,
            0.22, 0.235, 0.25, 0.4125, 0.45, 0.4875, 0.525, 0.5625,
        ),
        outerSummary = "5×5 外圈：0~10 级衰减 50%，11 级起衰减 25%",
    ),
    RosesHeart(
        gemName = "玫瑰之心",
        image = "x14843511",
        inner = listOf(
            0.31, 0.33, 0.35, 0.37, 0.39, 0.43, 0.47, 0.51,
            0.55, 0.59, 0.63, 0.67, 0.71, 0.75, 0.8, 0.85,
        ),
    ),
    PepperGem(
        gemName = "泡椒宝石",
        image = "x14841811",
        inner = listOf(
            0.05, 0.06, 0.07, 0.08, 0.09, 0.1, 0.11, 0.12,
            0.13, 0.14, 0.15, 0.2, 0.25, 0.3, 0.35, 0.4,
        ),
    );

    init {
        // 枚举项初始化时 companion 还没初始化，这里用文件级常量做校验。
        require(inner.size == WeaponGemLevelCount) {
            "内圈增幅必须正好 $WeaponGemLevelCount 格（0~$WeaponGemMaxLevel 级）：$gemName ${inner.size} 格"
        }
        require(outer == null || outer.size == WeaponGemLevelCount) {
            "外圈增幅必须正好 $WeaponGemLevelCount 格（0~$WeaponGemMaxLevel 级）：$gemName ${outer?.size} 格"
        }
        require((outer == null) == (outerSummary == null)) {
            "外圈增幅与外圈说明必须同时有或同时没有：$gemName"
        }
    }

    /** 有没有外圈（5×5 范围衰减）。 */
    val hasOuter: Boolean get() = outer != null

    /**
     * 第 [level] 级（0~15）在 [outerPosition] 位置的攻击增幅。
     *
     * 外圈位置对没有外圈的宝石回退到内圈表：界面上本来就不给这些宝石开外圈。
     */
    fun rateAt(level: Int, outerPosition: Boolean): Double {
        val table = if (outerPosition) outer ?: inner else inner
        return table[level.coerceIn(0, MaxLevel)]
    }

    companion object {
        /** 等级档数：0~15 级共 16 档（数据表第一格「无宝石」基准不在其中）。 */
        const val LevelCount = WeaponGemLevelCount

        /** 最高等级。 */
        const val MaxLevel = WeaponGemMaxLevel
    }
}

/**
 * 能提供增伤宝石的副武器（售后服务里的副武器 chip）。
 *
 * chip 左图用副武器图，第二行列出这把副武器上能增伤的宝石：
 * 诸神之盾 → 永恒之源、主宰之盾 → 神护之眼、
 * 荆棘玫瑰 → 玫瑰之护 + 玫瑰之心（两颗可以同时携带，逐颗连乘）、
 * 国王披萨盾 → 泡椒宝石。
 */
internal enum class WeaponGemWeapon(
    /** 副武器名（如「诸神之盾」）。 */
    val weaponName: String,
    /** 副武器图 id。 */
    val image: String,
    /** 这把副武器上提供攻击力增幅的宝石（按数据表顺序）。 */
    val gems: List<WeaponGemKind>,
) {
    GodsShield("诸神之盾", "x14a10800", listOf(WeaponGemKind.SourceOfEternal)),
    DominionShield("主宰之盾", "x14a10900", listOf(WeaponGemKind.GodHuEye)),
    ThornRose(
        "荆棘玫瑰",
        "x14a20400",
        listOf(WeaponGemKind.RosesProtection, WeaponGemKind.RosesHeart),
    ),
    KingPizzaShield("国王披萨盾", "x14a20200", listOf(WeaponGemKind.PepperGem)),
}

/** 双人组队的两个身份：房主与房客各带一把副武器，增伤宝石逐侧配置、倍乘叠加。 */
internal enum class WeaponGemSide(val sectionTitle: String) {
    Host("房主副武器"),
    Guest("房客副武器"),
}

/**
 * 一侧（房主或房客）的副武器选择：选哪把副武器、每颗增伤宝石的等级与内外圈。
 *
 * 默认不选副武器（[weapon] 为 null），倍率 ×1；选中副武器后默认携带它的全部增伤宝石
 * （荆棘玫瑰同时携带玫瑰之护与玫瑰之心，可各自关掉），等级默认 0、默认内圈。
 * 等级 / 外圈 / 未携带按宝石存而不是按副武器存：换一把副武器再换回来不用重新调。
 */
internal data class WeaponGemPick(
    /** 选中的副武器；null 表示不选，不计入攻击力。 */
    val weapon: WeaponGemWeapon? = null,
    /** 各增伤宝石的等级（0~15）；缺项按 0 级算。 */
    val levels: Map<WeaponGemKind, Int> = emptyMap(),
    /** 没有携带的增伤宝石；缺省全部携带。 */
    val uncarried: Set<WeaponGemKind> = emptySet(),
    /** 放在外圈的增伤宝石（只有带衰减的宝石有内外圈之分）；缺省内圈。 */
    val outer: Set<WeaponGemKind> = emptySet(),
) {
    /** 当前副武器上实际携带的增伤宝石。 */
    val carriedGems: List<WeaponGemKind>
        get() = weapon?.gems.orEmpty().filter { it !in uncarried }

    /** 某颗宝石的当前等级（0~15）。 */
    fun levelOf(gem: WeaponGemKind): Int = (levels[gem] ?: 0).coerceIn(0, WeaponGemKind.MaxLevel)

    /** 某颗宝石当前是否放在外圈（没有外圈的宝石恒为 false）。 */
    fun isOuter(gem: WeaponGemKind): Boolean = gem.hasOuter && gem in outer

    /**
     * 某颗宝石在当前选择下的攻击增幅（0.05 即 +5%）。
     *
     * 没选副武器、这颗宝石不在这把副武器上、或没有携带时返回 0（不计入）。
     */
    fun rateOf(gem: WeaponGemKind): Double {
        if (gem !in carriedGems) return 0.0
        return gem.rateAt(levelOf(gem), isOuter(gem))
    }

    /**
     * 这一侧副武器增伤宝石的总倍率：携带的宝石逐颗按 (1 + 增幅) 连乘。
     *
     * 同一把副武器的两颗宝石（玫瑰之护 + 玫瑰之心）同样逐颗连乘；
     * 没选副武器或没携带宝石时是 1.0（不计入）。
     */
    val multiplier: Double
        get() = carriedGems.fold(1.0) { acc, gem -> acc * (1.0 + rateOf(gem)) }
}

/**
 * 售后服务里「房主副武器」「房客副武器」两节的全部选择。
 *
 * 双人组队时增伤类宝石按「先房主、后房客」倍乘：房主的倍率 × 房客的倍率，
 * 全部宝石连乘成这一个倍率后，只在乘进总攻击力时向下取整一次（见 [AttackFactors.weaponGem]）。
 * 单人游戏时房客一栏保持「不选」即可。
 */
internal data class WeaponGemSelection(
    val host: WeaponGemPick = WeaponGemPick(),
    val guest: WeaponGemPick = WeaponGemPick(),
) {
    /** 某一侧的选择。 */
    fun pickOf(side: WeaponGemSide): WeaponGemPick = when (side) {
        WeaponGemSide.Host -> host
        WeaponGemSide.Guest -> guest
    }

    fun withPick(side: WeaponGemSide, pick: WeaponGemPick): WeaponGemSelection = when (side) {
        WeaponGemSide.Host -> copy(host = pick)
        WeaponGemSide.Guest -> copy(guest = pick)
    }

    /** 房主 × 房客的合并倍率：双人叠加时先算房主、后算房客，倍乘关系。 */
    val multiplier: Double get() = host.multiplier * guest.multiplier
}

/**
 * 这张卡的售后服务是否出现「房主副武器」「房客副武器」两节。
 *
 * 只要这张卡会走攻击力公式（有攻击路线、固定形态攻击力、融合卡的物理伤害行、
 * 或按攻击力公式现算的品阶行），副武器的增伤宝石（乘在总攻击力上）就会作用在它的攻击力上。
 * 与 [affectsAttackCalculation] 分开：后者还要给增幅卡自己挂公式小抄；
 * 只挂产能槽的卡不走攻击力公式，不出现这两节。
 */
internal val DefenseCard.affectsWeaponGemCalculation: Boolean
    get() = attackRoutes.isNotEmpty() || fixedAttack != null ||
        blocks.any { block -> block.rows.any { it.fusionAttack } } ||
        fusion?.usesAttackFormula == true
