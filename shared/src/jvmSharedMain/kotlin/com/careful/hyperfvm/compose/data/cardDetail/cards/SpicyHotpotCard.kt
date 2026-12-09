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
 * 麻辣香锅：普通卡（喷壶类/咖啡喷壶类），CSV `card_data_1.csv` 的「麻辣香锅」一行。
 *
 * 形态：麻辣香锅 → 孜然羊肉锅 → 酱香鱿鱼锅。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图从 `card_desc.xml` 反查
 * （一转 60/70 层对应 A/B 两件，二转 80/90/100 层对应 A/B/C 三件）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），两行攻击力
 * （不转 / 一转）；`star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级。
 * 没有可展示的分解兑换数据。
 * 食神谱「老北京涮锅」攻击力 +10%。
 * 真爱结晶按 `card_desc.xml` 的「麻辣香锅结晶」（0x14900018）补，
 * 「嵌入真爱谱中，可以加强麻辣香锅的攻击力」→ 攻击力 ×1.01~×1.5。
 * CSV 的 `corresponding_fusion_card_name` 是「酱香锅烤栗子」（x11700040），
 * 这张融合卡还没迁，迁完再补「相关卡片」。
 *
 * 售后服务：蓄力后向前方区域喷出火焰墙，吃喷壶增幅（[AttackRoutes.SprayLine]）。
 * CSV 的拐卡名单是「喷壶增幅卡」：魔杖蛇与塔拉萨神使都只增幅「本行」的咖啡喷壶类
 * （塔拉萨终转放 4 张卡后变为全屏），挂喷壶与全能两个槽位；
 * 喷射物不是子弹，不挂平射 / 投掷 / 反弹槽。
 */
internal object SpicyHotpotCard : DefenseCard {

    override val id: String = "x11130250"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "麻辣香锅",
            image = "x11130250",
            stage = CardStage.Base,
            ability = "蓄力后向前方区域喷出火焰墙",
        ),
        CardForm(
            name = "孜然羊肉锅",
            image = "x1113025e",
            stage = CardStage.First,
            ability = "威力提高15%",
        ),
        CardForm(
            name = "酱香鱿鱼锅",
            image = "x1113025f",
            stage = CardStage.Second,
            ability = "攻击范围3x5格",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "30",
        category = "咖啡喷壶类",
        energy = "300/325/375",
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
                        14.0, 16.0, 18.0, 20.0, 26.0, 32.0, 36.0, 44.0, 52.0,
                        60.0, 70.0, 84.0, 96.0, 110.0, 124.0, 138.0, 152.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        16.0, 18.0, 20.0, 23.0, 29.0, 36.0, 41.0, 50.0, 59.0,
                        69.0, 80.0, 96.0, 110.0, 126.0, 142.0, 158.0, 174.0,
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
            5.0, 4.8, 4.6, 4.4, 4.2, 4.0, 3.8, 3.6,
            3.4,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12240510", "x12240520", "x12240530", "x12240540"),
    )

    override val decompose: CardDecompose? = null

    // 凭证：CSV 的 transfer_certificate_info；图 id 取自 card_desc.xml 的同名道具。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "4000",
            totalPrice = "8000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611066", layer = "60"),
                TransferCertificatePiece(image = "x13612066", layer = "70"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "10000",
            totalPrice = "30000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621066", layer = "80"),
                TransferCertificatePiece(image = "x13622066", layer = "90"),
                TransferCertificatePiece(image = "x13623066", layer = "100"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，攻击距离与攻击范围各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击距离", content = "4/4/5"),
        CardTrait(title = "攻击范围", content = "4×3/4×3/5×3"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "老北京涮锅", effect = "攻击力提升10%", image = "card_data_cookery_3_16"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「麻辣香锅结晶」（0x14900018）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "麻辣香锅结晶",
        image = "x14900018",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明取自 CSV 的 🤔 小节；食神谱已记在 [cookeries]。
    override val notes: String = """
        ## 附加说明
        - 火焰伤害次数不稳定，一般情况下为5次
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = listOf(spraySlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SprayLine
}
