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
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 冰桶炸弹：普通卡（炸弹II类/瞬爆型/C.控制型）。
 *
 * 形态：冰桶炸弹 → 酸橙冰桶炸弹（爆炸后对全屏老鼠造成一次伤害）→ 杂果冰桶炸弹（极小几率直接
 * 冻死普通鼠军）。星级曲线（0~16 星），只有一条「冷却时间」曲线；M / U 没有数据。这张卡不支持
 * 技能，没有分解兑换数据；转职凭证按价格与解锁层数拆分。食神谱「冷烤火鸡」的增幅名单列了冰桶
 * 炸弹，记在 [cookeries]（冷却时间减少 1 秒）：基础资料的冷却写的是「可强化」（非数字），勾选后
 * 基础资料的冷却数值不变，直接减在星级表的冷却时间行上。没有图鉴与真爱结晶；转职变化拆进
 * [traits]，附加说明的「体力」「冰冻减速」两小节也拆进 [traits]。星级评价只取文字（卡片数据里
 * 跟在后面的宣传图不迁移）。
 *
 * 售后服务：固定伤害、没有攻击力星级表，不挂拐槽、不做攻击力计算。
 *
 * 相关卡片：二转（杂果冰桶炸弹）是融合卡「刺梨烧烤盘」灵魂融合的材料（[relatedFusionCard]）。
 */
internal object IceBucketBombCard : DefenseCard {

    override val id: String = "x11121020"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "冰桶炸弹",
            image = "x11121020",
            stage = CardStage.Base,
            ability = "爆炸后会冰冻住所有老鼠一段时间",
        ),
        CardForm(
            name = "酸橙冰桶炸弹",
            image = "x1112102e",
            stage = CardStage.First,
            ability = "爆炸后对全屏老鼠造成一次伤害",
        ),
        CardForm(
            name = "杂果冰桶炸弹",
            image = "x1112102f",
            stage = CardStage.Second,
            ability = "极小几率直接冻死普通鼠军",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "250",
        cooldown = "可强化",
        category = "炸弹II类/瞬爆型/C.控制型",
        energy = "75",
        subCard = "差卡😡/中卡😭/好卡😀",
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

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证按价格与解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "2500",
            totalPrice = "5000",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611276", layer = "25"),
                TransferCertificatePiece(image = "x13612276", layer = "30"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "7500",
            totalPrice = "22500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621276", layer = "80"),
                TransferCertificatePiece(image = "x13622276", layer = "80"),
                TransferCertificatePiece(image = "x13623276", layer = "80"),
            ),
        ),
    )

    // 转职变化拆进人话解释；附加说明的「体力」「冰冻减速」小节也拆进人话解释。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "一转", content = "全屏300投掷伤害"),
        CardTrait(title = "二转", content = "5%概率秒杀非精英鼠；死亡造成碎冰效果"),
        CardTrait(title = "冰冻减速", content = "全屏冰冻减速，先冰冻4秒，解除后再造成减速效果20秒"),
    )

    // 食神谱「冷烤火鸡」：冷却时间减少 1 秒（增幅名单里列了冰桶炸弹）。基础资料的冷却写的是
    // 「可强化」（非数字），勾选后基础资料的冷却数值不变，直接减在星级表的冷却时间行上。
    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "冷烤火鸡",
            effect = "冷却时间减少1秒",
            image = "card_data_cookery_2_7",
        ),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = ""

    // 相关卡片：二转（杂果冰桶炸弹）参与融合卡刺梨烧烤盘的灵魂融合；写成 getter，
    // 融合卡与材料卡互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedFusionCard(CactusGrillCard, CardStage.FusionSoul)

    // 没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
