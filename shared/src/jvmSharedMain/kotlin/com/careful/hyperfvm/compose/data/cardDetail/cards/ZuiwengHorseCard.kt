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
 * 醉翁马：生肖卡（炸弹II类/触发型/B.常规型）。
 *
 * 形态：醉翁马 → 醇香醉翁马（醉酒效果提升）→ 御品醉翁马（伤害和醉酒范围扩大）。
 * 星级曲线（0~16 星）分四条「易伤倍率」：不转 / 一转 / BOSS·不转 / BOSS·一转，行标签自带
 * 换行（「易伤倍率\n不转」），详情页按换行拆成上下两行表头；M / U 没有数据。技能 Lv0~Lv8
 * 共 9 级，标题与副标题都写「持续时间」。没有转职凭证。分解兑换的货币是「生肖宝珠」
 * （本体 3 形态 + 4 本技能书 + 一转 / 二转凭证 5 张，数值全 0，照录）。没有食神谱、图鉴与
 * 真爱结晶；转职变化与附加说明全部拆进 [traits]，[notes] 留空。
 *
 * 售后服务：星级表是易伤倍率、没有攻击力曲线，不做攻击力计算、不挂拐卡槽位。
 */
internal object ZuiwengHorseCard : DefenseCard {

    override val id: String = "x11122970"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "醉翁马",
            image = "x11122970",
            stage = CardStage.Base,
            ability = "炸伤啃咬酒坛的老鼠，伤害附加醉酒效果",
        ),
        CardForm(
            name = "醇香醉翁马",
            image = "x1112297e",
            stage = CardStage.First,
            ability = "醉酒效果提升",
        ),
        CardForm(
            name = "御品醉翁马",
            image = "x1112297f",
            stage = CardStage.Second,
            ability = "伤害和醉酒范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "55",
        category = "炸弹II类/触发型/B.常规型",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，四条「易伤倍率」曲线（不转 / 一转 / BOSS·不转 / BOSS·一转），
    // 行标签自带换行，表头按换行拆成「易伤倍率」+ 形态两行；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "易伤倍率",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "易伤倍率\n不转",
                    kind = StatKind.Other,
                    values = stars(
                        1.13, 1.14, 1.15, 1.16, 1.17, 1.18, 1.19, 1.2,
                        1.22, 1.24, 1.26, 1.28, 1.3, 1.32, 1.34, 1.36,
                        1.4,
                    ),
                ),
                StatRow(
                    label = "易伤倍率\n一转",
                    kind = StatKind.Other,
                    values = stars(
                        1.356, 1.368, 1.38, 1.392, 1.404, 1.416, 1.428, 1.44,
                        1.464, 1.488, 1.512, 1.536, 1.56, 1.584, 1.608, 1.632,
                        1.68,
                    ),
                ),
                StatRow(
                    label = "易伤倍率\nBOSS·不转",
                    kind = StatKind.Other,
                    values = stars(
                        1.015, 1.02, 1.025, 1.03, 1.04, 1.05, 1.06, 1.07,
                        1.08, 1.09, 1.1, 1.11, 1.12, 1.13, 1.14, 1.15,
                        1.2,
                    ),
                ),
                StatRow(
                    label = "易伤倍率\nBOSS·一转",
                    kind = StatKind.Other,
                    values = stars(
                        1.117, 1.122, 1.128, 1.133, 1.144, 1.155, 1.166, 1.177,
                        1.188, 1.199, 1.21, 1.221, 1.232, 1.243, 1.254, 1.265,
                        1.32,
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
            20.0, 21.0, 22.0, 23.0, 24.0, 25.0, 26.0, 28.0,
            31.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0a10", "x122a0a20", "x122a0a30", "x122a0a40"),
    )

    // 分解兑换：货币是「生肖宝珠」；分解与兑换数值全 0，照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122970", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112297e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112297f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0a10", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0a20", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0a30", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0a40", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611340", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612340", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621340", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622340", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623340", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化与附加说明全部拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "3×3/3×3/5×5（触碰即爆炸）"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 爆炸后对范围内鼠军造成4次400灰烬伤害，间隔1秒，并在 [持续时间] 秒内受到 [易伤倍率] 倍伤害**（BOSS为BOSS易伤倍率）**
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 星级表是易伤倍率、没有攻击力曲线：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
