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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 桂花酒：普通卡（防御类/面包类）。
 *
 * 形态：桂花酒（死亡本格爆炸并残留燃烧的酒精）→ 陈年桂花酒（爆炸和燃烧范围扩大、伤害提高）
 * → 仙酿桂花酒（伤害附加醉酒效果）。星级曲线（0~16 星），只有一条体力曲线（500 → 1740）；
 * M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写「冷却时间」，技能点 1000→4000
 * 逐级 +500（最高级 8000），技能书 x12253210..x12253240。没有可展示的分解兑换数据。
 * 凭证一栏原表写「无」（不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取）。
 * 没有食神谱、图鉴与真爱结晶。
 *
 * 人话解释：「死亡本格造成 500 伤害 + 前方 1 格造成 50 伤害」整句没有可提炼的标题，
 * 标题留 null；「一转后，……」把「一转」拆进 [title]，剩余部分作正文；「醉酒效果」把原表
 * 的粗体小标题拆进 [title]，原文保留在正文里。附加说明保存在 [notes]。
 *
 * 售后服务：负责阻挡老鼠的进攻与死亡爆炸，没有攻击力星级表，不做攻击力计算，
 * 也不挂拐卡槽位。
 */
internal object OsmanthusWineCard : DefenseCard {

    override val id: String = "x11120240"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "桂花酒",
            image = "x11120240",
            stage = CardStage.Base,
            ability = "阻挡老鼠进攻。可炸伤咬破酒坛的老鼠，并残留燃烧的酒精。",
        ),
        CardForm(
            name = "陈年桂花酒",
            image = "x1112024e",
            stage = CardStage.First,
            ability = "爆炸和燃烧范围扩大，伤害提高",
        ),
        CardForm(
            name = "仙酿桂花酒",
            image = "x1112024f",
            stage = CardStage.Second,
            ability = "伤害附加醉酒效果，醉酒老鼠收到伤害提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "防御类/面包类",
        energy = "125",
        subCard = "差卡😡/好卡😀/好卡😀",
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
                        500.0, 540.0, 580.0, 620.0, 680.0, 740.0, 800.0, 880.0, 960.0,
                        1040.0, 1140.0, 1240.0, 1340.0, 1440.0, 1540.0, 1640.0, 1740.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；技能点 1000→4000（最高级 8000）。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 48.0, 45.0, 42.0, 38.0, 34.0, 30.0, 25.0,
            20.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12253210", "x12253220", "x12253230", "x12253240"),
    )

    override val decompose: CardDecompose? = null

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：第一条整句无冒号，title 留 null；「一转后，……」与「醉酒效果：」拆进标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "不转", content = "死亡本格造成500伤害+前方1格造成50伤害"),
        CardTrait(title = "一转", content = "3×3十字（900灰烬+100伤害）"),
        CardTrait(
            title = "醉酒效果",
            content = "爆炸使3×3十字范围内的老鼠在25秒内受到1.5倍伤害（BOSS除外）",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 该卡原本可以无限抵挡巨人鼠的攻击，2026.4.16新增转职后，无法无限阻挡巨人鼠🤬
    """.trimIndent()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
