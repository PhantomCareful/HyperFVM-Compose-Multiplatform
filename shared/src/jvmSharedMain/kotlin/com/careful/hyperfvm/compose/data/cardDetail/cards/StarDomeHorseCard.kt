package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.SkillSeries
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 星穹马：生肖卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：星穹马（复活 1 个范围内最后啃咬死亡的美食，复制类卡片不能复活）→ 璀璨星穹马（一转，为周围卡片增加一次减伤 BUFF）→
 * 浩瀚星穹马（二转，复活数量 +2）。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。技能表按「减伤时间 / 减伤次数」拆成两列（[SkillSeries]），
 * Lv0~Lv8 共 9 级。没有转职凭证；分解兑换用生肖卡模板，货币是「生肖宝珠」，本体与凭证的兑换列有数值，
 * 技能书是 x12273210..x12273240。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，
 * 「附加说明」保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：本卡是合成金卡奥西里斯神使的材料之一，与金卡通过「相关卡片」互跳；写成 getter，
 * 金卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object StarDomeHorseCard : DefenseCard {

    override val id: String = "x11390610"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "星穹马",
            image = "x11390610",
            stage = CardStage.Base,
            ability = "复活1个范围内，最后啃咬死亡的美食，复制类卡片不能复活",
        ),
        CardForm(
            name = "璀璨星穹马",
            image = "x1139061e",
            stage = CardStage.First,
            ability = "为周围卡片增加一次减伤buff",
        ),
        CardForm(
            name = "浩瀚星穹马",
            image = "x1139061f",
            stage = CardStage.Second,
            ability = "复活数量+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
        energy = "350",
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
                        60.0, 58.0, 56.0, 54.0, 52.0, 50.0, 48.0, 46.0,
                        44.0, 42.0, 40.0, 38.0, 36.0, 34.0, 32.0, 30.0,
                        28.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：把「减伤时间」「减伤次数」分两行，技能表按两列排开，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "减伤时间、减伤次数",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12273210", "x12273220", "x12273230", "x12273240"),
        series = listOf(
            SkillSeries(
                label = "减伤时间",
                values = skillValues(
                    15.0, 15.5, 16.0, 16.5, 17.0, 17.5, 18.0, 18.5,
                    20.0,
                ),
            ),
            SkillSeries(
                label = "减伤次数",
                values = skillValues(
                    1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0, 1.0,
                    2.0,
                ),
            ),
        ),
    )

    // 分解兑换：货币是「生肖宝珠」；技能书 x12273210..x12273240，本体与凭证的兑换列有数值。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11390610", decompose = 12, exchange = 159),
            DecomposeEntry(image = "x1139061e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1139061f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12273210", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x12273220", decompose = 10, exchange = 0),
            DecomposeEntry(image = "x12273230", decompose = 18, exchange = 0),
            DecomposeEntry(image = "x12273240", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x13611297", decompose = 18, exchange = 215),
            DecomposeEntry(image = "x13612297", decompose = 18, exchange = 215),
            DecomposeEntry(image = "x13621297", decompose = 24, exchange = 288),
            DecomposeEntry(image = "x13622297", decompose = 24, exchange = 288),
            DecomposeEntry(image = "x13623297", decompose = 24, exchange = 288),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1.2秒"),
        CardTrait(title = "检索范围", content = "5×5"),
        CardTrait(title = "复活数量", content = "1/1/3"),
        CardTrait(title = "免伤buff", content = "范围内卡片 [减伤时间] 秒内抵挡 [减伤次数] 次大部分攻击（含致命伤）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 这个减伤其实是免伤
    """.trimIndent()

    // 相关卡片：本卡是合成金卡奥西里斯神使的材料之一；写成 getter，金卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(OsirisEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
