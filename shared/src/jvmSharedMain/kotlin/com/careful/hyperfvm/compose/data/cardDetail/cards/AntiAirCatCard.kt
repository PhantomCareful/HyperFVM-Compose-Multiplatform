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
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 防空喵：生肖卡（专业防空/纯对空类），CSV `card_data_4.csv` 的「防空喵」一行。
 *
 * 形态：防空喵 → 钢盔防空喵 → 狂暴防空喵。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）：
 * 「不转」「一转」两条攻击力行分别对应不转与一转形态（一转威力提高30%，附加减速）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * 没有食神谱与图鉴；真爱结晶 CSV 与 `card_desc.xml` 都没有这一项，不挂结晶。
 *
 * 售后服务：纯对空炮弹（[AttackRoutes.AntiAir]）自动索敌、只打空中鼠军，CSV 的拐卡
 * 名单是「无」——任何子弹类 / 名单类增幅都不作用于它；全能增幅照常生效，
 * 这个大类不支持反弹，不挂反弹槽。
 */
internal object AntiAirCatCard : DefenseCard {

    override val id: String = "x111302b0"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "防空喵",
            image = "x111302b0",
            stage = CardStage.Base,
            ability = "弹出猫猫钢弹，轰炸空中鼠军",
        ),
        CardForm(
            name = "钢盔防空喵",
            image = "x111302be",
            stage = CardStage.First,
            ability = "威力提高30%，附加减速",
        ),
        CardForm(
            name = "狂暴防空喵",
            image = "x111302bf",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "专业防空/纯对空类",
        energy = "220",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        190.0, 200.0, 210.0, 220.0, 240.0, 270.0, 320.0, 370.0,
                        420.0, 470.0, 520.0, 570.0, 620.0, 680.0, 720.0, 780.0,
                        840.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        247.0, 260.0, 273.0, 286.0, 312.0, 351.0, 416.0, 481.0,
                        546.0, 611.0, 676.0, 741.0, 806.0, 884.0, 936.0, 1014.0,
                        1092.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            3.0, 2.8, 2.6, 2.4, 2.2, 2.0, 1.8, 1.6,
            1.2,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12257510", "x12257520", "x12257530", "x12257540"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x111302b0", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x111302be", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x111302bf", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12257510", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257520", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257530", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12257540", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611158", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612158", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621158", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622158", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623158", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "一转", content = "子弹附带减速效果，减速3秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 卡片属性：CSV additional_info 的「减速」小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "减速", content = "一转后，子弹附带减速效果，减速3秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 攻击前摇0.55秒，可用于双人魔塔100层卡爆击
    """.trimIndent()

    // 相关卡片：本卡是合成金卡赫丘利神使的材料之一（CSV 的 corresponding_golden_card_name）。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(HerculesEnvoyCard)

    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.AntiAir
}
