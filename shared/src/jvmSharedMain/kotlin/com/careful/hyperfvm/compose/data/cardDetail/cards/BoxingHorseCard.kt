package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 拳皇马：生肖卡（杂项类/近战类/A.拳击类），CSV `card_data_4.csv` 的「拳皇马」一行。
 *
 * 形态：拳皇马 → 格斗拳皇马（伤害递增）→ 传奇拳皇马（旋转攻击范围扩大）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`（全是 0），货币是「生肖宝珠」；凭证一栏留空。
 * 人话解释取自 `transfer_change`（攻击格数、旋转拳攻击范围与一转递增伤害）；
 * 附加说明照 CSV 的 🤔 小节保存进 [notes]（旋转拳机制说明与附加说明两小节）。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 售后服务：近身攻击前方老鼠，没有子弹飞行过程，CSV 拐卡名单是「无」，走近战路线
 * （[AttackRoutes.MeleeStrike]）：吃不到任何名单类 / 子弹类增幅，只挂全能槽（[universalSlot]）。
 */
internal object BoxingHorseCard : DefenseCard {

    override val id: String = "x11122810"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "拳皇马",
            image = "x11122810",
            stage = CardStage.Base,
            ability = "短距离攻击前方4格内老鼠，并几率打出附加眩晕效果的旋转拳",
        ),
        CardForm(
            name = "格斗拳皇马",
            image = "x1112281e",
            stage = CardStage.First,
            ability = "伤害递增",
        ),
        CardForm(
            name = "传奇拳皇马",
            image = "x1112281f",
            stage = CardStage.Second,
            ability = "旋转攻击范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "杂项类/近战类/A.拳击类",
        energy = "260",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击力」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        75.0, 90.0, 105.0, 120.0, 150.0, 180.0, 210.0, 255.0,
                        300.0, 345.0, 390.0, 460.0, 560.0, 660.0, 760.0, 860.0,
                        960.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.8, 1.75, 1.7, 1.65, 1.6, 1.55, 1.5, 1.4,
            1.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12294210", "x12294220", "x12294230", "x12294240"),
    )

    // 分解兑换：CSV 的 decompose_* / get_* 全是 0，行结构按生肖卡模板补齐。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122810", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112281e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112281f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12294210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12294220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12294230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12294240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611323", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612323", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621323", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622323", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623323", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，三条按属性 / 阶段拆出标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击格数", content = "5（攻击范围包含自身所在格）"),
        CardTrait(title = "旋转拳", content = "对6×3/6×3/6×5（左1格右4格）范围陆、空、地鼠军（非主流和幽灵除外）造成1.5/3/3倍伤害，眩晕2秒"),
        CardTrait(
            title = "一转",
            content = "每只老鼠受到的每3n次攻击分别造成1/1.5/2倍伤害（n∈N），以此循环",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明：CSV 的 additional_info 两个小节都以 🤔 开头，照原文保存。
    override val notes: String = """
        ## 附加说明
        - 无法攻击后方鼠军
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.MeleeStrike
}
