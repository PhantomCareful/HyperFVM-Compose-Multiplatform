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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 祝融神使：金卡（投掷类/灼烧投手），CSV `card_data_3.csv` 的「祝融神使」一行。
 *
 * 形态：祝融神使 → 祝融圣神（三转）→ 赤帝·祝融（四转）→ 至尊赤帝（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星 + M / U），
 * 「不转」「三转」「终转」三条攻击力行分别对应不转、三转与终转形态（四转没有单独的曲线）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 * CSV 的 `support_1` / `support_2` 都是「无」，这张金卡没有援护数据。
 * 食神谱记在 [cookeries]；没有真爱结晶。
 *
 * 售后服务：灼烧火球是抛物线投掷物，吃投掷增幅而不是平射（[AttackRoutes.BurnThrow]）；
 * CSV 的拐卡名单是「投手增幅卡」，与其它投掷类卡一样挂投掷与全能两个槽位。
 * 合成材料是生煎锅与铛铛虎。
 */
internal object ZhurongEnvoyCard : DefenseCard {

    override val id: String = "x1112090a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "祝融神使",
            image = "x1112090a",
            stage = CardStage.Base,
            ability = "向前方投掷高温火球，持续燃烧老鼠",
        ),
        CardForm(
            name = "祝融圣神",
            image = "x1112090b",
            stage = CardStage.Third,
            ability = "伤害提高，攻击距离增加",
        ),
        CardForm(
            name = "赤帝·祝融",
            image = "x1112090c",
            stage = CardStage.Fourth,
            ability = "燃烧范围扩大",
        ),
        CardForm(
            name = "至尊赤帝",
            image = "x1112090d",
            stage = CardStage.Final,
            ability = "燃烧范围和伤害提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/灼烧投手",
        energy = "245",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转、终转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        9.0, 10.0, 12.0, 15.0, 18.0, 22.0, 26.0, 32.0,
                        36.0, 42.0, 48.0, 57.0, 66.0, 75.0, 85.0, 95.0,
                        105.0, 127.0, 178.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        11.0, 13.0, 15.0, 19.0, 23.0, 28.0, 33.0, 41.0,
                        46.0, 54.0, 62.0, 74.0, 85.0, 97.0, 110.0, 123.0,
                        136.0, 165.0, 231.0,
                    ),
                ),
                StatRow(
                    label = "终转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        16.0, 18.0, 22.0, 28.0, 33.0, 41.0, 49.0, 60.0,
                        67.0, 79.0, 90.0, 107.0, 124.0, 141.0, 160.0, 179.0,
                        197.0, 239.0, 335.0,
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
            3.8, 3.7, 3.5, 3.3, 3.1, 2.9, 2.7, 2.5,
            2.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262010", "x12262020", "x12262030", "x12262040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112090a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112090b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112090c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112090d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12262010", decompose = 0, exchange = 21),
            DecomposeEntry(image = "x12262020", decompose = 0, exchange = 42),
            DecomposeEntry(image = "x12262030", decompose = 0, exchange = 84),
            DecomposeEntry(image = "x12262040", decompose = 0, exchange = 168),
            DecomposeEntry(image = "x13611208", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612208", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613208", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621208", decompose = 18, exchange = 90),
            DecomposeEntry(image = "x13622208", decompose = 18, exchange = 90),
            DecomposeEntry(image = "x13623208", decompose = 18, exchange = 90),
            DecomposeEntry(image = "x13631208", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632208", decompose = 0, exchange = 100),
            DecomposeEntry(image = "x13633208", decompose = 0, exchange = 100),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12100c00", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，攻击距离与逐形态的攻击范围各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击距离", content = "4/5/5/5格"),
        CardTrait(title = "攻击范围", content = "3×3/3×3/5×5/5×7"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "明炉炭烧", effect = "攻击力提升15%", image = "card_data_cookery_3_27"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「赤帝结晶」（0x14900071）补，
    // 「嵌入真爱谱中，可以加强赤帝祝融的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "赤帝结晶",
        image = "x14900071",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 每轮攻击造成10次伤害，间隔0.2秒
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(PanFriedPotCard, DangDangTigerCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BurnThrow
}
