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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 艾草粑粑：普通卡，反弹类，CSV `card_data_1.csv` 的「艾草粑粑」一行。
 *
 * CSV 的 base_info 里一转、二转都写着「暂未开放」，所以只有「艾草粑粑」一个形态。
 * 星级表只有一条附加伤害曲线（固定加值，落在攻击力公式外层的「反弹」一项）。
 * `transfer_certificate_info` 是「无」，没有转职凭证；也没有 `decompose_*` 列，分解兑换不展示。
 * 技能是冷却时间（16 秒 → 7 秒），技能书图 id 取自 `skill_image_id_*`。
 * 劝退提示单独放在基本资料顶部的警告卡，附加伤害公式留在小贴士。
 */
internal object MugwortCakeCard : DefenseCard {

    override val id: String = "x111911e0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "艾草粑粑",
            image = "x111911e0",
            stage = CardStage.Base,
            ability = "反弹大部分直线类子弹，并附加伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        // CSV 原文「技能可提升」，冷却时间看技能表的 Lv0~Lv8。
        cooldown = "技能可提升",
        category = "反弹类",
        energy = "95",
        subCard = "差卡😡",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "反弹增伤",
            kind = StatKind.Rebound,
            amplifierCategory = AmplifierCategory.Rebound,
            rows = listOf(
                StatRow(
                    label = "反弹增伤",
                    kind = StatKind.Rebound,
                    values = stars(
                        3.0, 3.0, 4.0, 4.0, 5.0, 5.0, 6.0, 6.0,
                        7.0, 10.0, 13.0, 16.0, 20.0, 24.0, 28.0, 32.0,
                        36.0,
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
            16.0, 15.0, 14.0, 13.0, 12.0, 11.0, 10.0, 9.0,
            7.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12256410", "x12256420", "x12256430", "x12256440"),
    )

    /** 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。 */
    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    // 劝退提示：CSV transfer_change 里的提醒，纯文本，进基本资料顶部警告卡的摘要。
    override val warning: String = "艾草粑粑的增伤数值较为感人，并且冷却方面依赖技能，故不推荐使用"

    override val notes: String = """
        ## 附加伤害说明
        - 无论是先过火还是先反弹，总伤害皆为：**(子弹原攻击力+反弹附伤)×火盆倍率**
        """.trimIndent()

    /**
     * 这张卡自己能被哪些拐增幅。
     *
     * CSV 里没有为反弹卡单独记白名单；等「各种数据」版块开始做反弹增伤计算时，
     * 再按目标卡的星表与附加说明反查哪些攻击卡的子弹能吃到它。
     */
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
