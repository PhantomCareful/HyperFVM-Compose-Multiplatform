package com.careful.hyperfvm.compose.data.cardDetail.cards

import com.careful.hyperfvm.compose.data.cardCatalog.CardKind
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoute
import com.careful.hyperfvm.compose.data.cardDetail.AttackRoutes
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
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
import com.careful.hyperfvm.compose.data.cardDetail.StatBlock
import com.careful.hyperfvm.compose.data.cardDetail.StatKind
import com.careful.hyperfvm.compose.data.cardDetail.StatRow
import com.careful.hyperfvm.compose.data.cardDetail.TransferCertificate
import com.careful.hyperfvm.compose.data.cardDetail.reboundSlot
import com.careful.hyperfvm.compose.data.cardDetail.skillValues
import com.careful.hyperfvm.compose.data.cardDetail.stars
import com.careful.hyperfvm.compose.data.cardDetail.straightSlot
import com.careful.hyperfvm.compose.data.cardDetail.throwSlot
import com.careful.hyperfvm.compose.data.cardDetail.universalSlot

/**
 * 蜂蜜史莱姆：普通卡（杂项类/衍生类），CSV `card_data_1.csv` 的「蜂蜜史莱姆」一行。
 *
 * 形态：蜂蜜史莱姆 → 蜂糖史莱姆 → 蜂王浆史莱姆。
 * 星级曲线取自 CSV 的 `star` / `star_detail` / `star_N`（0~16 星），
 * 「蜂蜜史莱姆」「狂暴小史莱姆」两条攻击力行分别对应本体与召唤物。
 * 技能数据取自 `skill_N` 与 `skill_count_N`，Lv0~Lv8 共 9 级；技能书是 `skill_image_id_1..4`。
 * `card_data_1.csv` 没有分解字段、CSV 的 `transfer_certificate_info` 是「无」，
 * 分解与凭证两栏都留空（`card_desc.xml` 有转职凭证道具图，但没有价格与解锁层数）。
 * 没有食神谱与图鉴。
 *
 * 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「蜂蜜史莱姆结晶」（0x14900133）补，
 * 「嵌入真爱谱中，可以加强蜂蜜史莱姆的攻击力」→ 攻击力 ×1.01~×1.5。
 *
 * 售后服务：两条攻击力行各吃一种子弹类增幅——蜂蜜史莱姆的蜂蜜子弹（3×3 十字溅射
 * 同样吃投手增幅）走投掷增幅，狂暴小史莱姆的平射子弹走平射增幅
 * （[AttackRoutes.HoneySlime] 按行配路，两行不会串列）。狂暴小史莱姆的平射子弹
 * 能被反弹、吃反弹增伤；蜂蜜史莱姆本体是投掷物，本体行用 `rebound = false` 关掉反弹附伤。
 * 这张卡同时挂平射槽、投掷槽与反弹槽，另加全能槽。
 */
internal object HoneySlimeCard : DefenseCard {

    override val id: String = "x11120880"

    override val kind: CardKind = CardKind.Normal

    override val forms: List<CardForm> = listOf(
        CardForm(
            name = "蜂蜜史莱姆",
            image = "x11120880",
            stage = CardStage.Base,
            ability = "向前方投射蜂蜜子弹，并且每隔一段时间在周围复制出一个狂暴史莱姆",
        ),
        CardForm(
            name = "蜂糖史莱姆",
            image = "x1112088e",
            stage = CardStage.First,
            ability = "本体子弹+1",
        ),
        CardForm(
            name = "蜂王浆史莱姆",
            image = "x1112088f",
            stage = CardStage.Second,
            ability = "1格同时可复制出2个狂暴史莱姆",
        ),
    )

    override val profile: CardProfile = CardProfile(
        health = "50",
        cooldown = "技能可提升",
        category = "杂项类/衍生类",
        energy = "230",
        subCard = "好卡😀",
    )

