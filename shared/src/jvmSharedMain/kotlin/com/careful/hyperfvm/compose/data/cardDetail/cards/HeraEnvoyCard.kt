package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 赫拉神使：金卡（防御类/护罩类/A.反伤护罩）。
 *
 * 形态：赫拉神使（保护被罩的卡片，反伤啃咬它的老鼠，消失后可产生爆炸伤害）→
 * 赫拉圣神（三转，增加25%的体力）→ 天后·赫拉（四转，给被保护的卡片增加大量体力）→
 * 至尊天后（终转，一次可保护三张卡片，爆炸威力提升）。星级曲线（0~16 星 + M / U），
 * 大标题写「体力(不转、三转)」：不转体力 950 → 2950（Max 3300、Ultra 3960），
 * 三转体力 1187 → 3687（Max 4125、Ultra 4950）。技能 Lv0~Lv8 共 9 级，标题与副标题都写
 * 「冷却时间」（20 → 12），技能书 x12242e10..x12242e40。没有转职凭证；分解兑换的货币是
 * 「神谕之石」（18 行：本体 2 / 8 / 17 / 0，技能书全 0，三转凭证分解 2、四转凭证分解 3，
 * 终转凭证兑换列 126 照录，进化凭证占位图 card_data_x）。食神谱「椰子西米露」体力提升 22%、
 * 冷却时间减少 3 秒，记在 [cookeries]；没有图鉴。
 * 转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不做攻击力计算，也不挂拐卡槽位。真爱结晶「天后结晶」
 * （攻击型，x14900045）照录，但卡片没有攻击力星级表、结晶落不到计算上，参考爆爆鸡结晶的
 * 不可用样式固定禁用（enabled = false）：开关标题与摘要换成不参与计算的提示，滑杆收起，
 * 也不参与任何计算。
 */
internal object HeraEnvoyCard : DefenseCard {

    override val id: String = "x1124002a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "赫拉神使",
            image = "x1124002a",
            stage = CardStage.Base,
            ability = "保护被罩的卡片，反伤啃咬它的老鼠，消失后可产生爆炸伤害",
        ),
        CardForm(
            name = "赫拉圣神",
            image = "x1124002b",
            stage = CardStage.Third,
            ability = "增加25%的体力",
        ),
        CardForm(
            name = "天后·赫拉",
            image = "x1124002c",
            stage = CardStage.Fourth,
            ability = "给被保护的卡片增加大量体力",
        ),
        CardForm(
            name = "至尊天后",
            image = "x1124002d",
            stage = CardStage.Final,
            ability = "一次可保护三张卡片，爆炸威力提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/护罩类/A.反伤护罩",
        energy = "125",
        subCard = "好卡😀",
    )

    // 星级：0~16 星 + M / U，大标题写「体力(不转、三转)」；不转与三转各占一条曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力(不转、三转)",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "不转体力",
                    kind = StatKind.Health,
                    values = stars(
                        950.0, 1000.0, 1050.0, 1100.0, 1150.0, 1250.0, 1350.0, 1450.0,
                        1550.0, 1700.0, 1850.0, 2000.0, 2150.0, 2350.0, 2550.0, 2750.0,
                        2950.0, 3300.0, 3960.0,
                    ),
                ),
                StatRow(
                    label = "三转体力",
                    kind = StatKind.Health,
                    values = stars(
                        1187.0, 1250.0, 1312.0, 1375.0, 1437.0, 1562.0, 1687.0, 1812.0,
                        1937.0, 2125.0, 2312.0, 2500.0, 2687.0, 2937.0, 3187.0, 3437.0,
                        3687.0, 4125.0, 4950.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            20.0, 19.0, 18.0, 17.0, 16.0, 15.0, 14.0, 13.0,
            12.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242e10", "x12242e20", "x12242e30", "x12242e40"),
    )

    // 分解兑换：货币是「神谕之石」（18 行：4 形态 + 4 技能书 + 9 凭证 + 进化凭证）。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1124002a", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1124002b", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x1124002c", decompose = 17, exchange = 0),
            DecomposeEntry(image = "x1124002d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242e10", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242e20", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242e30", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242e40", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13631089", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13632089", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13633089", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13641089", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13642089", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13643089", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13651089", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13652089", decompose = 0, exchange = 126),
            DecomposeEntry(image = "x13653089", decompose = 0, exchange = 126),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（金卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "反伤+爆炸", content = "先3×3范围100%反伤，后5×5爆炸，可铲触"),
        CardTrait(title = "灰烬爆炸伤害", content = "900/900/900/3000"),
        CardTrait(title = "四转", content = "首次受伤时，为被保护的攻击/产能/增幅卡增加1000体力，如果保护卡片A的四转赫拉损坏消失，给A再套一个四转赫拉，这个新的赫拉第一次受伤时，还能给A增加1000体力（万血面包警告，面包属于攻击类卡）"),
        CardTrait(title = "终转", content = "在**全屏范围**由近及远找寻空位填补2个天后"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "椰子西米露", effect = "体力提升22%、冷却时间减少3秒", image = "card_data_cookery_3_26"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶「天后结晶」（攻击型）。但是这张卡没有攻击力星级表，结晶没有必要参与计算。
    override val crystal: CardCrystal = CardCrystal(
        name = "天后结晶",
        image = "x14900045",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
        enabled = false,
        switchTitle = "此结晶没有必要参与计算",
        switchSummary = "如你所见，这张卡没有攻击力星级表",
    )

    override val notes: String = """
        ## 附加说明
        - 反伤：反弹所受到的伤害数值并扣除对应体力，可超越自身体力值
    """.trimIndent()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
