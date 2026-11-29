package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 便便汪：生肖卡，竞技类，CSV `card_data_4.csv` 的「便便汪」一行。
 *
 * 形态：便便汪 → 白银便便汪 → 黄金便便汪。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转攻击力」「二转攻击力」两条曲线分别对应不转与二转形态。
 * CSV 的 16 星一格是 10/15（比 15 星的 95/142 还低），明显是被截断的脏数据，
 * 这一格留空，等数据源修好再补。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏先留空。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「生肖宝珠」；技能书一格在数据包里只有占位图，
 * `get_*` 除本体外全是 0，说明这张卡目前不可兑换。
 * 没有食神谱，也没有图鉴，也没有真爱结晶。
 *
 * 售后服务：竞技类随机攻击敌方任意 1 格区域（不可与鲈鱼共用），自己不发子弹，
 * 既不挂拐卡槽位，也不做攻击力计算。
 */
internal object PooDogCard : DefenseCard {

    override val id: String = "x11150054"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "便便汪",
            image = "x11150054",
            stage = CardStage.Base,
            ability = "随机攻击敌方任意1格区域，不可与鲈鱼共用",
        ),
        CardForm(
            name = "白银便便汪",
            image = "x1115005e",
            stage = CardStage.First,
            ability = "耗能减少25",
        ),
        CardForm(
            name = "黄金便便汪",
            image = "x1115005f",
            stage = CardStage.Second,
            ability = "攻击力提升50%",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "6",
        category = "竞技类",
        energy = "70/45/45",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    // 16 星一格是 CSV 的脏数据（10/15），留空。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        12.0, 13.0, 14.0, 15.0, 16.0, 18.0, 19.0, 21.0,
                        23.0, 28.0, 35.0, 44.0, 53.0, 65.0, 80.0, 95.0,
                        null,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        18.0, 19.0, 21.0, 22.0, 24.0, 27.0, 28.0, 31.0,
                        34.0, 42.0, 52.0, 66.0, 79.0, 97.0, 120.0, 142.0,
                        null,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11150054", decompose = 4, exchange = 12),
            DecomposeEntry(image = "x1115005e", decompose = 16, exchange = 0),
            DecomposeEntry(image = "x1115005f", decompose = 40, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611109", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13612109", decompose = 6, exchange = 18),
            DecomposeEntry(image = "x13621109", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13622109", decompose = 8, exchange = 24),
            DecomposeEntry(image = "x13623109", decompose = 8, exchange = 24),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = emptyList()

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
