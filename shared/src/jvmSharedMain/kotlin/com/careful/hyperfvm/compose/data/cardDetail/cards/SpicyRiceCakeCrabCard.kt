package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 香辣年糕蟹：普通卡（杂项类/吞噬类），CSV `card_data_1.csv` 的「香辣年糕蟹」一行。
 *
 * 形态：香辣年糕蟹 → 中辣年糕蟹（吞噬空军数量提升）→ 厨神年糕蟹（吞噬范围和数量提升）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「消化时间」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * `transfer_change` 的两条是吸取范围与吞噬数量，照抄进 [traits]；
 * 没有食神谱、图鉴与真爱结晶。
 * `additional_info` 的附加说明带一张「🤢无法吞噬🤢」单列表格，Markdown 原文保留在 [notes]，
 * 小贴士弹层的 MarkdownText 按表格渲染。
 * 吞噬类没有拐卡数据：不挂拐卡槽位，也不做攻击力计算。
 *
 * 相关卡片：二转形态厨神年糕蟹是金卡混沌神使的合成材料（[relatedGoldenCard]）。
 */
internal object SpicyRiceCakeCrabCard : DefenseCard {

    override val id: String = "x11122220"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "香辣年糕蟹",
            image = "x11122220",
            stage = CardStage.Base,
            ability = "挥舞蟹钳协助蟹颚吞噬周围空中鼠军最多3只空军，然后消化掉。也可吞噬本行太空悬浮粒",
        ),
        CardForm(
            name = "中辣年糕蟹",
            image = "x1112222e",
            stage = CardStage.First,
            ability = "吞噬空军数量提升",
        ),
        CardForm(
            name = "厨神年糕蟹",
            image = "x1112222f",
            stage = CardStage.Second,
            ability = "吞噬范围和数量提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "杂项类/吞噬类",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「消化时间」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "消化时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "消化时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        40.0, 39.0, 38.0, 37.0, 35.0, 33.0, 31.0, 29.0,
                        27.0, 25.0, 23.0, 20.0, 17.0, 14.0, 11.0, 8.0,
                        5.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            50.0, 48.0, 45.0, 42.0, 38.0, 34.0, 30.0, 25.0,
            20.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12264410", "x12264420", "x12264430", "x12264440"),
    )

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    // 转职凭证：凭证图从 card_desc.xml 反查，层数照 CSV 的「解锁层数」。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2000",
            totalPrice = "4000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611233", layer = "75"),
                TransferCertificatePiece(image = "x13612233", layer = "75"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "5000",
            totalPrice = "15000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621233", layer = "105"),
                TransferCertificatePiece(image = "x13622233", layer = "105"),
                TransferCertificatePiece(image = "x13623233", layer = "105"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，两条是吸取范围与吞噬数量。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "吸取范围", content = "自身右边第1/1/2格为中心3×3/3×3/5×5"),
        CardTrait(title = "吞噬数量", content = "3/4/5"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 只可吞噬自身所在行的悬浮粒
        - 吸食过悬浮粒后可被微波炉爆弹引爆产生3×3范围4000灰烬伤害，自爆后消失

        |🤢无法吞噬🤢|
        |:----:|
        |神风滑翔鼠|
        |（雷城）空中航母|
        |水下潜艇|
        |（变异）沙漠热气球鼠|
        |（僵尸）雪山气球鼠|
        |各种空中BOSS|
    """.trimIndent()

    // 相关卡片：这张卡是「混沌神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ChaosEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
