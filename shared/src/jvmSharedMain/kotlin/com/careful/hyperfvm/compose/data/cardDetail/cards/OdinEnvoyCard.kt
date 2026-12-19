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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 奥丁神使：金卡（直线射击类/B型穿透类（可过火，可反弹）/A.直射类）。
 *
 * 形态：奥丁神使 → 奥丁圣神（三转）→ 主神·奥丁（四转）→ 至尊主神（终转）。星级曲线（0~16 星 +
 * M / U），「不转攻击力」「三转攻击力」两条曲线；四转与终转的能力都是增加子弹数量，
 * 单发攻击力沿用三转行。技能 Lv0~Lv8 共 9 级。凭证一栏留空。分解兑换的货币是「神谕之石」；
 * 进化凭证是「主神奥丁进化凭证」。食神谱「普罗旺斯鱼汤」攻击力提升15%。真爱结晶：「主神结晶」
 * （0x14900096），「嵌入真爱谱中，可以加强主神奥丁的攻击力」→ 攻击力 ×1.01~×1.5。
 * 穿透取自附加说明的 🪡穿透小节；💡讲故事小节记进 [notes]。
 *
 * 售后服务：短矛子弹沿正前方直飞并附带穿透，能过火（吃平射增幅）、可被反弹吃反弹增伤
 * （[AttackRoutes.StraightPiercingFire]）；拐卡名单是「平射增幅卡」（图标 x1119015a
 * 洛基神使），挂平射 / 全能 / 反弹三个槽位。
 *
 * 相关卡片：合成材料是两张材料卡的二转形态（原子卖萌喵 / 炙烤五香灯笼鱼），两张都已构建，通过
 * 「相关卡片」双向互跳。
 */
internal object OdinEnvoyCard : DefenseCard {

    override val id: String = "x1112064a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "奥丁神使",
            image = "x1112064a",
            stage = CardStage.Base,
            ability = "向前方发射2发穿透短矛子弹",
        ),
        CardForm(
            name = "奥丁圣神",
            image = "x1112064b",
            stage = CardStage.Third,
            ability = "攻击力提高25%",
        ),
        CardForm(
            name = "主神·奥丁",
            image = "x1112064c",
            stage = CardStage.Fourth,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "至尊主神",
            image = "x1112064d",
            stage = CardStage.Final,
            ability = "再次增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/A.直射类",
        energy = "230",
        subCard = "好卡😀",
    )

    // 星级：0~16 星 + M / U，两条攻击力曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        55.0, 65.0, 75.0, 85.0, 95.0, 105.0, 115.0, 125.0,
                        155.0, 205.0, 280.0, 360.0, 440.0, 540.0, 690.0, 840.0,
                        990.0, 1350.0, 1890.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        68.0, 81.0, 93.0, 106.0, 118.0, 131.0, 143.0, 156.0,
                        193.0, 256.0, 350.0, 450.0, 550.0, 675.0, 862.0, 1050.0,
                        1237.0, 1687.0, 2362.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12259910", "x12259920", "x12259930", "x12259940"),
    )

    // 分解兑换：货币是「神谕之石」。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112064a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112064b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112064c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112064d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259910", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259920", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259930", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12259940", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611187", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612187", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613187", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621187", decompose = 18, exchange = 65),
            DecomposeEntry(image = "x13622187", decompose = 18, exchange = 65),
            DecomposeEntry(image = "x13623187", decompose = 18, exchange = 65),
            DecomposeEntry(image = "x13631187", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632187", decompose = 0, exchange = 116),
            DecomposeEntry(image = "x13633187", decompose = 0, exchange = 116),
            // 进化凭证：图是「主神奥丁进化凭证」x12100900。
            DecomposeEntry(image = "x12100900", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：子弹数量一条；穿透取自附加说明的 🪡穿透小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3/4"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "普罗旺斯鱼汤", effect = "攻击力提升15%", image = "card_data_cookery_3_23"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：「主神结晶」（0x14900096），「嵌入真爱谱中，可以加强主神奥丁的攻击力」→
    // 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "主神结晶",
        image = "x14900096",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 讲故事
        - 主神测试期的攻击力并不算强，进化后变弱，甚至可以称为“冥神2.0”。但正式更新时史诗级加强成现在所看到的强度
    """.trimIndent()

    // 相关卡片：两张材料卡都是二转形态（原子卖萌喵 / 炙烤五香灯笼鱼）；写成 getter，
    // 金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(CuteMeowCatCard, GrilledLanternfishCard)

    // 拐卡名单是「平射增幅卡」：子弹能过火吃平射增幅、可被反弹吃反弹增伤，另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingFire
}
