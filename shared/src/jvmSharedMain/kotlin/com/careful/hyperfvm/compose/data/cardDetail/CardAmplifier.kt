package com.careful.hyperfvm.compose.data.cardDetail

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.cards.BerryDessertCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.DragonWhiskerNoodleCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FiveElementSnakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FlameRabbitCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FreyrEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.GrainHarvestCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.JuicerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.SpiceTigerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.SpiritDragonCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.ThaliaEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.ThalassaEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.WandSnakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.WarBannerHorseCard

/**
 * 投掷增幅与追踪增幅合并槽的小标题（盖亚神使、导弹蛇）。
 *
 * 两张卡既可被投掷增幅卡增幅，也可被香料虎 / 塔利亚神使等追踪增幅卡增幅，
 * 但游戏里同时出现多个增幅卡时只取倍率最高的那一张；把两类候选并进同一个槽位
 * （同一排 chip 单选，见 [throwTrackingSlot]）后，选中的那一枚按自己的类别进公式，
 * 小标题改写成这个合并名。
 */
internal const val ThrowTrackingSectionTitle = "投掷增幅&追踪增幅"

/**
 * 一个增幅槽位的选择：挂哪张拐卡、按哪一形态、按几星算。
 *
 * 拐卡的倍率跟着自己的星级走，不同玩家的拐卡星级不一样，所以星级必须能单独调；
 * 默认取星级 0——星级 0 是「不强化」的基准，也不会踩到火盆 16 星那种被上限规则
 * 强制归零的格子。
 *
 * [formIndex] 选的是**拐卡自己的形态**（玩家手里那张卡是几转），不是倍率行：
 * 倍率按形态向下对应——拐卡只有不转 / 二转两行时，选不转用不转倍率、选一转也用
 * 不转倍率、选二转才用二转倍率（见 [rowAtStage]）。null 表示最后一种形态，也是默认值。
 */
internal data class AmplifierPick(
    /** 选中的拐卡 id（[DefenseCard.id]）；null 表示这一路不挂拐。 */
    val cardId: String? = null,
    /** 选中的拐卡形态下标（[DefenseCard.forms]）；null 表示最后一种形态（转职后）。 */
    val formIndex: Int? = null,
    /**
     * 选中的星级：0~16；金卡拐卡多出 Max / Ultra 两档（17、18），普通卡 [starLevelCount] 停 17 档。
     * 固定倍率拐卡（防萤草灯笼二转）不看这一档。
     */
    val star: Int = 0,
    /**
     * 档位增幅是否计入倍率（欧若拉神使的跨行增幅、弗雷神使与塔利亚神使的叠加增幅）。
     *
     * 打开用星级表的叠满行（「终转×1.4」「终转叠加两次」「终转叠加一次」），关闭退回
     * 底倍率行（「四转倍率」；塔利亚是三转倍率，四转沿用三转）；
     * 选中的不是终转形态时这一位不起作用。默认关——跨行 / 叠加都要场上真有
     * 多张同类卡才叠得满。
     */
    val crossRowBoost: Boolean = false,
)

/**
 * 「售后服务」里拐小节的全部选择。
 *
 * 按槽位的类别存：一个槽位最多选一枚 chip（同类互斥，游戏里同时出现只取倍率大的那张），
 * 平射与五向这类不同类别互不影响，可以同时挂。投掷 / 追踪合并槽（盖亚神使、导弹蛇）
 * 用槽位的主类别（[AmplifierSlot.category]）当键存这一路的选择。
 * 初始状态全部不选（[picks] 为空）：星级表先给裸增幅攻击力，玩家按自己游戏里的实际配置逐项挂上。
 */
internal data class AmplifierSelection(
    val picks: Map<AmplifierCategory, AmplifierPick> = emptyMap(),
) {
    /** 某个槽位的选择；没动过的槽位按「不选」算。 */
    fun pickAt(category: AmplifierCategory): AmplifierPick = picks[category] ?: AmplifierPick()

    fun withPick(category: AmplifierCategory, pick: AmplifierPick): AmplifierSelection =
        copy(picks = picks + (category to pick))
}

/**
 * 一张拐卡自己的「售后服务」选择。
 *
 * 拐卡本身也是增幅卡，它的食神谱 / 图鉴、品阶、真爱结晶与独立开关同样会改它给出的倍率：
 * 长按选中的拐卡打开它的售后服务，选出来的加值叠到这一档倍率上，与星级表同一套口径。
 */
internal data class AmplifierAdjustment(
    /** 打开的食神谱 / 图鉴条目 id（与主卡同一套 [CalculationSource.id]）。 */
    val enabled: Set<String> = emptySet(),
    val fusion: FusionSelection = FusionSelection(),
    val crystal: CrystalSelection = CrystalSelection(),
    val amplifyToggle: Boolean = false,
    /**
     * 五谷丰登一转 / 二转的「叠加增幅」：再选第二张五向增幅卡与它叠加。
     *
     * 只在五谷丰登作为拐卡、且当前形态是一转或二转时有值；null 表示不叠加。
     */
    val stack: AmplifierStack? = null,
)

