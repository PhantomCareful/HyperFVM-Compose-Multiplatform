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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 包包龙：生肖卡（管线类/传统直线类），CSV `card_data_4.csv` 的「包包龙」一行。
 *
 * 形态：包包龙 → 懵懂包包龙 → 觉醒包包龙。
 * 星级表「攻击力(不转、一转)」两条行分别对应不转与一转形态（二转没有独立倍率行）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；物品名从 `card_desc.xml` 反查。
 * `additional_info` 前半是三条食神谱（与小笼包系列同三条），后半的特殊子弹说明收进 [notes]。
 *
 * 售后服务：子弹只往正前方一条直线飞（[AttackRoutes.StraightLine]），吃平射增幅；
 * 子弹被反弹时吃反弹卡的附伤。
 */
internal object BaoBaoDragonCard : DefenseCard {

    override val id: String = "x11122320"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "包包龙",
            image = "x11122320",
            stage = CardStage.Base,
            ability = "向前连续发射5个包包子弹，几率出现特殊效果包子",
        ),
        CardForm(
            name = "懵懂包包龙",
            image = "x1112232e",
            stage = CardStage.First,
            ability = "伤害提高",
        ),
        CardForm(
            name = "觉醒包包龙",
            image = "x1112232f",
            stage = CardStage.Second,
            ability = "增加1个特殊包子",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "传统直线类",
        energy = "140",
        subCard = "中卡😭",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、一转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        25.0, 28.0, 31.0, 34.0, 37.0, 40.0, 50.0, 60.0,
                        80.0, 100.0, 120.0, 140.0, 170.0, 210.0, 250.0, 300.0,
                        360.0,
                    ),
                ),
                StatRow(
                    label = "一转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        32.0, 36.0, 40.0, 44.0, 48.0, 52.0, 65.0, 78.0,
                        104.0, 130.0, 156.0, 182.0, 221.0, 273.0, 325.0, 390.0,
                        468.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.3, 1.25, 1.2, 1.15, 1.1, 1.05, 1.0, 0.95,
            0.9,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265210", "x12265220", "x12265230", "x12265240"),
    )

    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122320", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112232e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112232f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12265210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611242", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612242", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621242", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622242", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623242", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "5/5/6"),
        CardTrait(title = "特殊包子", content = "全形态最后一发&二转首发成为特殊包子，**可过火**，在命中格以1×3范围灼烧10次，每次0.1倍伤害（向上取整），附带**击杀灰烬**"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "南翔小笼包", effect = "体力提升20%", image = "card_data_cookery_1_1"),
        CardCookery(name = "王府井包子", effect = "冷却时间减少1秒", image = "card_data_cookery_2_1"),
        CardCookery(name = "狗不理包子", effect = "攻击力提升10%", image = "card_data_cookery_3_1"),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「包包龙结晶」（0x14900103）补，
    // 「嵌入真爱谱中，可以加强包包龙的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "包包龙结晶",
        image = "x14900103",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = listOf(straightSlot(), universalSlot(), reboundSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightLine
}
