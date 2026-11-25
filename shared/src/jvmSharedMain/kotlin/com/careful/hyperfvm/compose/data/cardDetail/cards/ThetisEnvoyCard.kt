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
 * 忒提丝神使：金卡，反弹类，CSV `card_data_3.csv` 的「忒提丝神使」一行。
 *
 * 形态：忒提丝神使 → 忒提丝圣神（三转）→ 水神·忒提丝（四转）→ 至尊水神（终转）。
 * 星级表两条附加伤害曲线（不转、四转，Max / Ultra 也有数据）；附加伤害是固定加值，
 * 落在攻击力公式外层的「反弹」一项。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 技能是毒伤（Lv0~Lv8），技能书图 id 与分解兑换里的技能书一格一致。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」。
 * 合成材料见 CSV 的 `name_1_1` / `name_1_2`：什锦布丁汪（布丁汪二转）与节能反弹布丁（樱桃一转）。
 */
internal object ThetisEnvoyCard : DefenseCard {

    override val id: String = "x1112207a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "忒提丝神使",
            image = "x1112207a",
            stage = CardStage.Base,
            ability = "改变直线子弹方向，同时附加大量攻击力，几率附加毒伤",
        ),
        CardForm(
            name = "忒提丝圣神",
            image = "x1112207b",
            stage = CardStage.Third,
            ability = "100%附加毒buff",
        ),
        CardForm(
            name = "水神·忒提丝",
            image = "x1112207c",
            stage = CardStage.Fourth,
            ability = "反弹伤害再次提高",
        ),
        CardForm(
            name = "至尊水神",
            image = "x1112207d",
            stage = CardStage.Final,
            ability = "反弹子弹数量翻倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "200",
        cooldown = "7",
        category = "反弹类",
        energy = "150",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "反弹增伤(不转、四转)",
            kind = StatKind.Rebound,
            amplifierCategory = AmplifierCategory.Rebound,
            rows = listOf(
                StatRow(
                    label = "不转反弹增伤",
                    kind = StatKind.Rebound,
                    values = stars(
                        21.0, 23.0, 26.0, 30.0, 34.0, 38.0, 44.0, 55.0,
                        68.0, 93.0, 118.0, 146.0, 174.0, 202.0, 237.0, 273.0,
                        307.0, 350.0, 450.0,
                    ),
                ),
                StatRow(
                    label = "四转反弹增伤",
                    kind = StatKind.Rebound,
                    values = stars(
                        38.0, 42.0, 47.0, 54.0, 61.0, 68.0, 79.0, 100.0,
                        121.0, 167.0, 213.0, 263.0, 313.0, 364.0, 427.0, 490.0,
                        553.0, 650.0, 800.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "毒伤",
        detail = "毒伤",
        values = skillValues(
            100.0, 120.0, 140.0, 160.0, 180.0, 200.0, 220.0, 250.0,
            300.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12262910", "x12262920", "x12262930", "x12262940"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(
                image = "x1112207a",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112207b",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112207c",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112207d",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12262910",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12262920",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12262930",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12262940",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611218",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612218",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13613218",
                decompose = 2,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621218",
                decompose = 3,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13622218",
                decompose = 3,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13623218",
                decompose = 3,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13631218",
                decompose = 28,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13632218",
                decompose = 0,
                exchange = 88,
            ),
            DecomposeEntry(
                image = "x13633218",
                decompose = 0,
                exchange = 88,
            ),
            DecomposeEntry(
                image = "x12100f00",
                decompose = 2,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "毒伤概率", content = "5%/100%/100%/100%"),
        CardTrait(title = "终转", content = "被反弹的子弹会被复制1发，并且继承原子弹的一切属性"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 毒伤说明
        - 每15对老鼠造成 **毒伤** 伤害，持续3次，多次作用只刷新不叠加
        ## 附加伤害说明
        - 无论是先过火还是先反弹，总伤害皆为：**(子弹原攻击力+反弹附伤)×火盆倍率**
        """.trimIndent()

    // 相关卡片：CSV 的 name_1_1 / name_1_2 指到两张原材料。布丁汪用二转形态；
    // 樱桃反弹布丁是例外——忒提丝出卡时它还没开放二转，游戏直接拿一转「节能反弹布丁」合的。
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(
            PuddingDogCard to PuddingDogCard.secondForm,
            CherryPuddingCard to CherryPuddingCard.forms.first { it.stage == CardStage.First },
        )

    /**
     * 这张卡自己能被哪些拐增幅。
     *
     * CSV 里没有为反弹卡单独记白名单；等「各种数据」版块开始做反弹增伤计算时，
     * 再按目标卡的星表与附加说明反查哪些攻击卡的子弹能吃到它。
     */
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
