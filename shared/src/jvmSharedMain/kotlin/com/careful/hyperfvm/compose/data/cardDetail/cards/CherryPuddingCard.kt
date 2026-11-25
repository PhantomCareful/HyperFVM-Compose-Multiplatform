package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 樱桃反弹布丁：普通卡，反弹类，CSV `card_data_1.csv` 的「樱桃反弹布丁」一行。
 *
 * 形态：樱桃反弹布丁 → 节能反弹布丁（能量消耗减少）→ 热量反弹布丁（反弹附加攻击力）。
 * 星级表两条曲线：体力与二转附加伤害；附加伤害是固定加值，落在攻击力公式外层的「反弹」一项。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 */
internal object CherryPuddingCard : DefenseCard {

    override val id: String = "x111911c0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "樱桃反弹布丁",
            image = "x111911c0",
            stage = CardStage.Base,
            ability = "可以将卡片的子弹反弹至相反方向",
        ),
        CardForm(
            name = "节能反弹布丁",
            image = "x111911ce",
            stage = CardStage.First,
            ability = "能量消耗减少",
        ),
        CardForm(
            name = "热量反弹布丁",
            image = "x111911cf",
            stage = CardStage.Second,
            ability = "反弹附加攻击力",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "7",
        category = "反弹类",
        energy = "100/75/75",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null，页面自动隐藏。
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
                        150.0, 170.0, 210.0, 250.0, 290.0, 330.0, 370.0, 410.0,
                        450.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "二转反弹增伤",
            kind = StatKind.Rebound,
            amplifierCategory = AmplifierCategory.Rebound,
            rows = listOf(
                StatRow(
                    label = "二转反弹增伤",
                    kind = StatKind.Rebound,
                    values = stars(
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 24.0,
                        26.0, 40.0, 45.0, 60.0, 80.0, 100.0, 120.0, 140.0,
                        160.0,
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
                TransferCertificatePiece(image = "x13611045", layer = "25"),
                TransferCertificatePiece(image = "x13612045", layer = "30"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3000",
            totalPrice = "9000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621045", layer = "80"),
                TransferCertificatePiece(image = "x13622045", layer = "80"),
                TransferCertificatePiece(image = "x13623045", layer = "80"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "变为白天卡"),
    )

    // CSV 的 additional_info 里只有一条食神谱，名字与加成都在分号分隔的原文里。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "菠萝布丁", effect = "体力提升40%", image = "card_data_cookery_1_7"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加伤害说明
        - 无论是先过火还是先反弹，总伤害皆为：**(子弹原攻击力+反弹附伤)×火盆倍率**
        """.trimIndent()

    // 相关卡片：这张卡是「忒提丝神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ThetisEnvoyCard)

    /**
     * 这张卡自己能被哪些拐增幅。
     *
     * CSV 里没有为反弹卡单独记白名单；等「各种数据」版块开始做反弹增伤计算时，
     * 再按目标卡的星表与附加说明反查哪些攻击卡的子弹能吃到它。
     */
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
