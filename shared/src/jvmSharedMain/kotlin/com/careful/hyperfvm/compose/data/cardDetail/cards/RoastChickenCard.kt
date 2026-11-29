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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 烧鸡：普通卡，竞技类，CSV `card_data_1.csv` 的「烧鸡」一行。
 *
 * 形态：烧鸡 → 美味烤鸡 → 奥尔良烤鸡。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * 没有可展示的分解兑换数据。
 * 食神谱两条都记在 [cookeries]；没有图鉴，也没有真爱结晶。
 *
 * 售后服务：竞技类直接打对方区域（[AttackRoutes.ArenaStrike]），自己不发子弹，不挂拐卡槽位；
 * 但食神谱「劲爆鸡米花」有攻击力提升10%，所以攻击力计算表照常出列：
 * 这一路吃不到任何子弹类 / 名单类增幅，只有食神谱、图鉴、结晶这些内部四段生效。
 */
internal object RoastChickenCard : DefenseCard {

    override val id: String = "x11150014"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "烧鸡",
            image = "x11150014",
            stage = CardStage.Base,
            ability = "给对方区域造成伤害",
        ),
        CardForm(
            name = "美味烤鸡",
            image = "x1115001e",
            stage = CardStage.First,
            ability = "耗能减少",
        ),
        CardForm(
            name = "奥尔良烤鸡",
            image = "x1115001f",
            stage = CardStage.Second,
            ability = "给对方区域的2格造成伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "竞技类",
        energy = "100/70/70",
        subCard = "中卡😭/好卡😀/好卡😀",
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
                        10.0, 11.0, 12.0, 13.0, 14.0, 15.0, 16.0, 17.0,
                        20.0, 24.0, 30.0, 38.0, 49.0, 60.0, 71.0, 82.0,
                        93.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611015", layer = "20"),
                TransferCertificatePiece(image = "x13612015", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2900",
            totalPrice = "8700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621015", layer = "65"),
                TransferCertificatePiece(image = "x13622015", layer = "70"),
                TransferCertificatePiece(image = "x13623015", layer = "75"),
            ),
        ),
    )

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "劲爆鸡米花", effect = "攻击力提升10%", image = "card_data_cookery_2_4"),
        CardCookery(name = "鸡丝银鱼汤", effect = "冷却时间减少1秒", image = "card_data_cookery_3_2"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = emptyList()

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ArenaStrike
}
