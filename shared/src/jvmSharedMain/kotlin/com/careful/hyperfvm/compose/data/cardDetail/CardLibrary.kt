package com.careful.hyperfvm.compose.data.cardDetail

import com.careful.hyperfvm.compose.data.cardDetail.cards.Anniversary11BoxCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.AsterEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.AuroraEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.BerryDessertCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.BlueberrySignalTowerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.CactusGrillCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.CauldronSnakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.CherryPuddingCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.DragonWhiskerNoodleCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.EnergyCatCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FirePotCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FiveElementSnakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FlameRabbitCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FloatingTeaCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FreyrEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.FruitTowerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.GrainHarvestCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.JellyCowCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.JuicerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.LokiEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.MugwortCakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.MusicBoxHorseCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.PigBoosterCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.PuddingDogCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.SpiceTigerCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.SpiritDragonCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.TaurusElfCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.ThaliaEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.ThalassaEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.ThetisEnvoyCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.WandSnakeCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.WarBannerHorseCard
import com.careful.hyperfvm.compose.data.cardDetail.cards.WarmStovePupCard

/**
 * 已完成重制的卡（防御卡 / 拐）。
 *
 * 目录页点任意一张卡都先来这里查一次：查到了就进详情页，查不到继续弹「开发中」。
 * 每完成一张卡就把它的 object 追加到 [cards] 里，不需要改路由或界面。
 */
internal object CardLibrary {

    /**
     * 已登记的全部卡。
     *
     * 目前是「增幅类」的全部 28 张拐卡：火盆在 [FirePotCard] 里手写（带星级曲线），
     * 其余 27 张由 `tool/_gen_amplifier_cards.py` 从 CSV 生成；后面跟着「反弹类」的 5 张卡
     * （樱桃反弹布丁 / 艾草粑粑 / 布丁汪 / 凉粉牛 / 忒提丝神使），形态与星级曲线都手写。
     */
    val cards: List<DefenseCard> = listOf(
        FirePotCard,
        BlueberrySignalTowerCard,
        FruitTowerCard,
        BerryDessertCard,
        DragonWhiskerNoodleCard,
        GrainHarvestCard,
        JuicerCard,
        FloatingTeaCard,
        Anniversary11BoxCard,
        CactusGrillCard,
        LokiEnvoyCard,
        AuroraEnvoyCard,
        ThaliaEnvoyCard,
        FreyrEnvoyCard,
        ThalassaEnvoyCard,
        AsterEnvoyCard,
        TaurusElfCard,
        WarmStovePupCard,
        PigBoosterCard,
        EnergyCatCard,
        SpiceTigerCard,
        FlameRabbitCard,
        SpiritDragonCard,
        CauldronSnakeCard,
        FiveElementSnakeCard,
        WandSnakeCard,
        MusicBoxHorseCard,
        WarBannerHorseCard,
        // 反弹类：4 张原材料 + 1 张金卡。
        CherryPuddingCard,
        MugwortCakeCard,
        PuddingDogCard,
        JellyCowCard,
        ThetisEnvoyCard,
    )

    /**
     * 形态卡图 → 所属卡。
     *
     * 目录页手里只有图片 id（一个形态一张图，全表唯一），拿任意一个形态的图
     * 都能反查回整张卡；详情页的标题也因此能取到不转名。
     */
    private val byFormImage: Map<String, DefenseCard> = buildMap {
        cards.forEach { card -> card.forms.forEach { form -> put(form.image, card) } }
    }

    fun cardOf(image: String): DefenseCard? = byFormImage[image]
}
