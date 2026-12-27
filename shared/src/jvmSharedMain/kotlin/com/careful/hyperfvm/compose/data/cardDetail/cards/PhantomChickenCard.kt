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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 幻幻鸡：生肖卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：幻幻鸡（变身成上一张种下的卡片，不可用于对战、不能变身圣诞包裹）→ 学者幻幻鸡（一转，耗能减少 50）→
 * 导师幻幻鸡（二转，变身造成 5×5 格爆炸）。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，没有转职凭证；分解兑换用生肖卡模板，
 * 货币是「生肖宝珠」，4 本技能书是占位图 `card_data_x`，数值保持原值。没有食神谱与图鉴；
 * 真爱结晶「幻幻鸡结晶」（0x14900029）；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。真爱结晶「幻幻鸡结晶」（攻击型），
 * 但这张卡是变身辅助、没有攻击力星级表，结晶落不到计算上，参考爆爆鸡结晶的不可用样式
 * 固定禁用（`enabled = false`）：开关标题与摘要换成不参与计算的提示，滑杆收起，也不参与任何计算。
 *
 * 相关卡片：本卡是合成金卡梵天神使的材料之一，与金卡通过「相关卡片」互跳；写成 getter，
 * 金卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object PhantomChickenCard : DefenseCard {

    override val id: String = "x113903d4"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "幻幻鸡",
            image = "x113903d4",
            stage = CardStage.Base,
            ability = "变身成上一张种下的卡片，不可用于对战，不能变身圣诞包裹",
        ),
        CardForm(
            name = "学者幻幻鸡",
            image = "x113903de",
            stage = CardStage.First,
            ability = "耗能减少50",
        ),
        CardForm(
            name = "导师幻幻鸡",
            image = "x113903df",
            stage = CardStage.Second,
            ability = "变身造成5×5格爆炸",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
        energy = "325/275/275",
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
                        55.0, 54.0, 53.0, 52.0, 50.0, 48.0, 46.0, 43.0,
                        40.0, 37.0, 34.0, 31.0, 28.0, 25.0, 22.0, 19.0,
                        16.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」；技能书是占位图 `card_data_x`。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x113903d4", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x113903de", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x113903df", decompose = 9, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611081", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x13612081", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x13621081", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13622081", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13623081", decompose = 2, exchange = 0),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "2.9秒"),
        CardTrait(title = "二转", content = "5×5范围900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶「幻幻鸡结晶」（攻击型，0x14900029）。这张卡是变身辅助、没有攻击力星级表，
    // 结晶落不到计算上，参考爆爆鸡结晶的不可用样式固定禁用：开关标题与摘要换成不参与计算的提示、
    // 滑杆收起，也不参与任何计算。
    override val crystal: CardCrystal = CardCrystal(
        name = "幻幻鸡结晶",
        image = "x14900029",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
        enabled = false,
        switchTitle = "此结晶没有必要参与计算",
        switchSummary = "变身卡本身没有攻击力",
    )

    override val notes: String = ""

    // 相关卡片：本卡是合成金卡梵天神使的材料之一；写成 getter，金卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(BrahmaEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
