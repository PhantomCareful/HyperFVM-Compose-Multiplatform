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
 * 笼草马：生肖卡（追踪类/专注追踪），CSV `card_data_4.csv` 的「笼草马」一行。
 *
 * 形态：笼草马 → 青芽笼草马 → 吞天笼草马；发射飞蚁全屏追踪老鼠、持续伤害，
 * 一转优先攻击 BOSS，二转飞蚁 +1、威力提升。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 分「不转攻击力」「二转攻击力」两条曲线（一转沿用不转的数值）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 耗能取 CSV 的 `price`（235）；`card_desc.xml` 的 energy 写 320，与 CSV 不一致，按 CSV 口径。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；这张表的数据全是 0。
 * 食神谱、图鉴与真爱结晶都没有。
 *
 * 售后服务：CSV 的拐卡名单是「无」，没有专属拐卡；但战旗马的全能增幅仍然生效，
 * 所以只挂全能槽（[universalSlot]）。飞蚁仍走攻击路线（[AttackRoutes.FocusTracking]），
 * 星级表的攻击力照常展示。
 */
internal object CageGrassHorseCard : DefenseCard {

    override val id: String = "x11122960"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "笼草马",
            image = "x11122960",
            stage = CardStage.Base,
            ability = "发射1只全屏追踪攻击老鼠的飞蚁，对老鼠进行持续伤害",
        ),
        CardForm(
            name = "青芽笼草马",
            image = "x1112296e",
            stage = CardStage.First,
            ability = "可以优先攻击BOSS",
        ),
        CardForm(
            name = "吞天笼草马",
            image = "x1112296f",
            stage = CardStage.Second,
            ability = "飞蚁数量+1，威力提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "15",
        category = "追踪类/专注追踪",
        energy = "235",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(不转、二转)」，
    // 两条曲线分别写进行小标题；一转沿用不转的数值。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        70.0, 85.0, 100.0, 120.0, 140.0, 160.0, 180.0, 200.0,
                        240.0, 280.0, 320.0, 400.0, 500.0, 620.0, 770.0, 920.0,
                        1070.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        94.0, 114.0, 135.0, 162.0, 189.0, 216.0, 243.0, 270.0,
                        324.0, 378.0, 432.0, 540.0, 675.0, 837.0, 1039.0, 1242.0,
                        1444.0,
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
            8.0, 7.5, 7.0, 6.5, 6.0, 5.5, 5.0, 4.5,
            3.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x122a0910", "x122a0920", "x122a0930", "x122a0940"),
    )

    // 分解兑换：CSV 的 decompose_* / get_* 全部为 0，仍按模板铺满 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122960", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112296e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112296f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0910", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0920", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0930", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x122a0940", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611339", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612339", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621339", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622339", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623339", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；索敌细节取自 additional_info 的 🤔 小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "攻击目标", content = "仅攻击陆军，一转追加BOSS"),
        CardTrait(
            title = "索敌方式",
            content = "全屏索敌最近鼠军（BOSS＞精英鼠>非精英鼠），间隔1秒造成伤害，直至目标消失或死亡",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 单个目标最多同时被10个飞蚁攻击（BOSS为20）
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单是「无」：没有专属拐卡，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FocusTracking
}
