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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 奥西里斯神使：金卡（强力辅助类/冷却&复制&变星/B.复制类）。
 *
 * 形态：奥西里斯神使 → 奥西里斯圣神（三转，复活上限 +2）→ 重生神·奥西里斯（四转，额外增加无敌 BUFF）→
 * 至尊重生神（终转，复活和 BUFF 范围扩大到 5×7、复活上限 +3）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。技能表按「减伤时间 /
 * 减伤次数 / 无敌时间」拆成三列（[SkillSeries]），Lv0~Lv8 共 9 级。没有转职凭证、食神谱、
 * 图鉴与真爱结晶；转职变化拆进 [traits]，「附加说明」保存在 [notes]。
 *
 * 分解兑换用金卡模板：货币是「神谕之石」，本体 4 形态 + 4 本技能书（x12298210..x12298240）+
 * 三 / 四 / 终转凭证各 3 张 + 进化凭证（x12101f00），18 行全 0，照录。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：两张原材料是星穹马与黯然销魂饭的二转形态（浩瀚星穹马 / 天妇罗盖饭），写成 getter，
 * 金卡与材料卡互相引用，避免 object 初始化时互相触发。
 */
internal object OsirisEnvoyCard : DefenseCard {

    override val id: String = "x1139067a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "奥西里斯神使",
            image = "x1139067a",
            stage = CardStage.Base,
            ability = "复活种卡范围内最后4张死亡的卡片,并释放1次减伤BUFF",
        ),
        CardForm(
            name = "奥西里斯圣神",
            image = "x1139067b",
            stage = CardStage.Third,
            ability = "复活上限+2",
        ),
        CardForm(
            name = "重生神·奥西里斯",
            image = "x1139067c",
            stage = CardStage.Fourth,
            ability = "额外增加无敌BUFF",
        ),
        CardForm(
            name = "至尊重生神",
            image = "x1139067d",
            stage = CardStage.Final,
            ability = "复活和BUFF范围扩大到5×7，复活上限+3",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/B.复制类",
        energy = "400",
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

    // 技能：把「减伤时间」「减伤次数」「无敌时间」分三行，技能表按三列排开，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "减伤时间、减伤次数、无敌时间",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12298210", "x12298220", "x12298230", "x12298240"),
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
            SkillSeries(
                label = "无敌时间",
                values = skillValues(
                    2.5, 2.55, 2.6, 2.65, 2.7, 2.75, 2.8, 3.0,
                    3.5,
                ),
            ),
        ),
    )

    // 分解兑换：货币是「神谕之石」（18 行全 0，照录）。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1139067a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139067b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139067c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139067d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12298210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12298220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12298230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12298240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13613328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13631328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13632328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13633328", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12101f00", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（金卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "（3.2+1.1）秒（减伤+复活卡片）"),
        CardTrait(title = "检索范围", content = "5×5/5×5/5×5/5×7"),
        CardTrait(title = "复活数量", content = "4/6/6/9"),
        CardTrait(title = "无敌BUFF", content = "范围内卡片 [减伤时间] 秒内抵挡 [减伤次数] 次大部分攻击（含致命伤）"),
        CardTrait(title = "四转", content = "[减伤时间] 的前 [无敌时间] 秒内持续抵挡全部攻击（含致命伤）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：两张原材料卡（二转形态）；写成 getter，金卡与材料卡互相引用，
    // 初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(StarDomeHorseCard, SorrowfulRiceCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
