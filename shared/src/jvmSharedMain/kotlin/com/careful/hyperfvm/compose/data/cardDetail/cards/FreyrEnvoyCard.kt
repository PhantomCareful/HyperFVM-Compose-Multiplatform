package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 弗雷神使：金卡，CSV `card_data_3.csv` 的「弗雷神使」一行。
 *
 * 形态：弗雷神使 → 弗雷圣神 → 丰饶神·弗雷 → 至尊丰饶神。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 */
internal object FreyrEnvoyCard : DefenseCard {

    override val id: String = "x1112258a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "弗雷神使",
            image = "x1112258a",
            stage = CardStage.Base,
            ability = "可为5×5范围内5方向卡片增加攻击力，同类卡片效果不叠加",
        ),
        CardForm(
            name = "弗雷圣神",
            image = "x1112258b",
            stage = CardStage.Third,
            ability = "可增幅的多向类卡片增加",
        ),
        CardForm(
            name = "丰饶神·弗雷",
            image = "x1112258c",
            stage = CardStage.Fourth,
            ability = "增幅倍率提升",
        ),
        CardForm(
            name = "至尊丰饶神",
            image = "x1112258d",
            stage = CardStage.Final,
            ability = "同类卡片加成可以叠加2次",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "增幅类/名单类增幅/B.五向增幅",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.FiveWay,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.16, 1.18, 1.2, 1.22, 1.27, 1.32, 1.38, 1.44,
                        1.5, 1.56, 1.81, 2.26, 2.71, 3.16, 3.61, 4.06,
                        4.51, 5.0, 5.5,
                    ),
                ),
                StatRow(
                    label = "四转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.16, 2.18, 2.2, 2.22, 2.27, 2.32, 2.38, 2.44,
                        2.5, 2.56, 2.81, 3.26, 3.71, 4.16, 4.61, 5.06,
                        5.51, 6.0, 6.5,
                    ),
                ),
                // 终转后可与自身叠加两次（倍率直接相加）：四转倍率 ×3；
                // 叠加的每一份各自吃增幅，所以 copies = 3。
                StatRow(
                    label = "终转叠加两次",
                    kind = StatKind.Amplify,
                    values = stars(
                        6.48, 6.54, 6.6, 6.66, 6.81, 6.96, 7.14, 7.32,
                        7.5, 7.68, 8.43, 9.78, 11.13, 12.48, 13.83, 15.18,
                        16.53, 18.0, 19.5,
                    ),
                    copies = 3,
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
            35.0, 33.0, 31.0, 29.0, 27.0, 25.0, 22.0, 18.0,
            12.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12269110", "x12269120", "x12269130", "x12269140"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(
                image = "x1112258a",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112258b",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112258c",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1112258d",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12269110",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12269120",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12269130",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x12269140",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13611290",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13612290",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13613290",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13621290",
                decompose = 0,
                exchange = 92,
            ),
            DecomposeEntry(
                image = "x13622290",
                decompose = 0,
                exchange = 92,
            ),
            DecomposeEntry(
                image = "x13623290",
                decompose = 0,
                exchange = 92,
            ),
            DecomposeEntry(
                image = "x13631290",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13632290",
                decompose = 0,
                exchange = 115,
            ),
            DecomposeEntry(
                image = "x13633290",
                decompose = 0,
                exchange = 115,
            ),
            DecomposeEntry(
                image = "x12101b00",
                decompose = 0,
                exchange = 0,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "5×5"),
        CardTrait(title = "终转", content = "可与自身或其他五向增幅卡叠加两次倍率**（三个倍率直接相加）**；为方便起见，本App计算增幅倍率时仅考虑与自身叠加的场景"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 终转的叠加加成（可与自身叠加两次、三个倍率直接相加）在星级表里单独列成
    // 「终转叠加两次」一行；作为拐卡被别家售后服务长按终转形态打开时，
    // 用这个开关在「终转叠加两次」与「四转倍率」两行之间切换：
    // 开启代表场上真有另两张同类卡可叠，算出的倍率按 3 份加值处理（行内 copies = 3）。
    override val crossRowBoost: CardCrossRowBoost = CardCrossRowBoost(
        section = "叠加增幅",
        title = "增幅倍率×3",
        summary = "将自动计算出启用后的数据",
        stage = CardStage.Final,
        boostedRow = "终转叠加两次",
        baseRow = "四转倍率",
    )

    // 相关卡片：CSV 的 corresponding_golden_card_name 指到这张金卡的两张原材料卡（二转形态）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(GrainHarvestCard, FiveElementSnakeCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
