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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 元素蛇：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类），
 * CSV `card_data_4.csv` 的「元素蛇」一行。
 *
 * 形态：元素蛇 → 烈暴元素蛇 → 流星元素蛇。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），单行攻击力。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是
 * `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；`get_*` 全是 0，
 * 说明这张卡目前不可兑换。没有食神谱与图鉴。
 *
 * 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「元素蛇结晶」（0x14900130）补，
 * 「嵌入真爱谱中，可以加强元素蛇的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：元素子弹附带穿透、沿正前方直飞，但不可过火、不可反弹；
 * CSV 的拐卡名单是「无」，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马），
 * 走只吃全能增幅的直射路线（[AttackRoutes.StraightPiercing]）。
 */
internal object ElementSnakeCard : DefenseCard {

    override val id: String = "x11122550"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "元素蛇",
            image = "x11122550",
            stage = CardStage.Base,
            ability = "向本行前方发射1发带有不同效果的穿透子弹",
        ),
        CardForm(
            name = "烈暴元素蛇",
            image = "x1112255e",
            stage = CardStage.First,
            ability = "元素效果提升",
        ),
        CardForm(
            name = "流星元素蛇",
            image = "x1112255f",
            stage = CardStage.Second,
            ability = "连续发射2发子弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类",
        energy = "290",
        subCard = "好卡😀",
    )

    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        120.0, 150.0, 180.0, 210.0, 240.0, 270.0, 300.0, 330.0,
                        360.0, 460.0, 660.0, 860.0, 1160.0, 1460.0, 1760.0, 2200.0,
                        2700.0,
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
            2.5, 2.4, 2.3, 2.2, 2.1, 2.0, 1.9, 1.8,
            1.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12267810", "x12267820", "x12267830", "x12267840"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需（全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122550", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112255e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112255f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12267810", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267820", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267830", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12267840", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611287", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612287", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621287", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622287", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623287", decompose = 8, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量与四种元素子弹各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2，二转增加1发红子弹"),
        CardTrait(title = "黄色眩晕弹", content = "5%/10%/10%概率定身1.5秒"),
        CardTrait(title = "紫色毒气弹", content = "30%/50%/50%概率产生3次100/150/150伤害的毒气"),
        CardTrait(title = "蓝色寒冰弹", content = "30%/50%/50%概率冰冻2秒后减速2秒"),
        CardTrait(title = "红色暴击弹", content = "30%/50%/50%概率造成2/3/3倍伤害"),
        CardTrait(title = "二转", content = "增加1发红子弹"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「元素蛇结晶」（0x14900130）补，
    // 「嵌入真爱谱中，可以加强元素蛇的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "元素蛇结晶",
        image = "x14900130",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    // 附加说明取自 CSV additional_info 的附加说明小节。
    override val notes: String = """
        ## 附加说明
        - 顺序发射黄、紫、蓝、红色子弹
    """.trimIndent()

    // 拐卡名单是「无」：不可过火、不可反弹，吃不到任何名单类 / 子弹类增幅，只挂全能槽（战旗马）。
    override val amplifierSlots: List<AmplifierSlot> = listOf(universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.StraightPiercing
}
