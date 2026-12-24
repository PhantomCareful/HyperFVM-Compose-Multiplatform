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
 * 大福虎：生肖卡（强力辅助类/变道控制聚怪）。
 *
 * 形态：大福虎（每隔一段准备时间释放香味，吸引范围内老鼠位移到本行）→ 草莓大福虎
 * （被吃掉后产生伤害）→ 可可大福虎（伤害范围扩大到3×3）。星级曲线（0~16 星），只有一条
 * 「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，提升的是
 * 「攻击间隔」（15 → 8 秒，技能书 x12259710..x12259740）。分解兑换用生肖宝珠（12 行：
 * 本体 4/12/30、技能书 x12259710..x12259740 全 0、一转凭证分解 4、二转凭证分解 6，
 * 兑换列全 0 照录）。凭证一栏写「无」不代表没有转职凭证，而是这些转职凭证不能通过威望商店
 * 获取；凭证道具文案与卡片实际转职有出入（market_item.xml 仍是「元气牛」等错位文案，
 * card_desc.xml 二转写「有效范围扩大」），按卡片数据录入；没有食神谱、图鉴与真爱结晶；
 * 转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object DaifukuTigerCard : DefenseCard {

    override val id: String = "x11120610"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "大福虎",
            image = "x11120610",
            stage = CardStage.Base,
            ability = "每隔一段准备时间释放香味，吸引范围内老鼠位移到本行",
        ),
        CardForm(
            name = "草莓大福虎",
            image = "x1112061e",
            stage = CardStage.First,
            ability = "被吃掉后产生伤害",
        ),
        CardForm(
            name = "可可大福虎",
            image = "x1112061f",
            stage = CardStage.Second,
            ability = "伤害范围扩大到3×3",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "150",
        cooldown = "可强化",
        category = "强力辅助类/变道控制聚怪",
        energy = "120",
        subCard = "中卡😭",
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
                        50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 38.0, 35.0,
                        32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
                        7.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；提升的是攻击间隔。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            15.0, 14.5, 14.0, 13.5, 13.0, 12.0, 11.0, 10.0,
            8.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12259710", "x12259720", "x12259730", "x12259740"),
    )

    // 分解兑换：货币是「生肖宝珠」，按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120610", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x1112061e", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x1112061f", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12259710", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259720", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259730", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259740", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611185", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13612185", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13621185", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13622185", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13623185", decompose = 6, exchange = 0),
        ),
    )

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "5×5"),
        CardTrait(title = "伤害", content = "死亡/铲掉造成无/1×1/3×3范围900灰烬爆炸，铲掉时如果刚好吸怪有几率卡出无敌鼠"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明保存在小贴士。
    override val notes: String = """
        ## 附加说明
        - 啃咬反伤
        - 放置立即生效
        - 上一局的惊吓眼特效**可能**会遗留到下一局🤬
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
