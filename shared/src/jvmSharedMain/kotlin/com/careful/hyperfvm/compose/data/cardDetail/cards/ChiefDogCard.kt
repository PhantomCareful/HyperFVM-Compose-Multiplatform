package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 酋长汪：生肖卡（炸弹II类/瞬爆型/D.冲撞型）。
 *
 * 形态：酋长汪（向正前方狂奔一整行，撞飞沿途上的陆地老鼠，boss 无效）→ 天使酋长汪（一转，
 * 对空中老鼠也有效）→ 金翼酋长汪（二转，最后 3 格留下持续伤害的毒气）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证。分解兑换的货币是
 * 「生肖宝珠」。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，附加说明的「二转毒气效果
 * 说明」小节保存在 [notes]。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object ChiefDogCard : DefenseCard {

    override val id: String = "x11120080"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "酋长汪",
            image = "x11120080",
            stage = CardStage.Base,
            ability = "向正前方狂奔一整行，撞飞沿途上的陆地老鼠（boss无效）",
        ),
        CardForm(
            name = "天使酋长汪",
            image = "x1112008e",
            stage = CardStage.First,
            ability = "对空中老鼠也有效",
        ),
        CardForm(
            name = "金翼酋长汪",
            image = "x1112008f",
            stage = CardStage.Second,
            ability = "最后3格留下持续伤害的毒气",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/D.冲撞型",
        energy = "325",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「冷却时间」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        46.0, 44.0, 42.0, 40.0, 38.0, 36.0, 34.0, 32.0,
                        30.0, 27.0, 24.0, 21.0, 18.0, 15.0, 12.0, 9.0,
                        6.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120080", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x1112008e", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112008f", decompose = 14, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611119", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612119", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621119", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622119", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623119", decompose = 3, exchange = 0),
        ),
    )

    // 没有转职凭证（卡片数据里是「无」）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "可对空"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 附加说明去掉标题里的 emoji，关键数值加粗强调，并补充第 6 列的毒气效果说明。
    override val notes: String = """
        ## 二转毒气效果说明
        - 毒气作用于卡片所在行**最右方3格**
        - 毒气分3大波，每波**3或2**小段；每段300伤害，单大波间隔1.2秒
        - 放在**（从左往右）**第1~5列造成3×3次毒气效果（累计300×3×3=2700）；放在第6列造成3×2次毒气效果（累计300×3×2=1800）；**放在第7~9列无毒气效果**
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