/**
 * 五谷丰登一转 / 二转的「叠加增幅」选择：第二张五向增幅卡。
 *
 * 五谷丰登一转的能力是「伤害可叠加1次」：可以与自身（同阶段形态）或另一张
 * 五向增幅卡叠加一次倍率，公式是「两张卡的倍率相加后再减 1」。候选名单与形态限制
 * 由 [grainHarvestStackSlot] 给出；第二张卡同样有自己的星级与售后服务（[adjustment]），
 * 它的倍率按星级表同一套口径算出来，再与五谷丰登自己的倍率相加。
 *
 * 不叠加时 [pick] 的 cardId 为 null；三张以上的连环叠加不在支持范围内。
 */
internal data class AmplifierStack(
    /** 第二张五向增幅卡的卡、形态与星级。 */
    val pick: AmplifierPick = AmplifierPick(),
    /** 第二张卡自己的售后服务（食神谱 / 品阶 / 结晶 / 独立开关）。 */
    val adjustment: AmplifierAdjustment = AmplifierAdjustment(),
)

/** 这张拐卡自己算出来的倍率加值：食神谱 / 图鉴 + 品阶 + 结晶 + 独立开关。 */
internal fun DefenseCard.amplifierBonus(adjustment: AmplifierAdjustment): Double =
    calculationSources().calculationBonus(adjustment.enabled).amplify +
        (fusion?.amplifyAt(adjustment.fusion) ?: 0.0) +
        (crystal?.amplifyBonusAt(adjustment.crystal) ?: 0.0) +
        (if (adjustment.amplifyToggle) amplifyToggle?.bonus ?: 0.0 else 0.0)

/** [pick] 指定的拐卡形态；下标越界或为空时落在最后一种形态（转职后）。 */
internal fun DefenseCard.formOf(pick: AmplifierPick): CardForm =
    forms.getOrNull(pick.formIndex ?: forms.lastIndex) ?: forms.last()

/**
 * 拐卡可选的星级档数：金卡在 0~16 星之外还开放 Max / Ultra 两档（星级表里这两格有数据），
 * 其余卡停在 16 星。滑杆的档数跟着当前选中的拐卡走。
 */
internal val DefenseCard.starLevelCount: Int
    get() = if (kind == CardKind.Golden) StarLevel.Count else StarLevel.Standard.size

/**
 * 行标签开头的形态名（「不转倍率」→ 不转、「终转叠加两次」→ 终转）；
 * 没有形态名的行（「增幅倍率」）返回 null。
 */
private fun stageOfLabel(label: String): CardStage? =
    CardStage.entries.firstOrNull { label.startsWith(it.label) }

/**
 * 按形态阶段取倍率行（向下对应）。
 *
 * 拐卡的倍率不按形态一一列出：只有「不转倍率」「二转倍率」两行的卡，
 * 选不转 → 不转行，选一转 → 不转行（往下取最近的一行），选二转 → 二转行。
 * 行名里不带形态名（如「增幅倍率」）的表按行顺序兜底。
 *
 * 没任何一行不高于所选形态时返回 null：这个形态本身没有这一项，不能拿更高的行顶上。
 * 樱桃布丁的反弹增伤只有「二转」行，不转与一转就是不生效。
 */
internal fun List<StatRow>.rowAtStage(stage: CardStage): StatRow? {
    val staged = mapNotNull { row -> stageOfLabel(row.label)?.let { row to it } }
        .sortedBy { it.second.ordinal }
    if (staged.isEmpty()) return last()
    return staged.lastOrNull { it.second.ordinal <= stage.ordinal }?.first
}

/**
 * 这张候选在这个槽位里允许选用的形态下标；[AmplifierRef.forms] 为空表示全部形态。
 *
 * UI 只列出这些形态；[amplifierValue] 也用它拒绝被限定掉的形态，两边同一套口径。
 */
internal fun AmplifierRef.allowedFormIndices(card: DefenseCard): List<Int> =
    forms.ifEmpty { card.forms.indices.toList() }

/**
 * 按 [ref] 取 [pick] 指定的形态、[pick.star] 星下的增幅数值；取不到有效数值时返回 null。
 *
 * 数值的含义由类别决定：倍率（平射 / 投掷 / 名单类）、附加比例（全能）或固定加值（反弹增伤），
 * 已按星级、形态、拐卡自身加成与强制归零上限处理过。
 * 倍率行按所选形态向下对应（[rowAtStage]）；星级默认由滑杆停在 0。
 * 形态本身没有这一项（樱桃布丁的反弹增伤只有二转）时同样返回 null，按不生效处理。
 * 带档位增幅开关的拐卡（欧若拉神使 / 弗雷神使 / 塔利亚神使终转）按 [AmplifierPick.crossRowBoost]
 * 在两行倍率之间选。
 *
 * 固定倍率拐卡（[AmplifierRef.fixedValue] 非 null，如防萤草灯笼二转）在形态校验通过后
 * 直接返回固定值，不看星级、不叠 [bonus]；固定值为 0 时同样按不生效处理。
 *
 * [bonus] 是这张拐卡自己的售后服务算出来的倍率加值，按行内叠加份数逐份加
 * （[StatRow.copies]），与星级表的增幅口径一致。
 *
 * 星级取到 0 表示这一格已被上限规则强制归零（火盆 16 星的 3.74 > 3.52），
 * 这类格子按「不生效」处理而不是 0 倍：0 倍会把整条攻击力乘没。
 */
