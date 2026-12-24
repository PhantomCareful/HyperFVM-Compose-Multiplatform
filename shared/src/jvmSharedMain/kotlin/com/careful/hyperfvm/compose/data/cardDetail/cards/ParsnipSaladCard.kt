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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 防风草沙拉：普通卡（强力辅助类/特殊增益/A.定点保护）。
 *
 * 形态：防风草沙拉（每隔一段时间为3×3范围的卡片抵御一次龙卷风）→ 蛋黄酱防风草
 * （范围扩大到5×5，并可以加少量血）；二转暂未开放，只记两个形态。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，
 * 提升的是「作用间隔」（10 → 3 秒，技能书 x12257010..x12257040）。没有分解兑换数据；
 * 转职凭证只有一转（1350×2=2700 威望，解锁 15 / 15，凭证图 x13611151 / x13612151）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object ParsnipSaladCard : DefenseCard {

    override val id: String = "x11121060"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "防风草沙拉",
            image = "x11121060",
            stage = CardStage.Base,
            ability = "每隔一段时间为3×3范围的卡片抵御一次龙卷风",
        ),
        CardForm(
            name = "蛋黄酱防风草",
            image = "x1112106e",
            stage = CardStage.First,
            ability = "范围扩大到5×5，并可以加少量血",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "30",
        cooldown = "可强化",
        category = "强力辅助类/特殊增益/A.定点保护",
        energy = "125",
        subCard = "差卡😡",
    )

    // 星级：0~16 星，只有一条「冷却时间」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        60.0, 59.0, 58.0, 57.0, 56.0, 55.0, 54.0, 53.0,
                        52.0, 50.0, 48.0, 45.0, 40.0, 35.0, 30.0, 25.0,
                        20.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；提升的是作用间隔。
    override val skill: CardSkill = CardSkill(
        title = "作用间隔",
        detail = "作用间隔",
        values = skillValues(
            10.0, 9.5, 9.0, 8.0, 7.0, 6.0, 5.0, 4.0,
            3.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12257010", "x12257020", "x12257030", "x12257040"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证：只有一转，按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1350",
            totalPrice = "2700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611151", layer = "15"),
                TransferCertificatePiece(image = "x13612151", layer = "15"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3/5×5"),
        CardTrait(title = "一转", content = "3×3范围加10点血"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明保存在小贴士。
    override val notes: String = """
        ## 附加说明
        - 7技能即可无间隔防风，也可以用来防雷城的车
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
