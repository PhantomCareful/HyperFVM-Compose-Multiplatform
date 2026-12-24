package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.SkillSeries
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.productionSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 扑克牌护罩：普通卡（防御类/护罩类/B.产能护罩）。
 *
 * 形态：扑克牌护罩（保护美食并且防止长出蘑菇，同时自动生产火苗）→ 精致黑桃护罩（增加反伤效果）→
 * 豪华梅花护罩（啃咬死亡后爆炸）。星级曲线（0~16 星）有「产火间隔」（27 → 11 秒）与「体力」
 * （200 → 1500）两条曲线，按原表顺序拆成两个 Block 各占一列；M / U 没有数据。原表技能写
 * 「火苗单值」（5 → 25），三个形态共用一条数值、每轮 1 朵火，这里按 1 朵/轮换算成整轮产量行
 * 「一轮」以参与产能增幅计算，后面补一列增幅产量；技能点 1000 / 1500 / 2000 / 2500 / 3000 /
 * 3500 / 4000 / 8000，技能书 x12260910..x12260940。转职凭证：一转凭证 2500 / 5000
 * （x13611196 层 55、x13612196 层 55）；二转凭证 7000 / 21000（x13621196 层 90、
 * x13622196 层 90、x13623196 层 90）。没有可展示的分解兑换数据；食神谱「奇境下午茶」
 * 体力提升 20%、冷却时间减少 1 秒，记在 [cookeries]；没有图鉴与真爱结晶。转职变化与
 * 「不支持任何秒产」拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：挂产能增幅槽（炎焱兔 / 防萤草灯笼二转），技能表的产量行按产能增幅计算；
 * 没有攻击力星级表，不做攻击力计算，也不挂拐卡槽位。
 */
internal object PokerShieldCard : DefenseCard {

    override val id: String = "x11250010"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "扑克牌护罩",
            image = "x11250010",
            stage = CardStage.Base,
            ability = "保护美食并且防止长出蘑菇，同时自动生产火苗",
        ),
        CardForm(
            name = "精致黑桃护罩",
            image = "x1125001e",
            stage = CardStage.First,
            ability = "增加反伤效果",
        ),
        CardForm(
            name = "豪华梅花护罩",
            image = "x1125001f",
            stage = CardStage.Second,
            ability = "啃咬死亡后爆炸",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "25",
        category = "防御类/护罩类/B.产能护罩",
        energy = "130",
        subCard = "中卡😭",
    )

    // 星级：0~16 星，「产火间隔」与「体力」各一条曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "产火间隔",
            kind = StatKind.FireRate,
            rows = listOf(
                StatRow(
                    label = "产火间隔",
                    kind = StatKind.FireRate,
                    values = stars(
                        27.0, 26.0, 25.0, 24.0, 23.0, 22.0, 21.0, 20.0, 19.0,
                        18.0, 17.0, 16.0, 15.0, 14.0, 13.0, 12.0, 11.0,
                    ),
                ),
            ),
        ),
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        200.0, 250.0, 300.0, 350.0, 400.0, 450.0, 500.0, 550.0, 600.0,
                        650.0, 700.0, 750.0, 800.0, 900.0, 1000.0, 1200.0, 1500.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：原表为火苗单值 5 → 25，三形态共用、每轮 1 朵火，换算成共用整轮产量行「一轮」。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260910", "x12260920", "x12260930", "x12260940"),
        series = listOf(
            SkillSeries(
                label = "一轮",
                values = skillValues(5.0, 7.0, 9.0, 11.0, 13.0, 15.0, 17.0, 20.0, 25.0),
                productionCopies = 1,
            ),
        ),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2500",
            totalPrice = "5000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611196", layer = "55"),
                TransferCertificatePiece(image = "x13612196", layer = "55"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "7000",
            totalPrice = "21000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621196", layer = "90"),
                TransferCertificatePiece(image = "x13622196", layer = "90"),
                TransferCertificatePiece(image = "x13623196", layer = "90"),
            ),
        ),
    )

    // 转职变化与「不支持任何秒产」拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "1"),
        CardTrait(title = "一转", content = "3×3范围50%伤害反伤，**可铲触**"),
        CardTrait(title = "二转", content = "对**自身所在格及前方一格**范围造成**900灰烬爆炸**，反伤和爆炸均**不可**铲触"),
        CardTrait(
            title = "不支持任何秒产",
            content = "既没有延迟秒产，也没有落地秒产",
        ),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "奇境下午茶", effect = "体力提升20%、冷却时间减少1秒", image = "card_data_cookery_3_32"),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 可防止卡片变成蘑菇
    """.trimIndent()

    // 产能增幅槽：炎焱兔 / 防萤草灯笼二转。
    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