internal fun amplifierValue(ref: AmplifierRef, pick: AmplifierPick, bonus: Double = 0.0): Double? {
    val card = CardLibrary.cardOf(ref.cardId) ?: return null
    // 槽位限定了形态的拐卡（丰饶神三转起才能增幅多向类卡、防萤草灯笼只限二转）：更早的形态这一路不生效。
    if ((pick.formIndex ?: card.forms.lastIndex) !in ref.allowedFormIndices(card)) return null
    // 固定倍率拐卡：不看星级、不叠拐卡自身加成，直接按固定值入公式。
    ref.fixedValue?.let { return if (it == 0.0) null else it }
    val rows = card.amplifierBlock(ref.category)?.rows ?: return null
    val form = card.formOf(pick)
    // 欧若拉神使（跨行加成叠满 1.4 倍）、弗雷神使（叠加两次、三份相加）与塔利亚神使
    // （叠加一次、两份相加）的终转加成在星级表里各自单独占一行，开关在「叠满行」与
    // 底倍率行之间切换（塔利亚的底倍率是三转倍率，四转沿用三转）；
    // 其它卡、其它形态照常按形态向下对应。
    // 攻击卡自己的叠加增幅（里格神使 / 赫斯提亚神使 / 雪球兔）没有 boostedRow，不进这条拐卡路径。
    val crossRow = card.crossRowBoost?.takeIf { it.stage == form.stage && it.boostedRow != null }
    val row = crossRow?.let { boost ->
        rows.firstOrNull { it.label == if (pick.crossRowBoost) boost.boostedRow else boost.baseRow }
    } ?: rows.rowAtStage(form.stage) ?: return null
    val safeStar = pick.star.coerceIn(0, StarLevel.Count - 1)
    val raw = (row.values.getOrNull(safeStar) as? StatValue.Num)?.value ?: return null
    val value = amplified(raw, bonus * row.copies, row.cap)
    if (value == 0.0) return null
    return value
}

/** 槽位里选中的那张候选；没选、或选的卡已不在候选里时返回 null。 */
internal fun AmplifierSlot.selectedRef(pick: AmplifierPick): AmplifierRef? =
    candidates.firstOrNull { it.cardId == pick.cardId }

/**
 * 拐小节里槽位的展示顺序，与攻击力公式的乘法顺序一致：名单类 → 反弹 → 子弹类 → 全能。
 *
 * 名单类在「总攻击力 × 名单类倍率」这一段，反弹增伤紧跟着加在同一层括号里；
 * 子弹类乘在整个括号外面，全能增幅落在公式最后一项。
 * 投掷 / 追踪合并槽（[AmplifierSlot.title]）按主类别 Throw 排，落在子弹类这一段。
 */
internal fun List<AmplifierSlot>.inFormulaOrder(): List<AmplifierSlot> =
    sortedBy { slot ->
        when (slot.category.lane) {
            AmplifierLane.Roster -> 0
            AmplifierLane.Rebound -> 1
            AmplifierLane.Bullet -> 2
            AmplifierLane.Universal -> 3
        }
    }

/**
 * 这张卡的售后服务是否涉及攻击力计算：自己走攻击路线（或挂了攻击类拐槽），或会作为攻击拐参与别人的计算。
 *
 * 涉及的卡在售后服务弹层最顶上挂一张攻击力公式 TipsCard；纯辅助卡（减速、产火这类）
 * 两层身份都没有，不挂。产能槽（炎焱兔 / 防萤草灯笼二转）单独走 [affectsProductionCalculation]：
 * 它改的是火苗产量，不是攻击力，不能因为挂着槽位就误挂攻击力小抄。
 */
internal val DefenseCard.affectsAttackCalculation: Boolean
    get() = attackRoutes.isNotEmpty() ||
        amplifierSlots.any { it.category != AmplifierCategory.Production } ||
        (AmplifierCards.all.any { it === this } && AmplifierCards.production.none { it === this })

/**
 * 这张卡的售后服务是否涉及产能（火苗产量）计算：挂着产能增幅槽的产火卡，
 * 或作为产能增幅卡本身（炎焱兔 / 防萤草灯笼）。
 *
 * 涉及的卡在售后服务弹层最顶上挂一张产火公式 TipsCard。
 */
internal val DefenseCard.affectsProductionCalculation: Boolean
    get() = amplifierSlots.any { it.category == AmplifierCategory.Production } ||
        AmplifierCards.production.any { it === this }

/**
 * 这张卡的售后服务是否涉及攻速计算：食神谱 / 图鉴的原文里有「攻速提升X%」。
 *
 * 涉及的卡（目前是阿瑞斯神使、呆呆鸡、哈士奇、天秤座精灵的图鉴）在售后服务弹层最顶上多挂一张
 * 攻速计算机制 TipsCard，跟在攻击力公式之后；没有攻速加成的卡不挂。
 */
internal val DefenseCard.affectsAttackSpeedCalculation: Boolean
    get() = calculationSources().any { it.hasAttackSpeed }

/**
 * 这张卡当前全部生效的拐，按类别索引；选择与候选对不上、或该星级不生效时整项缺席。
 *
 * [adjustments] 是长按拐卡调出来的售后服务选择（按拐卡 id 索引）：拐卡自己的增幅加值
 * 会叠到它给出的倍率上，所以同一张拐卡在别处当拐时也可能因为结晶、食神谱而更高。
 *
 * 输出按选中候选自己的 [AmplifierRef.category] 记类别：普通槽位与槽位类别一致，
 * 投掷 / 追踪合并槽按选中的那一枚落在子弹类或名单类。
 */
