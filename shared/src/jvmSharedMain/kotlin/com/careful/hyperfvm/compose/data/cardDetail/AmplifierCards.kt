package com.careful.hyperfvm.compose.data.cardDetail

import com.careful.hyperfvm.compose.data.cardDetail.cards.AsterEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.AuroraEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.BlueberrySignalTowerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.CactusGrillCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.CauldronSnakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.CherryPuddingCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.DragonWhiskerNoodleCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.EnergyCatCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FirePotCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FireflyWardLanternCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FiveElementSnakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FlameRabbitCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FloatingTeaCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FreyrEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FruitTowerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.GrainHarvestCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.JellyCowCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.LokiEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.MugwortCakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.MusicBoxHorseCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.PigBoosterCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.PuddingDogCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.TaurusElfCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.ThetisEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.WarBannerHorseCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.WarmStovePupCard

/**
 * 名单口径统一的增幅卡组。
 *
 * 攻击卡做「售后服务」时，只需要知道自己吃哪一类增幅，就能按类别一次取到整组候选，
 * 不必在每张攻击卡里重复抄一遍拐卡名单：
 * - 平射 / 投掷 是子弹类增幅，按子弹弹道整类生效；
 * - 固定轨迹 / 产能 / 五向 是名单类增幅，按卡片类别整类生效；
 * - 全能增幅只有战旗马（11 周年美食盒子先不收录），按额外一份总攻击力生效；
 * - 反弹增伤是固定加值：子弹被反弹时额外增伤，不分方向。
 *
 * 追踪 / 喷壶不在这里分组——它们的增幅名单在每张卡之间都有细微差别
 * （限定形态、限定弹道、只认某几张卡），仍由攻击卡自己的
 * [DefenseCard.amplifierSlots] 逐张声明。
 *
 * 组内卡片按 [CardLibrary.cards] 的登记顺序排列（chip 行也按这个顺序展开），
 * 调整顺序时直接改对应列表、并保持与登记表一致；组与组之间的先后不属于这里，
 * 由槽位的公式顺序决定（见 `List<AmplifierSlot>.inFormulaOrder()`）。
 */
internal object AmplifierCards {

    /**
     * 平射增幅卡。
     *
     * 能量喵同时有平射与投掷两套倍率（[DefenseCard.blocks] 里两个块），两个组里各出现一次；
     * 坩埚蛇的类别只写到「子弹类增幅」，但能力是给穿过的直线子弹附魔，按平射归组。
     */
    val straight: List<DefenseCard> = listOf(
        FirePotCard,
        CactusGrillCard,
        TaurusElfCard,
        LokiEnvoyCard,
        WarmStovePupCard,
        CauldronSnakeCard,
        EnergyCatCard,
    )

    /** 投掷增幅卡；能量喵的两套倍率见 [straight]。 */
    val thrown: List<DefenseCard> = listOf(
        PigBoosterCard,
        EnergyCatCard,
        BlueberrySignalTowerCard,
        FruitTowerCard,
        AuroraEnvoyCard,
    )

    /** 固定轨迹增幅卡。 */
    val fixedPath: List<DefenseCard> = listOf(
        MusicBoxHorseCard,
        FloatingTeaCard,
        AsterEnvoyCard,
    )

    /**
     * 产能增幅卡。
     *
     * 炎焱兔按星级表的增幅倍率曲线（0~16 星）；防萤草灯笼只有二转「圣辉防萤草灯」生效，
     * 固定 ×1.3、不看星级（数据由卡片自己的 [DefenseCard.fixedAmplifier] 给出）。
     * 组内顺序按 [CardLibrary.cards] 的登记顺序（防萤草灯笼在炎焱兔之前）。
     */
    val production: List<DefenseCard> = listOf(FireflyWardLanternCard, FlameRabbitCard)

