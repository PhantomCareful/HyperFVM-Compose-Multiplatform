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
import com.careful.hyperfvm.compose.data.cardDetail.multiDirectionFiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 厨师虎：生肖卡，CSV `card_data_4.csv` 的「厨师虎」一行。
 *
 * 形态：厨师虎 → 银牌厨师虎 → 金牌厨师虎。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 除本体外全是 0，
 * 说明这张卡目前不可兑换。
 * 没有食神谱，也没有图鉴。
 * 真爱结晶按 `card_desc.xml` 的「厨师虎结晶」补，「嵌入真爱谱中，可以加强厨师虎的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：三向扇形子弹（0°、±35.26°，[AttackRoutes.SeaStarFiveWay]），
 * 五个方向的判定口径与海星类一致，五向 / 全能一视同仁，所以不分方向。
 * CSV 的拐卡名单只写了「五向增幅卡」，但名单比 5 方向类窄——
 * 只有三转及以后的弗雷神使能增幅这张卡（[multiDirectionFiveWaySlot]），
 * 龙须面 / 五谷丰登 / 五行蛇都不列；全能增幅照常挂。
 * 子弹不可反弹，不挂反弹槽。
 */
internal object ChefTigerCard : DefenseCard {

    override val id: String = "x11120590"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "厨师虎",
            image = "x11120590",
            stage = CardStage.Base,
            ability = "向前发射3发锋利的竹笋子弹",
        ),
        CardForm(
            name = "银牌厨师虎",
            image = "x1112059e",
            stage = CardStage.First,
            ability = "每路增加1发子弹",
        ),
        CardForm(
            name = "金牌厨师虎",
            image = "x1112059f",
            stage = CardStage.Second,
            ability = "每路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/A.扇形类",
        energy = "225",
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
                        60.0, 70.0, 80.0, 90.0, 110.0, 130.0, 150.0, 180.0,
                        210.0, 250.0, 300.0, 380.0, 500.0, 610.0, 740.0, 870.0,
                        1020.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.9,
            0.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12259610", "x12259620", "x12259630", "x12259640"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120590", decompose = 8, exchange = 54),
            DecomposeEntry(image = "x1112059e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112059f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12259610", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12259620", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12259630", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12259640", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611184", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13612184", decompose = 12, exchange = 63),
            DecomposeEntry(image = "x13621184", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13622184", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x13623184", decompose = 16, exchange = 84),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量、方向与溅射各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/2/3"),
        CardTrait(title = "子弹方向", content = "0°、±35.26°"),
        CardTrait(title = "溅射伤害", content = "单格范围30%"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「厨师虎结晶」（0x14900081）补，
    // 「嵌入真爱谱中，可以加强厨师虎的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "厨师虎结晶",
        image = "x14900081",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(
        multiDirectionFiveWaySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
