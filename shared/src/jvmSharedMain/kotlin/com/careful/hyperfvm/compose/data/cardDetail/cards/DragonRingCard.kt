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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 祥龙环：生肖卡（防御类/护罩类/A.反伤护罩）。
 *
 * 形态：祥龙环（保护被罩住的卡片，同时对啃咬的老鼠产生反伤）→ 点睛祥龙环（啃咬死亡爆炸并返还火苗）→
 * 紫鳞祥龙环（铲除即爆炸且范围扩大）。星级曲线（0~16 星）只有一条体力曲线（850 → 3000）；
 * M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」（25 → 9），
 * 技能书 x12263710..x12263740。没有转职凭证（生肖卡）；分解兑换的货币是「生肖宝珠」
 * （12 行：本体 5 / 15 / 39，技能书 0，一转凭证分解 5、二转凭证分解 8，兑换列全 0 照录）。
 * 食神谱「椰子西米露」体力提升 18%，记在 [cookeries]；没有图鉴与真爱结晶；
 * 转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：只有体力与反伤，没有攻击力星级表，不做攻击力计算，也不挂拐卡槽位。
 */
internal object DragonRingCard : DefenseCard {

    override val id: String = "x11240030"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "祥龙环",
            image = "x11240030",
            stage = CardStage.Base,
            ability = "保护被罩住的卡片，同时对啃咬的老鼠产生反伤",
        ),
        CardForm(
            name = "点睛祥龙环",
            image = "x1124003e",
            stage = CardStage.First,
            ability = "啃咬死亡爆炸并返还火苗",
        ),
        CardForm(
            name = "紫鳞祥龙环",
            image = "x1124003f",
            stage = CardStage.Second,
            ability = "铲除即爆炸且范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/护罩类/A.反伤护罩",
        energy = "165",
        subCard = "中卡😭",
    )

    // 星级：0~16 星，只有一条体力曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        850.0, 900.0, 950.0, 1000.0, 1100.0, 1200.0, 1300.0, 1400.0, 1550.0,
                        1700.0, 1850.0, 2000.0, 2200.0, 2400.0, 2600.0, 2800.0, 3000.0,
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
            25.0, 23.0, 21.0, 19.0, 17.0, 15.0, 13.0, 11.0,
            9.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12263710", "x12263720", "x12263730", "x12263740"),
    )

    // 分解兑换：货币是「生肖宝珠」；兑换列（get_*）全 0 照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11240030", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1124003e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1124003f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12263710", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263720", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263730", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12263740", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611226", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612226", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621226", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622226", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623226", decompose = 8, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(
            title = "反伤+爆炸",
            content = "先单格/单格/3×3范围100%反伤，后无/3×3/5×5范围900灰烬爆炸（0.2秒延迟）",
        ),
        CardTrait(title = "一转", content = "死亡返还165火苗**（不可铲触）**"),
        CardTrait(title = "二转", content = "反伤+爆炸可铲触"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "椰子西米露", effect = "体力提升18%", image = "card_data_cookery_3_26"),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 反伤：反弹所受到的伤害数值并扣除对应体力，可超越自身体力值
    """.trimIndent()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
