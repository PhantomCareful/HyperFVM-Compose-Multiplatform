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
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 耗油双菇：普通卡（专业防空/陆空兼备类/B），CSV `card_data_1.csv` 的「耗油双菇」一行。
 *
 * 形态：耗油双菇 → 伯爵耗油双菇 → 皇家耗油双菇。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图从 `card_desc.xml` 反查
 * （一转 25/25 层对应 A/B 两件，二转 50/50/50 层对应 A/B/C 三件）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （对空 / 对地，对空在前）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * 技能书沿用同一套「耗油双菇」技能书（x12260410..40，融合卡热狗耗油双菇也用它）。
 * 没有可展示的分解兑换数据；`card_desc.xml` 里没有「耗油双菇结晶」，不挂结晶。
 * 食神谱「奇境下午茶」攻击力 +15%。
 * CSV 的 `corresponding_fusion_card_name` 是融合卡「热狗耗油双菇」，二转形态皇家耗油双菇
 * 参与那张卡的初级融合，已通过「相关卡片」互跳（[HotdogMushroomCard]）；没有对应金卡。
 *
 * 售后服务：对空对地都是直线炮弹，空地同级、对地可过火，CSV 的拐卡名单是「平射增幅卡」，
 * 两行子弹都吃平射增幅（[AttackRoutes.GroundAirStraight]），挂平射与全能两个槽位；
 * 陆空兼备类不支持反弹，不挂反弹槽。
 */
internal object OysterMushroomCard : DefenseCard {

    override val id: String = "x11120690"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "耗油双菇",
            image = "x11120690",
            stage = CardStage.Base,
            ability = "同时向前发射对陆和对空子弹各2发",
        ),
        CardForm(
            name = "伯爵耗油双菇",
            image = "x1112069e",
            stage = CardStage.First,
            ability = "增加1发对空子弹",
        ),
        CardForm(
            name = "皇家耗油双菇",
            image = "x1112069f",
            stage = CardStage.Second,
            ability = "增加1发对陆子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "90",
        cooldown = "7",
        category = "专业防空/陆空兼备类/B.对空对地均为直线，空地同级，对地可过火",
        energy = "255",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行攻击力（对空在前、对地在后）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(对空、对地)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "对空攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        55.0, 60.0, 65.0, 70.0, 80.0, 90.0, 100.0, 120.0, 140.0,
                        170.0, 200.0, 230.0, 260.0, 290.0, 320.0, 350.0, 380.0,
                    ),
                ),
                StatRow(
                    label = "对地攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        28.0, 34.0, 40.0, 46.0, 52.0, 58.0, 64.0, 70.0, 76.0,
                        86.0, 96.0, 106.0, 116.0, 136.0, 156.0, 176.0, 216.0,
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
            2.5, 2.4, 2.3, 2.2, 2.1, 2.0, 1.9, 1.8,
            1.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260410", "x12260420", "x12260430", "x12260440"),
    )

    override val decompose: CardDecompose? = null

    // 凭证：CSV 的 transfer_certificate_info；图 id 取自 card_desc.xml 的同名道具。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1300",
            totalPrice = "2600",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611192", layer = "25"),
                TransferCertificatePiece(image = "x13612192", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3700",
            totalPrice = "11100",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621192", layer = "50"),
                TransferCertificatePiece(image = "x13622192", layer = "50"),
                TransferCertificatePiece(image = "x13623192", layer = "50"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2+2/3+2/3+3（对空+对地）"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "奇境下午茶", effect = "攻击力提升15%", image = "card_data_cookery_3_32"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 / 💡 小节；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 附加说明
        - 可同时发射对空对地的子弹
        ## 讲故事
        - 确定不应该叫 **蚝油双菇** 吗？
        - 午茶庭院(日)地图刚出时，论坛有人说耗油双菇可以抵挡花瓣的攻击，按照我的理解TA应该是看花瓣没有一次性打死耗油双菇才下的结论，但其实这是因为花瓣伤害为50，就是大部分普通卡的体力，而耗油双菇体力为90，所以可以抵挡下1次花瓣的攻击
    """.trimIndent()

    // 相关卡片：二转形态皇家耗油双菇参与融合卡热狗耗油双菇的初级融合
    // （CSV 的 corresponding_fusion_card_name）；没有对应金卡。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(HotdogMushroomCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAirStraight
}
