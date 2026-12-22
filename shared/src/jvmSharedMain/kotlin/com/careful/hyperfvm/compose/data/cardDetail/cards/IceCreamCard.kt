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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 冰激凌：普通卡（强力辅助类/冷却&复制&变星/A.冷却类）。
 *
 * 形态：冰激凌 → 果蔬冰淇淋（耗能减少）→ 极寒冰沙（全体卡片冷却）。星级曲线（0~16 星），
 * 只有一条「冷却时间」曲线（[StatKind.Cooldown]）；M / U 没有数据。这张卡不支持技能，
 * 没有分解兑换数据；转职凭证按价格与解锁层数拆分（一转 950×2=1900，解锁 20 / 25；
 * 二转 2900×3=8700，解锁 55 / 65 / 75）。没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，
 * 「作用卡片名单」与「吐槽」保存在 [notes]。
 *
 * 注意：二转形态也叫「极寒冰沙」，与新增的同名普通卡 [FrozenSmoothieCard] 是完全不同的卡。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算。
 */
internal object IceCreamCard : DefenseCard {

    override val id: String = "x113901d0"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "冰激凌",
            image = "x113901d0",
            stage = CardStage.Base,
            ability = "放在卡片上，就会让此卡迅速冷却完毕",
        ),
        CardForm(
            name = "果蔬冰淇淋",
            image = "x113901de",
            stage = CardStage.First,
            ability = "耗能减少",
        ),
        CardForm(
            name = "极寒冰沙",
            image = "x113901df",
            stage = CardStage.Second,
            ability = "全体卡片冷却",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "可强化",
        category = "强力辅助类/冷却&复制&变星/A.冷却类",
        energy = "100/75/75",
        subCard = "中卡😭/好卡😀/好卡😀",
    )

    // 星级：0~16 星，只有一条「冷却时间」曲线；M / U 没有数据。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "冷却时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "冷却时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        60.0, 59.0, 58.0, 57.0, 55.0, 53.0, 51.0, 48.0,
                        45.0, 42.0, 39.0, 36.0, 33.0, 30.0, 27.0, 24.0,
                        21.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611019", layer = "20"),
                TransferCertificatePiece(image = "x13612019", layer = "25"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "2900",
            totalPrice = "8700",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621019", layer = "55"),
                TransferCertificatePiece(image = "x13622019", layer = "65"),
                TransferCertificatePiece(image = "x13623019", layer = "75"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "前摇", content = "1.5/1.5/2.4秒"),
        CardTrait(title = "作用范围", content = "单体/单体/除自身外的全部卡槽"),
        CardTrait(title = "冷却缩减", content = "100%"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 作用卡片名单
        - 使范围内正在冷却的 **生产类、攻击类、护罩类、增幅类、炸弹类、水盘承载类** 卡片的冷却时间减少 [总冷却×缩减百分比] 秒
        - 额外冷却：棉花糖、苏打气泡、麦芽糖、魔法软糖

        ## 吐槽
        - 不是我说，就这卡片的强度，放到现在6000+百万都不一定能拿得到
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
