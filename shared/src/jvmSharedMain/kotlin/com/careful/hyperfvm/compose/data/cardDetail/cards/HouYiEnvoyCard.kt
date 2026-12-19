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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 后羿神使：金卡（直线射击类/B型穿透类（可过火，可反弹）/穿透整行类）。
 *
 * 形态：后羿神使 → 后羿圣神（三转）→ 宗布神·后羿（四转）→ 至尊宗布神（终转）。
 * 三转提升灼烧效果并让中路子弹 +1，四转侧路两行子弹各 +1、子弹击杀灰烬，
 * 终转每行子弹再 +1、三味真火叠加次数提高；星级表只有单行「攻击力」
 * （0~16 星 + M / U，共 19 格），技能「攻击间隔」Lv0~Lv8 共 9 级。
 * 分解兑换的货币是「神谕之石」，进化凭证「宗布神后羿进化凭证」（x12101800）
 * 的分解 / 兑换数量都是 0；凭证一栏留空，图鉴没有；食神谱「烈焰熔岩蛋糕」攻击力提升40%。
 * 真爱结晶「宗布神结晶」：嵌入真爱谱中，可以加强宗布神后羿的攻击力 → 攻击力 ×1.01~×1.5。
 * 人话解释：单行子弹数量、攻击范围、三味真火、四转与穿透；
 * 附加说明记录「子弹均从场地最左侧射出」。
 *
 * 售后服务：穿透箭矢均从场地最左侧射出，沿整行固定轨迹直飞并附带穿透，能过火（吃平射增幅）、
 * 可被反弹吃反弹增伤（[AttackRoutes.StraightPiercingWholeRow]）；拐卡名单是
 * 「平射增幅卡」（图标 x1119015a 洛基神使），挂平射 / 全能 / 反弹三个槽位。
 *
 * 相关卡片：合成材料是两张材料卡的二转形态（奥术法师蛇 / BBQ烤肉大师），
 * 两张都已构建，通过「相关卡片」双向互跳。
 */
internal object HouYiEnvoyCard : DefenseCard {

    override val id: String = "x1112244a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "后羿神使",
            image = "x1112244a",
            stage = CardStage.Base,
            ability = "向前方3路共发射9发固定轨迹的穿透箭矢，同时一定几率在特定位置产生三味真火灼烧鼠军",
        ),
        CardForm(
            name = "后羿圣神",
            image = "x1112244b",
            stage = CardStage.Third,
            ability = "灼烧效果提升，中路子弹+1",
        ),
        CardForm(
            name = "宗布神·后羿",
            image = "x1112244c",
            stage = CardStage.Fourth,
            ability = "侧路两行子弹+1，子弹击杀灰烬",
        ),
        CardForm(
            name = "至尊宗布神",
            image = "x1112244d",
            stage = CardStage.Final,
            ability = "每行子弹+1，三味真火叠加次数提高",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/穿透整行类",
        energy = "385",
        subCard = "好卡😀",
    )

    // 星级：只有单行「攻击力」（0~16 星 + M / U，共 19 格）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 70.0, 80.0, 90.0, 110.0, 130.0, 150.0, 170.0,
                        190.0, 210.0, 300.0, 390.0, 480.0, 630.0, 780.0, 930.0,
                        1080.0, 1620.0, 2910.0,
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
            1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95, 0.9,
            0.85,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266710", "x12266720", "x12266730", "x12266740"),
    )

    // 分解兑换：货币是「神谕之石」。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112244a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112244b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112244c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112244d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266710", decompose = 0, exchange = 21),
            DecomposeEntry(image = "x12266720", decompose = 0, exchange = 42),
            DecomposeEntry(image = "x12266730", decompose = 0, exchange = 84),
            DecomposeEntry(image = "x12266740", decompose = 0, exchange = 168),
            DecomposeEntry(image = "x13611263", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13612263", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13613263", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13621263", decompose = 0, exchange = 89),
            DecomposeEntry(image = "x13622263", decompose = 0, exchange = 89),
            DecomposeEntry(image = "x13623263", decompose = 0, exchange = 89),
            DecomposeEntry(image = "x13631263", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13632263", decompose = 0, exchange = 119),
            DecomposeEntry(image = "x13633263", decompose = 0, exchange = 119),
            // 进化凭证：「宗布神后羿进化凭证」x12101800。
            DecomposeEntry(image = "x12101800", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：单行子弹数量、攻击范围、三味真火、四转与穿透。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单行)", content = "3/3/4/5（三转仅中路多1发子弹）"),
        CardTrait(title = "攻击范围", content = "3行"),
        CardTrait(title = "三味真火", content = "第3n（n∈N+）发子弹产生灼烧，灼烧范围场地最右方3/5/5/5格，每秒对全部老鼠造成120伤害，共5次，可叠加8/10/10/12层，**三转击杀灰烬（灼烧产生在子弹所在行）**"),
        CardTrait(title = "四转", content = "**子弹**击杀灰烬"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "烈焰熔岩蛋糕", effect = "攻击力提升40%", image = "card_data_cookery_3_37"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：嵌入真爱谱中，可以加强宗布神后羿的攻击力（攻击力 ×1.01~×1.5）。
    override val crystal: CardCrystal = CardCrystal(
        name = "宗布神结晶",
        image = "x14900118",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 附加说明
        - 子弹均从场地最左侧射出
    """.trimIndent()

    // 相关卡片：二转形态奥术法师蛇 / BBQ烤肉大师是合成本卡的材料；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(MageSnakeCard, StreetBbqMasterCard)

    // 拐卡名单是「平射增幅卡」：子弹均从场地最左侧射出、能过火吃平射增幅，可被反弹吃反弹增伤，另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingWholeRow
}
