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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.grainHarvestStackSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 五谷丰登：普通卡，CSV `card_data_1.csv` 的「五谷丰登」一行。
 *
 * 形态：五谷丰登 → 五谷营养餐 → 杂粮大丰收。
 * CSV 的 `transfer_certificate_info` 是「无」，没有转职凭证。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 *
 * 一转 / 二转的叠加增幅在售后服务里实现：作为拐卡被长按一转 / 二转形态时，
 * 弹层里多一节「叠加增幅」，可选第二张五向增幅卡（龙须面 / 同阶段五谷丰登 / 五行蛇 /
 * 弗雷神使不转、三转、四转），计算口径是「两张卡的倍率相加后再减 1」
 * （见 [grainHarvestStackSlot]）：一转配一转、二转配二转，不转与终转弗雷神使不参与。
 */
internal object GrainHarvestCard : DefenseCard {

    override val id: String = "x11122310"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "五谷丰登",
            image = "x11122310",
            stage = CardStage.Base,
            ability = "营养丰富的搭配，可为周围5方向卡片增加攻击力",
        ),
        CardForm(
            name = "五谷营养餐",
            image = "x1112231e",
            stage = CardStage.First,
            ability = "伤害可叠加1次",
        ),
        CardForm(
            name = "杂粮大丰收",
            image = "x1112231f",
            stage = CardStage.Second,
            ability = "攻击力再次提升",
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
                        1.03, 1.04, 1.05, 1.06, 1.08, 1.1, 1.12, 1.14,
                        1.16, 1.18, 1.2, 1.25, 1.4, 1.6, 1.8, 2.0,
                        2.2,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.23, 1.24, 1.25, 1.26, 1.28, 1.3, 1.32, 1.34,
                        1.36, 1.38, 1.4, 1.45, 1.6, 1.8, 2.0, 2.2,
                        2.4,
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
            40.0, 37.0, 34.0, 31.0, 28.0, 25.0, 22.0, 19.0,
            15.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265110", "x12265120", "x12265130", "x12265140"),
    )

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "增幅范围", content = "3×3"),
        CardTrait(title = "一转", content = "可与自身或其他五向增幅卡叠加一次倍率**（两个倍率相加后再减1）**"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：这张卡是「弗雷神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(FreyrEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
