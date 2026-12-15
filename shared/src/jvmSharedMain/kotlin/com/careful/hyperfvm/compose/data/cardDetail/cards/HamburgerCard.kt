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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 汉堡包：普通卡（杂项类/吞噬类），CSV `card_data_1.csv` 的「汉堡包」一行。
 *
 * 形态：汉堡包 → 天椒双层堡（吞噬前方 3 格范围内部分老鼠）→ 牛肉双黑汉堡（消化后释放 5×5 范围毒气）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「消化时间」曲线。
 * CSV 的 `skill` 写「该防御卡不支持技能」，技能表留空。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 食神谱「美食豪华套餐」记在 [cookeries]；`additional_info` 的附加说明照抄进 [notes]。
 * 吞噬类没有拐卡数据：不挂拐卡槽位，也不做攻击力计算。
 */
internal object HamburgerCard : DefenseCard {

    override val id: String = "x111300f0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "汉堡包",
            image = "x111300f0",
            stage = CardStage.Base,
            ability = "每次攻击后，都要消化一会",
        ),
        CardForm(
            name = "天椒双层堡",
            image = "x1112254e",
            stage = CardStage.First,
            ability = "吞噬前方3格范围内部分老鼠",
        ),
        CardForm(
            name = "牛肉双黑汉堡",
            image = "x1112254f",
            stage = CardStage.Second,
            ability = "消化后释放5*5范围毒气",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "杂项类/吞噬类",
        energy = "150",
        subCard = "中卡😭/好卡😀/好卡😀",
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
                        40.0, 39.0, 38.0, 37.0, 35.0, 33.0, 31.0, 28.0,
                        25.0, 22.0, 18.0, 14.0, 10.0, 6.0, 4.0, 2.0,
                        1.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    /** CSV 的 `skill` 写「该防御卡不支持技能」，技能表留空。 */
    override val skill: CardSkill = CardSkill.Unsupported

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    // 转职凭证：凭证图从 card_desc.xml 反查，层数照 CSV 的「解锁层数」。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1200",
            totalPrice = "2400",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611284", layer = "35"),
                TransferCertificatePiece(image = "x13612284", layer = "40"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "5000",
            totalPrice = "15000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621284", layer = "45"),
                TransferCertificatePiece(image = "x13622284", layer = "50"),
                TransferCertificatePiece(image = "x13623284", layer = "55"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change，两条都按阶段拆出标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "吞噬本格+前3格（无法作用于BOSS）"),
        CardTrait(title = "二转", content = "消化完释放5×5范围5次30伤害的毒气（0.5秒一次，持续2.5秒）"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "美食豪华套餐", effect = "体力提升40%", image = "card_data_cookery_1_3"),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 对老鼠固定造成900伤害
        - 在开局至其 **消化时间** 后才会发起攻击
        - 无论有没有咬到老鼠都会进入消化状态
        - 对巨型鼠和部分BOSS固定造成200伤害

        |🤢无法吞噬🤢|
        |:----:|
        |(神风/深渊)幽灵鼠|
        |(僵尸)非主流鼠|
        |垃圾车鼠|
        |魔术师鼠|
        |榛子炮鼠|
        |地雷车鼠|
        |水潜艇鼠|
        |（僵尸）打手/拳皇潜艇鼠|
        |（僵尸）投冰车鼠|
        |（变异）特洛伊木马|
        |火力铲车|
        |越野车鼠|
        |迷雾鼠|
    """.trimIndent()

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
