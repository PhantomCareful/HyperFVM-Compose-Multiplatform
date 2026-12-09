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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spraySlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 赫斯提亚神使：金卡（喷壶类/咖啡喷壶类），CSV `card_data_3.csv` 的「赫斯提亚神使」一行。
 *
 * 形态：赫斯提亚神使 → 赫斯提亚圣神（三转）→ 圣火女神·赫斯提亚（四转）→ 至尊圣火女神（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U）：
 * 「不转攻击力」「三转攻击力」两条来自 CSV；终转增幅前的攻击力与三转相同，
 * 所以不占星级表的新行，只在增幅攻击力里补一列「终转」常驻。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名由卡种模板按行补齐。
 * 食神谱记在 [cookeries]。
 *
 * 售后服务：向前方 3 行释放神圣穿透型火焰，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使都只增幅「本行」的咖啡喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏），挂喷壶与全能两个槽位；
 * 喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 *
 * 档位增幅：[crossRowBoost] 是这张卡自己的叠加机制（终转生效，场上任意形态圣火女神
 * 凑满 8 只时攻击力 ×1.5）。星级表不加行，增幅攻击力里补一列「终转」常驻；
 * 开关只给这一列乘 1.5（再走完整公式）。
 * 合成材料是岩浆烈焰龙与海鲜肥牛锅。
 */
internal object HestiaEnvoyCard : DefenseCard {

    override val id: String = "x1112248a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "赫斯提亚神使",
            image = "x1112248a",
            stage = CardStage.Base,
            ability = "施展火焰术，向前方3行释放神圣穿透型火焰，灼烧沿途鼠军",
        ),
        CardForm(
            name = "赫斯提亚圣神",
            image = "x1112248b",
            stage = CardStage.Third,
            ability = "伤害大幅度提升,几率眩晕,灰烬效果",
        ),
        CardForm(
            name = "圣火女神·赫斯提亚",
            image = "x1112248c",
            stage = CardStage.Fourth,
            ability = "可伤害老鼠类型增加空中和地下",
        ),
        CardForm(
            name = "至尊圣火女神",
            image = "x1112248d",
            stage = CardStage.Final,
            ability = "同类卡片可提升伤害，几率产生暴烈一击",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "咖啡喷壶类",
        energy = "320",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    // 大标题只写两条曲线：终转增幅前的攻击力与三转相同，不单列；
    // 终转叠满 8 只圣火女神的 ×1.5 由叠加增幅开关叠在增幅攻击力的「终转」列上。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        80.0, 90.0, 100.0, 120.0, 140.0, 160.0, 180.0, 200.0,
                        250.0, 300.0, 400.0, 550.0, 700.0, 850.0, 1050.0, 1250.0,
                        1500.0, 2250.0, 3380.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        128.0, 144.0, 160.0, 192.0, 224.0, 256.0, 288.0, 320.0,
                        400.0, 480.0, 640.0, 880.0, 1120.0, 1360.0, 1680.0, 2000.0,
                        2400.0, 3600.0, 5408.0,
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
        costImages = listOf("x12267110", "x12267120", "x12267130", "x12267140"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112248a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112248b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112248c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112248d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267110", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267120", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267130", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267140", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611267", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612267", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613267", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621267", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622267", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623267", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13631267", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632267", decompose = 28, exchange = 109),
            DecomposeEntry(image = "x13633267", decompose = 28, exchange = 109),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12101900", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3行"),
        CardTrait(title = "三转", content = "击杀灰烬、20%概率附带眩晕效果，眩晕2秒"),
        CardTrait(title = "四转", content = "可攻击空中和地下的老鼠"),
        CardTrait(title = "终转", content = "20%概率造成2倍伤害"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "火焰冰淇淋", effect = "攻击力提升30%", image = "card_data_cookery_3_38"),
    )

    override val collections: List<String> = emptyList()

    // 「眩晕」取自 CSV additional_info 的 🎯 小节；「穿透」不在本卡，这里只有眩晕。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "眩晕", content = "三转后，20%概率附带眩晕效果，眩晕2秒"),
    )

    // 附加说明取自 CSV 的 🤔 小节；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 同类卡伤害叠加说明
        - 终转攻击力 = 基础攻击力 × (1 + 0.08 × (场上任意形态圣火女神数量 - 1))
        - 在场8只后，叠加效果到达上限**（1.5倍）**
        ## 附加说明
        - 可以攻击到幽灵鼠和非主流鼠，无法攻击到蛤蜊鼠
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 没有，但 base_info 的 name_1_1/name_1_2
    // 指到这张金卡的两张原材料卡（二转形态）：岩浆烈焰龙与海鲜肥牛锅；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(FlameDragonCard, BeefHotpotCard)

    // 档位增幅：终转的同类卡叠满 8 只圣火女神时基础攻击力 ×1.5。
    // 星级表不加行，增幅攻击力补一列「终转」常驻；开关只给这一列乘 1.5。
    // 关是默认档——场上没有凑满 8 只圣火女神时不叠加（标题格式与里格神使一致）。
    override val crossRowBoost: CardCrossRowBoost = CardCrossRowBoost(
        section = "叠加增幅",
        title = "在场8只圣火女神后\n攻击力×1.5",
        summary = "将自动计算出启用后的数据",
        stage = CardStage.Final,
        baseRow = "三转攻击力",
        attackMultiplier = 1.5,
        attackLabel = "终转",
    )

    override val amplifierSlots: List<AmplifierSlot> = listOf(spraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
