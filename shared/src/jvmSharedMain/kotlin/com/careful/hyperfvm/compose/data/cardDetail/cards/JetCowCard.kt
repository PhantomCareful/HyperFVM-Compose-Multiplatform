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
 * 喷气牛：生肖卡（直线射击类/B型穿透类（可过火，可反弹）/A.直射类）。
 *
 * 形态：喷气牛 → 恒温喷气牛 → 无限喷气牛。星级表只有一行「攻击力」（不转与一转数值相同），
 * 附加说明写明不转时不可过火、一转后才能过火，而平射增幅只跟能过火的形态算，
 * 所以星级表保留原样的「攻击力」一行，增幅攻击力按形态分成「不转」「一转」两列
 * （二转沿用一转列，没有单独的二转数值）。技能 Lv0~Lv8 共 9 级。凭证一栏留空。分解兑换的货币是
 * 「生肖宝珠」；目前不可兑换。一转（可过火、体力变为 60）、穿透取自附加说明，定身取自附加说明的
 * 🎯定身小节；过火说明与 [traits] 的一转条目重复，不再单列 [notes]；食神谱与图鉴都没有。
 * 真爱结晶：「喷气牛结晶」（0x14900075），「嵌入真爱谱中，可以加强喷气牛的攻击力」→
 * 攻击力 ×1.01~×1.5。
 *
 * 售后服务：蒸汽子弹沿正前方直飞并附带穿透，不转时不可过火、一转后才能过火——星级表保留单行
 * 「攻击力」，增幅攻击力分「不转」「一转」两列
 * （[AttackRoutes.StraightPiercingFireAfterFirst]）：不转列吃不到平射增幅，只吃内部四段、
 * 全能增幅（战旗马）与反弹增伤；一转列（含沿用该列的二转）才吃平射增幅的倍率。
 * 子弹可被反弹吃反弹增伤，拐卡名单是「平射增幅卡」（图标 x11190154 金牛座精灵），挂平射 /
 * 全能 / 反弹三个槽位。
 */
internal object JetCowCard : DefenseCard {

    override val id: String = "x11120400"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "喷气牛",
            image = "x11120400",
            stage = CardStage.Base,
            ability = "向前方喷射高温穿透效果蒸汽子弹，攻击附加几率定身",
        ),
        CardForm(
            name = "恒温喷气牛",
            image = "x1112040e",
            stage = CardStage.First,
            ability = "子弹可被火盆点燃",
        ),
        CardForm(
            name = "无限喷气牛",
            image = "x1112040f",
            stage = CardStage.Second,
            ability = "增加1发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50/60",
        cooldown = "7",
        category = "直线射击类/B型穿透类（可过火，可反弹）/A.直射类",
        energy = "245",
        subCard = "好卡😀",
    )

    // 星级：0~16 星只有一行「攻击力」，照原样保留；因平射增幅只和一转后能过火的形态计算，
    // 增幅攻击力在路线里分「不转」「一转」两列。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        35.0, 40.0, 45.0, 50.0, 55.0, 60.0, 70.0, 80.0,
                        100.0, 120.0, 170.0, 220.0, 270.0, 320.0, 370.0, 420.0,
                        470.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            1.6, 1.55, 1.5, 1.45, 1.4, 1.35, 1.25, 1.15,
            1.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12258010", "x12258020", "x12258030", "x12258040"),
    )

    // 分解兑换：货币是「生肖宝珠」（数量全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120400", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112040e", decompose = 6, exchange = 0),
            DecomposeEntry(image = "x1112040f", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x12258010", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258020", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258030", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12258040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611167", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612167", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621167", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622167", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623167", decompose = 3, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：子弹数量与一转（可过火、体力变为 60）各一条；穿透、定身取自附加说明的 🪡穿透 /
    // 🎯定身小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "一转", content = "可过火，体力变为60"),
        CardTrait(title = "穿透", content = "子弹附带穿透效果"),
        CardTrait(title = "定身", content = "子弹附带定身效果，15%概率定身1.5秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：「喷气牛结晶」（0x14900075），「嵌入真爱谱中，可以加强喷气牛的攻击力」→
    // 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "喷气牛结晶",
        image = "x14900075",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明的「过火说明」与 [traits] 的一转条目重复，不再单列。
    override val notes: String = ""

    // 拐卡名单是「平射增幅卡」：子弹一转后才能过火吃平射增幅、可被反弹吃反弹增伤，另挂全能槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercingFireAfterFirst
}