internal fun DefenseCard.amplifierValues(
    selection: AmplifierSelection,
    adjustments: Map<String, AmplifierAdjustment> = emptyMap(),
): Map<AmplifierCategory, Double> =
    amplifierSlots.mapNotNull { slot ->
        val pick = selection.pickAt(slot.category)
        val ref = slot.selectedRef(pick) ?: return@mapNotNull null
        val card = CardLibrary.cardOf(ref.cardId) ?: return@mapNotNull null
        val adjustment = adjustments[ref.cardId]
        val bonus = adjustment?.let { card.amplifierBonus(it) } ?: 0.0
        val value = amplifierValue(ref, pick, bonus) ?: return@mapNotNull null
        // 五谷丰登一转 / 二转的「叠加增幅」：第二张五向增幅卡的倍率与自己的倍率相加后再减 1。
        val stacked = card.stackedGrainHarvestValue(pick, value, adjustment?.stack)
        ref.category to (stacked?.total ?: value)
    }.toMap()

/**
 * 五谷丰登一转 / 二转的「叠加增幅」：把第二张五向增幅卡的倍率并进来
 * （两张卡的倍率相加后再减 1）。
 *
 * 不是五谷丰登、形态不是一转 / 二转、没选第二张卡、或第二张卡取不到有效数值
 * （形态被名单限定掉、星级归零）时返回 null，调用方退回五谷自己的倍率；
 * 第二张卡自己的售后服务加值同样按行内叠加份数计入。三张以上的连环叠加不处理。
 *
 * 攻击力表与拐卡槽位的状态行共用这一个入口：回传里同时带着第二张卡自己的倍率
 * （[GrainHarvestStackResult.value]），后者用它把「相加再减 1」这句写全。
 */
internal fun DefenseCard.stackedGrainHarvestValue(
    pick: AmplifierPick,
    ownValue: Double,
    stack: AmplifierStack?,
): GrainHarvestStackResult? {
    if (this !== GrainHarvestCard) return null
    // 只有一转 / 二转有「伤害可叠加1次」的能力，不转形态不叠加。
    val stage = formOf(pick).stage
    if (stage != CardStage.First && stage != CardStage.Second) return null
    val stackPick = stack?.pick ?: return null
    val stackRef = grainHarvestStackSlot(stage).selectedRef(stackPick) ?: return null
    val stackCard = CardLibrary.cardOf(stackRef.cardId) ?: return null
    val stackValue = amplifierValue(stackRef, stackPick, stackCard.amplifierBonus(stack.adjustment))
        ?: return null
    return GrainHarvestStackResult(value = stackValue, total = ownValue + stackValue - 1.0)
}

/**
 * 五谷丰登「叠加增幅」的一次计算结果。
 *
 * [value] 是第二张五向增幅卡这一档自己的倍率（含它自己的售后服务加值）；
 * [total] 是两张卡的倍率相加再减 1 后的总倍率，攻击力表与拐卡槽位的状态行都按它报数。
 */
internal class GrainHarvestStackResult(
    val value: Double,
    val total: Double,
)

/**
 * 平射增幅槽：七张平射增幅卡任选其一。
 *
 * 平射是子弹类增幅，按「子弹走直线」整类生效，水管类与四方向卡的水平方向都吃它。
 */
internal fun straightSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Straight,
    candidates = AmplifierCards.straight.map { AmplifierRef(it.id, AmplifierCategory.Straight) },
)

/**
 * 投掷增幅槽：五张投掷增幅卡任选其一。
 *
 * 投掷是子弹类增幅，按「投掷物」整类生效：三线投手与追踪投手都吃这一路，
 * 与平射槽同一口径。能量喵同时有平射与投掷两套倍率，这里按
 * [AmplifierCategory.Throw] 取投掷那一套。
 */
internal fun throwSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Throw,
    candidates = AmplifierCards.thrown.map { AmplifierRef(it.id, AmplifierCategory.Throw) },
)

/**
 * 追踪增幅槽：候选是塔利亚神使与精灵龙（按 CardLibrary.cards 登记顺序）。
 *
 * 追踪是名单类增幅，名单在每张卡之间都有细微差别（见 [AmplifierCards] 的说明），
 * 所以不并进分组，由攻击卡自己的 [DefenseCard.amplifierSlots] 逐张声明。
 * 马卡龙烤箱（[AttackRoutes.TrackingRosterThrow]）与银河马（[AttackRoutes.BombardTracking]）
 * 的拐卡名单都是这两张，不限形态；导弹蛇要跟投掷增幅卡并排单选，走 [throwTrackingSlot]。
 */
