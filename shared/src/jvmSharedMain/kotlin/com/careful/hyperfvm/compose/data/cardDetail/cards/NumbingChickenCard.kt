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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 椒麻靓仔鸡：普通卡（追踪类/特殊追踪），CSV `card_data_1.csv` 的「椒麻靓仔鸡」一行。
 *
 * 形态：椒麻靓仔鸡 → 酥麻靓仔鸡（攻击附加 3×3 溅射伤害）→ 变态辣仔鸡（麻辣电流 +1，攻击范围扩大）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * `card_data_1.csv` 没有分解字段、CSV 的 `transfer_certificate_info` 是「无」，
 * 分解与凭证两栏都留空（`card_desc.xml` 有一转 / 二转凭证道具图，但没有价格与解锁层数）；
 * 食神谱、图鉴与真爱结晶都没有。
 * 索敌细节（additional_info 第 3 条）提成「索敌方式」，附加说明只留前两条。
 *
 * 售后服务：CSV 的拐卡名单是「无」，没有专属拐卡；但战旗马的全能增幅仍然生效，
 * 所以只挂全能槽（[universalSlot]）。麻辣电流走特殊追踪路线（[AttackRoutes.SpecialTracking]），
 * 星级表的攻击力照常展示。
 */
internal object NumbingChickenCard : DefenseCard {

    override val id: String = "x11122940"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "椒麻靓仔鸡",
            image = "x11122940",
            stage = CardStage.Base,
            ability = "向周围发射1条麻辣电流，持续高强度伤害老鼠",
        ),
        CardForm(
            name = "酥麻靓仔鸡",
            image = "x1112294e",
            stage = CardStage.First,
            ability = "攻击附加3×3溅射伤害",
        ),
        CardForm(
            name = "变态辣仔鸡",
            image = "x1112294f",
            stage = CardStage.Second,
            ability = "麻辣电流+1，攻击范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/特殊追踪",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击力」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        55.0, 65.0, 75.0, 90.0, 115.0, 140.0, 165.0, 190.0, 230.0,
                        270.0, 310.0, 350.0, 410.0, 470.0, 550.0, 630.0, 730.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；技能书是 skill_image_id_1..4。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.4, 1.35, 1.3, 1.25, 1.2, 1.15, 1.1, 1.05,
            1.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0710", "x122a0720", "x122a0730", "x122a0740"),
    )

    // 这张卡只在 card_data_1.csv 里出现，该表没有 decompose_* / get_* 字段，没有可展示的分解数据。
    override val decompose: CardDecompose? = null

    // CSV 的 transfer_certificate_info 是「无」：card_desc.xml 有一转 / 二转凭证道具图，但没有价格与解锁层数。
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；索敌细节取自 additional_info 第 3 条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击范围", content = "3×3/3×3/5×5"),
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "一转", content = "子弹附加3×3范围30%溅射（无灰烬）"),
        CardTrait(
            title = "索敌方式",
            content = "索敌 **攻击范围** 内最近的1/1/2只目标（优先级：BOSS＞精英鼠>非精英鼠）造成4次电击，间隔1秒，休息 **攻击间隔** 秒后再次攻击",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 仅攻击陆军
        - 击杀灰烬
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.SpecialTracking
}
