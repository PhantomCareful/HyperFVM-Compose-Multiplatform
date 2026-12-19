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

/**
 * 街头烤肉大师：普通卡（直线射击类/B型穿透类（可过火，可反弹）/
 * 穿透整行类（子弹均从场地最左侧射出）），CSV `card_data_1.csv` 的「街头烤肉大师」一行。
 *
 * 形态：街头烤肉大师 → 户外烤肉大师 → BBQ烤肉大师。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星，单行「攻击力」）；
 * `star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * CSV 的 `transfer_certificate_info` 写「无」，凭证一栏留空。
 * 第一张表没有 `decompose_*` / `get_*` 列，拿不到分解兑换数据，分解一栏留空。
 * 穿透取自 additional_info 的 🪡穿透小节；灼烧取自 transfer_change 的灼烧范围与
 * additional_info 的 🤔灼烧说明小节，说明记进 [notes]；食神谱与图鉴都没有。
 * 真爱结晶按 `card_desc.xml` 的「街头烤肉大师结晶」（0x14900137）补，
 * 「嵌入真爱谱中，可以加强街头烤肉大师的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：串串子弹均从场地最左侧射出，沿整行固定轨迹直飞并附带穿透，能过火（吃平射增幅）、
 * 可被反弹吃反弹增伤（[AttackRoutes.StraightPiercingWholeRow]）；CSV 的拐卡名单是
 * 「平射增幅卡」（图标 x11190141 火盆），挂平射 / 全能 / 反弹三个槽位。
 *
 * 相关卡片：二转形态 BBQ烤肉大师是金卡后羿神使的合成材料之一（CSV 的
 * corresponding_golden_card_name）；写成 getter，金卡与原材料互相引用，
 * 初始化值会在 object 初始化时互相触发。
 */
internal object StreetBbqMasterCard : DefenseCard {

    override val id: String = "x11122430"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "街头烤肉大师",
            image = "x11122430",
            stage = CardStage.Base,
            ability = "向前发射1发整行固定轨迹穿透类型串串子弹，几率发射爆辣烤串",
        ),
        CardForm(
            name = "户外烤肉大师",
            image = "x1112243e",
            stage = CardStage.First,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "BBQ烤肉大师",
            image = "x1112243f",
            stage = CardStage.Second,
            ability = "范围扩大至前方3路",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/穿透整行类（子弹均从场地最左侧射出）",
        energy = "350",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 只有一行「攻击力」，star_M / star_U 都是 null。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        22.0, 26.0, 30.0, 34.0, 38.0, 42.0, 50.0, 60.0,
                        70.0, 80.0, 110.0, 140.0, 170.0, 220.0, 270.0, 320.0,
                        370.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；技能书是 skill_image_id_1..4。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.4, 1.35, 1.3, 1.25, 1.2, 1.15, 1.1, 1.0,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266610", "x12266620", "x12266630", "x12266640"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，单行子弹数量 / 攻击范围 / 灼烧范围各一条；
    // 穿透取自 additional_info 的 🪡穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单行)", content = "1/2/2"),
        CardTrait(title = "攻击范围", content = "1/1/3行"),
        CardTrait(title = "灼烧范围", content = "场地最右方1格，可叠加4层"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「街头烤肉大师结晶」（0x14900137）补，
    // 「嵌入真爱谱中，可以加强街头烤肉大师的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "街头烤肉大师结晶",
        image = "x14900137",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 的 🤔灼烧说明小节。
    override val notes: String = """
        ## 灼烧说明
        - 第4n发子弹产生灼烧
        - 灼烧范围场地最右方1格
        - 每秒对陆地老鼠造成50物理伤害，共4次，可叠加4层
    """.trimIndent()

    // 相关卡片：本卡是合成金卡后羿神使的材料之一（CSV 的 corresponding_golden_card_name）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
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
