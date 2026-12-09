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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spraySlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 肥牛火锅：普通卡（喷壶类/咖啡喷壶类），CSV `card_data_1.csv` 的「肥牛火锅」一行。
 *
 * 形态：肥牛火锅 → 酸汤肥牛锅 → 海鲜肥牛锅。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图从 `card_desc.xml` 反查
 * （一转 60/70 层对应 A/B 两件，二转 80/90/100 层对应 A/B/C 三件）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （不转 / 一转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 * 食神谱「老北京涮锅」攻击力 +10%。
 * CSV 的 `corresponding_golden_card_name` 是「赫斯提亚神使」：二转形态海鲜肥牛锅
 * 是这张金卡的原材料之一（见 [relatedGoldenCard]）。
 * 真爱结晶按 `card_desc.xml` 的「肥牛火锅结晶」（0x14900017）补，
 * 「嵌入真爱谱中，可以加强肥牛火锅的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：向前方持续喷出火焰，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使都只增幅「本行」的咖啡喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏），挂喷壶与全能两个槽位；
 * 喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object BeefHotpotCard : DefenseCard {

    override val id: String = "x11130240"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "肥牛火锅",
            image = "x11130240",
            stage = CardStage.Base,
            ability = "向前方4格持续喷出火焰",
        ),
        CardForm(
            name = "酸汤肥牛锅",
            image = "x1113024e",
            stage = CardStage.First,
            ability = "威力提高20%",
        ),
        CardForm(
            name = "海鲜肥牛锅",
            image = "x1113024f",
            stage = CardStage.Second,
            ability = "攻击范围5格",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "咖啡喷壶类",
        energy = "175/200/250",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行攻击力（不转在前、一转在后）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        7.0, 8.0, 10.0, 11.0, 14.0, 17.0, 20.0, 24.0, 28.0,
                        32.0, 38.0, 45.0, 52.0, 59.0, 65.0, 72.0, 79.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        8.0, 9.0, 12.0, 13.0, 16.0, 20.0, 24.0, 28.0, 33.0,
                        38.0, 45.0, 54.0, 62.0, 70.0, 78.0, 86.0, 94.0,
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
            5.0, 4.9, 4.8, 4.7, 4.6, 4.5, 4.4, 4.3,
            4.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12240410", "x12240420", "x12240430", "x12240440"),
    )

    override val decompose: CardDecompose? = null

    // 凭证：CSV 的 transfer_certificate_info；图 id 取自 card_desc.xml 的同名道具。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4000",
            totalPrice = "8000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611065", layer = "60"),
                TransferCertificatePiece(image = "x13612065", layer = "70"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "10000",
            totalPrice = "30000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621065", layer = "80"),
                TransferCertificatePiece(image = "x13622065", layer = "90"),
                TransferCertificatePiece(image = "x13623065", layer = "100"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击距离", content = "4/4/5"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "老北京涮锅", effect = "攻击力提升10%", image = "card_data_cookery_3_16"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「肥牛火锅结晶」（0x14900017）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "肥牛火锅结晶",
        image = "x14900017",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 小节；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 附加说明
        - 每轮攻击造成10次伤害，间隔0.2秒
    """.trimIndent()

    // 相关卡片：二转形态海鲜肥牛锅是金卡赫斯提亚神使的原材料之一
    // （CSV 的 corresponding_golden_card_name）。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(HestiaEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(spraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