    // 星级：CSV 的 star / star_detail / star_0..16，大标题写「攻击力(蜂蜜史莱姆、狂暴小史莱姆)」，
    // 本体与召唤物各占一条曲线。
    override val blocks: List<StatBlock> = listOf(
        StatBlock(
            title = "攻击力(蜂蜜史莱姆、狂暴小史莱姆)",
            kind = StatKind.Attack,
            rows = listOf(
                StatRow(
                    label = "蜂蜜史莱姆攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        100.0, 120.0, 140.0, 160.0, 180.0, 210.0, 240.0, 270.0,
                        360.0, 450.0, 540.0, 630.0, 720.0, 810.0, 960.0, 1120.0,
                        1300.0,
                    ),
                ),
                StatRow(
                    label = "狂暴小史莱姆攻击力",
                    kind = StatKind.Attack,
                    values = stars(
                        13.0, 14.0, 16.0, 18.0, 21.0, 24.0, 27.0, 30.0,
                        40.0, 50.0, 60.0, 70.0, 90.0, 110.0, 130.0, 150.0,
                        170.0,
                    ),
                ),
            ),
        ),
    )

    override val tiers: List<StatBlock> = emptyList()

    // 技能：CSV 的 skill / skill_N / skill_count_N，Lv0~Lv8 共 9 级；技能书是 skill_image_id_1..4。
    override val skill: CardSkill = CardSkill(
        title = "冷却时间",
        detail = "冷却时间",
        values = skillValues(
            25.0, 24.0, 23.0, 22.0, 20.0, 18.0, 15.0, 12.0,
            7.0,
        ),
        costs = listOf(1000, 1500, 2000, 2500, 3000, 3500, 4000, 8000),
        costImages = listOf("x12261910", "x12261920", "x12261930", "x12261940"),
    )

    override val decompose: CardDecompose? = null

    override val certificates: List<TransferCertificate> = emptyList()

    // 人话解释：CSV 的 transfer_change 一条。
    override val traits: List<CardTrait> = listOf(
        CardTrait(title = "子弹数量", content = "1/2/2"),
    )

    override val cookeries: List<CardCookery> = emptyList()

    override val collections: List<String> = emptyList()

    // 真爱结晶：CSV 不记这一项，按 `card_desc.xml` 的「蜂蜜史莱姆结晶」（0x14900133）补，
    // 「嵌入真爱谱中，可以加强蜂蜜史莱姆的攻击力」→ 攻击力 ×1.01~×1.5。
    override val crystal: CardCrystal = CardCrystal(
        name = "蜂蜜史莱姆结晶",
        image = "x14900133",
        kind = CrystalKind.Attack,
        values = CrystalValues.Attack,
    )

    override val attributes: List<CardAttribute> = emptyList()

    // 附加说明与「小史莱姆生成说明」取自 CSV additional_info 的两个 🤔 小节；
    // 文案已按实际规则修正：狂暴小史莱姆去掉没有数值的「在场时间」，
    // 生成说明补上「星级跟随母体、在场 20 秒后消失」，两个小节不空行。
    override val notes: String = """
        ## 附加说明
        - 蜂蜜史莱姆：攻击间隔2.5秒、3×3十字30%溅射（吃投手增幅）
        - 狂暴小史莱姆：子弹数5、攻击间隔1秒、可过火
        ## 小史莱姆生成说明
        - 每10秒在周围3×3右上格顺时针召唤1/1/2个狂暴小史莱姆，星级跟随母体，在场20秒后消失
        - 不会在已经占用的地方召唤
    """.trimIndent()

    // 拐卡名单是「平射增幅卡 / 投手增幅卡」：本体蜂蜜子弹吃投掷增幅、狂暴小史莱姆吃平射增幅；
    // 狂暴小史莱姆的平射子弹能被反弹、吃反弹增伤（本体投掷物不可反弹，本体行由
    // AttackRoutes.HoneySlime 关掉 rebound），挂反弹槽。
    override val amplifierSlots: List<AmplifierSlot> = listOf(
        straightSlot(),
        throwSlot(),
        universalSlot(),
        reboundSlot(),
    )

    override val attackRoutes: List<AttackRoute>
        get() = AttackRoutes.HoneySlime
}
