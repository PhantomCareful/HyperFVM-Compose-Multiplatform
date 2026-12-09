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
 * 泡泡龙：生肖卡（专业防空/陆空兼备类/A），CSV `card_data_4.csv` 的「泡泡龙」一行。
 *
 * 形态：泡泡龙 → 蓝鳍泡泡龙 → 彩色泡泡龙。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * 食神谱「M双层堡」攻击力 +15%；真爱结晶按 `card_desc.xml` 的「泡泡龙结晶」补成攻击型。
 *
 * 售后服务：对空对地都是直线炮弹，但 CSV 的拐卡名单是「无」——
 * 任何子弹类 / 名单类增幅都不作用于它（[AttackRoutes.GroundAir]）；全能增幅照常生效，
 * 陆空兼备类不支持反弹，不挂反弹槽。
 */
internal object BubbleDragonCard : DefenseCard {

    override val id: String = "x11122180"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "泡泡龙",
            image = "x11122180",
            stage = CardStage.Base,
            ability = "连续发射攻击本行老鼠的泡泡子弹，优先空中，几率产生特殊泡泡",
        ),
        CardForm(
            name = "蓝鳍泡泡龙",
            image = "x1112218e",
            stage = CardStage.First,
            ability = "特殊泡泡几率增加",
        ),
        CardForm(
            name = "彩色泡泡龙",
            image = "x1112218f",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "专业防空/陆空兼备类/A.对空对地均为直线，优先对空，对地不过火",
        energy = "275",
        subCard = "好卡😀",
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
                        155.0, 165.0, 175.0, 195.0, 215.0, 250.0, 285.0, 320.0,
                        380.0, 440.0, 500.0, 580.0, 660.0, 740.0, 840.0, 940.0,
                        1040.0,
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
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.1,
            1.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264010", "x12264020", "x12264030", "x12264040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122180", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112218e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112218f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12264010", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264020", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264030", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12264040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611230", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612230", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621230", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622230", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623230", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3"),
        CardTrait(title = "溅射伤害", content = "3×3范围30%"),
        CardTrait(title = "特殊泡泡", content = "第6/5/5倍数次攻击的首发子弹变为特殊泡泡，从上到下依次排列至第9、8列，排满两列后产生2×7范围900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "M双层堡", effect = "攻击力提升15%", image = "card_data_cookery_3_33"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「泡泡龙结晶」（0x14900100）补，
    // 「嵌入真爱谱中，可以加强泡泡龙的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "泡泡龙结晶",
        image = "x14900100",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 卡片属性：CSV additional_info 的「特殊子弹说明」小节。
    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 子弹可以穿过岩浆和障碍攻击老鼠
        - 溅射可同时攻击到空中、陆地、地下的老鼠
        - 可以打到自身所在格的鼹鼠
        - 可以攻击身后单位
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAir
}
