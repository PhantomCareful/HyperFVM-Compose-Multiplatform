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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.RotatingKettleStarTableWarning
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.rotatingSpraySlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 旋转咖啡喷壶：普通卡（喷壶类/旋转喷壶类），CSV `card_data_1.csv` 的「旋转咖啡喷壶」一行。
 *
 * 形态：旋转咖啡喷壶 → 节能旋转咖啡壶 → 原子咖啡壶；不转形态必须放在咖啡喷壶上当底座。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （不转 / 一转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * 与另外 5 张旋转喷壶类不同，这张卡提升「冷却时间」而不是攻击间隔
 * （攻击间隔固定 2.1 秒，记在 [traits] 里）。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图从 `card_desc.xml` 反查
 * （一转 35/40 层对应 A/B 两件，二转 55/60/65 层对应 A/B/C 三件）。
 * 没有可展示的分解兑换数据；真爱结晶按 `card_desc.xml` 的「旋转喷壶结晶」补。
 * CSV 的附加说明是一轮总伤害口径，写在 [starTableWarning]；
 * `corresponding_golden_card_name` 是「波塞冬神使」，`corresponding_fusion_card_name`
 * 的「红温旋转咖啡壶」还没迁，相关卡片只列金卡。
 *
 * 售后服务：向周边喷出攻击气体，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使只增幅「本行」的旋转喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏）；加速榨汁机同样只认旋转喷壶类（不认咖啡喷壶类），
 * 三张都挂喷壶槽，另挂全能槽；喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object RotatingCoffeeKettleCard : DefenseCard {

    override val id: String = "x11931060"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "旋转咖啡喷壶",
            image = "x11931060",
            stage = CardStage.Base,
            ability = "连续快速向周边喷出攻击气体(需要放在咖啡喷壶上)",
        ),
        CardForm(
            name = "节能旋转咖啡壶",
            image = "x1193106e",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "原子咖啡壶",
            image = "x1193106f",
            stage = CardStage.Second,
            ability = "攻击范围扩大到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "旋转喷壶类",
        energy = "150+/150/150",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，两行攻击力（不转在前、一转在后）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        20.0, 24.0, 28.0, 32.0, 36.0, 40.0, 44.0, 48.0, 54.0,
                        60.0, 80.0, 100.0, 120.0, 140.0, 160.0, 180.0, 200.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        60.0, 64.0, 68.0, 72.0, 76.0, 80.0, 84.0, 88.0, 94.0,
                        100.0, 120.0, 140.0, 160.0, 180.0, 200.0, 220.0, 240.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；提升的是冷却时间。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 47.0, 44.0, 41.0, 37.0, 33.0, 29.0, 24.0,
            19.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12220210", "x12220220", "x12220230", "x12220240"),
    )

    override val decompose: CardDecompose? = null

    // 凭证：CSV 的 transfer_certificate_info；图 id 取自 card_desc.xml 的同名道具。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611033", layer = "35"),
                TransferCertificatePiece(image = "x13612033", layer = "40"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3500",
            totalPrice = "10500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621033", layer = "55"),
                TransferCertificatePiece(image = "x13622033", layer = "60"),
                TransferCertificatePiece(image = "x13623033", layer = "65"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change；攻击间隔是固定值，不随技能变化。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击间隔", content = "2.1秒"),
        CardTrait(title = "攻击范围", content = "3×3/3×3/5×5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「旋转喷壶结晶」（0x14900016）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "旋转喷壶结晶",
        image = "x14900016",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 卡片属性：CSV additional_info 的「需要底座」小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "需要底座", content = "以咖啡喷壶、关东煮喷锅、焦油喷壶为底座"),
    )

    override val notes: String = ""

    // 星级表提醒：CSV 附加说明的一轮总伤害口径，插在「星级数据」标题与表格之间。
    override val starTableWarning: String = RotatingKettleStarTableWarning

    // 相关卡片：CSV 的 corresponding_golden_card_name 是「波塞冬神使」，反向入口用金卡的
    // 不转形态；corresponding_fusion_card_name 的「红温旋转咖啡壶」还没迁，暂时只列金卡。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(PoseidonEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(rotatingSpraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
