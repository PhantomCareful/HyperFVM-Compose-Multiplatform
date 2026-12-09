package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrossRowBoost
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.fiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 里格神使：金卡（类海星类/扇形类），CSV `card_data_3.csv` 的「里格神使」一行。
 *
 * 形态：里格神使 → 里格圣神（三转）→ 守护神·里格（四转）→ 至尊守护神（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U），
 * 只有「不转攻击力」「三转攻击力」两条曲线：四转 / 终转增幅前的攻击力与三转相同，
 * 所以不占星级表的新行，只在增幅攻击力里补一列「四转/终转」常驻。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名由卡种模板按行补齐。
 * 食神谱记在 [cookeries]。
 *
 * 售后服务：五向子弹（[AttackRoutes.SeaStarFiveWay]），五个方向的子弹对增幅卡一视同仁：
 * 五向增幅、全能增幅对五个方向全部有效，所以不分方向。
 * CSV 的拐卡名单只有「五向增幅卡」，这是「所有五向增幅卡都能增幅」的 5 方向类卡片之一，
 * 四张五向增幅卡不限形态、全部可挂（[fiveWaySlot]）。
 *
 * 档位增幅：[crossRowBoost] 是这张卡自己的叠加机制（四转 / 终转生效，场上 10 张
 * 四转 / 终转守护神叠满时攻击力 ×1.45）。星级表不加行，增幅攻击力里补一列
 * 「四转/终转」常驻（基础取三转）；开关只给这一列乘 1.45（再走完整公式）。
 * 合成材料是坚果爆炒机与星星兔。
 */
internal object RiegEnvoyCard : DefenseCard {

    override val id: String = "x1112206a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "里格神使",
            image = "x1112206a",
            stage = CardStage.Base,
            ability = "拿起号角，向前方发射5个可穿透的音波球子弹",
        ),
        CardForm(
            name = "里格圣神",
            image = "x1112206b",
            stage = CardStage.Third,
            ability = "能量守恒，伤害提升",
        ),
        CardForm(
            name = "守护神·里格",
            image = "x1112206c",
            stage = CardStage.Fourth,
            ability = "同类卡片提升伤害",
        ),
        CardForm(
            name = "至尊守护神",
            image = "x1112206d",
            stage = CardStage.Final,
            ability = "每方向增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/A.扇形类",
        energy = "185+/260/260/260",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    // 大标题只写两条曲线：四转/终转增幅前的攻击力与三转相同，不单列；
    // 叠满 10 张四转 / 终转守护神后的 ×1.45 由叠加增幅开关叠在增幅攻击力的「四转/终转」列上。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        84.0, 100.0, 116.0, 132.0, 150.0, 168.0, 210.0, 252.0,
                        294.0, 357.0, 420.0, 483.0, 693.0, 903.0, 1113.0, 1323.0,
                        1533.0, 2023.0, 3030.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        92.0, 110.0, 127.0, 145.0, 165.0, 184.0, 231.0, 277.0,
                        323.0, 392.0, 462.0, 531.0, 762.0, 993.0, 1224.0, 1455.0,
                        1686.0, 2225.0, 3333.0,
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
        costImages = listOf("x12263010", "x12263020", "x12263030", "x12263040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112206a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112206b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112206c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112206d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263010", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263020", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263030", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611217", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612217", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613217", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621217", decompose = 18, exchange = 93),
            DecomposeEntry(image = "x13622217", decompose = 18, exchange = 93),
            DecomposeEntry(image = "x13623217", decompose = 18, exchange = 93),
            DecomposeEntry(image = "x13631217", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632217", decompose = 28, exchange = 105),
            DecomposeEntry(image = "x13633217", decompose = 28, exchange = 105),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12100e00", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与方向各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/1/2"),
        CardTrait(title = "子弹方向", content = "0°、±22.5°、±45°"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "法式焗海螺", effect = "攻击力提升15%", image = "card_data_cookery_3_22"),
    )

    override val collections: List<String> = emptyList()

    // 「穿透」取自 CSV additional_info 的 🪡 小节；「同类卡伤害叠加说明」是 🤔 小节，归入 [notes]。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val notes: String = """
        ## 同类卡伤害叠加说明
        - 四/终转最终攻击力 = 基础攻击力 × (1 + 0.05 × (在场四/终转守护神数量 - 1))
        - 在场10只后，叠加效果到达上限**（1.45倍）**
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(NutStirFryerCard, StarRabbitCard)

    // 档位增幅：四转 / 终转的同类卡叠满 10 张时基础攻击力 ×1.45。
    // 星级表不加行，增幅攻击力补一列「四转/终转」常驻；开关只给这一列乘 1.45。
    // 关是默认档——场上没有 10 张四转 / 终转守护神时不叠加。
    override val crossRowBoost: CardCrossRowBoost = CardCrossRowBoost(
        section = "叠加增幅",
        title = "在场10只四/终转守护神后\n攻击力×1.45",
        summary = "将自动计算出启用后的数据",
        stage = CardStage.Fourth,
        baseRow = "三转攻击力",
        attackMultiplier = 1.45,
        attackLabel = "四转/终转",
    )

    override val amplifierSlots: List<AmplifierSlot> = listOf(fiveWaySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
