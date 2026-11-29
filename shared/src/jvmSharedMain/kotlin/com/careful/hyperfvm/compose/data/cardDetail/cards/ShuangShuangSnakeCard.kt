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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 霜霜蛇：生肖卡，CSV `card_data_4.csv` 的「霜霜蛇」一行。
 *
 * 形态：霜霜蛇 → 雪花霜霜蛇 → 玄冰霜霜蛇。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张卡的技能书与凭证都不能兑换，
 * 分解所得也全是 0，只能分解本体换宝珠。
 * 真爱结晶按 `card_desc.xml` 的「霜霜蛇结晶」补，「嵌入真爱谱中，可以加强霜霜蛇的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：冰弹是抛物线投掷物，吃投掷增幅而不是平射（[AttackRoutes.BurnThrow]）；
 * CSV 的拐卡名单是「投手增幅卡」，与其它投掷类卡一样挂投掷与全能两个槽位。
 */
internal object ShuangShuangSnakeCard : DefenseCard {

    override val id: String = "x11122510"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "霜霜蛇",
            image = "x11122510",
            stage = CardStage.Base,
            ability = "向本行老鼠发射冰弹，持续伤害范围内的鼠军",
        ),
        CardForm(
            name = "雪花霜霜蛇",
            image = "x1112251e",
            stage = CardStage.First,
            ability = "子弹威力提高35%",
        ),
        CardForm(
            name = "玄冰霜霜蛇",
            image = "x1112251f",
            stage = CardStage.Second,
            ability = "伤害频率提高，附加碎冰效果",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/灼烧投手",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        8.0, 9.0, 10.0, 13.0, 16.0, 19.0, 23.0, 27.0,
                        33.0, 38.0, 44.0, 52.0, 60.0, 68.0, 76.0, 86.0,
                        96.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        10.0, 12.0, 13.0, 17.0, 21.0, 25.0, 31.0, 36.0,
                        44.0, 51.0, 59.0, 70.0, 81.0, 91.0, 102.0, 116.0,
                        129.0,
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
            3.5, 3.4, 3.3, 3.2, 3.0, 2.8, 2.6, 2.4,
            2.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12267410", "x12267420", "x12267430", "x12267440"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全为 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122510", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112251e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112251f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12267410", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267420", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267430", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267440", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611273", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612273", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621273", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622273", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623273", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击距离", content = "整行距离最近的鼠军"),
        CardTrait(title = "子弹范围", content = "3×3"),
        CardTrait(title = "伤害频率", content = "0.2秒/0.2秒/0.1秒"),
        CardTrait(title = "二转", content = "子弹附带死亡碎冰效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 card_desc.xml 的「霜霜蛇结晶」补，
    // 「嵌入真爱谱中，可以加强霜霜蛇的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "霜霜蛇结晶",
        image = "x14900129",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 每轮攻击造成10次伤害，间隔0.2秒/0.2秒/0.1秒
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BurnThrow
}
