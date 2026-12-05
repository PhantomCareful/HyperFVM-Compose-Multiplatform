package com.careful.hyperfvm.compose.data.newYear

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readItemList
import com.careful.hyperfvm.compose.data.configCache.readTextOrNull
import com.careful.hyperfvm.compose.data.configCache.writeItemList
import com.careful.hyperfvm.compose.data.configCache.writeTextOrNull
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * 「X年活动」解析结果的磁盘缓存（`cache/new_year.idx`）。
 *
 * 存年度声望奖励与限时送礼两块内容（不含包时间戳，读回时由仓库按当前包补）；
 * 包没换时下次启动直接读回，省掉整份 `new_year.xml` 的解析。
 * 有效性靠文件头的格式版本与来源标记，对不上就当作没有缓存。
 */
internal object NewYearCache {

    private const val Name = "new_year"
    private const val Version = 1
    private const val MaxTiers = 200
    private const val MaxWaves = 20

    fun read(env: AppEnv, stamp: String): NewYearConfig? =
        ParseCache.read(env, Name, Version, stamp) {
            NewYearConfig(popularity = readPopularity(), limitedGift = readLimitedGift())
        }

    fun write(env: AppEnv, stamp: String, config: NewYearConfig) {
        ParseCache.write(env, Name, Version, stamp, config) { value ->
            writePopularity(value.popularity)
            writeLimitedGift(value.limitedGift)
        }
    }

    private fun DataOutputStream.writePopularity(rewards: PopularityRewards?) {
        writeBoolean(rewards != null)
        if (rewards == null) return
        writeInt(rewards.tiers.size)
        rewards.tiers.forEach { tier ->
            writeInt(tier.level)
            writeInt(tier.exp)
            writeItemList(tier.items)
        }
        writeLong(rewards.startEpochSecond)
        writeLong(rewards.claimEndEpochSecond)
        writeTextOrNull(rewards.deadlineText)
    }

    private fun DataInputStream.readPopularity(): PopularityRewards? {
        if (!readBoolean()) return null
        val count = readInt()
        require(count in 0..MaxTiers) { "声望档位数异常：$count" }
        val tiers = List(count) {
            PopularityTier(level = readInt(), exp = readInt(), items = readItemList())
        }
        return PopularityRewards(
            tiers = tiers,
            startEpochSecond = readLong(),
            claimEndEpochSecond = readLong(),
            deadlineText = readTextOrNull(),
        )
    }

    private fun DataOutputStream.writeLimitedGift(gift: LimitedGift?) {
        writeBoolean(gift != null)
        if (gift == null) return
        writeInt(gift.waves.size)
        gift.waves.forEach { wave ->
            writeInt(wave.id)
            writeInt(wave.tiers.size)
            wave.tiers.forEach { tier ->
                writeInt(tier.id)
                writeInt(tier.needConsume)
                writeItemList(tier.items)
            }
        }
        writeLong(gift.startEpochSecond)
        writeLong(gift.endEpochSecond)
        writeTextOrNull(gift.description)
    }

    private fun DataInputStream.readLimitedGift(): LimitedGift? {
        if (!readBoolean()) return null
        val waveCount = readInt()
        require(waveCount in 0..MaxWaves) { "大档位数异常：$waveCount" }
        val waves = List(waveCount) {
            val id = readInt()
            val tierCount = readInt()
            require(tierCount in 0..MaxTiers) { "小档位数异常：$tierCount" }
            val tiers = List(tierCount) {
                LimitedGiftTier(id = readInt(), needConsume = readInt(), items = readItemList())
            }
            LimitedGiftWave(id = id, tiers = tiers)
        }
        return LimitedGift(
            waves = waves,
            startEpochSecond = readLong(),
            endEpochSecond = readLong(),
            description = readTextOrNull(),
        )
    }
}
