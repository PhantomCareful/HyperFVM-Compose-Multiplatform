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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spiritDragonThaliaLateTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 宙斯神使：金卡（追踪类/群轰追踪），CSV `card_data_3.csv` 的「宙斯神使」一行。
 *
 * 形态：宙斯神使 → 宙斯圣神（三转）→ 天神·宙斯（四转）→ 至尊天神（终转）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星）加 `star_M` / `star_U`，
 * 「不转攻击力」「三转攻击力」两条曲线分别对应不转与三转及后续形态；
 * 「弱离子闪电」是四转起附带的那一发子弹，归入 [StatKind.Other] 只进星级表展示，
 * 不参与增幅计算（与冥神哈迪斯的蓝子弹同口径）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * 分解兑换用金卡模板：本体 4 形态 + 4 本技能书 + 三 / 四 / 终转凭证各 3 张 + 进化凭证；
 * 进化凭证的图在 CSV 里是占位符 `card_data_x`，照录。
 * 食神谱与图鉴记在 [cookeries] / [collections]；CSV 没有真爱结晶记录。
 * CSV 的 🤔 附加说明小节记进 [notes]；🎯 定身小节记进 [attributes]。
 * 定身的触发时点 CSV 自相矛盾：`transfer_change` 写「一转后」，但 `base_info` 把定身写在
 * 三转形态的能力里、`additional_info` 也写「三转后」——按三转记录。
 *
 * 售后服务：全屏跟踪闪电，索敌单个目标、3×3 群体伤害、可对空
 * （[AttackRoutes.GroupBombardTracking]）；拐卡名单是精灵龙加塔利亚神使的四转与终转
 * （[spiritDragonThaliaLateTrackingSlot]），另挂全能槽。闪电不会被反弹，不挂反弹槽。
 */
internal object ZeusEnvoyCard : DefenseCard {

    override val id: String = "x1193009a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "宙斯神使",
            image = "x1193009a",
            stage = CardStage.Base,
            ability = "全屏跟踪闪电攻击，强力范围伤害",
        ),
        CardForm(
            name = "宙斯圣神",
            image = "x1193009b",
            stage = CardStage.Third,
            ability = "攻击力提升20%，击中的老鼠被定身",
        ),
        CardForm(
            name = "天神·宙斯",
            image = "x1193009c",
            stage = CardStage.Fourth,
            ability = "增加一发弱离子闪电",
        ),
        CardForm(
            name = "至尊天神",
            image = "x1193009d",
            stage = CardStage.Final,
            ability = "闪电子弹+3，能力加强",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "20",
        category = "追踪类/群轰追踪",
        energy = "225",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U。
    // 大标题只写「攻击力」，各形态的子弹写进行小标题。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、三转、四转弱离子闪电)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        120.0, 140.0, 160.0, 180.0, 200.0, 220.0, 240.0, 260.0,
                        280.0, 300.0, 350.0, 400.0, 450.0, 550.0, 750.0, 950.0,
                        1250.0, 1600.0, 2150.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        144.0, 168.0, 192.0, 216.0, 240.0, 264.0, 288.0, 312.0,
                        336.0, 360.0, 420.0, 480.0, 540.0, 660.0, 900.0, 1140.0,
                        1500.0, 1920.0, 2580.0,
                    ),
                ),
                // 弱离子闪电：四转形态多出的那一发附加子弹，伤害曲线独立成行，
                // 不参与增幅计算，归入 Other 只进星级表展示。
                StatRow(
                    label = "弱离子闪电",
                    kind = StatKind.Other,
                    values = stars(
                        43.0, 50.0, 57.0, 64.0, 72.0, 79.0, 86.0, 93.0,
                        100.0, 108.0, 126.0, 144.0, 162.0, 198.0, 270.0, 342.0,
                        450.0, 576.0, 744.0,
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
            6.0, 5.8, 5.6, 5.4, 5.2, 5.0, 4.8, 4.5,
            3.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242910", "x12242920", "x12242930", "x12242940"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1193009a", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1193009b", decompose = 24, exchange = 0),
            DecomposeEntry(image = "x1193009c", decompose = 48, exchange = 0),
            DecomposeEntry(image = "x1193009d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242910", decompose = 3, exchange = 9),
            DecomposeEntry(image = "x12242920", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x12242930", decompose = 12, exchange = 36),
            DecomposeEntry(image = "x12242940", decompose = 24, exchange = 72),
            DecomposeEntry(image = "x13631090", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13632090", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13633090", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x13641090", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13642090", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13643090", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13651090", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13652090", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x13653090", decompose = 15, exchange = 0),
            // 进化凭证：`decompose_compose` / `get_compose`；CSV 的图是占位符 `card_data_x`，照录。
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与范围各一条；
    // 「索敌方式」是群轰追踪类的共同补充说明。
    // 定身时点 CSV 自相矛盾（transfer_change 写「一转后」、base_info 与 additional_info 写「三转后」），
    // 按三转记录。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/2.3/5"),
        CardTrait(title = "攻击范围", content = "3×3/3×3/3×3/5×5"),
        CardTrait(title = "三转", content = "闪电附带定身效果，定身2秒"),
        CardTrait(title = "四转", content = "增加一发30%伤害的弱离子闪电"),
        CardTrait(title = "终转", content = "可索敌&攻击地鼠且附带击杀灰烬效果并移除弱离子闪电"),
        CardTrait(title = "索敌方式", content = "全屏索敌单个目标，造成3×3群体伤害，可对空"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "幻露流光",
            effect = "攻击力提升80%、冷却时间减少13秒",
            image = "card_data_cookery_3_25",
        ),
    )

    override val collections: List<String> = listOf(
        "攻击力提升5%，金卡收集点≥180可激活",
    )

    // 「定身」取自 CSV additional_info 的 🎯 小节（时点按三转，见 [traits] 注释）。
    override val attributes: List<CardAttribute> = listOf(
        CardAttribute(title = "定身", content = "三转后，闪电附带定身效果，定身2秒"),
    )

    override val notes: String = """
        ## 附加说明
        - 食神谱需要20张食谱券 **（两期）** 兑换
    """.trimIndent()

    // 相关卡片：CSV 没有指向合成原材料的字段（对应的增幅卡不算材料），暂无反向入口。
    override val relatedCards: List<RelatedCard> = emptyList()

    // 拐卡名单：精灵龙不限形态，另加塔利亚神使的四转与终转；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        spiritDragonThaliaLateTrackingSlot(),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.GroupBombardTracking
}
