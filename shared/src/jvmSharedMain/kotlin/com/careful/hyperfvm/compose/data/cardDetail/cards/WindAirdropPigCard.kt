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
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 风力空投猪：生肖卡（追踪类/特殊追踪），CSV `card_data_4.csv` 的「风力空投猪」一行。
 *
 * 形态：风力空投猪 → 导弹空投猪（空投兵数量增加 1 个）→ 涡轮空投猪（召唤 4 批空投兵）；
 * 召唤空投兵后消失。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「冷却时间」曲线；
 * 这张卡不支持技能（[CardSkill.Unsupported]），也不发攻击力，不走攻击路线、拐槽留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；技能书图在 CSV 里是占位符
 * `card_data_x`，照录。这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * CSV `category` 括号里的补充说明拆成「索敌方式」的人话解释，附加说明里的「攻击间隔」也并进人话解释。
 * 没有食神谱、图鉴与真爱结晶。
 */
internal object WindAirdropPigCard : DefenseCard {

    override val id: String = "x11120140"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "风力空投猪",
            image = "x11120140",
            stage = CardStage.Base,
            ability = "召唤3批强大的猪猪空投兵后消失",
        ),
        CardForm(
            name = "导弹空投猪",
            image = "x1112014e",
            stage = CardStage.First,
            ability = "空投兵数量增加1个",
        ),
        CardForm(
            name = "涡轮空投猪",
            image = "x1112014f",
            stage = CardStage.Second,
            ability = "召唤4批空投兵",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "追踪类/特殊追踪",
        energy = "275",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「冷却时间」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        60.0, 58.0, 56.0, 54.0, 52.0, 50.0, 48.0, 45.0, 42.0,
                        39.0, 36.0, 33.0, 30.0, 27.0, 24.0, 21.0, 17.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需；技能书图是占位符照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120140", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x1112014e", decompose = 32, exchange = 0),
            DecomposeEntry(image = "x1112014f", decompose = 80, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611126", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13612126", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x13621126", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13622126", decompose = 16, exchange = 48),
            DecomposeEntry(image = "x13623126", decompose = 16, exchange = 48),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」取自 category 括号里的补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击波数", content = "3/3/4"),
        CardTrait(title = "单波子弹数量", content = "2/3/3"),
        CardTrait(title = "攻击间隔", content = "5秒"),
        CardTrait(
            title = "索敌方式",
            content = "全屏索敌单个目标，对单格范围造成900灰烬伤害，可对空，子弹发射完毕后消失",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力、不参与攻击力计算，拐槽留空。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
