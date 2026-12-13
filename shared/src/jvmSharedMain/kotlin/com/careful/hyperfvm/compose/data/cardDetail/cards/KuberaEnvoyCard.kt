package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.lineTrackingSpraySlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 俱吠罗神使：金卡（追踪类/直线追踪），CSV `card_data_3.csv` 的「俱吠罗神使」一行。
 *
 * 形态：俱吠罗神使 → 俱吠罗圣神（三转）→ 护法神·俱吠罗（四转）→ 至尊护法神（终转）。
 * 不转连续喷射 3 发群体追踪子弹，三转攻击力提升并额外秒杀部分特殊鼠，
 * 四转子弹 +1、可伤害地鼠，终转子弹 +2、对 BOSS 造成基础形态攻击力的 2 倍伤害。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）加 `star_M` / `star_U`，
 * 「不转攻击力」「三转攻击力」两条曲线分别对应不转与三转及后续形态。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换用金卡模板：本体 4 形态 + 4 本技能书 + 三 / 四 / 终转凭证各 3 张 + 进化凭证，
 * 进化凭证的图在 CSV 里是 `x12102000`（「护法神俱吠罗进化凭证」的真图）。
 * 食神谱、图鉴与金卡援护都没有；真爱结晶按 `card_desc.xml` 的「护法神结晶」补。
 *
 * 售后服务：追踪子弹全屏飞向最近的目标、沿途穿透（[AttackRoutes.LineTracking]）；
 * 拐卡名单是「喷壶增幅卡」，实际候选是加速榨汁机、魔杖蛇、塔拉萨神使
 * （[lineTrackingSpraySlot]），另挂全能槽。子弹不会被反弹，不挂反弹槽。
 *
 * 相关卡片：两张原材料是金刚马与红柳烤串机的二转形态（梵音金刚马 / 星火红柳烤串机）。
 */
internal object KuberaEnvoyCard : DefenseCard {

    override val id: String = "x1112280a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "俱吠罗神使",
            image = "x1112280a",
            stage = CardStage.Base,
            ability = "全屏范围连续喷射3发群体追踪攻击子弹，可伤害幽灵鼠",
        ),
        CardForm(
            name = "俱吠罗圣神",
            image = "x1112280b",
            stage = CardStage.Third,
            ability = "攻击力提升，额外秒杀部分特殊老鼠",
        ),
        CardForm(
            name = "护法神·俱吠罗",
            image = "x1112280c",
            stage = CardStage.Fourth,
            ability = "子弹数量+1，可伤害地下老鼠",
        ),
        CardForm(
            name = "至尊护法神",
            image = "x1112280d",
            stage = CardStage.Final,
            ability = "子弹数量+2，可对BOSS造成重击",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "追踪类/直线追踪",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    // 大标题只写「攻击力」，两条曲线（不转 / 三转）分别写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        100.0, 120.0, 150.0, 180.0, 210.0, 260.0, 310.0, 360.0,
                        410.0, 460.0, 560.0, 660.0, 810.0, 960.0, 1110.0, 1260.0,
                        1410.0, 1910.0, 2450.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        130.0, 156.0, 195.0, 234.0, 273.0, 338.0, 403.0, 468.0,
                        533.0, 598.0, 728.0, 858.0, 1053.0, 1248.0, 1443.0, 1638.0,
                        1833.0, 2483.0, 3185.0,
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
            1.8, 1.75, 1.7, 1.65, 1.6, 1.55, 1.5, 1.4,
            1.3,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12293210", "x12293220", "x12293230", "x12293240"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112280a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112280b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112280c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112280d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12293210", decompose = 0, exchange = 21),
            DecomposeEntry(image = "x12293220", decompose = 0, exchange = 42),
            DecomposeEntry(image = "x12293230", decompose = 0, exchange = 84),
            DecomposeEntry(image = "x12293240", decompose = 0, exchange = 168),
            DecomposeEntry(image = "x13611324", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13612324", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13613324", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13621324", decompose = 0, exchange = 92),
            DecomposeEntry(image = "x13622324", decompose = 0, exchange = 92),
            DecomposeEntry(image = "x13623324", decompose = 0, exchange = 92),
            DecomposeEntry(image = "x13631324", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632324", decompose = 0, exchange = 118),
            DecomposeEntry(image = "x13633324", decompose = 0, exchange = 118),
            // 进化凭证：`decompose_compose` / `get_compose`；图是「护法神俱吠罗进化凭证」x12102000。
            DecomposeEntry(image = "x12102000", decompose = 12, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change；「索敌方式」是直线追踪类的共同补充说明。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "3/3/4/6"),
        CardTrait(title = "三转", content = "额外秒杀：炎团鼠、神风滑翔鼠、爆米花鼠、堕天使鼠、深渊电流骷髅鼠、黏团鼠"),
        CardTrait(title = "四转", content = "子弹可攻击地鼠"),
        CardTrait(title = "终转", content = "对BOSS造成**基础形态**攻击力的2倍伤害"),
        CardTrait(title = "索敌方式", content = "全屏索敌**最近**目标，穿透攻击沿途陆、空鼠军，四转后追加地鼠，命中后直线飞出"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「护法神结晶」（0x14900141）补。
    override val crystal: CardCrystal = CardCrystal(
        name = "护法神结晶",
        image = "x14900141",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 「定身」取自 CSV additional_info 的 🎯 小节。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "音波附带定身效果，15%概率定身1.5秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 秒杀非精英鼠
        - 可直接攻击幽灵鼠且无视魂系鬼火减伤并对魂系老鼠造成1.8倍伤害
    """.trimIndent()

    // 相关卡片：两张原材料默认用二转形态展示（梵音金刚马 / 星火红柳烤串机）；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(JingangHorseCard, HongliuGrillCard)

    // 拐卡名单：加速榨汁机、魔杖蛇、塔拉萨神使都不限形态；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        lineTrackingSpraySlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.LineTracking
}
