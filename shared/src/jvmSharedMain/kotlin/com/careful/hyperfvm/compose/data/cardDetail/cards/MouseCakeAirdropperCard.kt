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
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 鼠鼠蛋糕空投器：普通卡（追踪类/特殊追踪），CSV `card_data_1.csv` 的「鼠鼠蛋糕空投器」一行。
 *
 * 形态：鼠鼠蛋糕空投器 → 喵博士蛋糕空投器（蛋糕炸弹 +1，几率眩晕）；
 * CSV 的二转写的是「暂未开放」，只记两个形态（与麦芽糖同一处理）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「冷却时间」曲线；
 * 这张卡不支持技能（[CardSkill.Unsupported]），也不发攻击力，不走攻击路线、拐槽留空。
 * `card_data_1.csv` 没有分解字段、CSV 的 `transfer_certificate_info` 是「无」，
 * 分解与凭证两栏都留空（`card_desc.xml` 有一转凭证道具图，但没有价格与解锁层数）。
 * CSV `category` 括号里的补充说明拆成「索敌方式」的人话解释，附加说明里的「攻击间隔」也并进人话解释。
 * 没有食神谱、图鉴与真爱结晶。
 */
internal object MouseCakeAirdropperCard : DefenseCard {

    override val id: String = "x11120280"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "鼠鼠蛋糕空投器",
            image = "x11120280",
            stage = CardStage.Base,
            ability = "召唤十周年蛋糕炸弹，轰炸鼠兵",
        ),
        CardForm(
            name = "喵博士蛋糕空投器",
            image = "x1112028e",
            stage = CardStage.First,
            ability = "蛋糕炸弹+1，几率眩晕",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "追踪类/特殊追踪",
        energy = "235",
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
                        59.0, 58.0, 57.0, 56.0, 55.0, 54.0, 53.0, 51.0, 48.0,
                        45.0, 41.0, 37.0, 33.0, 29.0, 25.0, 20.0, 15.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    // 这张卡只在 card_data_1.csv 里出现，该表没有 decompose_* / get_* 字段，没有可展示的分解数据。
    override val decompose: CardDecompose? = null

    // CSV 的 transfer_certificate_info 是「无」：card_desc.xml 有一转凭证道具图，但没有价格与解锁层数。
    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」取自 category 括号里的补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "攻击波数", content = "3"),
        CardTrait(title = "单波子弹数量", content = "1/2"),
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
