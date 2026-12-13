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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 仙笛马：生肖卡（追踪类/专注追踪），CSV `card_data_4.csv` 的「仙笛马」一行。
 *
 * 形态：仙笛马 → 悠扬仙笛马 → 天籁仙笛马；在格子上悬浮吹奏仙乐，
 * 引导小飞马攻击精英鼠军，一转痛击 BOSS，二转小飞马 +3。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击力」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 技能名按 CSV 的 `skill` / `skill_detail` 写「攻击间隔」：四本技能书的描述写的是
 * 「[准备时间]」（等级越高准备时间越短），与 CSV 冲突，按 CSV 展示。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张表的数据全是 0。
 * 食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：CSV 的拐卡名单是「无」，没有专属拐卡；但战旗马的全能增幅仍然生效，
 * 所以只挂全能槽（[universalSlot]）。飞马仍走攻击路线（[AttackRoutes.FocusTracking]），
 * 星级表的攻击力照常展示。
 */
internal object FluteHorseCard : DefenseCard {

    override val id: String = "x11122900"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "仙笛马",
            image = "x11122900",
            stage = CardStage.Base,
            ability = "在格子上悬浮吹奏仙乐，引导3只小飞马攻击精英鼠军",
        ),
        CardForm(
            name = "悠扬仙笛马",
            image = "x1112290e",
            stage = CardStage.First,
            ability = "可对BOSS造成痛击",
        ),
        CardForm(
            name = "天籁仙笛马",
            image = "x1112290f",
            stage = CardStage.Second,
            ability = "小飞马数量+3",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/专注追踪",
        energy = "335",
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
                        120.0, 130.0, 140.0, 160.0, 180.0, 200.0, 240.0, 300.0,
                        360.0, 420.0, 480.0, 600.0, 720.0, 850.0, 980.0, 1110.0,
                        1240.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            15.0, 14.1, 13.2, 12.3, 10.8, 9.3, 7.8, 6.3,
            4.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0310", "x122a0320", "x122a0330", "x122a0340"),
    )

    // 分解兑换：CSV 的 decompose_* / get_* 全部为 0，仍按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122900", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112290e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112290f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0310", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0320", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0330", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0340", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611333", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612333", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621333", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622333", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623333", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；索敌优先级取自 additional_info 的 🤔 小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/3/6"),
        CardTrait(title = "一转", content = "对BOSS造成2.1倍伤害"),
        CardTrait(title = "召唤", content = "每 **攻击间隔÷3** 秒召唤1/1/2只飞马，集满3/3/6只后飞出攻击全屏鼠军"),
        CardTrait(title = "索敌方式", content = "优先攻击BOSS，后优先攻击最高血量的鼠军"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 不占格子
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FocusTracking
}
