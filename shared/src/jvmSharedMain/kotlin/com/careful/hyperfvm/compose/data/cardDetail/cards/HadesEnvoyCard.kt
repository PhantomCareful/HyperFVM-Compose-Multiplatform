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
import com.careful.hyperfvm.compose.data.cardDetail.fiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 哈迪斯神使：金卡（海星类），CSV `card_data_3.csv` 的「哈迪斯神使」一行。
 *
 * 形态：哈迪斯神使 → 哈迪斯圣神（三转）→ 冥神·哈迪斯（四转）→ 至尊冥神（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U），
 * 三条攻击力行分别对应终转前的紫红子弹、终转前的蓝子弹与终转后的子弹。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名由卡种模板按行补齐。
 * `support_1` / `support_2` 都是「无」，这张金卡没有援护数据。
 * 食神谱记在 [cookeries]。
 *
 * 售后服务：五向子弹（[AttackRoutes.SeaStarFiveWay]），五个方向的子弹对增幅卡一视同仁：
 * 五向增幅、反弹增伤、全能增幅对五个方向全部有效，所以不分方向。
 * CSV 的拐卡名单只有「五向增幅卡」，不挂平射槽；子弹可以被反弹，挂反弹槽。
 * 合成材料是猪猪料理机与炭烧海星。
 */
internal object HadesEnvoyCard : DefenseCard {

    override val id: String = "x1113120a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "哈迪斯神使",
            image = "x1113120a",
            stage = CardStage.Base,
            ability = "向5个方向分别发射1枚直线类型子弹",
        ),
        CardForm(
            name = "哈迪斯圣神",
            image = "x1113120b",
            stage = CardStage.Third,
            ability = "每个方向的子弹数量增加1发",
        ),
        CardForm(
            name = "冥神·哈迪斯",
            image = "x1113120c",
            stage = CardStage.Fourth,
            ability = "子弹+1，附加减速",
        ),
        CardForm(
            name = "至尊冥神",
            image = "x1113120d",
            stage = CardStage.Final,
            ability = "攻击力提升，子弹穿透",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "海星类",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    // 大标题只写「攻击力」，各形态的子弹写进行小标题（蓝子弹只是其中一种子弹）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "紫红子弹",
                    kind = StatKind.Attack,
                    values = stars(
                        65.0, 75.0, 85.0, 95.0, 115.0, 135.0, 155.0, 185.0,
                        215.0, 255.0, 305.0, 385.0, 510.0, 620.0, 750.0, 880.0,
                        1030.0, 1320.0, 1980.0,
                    ),
                ),
                // 蓝子弹（三转、四转形态混在紫红子弹里的一发）只有正常子弹 20% 的攻击力，
                // 不参与任何加成计算，归入 Other 只进星级表展示，增幅攻击力表不为它出列。
                StatRow(
                    label = "蓝子弹",
                    kind = StatKind.Other,
                    values = stars(
                        13.0, 15.0, 17.0, 19.0, 23.0, 27.0, 31.0, 37.0,
                        43.0, 51.0, 61.0, 77.0, 102.0, 124.0, 150.0, 176.0,
                        206.0, 264.0, 396.0,
                    ),
                ),
                StatRow(
                    label = "终转",
                    kind = StatKind.Attack,
                    values = stars(
                        71.0, 82.0, 93.0, 104.0, 126.0, 148.0, 170.0, 203.0,
                        236.0, 280.0, 335.0, 423.0, 561.0, 682.0, 825.0, 968.0,
                        1133.0, 1452.0, 2178.0,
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
        costImages = listOf("x12257110", "x12257120", "x12257130", "x12257140"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1113120a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1113120b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1113120c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1113120d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257110", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257120", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257130", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257140", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611153", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612153", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613153", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621153", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622153", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623153", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13631153", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632153", decompose = 28, exchange = 102),
            DecomposeEntry(image = "x13633153", decompose = 28, exchange = 102),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12100700", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与方向各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1.2/2.2/3"),
        CardTrait(title = "子弹方向", content = "±35.26°，±90°，180°"),
        CardTrait(title = "三转", content = "第一圈的蓝色子弹伤害只有20%**（是设定不是bug）**，且**不受加成**"),
        CardTrait(title = "四转", content = "内圈的2发紫红色子弹附带减速效果，减速1秒"),
        CardTrait(title = "终转", content = "移除**蓝子弹**，三发子弹伤害均正常，附加穿透效果，并且贴脸时子弹可全部命中"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "海星拉面", effect = "攻击力提升12%", image = "card_data_cookery_3_15"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「冥神结晶」（0x14900064）补，
    // 「嵌入真爱谱中，可以加强冥神哈迪斯的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "冥神结晶",
        image = "x14900064",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「无需气泡」「减速」「反弹」取自 CSV additional_info 的 🫧 / 🧊 / 🍮 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "无需气泡", content = "卡片可直接在海底生存"),
        CardAttribute(title = "减速", content = "**四转时**，内圈的2发紫红色子弹附带减速效果，减速1秒"),
        CardAttribute(title = "反弹", content = "子弹可以被反弹"),
        CardAttribute(title = "穿透", content = "终转后，子弹附带穿透效果"),
    )

    override val notes: String = ""

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(PigCookingMachineCard, CharcoalGrilledSeaStarCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(fiveWaySlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
