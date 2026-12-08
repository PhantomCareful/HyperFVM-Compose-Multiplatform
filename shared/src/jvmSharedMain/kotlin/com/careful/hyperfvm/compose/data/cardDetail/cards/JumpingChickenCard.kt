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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 跳跳鸡：生肖卡（专业防空/纯对空类），CSV `card_data_4.csv` 的「跳跳鸡」一行。
 *
 * 形态：跳跳鸡 → 动感跳跳鸡 → 魔音跳跳鸡。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态（一转威力提高25%）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * 图鉴「攻击力提升5%」按鸡年生肖卡收集点 ≥24 激活；真爱结晶按 `card_desc.xml`
 * 的「跳跳鸡结晶」补成攻击型（1.01~1.5 倍）。
 *
 * 售后服务：纯对空炮弹（[AttackRoutes.AntiAir]）自动索敌、只打空中鼠军，CSV 的拐卡
 * 名单是「无」——任何子弹类 / 名单类增幅都不作用于它；图鉴、真爱结晶与全能增幅
 * 照常生效，这个大类不支持反弹，不挂反弹槽。
 */
internal object JumpingChickenCard : DefenseCard {

    override val id: String = "x111302a4"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "跳跳鸡",
            image = "x111302a4",
            stage = CardStage.Base,
            ability = "释放炮弹轰击空中敌人",
        ),
        CardForm(
            name = "动感跳跳鸡",
            image = "x111302ae",
            stage = CardStage.First,
            ability = "威力提高25%",
        ),
        CardForm(
            name = "魔音跳跳鸡",
            image = "x111302af",
            stage = CardStage.Second,
            ability = "连续弹出2只轰炸鸡",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/纯对空类",
        energy = "175",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        140.0, 150.0, 160.0, 170.0, 190.0, 210.0, 230.0, 270.0,
                        310.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 650.0,
                        710.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        175.0, 187.0, 200.0, 212.0, 237.0, 262.0, 287.0, 337.0,
                        387.0, 437.0, 500.0, 562.0, 625.0, 687.0, 750.0, 812.0,
                        887.0,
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
            3.0, 2.8, 2.6, 2.4, 2.2, 2.0, 1.8, 1.6,
            1.4,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242b10", "x12242b20", "x12242b30", "x12242b40"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111302a4", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x111302ae", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x111302af", decompose = 9, exchange = 0),
            DecomposeEntry(image = "x12242b10", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242b20", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242b30", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242b40", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611094", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x13612094", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x13621094", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13622094", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13623094", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴：新版收集点口径，攻击力加成按「图鉴」那一段乘在攻击力公式上。
    override val collections: List<String> = listOf(
        "攻击力提升5%，鸡年生肖卡收集点≥24可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「跳跳鸡结晶」（0x14900046）补，
    // 「嵌入真爱谱中，可以加强跳跳鸡的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "跳跳鸡结晶",
        image = "x14900046",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 攻击前摇0.95秒
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.AntiAir
}
