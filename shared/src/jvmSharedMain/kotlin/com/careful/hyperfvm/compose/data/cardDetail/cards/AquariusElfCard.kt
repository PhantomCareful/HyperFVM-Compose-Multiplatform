package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardCollectionSwitch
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
import com.careful.hyperfvm.compose.data.cardDetail.constellationDecompose
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 水瓶座精灵：星座卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：水瓶座精灵 → 水瓶座战将（爆炸伤害增加 30%）→ 水瓶座星宿（增加 1 列的爆炸范围）。
 * 星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职
 * 凭证。分解兑换的货币是「星座碎片」（本体 3 形态 + 4 本技能书占位图 `card_data_x` + 一转 /
 * 二转凭证 5 张，数值全 0）。没有食神谱与真爱结晶；转职变化拆进 [traits]，附加说明保存在
 * [notes]。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。图鉴加成
 * （攻击力提升 5%，星座卡收集点≥9 可激活）记在 [collections]，但开关参考真爱结晶的不可用
 * 样式固定禁用（[collectionSwitch]）：所有可转职且转职带伤害加成的炸弹实际效果为
 * 900 点经典灰烬 + 270 点平射伤害（附带击杀灰烬），这项图鉴没有必要参与计算。
 */
internal object AquariusElfCard : DefenseCard {

    override val id: String = "x11120074"

    override val kind: CardKind = CardKind.Constellation

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "水瓶座精灵",
            image = "x11120074",
            stage = CardStage.Base,
            ability = "进化版超级炸弹，对十字范围造成巨大伤害！",
        ),
        CardForm(
            name = "水瓶座战将",
            image = "x1112007e",
            stage = CardStage.First,
            ability = "爆炸伤害增加30%",
        ),
        CardForm(
            name = "水瓶座星宿",
            image = "x1112007f",
            stage = CardStage.Second,
            ability = "增加1列的爆炸范围",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "250",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "150/200/250",
        subCard = "好卡😀",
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
                        30.0, 29.0, 28.0, 27.0, 26.0, 25.0, 24.0, 23.0,
                        22.0, 20.0, 18.0, 16.0, 14.0, 12.0, 10.0, 8.0,
                        7.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「星座碎片」；技能书是占位图 `card_data_x`，数值全 0，照录。
    override val decompose: CardDecompose = constellationDecompose(
        currency = "星座碎片",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11120074", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112007e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112007f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611063", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612063", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621063", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622063", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623063", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（星座卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸范围", content = "5×5十字/5×5十字/横向5格+1列**（中心均2倍伤）**"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    // 图鉴（新版收集点口径，格式为「加成，激活条件」）：开关固定禁用，见 [collectionSwitch]。
    override val collections: List<String> = listOf(
        "攻击力提升5%，星座卡收集点≥9可激活",
    )

    // 图鉴加成参考真爱结晶的不可用样式：开关固定禁用（enabled = false），标题与摘要换成
    // 不参与计算的提示，也不参与任何计算（旧存档勾选过也不生效）。
    override val collectionSwitch: CardCollectionSwitch = CardCollectionSwitch(
        enabled = false,
        switchTitle = "此加成没有必要参与计算",
        switchSummary = "所有可转职且转职带伤害加成的炸弹实际效果为：900点经典灰烬+270点平射伤害（附带击杀灰烬）",
    )

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
