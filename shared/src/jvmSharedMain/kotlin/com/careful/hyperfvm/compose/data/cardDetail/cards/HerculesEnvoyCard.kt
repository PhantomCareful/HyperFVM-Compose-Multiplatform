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
 * 赫丘利神使：金卡（专业防空/纯对空类），CSV `card_data_3.csv` 的「赫丘利神使」一行。
 *
 * 形态：赫丘利神使 → 赫丘利圣神 → 大力神·赫丘利 → 至尊大力神。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）与 `star_M` / `star_U`：
 * `star_detail` 只有「不转攻击力」「三转攻击力」两行，四转与终转的能力都是增加子弹数量，
 * 单发攻击力沿用三转行；星级表再补一行「终转攻击力」（数值同三转），
 * 因为只有终转形态吃宴飨女神的追踪增幅，增幅攻击力要单独出终转一列。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 * 食神谱「冰糖葫芦」同时增幅大力神与本卡的材料糖葫芦炮弹，攻击力 +15%；
 * 真爱结晶按 `card_desc.xml` 的「大力神结晶」补成攻击型（1.01~1.5 倍）。
 *
 * 售后服务：子弹追踪空中鼠军，吃追踪增幅（[AttackRoutes.AntiAirTracking]）。
 * 这一路有一条双向形态限制：
 * - 塔利亚神使只有四转（宴飨女神·塔利亚）与终转（至尊宴飨女神）形态能增幅，
 *   由 [antiAirTrackingSlot] 的候选形态限定；
 * - 赫丘利神使自己只有终转形态的子弹在名单里，不转 / 三转 / 四转都不吃增幅。
 * 所以三条攻击力行各配一路：不转与三转（四转沿用三转行，同样不吃增幅）走纯对空路线，
 * 不乘任何外部倍率；只有补出来的「终转攻击力」一行带追踪增幅，塔利亚的倍率只乘进
 * 这一行的增幅攻击力列。
 *
 * 相关卡片：CSV 的 `name_1_1` / `name_1_2` 锁的是两张材料卡的二转形态
 * （狂暴防空喵 / 七彩糖葫芦弹）。
 */
internal object HerculesEnvoyCard : DefenseCard {

    override val id: String = "x1112041a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "赫丘利神使",
            image = "x1112041a",
            stage = CardStage.Base,
            ability = "发射2发强力子弹追踪攻击空中鼠军",
        ),
        CardForm(
            name = "赫丘利圣神",
            image = "x1112041b",
            stage = CardStage.Third,
            ability = "威力提升35%，定身加强",
        ),
        CardForm(
            name = "大力神·赫丘利",
            image = "x1112041c",
            stage = CardStage.Fourth,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "至尊大力神",
            image = "x1112041d",
            stage = CardStage.Final,
            ability = "子弹+1，可被宴飨女神加成",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/纯对空类",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    // 「终转攻击力」是补出来的一行：CSV 没有单独的终转数值（单发与三转相同），
    // 但只有终转形态吃宴飨女神的追踪增幅，增幅攻击力需要单独出一列。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转、终转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        210.0, 220.0, 230.0, 250.0, 280.0, 330.0, 380.0, 430.0,
                        480.0, 530.0, 590.0, 650.0, 710.0, 770.0, 840.0, 910.0,
                        980.0, 1180.0, 1770.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        283.0, 297.0, 310.0, 337.0, 378.0, 445.0, 513.0, 580.0,
                        648.0, 715.0, 796.0, 877.0, 958.0, 1039.0, 1134.0, 1228.0,
                        1323.0, 1593.0, 2389.0,
                    ),
                ),
                StatRow(
                    label = "终转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        283.0, 297.0, 310.0, 337.0, 378.0, 445.0, 513.0, 580.0,
                        648.0, 715.0, 796.0, 877.0, 958.0, 1039.0, 1134.0, 1228.0,
                        1323.0, 1593.0, 2389.0,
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
            1.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258110", "x12258120", "x12258130", "x12258140"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112041a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112041b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112041c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112041d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258110", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258120", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258130", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258140", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611168", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612168", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613168", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621168", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622168", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623168", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13631168", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632168", decompose = 28, exchange = 93),
            DecomposeEntry(image = "x13633168", decompose = 28, exchange = 93),
            DecomposeEntry(image = "x12100800", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3/4"),
        CardTrait(title = "溅射伤害", content = "15%/30%/30%/30%"),
        CardTrait(title = "定身时间", content = "4/6/6/6秒"),
        CardTrait(title = "终转", content = "可被四转宴飨女神增幅、击杀灰烬"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "冰糖葫芦", effect = "攻击力提升15%", image = "card_data_cookery_3_28"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「大力神结晶」（0x14900070）补，
    // 「嵌入真爱谱中，可以加强大力神赫丘利的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "大力神结晶",
        image = "x14900070",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 卡片属性：CSV additional_info 的「定身」小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "子弹附带定身效果，定身时间：4/6/6/6秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 攻击前摇0.55秒，可用于双塔100卡爆击
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(AntiAirCatCard, TanghuluCannonCard)

    override val amplifierSlots: List<AmplifierSlot> =
        listOf(antiAirTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.AntiAirTracking
}
