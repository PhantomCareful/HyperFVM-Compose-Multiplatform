package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrossRowBoost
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

/**
 * 欧若拉神使：金卡，CSV `card_data_3.csv` 的「欧若拉神使」一行。
 *
 * 形态：欧若拉神使 → 欧若拉圣神 → 曙光女神·欧若拉 → 至尊曙光女神。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 */
internal object AuroraEnvoyCard : DefenseCard {

    override val id: String = "x1112085a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "欧若拉神使",
            image = "x1112085a",
            stage = CardStage.Base,
            ability = "使用魔法球引导胜利曙光，为本行投掷类子弹提高攻击力",
        ),
        CardForm(
            name = "欧若拉圣神",
            image = "x1112085b",
            stage = CardStage.Third,
            ability = "增加啃咬反伤和死亡爆炸",
        ),
        CardForm(
            name = "曙光女神·欧若拉",
            image = "x1112085c",
            stage = CardStage.Fourth,
            ability = "攻击加成大幅提升",
        ),
        CardForm(
            name = "至尊曙光女神",
            image = "x1112085d",
            stage = CardStage.Final,
            ability = "加成范围扩大到3行，上下2行加成20%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/子弹类增幅/投掷增幅",
        energy = "190",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Throw,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.3, 2.4, 2.5, 2.6, 2.7, 2.9, 3.1, 3.3,
                        3.5, 3.7, 4.0, 4.3, 4.6, 5.0, 5.4, 5.9,
                        6.4, 6.9, 7.4,
                    ),
                ),
                StatRow(
                    label = "四转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.99, 3.12, 3.25, 3.38, 3.51, 3.77, 4.03, 4.29,
                        4.55, 4.81, 5.2, 5.59, 5.98, 6.5, 7.02, 7.67,
                        8.32, 8.97, 9.62,
                    ),
                ),
                // 终转倍率 = 四转倍率 × 1.4（附加说明里的「总倍率上限 1.4 倍」直接算进表里）。
                StatRow(
                    label = "终转×1.4",
                    kind = StatKind.Amplify,
                    values = stars(
                        4.186, 4.368, 4.55, 4.732, 4.914, 5.278, 5.642, 6.006,
                        6.37, 6.734, 7.28, 7.826, 8.372, 9.1, 9.828, 10.738,
                        11.648, 12.558, 13.468,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            30.0, 28.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
            7.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261610", "x12261620", "x12261630", "x12261640"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(
                image = "x1112085a",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112085b",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112085c",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112085d",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12261610",
                decompose = 0,
                exchange = 21,
            ),
            DecomposeEntry(
                image = "x12261620",
                decompose = 0,
                exchange = 52,
            ),
            DecomposeEntry(
                image = "x12261630",
                decompose = 0,
                exchange = 98,
            ),
            DecomposeEntry(
                image = "x12261640",
                decompose = 0,
                exchange = 185,
            ),
            DecomposeEntry(
                image = "x13611204",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612204",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13613204",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621204",
                decompose = 18,
                exchange = 96,
            ),
            DecomposeEntry(
                image = "x13622204",
                decompose = 18,
                exchange = 96,
            ),
            DecomposeEntry(
                image = "x13623204",
                decompose = 18,
                exchange = 96,
            ),
            DecomposeEntry(
                image = "x13631204",
                decompose = 28,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13632204",
                decompose = 28,
                exchange = 128,
            ),
            DecomposeEntry(
                image = "x13633204",
                decompose = 28,
                exchange = 128,
            ),
            DecomposeEntry(
                image = "x12100b00",
                decompose = 2,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "三转", content = "啃咬时增加3×3反伤，死亡时增加3×3十字900灰烬爆炸"),
        CardTrait(title = "终转", content = "每个欧若拉均可为本行提供1倍加成，为侧行提供0.2倍加成（上限0.4倍），总倍率上限1.4倍"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：曙光女神结晶给增幅倍率加固定值（0.06~1.92，欧若拉神使数值表）。
    override val crystal: CardCrystal = CardCrystal(
        name = "曙光女神结晶",
        image = "x14900105",
        kind = CrystalKind.Amplify,
        values = CrystalValues.Aurora,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 此类卡还可增幅[大地女神&导弹蛇&生煎锅类]
        - 同行多个增幅时取最大为生效数值
        - 当增幅倍率＞5倍时**（注意是大于）**，造成0秒减速效果，可用于破火护盾BUFF
        """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(FruitTowerCard, PigBoosterCard)

    // 终转的跨行加成（上下 2 行各 0.2、叠满 1.4 倍）在星级表里单独列成「终转×1.4」一行；
    // 投掷卡长按终转形态打开本卡的售后服务时，用这个开关就在「终转×1.4」与「四转倍率」两行之间切换。
    override val crossRowBoost: CardCrossRowBoost = CardCrossRowBoost(
        section = "跨行增幅",
        title = "增幅倍率×1.4",
        summary = "将自动计算出启用后的数据",
        stage = CardStage.Final,
        boostedRow = "终转×1.4",
        baseRow = "四转倍率",
    )

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
