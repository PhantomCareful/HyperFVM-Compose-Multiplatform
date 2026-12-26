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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 法师蛇：生肖卡（直线射击类/B型穿透类（可过火，可反弹）/B.穿透整行类）。
 *
 * 形态：法师蛇 → 幽冥法师蛇 → 奥术法师蛇。
 * 星级表只有单行「攻击力」（0~16 星），技能「攻击间隔」Lv0~Lv8 共 9 级；
 * 分解兑换的货币是「生肖宝珠」；没有凭证与图鉴；
 * 食神谱「烈焰熔岩蛋糕」攻击力提升30%；真爱结晶「法师蛇结晶」：
 * 嵌入真爱谱中，可以加强法师蛇的攻击力 → 攻击力 ×1.01~×1.5。
 * 人话解释：单行子弹数量、攻击范围、毒雾与穿透；
 * 附加说明记录「子弹均从场地最左侧射出」。
 *
 * 售后服务：蛇形魔法子弹均从场地最左侧射出，沿整行固定轨迹直飞并附带穿透，能过火（吃平射增幅）、
 * 可被反弹吃反弹增伤（[AttackRoutes.StraightPiercingWholeRow]）；拐卡名单是
 * 「平射增幅卡」（图标 x11190154 金牛座精灵），挂平射 / 全能 / 反弹三个槽位。
 *
 * 相关卡片：二转形态奥术法师蛇是金卡后羿神使的合成材料之一；
 * 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object MageSnakeCard : DefenseCard {

    override val id: String = "x11122390"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "法师蛇",
            image = "x11122390",
            stage = CardStage.Base,
            ability = "向前方连续发射2发蛇形魔法穿透子弹，轨迹固定为1整行，几率产生可叠加毒雾",
        ),
        CardForm(
            name = "幽冥法师蛇",
            image = "x1112239e",
            stage = CardStage.First,
            ability = "增加1发子弹，毒雾范围扩大",
        ),
        CardForm(
            name = "奥术法师蛇",
            image = "x1112239f",
            stage = CardStage.Second,
            ability = "范围扩大至3行",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/B.穿透整行类",
        energy = "350",
        subCard = "好卡😀",
    )

    // 星级：只有单行「攻击力」（0~16 星）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        40.0, 45.0, 55.0, 65.0, 75.0, 85.0, 95.0, 105.0,
                        130.0, 155.0, 200.0, 260.0, 320.0, 420.0, 520.0, 620.0,
                        750.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：攻击间隔 Lv0~Lv8，共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265710", "x12265720", "x12265730", "x12265740"),
    )

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122390", decompose = 12, exchange = 99),
            DecomposeEntry(image = "x1112239e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112239f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12265710", decompose = 6, exchange = 21),
            DecomposeEntry(image = "x12265720", decompose = 10, exchange = 42),
            DecomposeEntry(image = "x12265730", decompose = 18, exchange = 84),
            DecomposeEntry(image = "x12265740", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611250", decompose = 18, exchange = 130),
            DecomposeEntry(image = "x13612250", decompose = 18, exchange = 130),
            DecomposeEntry(image = "x13621250", decompose = 24, exchange = 170),
            DecomposeEntry(image = "x13622250", decompose = 24, exchange = 170),
            DecomposeEntry(image = "x13623250", decompose = 24, exchange = 170),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：单行子弹数量、攻击范围、毒雾与穿透。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单行)", content = "2/3/3"),
        CardTrait(title = "攻击范围", content = "1/1/3行"),
        CardTrait(title = "毒雾", content = "第3n（n∈N+）发子弹产生毒雾，毒雾范围为场地最右方1/3/3格，每秒对全部老鼠造成80物理伤害，共5次，可叠加∞/6/6层"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "烈焰熔岩蛋糕", effect = "攻击力提升30%", image = "card_data_cookery_3_37"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：嵌入真爱谱中，可以加强法师蛇的攻击力（攻击力 ×1.01~×1.5）。
    override val crystal: CardCrystal = CardCrystal(
        name = "法师蛇结晶",
        image = "x14900124",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 附加说明
        - 子弹均从场地最左侧射出
    """.trimIndent()

    // 相关卡片：本卡是合成金卡后羿神使的材料之一；写成 getter，
    // 金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(HouYiEnvoyCard)

    // 拐卡名单是「平射增幅卡」：子弹均从场地最左侧射出、能过火吃平射增幅，可被反弹吃反弹增伤，另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingWholeRow
}
