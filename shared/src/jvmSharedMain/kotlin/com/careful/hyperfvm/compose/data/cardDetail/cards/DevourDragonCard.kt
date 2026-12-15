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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 吞噬龙：生肖卡（杂项类/吞噬类），CSV `card_data_4.csv` 的「吞噬龙」一行。
 *
 * 形态：吞噬龙 → 幼年吞噬龙（啃咬死亡后爆炸）→ 成年吞噬龙（吞噬范围扩大）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「消化时间」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；凭证一栏留空。
 * `additional_info` 的附加说明带一张「🤢无法吞噬🤢」单列表格，Markdown 原文保留在 [notes]，
 * 小贴士弹层的 MarkdownText 按表格渲染；没有食神谱、图鉴与真爱结晶。
 * 吞噬类没有拐卡数据：不挂拐卡槽位，也不做攻击力计算。
 *
 * 相关卡片：二转形态成年吞噬龙是金卡混沌神使的合成材料（[relatedGoldenCard]）。
 */
internal object DevourDragonCard : DefenseCard {

    override val id: String = "x11122090"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "吞噬龙",
            image = "x11122090",
            stage = CardStage.Base,
            ability = "用大嘴吞噬周围的鼠军，然后消化掉",
        ),
        CardForm(
            name = "幼年吞噬龙",
            image = "x1112209e",
            stage = CardStage.First,
            ability = "啃咬死亡后爆炸",
        ),
        CardForm(
            name = "成年吞噬龙",
            image = "x1112209f",
            stage = CardStage.Second,
            ability = "吞噬范围扩大",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "杂项类/吞噬类",
        energy = "175",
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
                        38.0, 37.0, 36.0, 35.0, 33.0, 31.0, 29.0, 27.0,
                        25.0, 23.0, 21.0, 19.0, 17.0, 14.0, 11.0, 8.0,
                        5.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            35.0, 32.0, 29.0, 26.0, 23.0, 19.0, 15.0, 11.0,
            7.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12263210", "x12263220", "x12263230", "x12263240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122090", decompose = 8, exchange = 69),
            DecomposeEntry(image = "x1112209e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112209f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "x12263210", decompose = 4, exchange = 21),
            DecomposeEntry(image = "x12263220", decompose = 8, exchange = 42),
            DecomposeEntry(image = "x12263230", decompose = 16, exchange = 84),
            DecomposeEntry(image = "x12263240", decompose = 32, exchange = 168),
            DecomposeEntry(image = "x13611222", decompose = 12, exchange = 89),
            DecomposeEntry(image = "x13612222", decompose = 12, exchange = 89),
            DecomposeEntry(image = "x13621222", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13622222", decompose = 16, exchange = 108),
            DecomposeEntry(image = "x13623222", decompose = 16, exchange = 108),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，第二条带「一转后，」前缀，拆出阶段做标题。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "吸取范围", content = "自身右边第1格为中心3×3/3×3/5×5"),
        CardTrait(title = "一转", content = "死亡造成3×3灰烬伤害"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 吞咽+吸取动画约占3秒
        - 秒杀地面普通鼠军，对**精英鼠军**造成3000伤害
        - 不响应BOSS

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

    // 相关卡片：这张卡是「混沌神使」的原材料，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ChaosEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
