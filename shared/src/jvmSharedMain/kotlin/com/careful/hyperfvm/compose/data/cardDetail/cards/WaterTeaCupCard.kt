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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 水上茶杯：普通卡（管线类/传统直线类），CSV `card_data_1.csv` 的「水上茶杯」一行。
 *
 * CSV 只有一个形态：一转、二转都标着「暂未开放」，所以形态列表只有不转一张。
 * 星级表只有一条「攻击力」行；技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有转职凭证、分解兑换与真爱结晶。CSV 的 `corresponding_auxiliary_card` 是「无」：
 * 没有专属拐卡（名单类 / 子弹类增幅都吃不到），但战旗马的全能增幅仍然生效（实机确认），
 * 所以只挂全能槽（[universalSlot]）；子弹仍走单向直线路线
 * （[AttackRoutes.StraightLineNoAmplifier]，只吃全能增幅），「各种数据」里照常出增幅攻击力列。
 *
 * `sub_card` 的星级评价后面还跟着一行 HTML 图片彩蛋（`znbbcqj`），只取星级文字。
 */
internal object WaterTeaCupCard : DefenseCard {

    override val id: String = "x11431014"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "水上茶杯",
            image = "x11431014",
            stage = CardStage.Base,
            ability = "不需要火苗就能使用",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "20",
        category = "传统直线类",
        energy = "0",
        subCard = "差卡😡",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0,
                        32.0, 40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0,
                        145.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12210310", "x12210320", "x12210330", "x12210340"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3格"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLineNoAmplifier
}
