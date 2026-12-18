package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 工程猪：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「工程猪」一行。
 *
 * 形态：工程猪 → 高级工程猪 → 科幻工程猪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`，升级消耗比其他生肖卡低一档（400~1600，末级 8000）。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。没有食神谱；图鉴「攻击力提升5%」参与计算。
 *
 * 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「工程猪结晶」（0x14900055）补，
 * 「嵌入真爱谱中，可以加强工程猪的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：铁钉子弹附带穿透、沿正前方直飞，但不可过火、不可反弹；
 * CSV 的拐卡名单是「无」，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马），
 * 走只吃全能增幅的直射路线（[AttackRoutes.StraightPiercing]）。
 */
internal object EngineerPigCard : DefenseCard {

    override val id: String = "x111310a0"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "工程猪",
            image = "x111310a0",
            stage = CardStage.Base,
            ability = "使用钉枪向前方射出1发高威力的穿透铁钉，火盆无加成",
        ),
        CardForm(
            name = "高级工程猪",
            image = "x111310ae",
            stage = CardStage.First,
            ability = "攻击附加几率定身",
        ),
        CardForm(
            name = "科幻工程猪",
            image = "x111310af",
            stage = CardStage.Second,
            ability = "增加1发铁钉子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类",
        energy = "225",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 120.0,
                        130.0, 150.0, 180.0, 210.0, 240.0, 280.0, 330.0, 380.0,
                        450.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12246010", "x12246020", "x12246030", "x12246040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111310a0", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x111310ae", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x111310af", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12246010", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12246020", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12246030", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12246040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611131", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612131", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621131", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622131", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623131", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与定身各一条；穿透取自 additional_info 的穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "一转", content = "子弹附带定身效果，20%概率定身1秒"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（格式为「加成，激活条件」）：只做「参与计算」里的开关项，页面上不铺开。
    override val collections: List<String> = listOf(
        "攻击力提升5%，猪年生肖卡收集点≥48可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「工程猪结晶」（0x14900055）补，
    // 「嵌入真爱谱中，可以加强工程猪的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "工程猪结晶",
        image = "x14900055",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = ""

    // 拐卡名单是「无」：不可过火、不可反弹，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercing
}
