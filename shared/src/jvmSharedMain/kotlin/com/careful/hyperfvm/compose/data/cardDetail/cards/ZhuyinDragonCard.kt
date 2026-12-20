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
import com.careful.hyperfvm.compose.data.cardDetail.DecomposeEntry
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 烛阴龙：生肖卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：烛阴龙 → 青莲烛阴龙（增加 3×3 爆炸伤害）→ 圣火烛阴龙（爆炸伤害扩大到 5×5）。星级曲线
 * （0~16 星），只有一条「攻击力」曲线；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写
 * 「冷却时间」。没有转职凭证。分解兑换的货币是「生肖宝珠」（本体 3 形态 + 4 本技能书 +
 * 一转 / 二转凭证 5 张）。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，「定身」小节记进
 * [traits]，附加说明从「火焰风暴说明」起保存在 [notes]。
 *
 * 售后服务：虽然星级表有攻击力曲线，但本小类没有增幅相关数据，不挂拐槽、不做攻击力计算。
 */
internal object ZhuyinDragonCard : DefenseCard {

    override val id: String = "x11122350"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "烛阴龙",
            image = "x11122350",
            stage = CardStage.Base,
            ability = "召唤火焰风暴，定身全屏的老鼠，额外附加火焰伤害",
        ),
        CardForm(
            name = "青莲烛阴龙",
            image = "x1112235e",
            stage = CardStage.First,
            ability = "增加3×3爆炸伤害",
        ),
        CardForm(
            name = "圣火烛阴龙",
            image = "x1112235f",
            stage = CardStage.Second,
            ability = "爆炸伤害扩大到5×5",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "1000",
        cooldown = "技能可提升",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "300",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，只有一条「攻击力」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        80.0, 90.0, 100.0, 130.0, 160.0, 190.0, 230.0, 270.0,
                        300.0, 350.0, 400.0, 500.0, 600.0, 700.0, 800.0, 900.0,
                        1000.0,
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
            58.0, 55.0, 50.0, 45.0, 40.0, 35.0, 30.0, 25.0,
            20.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265310", "x12265320", "x12265330", "x12265340"),
    )

    // 分解兑换：货币是「生肖宝珠」。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122350", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x1112235e", decompose = 15, exchange = 0),
            DecomposeEntry(image = "x1112235f", decompose = 39, exchange = 0),
            DecomposeEntry(image = "x12265310", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265320", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265330", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265340", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611245", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13612245", decompose = 5, exchange = 0),
            DecomposeEntry(image = "x13621245", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13622245", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x13623245", decompose = 8, exchange = 0),
        ),
    )

    // 没有转职凭证（生肖卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释；「定身」取自附加说明的 🎯 定身小节。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸伤害", content = "无/3×3/5×5灰烬爆炸"),
        CardTrait(title = "定身", content = "攻击附带定身效果，全屏范围定身5秒"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 火焰风暴说明
        - 对全屏爆炸时锁定的老鼠造成6次 [攻击力] 伤害灼烧，击杀灰烬；可叠加，不响应BOSS
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 本小类没有增幅相关数据：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
