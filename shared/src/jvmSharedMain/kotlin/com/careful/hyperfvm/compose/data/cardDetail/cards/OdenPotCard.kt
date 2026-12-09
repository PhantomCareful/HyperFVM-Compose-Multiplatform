package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spraySlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 关东煮喷锅：普通卡（喷壶类/咖啡喷壶类），CSV `card_data_1.csv` 的「关东煮喷锅」一行。
 *
 * 形态：关东煮喷锅 → 福袋关东煮喷锅 → 海鲜关东煮喷锅。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图从 `card_desc.xml` 反查
 * （一转 55/55 层对应 A/B 两件，二转 90/90/90 层对应 A/B/C 三件）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （不转 / 一转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据；没有真爱结晶。
 * 食神谱「关东煮」攻击力 +10%。
 * 没有对应金卡，也没有融合卡。
 *
 * 售后服务：向三个方向喷出有贯穿效果的气体，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使都只增幅「本行」的咖啡喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏），挂喷壶与全能两个槽位；
 * 喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object OdenPotCard : DefenseCard {

    override val id: String = "x111310c0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "关东煮喷锅",
            image = "x111310c0",
            stage = CardStage.Base,
            ability = "向3个方向喷出有贯穿效果的气体",
        ),
        CardForm(
            name = "福袋关东煮喷锅",
            image = "x111310ce",
            stage = CardStage.First,
            ability = "攻击力提升",
        ),
        CardForm(
            name = "海鲜关东煮喷锅",
            image = "x111310cf",
            stage = CardStage.Second,
            ability = "攻击范围扩大至1行1列",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "咖啡喷壶类",
        energy = "150",
        subCard = "中卡😭/好卡😀/好卡😀",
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
                        10.0, 12.0, 14.0, 16.0, 18.0, 20.0, 22.0, 26.0, 32.0,
                        40.0, 55.0, 70.0, 85.0, 100.0, 115.0, 130.0, 145.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        12.0, 15.0, 17.0, 20.0, 22.0, 25.0, 27.0, 32.0, 40.0,
                        50.0, 68.0, 87.0, 106.0, 125.0, 143.0, 162.0, 181.0,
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
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12211610", "x12211620", "x12211630", "x12211640"),
    )

    override val decompose: CardDecompose? = null

    // 凭证：CSV 的 transfer_certificate_info；图 id 取自 card_desc.xml 的同名道具。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3000",
            totalPrice = "6000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611255", layer = "55"),
                TransferCertificatePiece(image = "x13612255", layer = "55"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "8000",
            totalPrice = "24000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621255", layer = "90"),
                TransferCertificatePiece(image = "x13622255", layer = "90"),
                TransferCertificatePiece(image = "x13623255", layer = "90"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "前方、上方、下方各4格/二转一行一列"),
        CardTrait(title = "自身格", content = "3/3/1倍伤害"),
        CardTrait(title = "一转", content = "变为白天卡"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "关东煮", effect = "攻击力提升10%", image = "card_data_cookery_3_6"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 小节；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 附加说明
        - 可以攻击到幽灵鼠和非主流鼠，无法攻击到蛤蜊鼠
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(spraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
