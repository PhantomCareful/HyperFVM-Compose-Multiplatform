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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 枪塔喵：生肖卡。
 *
 * 形态：枪塔喵 → 榴弹枪塔喵 → 射线枪塔喵。星级曲线（0~16 星），没有 M / U。技能 Lv0~Lv8 共 9
 * 级。凭证一栏留空。分解兑换的货币是「生肖宝珠」；目前不可兑换。附加说明只有一条，照抄进
 * [notes]；拐卡名单只有平射增幅卡。
 *
 * 售后服务：前方三行、正后方各一发共四发子弹，全部沿水平线直飞（[AttackRoutes.GunTower]），
 * 吃平射增幅；子弹被反弹时吃反弹卡的附伤。
 */
internal object GunTowerCatCard : DefenseCard {

    override val id: String = "x11120190"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "枪塔喵",
            image = "x11120190",
            stage = CardStage.Base,
            ability = "向前方3行，正后方1行发射子弹",
        ),
        CardForm(
            name = "榴弹枪塔喵",
            image = "x1112019e",
            stage = CardStage.First,
            ability = "后方增加1发子弹",
        ),
        CardForm(
            name = "射线枪塔喵",
            image = "x1112019f",
            stage = CardStage.Second,
            ability = "前方3路各增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "管线类/枪塔类",
        energy = "325",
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
                        16.0, 19.0, 22.0, 25.0, 28.0, 31.0, 34.0, 40.0,
                        49.0, 61.0, 84.0, 107.0, 132.0, 154.0, 179.0, 204.0,
                        234.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12256510", "x12256520", "x12256530", "x12256540"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120190", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112019e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112019f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12256510", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256520", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256530", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12256540", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611145", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612145", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621145", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622145", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623145", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(正后方+前方3路)", content = "1+3/2+3/2+6"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：「枪塔喵结晶」（0x14900068），「嵌入真爱谱中，可以加强枪塔喵卡片的攻击力」→
    // 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "枪塔喵结晶",
        image = "x14900068",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 附加说明
        - 此类卡在使用后的下一局中，与其同星级的卡的星级图标会出现大小异常的bug😡
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GunTower
}