internal fun trackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(ThaliaEnvoyCard.id, AmplifierCategory.Tracking),
        AmplifierRef(SpiritDragonCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 塔利亚神使能增幅「限定名单」类卡片的形态下标：四转（宴飨女神·塔利亚）与终转（至尊宴飨女神）。
 *
 * 不转 / 三转形态不生效：专业防空卡（赫丘利神使）的终转能力写的是「可被宴飨女神加成」；
 * 群轰追踪卡（雅典娜守护 / 宙斯神使）的拐卡名单图标也锁在四转形态（x1112215c）上，
 * 两处名单都限定在四转与终转这两个形态上，共用这一份形态下标。
 */
private val ThaliaLateForms: List<Int> =
    ThaliaEnvoyCard.forms.indices.filter { ThaliaEnvoyCard.forms[it].stage.ordinal >= CardStage.Fourth.ordinal }

/**
 * 专业防空追踪增幅槽（赫丘利神使 / 埃罗斯神使共用）：只放塔利亚神使，
 * 并且只有四转 / 终转形态能增幅。
 *
 * 两张金卡的拐卡名单都只有「宴飨女神·塔利亚」一位——精灵龙不增幅专业防空卡，
 * 所以不能直接用 [trackingSlot]（那个槽位是马卡龙烤箱的双候选）。塔利亚的四转 / 终转
 * 形态用 [AmplifierRef.forms] 限定，不转 / 三转形态在界面上不会出现。
 *
 * 两张卡吃增幅的形态范围不同：
 * - 赫丘利神使自己只有终转形态的子弹吃这一路：[AttackRoutes.AntiAirTracking]
 *   只有「终转攻击力」一行带追踪增幅，不转 / 三转 / 四转的增幅列不乘这里的倍率；
 * - 埃罗斯神使的全形态都在名单里：[AttackRoutes.GroundAirTracking] 不分行，
 *   不转 / 三转 / 四转 / 终转的增幅列都乘这里的倍率。
 *
 * 塔利亚的终转形态另有「叠加增幅」开关（[ThaliaEnvoyCard.crossRowBoost]）：
 * 场上有另一张同类卡可叠时打开，倍率按两份相加（「终转叠加一次」行）。
 */
internal fun antiAirTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(
            cardId = ThaliaEnvoyCard.id,
            category = AmplifierCategory.Tracking,
            forms = ThaliaLateForms,
        ),
    ),
)

/**
 * 塔利亚任意形态的追踪增幅槽（御风马专用）：只放塔利亚神使，不限形态。
 *
 * 御风马（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类）的拐卡名单只有
 * 「塔利亚神使」一位，塔利亚全部形态（不转 / 三转 / 四转 / 终转）都能增幅；
 * 精灵龙不增幅它，不列进候选。与专业防空槽 [antiAirTrackingSlot] 的区别是那边只有
 * 四转 / 终转形态能增幅（[ThaliaLateForms]），这里不限定形态；
 * 也不并入 [spiceTigerThaliaTrackingSlot]（那张是火箭猪的香料虎 + 塔利亚双候选）。
 * 塔利亚的终转形态另有「叠加增幅」开关（[ThaliaEnvoyCard.crossRowBoost]）。
 */
