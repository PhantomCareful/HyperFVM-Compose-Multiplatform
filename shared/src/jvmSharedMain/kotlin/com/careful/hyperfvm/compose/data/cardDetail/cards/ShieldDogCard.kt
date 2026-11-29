package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 盾盾汪：生肖卡，竞技类，CSV `card_data_1.csv` 的「盾盾汪」一行。
 *
 * 形态：盾盾汪 → 钢化盾盾汪（耗能减少 25）；CSV 的二转写着「暂未开放」，所以只有两个形态。
 * 星级表三列体力：「己方体力」分不转与一转两档，「敌方体力」一档，
 * 拆成两个 StatBlock，让表头能按「己方体力 / 敌方体力」再分小标题。
 * CSV 的 16 星一格是 350/350/1400（比 15 星的 1450/1200/1300 还低），明显是被截断的脏数据，
 * 这一格留空，等数据源修好再补。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；技能书与二转凭证都是占位图，
 * `get_*` 只有本体与一转凭证有数。
 * 没有食神谱，也没有图鉴，也没有真爱结晶。
 *
 * 售后服务：把卡片放在对方区域、从地下钻出来阻挡子弹（不可与牛角面包共用），自己不发子弹，
 * 既不挂拐卡槽位，也不做攻击力计算。
 */
internal object ShieldDogCard : DefenseCard {

    override val id: String = "x11150044"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "盾盾汪",
            image = "x11150044",
            stage = CardStage.Base,
            ability = "从敌方区域钻出来，阻挡对手的子弹，掩护老鼠。不可与牛角面包共用",
        ),
        CardForm(
            name = "钢化盾盾汪",
            image = "x1115004e",
            stage = CardStage.First,
            ability = "耗能减少25",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "14",
        category = "竞技类",
        energy = "120/95",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 大标题只写「己方体力」「敌方体力」，不转与一转写进行小标题。
    // 16 星一格是 CSV 的脏数据（350/350/1400），留空。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "己方体力(不转、一转)",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "不转体力",
                    kind = StatKind.Health,
                    values = stars(
                        350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 650.0, 700.0,
                        750.0, 850.0, 950.0, 1050.0, 1150.0, 1250.0, 1350.0, 1450.0,
                        null,
                    ),
                ),
                StatRow(
                    label = "一转体力",
                    kind = StatKind.Health,
                    values = stars(
                        300.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 650.0,
                        700.0, 750.0, 800.0, 850.0, 900.0, 1000.0, 1100.0, 1200.0,
                        null,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "敌方体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "敌方体力",
                    kind = StatKind.Health,
                    values = stars(
                        300.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0, 650.0,
                        700.0, 750.0, 800.0, 900.0, 1000.0, 1100.0, 1200.0, 1300.0,
                        null,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    // 二转没开放，这里只有两个形态行，后面接四个技能书占位与一转 / 二转凭证。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11150044", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x1115004e", decompose = 16, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611107", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13612107", decompose = 6, exchange = 18),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - **己方卡片**指放置遁地的面包卡片，**敌方老鼠**指钻出地面的面包卡片，二者体力相互独立，但有一方死亡则双方均死亡
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
