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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.fiveWaySlot
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 猪猪料理机：生肖卡，CSV `card_data_4.csv` 的「猪猪料理机」一行。
 *
 * 形态：猪猪料理机 → 猪猪搅拌机 → 猪猪破壁机。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「其他方向」「后方向」两条攻击力行分别对应正后方与其余四路。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，说明这张卡目前不可兑换。
 * 食神谱记在 [cookeries]；图鉴是攻击力加成。
 *
 * 售后服务：五向子弹（[AttackRoutes.SeaStarBackward]），与其他海星类卡不同，这张卡的
 * 背向子弹能过火（吃平射增幅），且背向与其他方向的攻击力本来就是两套数值，
 * 所以两行各配一路：其他方向只吃五向，背向同时吃五向与平射；
 * 背向子弹还不受食神谱加成（其余加成照常），这一路在 [AttackRoutes.SeaStarBackward] 里
 * 用 `noCookery` 跳过食神谱那一段；
 * CSV 的拐卡名单同时写了「平射增幅卡」与「五向增幅卡」，两个槽位都挂；
 * 子弹可以被反弹，再挂反弹槽。
 */
internal object PigCookingMachineCard : DefenseCard {

    override val id: String = "x11131200"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "猪猪料理机",
            image = "x11131200",
            stage = CardStage.Base,
            ability = "旋转向5个角度射出锋利的刀片，伤害对应方位的敌人",
        ),
        CardForm(
            name = "猪猪搅拌机",
            image = "x1113120e",
            stage = CardStage.First,
            ability = "附加减速，且耗能减少",
        ),
        CardForm(
            name = "猪猪破壁机",
            image = "x1113120f",
            stage = CardStage.Second,
            ability = "各路增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "海星类",
        energy = "225/175/175",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 大标题只写「攻击力」，方向写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "其他方向",
                    kind = StatKind.Attack,
                    values = stars(
                        55.0, 65.0, 75.0, 85.0, 105.0, 125.0, 145.0, 175.0,
                        205.0, 235.0, 285.0, 365.0, 470.0, 580.0, 700.0, 830.0,
                        980.0,
                    ),
                ),
                StatRow(
                    label = "后方向",
                    kind = StatKind.Attack,
                    values = stars(
                        15.0, 18.0, 21.0, 24.0, 27.0, 30.0, 33.0, 39.0,
                        48.0, 60.0, 83.0, 105.0, 128.0, 150.0, 172.0, 194.0,
                        225.0,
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
        costImages = listOf("x12252210", "x12252220", "x12252230", "x12252240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11131200", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1113120e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1113120f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12252210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12252220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12252230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12252240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611137", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612137", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621137", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622137", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623137", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与方向各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/2"),
        CardTrait(title = "子弹方向", content = "±35.26°，±90°，180°"),
        CardTrait(title = "一转", content = "子弹附带减速效果，减速1.5秒"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "海星拉面", effect = "攻击力提升10%", image = "card_data_cookery_3_15"),
    )

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：只做「参与计算」里的开关项，
    // 页面上不铺开；这条是攻击力加成，乘在攻击力公式的图鉴一段。
    override val collections: List<String> = listOf(
        "攻击力提升5%，猪年生肖卡收集点≥72可激活",
    )

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「猪猪料理机结晶」（0x14900063）补，
    // 「嵌入真爱谱中，可以加强猪猪料理机的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "猪猪料理机结晶",
        image = "x14900063",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「减速」与「反弹」取自 CSV additional_info 的 🧊 / 🍮 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "一转后，子弹附带减速效果，减速1.5秒"),
        CardAttribute(title = "反弹", content = "子弹可以被反弹"),
        CardAttribute(title = "可过火", content = "后方子弹可以过火"),
    )

    override val notes: String = """
        ## 附加说明
        - 背面子弹**不受**食神谱加成
        - 背面子弹即使带上了减速效果，要变成火弹也只需要过一次火
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(HadesEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        fiveWaySlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SeaStarBackward
}
