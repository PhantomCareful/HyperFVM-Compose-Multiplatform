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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 街头烤肉大师：普通卡（直线射击类/B型穿透类（可过火，可反弹）/B.穿透整行类）。
 *
 * 形态：街头烤肉大师 → 户外烤肉大师 → BBQ烤肉大师。
 * 星级表只有单行「攻击力」（0~16 星），技能「攻击间隔」Lv0~Lv8 共 9 级；
 * 没有分解兑换、凭证、食神谱与图鉴；真爱结晶「街头烤肉大师结晶」：
 * 嵌入真爱谱中，可以加强街头烤肉大师的攻击力 → 攻击力 ×1.01~×1.5。
 * 人话解释：单行子弹数量、攻击范围、爆辣烤串与穿透；
 * 附加说明记录「子弹均从场地最左侧射出」。
 *
 * 售后服务：串串子弹均从场地最左侧射出，沿整行固定轨迹直飞并附带穿透，能过火（吃平射增幅）、
 * 可被反弹吃反弹增伤（[AttackRoutes.StraightPiercingWholeRow]）；拐卡名单是
 * 「平射增幅卡」（图标 x11190141 火盆），挂平射 / 全能 / 反弹三个槽位。
 *
 * 相关卡片：二转形态 BBQ烤肉大师是金卡后羿神使的合成材料之一；
 * 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
 */
internal object StreetBbqMasterCard : DefenseCard {

    override val id: String = "x11122430"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "街头烤肉大师",
            image = "x11122430",
            stage = CardStage.Base,
            ability = "向前发射1发整行固定轨迹穿透类型串串子弹，几率发射爆辣烤串",
        ),
        CardForm(
            name = "户外烤肉大师",
            image = "x1112243e",
            stage = CardStage.First,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "BBQ烤肉大师",
            image = "x1112243f",
            stage = CardStage.Second,
            ability = "范围扩大至前方3路",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/B.穿透整行类",
        energy = "350",
        subCard = "好卡😀",
    )

    // 星级：只有单行「攻击力」（0~16 星）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        22.0, 26.0, 30.0, 34.0, 38.0, 42.0, 50.0, 60.0,
                        70.0, 80.0, 110.0, 140.0, 170.0, 220.0, 270.0, 320.0,
                        370.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：攻击间隔 Lv0~Lv8，共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.4, 1.35, 1.3, 1.25, 1.2, 1.15, 1.1, 1.0,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12266610", "x12266620", "x12266630", "x12266640"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：单行子弹数量、攻击范围、爆辣烤串与穿透。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单行)", content = "1/2/2"),
        CardTrait(title = "攻击范围", content = "1/1/3行"),
        CardTrait(title = "爆辣烤串", content = "第4n（n∈N+）发子弹产生灼烧，灼烧范围为场地最右方1格，每秒对陆地老鼠造成50物理伤害，共4次，可叠加4层**（灼烧产生在子弹所在行）**"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：嵌入真爱谱中，可以加强街头烤肉大师的攻击力（攻击力 ×1.01~×1.5）。
    override val crystal: CardCrystal = CardCrystal(
        name = "街头烤肉大师结晶",
        image = "x14900137",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 附加说明
        - 子弹均从场地最左侧射出
    """.trimIndent()

    // 相关卡片：本卡是合成金卡后羿神使的材料之一；写成 getter，
    // 金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(HouYiEnvoyCard)

    // 拐卡名单是「平射增幅卡」：子弹均从场地最左侧射出、能过火吃平射增幅，可被反弹吃反弹增伤，另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingWholeRow
}
