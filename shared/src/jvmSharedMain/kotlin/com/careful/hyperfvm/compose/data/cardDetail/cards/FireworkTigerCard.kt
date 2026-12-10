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
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 烟花虎：生肖卡，CSV `card_data_4.csv` 的「烟花虎」一行。
 *
 * 形态：烟花虎 → 冷光烟花虎 → 礼炮烟花虎。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条攻击力曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。
 * 没有食神谱，也没有图鉴。
 * 真爱结晶按 `card_desc.xml` 的「烟花虎结晶」补，「嵌入真爱谱中，可以加强烟花虎的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：8 方向子弹（[AttackRoutes.SeaStarFiveWay]），五个方向的判定口径与海星类一致，
 * 五向 / 全能一视同仁，所以不分方向。
 * CSV 的拐卡名单只写了「五向增幅卡」，但名单比 5 方向类窄——
 * 只有三转及以后的弗雷神使能增幅这张卡（[multiDirectionFiveWaySlot]），
 * 龙须面 / 五谷丰登 / 五行蛇都不列；全能增幅照常挂。
 * 一转后子弹可以被反弹，再挂反弹槽。
 */
internal object FireworkTigerCard : DefenseCard {

    override val id: String = "x11120780"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "烟花虎",
            image = "x11120780",
            stage = CardStage.Base,
            ability = "套在章鱼烧卡片上使用，同时向8个方向分别发射1发烟花子弹",
        ),
        CardForm(
            name = "冷光烟花虎",
            image = "x1112078e",
            stage = CardStage.First,
            ability = "可套巨蟹座，子弹可反弹",
        ),
        CardForm(
            name = "礼炮烟花虎",
            image = "x1112078f",
            stage = CardStage.Second,
            ability = "各路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "类海星类/B.章鱼类",
        energy = "175",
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
                        40.0, 50.0, 60.0, 70.0, 80.0, 90.0, 110.0, 130.0,
                        150.0, 180.0, 220.0, 270.0, 330.0, 400.0, 500.0, 600.0,
                        700.0,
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
            1.5, 1.45, 1.4, 1.35, 1.3, 1.25, 1.2, 1.15,
            1.05,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261110", "x12261120", "x12261130", "x12261140"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120780", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x1112078e", decompose = 12, exchange = 0),
            DecomposeEntry(image = "x1112078f", decompose = 30, exchange = 0),
            DecomposeEntry(image = "x12261110", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261120", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261130", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261140", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611198", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13612198", decompose = 4, exchange = 0),
            DecomposeEntry(image = "x13621198", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13622198", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13623198", decompose = 6, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与方向各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/2"),
        CardTrait(title = "子弹方向", content = "0°、±45°、±90°、±135°、180°"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「烟花虎结晶」（0x14900086）补，
    // 「嵌入真爱谱中，可以加强烟花虎的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "烟花虎结晶",
        image = "x14900086",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「子弹不可过火」「反弹」「需要底座」取自 CSV additional_info 的 🚫 / 🍮 / 🥣 小节；
    // 「子弹不可过火」原文只有标题、没有正文，内容留空。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "不可过火", content = "子弹不可过火"),
        CardAttribute(title = "反弹", content = "子弹可以被反弹"),
        CardAttribute(title = "需要底座", content = "不转时，以章鱼烧为底座\n一转后，以章鱼烧、巨蟹座为底座"),
    )

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(
        multiDirectionFiveWaySlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarFiveWay
}
