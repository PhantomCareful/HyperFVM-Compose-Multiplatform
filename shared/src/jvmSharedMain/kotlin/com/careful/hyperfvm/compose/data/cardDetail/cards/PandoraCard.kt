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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 潘多拉：金卡（炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸））。
 *
 * 形态：潘多拉（不转）→ 潘多拉魔盒（三转，毒气瘟疫的伤害提升 35%）→ 疫神·潘多拉（四转，毒气
 * 瘟疫范围增加 1 列）→ 至尊疫神（终转，爆炸范围扩大至全屏，同时扩散鼠疫 buff）。星级曲线
 * （0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持技能，没有转职凭证。
 * 分解兑换用金卡模板：货币是「神谕之石」，本体 4 形态 + 4 本技能书（占位图 `card_data_x`）+
 * 三 / 四 / 终转凭证各 3 张 + 进化凭证（占位图 `card_data_x`）。没有食神谱、图鉴与真爱结晶；
 * 转职变化拆进 [traits]，附加说明保存在 [notes]。
 *
 * 售后服务：固定 900 灰烬爆炸、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 */
internal object PandoraCard : DefenseCard {

    override val id: String = "x1112009a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "潘多拉",
            image = "x1112009a",
            stage = CardStage.Base,
            ability = "瞬间产生3×3范围内爆炸,在本行范围内留下毒气瘟疫",
        ),
        CardForm(
            name = "潘多拉魔盒",
            image = "x1112009b",
            stage = CardStage.Third,
            ability = "毒气瘟疫的伤害提升35%",
        ),
        CardForm(
            name = "疫神·潘多拉",
            image = "x1112009c",
            stage = CardStage.Fourth,
            ability = "毒气瘟疫范围增加1列",
        ),
        CardForm(
            name = "至尊疫神",
            image = "x1112009d",
            stage = CardStage.Final,
            ability = "爆炸范围扩大至全屏，同时扩散鼠疫buff",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "20000",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        energy = "255",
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
                        50.0, 48.0, 46.0, 44.0, 42.0, 40.0, 38.0, 35.0,
                        32.0, 29.0, 26.0, 23.0, 20.0, 17.0, 14.0, 11.0,
                        7.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 该防御卡不支持技能。
    override val skill: CardSkill = CardSkill.Unsupported

    // 分解兑换：货币是「神谕之石」；技能书与进化凭证是占位图 `card_data_x`，照录。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112009a", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x1112009b", decompose = 8, exchange = 0),
            DecomposeEntry(image = "x1112009c", decompose = 17, exchange = 0),
            DecomposeEntry(image = "x1112009d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13631096", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13632096", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13633096", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13641096", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13642096", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13643096", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13651096", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13652096", decompose = 28, exchange = 92),
            DecomposeEntry(image = "x13653096", decompose = 28, exchange = 92),
            // 进化凭证：图是占位符 `card_data_x`，照录。
            DecomposeEntry(image = "card_data_x", decompose = 0, exchange = 0),
        ),
    )

    // 没有转职凭证（金卡）。
    override val certificates: List<TransferCertificate> = emptyList()

    // 转职变化拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "爆炸+毒气", content = "4×3范围900灰烬爆炸后第0秒、1.7秒、2.9秒各造成1次900/1215/1215伤害毒气，范围1行；四转+1列且中心毒气无二倍伤害\n"),
        CardTrait(title = "爆炸+鼠疫", content = "终转全屏8000灰烬爆炸后每1秒造成 [初始体力 × 0.03 + 1215] 伤害鼠疫（上限1000000），共3次"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    override val relatedCards: List<RelatedCard> = emptyList()

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
