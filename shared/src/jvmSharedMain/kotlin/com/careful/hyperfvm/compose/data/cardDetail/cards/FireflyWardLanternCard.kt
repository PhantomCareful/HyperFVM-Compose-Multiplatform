package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FixedAmplifier
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 防萤草灯笼：普通卡（强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠））。
 *
 * 形态：防萤草灯笼（去除场景中的各种迷雾，可对3×3老鼠产生伤害，同时防止萤火虫鼠自爆）→
 * 灵光防萤草灯（被啃咬死亡之后（不包括被铲掉）在周围3×3范围内重生1次）→
 * 圣辉防萤草灯（使周围3×3产火卡，产能数量翻倍）。星级曲线（0~16 星），只有一条
 * 「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题
 * 都写「攻击力」（300→900，技能书 x12260710..x12260740）。这张卡没有转职凭证与分解兑换数据；
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：这张卡没有攻击力星级表（星级表是冷却时间），技能提升的「攻击力」只展示原始数值、
 * 不做任何增幅计算（也不挂战旗马全能槽），自卡不挂任何拐卡槽位、不做攻击力计算。
 * 二转「圣辉防萤草灯」反过来作为产能增幅卡加入产能增幅槽（[fixedAmplifier]）：
 * 固定 ×1.3，没有星级倍率曲线，选它时隐藏拐卡星级卡片；它参与产火计算、不做攻击力计算。
 */
internal object FireflyWardLanternCard : DefenseCard {

    override val id: String = "x11120730"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "防萤草灯笼",
            image = "x11120730",
            stage = CardStage.Base,
            ability = "去除场景中的各种迷雾，可对3×3老鼠产生伤害，同时防止萤火虫鼠自爆",
        ),
        CardForm(
            name = "灵光防萤草灯",
            image = "x1112073e",
            stage = CardStage.First,
            ability = "被啃咬死亡之后（不包括被铲掉）在周围3×3范围内重生1次",
        ),
        CardForm(
            name = "圣辉防萤草灯",
            image = "x1112073f",
            stage = CardStage.Second,
            ability = "使周围3×3产火卡，产能数量翻倍",
        ),
    )

    // 二转「圣辉防萤草灯」作为产能增幅卡：固定 ×1.3，无星级倍率曲线，选它时隐藏拐卡星级卡片。
    override val fixedAmplifier: FixedAmplifier = FixedAmplifier(
        category = AmplifierCategory.Production,
        formIndex = forms.indexOfFirst { it.stage == CardStage.Second },
        value = 1.3,
    )

    override val profile: CardProfile = CardProfile(
        health = "150",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠）",
        energy = "35",
        subCard = "差卡😡/好卡😀/好卡😀",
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
                        30.0, 29.0, 28.0, 27.0, 26.0, 25.0, 23.0, 22.0,
                        21.0, 20.0, 19.0, 18.0, 17.0, 16.0, 14.0, 12.0,
                        10.0,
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
        costImages = listOf("x12260710", "x12260720", "x12260730", "x12260740"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 没有转职凭证。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "死亡后在3×3范围内重生1次"),
        CardTrait(title = "二转", content = "3×3范围内的产火卡产量变1.3倍"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 对3×3内老鼠造成1次伤害 **(不可叠加)**
        - 无法攻击地鼠&非主流&幽灵类
        - 该类卡放置和消失都会重置迷雾，例如你用风扇吹走迷雾后再铲掉灯，迷雾会再次显现
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位（含战旗马全能槽），也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
