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
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.fixedPathSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 灯影花糕：普通卡（直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类），
 * CSV `card_data_1.csv` 的「灯影花糕」一行。
 *
 * 形态：灯影花糕 → 初见灯影花糕 → 梦境灯影花糕。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「二转」两条攻击力行分别对应不转与二转形态（一转没有单独的曲线）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶留空；也没有食神谱与图鉴。
 *
 * 售后服务：魂虫沿固定轨迹攻击（[AttackRoutes.FixedPath]），
 * CSV 的拐卡名单是「固定轨迹增幅卡」，挂固定轨迹槽（[fixedPathSlot]，
 * 音盒马 / 浮生茶 / 阿斯特神使三张任选）与全能槽（战旗马）；
 * 不可过火、不可反弹，不挂反弹槽。
 */
internal object LanternCakeCard : DefenseCard {

    override val id: String = "x11122880"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "灯影花糕",
            image = "x11122880",
            stage = CardStage.Base,
            ability = "召唤魂虫沿固定轨迹攻击鼠军，命中魂系老鼠可使其现形",
        ),
        CardForm(
            name = "初见灯影花糕",
            image = "x1112288e",
            stage = CardStage.First,
            ability = "场上卡片≥10时，额外增加1条轨迹",
        ),
        CardForm(
            name = "梦境灯影花糕",
            image = "x1112288f",
            stage = CardStage.Second,
            ability = "攻击力大幅提高，横向子弹+1",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 68.0, 76.0, 88.0, 100.0, 120.0, 140.0, 160.0,
                        200.0, 240.0, 320.0, 400.0, 520.0, 640.0, 800.0, 960.0,
                        1200.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        78.0, 88.0, 98.0, 114.0, 130.0, 156.0, 182.0, 208.0,
                        260.0, 312.0, 416.0, 520.0, 676.0, 832.0, 1040.0, 1248.0,
                        1560.0,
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
            3.5, 3.45, 3.4, 3.35, 3.3, 3.2, 3.1, 3.0,
            2.8,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0110", "x122a0120", "x122a0130", "x122a0140"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4500",
            totalPrice = "9000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611331", layer = "90"),
                TransferCertificatePiece(image = "x13612331", layer = "90"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "8500",
            totalPrice = "25500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621331", layer = "130"),
                TransferCertificatePiece(image = "x13622331", layer = "130"),
                TransferCertificatePiece(image = "x13623331", layer = "130"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，子弹数量与一转竖向子弹各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1/1/2"),
        CardTrait(
            title = "一转",
            content = "在场10只后，场上攻击力最高的1个灯影花糕每5秒在右上方召唤1发竖向子弹攻击8~9列",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 子弹方向
        - 子弹从场地左右两边对向飞出，攻击沿途上中下3行陆军；中路受击2/2/4次，上下路受击1/1/2次；**15次攻击可破鬼火**
        ## 附加说明
        - **可穿岩浆**
        - 无论有无鼠军都会定间隔一直攻击
        - 无法攻击未显形的幽灵鼠、非主流鼠
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡神农氏神使的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ShennongEnvoyCard)

    // 拐卡名单是「固定轨迹增幅卡」：走固定轨迹路线，挂固定轨迹槽与全能槽；
    // 不可过火、不可反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
