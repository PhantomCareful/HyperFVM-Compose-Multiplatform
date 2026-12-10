package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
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
import com.careful.hyperfvm.compose.data.cardDetail.constellationDecompose
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spiritDragonThaliaLateTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 雅典娜守护：普通卡（追踪类/群轰追踪），CSV `card_data_4.csv` 的「雅典娜守护」一行。
 *
 * 形态：雅典娜守护 → 雅典娜圣衣 → 雅典娜光辉。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），一行攻击力；
 * `star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * CSV 没有转职凭证，价格与层数写进 [decompose] 的兑换列。
 * 食神谱与图鉴记在 [cookeries] / [collections]。
 * 真爱结晶按 `card_desc.xml` 的「雅典娜结晶」补，「嵌入真爱谱中，可以加强雅典娜守护的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：高频率激光全屏跟踪轰炸，索敌单个目标、3×3 群体伤害、可对空
 * （[AttackRoutes.GroupBombardTracking]）；拐卡名单是精灵龙加塔利亚神使的四转与终转
 * （[spiritDragonThaliaLateTrackingSlot]），另挂全能槽。激光不会被反弹，不挂反弹槽。
 */
internal object AthenaGuardCard : DefenseCard {

    override val id: String = "x11930090"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "雅典娜守护",
            image = "x11930090",
            stage = CardStage.Base,
            ability = "高频率发射激光武器，全屏跟踪轰炸，强力范围伤害",
        ),
        CardForm(
            name = "雅典娜圣衣",
            image = "x1193009e",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "雅典娜光辉",
            image = "x1193009f",
            stage = CardStage.Second,
            ability = "连射2发激光",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "20",
        category = "追踪类/群轰追踪",
        energy = "375+/375/375",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        120.0, 140.0, 160.0, 180.0, 200.0, 220.0, 240.0, 260.0,
                        280.0, 300.0, 340.0, 380.0, 420.0, 460.0, 500.0, 540.0,
                        588.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            6.0, 5.8, 5.6, 5.4, 5.2, 5.0, 4.8, 4.6,
            4.35,
        ),
        costs = listOf(800, 1200, 1600, 2000, 2400, 2800, 3200, 8000),
        costImages = listOf("x12241a10", "x12241a20", "x12241a30", "x12241a40"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11930090", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1193009e", decompose = 22, exchange = 0),
            DecomposeEntry(image = "x1193009f", decompose = 45, exchange = 0),
            DecomposeEntry(image = "x12241a10", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x12241a20", decompose = 9, exchange = 0),
            DecomposeEntry(image = "x12241a30", decompose = 18, exchange = 0),
            DecomposeEntry(image = "x12241a40", decompose = 36, exchange = 0),
            DecomposeEntry(image = "x13611049", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13612049", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13621047", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13622047", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13623047", decompose = 15, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是群轰追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成3×3群体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "幻露流光", effect = "攻击力提升50%", image = "card_data_cookery_3_25"),
    )

    override val collections: List<String> = listOf(
        "攻击力提升5%，星座卡收集点≥54可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「雅典娜结晶」（0x14900027）补，
    // 「嵌入真爱谱中，可以加强雅典娜守护的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "雅典娜结晶",
        image = "x14900027",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 拐卡名单：精灵龙不限形态，另加塔利亚神使的四转与终转；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spiritDragonThaliaLateTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroupBombardTracking
}
