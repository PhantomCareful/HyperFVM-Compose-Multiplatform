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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 咖啡杯：普通卡（管线类/传统直线类），CSV `card_data_1.csv` 的「咖啡杯」一行。
 *
 * 形态：咖啡杯 → 花纹咖啡杯 → 骨瓷咖啡杯。
 * 星级曲线、技能与凭证照 CSV 与 `card_desc.xml` 反查；食神谱只有咖啡奶茶、猫屎咖啡两条。
 * 没有真爱结晶：`card_desc.xml` 里的「咖啡杯」没有结晶道具，不挂结晶。
 *
 * 售后服务：CSV 的 `corresponding_auxiliary_card` 是「无」：没有专属拐卡（名单类 / 子弹类
 * 增幅都吃不到），但战旗马的全能增幅仍然生效（实机确认），所以只挂全能槽（[universalSlot]）；
 * 它自己的子弹仍走攻击路线（[AttackRoutes.StraightLine]），
 * 猫屎咖啡的「攻击力提升10%」要算进「各种数据」的攻击力表。
 * CSV 的 `corresponding_fusion_card_name` 是「机枪咖啡杯」「三叠咖啡杯」：二转形态骨瓷咖啡杯
 * 参与机枪咖啡杯的初级与灵魂融合；两个融合结果名字不同，相关卡片里各列一条
 * （[MachineGunCoffeeCupCard]），不合并。
 */
internal object CoffeeCupCard : DefenseCard {

    override val id: String = "x11131034"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "咖啡杯",
            image = "x11131034",
            stage = CardStage.Base,
            ability = "不需要火苗就能使用",
        ),
        CardForm(
            name = "花纹咖啡杯",
            image = "x1113103e",
            stage = CardStage.First,
            ability = "攻击范围一行",
        ),
        CardForm(
            name = "骨瓷咖啡杯",
            image = "x1113003f",
            stage = CardStage.Second,
            ability = "白天可使用",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "传统直线类",
        energy = "0",
        subCard = "差卡😡/好卡😀/好卡😀",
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
        costImages = listOf("x12210210", "x12210220", "x12210230", "x12210240"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611011", layer = "10"),
                TransferCertificatePiece(image = "x13612011", layer = "20"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2900",
            totalPrice = "8700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621011", layer = "45"),
                TransferCertificatePiece(image = "x13622011", layer = "55"),
                TransferCertificatePiece(image = "x13623011", layer = "60"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3格/1行/1行"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "咖啡奶茶", effect = "冷却时间减少1秒", image = "card_data_cookery_1_2"),
        CardCookery(name = "猫屎咖啡", effect = "攻击力提升10%", image = "card_data_cookery_2_2"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：二转形态骨瓷咖啡杯参与机枪咖啡杯的初级与灵魂融合。两个融合结果的名字
    // 不同（机枪咖啡杯 / 三叠咖啡杯），按 CSV 的名字各列一条，不合并。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(MachineGunCoffeeCupCard, CardStage.FusionInitial) +
            relatedFusionCard(MachineGunCoffeeCupCard, CardStage.FusionSoul)

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLine
}