    /**
     * 五向增幅卡。
     *
     * 五向增幅按「5 方向类型卡片」整类生效；四方向 / 多向类卡（威风虎）不在这份名单里，
     * 只吃丰饶神三转及之后的形态（见 [multiDirectionFiveWaySlot]）。
     * 水管卡只往前后打，不在五向名单里。
     */
    val fiveWay: List<DefenseCard> = listOf(
        DragonWhiskerNoodleCard,
        GrainHarvestCard,
        FiveElementSnakeCard,
        FreyrEnvoyCard,
    )

    /**
     * 全能增幅卡。
     *
     * 全能增幅是「额外一份总攻击力」：新战场旗马的数值是附加倍率（0.38 即 +38%），
     * 不并进子弹 / 名单链条，落在攻击力公式最后一项。
     * 11 周年美食盒子也是全能增幅，先不收录，只排战旗马。
     */
    val universal: List<DefenseCard> = listOf(WarBannerHorseCard)

    /**
     * 反弹增伤卡。
     *
     * 子弹被反弹时按卡片自己的星级曲线附加固定伤害，落在攻击力公式外层的「反弹」一项；
     * 本文只排「反弹类」的 1 张金卡与 4 张原材料卡，游戏里还要求它们至少二转。
     */
    val rebound: List<DefenseCard> = listOf(
        CherryPuddingCard,
        MugwortCakeCard,
        PuddingDogCard,
        JellyCowCard,
        ThetisEnvoyCard,
    )

    /**
     * 全部增幅卡（七个分组去重后的并集）。
     *
     * 用来判断一张卡的售后服务是否影响攻击力：拐卡自己的食神谱 / 品阶 / 结晶会改它给出的倍率。
     * 能量喵同时出现在平射与投掷两组，这里按对象去重，只留一份。
     */
    val all: List<DefenseCard> =
        (straight + thrown + fixedPath + production + fiveWay + universal + rebound).distinct()

    /** 按类别取整组增幅卡；没有统一名单的类别（追踪 / 喷壶）返回空表。 */
    fun of(category: AmplifierCategory): List<DefenseCard> = when (category) {
        AmplifierCategory.Straight -> straight
        AmplifierCategory.Throw -> thrown
        AmplifierCategory.FixedPath -> fixedPath
        AmplifierCategory.Production -> production
        AmplifierCategory.FiveWay -> fiveWay
        AmplifierCategory.Universal -> universal
        AmplifierCategory.Rebound -> rebound
        else -> emptyList()
    }

    init {
        // 分组口径就是卡片自己的 amplifierCategory：数据一改，这里立刻报出对不上的卡。
        listOf(
            AmplifierCategory.Straight to straight,
            AmplifierCategory.Throw to thrown,
            AmplifierCategory.FixedPath to fixedPath,
            AmplifierCategory.Production to production,
            AmplifierCategory.FiveWay to fiveWay,
            AmplifierCategory.Universal to universal,
            AmplifierCategory.Rebound to rebound,
        ).forEach { (category, cards) ->
            cards.forEach { card ->
                // 固定倍率拐卡（防萤草灯笼二转）没有倍率块，按 fixedAmplifier 放行并校验形态下标。
                val hasBlock = card.blocks.any { it.amplifierCategory == category }
                val fixed = card.fixedAmplifier?.takeIf { it.category == category }
                require(hasBlock || fixed != null) {
                    "「${card.primaryName}」没有${category.label}的倍率块，分组与卡片数据对不上"
                }
                fixed?.let {
                    require(it.formIndex in card.forms.indices) {
                        "「${card.primaryName}」的固定倍率形态下标 ${it.formIndex} 越界"
                    }
                }
            }
        }
    }
}

/**
 * 这张增幅卡在 [category] 下的增幅块。
 *
 * 能量喵同时有平射与投掷两个块，必须按类别取；其余增幅卡只有一个倍率块，
 * 传它们自己的类别即可。反弹类卡也一样，传 [AmplifierCategory.Rebound]
 * 取到的是带星级曲线的附伤块。
 */
internal fun DefenseCard.amplifierBlock(category: AmplifierCategory): StatBlock? =
    blocks.firstOrNull { it.amplifierCategory == category }
