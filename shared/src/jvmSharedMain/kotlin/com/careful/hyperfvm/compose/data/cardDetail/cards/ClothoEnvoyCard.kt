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
 * 克洛托神使：金卡（强力辅助类/冷却&复制&变星/C.星级变换）。
 *
 * 形态：克洛托神使（随机为 3×3 范围内卡片升星或者降星，一段时间后复原）→ 克洛托圣神
 * （三转，升星效果加强、只升不降）→ 命运女神·克洛托（四转，范围扩大至 5×5、为部分金卡
 * 突破能力极限至 Max 星）→ 至尊命运女神（终转，范围扩大至 5×7、再次突破能力极限至 Ultra 星）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级，标题与副标题都写「持续时间」。没有转职凭证、金卡援护、食神谱、图鉴
 * 与真爱结晶；转职变化拆进 [traits]，「变星机制说明」（不转 / 三转 / 四转 / 终转按 `### X转`
 * 分节）与「附加说明」保存在 [notes]。
 *
 * 分解兑换用金卡模板：货币是「神谕之石」，本体 4 形态 + 4 本技能书（x12266410..x12266440）+
 * 三 / 四 / 终转凭证各 3 张 + 进化凭证（x12101600）；本体与技能书分解 / 兑换全 0、三转凭证
 * 分解 16 兑换 0、四转凭证分解 0 兑换 98、终转凭证与进化凭证全 0，均照录。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 *
 * 相关卡片：两张原材料是蛇蛇酒与 13 周年时光机的二转形态（琼浆蛇蛇酒 / 未来时光机），写成 getter，
 * 金卡与材料卡互相引用，避免 object 初始化时互相触发。
 */
internal object ClothoEnvoyCard : DefenseCard {

    override val id: String = "x1132206a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "克洛托神使",
            image = "x1132206a",
            stage = CardStage.Base,
            ability = "随机为3×3范围卡片升星或者降星,一段时间后复原",
        ),
        CardForm(
            name = "克洛托圣神",
            image = "x1132206b",
            stage = CardStage.Third,
            ability = "升星效果加强，只升不降",
        ),
        CardForm(
            name = "命运女神·克洛托",
            image = "x1132206c",
            stage = CardStage.Fourth,
            ability = "范围扩大至5×5，为部分金卡突破能力极限至Max星",
        ),
        CardForm(
            name = "至尊命运女神",
            image = "x1132206d",
            stage = CardStage.Final,
            ability = "范围扩大至5×7，再次突破能力极限至Ultra星",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/C.星级变换",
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
            60.0, 65.0, 70.0, 75.0, 80.0, 85.0, 95.0, 105.0,
            120.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266410", "x12266420", "x12266430", "x12266440"),
    )

    // 分解兑换：货币是「神谕之石」；兑换列（get_*）照录。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1132206a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1132206b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1132206c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1132206d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266410", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266420", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266430", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266440", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611261", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13612261", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13613261", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x13621261", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13622261", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13623261", decompose = 0, exchange = 98),
            DecomposeEntry(image = "x13631261", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13632261", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13633261", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12101600", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（金卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1秒"),
        CardTrait(title = "作用范围", content = "3×3/3×3/5×5/5×7"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 变星机制说明的「不转 / 三转 / 四转 / 终转」按 `### X转` 三级标题分节，表格保留原文。
    override val notes: String = """
        ## 变星机制说明
        ### 不转
        |-2|-1|+1|+2|+3|+4|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |8%|20%|50%|15%|5%|2%|

        ### 三转
        |-2|-1|+1|+2|+3|+4|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |/|/|60%|29%|8%|3%|

        ### 四转
        |-2|-1|+1|+2|+3|+4|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |/|/|42%|40%|12%|6%|

        ### 终转
        |-2|-1|+1|+2|+3|+4|
        |:----:|:----:|:----:|:----:|:----:|:----:|
        |/|/|29%|45%|20%|6%|

        ## 附加说明
        - 该类卡为范围内卡升降星，不转和三转最高16星，最低0星
        - 四转命运女神最高 **Max** 星，终转最高 **Ultra** 星
        - 未作用于任何卡则清空自身CD
        - **持续时间** 过后复原
    """.trimIndent()

    // 相关卡片：两张原材料卡（二转形态）；写成 getter，金卡与材料卡互相引用，
    // 初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(SnakeWineCard, Anniversary13TimeMachineCard)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
