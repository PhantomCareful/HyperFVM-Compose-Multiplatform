package com.careful.hyperfvm.compose.data.rechargeActivity

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readIntOrNull
import com.careful.hyperfvm.compose.data.configCache.readItem
import com.careful.hyperfvm.compose.data.configCache.readItemList
import com.careful.hyperfvm.compose.data.configCache.readText
import com.careful.hyperfvm.compose.data.configCache.readTextMap
import com.careful.hyperfvm.compose.data.configCache.readTextOrNull
import com.careful.hyperfvm.compose.data.configCache.writeIntOrNull
import com.careful.hyperfvm.compose.data.configCache.writeItem
import com.careful.hyperfvm.compose.data.configCache.writeItemList
import com.careful.hyperfvm.compose.data.configCache.writeText
import com.careful.hyperfvm.compose.data.configCache.writeTextMap
import com.careful.hyperfvm.compose.data.configCache.writeTextOrNull
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * 「假期特惠」解析结果的磁盘缓存（`cache/recharge_activity.idx`）。
 *
 * 存的是两份配置的全量条目（[ParsedActivities]）与名称补丁，不是按当前时间挑好的
 * 本期：跨天、跨期时要用读缓存那一刻的时间重新挑，过期的兑换条目也才会被滤掉
 * （见 RechargeActivityRepository 的 pick）。
 *
 * 有效性靠文件头的格式版本与来源标记（`rechargeActivity.xml` 与 `card_desc.xml`
 * 的包时间拼成）；对不上就当作没有缓存，由仓库重新解析并覆盖。
 */
internal object RechargeActivityCache {

    private const val Name = "recharge_activity"
    private const val Version = 1

    /** 各类集合的条数上限：文件损坏时不能按一个巨大的数字去预分配。 */
    private const val MaxPeriods = 1_000
    private const val MaxTiers = 500
    private const val MaxExchanges = 20_000
    private const val MaxCosts = 100
    private const val MaxNames = 100_000

    /** 两种消耗的标记：货币 / 道具。 */
    private const val PointCostTag = 1
    private const val ItemCostTag = 2

    /** 一份缓存：全量条目与名称补丁。 */
    class Entry(val parsed: ParsedActivities, val itemNames: Map<String, String>)

    fun read(env: AppEnv, stamp: String): Entry? =
        ParseCache.read(env, Name, Version, stamp) {
            Entry(parsed = readParsed(), itemNames = readTextMap(MaxNames))
        }

    fun write(env: AppEnv, stamp: String, entry: Entry) {
        ParseCache.write(env, Name, Version, stamp, entry) { value ->
            writeParsed(value.parsed)
            writeTextMap(value.itemNames)
        }
    }

    private fun DataOutputStream.writeParsed(parsed: ParsedActivities) {
        writeActivities(parsed.weekly)
        writeActivities(parsed.single)
        writeExchanges(parsed.exchanges)
        writeDailyPays(parsed.dailyPay)
    }

    private fun DataInputStream.readParsed(): ParsedActivities = ParsedActivities(
        weekly = readActivities(),
        single = readActivities(),
        exchanges = readExchanges(),
        dailyPay = readDailyPays(),
    )

    private fun DataOutputStream.writeActivities(periods: List<RechargeActivity>) {
        writeInt(periods.size)
        periods.forEach { activity ->
            writeInt(activity.id)
            writeLong(activity.startEpochSecond)
            writeLong(activity.endEpochSecond)
            writeTiers(activity.tiers)
            writeTextOrNull(activity.description)
        }
    }

    private fun DataInputStream.readActivities(): List<RechargeActivity> {
        val count = readInt()
        require(count in 0..MaxPeriods) { "活动期数异常：$count" }
        return List(count) {
            RechargeActivity(
                id = readInt(),
                startEpochSecond = readLong(),
                endEpochSecond = readLong(),
                tiers = readTiers(),
                description = readTextOrNull(),
            )
        }
    }

    private fun DataOutputStream.writeTiers(tiers: List<RechargeTier>) {
        writeInt(tiers.size)
        tiers.forEach { tier ->
            writeInt(tier.posId)
            writeInt(tier.rechargePoint)
            writeItemList(tier.items)
        }
    }

    private fun DataInputStream.readTiers(): List<RechargeTier> {
        val count = readInt()
        require(count in 0..MaxTiers) { "档位数异常：$count" }
        return List(count) {
            RechargeTier(posId = readInt(), rechargePoint = readInt(), items = readItemList())
        }
    }

    private fun DataOutputStream.writeDailyPays(periods: List<DailyPayActivity>) {
        writeInt(periods.size)
        periods.forEach { activity ->
            writeInt(activity.id)
            writeInt(activity.startDay)
            writeInt(activity.endDay)
            writeTiers(activity.tiers)
        }
    }

    private fun DataInputStream.readDailyPays(): List<DailyPayActivity> {
        val count = readInt()
        require(count in 0..MaxPeriods) { "日氪期数异常：$count" }
        return List(count) {
            DailyPayActivity(id = readInt(), startDay = readInt(), endDay = readInt(), tiers = readTiers())
        }
    }

    private fun DataOutputStream.writeExchanges(entries: List<ExchangeEntry>) {
        writeInt(entries.size)
        entries.forEach { entry ->
            writeInt(entry.id)
            writeLong(entry.startEpochSecond)
            writeLong(entry.endEpochSecond)
            writeInt(entry.type)
            writeIntOrNull(entry.tab)
            writeInt(entry.count)
            writeCosts(entry.costs)
            writeItem(entry.award)
        }
    }

    private fun DataInputStream.readExchanges(): List<ExchangeEntry> {
        val count = readInt()
        require(count in 0..MaxExchanges) { "兑换条目数异常：$count" }
        return List(count) {
            ExchangeEntry(
                id = readInt(),
                startEpochSecond = readLong(),
                endEpochSecond = readLong(),
                type = readInt(),
                tab = readIntOrNull(),
                count = readInt(),
                costs = readCosts(),
                award = readItem(),
            )
        }
    }

    private fun DataOutputStream.writeCosts(costs: List<ExchangeCost>) {
        writeInt(costs.size)
        costs.forEach { cost ->
            when (cost) {
                is ExchangeCost.Point -> {
                    writeByte(PointCostTag)
                    writeInt(cost.type)
                    writeText(cost.itemId)
                    writeInt(cost.value)
                }

                is ExchangeCost.Item -> {
                    writeByte(ItemCostTag)
                    writeText(cost.itemId)
                    writeInt(cost.num)
                    writeBoolean(cost.bound)
                }
            }
        }
    }

    private fun DataInputStream.readCosts(): List<ExchangeCost> {
        val count = readInt()
        require(count in 0..MaxCosts) { "消耗项数异常：$count" }
        return List(count) {
            when (val tag = readByte().toInt()) {
                PointCostTag -> ExchangeCost.Point(type = readInt(), itemId = readText(), value = readInt())
                ItemCostTag -> ExchangeCost.Item(itemId = readText(), num = readInt(), bound = readBoolean())
                else -> error("消耗类型异常：$tag")
            }
        }
    }
}
