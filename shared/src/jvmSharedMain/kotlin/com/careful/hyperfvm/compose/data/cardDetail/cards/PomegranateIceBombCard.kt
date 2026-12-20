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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 石榴爆爆冰：普通卡（炸弹II类/瞬爆型/C.控制型）。
 *
 * 形态：石榴爆爆冰 → 霜冻石榴爆冰（石榴籽攻击范围扩大至 7×7）→ 酷寒石榴爆冰（爆炸范围扩大至
 * 5×5，石榴籽 +2）。星级曲线（0~16 星），只有一条「攻击力」曲线；M / U 没有数据。技能 Lv0~Lv8
 * 共 9 级，标题与副标题都写「冷却时间」。没有转职凭证与分解兑换数据。没有食神谱、图鉴与真爱
 * 结晶；转职变化拆进 [traits]，附加说明的「冰冻减速」小节也拆进 [traits]。
 *
 * 售后服务：爆炸与石榴籽碾压都是范围伤害，没有子弹飞行过程；拐卡名单是「无」，吃不到任何名单
 * 类 / 子弹类增幅，只挂全能槽（[universalSlot]），走控制型爆炸路线
 * （[AttackRoutes.ControlBurst]）。范围伤害不会被反弹，不挂反弹槽；星级表的攻击力照常展示并
 * 参与计算。
 */
internal object PomegranateIceBombCard : DefenseCard {

    override val id: String = "x11122990"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "石榴爆爆冰",
            image = "x11122990",
            stage = CardStage.Base,
            ability = "爆炸冰冻并重创范围内的老鼠，同时飞出石榴籽碾压敌军",
        ),
        CardForm(
            name = "霜冻石榴爆冰",
            image = "x1112299e",
            stage = CardStage.First,
            ability = "石榴籽攻击范围扩大至7×7",
        ),
        CardForm(
            name = "酷寒石榴爆冰",
            image = "x1112299f",
            stage = CardStage.Second,
            ability = "爆炸范围扩大至5×5，石榴籽+2",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "技能可提升",
        category = "炸弹II类/瞬爆型/C.控制型",
        energy = "216",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「攻击力」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        810.0, 820.0, 830.0, 840.0, 850.0, 860.0, 870.0, 880.0,
                        890.0, 900.0, 920.0, 940.0, 960.0, 1060.0, 1160.0, 1260.0,
                        1500.0,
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
            55.0, 52.0, 49.0, 46.0, 43.0, 40.0, 35.0, 30.0,
            20.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0d10", "x122a0d20", "x122a0d30", "x122a0d40"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释；附加说明的「冰冻减速」小节也拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "冰冻减速", content = "全屏冰冻减速，先冰冻4秒，解除后再造成减速效果20秒"),
        CardTrait(
            title = "爆炸伤害",
            content = "3×3/3×3/5×5 [攻击力] 灰烬爆炸，死亡碎冰效果；未死亡时附加冰冻减速",
        ),
        CardTrait(
            title = "石榴籽",
            content = "对5×5/7×7/7×7范围内最近的2/2/4个陆、地目标造成 [攻击力] 伤害碾压",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.ControlBurst
}
