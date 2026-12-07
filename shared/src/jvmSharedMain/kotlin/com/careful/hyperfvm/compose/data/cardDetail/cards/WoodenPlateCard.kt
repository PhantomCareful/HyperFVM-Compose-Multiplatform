package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 木盘子：普通卡，承载类/木盘类，CSV `card_data_1.csv` 的「木盘子」一行。
 *
 * 形态：木盘子 → 友情木盘子（不消耗能量）→ 坚韧木盘子（被啃咬后立即产生1次爆炸）。
 * 星级表只有一条体力曲线，是承载卡最朴素的一档。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * CSV 的 `additional_info` 是「无」，没有食神谱、图鉴与附加说明。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 */
internal object WoodenPlateCard : DefenseCard {

    override val id: String = "x11370015"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "木盘子",
            image = "x11370015",
            stage = CardStage.Base,
            ability = "只能放在水上，可以用来承载其他防御卡",
        ),
        CardForm(
            name = "友情木盘子",
            image = "x1137001e",
            stage = CardStage.First,
            ability = "不消耗能量",
        ),
        CardForm(
            name = "坚韧木盘子",
            image = "x1137001f",
            stage = CardStage.Second,
            ability = "被啃咬后立即产生1次爆炸",
        ),
    )

    // 耗能取自 CSV 的 `price` 列：不转 25，一转后不耗能。
    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "承载类/木盘类",
        energy = "25/0/0",
        subCard = "差卡😡/好卡😀/好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 130.0,
                        150.0, 170.0, 200.0, 230.0, 260.0, 290.0, 320.0, 350.0,
                        380.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            7.0, 6.5, 6.0, 5.5, 5.0, 4.5, 4.0, 3.5,
            3.0,
        ),
        costs = listOf(800, 1200, 1600, 2000, 2400, 2800, 3200, 8000),
        costImages = listOf("x12220b10", "x12220b20", "x12220b30", "x12220b40"),
    )

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "450",
            totalPrice = "900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611018", layer = "5"),
                TransferCertificatePiece(image = "x13612018", layer = "10"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3800",
            totalPrice = "11400",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621018", layer = "15"),
                TransferCertificatePiece(image = "x13622018", layer = "20"),
                TransferCertificatePiece(image = "x13623018", layer = "25"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "首次啃咬造成3×3十字灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    /**
     * 这张卡自己能被哪些拐增幅。
     *
     * 承载卡不发子弹、也不参与攻击力计算，CSV 里也没有拐卡白名单，拐槽留空。
     */
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
