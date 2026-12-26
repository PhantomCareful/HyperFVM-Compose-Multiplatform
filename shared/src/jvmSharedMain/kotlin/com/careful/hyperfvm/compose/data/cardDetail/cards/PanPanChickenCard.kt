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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 盘盘鸡：生肖卡，承载类/A.木盘类。
 *
 * 形态：盘盘鸡 → 王者盘盘鸡（不消耗能量）→ 超神盘盘鸡（消失时产生十字范围爆炸）。
 * 星级表只有一条体力曲线，与木盘子同档。分解兑换的货币是「生肖宝珠」；只记分解所得。
 * 没有食神谱、图鉴与附加说明。
 *
 * 承载卡不发子弹、也不参与攻击力计算，拐槽留空。
 */
internal object PanPanChickenCard : DefenseCard {

    override val id: String = "x11370044"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "盘盘鸡",
            image = "x11370044",
            stage = CardStage.Base,
            ability = "只能放在水上，可以用来承载其他防御卡",
        ),
        CardForm(
            name = "王者盘盘鸡",
            image = "x1137004e",
            stage = CardStage.First,
            ability = "不消耗能量",
        ),
        CardForm(
            name = "超神盘盘鸡",
            image = "x1137004f",
            stage = CardStage.Second,
            ability = "消失时，产生十字范围的爆炸",
        ),
    )

    // 耗能：不转 25，一转后不耗能。
    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "技能可提升",
        category = "承载类/A.木盘类",
        energy = "25/0/0",
        subCard = "好卡😀",
    )

    // 星级：0~16 星；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "体力",
            kind = StatKind.Health,
            rows = listOf(
                StatRow(
                    label = "体力",
                    kind = StatKind.Health,
                    values = stars(
                        50.0, 60.0, 70.0, 80.0, 90.0, 100.0, 110.0, 130.0,
                        150.0, 170.0, 200.0, 230.0, 260.0, 290.0, 320.0, 350.0,
                        380.0,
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
            7.0, 6.5, 6.0, 5.5, 5.0, 4.5, 4.0, 3.5,
            3.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12242c10", "x12242c20", "x12242c30", "x12242c40"),
    )

    // 分解兑换：货币是「生肖宝珠」（数量全是 0）。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11370044", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x1137004e", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x1137004f", decompose = 9, exchange = 0),
            DecomposeEntry(image = "x12242c10", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242c20", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242c30", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12242c40", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611095", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x13612095", decompose = 1, exchange = 0),
            DecomposeEntry(image = "x13621095", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13622095", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13623095", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "死亡造成3×3灰烬爆炸，不可铲触"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
