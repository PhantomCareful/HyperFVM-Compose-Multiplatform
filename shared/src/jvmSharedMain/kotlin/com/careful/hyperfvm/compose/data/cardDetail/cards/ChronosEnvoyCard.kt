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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 柯罗诺斯神使：金卡（强力辅助类/冷却&复制&变星/A.冷却类）。
 *
 * 形态：柯罗诺斯神使 → 柯罗诺斯圣神（三转，放卡产生爆炸）→ 时间神·柯罗诺斯（四转，范围扩大、
 * 冷却继续缩减）→ 至尊时间神（终转，范围扩大至全屏、冷却缩减 100%）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，
 * 标题与副标题都写「持续时间」。没有转职凭证、金卡援护、食神谱、图鉴与真爱结晶；
 * 转职变化拆进 [traits]，「作用卡片名单」与「附加说明」保存在 [notes]。
 *
 * 分解兑换用金卡模板：货币是「神谕之石」，本体 4 形态 + 4 本技能书（x12266510..x12266540）+
 * 三 / 四 / 终转凭证各 3 张 + 进化凭证（x12101700）；本体与技能书分解 / 兑换全 0、三转凭证
 * 分解 15 兑换 0、四转凭证分解 0 兑换 98、终转凭证 A 全 0、B / C 兑换 116，均照录。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：两张原材料是转龙壶与美味计时器的二转形态（巨星转龙壶 / 珍馐计时器），写成 getter，
 * 金卡与材料卡互相引用，避免 object 初始化时互相触发。
 */
internal object ChronosEnvoyCard : DefenseCard {

    override val id: String = "x1139090a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "柯罗诺斯神使",
            image = "x1139090a",
            stage = CardStage.Base,
            ability = "种卡之后一段时间内，持续给范围内的卡片缩短冷却时间",
        ),
        CardForm(
            name = "柯罗诺斯圣神",
            image = "x1139090b",
            stage = CardStage.Third,
            ability = "放卡产生爆炸",
        ),
        CardForm(
            name = "时间神·柯罗诺斯",
            image = "x1139090c",
            stage = CardStage.Fourth,
            ability = "范围扩大，冷却继续缩减",
        ),
        CardForm(
            name = "至尊时间神",
            image = "x1139090d",
            stage = CardStage.Final,
            ability = "范围扩大至全屏，冷却缩减100%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/A.冷却类",
        energy = "370",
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
                        60.0, 59.0, 58.0, 57.0, 55.0, 53.0, 50.0, 47.0,
                        44.0, 41.0, 38.0, 35.0, 32.0, 29.0, 26.0, 23.0,
                        20.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "持续时间",
        detail = "持续时间",
        values = skillValues(
            17.0, 17.5, 18.0, 18.5, 19.0, 19.5, 24.0, 25.0,
            31.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266510", "x12266520", "x12266530", "x12266540"),
    )

    // 分解兑换：货币是「神谕之石」；兑换列（get_*）照录。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1139090a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139090b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139090c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1139090d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266510", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266520", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266530", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266540", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611260", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13612260", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13613260", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13621260", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13622260", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13623260", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13631260", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13632260", decompose = 0, exchange = 116),
            DecomposeEntry(image = "x13633260", decompose = 0, exchange = 116),
            DecomposeEntry(image = "x12101700", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（金卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1.2/1.8/1.8/1.8秒"),
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5/全屏"),
        CardTrait(title = "冷却缩减", content = "50%/50%/60%/100%"),
        CardTrait(title = "三转", content = "5×5灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 作用卡片名单
        - 使范围内正在冷却的 **生产类、攻击类、护罩类、增幅类、炸弹类、水盘承载类** 卡片的冷却时间减少 [总冷却×缩减百分比] 秒
        - 额外冷却：一转战旗马、二转结界马、蜜糖陷阱、仙笛马、三转海洋女神、三转星轨神、皇族负离子面包

        ## 附加说明
        - 放下后1.2/1.8/1.8/1.8秒第一次冷却，之后每7秒冷却1次（0技能3次，6技能4次，8技能5次）
        - **可以被复制**
    """.trimIndent()

    // 相关卡片：两张原材料卡（二转形态）；写成 getter，金卡与原材料互相引用，
    // 初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(DragonKettleCard, GourmetTimerCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
