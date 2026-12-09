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
import com.careful.hyperfvm.compose.data.cardDetail.antiAirTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 埃罗斯神使：金卡（专业防空/陆空兼备类/A），CSV `card_data_3.csv` 的「埃罗斯神使」一行。
 *
 * 形态：埃罗斯神使 → 埃罗斯圣神 → 恶作剧神·埃罗斯 → 至尊恶作剧神。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）与 `star_M` / `star_U`，
 * 单行攻击力（四转与终转的能力都是加子弹 / 变穿透，单发攻击力沿用同一行）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 * 食神谱「M双层堡」攻击力 +65%；真爱结晶按 `card_desc.xml` 的「恶作剧神结晶」补成攻击型。
 *
 * 售后服务：对空对地都是直线炮弹，CSV 的拐卡名单是「宴飨女神·塔利亚」，
 * 全形态的子弹都在追踪增幅的名单里——不转 / 三转 / 四转 / 终转的增幅列都乘
 * 塔利亚四转 / 终转的倍率（[AttackRoutes.GroundAirTracking]）。
 * 注意不要和赫丘利神使弄混：赫丘利只有终转形态吃塔利亚的增幅、按形态分行配路；
 * 埃罗斯是全形态都吃，不分行。塔利亚的形态限制（四转 / 终转）在
 * [antiAirTrackingSlot] 里。陆空兼备类不支持反弹，不挂反弹槽。
 *
 * 相关卡片：CSV 的 `name_1_1` / `name_1_2` 锁的是两张材料卡的二转形态
 * （机器弹簧虎 / 女王多拿滋）。
 */
internal object ErosEnvoyCard : DefenseCard {

    override val id: String = "x1112236a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "埃罗斯神使",
            image = "x1112236a",
            stage = CardStage.Base,
            ability = "连续发射3发带有溅射效果的子弹，先后攻击本行空、地、水陆老鼠",
        ),
        CardForm(
            name = "埃罗斯圣神",
            image = "x1112236b",
            stage = CardStage.Third,
            ability = "溅射伤害提升，死亡蝙蝠效果",
        ),
        CardForm(
            name = "恶作剧神·埃罗斯",
            image = "x1112236c",
            stage = CardStage.Fourth,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "至尊恶作剧神",
            image = "x1112236d",
            stage = CardStage.Final,
            ability = "子弹变穿透类型，溅射伤害提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/陆空兼备类/A.对空对地均为直线，优先对空，对地不过火",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        180.0, 200.0, 220.0, 240.0, 280.0, 320.0, 360.0, 400.0,
                        460.0, 520.0, 580.0, 680.0, 800.0, 940.0, 1100.0, 1300.0,
                        1590.0, 2210.0, 3320.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265410", "x12265420", "x12265430", "x12265440"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112236a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112236b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112236c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112236d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265410", decompose = 0, exchange = 21),
            DecomposeEntry(image = "x12265420", decompose = 0, exchange = 42),
            DecomposeEntry(image = "x12265430", decompose = 0, exchange = 95),
            DecomposeEntry(image = "x12265440", decompose = 0, exchange = 182),
            DecomposeEntry(image = "x13611246", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13612246", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13613246", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x13621246", decompose = 0, exchange = 96),
            DecomposeEntry(image = "x13622246", decompose = 0, exchange = 96),
            DecomposeEntry(image = "x13623246", decompose = 0, exchange = 96),
            DecomposeEntry(image = "x13631246", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13632246", decompose = 0, exchange = 128),
            DecomposeEntry(image = "x13633246", decompose = 0, exchange = 128),
            DecomposeEntry(image = "x12101500", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/3/4/4"),
        CardTrait(title = "溅射伤害", content = "3×3范围40%/80%/80%/100%"),
        CardTrait(title = "三转", content = "附加死亡蝙蝠效果（类似灰烬）"),
        CardTrait(title = "终转", content = "穿透的同时也会产生溅射"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "M双层堡", effect = "攻击力提升65%", image = "card_data_cookery_3_33"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「恶作剧神结晶」（0x14900095）补，
    // 「嵌入真爱谱中，可以加强恶作剧神埃罗斯的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "恶作剧神结晶",
        image = "x14900095",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 子弹可以穿过岩浆和障碍攻击老鼠
        - 溅射可同时攻击到空中、陆地、地下的老鼠
        - 可直接索敌&攻击地下的地鼠
        - 可被四转宴飨女神增幅
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(SpringTigerCard, DreamyDonutCard)

    override val amplifierSlots: List<AmplifierSlot> =
        listOf(antiAirTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroundAirTracking
}
