package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 瓜皮护罩：普通卡（防御类/护罩类/A.反伤护罩）。
 *
 * 形态：瓜皮护罩（阻挡老鼠的进攻，保护被它罩住的卡片）→ 尖刺瓜皮护罩（对啃他的老鼠造成一定伤害）→
 * 锋芒瓜皮护罩（受伤后可以自愈）。星级曲线（0~16 星）只有一条体力曲线（500 → 1740）；
 * M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」（30 → 12），
 * 技能点 500 / 750 / 1000 / 1250 / 1500 / 1750 / 2000 / 8000，技能书 x12220510..x12220540。
 * 转职凭证：一转凭证 450 / 900（x13611038 层 15、x13612038 层 25）；二转凭证 3500 / 10500
 * （x13621038 层 35、x13622038 层 40、x13623038 层 45）。没有可展示的分解兑换数据；
 * 食神谱「冰镇西瓜」体力提升 20%，记在 [cookeries]；没有图鉴与真爱结晶。
 * 一转 / 二转变化拆进 [traits]，反伤说明保存在 [notes]。
 *
 * 售后服务：只负责阻挡老鼠的进攻并反伤，没有攻击力星级表，不做攻击力计算，
 * 也不挂拐卡槽位。
 */
internal object MelonShieldCard : DefenseCard {

    override val id: String = "x11240010"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "瓜皮护罩",
            image = "x11240010",
            stage = CardStage.Base,
            ability = "阻挡老鼠的进攻，保护被它罩住的卡片",
        ),
        CardForm(
            name = "尖刺瓜皮护罩",
            image = "x1124001e",
            stage = CardStage.First,
            ability = "对啃他的老鼠造成一定伤害",
        ),
        CardForm(
            name = "锋芒瓜皮护罩",
            image = "x1124001f",
            stage = CardStage.Second,
            ability = "受伤后可以自愈",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/护罩类/A.反伤护罩",
        energy = "125",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条体力曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        500.0, 540.0, 580.0, 620.0, 680.0, 740.0, 800.0, 880.0, 960.0,
                        1040.0, 1140.0, 1240.0, 1340.0, 1440.0, 1540.0, 1640.0, 1740.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 18.0, 15.0,
            12.0,
        ),
        costs = listOf(500, 750, 1000, 1250, 1500, 1750, 2000, 8000),
        costImages = listOf("x12220510", "x12220520", "x12220530", "x12220540"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "450",
            totalPrice = "900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611038", layer = "15"),
                TransferCertificatePiece(image = "x13612038", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3500",
            totalPrice = "10500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621038", layer = "35"),
                TransferCertificatePiece(image = "x13622038", layer = "40"),
                TransferCertificatePiece(image = "x13623038", layer = "45"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "3×3范围100%伤害反伤，可铲触"),
        CardTrait(title = "二转", content = "受到**小于**当前体力值的伤害时，获得50%减伤"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "冰镇西瓜", effect = "体力提升20%", image = "card_data_cookery_1_4"),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 反伤：反弹所受到的伤害数值并扣除对应体力，可超越自身体力值
    """.trimIndent()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
