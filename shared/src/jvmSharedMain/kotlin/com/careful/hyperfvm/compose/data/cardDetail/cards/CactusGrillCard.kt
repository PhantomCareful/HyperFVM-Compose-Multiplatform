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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 刺梨烧烤盘：融合卡，CSV `card_data_2.csv` 的「刺梨烧烤盘」一行。
 *
 * 形态：刺梨烧烤盘 → 冰榴莲烤盘 → 缤纷杂果冰盘。
 * 融合卡没有转职凭证，凭证一栏不展示。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 没有可展示的分解兑换数据。
 */
internal object CactusGrillCard : DefenseCard {

    override val id: String = "x11700080"

    override val kind: CardKind = CardKind.Fusion

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "刺梨烧烤盘",
            image = "x11700080",
            stage = CardStage.FusionInitial,
            ability = "啃咬反伤",
        ),
        CardForm(
            name = "冰榴莲烤盘",
            image = "x1170008e",
            stage = CardStage.FusionDeep,
            ability = "每隔一段时间，在周围5*5范围内召唤寒冰之气攻击鼠军",
        ),
        CardForm(
            name = "缤纷杂果冰盘",
            image = "x1170008f",
            stage = CardStage.FusionSoul,
            ability = "子弹变为冰弹，附加碎冰特效",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "250",
        cooldown = "7",
        category = "增幅类/子弹类增幅/平射增幅",
        energy = "175",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Straight,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.5, 1.5, 1.6, 1.6, 1.7, 1.7, 1.8, 1.8,
                        1.9, 2.0, 2.2, 2.4, 2.6, 2.8, 3.0, 3.2,
                        0.0,
                    ),
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.65, 1.65, 1.76, 1.76, 1.87, 1.87, 1.98, 1.98,
                        2.09, 2.2, 2.42, 2.64, 2.86, 3.08, 3.3, 3.52,
                        0.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "初级融合后", content = "增加啃咬反伤"),
        CardTrait(title = "深度融合后", content = "每[寒气间隔]秒释放5×5寒气，间隔1秒造成[寒气威力]伤害，减速4秒，共8次"),
        CardTrait(title = "灵魂融合后", content = "子弹附加死亡碎冰效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "麻辣烫", effect = "体力提升20%", image = "card_data_cookery_1_5"),
        CardCookery(name = "冷烤火鸡", effect = "冷却时间减少1秒", image = "card_data_cookery_2_7"),
        CardCookery(name = "毛血旺", effect = "增幅倍率提升0.1", image = "card_data_cookery_3_3"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 同行多个增幅时取最大为生效数值；附上火的子弹穿过倍率更高的火盆类卡时，移除之前的过火情况并附上新的
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