internal fun thaliaTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(ThaliaEnvoyCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 只认精灵龙的追踪增幅槽（咖喱龙虾炮）：只放精灵龙，不限形态。
 *
 * 咖喱龙虾炮（追踪类/群轰追踪）的拐卡名单只有「精灵龙」一位——塔利亚神使
 * 不增幅它，所以不能用 [trackingSlot] / [antiAirTrackingSlot] 那两张表。
 * 精灵龙自身是追踪增幅卡，三个形态全部可以增幅它。
 */
internal fun spiritDragonTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(SpiritDragonCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 精灵龙 + 塔利亚四转 / 终转的追踪增幅槽（雅典娜守护 / 宙斯神使共用）。
 *
 * 两张群轰追踪卡的拐卡名单都是「宴飨女神·塔利亚（图标锁在四转形态）+ 精灵龙」：
 * 精灵龙不限形态，塔利亚只有四转 / 终转能增幅（[ThaliaLateForms]），
 * 不转 / 三转形态在界面上不会出现。
 * 塔利亚的终转形态另有「叠加增幅」开关（[ThaliaEnvoyCard.crossRowBoost]），
 * 与专业防空槽同一口径。候选顺序按 [CardLibrary.cards] 的登记顺序（塔利亚在前）。
 */
internal fun spiritDragonThaliaLateTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(
            cardId = ThaliaEnvoyCard.id,
            category = AmplifierCategory.Tracking,
            forms = ThaliaLateForms,
        ),
        AmplifierRef(SpiritDragonCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 莓果点心 + 精灵龙 + 塔利亚四转 / 终转的追踪增幅槽（冰块冷萃机专用）。
 *
 * 冰块冷萃机（追踪类/散点追踪）的拐卡名单是「莓果点心 + 宴飨女神·塔利亚（图标锁在四转形态）
 * + 精灵龙」：莓果点心与精灵龙不限形态，塔利亚只有四转 / 终转能增幅（[ThaliaLateForms]）。
 * 莓果点心只增幅周围陆地的追踪卡片，放海底时吃不到（属卡片自己的限制，不在槽位里判）。
 * 候选顺序按 [CardLibrary.cards] 的登记顺序（莓果点心在前）。
 */
internal fun berryDessertThaliaLateTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(BerryDessertCard.id, AmplifierCategory.Tracking),
        AmplifierRef(
            cardId = ThaliaEnvoyCard.id,
            category = AmplifierCategory.Tracking,
            forms = ThaliaLateForms,
        ),
        AmplifierRef(SpiritDragonCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 香料虎 + 塔利亚任意形态的追踪增幅槽（火箭猪 / 盖亚神使共用候选）。
 *
 * 火箭猪（追踪类/群轰追踪）与盖亚神使（炸弹I类/轰炸型）的拐卡名单都是
 * 「香料虎 + 塔利亚神使（不转图标 x1112215a）」：两张都不限形态、全形态可挂。
 * 精灵龙不增幅它们，不列进候选；候选顺序按 [CardLibrary.cards] 的登记顺序（香料虎在前）。
 * 塔利亚的终转形态另有「叠加增幅」开关（[ThaliaEnvoyCard.crossRowBoost]）。
 * 盖亚神使要跟投掷增幅卡合并进同一排 chip 单选，实际用 [throwTrackingSlot] 包这一份候选。
 */
internal fun spiceTigerThaliaTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(SpiceTigerCard.id, AmplifierCategory.Tracking),
        AmplifierRef(ThaliaEnvoyCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 投掷 + 追踪合并槽（盖亚神使、导弹蛇）：投掷增幅卡与 [tracking] 的候选并进同一排 chip，
 * 小标题写 [ThrowTrackingSectionTitle]（「投掷增幅&追踪增幅」）。
 *
 * 游戏里这两张卡同时被多个增幅卡增幅时只取倍率最高的一张：合并成一个槽位后，
 * 同一排 chip 天然单选，选投掷增幅卡就按投掷（子弹类）进公式、选追踪增幅卡就按追踪
 * （名单类）进公式，不用再另外判互斥。
 */
internal fun throwTrackingSlot(tracking: AmplifierSlot): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Throw,
    candidates = AmplifierCards.thrown.map { AmplifierRef(it.id, AmplifierCategory.Throw) } +
        tracking.candidates,
    title = ThrowTrackingSectionTitle,
)

/**
 * 飞镖追踪槽（追踪类/飞镖追踪的 7 张卡共用）：莓果点心、香料虎、塔利亚神使任选其一。
 *
 * 七张卡（章鱼烧 / 巨蟹座精灵 / 忍忍鸡 / 飞盘汪 / 铁甲飞镖猪 / 海盗兔 / 金卡狄安娜神使）
 * 的拐卡名单都是这三张，且不限形态；三张的增幅块都是追踪增幅（名单类），
 * 按 [AmplifierCategory.Tracking] 取倍率。候选顺序按 [CardLibrary.cards] 的登记顺序。
 * 与另外两张追踪表区分：马卡龙烤箱是 [trackingSlot]（塔利亚 + 精灵龙），
 * 专业防空卡是 [antiAirTrackingSlot]（只放塔利亚四转 / 终转）。
 * 塔利亚终转的「叠加增幅」开关与专业防空槽同一口径（[ThaliaEnvoyCard.crossRowBoost]）。
 */
internal fun dartTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(BerryDessertCard.id, AmplifierCategory.Tracking),
        AmplifierRef(SpiceTigerCard.id, AmplifierCategory.Tracking),
        AmplifierRef(ThaliaEnvoyCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 喷壶增幅槽：只放魔杖蛇与塔拉萨神使。
 *
 * 喷壶是名单类增幅，名单在每张卡之间都有细微差别：加速榨汁机的「旋转喷射类」
 * 不认咖啡喷壶类，不能整组套用；咖啡喷壶类的拐卡名单是「喷壶增幅卡」，
 * 实际生效的是魔杖蛇与塔拉萨神使——两张都只增幅「本行」的咖啡喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏），对咖啡喷壶类的所有形态都生效，不限定形态。
 * 旋转喷壶类另见 [rotatingSpraySlot]（多一张加速榨汁机）。
 * 候选顺序按 [CardLibrary.cards] 的登记顺序（魔杖蛇在前）。
 */
internal fun spraySlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Spray,
    candidates = listOf(
        AmplifierRef(WandSnakeCard.id, AmplifierCategory.Spray),
        AmplifierRef(ThalassaEnvoyCard.id, AmplifierCategory.Spray),
    ),
)

/**
 * 旋转喷壶类（7 张）的喷壶增幅槽：魔杖蛇、塔拉萨神使，外加加速榨汁机。
 *
 * 加速榨汁机的「旋转喷射类」只认旋转喷壶类，不认咖啡喷壶类（咖啡喷壶类仍用 [spraySlot]）；
 * 旋转咖啡喷壶的对应增幅卡图标就是加速榨汁机（x11122500）。
 * 三张都只增幅「本行」的旋转喷壶类（塔拉萨终转放 4 张卡后变为全屏），
 * 对所有形态都生效，不限定形态；候选顺序按 [CardLibrary.cards] 的登记顺序。
 */
internal fun rotatingSpraySlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Spray,
    candidates = listOf(
        AmplifierRef(JuicerCard.id, AmplifierCategory.Spray),
        AmplifierRef(WandSnakeCard.id, AmplifierCategory.Spray),
        AmplifierRef(ThalassaEnvoyCard.id, AmplifierCategory.Spray),
    ),
)

/**
 * 直线追踪（追踪类）的喷壶增幅槽：加速榨汁机、魔杖蛇、塔拉萨神使任选其一。
 *
 * 三张卡（金刚马 / 红柳烤串机 / 金卡俱吠罗神使）的拐卡名单都是「喷壶增幅卡」：
 * 金刚马的图标是魔杖蛇（x11122530）、红柳烤串机是加速榨汁机（x11122500）、
 * 俱吠罗神使是塔拉萨神使（x1112277a），各指向其中一张，合起来三张都能选，不限形态。
 * 魔杖蛇的能力写明增幅「本行直线喷射类卡片」，直线追踪卡正属于这一类，
 * 所以这一路吃喷壶增幅（名单类），而不是追踪增幅（见 [AttackRoutes.LineTracking]）。
 * 候选与 [rotatingSpraySlot] 相同但语义不同（那边是旋转喷壶类）；
 * 候选顺序按 [CardLibrary.cards] 的登记顺序。
 */
internal fun lineTrackingSpraySlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Spray,
    candidates = listOf(
        AmplifierRef(JuicerCard.id, AmplifierCategory.Spray),
        AmplifierRef(WandSnakeCard.id, AmplifierCategory.Spray),
        AmplifierRef(ThalassaEnvoyCard.id, AmplifierCategory.Spray),
    ),
)

/**
 * 专注追踪槽（追踪类/专注追踪的萌海马专用）：莓果点心、香料虎、塔利亚神使任选其一。
 *
 * 萌海马的拐卡名单是这三张（图标 x11120470 / x11120560 / x1112215a 都是不转形态），
 * 不限形态；三张的增幅块都是追踪增幅（名单类），按 [AmplifierCategory.Tracking] 取倍率。
 * 同组的蜜糖陷阱 / 仙笛马 / 笼草马的拐卡名单是「无」，只挂全能增幅槽（战旗马），
 * 不挂这个槽位。
 * 候选与 [dartTrackingSlot] 相同但语义不同（那边是飞镖追踪的 7 张卡）；
 * 塔利亚终转的「叠加增幅」开关与专业防空槽同一口径（[ThaliaEnvoyCard.crossRowBoost]）。
 */
internal fun focusTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(BerryDessertCard.id, AmplifierCategory.Tracking),
        AmplifierRef(SpiceTigerCard.id, AmplifierCategory.Tracking),
        AmplifierRef(ThaliaEnvoyCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 特殊追踪槽（追踪类/特殊追踪的霹雳马 / 归元马共用）：莓果点心、香料虎、塔利亚神使任选其一。
 *
 * 两张马的拐卡名单是这三张（图标 x11120470 / x11120560 / x1112215a 都是不转形态），
 * 不限形态；三张的增幅块都是追踪增幅（名单类），按 [AmplifierCategory.Tracking] 取倍率。
 * 同组的椒麻靓仔鸡 / 电流虎的拐卡名单是「无」，只挂全能增幅槽（战旗马），
 * 不挂这个槽位；鼠鼠蛋糕空投器 / 风力空投猪没有攻击力，拐槽留空。
 * 候选与 [dartTrackingSlot] / [focusTrackingSlot] 相同但语义不同（那两组分别是
 * 飞镖追踪的 7 张卡与专注追踪的萌海马）；
 * 塔利亚终转的「叠加增幅」开关与专业防空槽同一口径（[ThaliaEnvoyCard.crossRowBoost]）。
 */
internal fun specialTrackingSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Tracking,
    candidates = listOf(
        AmplifierRef(BerryDessertCard.id, AmplifierCategory.Tracking),
        AmplifierRef(SpiceTigerCard.id, AmplifierCategory.Tracking),
        AmplifierRef(ThaliaEnvoyCard.id, AmplifierCategory.Tracking),
    ),
)

/**
 * 5 方向类卡片（海星类）的五向增幅槽：五向增幅卡整类生效，四张都能选、不限形态。
 *
 * 与 [multiDirectionFiveWaySlot] 相对：四方向 / 多向类卡只认丰饶神三转及后续形态，
 * 5 方向类卡才是其余五向增幅卡（龙须面 / 五谷丰登 / 五行蛇 / 丰饶神）的名单对象。
 */
internal fun fiveWaySlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.FiveWay,
    candidates = AmplifierCards.fiveWay.map { AmplifierRef(it.id, AmplifierCategory.FiveWay) },
)

/**
 * 五谷丰登一转 / 二转的「叠加增幅」候选：第二张五向增幅卡。
 *
 * 五谷丰登一转的能力是「伤害可叠加1次」：可与自身（同阶段形态）或另一张五向增幅卡
 * 叠加一次，两个倍率相加后再减 1。名单按 [stage]（第一张五谷丰登的形态）限定：
 * - 龙须面 / 五行蛇：全部形态；
 * - 五谷丰登：只列与第一张同阶段的形态——一转配一转、二转配二转，不转不参与；
 * - 弗雷神使：不转 / 三转 / 四转，终转不参与（终转另有「终转叠加两次」的自身叠加，
 *   为方便起见这一路不叠）。
 * 候选顺序按 [CardLibrary.cards] 的登记顺序（龙须面 / 五谷丰登 / 五行蛇 / 弗雷神使）。
 */
internal fun grainHarvestStackSlot(stage: CardStage): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.FiveWay,
    candidates = listOf(
        AmplifierRef(DragonWhiskerNoodleCard.id, AmplifierCategory.FiveWay),
        AmplifierRef(
            cardId = GrainHarvestCard.id,
            category = AmplifierCategory.FiveWay,
            forms = GrainHarvestCard.forms.indices.filter { GrainHarvestCard.forms[it].stage == stage },
        ),
        AmplifierRef(FiveElementSnakeCard.id, AmplifierCategory.FiveWay),
        AmplifierRef(
            cardId = FreyrEnvoyCard.id,
            category = AmplifierCategory.FiveWay,
            forms = FreyrEnvoyCard.forms.indices.filter {
                FreyrEnvoyCard.forms[it].stage != CardStage.Final
            },
        ),
    ),
)

