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
 * 后羿神使：金卡（直线射击类/B型穿透类（可过火，可反弹）/
 * 穿透整行类（子弹均从场地最左侧射出）），CSV `card_data_3.csv` 的「后羿神使」一行。
 *
 * 形态：后羿神使 → 后羿圣神（三转）→ 宗布神·后羿（四转）→ 至尊宗布神（终转）。
 * 三转提升灼烧效果并让中路子弹 +1，四转侧路两行子弹各 +1、子弹击杀灰烬，
 * 终转每行子弹再 +1、三味真火叠加次数提高；攻击力只有一条曲线，
 * 星级表照 CSV 保留单行「攻击力」。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + `star_M` / `star_U`，共 19 格）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；
 * 进化凭证是「宗布神后羿进化凭证」（x12101800），分解 / 兑换数量都是 0。
 * 食神谱「烈焰熔岩蛋糕」攻击力提升40%；穿透取自 additional_info 的 🪡穿透小节；
 * 灼烧取自 transfer_change 的灼烧范围 / 四转与 additional_info 的 🤔灼烧说明小节，
 * 说明记进 [notes]；图鉴没有。
 * 真爱结晶按 `card_desc.xml` 的「宗布神结晶」（0x14900118）补，
 * 「嵌入真爱谱中，可以加强宗布神后羿的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：穿透箭矢均从场地最左侧射出，沿整行固定轨迹直飞并附带穿透，能过火（吃平射增幅）、
 * 可被反弹吃反弹增伤（[AttackRoutes.StraightPiercingWholeRow]）；CSV 的拐卡名单是
 * 「平射增幅卡」（图标 x1119015a 洛基神使），挂平射 / 全能 / 反弹三个槽位。
 *
 * 相关卡片：CSV 的 `name_1_1` / `name_1_2` 锁的是两张材料卡的二转形态
 * （奥术法师蛇 / BBQ烤肉大师），两张都已构建，通过「相关卡片」双向互跳。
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
        category = "直线射击类/B型穿透类（可过火，可反弹）/穿透整行类（子弹均从场地最左侧射出）",
        energy = "385",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U，只有一行「攻击力」。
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

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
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

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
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
            // 进化凭证：`decompose_compose` / `get_compose`；图是「宗布神后羿进化凭证」x12101800。
            DecomposeEntry(image = "x12101800", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，单行子弹数量 / 攻击范围 / 四转 / 灼烧范围各一条；
    // 穿透取自 additional_info 的 🪡穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单行)", content = "3/3/4/5(仅三转中路多1)"),
        CardTrait(title = "攻击范围", content = "3行"),
        CardTrait(title = "四转", content = "子弹击杀灰烬"),
        CardTrait(title = "灼烧范围", content = "场地最右方3/5/5/5格，可叠加8/10/10/12层"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "烈焰熔岩蛋糕", effect = "攻击力提升40%", image = "card_data_cookery_3_37"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「宗布神结晶」（0x14900118）补，
    // 「嵌入真爱谱中，可以加强宗布神后羿的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "宗布神结晶",
        image = "x14900118",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 的 🤔灼烧说明小节。
    override val notes: String = """
        ## 灼烧说明
        - 第3n发子弹产生灼烧
        - 灼烧范围场地最右方3/5/5/5格
        - 每秒对全部老鼠造成120伤害，共5次，可叠加8/10/10/12层
    """.trimIndent()

    // 相关卡片：CSV 的 name_1_1 / name_1_2 是两张材料卡的二转形态（奥术法师蛇 / BBQ烤肉大师）；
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
