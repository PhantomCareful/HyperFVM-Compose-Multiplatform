package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.spiceTigerThaliaTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.throwTrackingSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 盖亚神使：金卡（炸弹I类/轰炸型）。
 *
 * 形态：盖亚神使 → 盖亚圣神（三转）→ 大地女神·盖亚（四转）→ 至尊大地女神（终转）；不转连续发射
 * 2 发巨石对本行老鼠进行海陆空全方位打击，三转攻击力提高 30% 并眩晕巨型鼠，四转子弹 +1，
 * 终转溅射范围扩大至 5×5。星级曲线（0~16 星 + M / U）：「攻击间隔」一条，「攻击力(不转、三转)」
 * 两条（三转为不转 ×1.3）；终转沿用四转子弹数与攻击力，不另加行。技能 Lv0~Lv8 共 9 级。
 * 凭证一栏留空。分解兑换的货币是「神谕之石」，进化凭证的图是真图 x12100a00。
 * 食神谱记在 [cookeries]（怀石料理：攻击间隔减少 2 秒、冷却时间减少 2 秒、攻击力提升 10%）。
 * 真爱结晶「大地女神结晶」（0x14900097，四转形态「大地女神·盖亚」）。附加说明记进 [notes]，
 * 眩晕记在人话解释的三转条目里。
 *
 * 售后服务：巨石对本行老鼠进行海陆空全方位轰炸（[AttackRoutes.BombardThrowTracking]）；
 * 拐卡名单是投掷增幅卡、香料虎、塔利亚神使，游戏内多个增幅卡同时在场时只取倍率最高的一张，
 * 因此把投掷增幅卡与香料虎 / 塔利亚神使并进同一排 chip 单选（[throwTrackingSlot]，
 * 小标题「投掷增幅&追踪增幅」），另挂全能槽。
 * 巨石落下即炸，不会被反弹，不挂反弹槽。
 *
 * 相关卡片：两张原材料（默认二转形态）——反重力火箭猪与死神大炮。
 */
internal object GaiaEnvoyCard : DefenseCard {

    override val id: String = "x1112065a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "盖亚神使",
            image = "x1112065a",
            stage = CardStage.Base,
            ability = "连续发射2发巨石，对本行老鼠进行海陆空全方位打击",
        ),
        CardForm(
            name = "盖亚圣神",
            image = "x1112065b",
            stage = CardStage.Third,
            ability = "攻击力提高30%，眩晕巨型鼠",
        ),
        CardForm(
            name = "大地女神·盖亚",
            image = "x1112065c",
            stage = CardStage.Fourth,
            ability = "增加1发子弹",
        ),
        CardForm(
            name = "至尊大地女神",
            image = "x1112065d",
            stage = CardStage.Final,
            ability = "溅射范围扩大至5*5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "60",
        cooldown = "技能可提升",
        category = "炸弹I类/轰炸型",
        energy = "350",
        subCard = "好卡😀",
    )

    // 星级：0~16 星 + M / U。
    // 攻击间隔一条 19 格；「不转攻击力」「三转攻击力」各 19 格（三转为不转 ×1.3）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击间隔",
            kind = StatKind.AttackInterval,
            rows = listOf(
                StatRow(
                    label = "攻击间隔",
                    kind = StatKind.AttackInterval,
                    values = stars(
                        35.0, 34.0, 33.0, 32.0, 31.0, 30.0, 29.0, 27.0,
                        25.0, 23.0, 21.0, 19.0, 17.0, 15.0, 13.0, 11.0,
                        9.0, 7.0, 5.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "攻击力(不转、三转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0, 900.0,
                        900.0, 900.0, 900.0, 900.0, 1000.0, 1000.0, 1100.0, 1200.0,
                        1300.0, 1500.0, 1950.0,
                    ),
                ),
                StatRow(
                    label = "三转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        1170.0, 1170.0, 1170.0, 1170.0, 1170.0, 1170.0, 1170.0, 1170.0,
                        1170.0, 1170.0, 1170.0, 1170.0, 1300.0, 1300.0, 1430.0, 1560.0,
                        1690.0, 1950.0, 2535.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            35.0, 32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0,
            9.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260010", "x12260020", "x12260030", "x12260040"),
    )

    // 分解兑换：货币是「神谕之石」；进化凭证的图是真图 x12100a00。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112065a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112065b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112065c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112065d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12260010", decompose = 0, exchange = 21),
            DecomposeEntry(image = "x12260020", decompose = 0, exchange = 42),
            DecomposeEntry(image = "x12260030", decompose = 0, exchange = 84),
            DecomposeEntry(image = "x12260040", decompose = 0, exchange = 168),
            DecomposeEntry(image = "x13611188", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612188", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613188", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621188", decompose = 18, exchange = 85),
            DecomposeEntry(image = "x13622188", decompose = 18, exchange = 85),
            DecomposeEntry(image = "x13623188", decompose = 18, exchange = 85),
            DecomposeEntry(image = "x13631188", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632188", decompose = 28, exchange = 118),
            DecomposeEntry(image = "x13633188", decompose = 28, exchange = 118),
            DecomposeEntry(image = "x12100a00", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "2/2/3/3"),
        CardTrait(title = "攻击范围", content = "3×3/3×3/3×3/5×5"),
        CardTrait(title = "判定行数", content = "3/3/3/5"),
        CardTrait(title = "三转", content = "初始瞬发；巨石附带眩晕效果，眩晕2秒"),
        CardTrait(title = "终转", content = "子弹落地时间大幅缩短"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "怀石料理",
            effect = "攻击间隔减少2秒、冷却时间减少2秒、攻击力提升10%",
            image = "card_data_cookery_3_19",
        ),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶「大地女神结晶」（0x14900097，四转形态「大地女神·盖亚」），
    // 「嵌入真爱谱中，可以加强大地女神盖亚的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "大地女神结晶",
        image = "x14900097",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val notes: String = """
        ## 附加说明
        - 有目标才会攻击
        - 子弹仅落在本行，对 [范围] 造成 [攻击力] 灰烬爆炸
        - 无法攻击非主流鼠、幽灵鼠；**鼹鼠可被攻击但不被索敌**
        - 可被投掷增幅卡、香料虎、宴飨女神加成（取最大）
    """.trimIndent()

    // 相关卡片：两张原材料卡（二转形态）：反重力火箭猪与死神大炮；写成 getter，
    // 金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(RocketPigCard, ChocolateCannonCard)

    // 拐卡名单：投掷增幅卡、香料虎、塔利亚神使；两类候选并进同一个槽位（同一排 chip 单选，
    // 小标题「投掷增幅&追踪增幅」），游戏内多个增幅卡同时在场时只取倍率最高的一张；再挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        throwTrackingSlot(spiceTigerThaliaTrackingSlot()),
        universalSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.BombardThrowTracking
}
