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
import com.careful.hyperfvm.compose.data.cardDetail.goldenDecompose
import com.careful.hyperfvm.compose.data.cardDetail.relatedMaterials
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 混沌神使：金卡（杂项类/吞噬类），CSV `card_data_3.csv` 的「混沌神使」一行。
 *
 * 形态：混沌神使 → 混沌圣神 → 上古神·混沌 → 至尊上古神（不转 / 三转 / 四转 / 终转）。
 * 星级曲线取自 `star` / `star_detail` / `star_N`（0~16 星 + Max 3 / Ultra 2），只有一条「消化时间」曲线。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；
 * CSV 没有 `skill_image_id`，技能书图取 `decompose_image_id_skill_*`。
 * 分解兑换取自 `decompose_*` / `get_*`，货币是「神谕之石」；凭证一栏留空。
 * `support_1` / `support_2` 都是「无」，没有金卡援护数据；没有食神谱、图鉴与真爱结晶。
 * `additional_info` 的附加说明带一张「🤢无法吞噬🤢」单列表格，Markdown 原文保留在 [notes]，
 * 小贴士弹层的 MarkdownText 按表格渲染。
 * 吞噬类没有拐卡数据：不挂拐卡槽位，也不做攻击力计算。
 *
 * 相关卡片：两张原材料卡是吞噬龙与香辣年糕蟹（[relatedMaterials]）。
 */
internal object ChaosEnvoyCard : DefenseCard {

    override val id: String = "x1112230a"

    override val kind: CardKind = CardKind.Golden

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "混沌神使",
            image = "x1112230a",
            stage = CardStage.Base,
            ability = "融合地面上大量鼠军，然后消化掉，被啃咬死亡后产生爆炸",
        ),
        CardForm(
            name = "混沌圣神",
            image = "x1112230b",
            stage = CardStage.Third,
            ability = "爆炸范围和吞噬伤害提升",
        ),
        CardForm(
            name = "上古神·混沌",
            image = "x1112230c",
            stage = CardStage.Fourth,
            ability = "吞噬老鼠类型和范围提升",
        ),
        CardForm(
            name = "至尊上古神",
            image = "x1112230d",
            stage = CardStage.Final,
            ability = "吞噬能力再次提升",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "杂项类/吞噬类",
        energy = "205",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16 / star_M / star_U，只有一条「消化时间」曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "消化时间",
            kind = StatKind.Cooldown,
            rows = listOf(
                StatRow(
                    label = "消化时间",
                    kind = StatKind.Cooldown,
                    values = stars(
                        35.0, 34.0, 33.0, 32.0, 31.0, 30.0, 28.0, 26.0,
                        24.0, 22.0, 20.0, 18.0, 16.0, 13.0, 10.0, 7.0,
                        4.0, 3.0, 2.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // CSV 没有 skill_image_id，技能书图取 decompose_image_id_skill_*。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            35.0, 32.0, 29.0, 26.0, 23.0, 19.0, 15.0, 11.0,
            7.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12265010", "x12265020", "x12265030", "x12265040"),
    )

    // 分解兑换：CSV 的 decompose_* 是分解所得，get_* 是兑换所需。
    override val decompose: CardDecompose = goldenDecompose(
        currency = "神谕之石",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x1112230a", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112230b", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112230c", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112230d", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265010", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265020", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265030", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12265040", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611240", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13612240", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13613240", decompose = 2, exchange = 0),
            DecomposeEntry(image = "x13621240", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13622240", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13623240", decompose = 3, exchange = 0),
            DecomposeEntry(image = "x13631240", decompose = 28, exchange = 0),
            DecomposeEntry(image = "x13632240", decompose = 28, exchange = 118),
            DecomposeEntry(image = "x13633240", decompose = 28, exchange = 118),
            // 进化凭证：`decompose_compose` / `get_compose`。
            DecomposeEntry(image = "x12101300", decompose = 2, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，前三条不带阶段前缀的只有正文（title = null）。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "吸取范围", content = "自身右边第1格为中心5×5，四转后上下各延伸5×1格"),
        CardTrait(
            title = "吞噬伤害",
            content = "秒杀普通鼠军，对被吸和前方1格的**精英鼠军**造成4500/6000/6000/9000伤害（两次伤害可叠加），不响应BOSS",
        ),
        CardTrait(title = "死亡爆炸", content = "死亡造成3×3/5×5/5×5/5×5灰烬爆炸"),
        CardTrait(title = "四转追加", content = "（神风）幽灵鼠、（僵尸）非主流鼠、（变异）熊孩子鼠、黏团鼠、各种鼹鼠"),
        CardTrait(title = "终转追加", content = "炎团鼠、执念鼠、开路鼠；其余老鼠基础形态即可吞噬"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    override val attributes: List<CardAttribute> = emptyList()

    override val notes: String = """
        ## 附加说明
        - 吞咽+吸取动画约占2.7秒

        |🤢无法吞噬🤢|
        |:----:|
        |爆米花鼠|
        |迷雾鼠|
        |占卜师鼠|
        |吟游鼠|
        |健将鼠|
        |水弹工程车|
        |怪盗鼠|
        |沙影岩|
        |蛤蟆骑士鼠|
        |变异原始巨人鼠|
        |变异镖枪巨人鼠|
        |变异特洛伊木马|
        |符咒鼠|
        |织布机鼠|
        |药罐鼠|
    """.trimIndent()

    // 相关卡片：CSV 的 name_1_1 / name_1_2 指到这张金卡的两张原材料卡（二转形态：
    // 成年吞噬龙、厨神年糕蟹）；写成 getter，金卡与原材料互相引用，初始化值会在 object
    // 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedMaterials(DevourDragonCard, SpicyRiceCakeCrabCard)

    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
