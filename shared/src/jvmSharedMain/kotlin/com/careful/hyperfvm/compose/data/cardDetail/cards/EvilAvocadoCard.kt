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
 * 邪恶牛油果：普通卡，CSV `card_data_1.csv` 的「邪恶牛油果」一行。
 *
 * 形态：邪恶牛油果 → 沙沙牛油果 → 桑巴牛油果。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。
 * 没有可展示的分解兑换数据。
 * 没有食神谱，也没有真爱结晶。
 *
 * 售后服务：这是海星类里的特例——CSV 的拐卡名单是「无」，**不能被任何五向增幅卡增幅**，
 * 所以只挂全能增幅槽（[universalSlot]），不挂五向槽，也不挂反弹槽（子弹不会被反弹）。
 * 子弹向 0°、±35.26° 三个方向扇射，攻击力计算照常走 [AttackRoutes.SeaStarFiveWay]。
 */
internal object EvilAvocadoCard : DefenseCard {

    override val id: String = "x11122910"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "邪恶牛油果",
            image = "x11122910",
            stage = CardStage.Base,
            ability = "向前方发射3发扇形穿透飞镖子弹",
        ),
        CardForm(
            name = "沙沙牛油果",
            image = "x1112291e",
            stage = CardStage.First,
            ability = "攻击附加减速效果",
        ),
        CardForm(
            name = "桑巴牛油果",
            image = "x1112291f",
            stage = CardStage.Second,
            ability = "每路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/A.扇形类",
        energy = "210",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        80.0, 90.0, 100.0, 120.0, 140.0, 160.0, 190.0, 220.0,
                        260.0, 310.0, 400.0, 500.0, 650.0, 800.0, 950.0, 1100.0,
                        1250.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.1,
            1.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0410", "x122a0420", "x122a0430", "x122a0440"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量、方向与一转减速各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/2"),
        CardTrait(title = "子弹方向", content = "0°、±35.26°"),
        CardTrait(title = "一转", content = "子弹附带减速效果，减速1.5秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 「穿透」「减速」取自 CSV additional_info 的 🪡 / 🧊 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "穿透", content = "子弹附带穿透效果"),
        CardAttribute(title = "减速", content = "一转后，子弹附带减速效果，减速1.5秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 可攻击陆、空鼠军
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
