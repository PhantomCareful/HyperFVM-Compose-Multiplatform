package com.careful.hyperfvm.compose.data.luckyEgg

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readText
import com.careful.hyperfvm.compose.data.configCache.writeText
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * 欢乐扭蛋解析结果的磁盘缓存（`cache/lucky_egg.idx`）。
 *
 * 存活动时间、说明、奖品清单与累计好礼（整份 `active_egg.xml` 的解析结果）；
 * 包没换时下次启动直接读回，仪表盘与二级页都不必重新解析。
 * 有效性靠文件头的格式版本与来源标记，对不上就当作没有缓存。
 */
internal object LuckyEggCache {

    private const val Name = "lucky_egg"
    private const val Version = 1
    private const val MaxSections = 100
    private const val MaxItems = 2_000
    private const val MaxAwards = 200

    fun read(env: AppEnv, stamp: String): LuckyEggActivity? =
        ParseCache.read(env, Name, Version, stamp) {
            LuckyEggActivity(
                times = LuckyEggTimes(
                    startEpochSecond = readLong(),
                    endEpochSecond = readLong(),
                    rechargeStartEpochSecond = readLong(),
                    rechargeEndEpochSecond = readLong(),
                ),
                rules = readText(),
                sections = readSections(),
                awards = readAwards(),
            )
        }

    fun write(env: AppEnv, stamp: String, activity: LuckyEggActivity) {
        ParseCache.write(env, Name, Version, stamp, activity) { value ->
            writeLong(value.times.startEpochSecond)
            writeLong(value.times.endEpochSecond)
            writeLong(value.times.rechargeStartEpochSecond)
            writeLong(value.times.rechargeEndEpochSecond)
            writeText(value.rules)
            writeSections(value.sections)
            writeAwards(value.awards)
        }
    }

    private fun DataOutputStream.writeSections(sections: List<LuckyEggSection>) {
        writeInt(sections.size)
        sections.forEach { section ->
            writeInt(section.typeId)
            writeText(section.title)
            writeInt(section.items.size)
            section.items.forEach { item ->
                writeText(item.imageId)
                writeText(item.name)
            }
        }
    }

    private fun DataInputStream.readSections(): List<LuckyEggSection> {
        val count = readInt()
        require(count in 0..MaxSections) { "版块数异常：$count" }
        return List(count) {
            val typeId = readInt()
            val title = readText()
            val itemCount = readInt()
            require(itemCount in 0..MaxItems) { "奖品数异常：$itemCount" }
            val items = List(itemCount) { LuckyEggShowItem(imageId = readText(), name = readText()) }
            LuckyEggSection(typeId = typeId, title = title, items = items)
        }
    }

    private fun DataOutputStream.writeAwards(awards: List<LuckyEggAward>) {
        writeInt(awards.size)
        awards.forEach { award ->
            writeInt(award.posId)
            writeInt(award.needed)
            writeText(award.title)
            writeText(award.giftId)
        }
    }

    private fun DataInputStream.readAwards(): List<LuckyEggAward> {
        val count = readInt()
        require(count in 0..MaxAwards) { "累计奖励数异常：$count" }
        return List(count) {
            LuckyEggAward(posId = readInt(), needed = readInt(), title = readText(), giftId = readText())
        }
    }
}
