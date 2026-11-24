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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 洛基神使：金卡，CSV `card_data_3.csv` 的「洛基神使」一行。
 *
 * 形态：洛基神使 → 洛基圣神 → 火神·洛基 → 至尊火神。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），`star_M` / `star_U` 没有数据的列在页面上自动隐藏。
 * 品阶数据只有融合卡的 `star_fusion` 才有，这张卡没有。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；物品名从 `card_desc.xml` 反查。
 * 图鉴加成只作为「参与计算」弹层里的开关项，不在页面上铺开。
 */
internal object LokiEnvoyCard : DefenseCard {

    override val id: String = "x1119015a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "洛基神使",
            image = "x1119015a",
            stage = CardStage.Base,
            ability = "穿过后变成高温火子弹，并且伤害能力得到飞升（冰弹无效）",
        ),
        CardForm(
            name = "洛基圣神",
            image = "x1119015b",
            stage = CardStage.Third,
            ability = "伤害再度大幅提升，威力增加15%",
        ),
        CardForm(
            name = "火神·洛基",
            image = "x1119015c",
            stage = CardStage.Fourth,
            ability = "被火子弹击中后，附加火焰群伤效果（单格群伤）",
        ),
        CardForm(
            name = "至尊火神",
            image = "x1119015d",
            stage = CardStage.Final,
            ability = "前方三格群伤（伤害为30%）",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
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
                        2.6, 2.7, 2.8, 2.9, 3.0, 3.1, 3.2, 3.3,
                        3.4, 3.6, 3.8, 4.0, 4.2, 4.4, 4.6, 4.8,
                        5.0, 5.5, 6.0,
                    ),
                ),
                StatRow(
                    label = "三转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        2.99, 3.105, 3.22, 3.335, 3.45, 3.565, 3.68, 3.795,
                        3.91, 4.14, 4.37, 4.6, 4.83, 5.06, 5.29, 5.52,
                        5.75, 6.33, 6.9,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        50.0, 70.0, 90.0, 110.0, 130.0, 150.0, 170.0, 200.0,
                        230.0, 260.0, 290.0, 320.0, 350.0, 380.0, 410.0, 450.0,
                        490.0, 530.0, 570.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose? = CardDecompose(
        currency = "神谕之石",
        entries = listOf(
            DecomposeEntry(
                image = "x1119015a",
                name = "洛基神使",
                decompose = 10,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1119015b",
                name = "洛基圣神",
                decompose = 40,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1119015c",
                name = "火神·洛基",
                decompose = 55,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x1119015d",
                name = "至尊火神",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "火神-初级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "火神-高级技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "火神-终极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "card_data_x",
                name = "火神-究极技能书",
                decompose = 0,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13631086",
                name = "火神(三转凭证A)",
                decompose = 10,
                exchange = 30,
            ),
            DecomposeEntry(
                image = "x13632086",
                name = "火神(三转凭证B)",
                decompose = 10,
                exchange = 30,
            ),
            DecomposeEntry(
                image = "x13633086",
                name = "火神(三转凭证C)",
                decompose = 10,
                exchange = 30,
            ),
            DecomposeEntry(
                image = "x13641086",
                name = "火神(四转凭证A)",
                decompose = 15,
                exchange = 45,
            ),
            DecomposeEntry(
                image = "x13642086",
                name = "火神(四转凭证B)",
                decompose = 15,
                exchange = 45,
            ),
            DecomposeEntry(
                image = "x13643086",
                name = "火神(四转凭证C)",
                decompose = 15,
                exchange = 45,
            ),
            DecomposeEntry(
                image = "x13651086",
                name = "火神(终转凭证A)",
                decompose = 32,
                exchange = 0,
            ),
            DecomposeEntry(
                image = "x13652086",
                name = "火神(终转凭证B)",
                decompose = 0,
                exchange = 125,
            ),
            DecomposeEntry(
                image = "x13653086",
                name = "火神(终转凭证C)",
                decompose = 0,
                exchange = 125,
            ),
            DecomposeEntry(
                image = "x12100400",
                name = "火神洛基进化凭证",
                decompose = 10,
                exchange = 30,
            ),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，页面上不铺开。
    override val collections: List<String> = listOf(
        "增幅倍率提升0.1，金卡收集点≥108可激活",
    )

    // 真爱结晶：火神结晶给增幅倍率加固定值（0.05~2.5，洛基神使数值表）。
    override val crystal: CardCrystal = CardCrystal(
        name = "火神结晶",
        image = "x14900104",
        kind = CrystalKind.Amplify,
        values = CrystalValues.Loki,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 同行多个增幅时取最大为生效数值；附上火的子弹穿过倍率更高的火盆类卡时，移除之前的过火情况并附上新的
        - 穿透类卡片不享受四转火神的单格群伤以及终转火神的十字溅射效果
        - 四转子弹对命中格陆、空鼠军造成100%伤害溅射
        - 终转子弹额外对3×3十字范围(不含命中格)陆、空鼠军造成30%伤害溅射，多路可叠加
        - 当增幅倍率＞5倍时(注意是大于)，造成0秒减速效果，可用于破火护盾BUFF
        """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
