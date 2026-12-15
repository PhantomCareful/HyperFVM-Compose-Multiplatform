package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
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
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 火盆：普通卡，平射增幅卡里的基础款，对应 CSV `card_data_1.csv` 的「火盆」一行。
 *
 * 三个形态：火盆 → 电子烤盘（体力增加 400%）→ 岩烧烤盘（威力增加 10%）。
 * 增幅倍率只有不转与二转两条曲线，一转只是把体力抬到 250，不改变倍率。
 *
 * `star_16` 在 CSV 里是 `0/0`，16 星就按 0 展示，不当缺数据吃掉；
 * 倍率超过 3.2 / 3.52 时游戏会强制改 0（见 [StatRow.cap]），Max / Ultra 未开放。
 */
internal object FirePotCard : DefenseCard {

    override val id: String = "x11190141"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "火盆",
            image = "x11190141",
            stage = CardStage.Base,
            ability = "穿过它的弹药都会提高伤害(冰弹除外)",
        ),
        CardForm(
            name = "电子烤盘",
            image = "x1119014e",
            stage = CardStage.First,
            ability = "体力增加400%",
        ),
        CardForm(
            name = "岩烧烤盘",
            image = "x1119014f",
            stage = CardStage.Second,
            ability = "威力增加10%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        // CSV 的 strength 只写两段（不转 / 二转），三形态的完整体力在 traits 里。
        health = "50/250/250",
        cooldown = "7",
        category = "增幅类/子弹类增幅/平射增幅",
        energy = "175",
        subCard = "中卡😭",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "增幅倍率(不转、二转)",
            kind = StatKind.Amplify,
            amplifierCategory = AmplifierCategory.Straight,
            rows = listOf(
                StatRow(
                    label = "不转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.5, 1.5, 1.6, 1.6, 1.7, 1.7, 1.8, 1.8, 1.9, 2.0,
                        2.2, 2.4, 2.6, 2.8, 3.0, 3.2, 3.4,
                    ),
                    cap = 3.2,
                ),
                StatRow(
                    label = "二转倍率",
                    kind = StatKind.Amplify,
                    values = stars(
                        1.65, 1.65, 1.76, 1.76, 1.87, 1.87, 1.98, 1.98, 2.09, 2.2,
                        2.42, 2.64, 2.86, 3.08, 3.3, 3.52, 3.74,
                    ),
                    cap = 3.52,
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    /** CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。 */
    override val skill: CardSkill = CardSkill.Unsupported

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "3000",
            totalPrice = "6000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611070", layer = "75"),
                TransferCertificatePiece(image = "x13612070", layer = "85"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "9000",
            totalPrice = "27000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621070", layer = "95"),
                TransferCertificatePiece(image = "x13622070", layer = "105"),
                TransferCertificatePiece(image = "x13623070", layer = "115"),
            ),
        ),
    )

    override val traits: List<CardTrait> = emptyList()

    // CSV 的 additional_info 里三条食神谱（上等 / 秘制 / 极品各一张），
    // 名字与加成都在分号分隔的原文里，卡图 id 用来反查弹层内容。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "麻辣烫", effect = "体力提升20%", image = "card_data_cookery_1_5"),
        CardCookery(name = "冷烤火鸡", effect = "冷却时间减少1秒", image = "card_data_cookery_2_7"),
        CardCookery(name = "毛血旺", effect = "增幅倍率提升0.1", image = "card_data_cookery_3_3"),
    )

    /** CSV 的 `additional_info` 里没有「图鉴」小节。 */
    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    // CSV 的 🤔附加说明 两条，按 Markdown 原样存：`**` 是粗体标记，「0🤯」的 emoji 照旧；
    // 标题行保留——弹层标题叫「小贴士」，正文里的小标题仍是「附加说明」。
    override val notes: String = """
        ## 附加说明
        - 火盆倍率大于**3.2/3.2/3.52**，会被强制修正为0🤯
        - 同行多个增幅时取最大为生效数值
        """.trimIndent()

    // 相关卡片：这张卡既是合成金卡「洛基神使」的原材料（反向入口用金卡的不转形态），
    // 也是融合卡「刺梨烧烤盘」初级融合的材料（二转岩烧烤盘）；
    // 写成 getter，金卡、融合卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(LokiEnvoyCard) +
            relatedFusionCard(CactusGrillCard, CardStage.FusionInitial)

    /**
     * 这张卡自己能被哪些拐增幅。
     *
     * 火盆是「拐」本身，CSV 里没有为它单独记白名单；等「各种数据」版块开始做增幅
     * 计算时，再按目标卡的 `star` / `additional_info` 反查哪些平射增幅卡能吃到它。
     */
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
