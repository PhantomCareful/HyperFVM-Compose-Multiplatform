package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CardCookery
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardDecompose
import com.careful.hyperfvm.compose.data.cardDetail.CardForm
import com.careful.hyperfvm.compose.data.cardDetail.CardProfile
import com.careful.hyperfvm.compose.data.cardDetail.CardSkill
import com.careful.hyperfvm.compose.data.cardDetail.CardStage
import com.careful.hyperfvm.compose.data.cardDetail.CardTrait
import com.careful.hyperfvm.compose.data.cardDetail.CrystalKind
import com.careful.hyperfvm.compose.data.cardDetail.CrystalValues
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificatePiece
import com.careful.hyperfvm.compose.data.cardDetail.relatedFusionCard
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars

/**
 * 巧克力大炮：普通卡（炸弹I类/轰炸型）。
 *
 * 形态：巧克力大炮 → 节能巧克力大炮 → 死神大炮；不转按一定频率发射巧克力炸弹轰炸老鼠
 * （需要以巧克力投手 / 8 周年蛋糕为底座），一转「能量守恒(不+)」，二转连射 2 发炮弹。
 * 星级曲线（0~16 星），只有「不转间隔」「二转间隔」两条攻击间隔曲线；M / U 没有数据。
 * 技能 Lv0~Lv8 共 9 级。转职凭证按价格与解锁层数拆分（一转凭证 950×2、二转凭证 3500×3）。
 * 没有可展示的分解兑换数据。食神谱记在 [cookeries]（巧克力雪球：攻击间隔减少 1 秒、
 * 冷却时间减少 2 秒，勾选后参与攻击间隔行与冷却列的计算）。真爱结晶「巧克力大炮结晶」
 * 在游戏内实测不生效：开关固定禁用（`enabled = false`），标题与摘要换成不可用提示，
 * 也不参与任何计算。
 *
 * 售后服务：固定位置轰炸（所在行左数第八格），对普通鼠军是恒定 900 灰烬爆炸
 * （对精英鼠军另加品阶附加攻击力，见融合卡 [CrispyHeartDeathCannonCard]），没有攻击力星级表，
 * 不吃任何增幅、不参与攻击力计算，不挂拐卡槽位。
 *
 * 相关卡片：二转（死神大炮）是金卡盖亚神使的合成材料之一，同时也是融合卡「脆心死神大炮」
 * 初级融合的材料，两边都通过「相关卡片」互跳（[relatedFusionCard] / [relatedGoldenCard]）。
 */
internal object ChocolateCannonCard : DefenseCard {

    override val id: String = "x11930030"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "巧克力大炮",
            image = "x11930030",
            stage = CardStage.Base,
            ability = "按一定频率发射出巧克力炸弹轰炸老鼠(需要放在巧克力投手上)",
        ),
        CardForm(
            name = "节能巧克力大炮",
            image = "x1193003e",
            stage = CardStage.First,
            ability = "能量守恒(不+)",
        ),
        CardForm(
            name = "死神大炮",
            image = "x1193003f",
            stage = CardStage.Second,
            ability = "连射2发炮弹",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "炸弹I类/轰炸型",
        energy = "300+/300/300",
        subCard = "好卡😀",
    )

    // 星级：0~16 星，「不转间隔」「二转间隔」两条攻击间隔曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击间隔(不转、二转)",
            kind = StatKind.AttackInterval,
            rows = listOf(
                StatRow(
                    label = "不转间隔",
                    kind = StatKind.AttackInterval,
                    values = stars(
                        35.0, 34.0, 33.0, 32.0, 31.0, 30.0, 29.0, 27.0,
                        25.0, 23.0, 21.0, 19.0, 17.0, 15.0, 13.0, 11.0,
                        9.0,
                    ),
                ),
                StatRow(
                    label = "二转间隔",
                    kind = StatKind.AttackInterval,
                    values = stars(
                        35.0, 34.0, 33.0, 32.0, 30.0, 28.0, 26.0, 24.0,
                        22.0, 20.0, 18.0, 15.0, 13.0, 10.0, 8.0, 5.0,
                        3.0,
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
            50.0, 47.0, 44.0, 41.0, 38.0, 35.0, 32.0, 29.0,
            26.0,
        ),
        costs = listOf(400, 600, 800, 1000, 1200, 1400, 1600, 8000),
        costImages = listOf("x12211010", "x12211020", "x12211030", "x12211040"),
    )

    // 这张卡没有分解兑换数据。
    override val decompose: CardDecompose? = null

    // 转职凭证按解锁层数拆分。
    override val certificates: List<TransferCertificate> = listOf(
        TransferCertificate(
            title = "一转凭证",
            unitPrice = "950",
            totalPrice = "1900",
            pieces = listOf(
                TransferCertificatePiece(image = "x13611031", layer = "30"),
                TransferCertificatePiece(image = "x13612031", layer = "45"),
            ),
        ),
        TransferCertificate(
            title = "二转凭证",
            unitPrice = "3500",
            totalPrice = "10500",
            pieces = listOf(
                TransferCertificatePiece(image = "x13621031", layer = "65"),
                TransferCertificatePiece(image = "x13622031", layer = "70"),
                TransferCertificatePiece(image = "x13623031", layer = "80"),
            ),
        ),
    )

    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/1/2"),
        CardTrait(title = "攻击范围", content = "3×3"),
        CardTrait(title = "攻击力", content = "**恒定900灰烬爆炸（结晶无效）**"),
        CardTrait(title = "二转", content = "攻击间隔缩短"),
        CardTrait(title = "需要底座", content = "以巧克力投手、8周年蛋糕为底座"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(
            name = "巧克力雪球",
            effect = "攻击间隔减少1秒、冷却时间减少2秒",
            image = "card_data_cookery_2_6",
        ),
    )

    override val collections: List<String> = emptyList()

    // 真爱结晶「巧克力大炮结晶」游戏内实测不生效：开关固定禁用，标题与摘要换成不可用提示，
    // 也不参与任何计算。
    override val crystal: CardCrystal = CardCrystal(
        name = "巧克力大炮结晶",
        image = "x14900015",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
        enabled = false,
        switchTitle = "此结晶不可用",
        switchSummary = "攻击力恒定900灰烬爆炸",
    )

    override val notes: String = """
        ## 附加说明
        - 无目标也会攻击，子弹落在所在行第8列
        - 目前游戏内没有与其相同类型的卡片
        - 没有高星带谱二转不推荐使用
        - 新手活动和VIP7各会送一个，一个用于使用/收藏，另一个用于合成**巧克力雪球**
    """.trimIndent()

    // 相关卡片：二转死神大炮既是金卡「盖亚神使」的原材料之一，也是融合卡「脆心死神大炮」
    // 初级融合的材料；写成 getter，金卡、融合卡与原材料互相引用，初始化值会在 object
    // 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(GaiaEnvoyCard) +
            relatedFusionCard(CrispyHeartDeathCannonCard, CardStage.FusionInitial)

    // 伤害是固定 900 灰烬爆炸、没有攻击力星级表：不挂拐卡槽位，也不做攻击力计算。
    override val amplifierSlots: List<AmplifierSlot> = emptyList()
}
