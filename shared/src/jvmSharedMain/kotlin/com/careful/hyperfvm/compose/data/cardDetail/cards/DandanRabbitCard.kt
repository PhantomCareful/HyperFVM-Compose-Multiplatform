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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.texts
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 蛋蛋兔：生肖卡（炸弹II类/触发型/B.常规型）。
 *
 * 形态：蛋蛋兔 → 智能蛋蛋兔（储存伤害上限提高）→ 外星蛋蛋兔（释放伤害扩大到 3 行）。
 * 星级曲线（0~16 星），只有一条「存伤比例」百分比曲线（1% → 45%，按文本原样展示）；
 * M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」。没有转职凭证。
 * 分解兑换的货币是「生肖宝珠」（本体 3 形态 + 4 本技能书 + 一转 / 二转凭证 5 张；技能书是
 * 蛋蛋兔自己的 `x12261810..40`，兑换列全 0，照录）。没有食神谱与图鉴；转职变化拆进
 * [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。真爱结晶「蛋蛋兔结晶」照录
 * （攻击型），但没有攻击力星级表、结晶落不到表格计算上，参考巧克力大炮结晶的不可用样式
 * 固定禁用（`enabled = false`）：开关标题与摘要换成不参与计算的提示，滑杆收起，也不参与
 * 任何计算。
 */
internal object DandanRabbitCard : DefenseCard {

    override val id: String = "x11120870"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "蛋蛋兔",
            image = "x11120870",
            stage = CardStage.Base,
            ability = "储藏卡片存活期间，周围3×3范围内直线子弹的伤害，卡片消失后在本行爆炸释放",
        ),
        CardForm(
            name = "智能蛋蛋兔",
            image = "x1112087e",
            stage = CardStage.First,
            ability = "储存伤害上限提高",
        ),
        CardForm(
            name = "外星蛋蛋兔",
            image = "x1112087f",
            stage = CardStage.Second,
            ability = "释放伤害扩大到3行",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "350",
        cooldown = "技能可提升",
        category = "炸弹II类/触发型/B.常规型",
        energy = "325",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，「存伤比例」百分比按文本原样展示；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "存伤比例",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "存伤比例",
                    kind = StatKind.Other,
                    values = texts(
                        "1%", "2%", "3%", "4%", "5%", "6%", "7%", "8%",
                        "9%", "10%", "15%", "20%", "25%", "30%", "35%", "40%",
                        "45%",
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
            90.0, 87.0, 84.0, 81.0, 76.0, 71.0, 66.0, 61.0,
            50.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261810", "x12261820", "x12261830", "x12261840"),
    )

    // 分解兑换：货币是「生肖宝珠」；技能书是蛋蛋兔自己的四本，兑换列全 0，照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120870", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112087e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112087f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12261810", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261820", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261830", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261840", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611207", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612207", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621207", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622207", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623207", decompose = 8, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释，附加说明保存在 [notes]。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "存伤上限", content = "3000/6000/6000"),
        CardTrait(title = "作用行数", content = "1/1/3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶「蛋蛋兔结晶」（攻击型）。这张卡没有攻击力星级表，结晶落不到表格计算上，
    // 参考巧克力大炮结晶的不可用样式固定禁用：开关标题与摘要换成不参与计算的提示、滑杆收起，
    // 也不参与任何计算。
    override val crystal: CardCrystal = CardCrystal(
        name = "蛋蛋兔结晶",
        image = "x14900091",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
        enabled = false,
        switchTitle = "此结晶没有必要参与计算",
        switchSummary = "存伤数值不固定",
    )

    override val notes: String = """
        ## 附加说明
        - 储存到上限的20%的70%头顶上的蛋会成长一次
        - 可铲掉触发
        - 从屏幕左边召唤穿透型子弹攻击整行陆军
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
