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
import com.careful.hyperfvm.compose.data.cardDetail.fixedPathSlot
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 神农氏神使：金卡（直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类），
 * CSV `card_data_3.csv` 的「神农氏神使」一行。
 *
 * 形态：神农氏神使 → 神农氏圣神（三转）→ 炎帝·神农氏（四转）→ 至尊炎帝（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U），
 * 「不转」「三转」「终转」三条攻击力行分别对应不转、三转与终转形态（四转没有单独的曲线）；
 * CSV 的 `star` 大标题漏写了「终转」，但 `star_detail` 有「终转攻击力」一行，这里补齐标题。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 * 食神谱「米其林雀烧」记在 [cookeries]（攻击力提升 40%、攻击间隔减少 0.6 秒；
 * CSV 原文写「攻速降低0.6秒」，与卡面说明「攻速提升0.6秒」同义，统一改写为「攻击间隔减少」句式）。
 * 真爱结晶按 `card_desc.xml` 的「炎帝结晶」（0x14900107）补，
 * 「嵌入真爱谱中，可以加强炎帝神农氏的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：朱雀与竖向子弹都沿固定轨迹飞行（[AttackRoutes.FixedPath]），
 * CSV 的拐卡名单是「固定轨迹增幅卡」，挂固定轨迹槽（[fixedPathSlot]，
 * 音盒马 / 浮生茶 / 阿斯特神使三张任选）与全能槽（战旗马）；
 * 子弹不可过火、不可反弹，不挂反弹槽。
 * 合成材料是炎凰马与灯影花糕（CSV 的 `name_1_1` / `name_1_2` 依次为焚天炎凰马 / 梦境灯影花糕）。
 */
internal object ShennongEnvoyCard : DefenseCard {

    override val id: String = "x1112298a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "神农氏神使",
            image = "x1112298a",
            stage = CardStage.Base,
            ability = "召唤2只朱雀沿固定轨迹攻击沿途鼠军，放卡≥7增竖向轨迹",
        ),
        CardForm(
            name = "神农氏圣神",
            image = "x1112298b",
            stage = CardStage.Third,
            ability = "伤害大幅度提升，可对魂系老鼠造成高额伤害",
        ),
        CardForm(
            name = "炎帝·神农氏",
            image = "x1112298c",
            stage = CardStage.Fourth,
            ability = "可伤害老鼠类型增加空中和地下",
        ),
        CardForm(
            name = "至尊炎帝",
            image = "x1112298d",
            stage = CardStage.Final,
            ability = "朱雀伤害范围扩大到3行，伤害再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类",
        energy = "320",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U；
    // 大标题漏写终转，按 star_detail 的第三条曲线补全。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转、终转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        90.0, 100.0, 110.0, 130.0, 150.0, 180.0, 210.0, 240.0,
                        270.0, 320.0, 479.0, 620.0, 800.0, 1020.0, 1250.0, 1480.0,
                        1730.0, 2520.0, 3770.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        117.0, 130.0, 143.0, 169.0, 195.0, 234.0, 273.0, 312.0,
                        351.0, 416.0, 622.0, 806.0, 1040.0, 1326.0, 1625.0, 1924.0,
                        2249.0, 3276.0, 4901.0,
                    ),
                ),
                StatRow(
                    label = "终转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        144.0, 160.0, 176.0, 208.0, 240.0, 288.0, 336.0, 384.0,
                        432.0, 512.0, 766.0, 992.0, 1280.0, 1632.0, 2000.0, 2368.0,
                        2768.0, 4032.0, 6032.0,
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
            3.5, 3.45, 3.4, 3.35, 3.3, 3.25, 3.2, 3.1,
            3.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0b10", "x122a0b20", "x122a0b30", "x122a0b40"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112298a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112298b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112298c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112298d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0b10", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0b20", decompose = 0, exchange = 42),
            DecomposeEntry(image = "x122a0b30", decompose = 0, exchange = 85),
            DecomposeEntry(image = "x122a0b40", decompose = 0, exchange = 182),
            DecomposeEntry(image = "x13611341", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612341", decompose = 2, exchange = 75),
            DecomposeEntry(image = "x13613341", decompose = 2, exchange = 75),
            DecomposeEntry(image = "x13621341", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622341", decompose = 3, exchange = 95),
            DecomposeEntry(image = "x13623341", decompose = 3, exchange = 95),
            DecomposeEntry(image = "x13631341", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632341", decompose = 28, exchange = 116),
            DecomposeEntry(image = "x13633341", decompose = 28, exchange = 116),
            // 进化凭证：`decompose_compose` / `get_compose`；图是「炎帝神农氏进化凭证」x12102100。
            DecomposeEntry(image = "x12102100", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，单方向子弹数量与三转对魂系增伤各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1"),
        CardTrait(title = "三转", content = "对魂系老鼠造成2倍伤害"),
        CardTrait(title = "四转", content = "追加空、地鼠军"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "米其林雀烧",
            effect = "攻击力提升40%、攻击间隔减少0.6秒",
            image = "card_data_cookery_3_44",
        ),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「炎帝结晶」（0x14900107）补，
    // 「嵌入真爱谱中，可以加强炎帝神农氏的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "炎帝结晶",
        image = "x14900107",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 的攻击机制说明与附加说明两个小节。
    override val notes: String = """
        ## 子弹方向
        - 子弹从场地左右两边对向飞出，飞至对向场地边界后原路折返，攻击沿途上中下3行陆军，四转追加空、地；中路受击4次,上下路受击2次
        - 在场7只后，场上攻击力最高的1只炎帝每5秒在右上方召唤2发竖向子弹攻击7~9列，8列受击2次
        ## 附加说明
        - 可穿岩浆
        - 击杀灰烬
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(FlamePhoenixHorseCard, LanternCakeCard)

    // 拐卡名单是「固定轨迹增幅卡」：走固定轨迹路线，挂固定轨迹槽与全能槽；
    // 不可过火、不可反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
