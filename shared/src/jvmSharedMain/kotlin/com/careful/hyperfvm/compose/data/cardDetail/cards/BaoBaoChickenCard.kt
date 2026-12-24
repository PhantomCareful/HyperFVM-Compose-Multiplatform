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
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 爆爆鸡：生肖卡（强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物））。
 *
 * 形态：爆爆鸡（清除范围内的路障、梯子和鼠洞，无伤害）→ 疯狂爆爆鸡（一转，耗能减少50）→
 * 酷炫爆爆鸡（二转，清除范围扩大到5×5）。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有转职凭证；分解兑换用生肖卡模板，
 * 货币是「生肖宝珠」（本体 1/3/9、一转凭证分解 1、二转凭证分解 2，4 本技能书是占位图
 * `card_data_x`，兑换列全 0 照录）。没有食神谱与图鉴；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。真爱结晶「爆爆鸡结晶」照录
 * （攻击型），但卡片无伤害、没有攻击力星级表，结晶落不到计算上，参考蛋蛋兔结晶的不可用样式
 * 固定禁用（`enabled = false`）：开关标题与摘要换成不参与计算的提示，滑杆收起，也不参与任何计算。
 */
internal object BaoBaoChickenCard : DefenseCard {

    override val id: String = "x11120334"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "爆爆鸡",
            image = "x11120334",
            stage = CardStage.Base,
            ability = "清除范围内的路障、梯子和鼠洞，无伤害",
        ),
        CardForm(
            name = "疯狂爆爆鸡",
            image = "x1112033e",
            stage = CardStage.First,
            ability = "耗能减少50",
        ),
        CardForm(
            name = "酷炫爆爆鸡",
            image = "x1112033f",
            stage = CardStage.Second,
            ability = "清除范围扩大到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物）",
        energy = "275/225/225",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「冷却时间」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        40.0, 39.0, 38.0, 37.0, 36.0, 35.0, 34.0, 33.0,
                        32.0, 30.0, 28.0, 26.0, 24.0, 22.0, 20.0, 17.0,
                        14.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`，兑换列全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120334", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x1112033e", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x1112033f", decompose = 9, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611080", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x13612080", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x13621080", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13622080", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13623080", decompose = 2, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "4×3/4×3/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶「爆爆鸡结晶」（攻击型）。但是压根没有攻击力。。。
    override val crystal: CardCrystal = CardCrystal(
        name = "爆爆鸡结晶",
        image = "x14900028",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
        enabled = false,
        switchTitle = "此结晶没有必要参与计算",
        switchSummary = "如你所见，这张卡哪来的攻击力",
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
