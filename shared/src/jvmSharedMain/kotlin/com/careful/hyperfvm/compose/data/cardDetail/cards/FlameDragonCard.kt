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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spraySlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 烈焰龙：生肖卡（喷壶类/咖啡喷壶类），CSV `card_data_4.csv` 的「烈焰龙」一行。
 *
 * 形态：烈焰龙 → 火山烈焰龙 → 岩浆烈焰龙。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （不转 / 一转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名由生肖卡模板按行补齐。
 * 食神谱「火焰冰淇淋」攻击力 +35%。
 * CSV 的 `corresponding_golden_card_name` 是「赫斯提亚神使」：二转形态岩浆烈焰龙
 * 是这张金卡的原材料之一（见 [relatedGoldenCard]）。
 * 真爱结晶按 `card_desc.xml` 的「烈焰龙结晶」（0x14900098）补，
 * 「嵌入真爱谱中，可以加强烈焰龙的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：向前方喷射高温穿透火焰，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使都只增幅「本行」的咖啡喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏），挂喷壶与全能两个槽位；
 * 喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object FlameDragonCard : DefenseCard {

    override val id: String = "x11122110"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "烈焰龙",
            image = "x11122110",
            stage = CardStage.Base,
            ability = "向前方喷射高温穿透火焰，灼烧沿途老鼠",
        ),
        CardForm(
            name = "火山烈焰龙",
            image = "x1112211e",
            stage = CardStage.First,
            ability = "攻击力大幅提升",
        ),
        CardForm(
            name = "岩浆烈焰龙",
            image = "x1112211f",
            stage = CardStage.Second,
            ability = "增加2行火焰",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "咖啡喷壶类",
        energy = "235",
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
                        46.0, 54.0, 62.0, 70.0, 78.0, 86.0, 94.0, 109.0, 130.0,
                        170.0, 230.0, 300.0, 370.0, 450.0, 580.0, 710.0, 830.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        62.0, 72.0, 83.0, 94.0, 105.0, 116.0, 126.0, 147.0, 175.0,
                        229.0, 310.0, 405.0, 499.0, 607.0, 783.0, 958.0, 1120.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12263410", "x12263420", "x12263430", "x12263440"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122110", decompose = 8, exchange = 78),
            DecomposeEntry(image = "x1112211e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112211f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12263410", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12263420", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12263430", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12263440", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611224", decompose = 12, exchange = 99),
            DecomposeEntry(image = "x13612224", decompose = 12, exchange = 99),
            DecomposeEntry(image = "x13621224", decompose = 16, exchange = 132),
            DecomposeEntry(image = "x13622224", decompose = 16, exchange = 132),
            DecomposeEntry(image = "x13623224", decompose = 16, exchange = 132),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "1/1/3行"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "火焰冰淇淋", effect = "攻击力提升35%", image = "card_data_cookery_3_38"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「烈焰龙结晶」（0x14900098）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "烈焰龙结晶",
        image = "x14900098",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 小节；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 附加说明
        - 可以攻击到幽灵鼠和非主流鼠，无法攻击到蛤蜊鼠
        - 有漏怪现象🤯
    """.trimIndent()

    // 相关卡片：二转形态岩浆烈焰龙是金卡赫斯提亚神使的原材料之一
    // （CSV 的 corresponding_golden_card_name）。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(HestiaEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(spraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
