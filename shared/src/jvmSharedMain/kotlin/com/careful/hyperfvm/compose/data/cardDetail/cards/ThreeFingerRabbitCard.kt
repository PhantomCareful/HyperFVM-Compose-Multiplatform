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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 三指兔：生肖卡（杂项类/连携类），CSV `card_data_4.csv` 的「三指兔」一行。
 *
 * 形态：三指兔 → 开罗三指兔（能量守恒）→ 胡夫三指兔（增加1次链接伤害）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击间隔」曲线，
 * 归入 [StatKind.AttackInterval]。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级（CSV 的 Lv1、Lv2 都是 54，照原值）；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；凭证一栏留空。
 * 也没有食神谱、图鉴与真爱结晶；CSV 的 `transfer_change` 写「无」，人话解释留空。
 * 附加说明照 CSV 的 🤔 小节完整保存进 [notes]。
 * 连携电击是固定 900 灰烬伤害、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
 */
internal object ThreeFingerRabbitCard : DefenseCard {

    override val id: String = "x11120860"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "三指兔",
            image = "x11120860",
            stage = CardStage.Base,
            ability = "与下一个不同行的三指兔之间形成纵向灵魂链接，路过链接的老鼠受到持续伤害",
        ),
        CardForm(
            name = "开罗三指兔",
            image = "x1112086e",
            stage = CardStage.First,
            ability = "能量守恒",
        ),
        CardForm(
            name = "胡夫三指兔",
            image = "x1112086f",
            stage = CardStage.Second,
            ability = "增加1次链接伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "350",
        cooldown = "技能可提升",
        category = "杂项类/连携类",
        energy = "225+/225/225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击间隔」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击间隔",
            kind = StatKind.AttackInterval,
            rows = listOf(
                StatRow(
                    label = "攻击间隔",
                    kind = StatKind.AttackInterval,
                    values = stars(
                        10.0, 9.5, 9.0, 8.5, 8.0, 7.5, 7.0, 6.5,
                        6.0, 5.5, 5.0, 4.5, 4.0, 3.5, 3.0, 2.5,
                        2.0,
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
            57.0, 54.0, 54.0, 51.0, 47.0, 42.0, 38.0, 33.0,
            25.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261710", "x12261720", "x12261730", "x12261740"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120860", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112086e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112086f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12261710", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261720", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261730", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12261740", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611206", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612206", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621206", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622206", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623206", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "追加一次900物理伤害，击杀灰烬"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 可竖向或斜向电击
        - 位于上方的三指兔可与下方最多2只三指兔形成链接，对空、陆鼠军造成900灰烬爆炸
        - 星级强化“攻击间隔”**（游戏内错标成“冷却间隔”）**，技能提升“冷却时间”
        ## 附附加说明
        - 若下方有多个三指兔，则二转的2道闪电会分开。不过要注意的是，只存在上方的三指兔的链接作用于下方的2只三指兔，而下方三指兔无法发出链接作用于上方的2只三指兔
        - 和电棍一致的是，电击的属性由在上方（同转职形态）的三指兔决定
        - 和电棍不一致的是，二转增加的一道链接会仅次于第一道链接放出，可以看做单次伤害1800，秒杀1级巨人鼠和罐头鼠，但无法攻击到鼹鼠，并不会像二转电棍那样间隔1s的电2次。并且可以电击到7路及自身所在格！但无法攻击到钻出后从左侧啃食的鼹鼠🙄
        - 老鼠受到减速效果时，总是几乎无法被三指兔电击到
        - 总结：高贵的玩具卡，高造价，低实用性，低性价比，而且还有bug，**总之不推荐**
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬伤害、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
