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
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 猫猫盘：生肖卡，承载类/木盘类，CSV `card_data_4.csv` 的「猫猫盘」一行。
 *
 * 形态：猫猫盘 → 光能猫猫盘（不再消耗能量）→ 无敌猫猫盘（消失后产生3×3十字爆炸）。
 * 星级表只有一条体力曲线，与木盘子同档。
 * CSV 的 `skill` 写的是「该防御卡不支持技能」，技能一栏不展示。
 * 分解兑换取自 `decompose_*` / `get_*`：两组数量全是 0（游戏里还没上架），
 * 技能书图在 CSV 里是占位符 `card_data_x`，照录。
 * CSV 的 `additional_info` 是「无」，没有食神谱、图鉴与附加说明。
 * 二转「无敌猫猫盘」是融合卡「葡萄味软糖」灵魂融合的材料（[relatedFusionCard]）。
 *
 * 承载卡不发子弹、也不参与攻击力计算，拐槽留空。
 */
internal object CatPlateCard : DefenseCard {

    override val id: String = "x11370050"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "猫猫盘",
            image = "x11370050",
            stage = CardStage.Base,
            ability = "放在水面上，用于承载其他卡片",
        ),
        CardForm(
            name = "光能猫猫盘",
            image = "x1137005e",
            stage = CardStage.First,
            ability = "不再消耗能量",
        ),
        CardForm(
            name = "无敌猫猫盘",
            image = "x1137005f",
            stage = CardStage.Second,
            ability = "消失后产生3×3十字爆炸",
        ),
    )

    // 耗能取自 CSV 的 `price` 列：不转 25，一转后不耗能。
    override val profile: CardProfile = CardProfile(
        health = "可强化",
        cooldown = "7",
        category = "承载类/木盘类",
        energy = "25/0/0",
        subCard = "中卡😭",
    )

    // 星级：CSV 的 star / star_detail / star_0..16；star_M / star_U 都是 null。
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

    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：CSV 的 decompose_* / get_* 两组数量全是 0，图照录。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11370050", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1137005e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1137005f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611157", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612157", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621157", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622157", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623157", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "二转", content = "死亡造成3×3灰烬爆炸，不可铲触"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = ""

    // 相关卡片：二转是葡萄味软糖灵魂融合的材料；写成 getter，两边互相引用。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(GrapeGummyCard, CardStage.FusionSoul)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
