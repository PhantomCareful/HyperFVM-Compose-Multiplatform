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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 萤火蛇：生肖卡（强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠））。
 *
 * 形态：萤火蛇（产火并照亮全场，对周围3×3格老鼠产生伤害，同时防萤火虫自爆）→
 * 星辉萤火蛇（产能翻倍）→ 月芒萤火蛇（伤害叠加）。星级曲线（0~16 星）有「冷却时间」
 * （[StatKind.Cooldown]）与「火苗单值」（[StatKind.FireValue]）两条曲线，拆成两个 Block
 * 各占一列；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「攻击力」
 * （300→900，技能书 x12266110..x12266140；card_data_4.csv 没有 skill_image_id 列，
 * 技能书图取自分解表的 x12266110..x12266140）。没有转职凭证（生肖卡）；分解兑换的货币是
 * 「生肖宝珠」（12 行：本体 5/15/39、技能书 0、一转凭证分解 5、二转凭证分解 8，
 * 兑换列全 0 照录）。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，
 * 附加说明保存在 [notes]。
 *
 * 售后服务：火苗单值星级表只作展示，不参与增幅计算；固定每 15 秒产 1/2/2 朵火，
 * 不能被产能增幅卡（炎焱兔 / 防萤草灯笼二转）增幅，不挂产能增幅槽；技能提升的「攻击力」只展示原始数值、
 * 不做任何增幅计算（也不挂战旗马全能槽）；星级表没有攻击力曲线、不做攻击力计算、
 * 不挂任何拐卡槽位。
 */
internal object FireflySnakeCard : DefenseCard {

    override val id: String = "x11122420"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "萤火蛇",
            image = "x11122420",
            stage = CardStage.Base,
            ability = "产火并照亮全场，对周围3×3格老鼠产生伤害，同时防萤火虫自爆",
        ),
        CardForm(
            name = "星辉萤火蛇",
            image = "x1112242e",
            stage = CardStage.First,
            ability = "产能翻倍",
        ),
        CardForm(
            name = "月芒萤火蛇",
            image = "x1112242f",
            stage = CardStage.Second,
            ability = "伤害叠加",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "200",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠）",
        energy = "75",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，「冷却时间」与「火苗单值」各一条曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        30.0, 29.0, 28.0, 27.0, 26.0, 25.0, 23.0, 22.0,
                        21.0, 20.0, 19.0, 18.0, 17.0, 15.0, 13.0, 10.0,
                        7.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "火苗单值",
            kind = StatKind.FireValue,
            rows = listOf(
                StatRow(
                    label = "火苗单值",
                    kind = StatKind.FireValue,
                    values = stars(
                        20.0, 21.0, 22.0, 23.0, 24.0, 25.0, 27.0, 29.0,
                        31.0, 33.0, 35.0, 37.0, 42.0, 47.0, 57.0, 67.0,
                        80.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；攻击力只展示原始数值，不安排任何增幅计算（含战旗马）。
    override val skill: CardSkill = CardSkill(
        title = "攻击力",
        detail = "攻击力",
        values = skillValues(
            300.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 700.0,
            900.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266110", "x12266120", "x12266130", "x12266140"),
    )

    // 分解兑换：货币是「生肖宝珠」；兑换列（get_*）全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122420", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112242e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112242f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12266110", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266120", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266130", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12266140", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611257", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612257", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621257", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622257", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623257", decompose = 8, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火数量", content = "每15秒产1/2/2朵"),
        CardTrait(title = "二转", content = "伤害可以叠加"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 对3×3内老鼠造成1次伤害（二转后，伤害可以叠加）
        - 无法攻击地鼠&非主流&幽灵类
        - 该类卡放置和消失都会重置迷雾，例如你用风扇吹走迷雾后再铲掉灯，迷雾会再次显现
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 固定每 15 秒产 1/2/2 朵火，不能被产能增幅卡增幅，不挂产能增幅槽；也没有攻击力星级表：
    // 不挂任何拐卡槽位（含战旗马全能槽），也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
