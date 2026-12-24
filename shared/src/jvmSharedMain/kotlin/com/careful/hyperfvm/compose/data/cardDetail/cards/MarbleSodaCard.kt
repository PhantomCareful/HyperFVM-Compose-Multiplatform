package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spraySlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 弹珠汽水：普通卡（直线射击类/特殊直线类）。
 *
 * 形态：弹珠汽水 → 香橙弹珠汽水 → 果味弹珠汽水。星级曲线（0~16 星），单行攻击力。技能 Lv0~Lv8
 * 共 9 级。凭证一栏写「无」不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取；
 * 没有分解兑换数据。食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：拐卡名单是「喷壶增幅卡」，实际生效的是魔杖蛇与塔拉萨神使（海洋女神），
 * 所以弹珠子弹走喷壶增幅路线（[AttackRoutes.StraightSpray]，吃名单类的喷壶增幅，不吃平射）；
 * 子弹不可反弹，不挂反弹槽；另挂全能槽（战旗马）。拐卡图标是魔杖蛇（x11122530）。二转形态
 * 果味弹珠汽水参与融合卡「红温旋转咖啡壶」的深度融合，两张通过「相关卡片」互跳。
 */
internal object MarbleSodaCard : DefenseCard {

    override val id: String = "x11122740"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "弹珠汽水",
            image = "x11122740",
            stage = CardStage.Base,
            ability = "向前方喷射出1个在3×3范围内弹射的弹珠子弹",
        ),
        CardForm(
            name = "香橙弹珠汽水",
            image = "x1112274e",
            stage = CardStage.First,
            ability = "子弹数量+1，附加减速效果",
        ),
        CardForm(
            name = "果味弹珠汽水",
            image = "x1112274f",
            stage = CardStage.Second,
            ability = "子弹数量+1，碎冰效果，弹射范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/特殊直线类",
        energy = "220",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        15.0, 20.0, 25.0, 30.0, 35.0, 40.0, 45.0, 50.0,
                        55.0, 60.0, 80.0, 120.0, 160.0, 200.0, 240.0, 280.0,
                        320.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            2.0, 1.95, 1.9, 1.85, 1.8, 1.7, 1.6, 1.5,
            1.3,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12287210", "x12287220", "x12287230", "x12287240"),
    )

    override val decompose: CardDecompose? = null

    // 卡片数据里凭证一栏写「无」：不代表没有转职凭证，而是这些转职凭证不能通过威望商店获取。
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：子弹数量、弹射范围、一转减速与二转碎冰各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/2/3"),
        CardTrait(title = "弹射范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "子弹附带减速效果，减速2秒"),
        CardTrait(title = "二转", content = "击杀碎冰效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明取自两个 🤔 小节（减速 / 附加说明）。
    override val notes: String = """
        ## 附加说明
        - 可被魔杖蛇和海洋女神增幅
        - 直线子弹命中后产生2倍伤害弹射子弹，弹射子弹每次都会向当前目标格周围3×3/3×3/5×5范围内最近的目标弹射，总计3只
    """.trimIndent()

    // 相关卡片：二转形态果味弹珠汽水参与融合卡红温旋转咖啡壶的深度融合。
    // 写成 getter，融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(RedWarmRotatingCoffeeKettleCard, CardStage.FusionDeep)

    // 拐卡名单是「喷壶增幅卡」：只吃喷壶增幅（魔杖蛇、塔拉萨神使），不可反弹、不挂反弹槽；
    // 另挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spraySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightSpray
}
