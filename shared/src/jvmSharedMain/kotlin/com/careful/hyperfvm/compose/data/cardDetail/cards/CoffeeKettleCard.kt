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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spraySlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 咖啡喷壶：普通卡（喷壶类/咖啡喷壶类），CSV `card_data_1.csv` 的「咖啡喷壶」一行。
 *
 * 形态：咖啡喷壶 → 香醇咖啡喷壶 → 红温咖啡喷壶。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图从 `card_desc.xml` 反查
 * （一转 15/20 层对应 A/B 两件，二转 60/60/60 层对应 A/B/C 三件）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （不转 / 一转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据；没有真爱结晶。
 * CSV 的 `additional_info` 只有 🤔 附加说明，没有食神谱。
 * CSV 的 `corresponding_fusion_card_name` 是「喷壶耗油双菇」「喷壶咖啡杯」「红温旋转咖啡壶」，
 * 二转形态红温咖啡喷壶参与这三张融合卡；已重制的喷壶耗油双菇与机枪咖啡杯
 * 通过「相关卡片」互跳（[HotdogMushroomCard] / [MachineGunCoffeeCupCard] 的深度融合），
 * 红温旋转咖啡壶还没迁。
 *
 * 售后服务：喷出有贯穿效果的气体，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使都只增幅「本行」的咖啡喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏），挂喷壶与全能两个槽位；
 * 喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object CoffeeKettleCard : DefenseCard {

    override val id: String = "x11131070"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "咖啡喷壶",
            image = "x11131070",
            stage = CardStage.Base,
            ability = "喷出有贯穿效果的气体",
        ),
        CardForm(
            name = "香醇咖啡喷壶",
            image = "x1113107e",
            stage = CardStage.First,
            ability = "攻击力提升",
        ),
        CardForm(
            name = "红温咖啡喷壶",
            image = "x1113107f",
            stage = CardStage.Second,
            ability = "攻击范围扩大至1行",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "咖啡喷壶类",
        energy = "75",
        subCard = "差卡😡/好卡😀/好卡😀",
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
                        13.0, 15.0, 18.0, 20.0, 23.0, 26.0, 28.0, 33.0, 41.0,
                        52.0, 71.0, 91.0, 110.0, 130.0, 149.0, 169.0, 188.0,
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
        costImages = listOf("x12210510", "x12210520", "x12210530", "x12210540"),
    )

    override val decompose: CardDecompose? = null

    // 凭证：CSV 的 transfer_certificate_info；图 id 取自 card_desc.xml 的同名道具。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "850",
            totalPrice = "1700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611256", layer = "15"),
                TransferCertificatePiece(image = "x13612256", layer = "20"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2800",
            totalPrice = "8400",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621256", layer = "60"),
                TransferCertificatePiece(image = "x13622256", layer = "60"),
                TransferCertificatePiece(image = "x13623256", layer = "60"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "4/4/9格"),
        CardTrait(title = "一转", content = "变为白天卡"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 小节；没有食神谱。
    override val notes: String = """
        ## 附加说明
        - 可以攻击到幽灵鼠和非主流鼠，无法攻击到蛤蜊鼠
    """.trimIndent()

    // 相关卡片：二转形态红温咖啡喷壶参与融合卡热狗耗油双菇与机枪咖啡杯的深度融合
    // （CSV 的 corresponding_fusion_card_name）；红温旋转咖啡壶还没迁。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(HotdogMushroomCard, CardStage.FusionDeep) +
            relatedFusionCard(MachineGunCoffeeCupCard, CardStage.FusionDeep)

    override val amplifierSlots: List<AmplifierSlot> = listOf(spraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
