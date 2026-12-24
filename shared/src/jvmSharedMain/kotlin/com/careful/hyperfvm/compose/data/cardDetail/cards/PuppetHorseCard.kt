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
 * 傀儡马：生肖卡（强力辅助类/特殊增益/D.伤害转移）。
 *
 * 形态：傀儡马（化作傀儡，将部分伤害转移给场上血量最高的1只老鼠）→ 机关傀儡马
 * （傀儡消失产生5*5范围爆炸）→ 灵枢傀儡马（傀儡转移伤害能力翻倍）。星级表是一块标题分三行
 * 的「转移比例\n不转、转移比例\n二转」，两行只作展示（不转比例 / 二转比例，0.2 → 0.75、
 * 0.4 → 1.5），不参与攻击力计算；M / U 没有数据。技能 Lv0~Lv8 共 9 级，提升的是「持续时间」
 * （15 → 35 秒，技能书 x12276210..x12276240）。分解兑换用生肖宝珠（12 行：本体 12/48/120、
 * 技能书分解 6/10/18/32（卡图 x12276210..x12276240）、一转凭证分解 18、二转凭证分解 24，
 * 兑换列全 0 照录）。凭证一栏写「无」不代表没有转职凭证，而是这些转职凭证不能通过威望商店
 * 获取；没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：虽然卡片类型是攻击型，但星级表是转移比例而不是攻击力，不做攻击力计算，
 * 不挂拐卡槽位。
 */
internal object PuppetHorseCard : DefenseCard {

    override val id: String = "x11122630"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "傀儡马",
            image = "x11122630",
            stage = CardStage.Base,
            ability = "化作傀儡，将部分伤害转移给场上血量最高的1只老鼠",
        ),
        CardForm(
            name = "机关傀儡马",
            image = "x1112263e",
            stage = CardStage.First,
            ability = "傀儡消失产生5×5范围爆炸",
        ),
        CardForm(
            name = "灵枢傀儡马",
            image = "x1112263f",
            stage = CardStage.Second,
            ability = "傀儡转移伤害能力翻倍",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1个亿",
        cooldown = "45",
        category = "强力辅助类/特殊增益/D.伤害转移",
        energy = "390",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，一块两行（不转比例 / 二转比例），标题分三行；只作展示，M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "转移比例\n不转、转移比例\n二转",
            kind = StatKind.Other,
            rows = listOf(
                StatRow(
                    label = "不转比例",
                    kind = StatKind.Other,
                    values = stars(
                        0.2, 0.21, 0.22, 0.23, 0.24, 0.26, 0.28, 0.30, 0.32, 0.34,
                        0.36, 0.38, 0.40, 0.45, 0.55, 0.65, 0.75,
                    ),
                ),
                StatRow(
                    label = "二转比例",
                    kind = StatKind.Other,
                    values = stars(
                        0.4, 0.42, 0.44, 0.46, 0.48, 0.52, 0.56, 0.60, 0.64, 0.68,
                        0.72, 0.76, 0.80, 0.90, 1.10, 1.30, 1.50,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；提升的是持续时间。
    override val skill: CardSkill = CardSkill(
        title = "持续时间",
        detail = "持续时间",
        values = skillValues(
            15.0, 16.0, 17.0, 18.0, 20.0, 22.0, 24.0, 28.0,
            35.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12276210", "x12276220", "x12276230", "x12276240"),
    )

    // 分解兑换：货币是「生肖宝珠」，按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122630", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x1112263e", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1112263f", decompose = 120, exchange = 0),
            DecomposeEntry(image = "x12276210", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x12276220", decompose = 10, exchange = 0),
            DecomposeEntry(image = "x12276230", decompose = 18, exchange = 0),
            DecomposeEntry(image = "x12276240", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x13611300", decompose = 18, exchange = 0),
            DecomposeEntry(image = "x13612300", decompose = 18, exchange = 0),
            DecomposeEntry(image = "x13621300", decompose = 24, exchange = 0),
            DecomposeEntry(image = "x13622300", decompose = 24, exchange = 0),
            DecomposeEntry(image = "x13623300", decompose = 24, exchange = 0),
        ),
    )

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "死亡5×5范围900灰烬爆炸"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明保存在小贴士（原样保留 `**1只**` 粗体标记）。
    override val notes: String = """
        ## 附加说明
        - 将伤害转移给场上血量最高的老鼠（优先BOSS），持续时间结束或目标老鼠死亡时自毁
        - 不可被除冰沙外的卡冷却、复制或升降星
        - 场上至多可存在**1只**
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 星级表是转移比例而不是攻击力：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
