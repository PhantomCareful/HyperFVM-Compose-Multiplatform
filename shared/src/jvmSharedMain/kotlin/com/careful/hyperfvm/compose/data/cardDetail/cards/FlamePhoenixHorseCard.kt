package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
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
import com.careful.hyperfvm.compose.data.cardDetail.fixedPathSlot
import com.careful.hyperfvm.compose.data.cardDetail.relatedGoldenCard
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot
import com.careful.hyperfvm.compose.data.cardDetail.zodiacDecompose

/**
 * 炎凰马：生肖卡（直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类），
 * CSV `card_data_4.csv` 的「炎凰马」一行。
 *
 * 形态：炎凰马 → 白炽炎凰马 → 焚天炎凰马。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「不转」「二转」两条攻击力行分别对应不转与二转形态（一转没有单独的曲线）。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；CSV 没记技能书，
 * 技能书图取分解兑换表里的 `decompose_image_id_skill_1..4`。
 * 这张表里没有凭证的价格与解锁层数，凭证一栏留空。
 * 分解兑换取自 `decompose_*` / `get_*`：两组数量全是 0（游戏里还没上架），照录 12 行。
 * 食神谱「米其林雀烧」记在 [cookeries]。
 * `card_desc.xml` 里没有这张卡的结晶道具，真爱结晶留空。
 *
 * 售后服务：火凤凰沿固定轨迹飞行（[AttackRoutes.FixedPath]），
 * CSV 的拐卡名单是「固定轨迹增幅卡」，挂固定轨迹槽（[fixedPathSlot]，
 * 音盒马 / 浮生茶 / 阿斯特神使三张任选）与全能槽（战旗马）；
 * 子弹不可过火、不可反弹，不挂反弹槽。
 */
internal object FlamePhoenixHorseCard : DefenseCard {

    override val id: String = "x11122780"

    override val kind: CardKind = CardKind.Zodiac

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "炎凰马",
            image = "x11122780",
            stage = CardStage.Base,
            ability = "召唤2只火凤凰沿着交互式固定轨迹攻击沿途鼠军",
        ),
        CardForm(
            name = "白炽炎凰马",
            image = "x1112278e",
            stage = CardStage.First,
            ability = "卡片数量≥7时，额外增加1条轨迹",
        ),
        CardForm(
            name = "焚天炎凰马",
            image = "x1112278f",
            stage = CardStage.Second,
            ability = "攻击力提高，附加灰烬特效",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "7",
        category = "直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类",
        energy = "320",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(不转、二转)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "不转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        75.0, 85.0, 95.0, 110.0, 130.0, 150.0, 170.0, 200.0,
                        250.0, 300.0, 400.0, 500.0, 650.0, 800.0, 1000.0, 1200.0,
                        1400.0,
                    ),
                ),
                StatRow(
                    label = "二转攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        112.0, 127.0, 142.0, 165.0, 195.0, 225.0, 255.0, 300.0,
                        375.0, 450.0, 600.0, 750.0, 975.0, 1200.0, 1500.0, 1800.0,
                        2100.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；
    // 技能书图取分解兑换表里的 decompose_image_id_skill_1..4。
    override val skill: CardSkill = CardSkill(
        title = "攻击间隔",
        detail = "攻击间隔",
        values = skillValues(
            3.5, 3.45, 3.4, 3.35, 3.3, 3.2, 3.1, 3.0,
            2.5,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12291210", "x12291220", "x12291230", "x12291240"),
    )

    // 分解兑换：CSV 的 decompose_* / get_* 两组数量全是 0，照录 12 行。
    override val decompose: CardDecompose = zodiacDecompose(
        currency = "生肖宝珠",
        forms = forms,
        entries = listOf(
            DecomposeEntry(image = "x11122780", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112278e", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x1112278f", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12291210", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12291220", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12291230", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x12291240", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13611318", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13612318", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13621318", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13622318", decompose = 0, exchange = 0),
            DecomposeEntry(image = "x13623318", decompose = 0, exchange = 0),
        ),
    )

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change，子弹数量、一转竖向子弹与二转击杀灰烬各一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量(单方向)", content = "1"),
        CardTrait(
            title = "一转",
            content = "在场7只后，场上攻击力最高的1只炎凰马每5秒在右上方召唤2发竖向子弹攻击7~9列，8列受击2次",
        ),
        CardTrait(title = "二转", content = "击杀灰烬"),
    )

    override val cookeries: List<CardCookery> = listOf(
        CardCookery(name = "米其林雀烧", effect = "攻击力提升30%", image = "card_data_cookery_3_44"),
    )

    override val collections: List<String> = emptyList()

    override val notes: String = """
        ## 子弹方向
        - 子弹从场地左右两边对向飞出，飞至对向场地边界后原路折返，攻击沿途上中下3行陆军；中路受击4次,上下路受击2次
        ## 附加说明
        - **可穿岩浆**
        - 无论有无鼠军都会定间隔一直攻击
        - 无法攻击未显形的幽灵鼠、非主流鼠
    """.trimIndent()

    // 相关卡片：这张卡是合成金卡神农氏神使的必要素材，反向入口用金卡的不转形态；
    // 写成 getter，金卡与原材料互相引用，初始化值会在 object 初始化时互相触发。
    override val relatedCards: List<RelatedCard>
        get() = relatedGoldenCard(ShennongEnvoyCard)

    // 拐卡名单是「固定轨迹增幅卡」：走固定轨迹路线，挂固定轨迹槽与全能槽；
    // 不可过火、不可反弹，不挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(fixedPathSlot(), universalSlot())

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.FixedPath
}
