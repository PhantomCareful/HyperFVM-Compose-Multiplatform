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
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 雷电长棍面包：普通卡（杂项类/连携类，CSV 的 `category` 列写「灰烬类/常驻型/A.连携类」），
 * CSV `card_data_1.csv` 的「雷电长棍面包」一行。
 *
 * 形态：雷电长棍面包 → 节能面包（能量消耗减少）→ 负离子面包（可连续电击2次）。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），只有一条「攻击间隔」曲线，
 * 归入 [StatKind.AttackInterval]。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级：CSV 同时记了实际数值与理想数值，
 * 最新版本已把冷却问题修好，这里只保留理想数值（60→28），标题与副标题都写「冷却时间」。
 * 转职凭证照 CSV 的「价格 / 解锁层数」拆成单张凭证，凭证图从 `card_desc.xml` 反查。
 * 第一张表没有 `decompose_*` / `get_*` 列，这张卡拿不到分解兑换数据。
 * 食神谱「面包家族」记在 [cookeries]（攻击间隔减少 1.5 秒、体力提升 20%），
 * 勾选后由攻击间隔减免参与星级表「攻击间隔」行的计算。
 * 附加说明照 CSV 的 🤔 小节保存进 [notes]，冷却 bug 的旧吐槽随修复一并删去。
 * 连携电击是固定 900 灰烬伤害、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
 */
internal object ThunderBaguetteCard : DefenseCard {

    override val id: String = "x11130150"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "雷电长棍面包",
            image = "x11130150",
            stage = CardStage.Base,
            ability = "同一列中的2个雷电长棍面包之间会放出强力电流",
        ),
        CardForm(
            name = "节能面包",
            image = "x1113015e",
            stage = CardStage.First,
            ability = "能量消耗减少",
        ),
        CardForm(
            name = "负离子面包",
            image = "x1113015f",
            stage = CardStage.Second,
            ability = "可连续电击2次",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "350",
        cooldown = "技能可提升",
        category = "杂项类/连携类",
        energy = "225/175/175",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，只有一条「攻击间隔」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击间隔",
            kind = StatKind.AttackInterval,
            rows = listOf(
                StatRow(
                    label = "攻击间隔",
                    kind = StatKind.AttackInterval,
                    values = stars(
                        10.0, 9.5, 9.0, 8.5, 8.0, 7.5, 7.0, 6.5,
                        6.0, 5.5, 5.0, 4.5, 4.0, 3.5, 3.0, 2.5,
                        2.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 同时给了实际数值与理想数值，游戏已修复冷却问题，只保留理想数值。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            60.0, 57.0, 54.0, 51.0, 47.0, 43.0, 38.0, 33.0,
            28.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12211310", "x12211320", "x12211330", "x12211340"),
    )

    // 这张卡只在 card_data_1.csv 里出现，该表没有 decompose_* / get_* 字段，没有可展示的分解数据。
    override val decompose: CardDecompose? = null

    // 转职凭证：凭证图从 card_desc.xml 反查，层数照 CSV 的「解锁层数」。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611043", layer = "20"),
                TransferCertificatePiece(image = "x13612043", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3900",
            totalPrice = "11700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621043", layer = "60"),
                TransferCertificatePiece(image = "x13622043", layer = "65"),
                TransferCertificatePiece(image = "x13623043", layer = "70"),
            ),
        ),
    )

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "连续电击间隔1秒，攻速小于1.45秒则同时电击2次"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "面包家族",
            effect = "攻击间隔减少1.5秒、体力提升20%",
            image = "card_data_cookery_3_5",
        ),
    )

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 仅竖向电击
        - 与同列电棍建立链接，对空、陆、地鼠军造成900灰烬爆炸
        - 无法攻击到下方电棍所在格
        - 二转15、16星吃不到食谱加成
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬伤害、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
