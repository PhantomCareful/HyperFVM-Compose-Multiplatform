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
import com.careful.hyperfvm.compose.data.cardDetail.spiritDragonTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 咖喱龙虾炮：普通卡（追踪类/群轰追踪），CSV `card_data_1.csv` 的「咖喱龙虾炮」一行。
 *
 * 形态：咖喱龙虾炮 → 麻辣龙虾炮 → 加农龙虾炮。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「一转攻击力」两条曲线分别对应不转与一转及后续形态；
 * `star_M` / `star_U` 没有数据。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证的价格与解锁层数照 CSV 原文，凭证图 id 取自 `card_desc.xml` 的同名道具
 * （咖喱龙虾炮(一转凭证A/B)、咖喱龙虾炮(二转凭证A/B/C)）。
 * 没有可展示的分解兑换数据。
 * 食神谱记在 [cookeries]。
 * 真爱结晶按 `card_desc.xml` 的「咖喱龙虾炮结晶」补，「嵌入真爱谱中，可以加强咖喱龙虾炮的攻击力」→
 * 攻击力 ×1.01~×1.5。
 * 「无需气泡」「减速」取自 CSV additional_info 的 🫧 / 🧊 小节。
 *
 * 售后服务：向最近的老鼠投掷龙虾球，落点造成 3×3 群体伤害、可对空
 * （[AttackRoutes.GroupBombardTracking]）；拐卡名单只有精灵龙一位
 * （[spiritDragonTrackingSlot]），塔利亚神使不增幅它；另挂全能槽。
 * 龙虾球不会被反弹，不挂反弹槽。
 */
internal object CurryLobsterCannonCard : DefenseCard {

    override val id: String = "x111301a0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "咖喱龙虾炮",
            image = "x111301a0",
            stage = CardStage.Base,
            ability = "向最近的老鼠投掷带有溅射伤害的龙虾球，海陆空全方位警备。可直接在海底生存",
        ),
        CardForm(
            name = "麻辣龙虾炮",
            image = "x111301ae",
            stage = CardStage.First,
            ability = "攻击力提升30%，附加减速效果",
        ),
        CardForm(
            name = "加农龙虾炮",
            image = "x111301af",
            stage = CardStage.Second,
            ability = "增加1发子弹，可在陆地使用",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "32",
        category = "追踪类/群轰追踪",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 大标题只写「攻击力」，两条曲线分别写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        70.0, 80.0, 100.0, 110.0, 130.0, 140.0, 160.0, 170.0,
                        190.0, 200.0, 220.0, 230.0, 250.0, 280.0, 310.0, 340.0,
                        390.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        91.0, 104.0, 130.0, 143.0, 169.0, 182.0, 208.0, 221.0,
                        247.0, 260.0, 286.0, 299.0, 325.0, 364.0, 403.0, 442.0,
                        507.0,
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
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12243810", "x12243820", "x12243830", "x12243840"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2500",
            totalPrice = "5000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611113", layer = "20"),
                TransferCertificatePiece(image = "x13612113", layer = "20"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "5500",
            totalPrice = "16500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621113", layer = "70"),
                TransferCertificatePiece(image = "x13622113", layer = "75"),
                TransferCertificatePiece(image = "x13623113", layer = "80"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change；「索敌方式」是群轰追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "一转", content = "炮弹附带减速效果，减速10秒"),
        CardTrait(title = "二转", content = "可在非海底携带"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成3×3群体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "海鲜大咖", effect = "攻击力提升20%", image = "card_data_cookery_3_29"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「咖喱龙虾炮结晶」（0x14900053）补，
    // 「嵌入真爱谱中，可以加强咖喱龙虾炮的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "咖喱龙虾炮结晶",
        image = "x14900053",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「无需气泡」「减速」取自 CSV additional_info 的 🫧 / 🧊 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "无需气泡", content = "卡片可直接在海底生存"),
        CardAttribute(title = "减速", content = "一转后，炮弹附带减速效果，减速10秒"),
    )

    override val notes: String = """
        ## 附加说明
        - **火箭猪** 和 **咖喱龙虾炮** 可用于双塔100卡爆击
    """.trimIndent()

    // 拐卡名单只有精灵龙（追踪增幅卡，不限形态），另挂全能槽；龙虾球不会被反弹。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spiritDragonTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroupBombardTracking
}
