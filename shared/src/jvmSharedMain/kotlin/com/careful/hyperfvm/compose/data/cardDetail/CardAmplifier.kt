package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 一个增幅槽位的选择：挂哪张拐卡、按几星算。
 *
 * 拐卡的倍率跟着自己的星级走，不同玩家的拐卡星级不一样，所以星级必须能单独调；
 * 默认取星级 0——星级 0 是「不强化」的基准，也不会踩到火盆 16 星那种被上限规则
 * 强制归零的格子。
 */
internal data class AmplifierPick(
    /** 选中的拐卡 id（[DefenseCard.id]）；null 表示这一路不挂增幅源。 */
    val cardId: String? = null,
    /** 选中的星级：0~16。 */
    val star: Int = 0,
)

/**
 * 「售后服务」里增幅源小节的全部选择。
 *
 * 按类别存：一张攻击卡每种增幅类别最多吃一张拐卡（同类互斥，游戏里同时出现只取倍率大的那张），
 * 平射与五向这类不同类别互不影响，可以同时挂。
 */
internal data class AmplifierSelection(
    val picks: Map<AmplifierCategory, AmplifierPick> = emptyMap(),
) {
    /** 某个槽位的选择；没动过的槽位按「不挂」算。 */
    fun pickAt(category: AmplifierCategory): AmplifierPick = picks[category] ?: AmplifierPick()

    fun withPick(category: AmplifierCategory, pick: AmplifierPick): AmplifierSelection =
        copy(picks = picks + (category to pick))
}

/**
 * 一个生效的增幅源：哪张拐卡、这一格算出来多少。
 *
 * [value] 是倍率（平射 / 投掷 / 名单类 / 全能）或固定加值（反弹增伤），
 * 已按星级与强制归零上限处理过。
 */
internal class AmplifierValue(
    /** 拐卡本身。 */
    val card: DefenseCard,
    /** 这一格的数值。 */
    val value: Double,
    /** 选中的星级，展示用。 */
    val star: Int,
)

/**
 * 按 [ref] 取 [star] 星下的增幅数值；取不到有效数值时返回 null。
 *
 * 一张拐卡常有「不转 / 二转」两条倍率行（火盆、金牛座、弗雷神使都是），
 * 这里固定取**最后一行**（转职后的那条）：拐卡按满配算，玩家自己的星级由滑杆调。
 *
 * 星级取到 0 表示这一格已被上限规则强制归零（火盆 16 星的 3.74 > 3.52），
 * 这类格子按「不生效」处理而不是 0 倍：0 倍会把整条攻击力乘没。
 */
internal fun amplifierValue(ref: AmplifierRef, star: Int): AmplifierValue? {
    val card = CardLibrary.cardOf(ref.cardId) ?: return null
    val row = card.amplifierBlock(ref.category)?.rows?.lastOrNull() ?: return null
    val safeStar = star.coerceIn(0, StarLevel.Count - 1)
    val raw = (row.values.getOrNull(safeStar) as? StatValue.Num)?.value ?: return null
    val value = amplified(raw, 0.0, row.cap)
    if (value == 0.0) return null
    return AmplifierValue(card = card, value = value, star = safeStar)
}

/** 槽位里选中的那张候选；没选、或选的卡已不在候选里时返回 null。 */
internal fun AmplifierSlot.selectedRef(pick: AmplifierPick): AmplifierRef? =
    candidates.firstOrNull { it.cardId == pick.cardId }

/**
 * 槽位的默认选择：星级 0，候选里倍率最大的那张。
 *
 * 与游戏内「同类增幅同时出现只取倍率大的那张」一致；玩家可以改成自己实际持有的那张。
 */
internal fun AmplifierSlot.defaultPick(): AmplifierPick {
    val best = candidates
        .mapNotNull { ref -> amplifierValue(ref, 0)?.let { ref to it.value } }
        .maxByOrNull { it.second }
        ?: return AmplifierPick()
    return AmplifierPick(cardId = best.first.cardId)
}

/** 这张卡全部槽位的默认选择：每个槽位各取倍率最大的候选。 */
internal fun List<AmplifierSlot>.defaultSelection(): AmplifierSelection =
    AmplifierSelection(associate { slot -> slot.category to slot.defaultPick() })

/** 这张卡当前全部生效的增幅源，按类别索引；选择与候选对不上、或该星级不生效时整项缺席。 */
internal fun DefenseCard.amplifierValues(selection: AmplifierSelection): Map<AmplifierCategory, AmplifierValue> =
    buildMap {
        amplifierSlots.forEach { slot ->
            val pick = selection.pickAt(slot.category)
            val ref = slot.selectedRef(pick) ?: return@forEach
            amplifierValue(ref, pick.star)?.let { put(slot.category, it) }
        }
    }

/**
 * 平射增幅槽：七张平射增幅卡任选其一。
 *
 * 平射是子弹类增幅，按「子弹走直线」整类生效，水管类与四方向卡的水平方向都吃它。
 */
internal fun straightSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Straight,
    candidates = AmplifierCards.straight.map { AmplifierRef(it.id, AmplifierCategory.Straight) },
)

/** 五向增幅槽：四张五向增幅卡任选其一（只有四方向 / 五向卡有这一槽）。 */
internal fun fiveWaySlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.FiveWay,
    candidates = AmplifierCards.fiveWay.map { AmplifierRef(it.id, AmplifierCategory.FiveWay) },
)

/** 反弹增伤槽：五张反弹卡任选其一，加值是固定附伤，落在攻击力公式外层。 */
internal fun reboundSlot(): AmplifierSlot = AmplifierSlot(
    category = AmplifierCategory.Rebound,
    candidates = AmplifierCards.rebound.map { AmplifierRef(it.id, AmplifierCategory.Rebound) },
)