/**
 * 丰饶神（弗雷神使）能增幅多向 / 8 方向类卡片的形态下标：三转起。
 *
 * 不转 / 一转 / 二转的形态不可用——三转（弗雷圣神）起的能力才「可增幅多向类卡片」。
 */
private val FreyrAmplifyingForms: List<Int> =
    FreyrEnvoyCard.forms.indices.filter { FreyrEnvoyCard.forms[it].stage.ordinal >= CardStage.Third.ordinal }

/**
 * 四方向（多向类）卡的五向增幅槽：只放丰饶神，且只有三转及后续形态能增幅。
 *
 * 其余五向增幅卡（龙须面 / 五谷丰登 / 五行蛇）的名单只认 5 方向类卡片，不列进候选；
 * 丰饶神自己也是五向增幅卡，但三转（弗雷圣神）起的能力才「可增幅多向类卡片」，
 * 不转 / 一转 / 二转的形态不给出这一路用（[AmplifierRef.forms] 限定三转及后续形态）。
 * 8 方向类卡片（章鱼类）另见 [eightDirectionFiveWaySlot]。
 */
internal fun multiDirectionFiveWaySlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.FiveWay,
    candidates = listOf(
        AmplifierRef(
            cardId = FreyrEnvoyCard.id,
            category = AmplifierCategory.FiveWay,
            forms = FreyrAmplifyingForms,
        ),
    ),
)

