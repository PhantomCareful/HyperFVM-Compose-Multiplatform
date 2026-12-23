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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 蛇蛇酒：生肖卡（强力辅助类/冷却&复制&变星/C.星级变换）。
 *
 * 形态：蛇蛇酒（为 3×3 范围内卡片随机升星或者降星，持续一段时间后恢复）→ 仙露蛇蛇酒
 * （一转，升星上限提高）→ 琼浆蛇蛇酒（二转，星级只升不降）。星级曲线（0~16 星），只有一条
 * 「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题
 * 都写「持续时间」。没有转职凭证；分解兑换的货币是「生肖宝珠」（本体 3 形态 + 4 本技能书
 * x12266310..x12266340 + 一转 / 二转凭证 5 张，数值照录）。没有食神谱、图鉴与真爱结晶；
 * 转职变化拆进 [traits]，「变星机制说明」（不转 / 一转 / 二转按 `### X转` 分节）与「附加说明」
 * 保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：本卡是合成金卡克洛托神使的材料之一，与金卡通过「相关卡片」互跳；写成 getter，
 * 金卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object SnakeWineCard : DefenseCard {

    override val id: String = "x11322050"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "蛇蛇酒",
            image = "x11322050",
            stage = CardStage.Base,
            ability = "为3×3范围内卡片随机升星或者降星，持续一段时间后恢复",
        ),
        CardForm(
            name = "仙露蛇蛇酒",
            image = "x1132205e",
            stage = CardStage.First,
            ability = "升星上限提高",
        ),
        CardForm(
            name = "琼浆蛇蛇酒",
            image = "x1132205f",
            stage = CardStage.Second,
            ability = "星级只升不降",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/C.星级变换",
        energy = "380",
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
                        60.0, 59.0, 58.0, 57.0, 55.0, 53.0, 51.0, 48.0,
                        45.0, 42.0, 39.0, 36.0, 33.0, 30.0, 27.0, 24.0,
                        21.0,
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
            45.0, 48.0, 51.0, 54.0, 57.0, 60.0, 65.0, 70.0,
            80.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266310", "x12266320", "x12266330", "x12266340"),
    )

    // 分解兑换：货币是「生肖宝珠」；兑换列（get_*）全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11322050", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1132205e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1132205f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12266310", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266320", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266330", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266340", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611259", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612259", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621259", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622259", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623259", decompose = 8, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1.1秒"),
        CardTrait(title = "作用范围", content = "3×3"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 变星机制说明的「不转 / 一转 / 二转」按 `### X转` 三级标题分节，表格保留原文。
    override val notes: String = """
        ## 变星机制说明
        ### 不转
        |-2|-1|+1|+2|+3|+4|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |15%|45%|30%|10%|/|/|

        ### 一转
        |-2|-1|+1|+2|+3|+4|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |15%|40%|30%|8%|5%|2%|

        ### 二转
        |-2|-1|+1|+2|+3|+4|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |/|/|71%|20%|7%|2%|

        ## 附加说明
        - 该类卡为范围内卡片升降星，最高16星，最低0星
        - 未作用于任何卡则清空自身CD
        - **持续时间** 过后复原
    """.trimIndent()

    // 相关卡片：本卡是合成金卡克洛托神使的材料之一；写成 getter，金卡与材料卡互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ClothoEnvoyCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
