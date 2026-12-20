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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 糖炒栗子：普通卡。
 *
 * 形态：糖炒栗子 → 开口笑栗子 → 焦香烤栗子。星级曲线（0~16 星），「不转」「二转」
 * 两条攻击力行分别对应不转与二转形态。技能 Lv0~Lv8 共 9 级。凭证一栏留空。
 * 没有可展示的分解兑换数据，也没有食神谱与图鉴。真爱结晶：「糖炒栗子结晶」，「嵌入真爱谱中，
 * 可以加强糖炒栗子的攻击力」→攻击力 ×1.01~×1.5。
 *
 * 相关卡片：二转（焦香烤栗子）是融合卡「酱香锅烤栗子」初级融合的材料，与融合卡通过
 * 「相关卡片」互跳（[relatedFusionCard]）。
 *
 * 售后服务：灼烧物是抛物线投掷物，吃投掷增幅而不是平射（[AttackRoutes.BurnThrow]）；拐卡名单是
 * 「投手增幅卡」，与其它投掷类卡一样挂投掷与全能两个槽位。
 */
internal object SugarRoastedChestnutCard : DefenseCard {

    override val id: String = "x11122280"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "糖炒栗子",
            image = "x11122280",
            stage = CardStage.Base,
            ability = "向前方喷出可以持续灼烧老鼠的滚烫栗子",
        ),
        CardForm(
            name = "开口笑栗子",
            image = "x1112228e",
            stage = CardStage.First,
            ability = "灼烧范围扩大到3×3",
        ),
        CardForm(
            name = "焦香烤栗子",
            image = "x1112228f",
            stage = CardStage.Second,
            ability = "十字范围伤害提高",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "投掷类/灼烧投手",
        energy = "160",
        subCard = "中卡😭/中卡😭/好卡😀",
    )

    // 星级：0~16 星 + M / U。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        6.0, 7.0, 8.0, 11.0, 13.0, 16.0, 19.0, 22.0,
                        26.0, 30.0, 35.0, 40.0, 47.0, 54.0, 61.0, 68.0,
                        75.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        7.0, 8.0, 9.0, 13.0, 15.0, 19.0, 22.0, 26.0,
                        31.0, 36.0, 42.0, 48.0, 56.0, 64.0, 73.0, 81.0,
                        90.0,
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
            3.8, 3.7, 3.5, 3.3, 3.1, 2.9, 2.7, 2.5,
            2.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264810", "x12264820", "x12264830", "x12264840"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：星级表里的「特别提示」也收在这里。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击距离", content = "8"),
        CardTrait(title = "攻击范围", content = "3×3十字/3×3/3×3"),
        CardTrait(title = "二转", content = "仅增加3×3十字范围的伤害"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：「糖炒栗子结晶」，「嵌入真爱谱中，可以加强糖炒栗子的攻击力」→
    // 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "糖炒栗子结晶",
        image = "x14900136",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 附加说明
        - 每轮攻击造成10次伤害，间隔0.2秒
    """.trimIndent()

    // 相关卡片：二转（焦香烤栗子）是融合卡酱香锅烤栗子初级融合的材料；写成 getter，
    // 融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(SaucePotRoastedChestnutCard, CardStage.FusionInitial)

    override val amplifierSlots: List<AmplifierSlot> = listOf(throwSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BurnThrow
}
