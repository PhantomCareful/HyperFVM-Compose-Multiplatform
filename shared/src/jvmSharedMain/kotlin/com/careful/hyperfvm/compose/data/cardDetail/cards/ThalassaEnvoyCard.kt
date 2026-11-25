package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 塔拉萨神使：金卡，CSV `card_data_3.csv` 的「塔拉萨神使」一行。
 *
 * 形态：塔拉萨神使 → 塔拉萨圣神 → 海洋女神·塔拉萨 → 至尊海洋女神。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 */
internal object ThalassaEnvoyCard : DefenseCard {

    override val id: String = "x1112277a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "塔拉萨神使",
            image = "x1112277a",
            stage = CardStage.Base,
            ability = "为范围内旋转类和本行喷射卡片提高攻击力，同类不叠加",
        ),
        CardForm(
            name = "塔拉萨圣神",
            image = "x1139065b",
            stage = CardStage.Third,
            ability = "无需格子就可以种卡",
        ),
        CardForm(
            name = "海洋女神·塔拉萨",
            image = "x1139065c",
            stage = CardStage.Fourth,
            ability = "攻击力大幅提升",
        ),
        CardForm(
            name = "至尊海洋女神",
            image = "x1139065d",
            stage = CardStage.Final,
            ability = "场上任意放置4张卡后即可全屏增幅，攻击力再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/C.喷壶增幅",
        energy = "360",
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
                        1.6, 1.7, 1.8, 1.9, 2.0, 2.2, 2.4, 2.6,
                        2.8, 3.0, 3.3, 3.6, 4.0, 4.5, 5.0, 5.5,
                        6.0, 6.5, 7.0,
                    ),
                ),
                StatRow(
                    label = "四转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.6, 2.7, 2.8, 2.9, 3.0, 3.2, 3.4, 3.6,
                        3.8, 4.0, 4.3, 4.6, 5.0, 5.5, 6.0, 6.5,
                        7.0, 7.5, 8.0,
                    ),
                ),
                StatRow(
                    label = "终转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        5.1, 5.2, 5.3, 5.4, 5.5, 5.7, 5.9, 6.1,
                        6.3, 6.5, 6.8, 7.1, 7.5, 8.0, 8.5, 9.0,
                        9.5, 10.0, 10.5,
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
            40.0, 38.0, 36.0, 33.0, 29.0, 25.0, 21.0, 17.0,
            12.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12289210", "x12289220", "x12289230", "x12289240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(
                image = "x1112277a",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1139065b",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1139065c",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1139065d",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12289210",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12289220",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12289230",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12289240",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611316",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612316",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13613316",
                decompose = 15,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621316",
                decompose = 0,
                exchange = 95,
            ),
            DecomposeEntry(
                image = "x13622316",
                decompose = 0,
                exchange = 95,
            ),
            DecomposeEntry(
                image = "x13623316",
                decompose = 0,
                exchange = 95,
            ),
            DecomposeEntry(
                image = "x13631316",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13632316",
                decompose = 0,
                exchange = 115,
            ),
            DecomposeEntry(
                image = "x13633316",
                decompose = 0,
                exchange = 115,
            ),
            DecomposeEntry(
                image = "x12101e00",
                decompose = 12,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "5×5范围的旋转喷壶类，5×1范围的附加类，以及本行的咖啡喷壶类"),
        CardTrait(title = "三转", content = "变为悬浮卡"),
        CardTrait(title = "终转", content = "放置4张后，增幅范围变为全屏"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "暴打柠檬茶", effect = "增幅倍率提升1.5", image = "card_data_cookery_3_43"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 当增幅倍率＞5倍时**（注意是大于）**，造成0秒减速效果，可用于破火护盾BUFF
    """.trimIndent()

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(JuicerCard, WandSnakeCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
