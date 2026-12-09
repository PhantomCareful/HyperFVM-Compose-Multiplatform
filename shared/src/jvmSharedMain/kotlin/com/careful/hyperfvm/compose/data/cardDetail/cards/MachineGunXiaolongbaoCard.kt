package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 机枪小笼包：普通卡（管线类/传统直线类），CSV `card_data_1.csv` 的「机枪小笼包」一行。
 *
 * 形态：机枪小笼包 → 竹筒机枪小笼包 → 格林机枪笼包。
 * 冷却时间由技能提升（CSV 的 `cooldown` 写「技能可提升」），技能数据 Lv0~Lv8 共 9 级。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 真爱结晶按 `card_desc.xml` 的「机枪小笼包结晶」（0x14900012）补，攻击力 ×1.01~×1.5。
 * 「以双层小笼包为底座」是卡片属性，收进「查看卡片属性」弹层；CSV 没有附加说明。
 * CSV 的 `corresponding_fusion_card_name` 是「机枪菠萝面包」「机枪咖啡杯」：二转形态格林机枪笼包
 * 参与机枪咖啡杯的初级融合，已通过「相关卡片」互跳（[MachineGunCoffeeCupCard]）；
 * 机枪菠萝面包还没迁。
 *
 * 售后服务：子弹只往正前方一条直线飞（[AttackRoutes.StraightLine]），吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。
 */
internal object MachineGunXiaolongbaoCard : DefenseCard {

    override val id: String = "x11930010"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "机枪小笼包",
            image = "x11930010",
            stage = CardStage.Base,
            ability = "射速最高(需要放在双层小笼包上)",
        ),
        CardForm(
            name = "竹筒机枪小笼包",
            image = "x1193001e",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "格林机枪笼包",
            image = "x1193001f",
            stage = CardStage.Second,
            ability = "一次多发出2发子弹(6发)",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "传统直线类",
        energy = "250+/250/250",
        subCard = "好卡😀",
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
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 47.0, 44.0, 41.0, 37.0, 33.0, 29.0, 24.0,
            19.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12220110", "x12220120", "x12220130", "x12220140"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611010", layer = "20"),
                TransferCertificatePiece(image = "x13612010", layer = "30"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2900",
            totalPrice = "8700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621010", layer = "35"),
                TransferCertificatePiece(image = "x13622010", layer = "40"),
                TransferCertificatePiece(image = "x13623010", layer = "45"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "4/4/6"),
        CardTrait(title = "攻速", content = "固定1.3秒"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "南翔小笼包", effect = "体力提升20%", image = "card_data_cookery_1_1"),
        CardCookery(name = "王府井包子", effect = "冷却时间减少1秒", image = "card_data_cookery_2_1"),
        CardCookery(name = "狗不理包子", effect = "攻击力提升10%", image = "card_data_cookery_3_1"),
    )

    override val collections: List<String> = emptyList()

    override val crystal: CardCrystal = CardCrystal(
        name = "机枪小笼包结晶",
        image = "x14900012",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "需要底座", content = "以双层小笼包为底座"),
    )

    override val notes: String = ""

    // 相关卡片：二转形态格林机枪笼包参与融合卡机枪咖啡杯的初级融合
    // （CSV 的 corresponding_fusion_card_name 是「机枪菠萝面包」「机枪咖啡杯」；
    // 机枪菠萝面包还没迁）。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(MachineGunCoffeeCupCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLine
}
