package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.dartTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 忍忍鸡：生肖卡（追踪类/飞镖追踪）。
 *
 * 形态：忍忍鸡 → 疾风忍忍鸡 → 幻影忍忍鸡。星级曲线（0~16 星）：只有一条攻击力曲线，
 * 二转只加子弹与 5% 威力、不抬星级表数值，所以块标题写「攻击力(二转无加成)」，
 * 「二转攻击无加成🤯」另在人话解释里记一条。技能 Lv0~Lv8 共 9 级。凭证一栏留空。
 * 分解兑换的货币是「生肖宝珠」。图鉴加成是「攻击力提升10%」，鸡年生肖卡收集点≥24 可激活。
 * 真爱结晶：「忍忍鸡结晶」，「嵌入真爱谱中，可以加强忍忍鸡的攻击力」→攻击力 ×1.01~×1.5。
 * 没有对应金卡，不列相关卡片。
 *
 * 售后服务：大钳子全屏跟踪（[AttackRoutes.TrackingDart]），吃追踪增幅（名单类）——拐卡名单是
 * 「莓果点心 / 香料虎 / 塔利亚神使」，三张不限形态全部可挂（[dartTrackingSlot]），另挂全能槽；
 * 钳子不是反弹子弹，不挂反弹槽。
 */
internal object NinjaChickenCard : DefenseCard {

    override val id: String = "x11130364"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "忍忍鸡",
            image = "x11130364",
            stage = CardStage.Base,
            ability = "扔出3发强力大钳子，全屏跟踪，无死角攻击！",
        ),
        CardForm(
            name = "疾风忍忍鸡",
            image = "x1113036e",
            stage = CardStage.First,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "幻影忍忍鸡",
            image = "x1113036f",
            stage = CardStage.Second,
            ability = "增加1发，子弹威力提升5%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "30",
        category = "追踪类/飞镖追踪",
        energy = "200",
        subCard = "好卡😀",
    )

    // 星级：0~16 星；二转不抬数值，标题写「攻击力(二转无加成)」。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(二转无加成)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        11.0, 13.0, 15.0, 18.0, 20.0, 22.0, 24.0, 29.0,
                        35.0, 44.0, 61.0, 77.0, 94.0, 110.0, 127.0, 143.0,
                        163.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            3.5, 3.45, 3.4, 3.35, 3.3, 3.25, 3.2, 3.1,
            2.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12241e10", "x12241e20", "x12241e30", "x12241e40"),
    )

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11130364", decompose = 0, exchange = 6),
            DecomposeEntry(image = "x1113036e", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x1113036f", decompose = 20, exchange = 0),
            DecomposeEntry(image = "x12241e10", decompose = 1, exchange = 3),
            DecomposeEntry(image = "x12241e20", decompose = 2, exchange = 6),
            DecomposeEntry(image = "x12241e30", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x12241e40", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13611075", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13612075", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x13621075", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13622075", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x13623075", decompose = 4, exchange = 12),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：「索敌方式」是追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/4/5"),
        CardTrait(title = "二转攻击", content = "无加成🤯"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成单体伤害，可对空，飞镖会被岩浆阻挡"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴加成：攻击力提升 10%，鸡年生肖卡收集点≥24 可激活。
    override val collections: List<String> = listOf(
        "攻击力提升10%，鸡年生肖卡收集点≥24可激活",
    )

    // 真爱结晶：「忍忍鸡结晶」（0x14900032），「嵌入真爱谱中，可以加强忍忍鸡的攻击力」→
    // 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "忍忍鸡结晶",
        image = "x14900032",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(dartTrackingSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.TrackingDart
}
