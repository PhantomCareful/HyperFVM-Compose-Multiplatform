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
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 炸炸菇：普通卡（强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物））。
 *
 * 形态：炸炸菇（通过爆炸将周围的蘑菇障碍物变为美食能量）→ 魔王炸炸菇（爆炸附加伤害）；
 * 二转暂未开放，只记两个形态。星级曲线（0~16 星），只有一条「冷却时间」曲线
 * （[StatKind.Cooldown]）；M / U 没有数据。技能 Lv0~Lv8 共 9 级，标题与副标题都写
 * 「火苗单值」（技能书 x12260310..x12260340）。这张卡没有分解兑换数据；转职凭证只有一转
 * （1250×2=2500 威望，解锁 10 / 10，凭证图 x13611191 / x13612191）。
 * 没有食神谱、图鉴与真爱结晶；转职变化拆进 [traits]，[notes] 留空。
 *
 * 售后服务：没有攻击力星级表，不挂拐卡槽位、不做攻击力计算；技能提升的「火苗单值」
 * 只展示原始数值，不做增幅计算。
 */
internal object ZhaZhaMushroomCard : DefenseCard {

    override val id: String = "x11120680"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "炸炸菇",
            image = "x11120680",
            stage = CardStage.Base,
            ability = "通过爆炸将周围的蘑菇障碍物变为美食能量",
        ),
        CardForm(
            name = "魔王炸炸菇",
            image = "x1112068e",
            stage = CardStage.First,
            ability = "爆炸附加伤害",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物）",
        energy = "75",
        subCard = "差卡😡",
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
                        50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 38.0, 35.0,
                        32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
                        7.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：Lv0~Lv8 共 9 级；火苗单值只展示原始数值，不做增幅计算。
    override val skill: CardSkill = CardSkill(
        title = "火苗单值",
        detail = "火苗单值",
        values = skillValues(
            5.0, 6.0, 7.0, 8.0, 9.0, 10.0, 11.0, 12.0,
            15.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12260310", "x12260320", "x12260330", "x12260340"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证：只有一转，按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "1250",
            totalPrice = "2500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611191", layer = "10"),
                TransferCertificatePiece(image = "x13612191", layer = "10"),
            ),
        ),
    )

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "作用范围", content = "3×3"),
        CardTrait(title = "一转", content = "附加1000物理伤害"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 火苗朵数 = 蘑菇数量
    """.trimIndent()

    override val relatedCards: List<RelatedCard> = emptyList()

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
