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
import com.careful.hyperfvm.compose.data.cardDetail.productionSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 生日帽：普通卡（防御类/护罩类/B.产能护罩）。
 *
 * 形态：只有不转「生日帽」一个形态（一转 / 二转暂未开放）。星级曲线（0~16 星）只有一条
 * 产火间隔曲线（25 → 8）；M / U 没有数据。原表技能写「火苗单值」（25 → 49，每轮 1 朵火），
 * 这里按 1 朵/轮换算成整轮产量行「不转一轮」以参与产能增幅计算，后面补一列增幅产量；
 * 技能点 1000 / 1500 / 2000 / 2500 / 3000 / 3500 / 4000 / 8000，技能书 x12254210..x12254240。
 * 没有可展示的分解兑换数据、转职凭证、食神谱、图鉴与真爱结晶；转职变化「产火朵数：1」与
 * 「不支持任何秒产」拆进 [traits]，没有附加说明。
 *
 * 售后服务：挂产能增幅槽（炎焱兔 / 防萤草灯笼二转），技能表的产量行按产能增幅计算；
 * 没有攻击力星级表，不做攻击力计算。
 */
internal object BirthdayHatCard : DefenseCard {

    override val id: String = "x11220024"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "生日帽",
            image = "x11220024",
            stage = CardStage.Base,
            ability = "保护其它卡片的同时，还可以生产一定数量的火苗能量",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "25",
        category = "防御类/护罩类/B.产能护罩",
        energy = "155",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，一条产火间隔曲线（25 → 8 秒）。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "产火间隔",
            kind = StatKind.FireRate,
            rows = listOf(
                StatRow(
                    label = "产火间隔",
                    kind = StatKind.FireRate,
                    values = stars(
                        25.0, 24.0, 23.0, 22.0, 21.0, 20.0, 19.0, 18.0, 17.0,
                        16.0, 15.0, 14.0, 13.0, 12.0, 11.0, 10.0, 8.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：原表为火苗单值 25 → 49，按 1 朵/轮换算成整轮产量行「不转一轮」。
    override val skill: CardSkill = CardSkill(
        title = "火苗产量",
        detail = "",
        values = emptyList(),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12254210", "x12254220", "x12254230", "x12254240"),
        series = listOf(
            SkillSeries(
                label = "不转一轮",
                values = skillValues(25.0, 27.0, 29.0, 31.0, 34.0, 37.0, 41.0, 45.0, 49.0),
                productionCopies = 1,
            ),
        ),
    )

    override val decompose: CardDecompose? = null

    // 卡片数据里凭证一栏写「无」。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "产火朵数", content = "1"),
        CardTrait(
            title = "不支持任何秒产",
            content = "既没有延迟秒产，也没有落地秒产",
        ),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 产能增幅槽：炎焱兔 / 防萤草灯笼二转。
    override val amplifierSlots: List<AmplifierSlot> = listOf(productionSlot())
}
