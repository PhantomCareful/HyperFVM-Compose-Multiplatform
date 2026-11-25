package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 魔杖蛇：生肖卡，CSV `card_data_4.csv` 的「魔杖蛇」一行。
 *
 * 形态：魔杖蛇 → 青木魔杖蛇 → 凤羽魔杖蛇。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 */
internal object WandSnakeCard : DefenseCard {

    override val id: String = "x11122530"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "魔杖蛇",
            image = "x11122530",
            stage = CardStage.Base,
            ability = "给周围3×3范围旋转攻击卡片和本行直线喷射类卡片提高攻击力",
        ),
        CardForm(
            name = "青木魔杖蛇",
            image = "x1112253e",
            stage = CardStage.First,
            ability = "旋转类卡片加成范围扩大到5×5",
        ),
        CardForm(
            name = "凤羽魔杖蛇",
            image = "x1112253f",
            stage = CardStage.Second,
            ability = "攻击力大幅提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/C.喷壶增幅",
        energy = "310",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Spray,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.05, 1.1, 1.15, 1.2, 1.3, 1.4, 1.5, 1.6,
                        1.7, 1.9, 2.1, 2.3, 2.5, 2.8, 3.1, 3.4,
                        3.7,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.85, 1.9, 1.95, 2.0, 2.1, 2.2, 2.3, 2.4,
                        2.5, 2.7, 2.9, 3.1, 3.3, 3.6, 3.9, 4.2,
                        4.5,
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
            42.0, 39.0, 36.0, 33.0, 30.0, 27.0, 24.0, 20.0,
            15.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12267610", "x12267620", "x12267630", "x12267640"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(
                image = "x11122530",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112253e",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112253f",
                decompose = 39,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12267610",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12267620",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12267630",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12267640",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611280",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612280",
                decompose = 5,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621280",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622280",
                decompose = 8,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623280",
                decompose = 8,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3/5×5/5×5范围的旋转喷壶类和附加类，以及本行的咖啡喷壶类"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "暴打柠檬茶", effect = "增幅倍率提升1.2", image = "card_data_cookery_3_43"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：魔杖蛇结晶给增幅倍率加固定值（0.04~1.5，其它增幅卡数值表）。
    override val crystal: CardCrystal = CardCrystal(
        name = "魔杖蛇结晶",
        image = "x14900132",
        kind = CrystalKind.Amplify,
        values = CrystalValues.Amplify,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 本行增幅机制
        - 类似于投掷增幅的**单行增幅**，即：仅增幅直线喷射卡片**落在魔杖蛇所在行的子弹**
        ## 附加说明
        - 当增幅倍率＞5倍时**（注意是大于）**，造成0秒减速效果，可用于破火护盾BUFF
    """.trimIndent()

    // 相关卡片：这张卡是「塔拉萨神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ThalassaEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