/**
 * 8 方向类卡片（章鱼类）的五向增幅槽：只放龙须面（二转）与丰饶神（三转起）。
 *
 * 8 方向卡片的五向名单比 5 方向类窄：龙须面只有二转（佛跳墙龙须面）的能力
 * 「可为8方向卡片增加攻击力」才增幅它们，一转与不转不生效；
 * 丰饶神与多向类一样从三转起才生效（[FreyrAmplifyingForms]）。
 * 五谷丰登 / 五行蛇的名单不认 8 方向卡，不列进候选；
 * 候选顺序按 [CardLibrary.cards] 的登记顺序（龙须面在前）。
 */
internal fun eightDirectionFiveWaySlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.FiveWay,
    candidates = listOf(
        AmplifierRef(
            cardId = DragonWhiskerNoodleCard.id,
            category = AmplifierCategory.FiveWay,
            forms = DragonWhiskerNoodleCard.forms.indices.filter {
                DragonWhiskerNoodleCard.forms[it].stage == CardStage.Second
            },
        ),
        AmplifierRef(
            cardId = FreyrEnvoyCard.id,
            category = AmplifierCategory.FiveWay,
            forms = FreyrAmplifyingForms,
        ),
    ),
)

/**
 * 固定轨迹增幅槽：三张固定轨迹增幅卡任选其一。
 *
 * 固定轨迹是名单类增幅，按「子弹沿固定轨迹飞行」整类生效；元宝饺子鼎
 * （类海星类/旋涡类）、A 型穿透类/C.固定轨迹类的 6 张卡（迷你披萨炉 / 灯影花糕 /
 * 鲁班神使 / 神农氏神使 / 赖皮蛇 / 炎凰马）与持续型/C.固定轨迹类的 2 张卡
 * （啵啵跳跳糖 / 奇门马）吃这一路（见 [AttackRoutes.FixedPath]），
 * 三张增幅卡全部形态都能增幅。
 */
internal fun fixedPathSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.FixedPath,
    candidates = AmplifierCards.fixedPath.map { AmplifierRef(it.id, AmplifierCategory.FixedPath) },
)

/** 反弹增伤槽：五张反弹卡任选其一，加值是固定增伤，落在攻击力公式外层。 */
internal fun reboundSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Rebound,
    candidates = AmplifierCards.rebound.map { AmplifierRef(it.id, AmplifierCategory.Rebound) },
)

/**
 * 全能增幅槽：只放战旗马。
 *
 * 全能增幅不并进子弹 / 名单两段链条：它的数值是「额外一份总攻击力」的附加比例
 * （战旗马不转 0.38 即 +38%，二转 2.5 即 +250%），落在公式最后一项，
 * 小贴士里的「单独在场 +1」由游戏按公式自行结算，计算器不另设分支。
 * 战旗马有两个形态行但三个形态（战旗马 / 飞天战旗马 / 燎原战旗马），形态按向下对应取
 * （选飞天战旗马用不转倍率）。11 周年美食盒子也是全能增幅，先不放进候选。
 */
internal fun universalSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Universal,
    candidates = listOf(AmplifierRef(WarBannerHorseCard.id, AmplifierCategory.Universal)),
)

/**
 * 产能增幅槽：炎焱兔与防萤草灯笼二转任选其一（按 [CardLibrary.cards] 登记顺序）。
 *
 * 产火卡的「火苗产量」吃产能增幅：炎焱兔按倍率乘在火苗单值上（向下取整，再乘朵数）；
 * 防萤草灯笼只限二转「圣辉防萤草灯」、固定 ×1.3（不看星级与拐卡自身加成，界面隐藏拐卡星级卡片）；
 * 与攻击力公式不是同一套口径，由 [ProductionInputs] 单独结算。
 * 储能产火里的烈火虎也挂这个槽位，但只用于人话解释的「单朵XX」增幅（不算一轮总产量）；
 * 特殊型（地心火栗 / 花火龙这类）产量记在星级上，只展示原始数据，不挂槽位。
 */
internal fun productionSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Production,
    candidates = AmplifierCards.production.map { card ->
        val fixed = card.fixedAmplifier?.takeIf { it.category == AmplifierCategory.Production }
        AmplifierRef(
            cardId = card.id,
            category = AmplifierCategory.Production,
            // 固定倍率拐卡只列生效的那一个形态；其余卡为空 = 全部形态。
            forms = fixed?.let { listOf(it.formIndex) }.orEmpty(),
            fixedValue = fixed?.value,
        )
    },
)
