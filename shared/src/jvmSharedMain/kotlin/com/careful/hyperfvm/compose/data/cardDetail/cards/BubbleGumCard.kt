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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 泡泡糖：普通卡，强力辅助类/变道控制聚怪，CSV `card_data_1.csv` 的「泡泡糖」一行。
 *
 * 形态：泡泡糖 → 大大泡泡糖（泡泡持续时间延长）→ 萄萄泡泡糖（泡泡消失产生爆炸）。
 * 星级表按 CSV 的 `star_detail` 拆两块：冷却时间与体力。
 * 技能是准备时间（15 秒 → 5 秒），技能书图取自 `skill_image_id_*`。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证；也没有分解兑换数据。
 * `transfer_change` 的两条（作用时间、二转消失伤害）进人话解释；
 * `additional_info` 的「无法放在水盘上」进小贴士。
 *
 * 二转「萄萄泡泡糖」是融合卡「葡萄味软糖」初级融合的材料（[relatedFusionCard]）。
 * 这张卡不发子弹、也不参与攻击力计算，拐槽留空。
 */
internal object BubbleGumCard : DefenseCard {

    override val id: String = "x11120430"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "泡泡糖",
            image = "x11120430",
            stage = CardStage.Base,
            ability = "泡泡糖放置一段时间后，变成黏住老鼠的泡泡",
        ),
        CardForm(
            name = "大大泡泡糖",
            image = "x1112043e",
            stage = CardStage.First,
            ability = "泡泡持续时间延长",
        ),
        CardForm(
            name = "萄萄泡泡糖",
            image = "x1112043f",
            stage = CardStage.Second,
            ability = "泡泡消失产生爆炸",
        ),
    )

    // 耗能取自 CSV 的 `price` 列（三个形态都写 155）。
    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "可强化",
        category = "强力辅助类/变道控制聚怪",
        energy = "155",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        30.0, 29.0, 28.0, 27.0, 26.0, 25.0, 24.0, 22.0,
                        20.0, 18.0, 16.0, 14.0, 12.0, 10.0, 9.0, 8.0,
                        7.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        50.0, 50.0, 50.0, 60.0, 60.0, 60.0, 70.0, 70.0,
                        80.0, 90.0, 100.0, 110.0, 130.0, 150.0, 170.0, 200.0,
                        250.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "准备时间",
        detail = "准备时间",
        values = skillValues(
            15.0, 14.0, 13.0, 12.0, 11.0, 10.0, 9.0, 8.0,
            5.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258310", "x12258320", "x12258330", "x12258340"),
    )

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    /** CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。 */
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，两条按作用时间与二转消失伤害拆开。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用时间", content = "15/25/**15**秒"),
        CardTrait(title = "二转", content = "泡泡消失造成900灰烬伤害"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 无法放在水盘上
    """.trimIndent()

    // 相关卡片：二转是葡萄味软糖初级融合的材料；写成 getter，两边互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(GrapeGummyCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
