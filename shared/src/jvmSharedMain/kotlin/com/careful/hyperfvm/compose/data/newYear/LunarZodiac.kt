package com.careful.hyperfvm.compose.data.newYear

import java.time.Instant
import java.time.ZoneId

/**
 * 农历生肖：「X年活动」大卡的标题按当前日期算，跨年自动换。
 *
 * 生肖跟农历年走，春节之前仍算上一年。这里带一张 2020~2045 年的春节日期表
 * （北京时间，`yyyymmdd`）：落在表内按表判断；表外退化成按公历年推算——
 * 那已是很远的将来，标题至多差一年，不值得为此引入整套农历算法。
 */
object LunarZodiac {

    /** 日期统一按北京时间解释，与游戏内一致。 */
    private val BeiJing: ZoneId = ZoneId.of("GMT+8")

    /** 十二生肖，下标 0 对应鼠；公历年的生肖取 `(年份 - 4) % 12`。 */
    private val Names = listOf("鼠", "牛", "虎", "兔", "龙", "蛇", "马", "羊", "猴", "鸡", "狗", "猪")

    /** 2020~2045 年春节（正月初一）的公历日期，`yyyymmdd`。 */
    private val ChineseNewYear = intArrayOf(
        20200125, 20210212, 20220201, 20230122, 20240210, 20250129,
        20260217, 20270206, 20280126, 20290213, 20300203, 20310123,
        20320211, 20330131, 20340219, 20350208, 20360128, 20370215,
        20380204, 20390124, 20400212, 20410201, 20420122, 20430210,
        20440130, 20450217,
    )

    /** 当前日期所属农历年的生肖，如「马」。 */
    fun current(): String = of(System.currentTimeMillis() / 1000L)

    /** [epochSecond] 那一刻所属农历年的生肖。 */
    fun of(epochSecond: Long): String {
        val lunarYear = lunarYearOf(epochSecond)
        return Names[(lunarYear - 4).mod(Names.size)]
    }

    /** 一秒级时间戳 → 所属农历年：春节之前算上一年。 */
    private fun lunarYearOf(epochSecond: Long): Int {
        val date = Instant.ofEpochSecond(epochSecond).atZone(BeiJing).toLocalDate()
        val ymd = date.year * 10000 + date.monthValue * 100 + date.dayOfMonth
        ChineseNewYear.firstOrNull { ymd < it }?.let { return it / 10000 - 1 }
        return date.year
    }
}
