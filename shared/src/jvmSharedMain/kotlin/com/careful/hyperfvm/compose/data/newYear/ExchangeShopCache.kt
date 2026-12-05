package com.careful.hyperfvm.compose.data.newYear

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readItem
import com.careful.hyperfvm.compose.data.configCache.readText
import com.careful.hyperfvm.compose.data.configCache.writeItem
import com.careful.hyperfvm.compose.data.configCache.writeText
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * 「幸运转转兑换商店」解析结果的磁盘缓存（`cache/exchange_shop.idx`）。
 *
 * 存兑换 / 分解 / 召唤三块内容（不含包时间戳，读回时由仓库按当前包补）；
 * 包没换时下次启动直接读回，省掉整份 `animals_card.xml` 的解析。
 * 有效性靠文件头的格式版本与来源标记，对不上就当作没有缓存。
 */
internal object ExchangeShopCache {

    private const val Name = "exchange_shop"
    private const val Version = 1
    private const val MaxExchanges = 5_000
    private const val MaxDecomposes = 5_000
    private const val MaxCallSets = 100
    private const val MaxSteps = 50
    private const val MaxPreNeeds = 20

    fun read(env: AppEnv, stamp: String): ExchangeShopConfig? =
        ParseCache.read(env, Name, Version, stamp) {
            ExchangeShopConfig(
                exchanges = readExchanges(),
                decomposes = readDecomposes(),
                callSets = readCallSets(),
            )
        }

    fun write(env: AppEnv, stamp: String, config: ExchangeShopConfig) {
        ParseCache.write(env, Name, Version, stamp, config) { value ->
            writeExchanges(value.exchanges)
            writeDecomposes(value.decomposes)
            writeCallSets(value.callSets)
        }
    }

    private fun DataOutputStream.writeExchanges(entries: List<ShopExchangeEntry>) {
        writeInt(entries.size)
        entries.forEach { entry ->
            writeItem(entry.item)
            writeInt(entry.needNum)
            writeInt(entry.family.ordinal)
        }
    }

    private fun DataInputStream.readExchanges(): List<ShopExchangeEntry> {
        val count = readInt()
        require(count in 0..MaxExchanges) { "兑换条目数异常：$count" }
        return List(count) {
            ShopExchangeEntry(item = readItem(), needNum = readInt(), family = readFamily())
        }
    }

    private fun DataOutputStream.writeDecomposes(entries: List<ShopDecomposeEntry>) {
        writeInt(entries.size)
        entries.forEach { entry ->
            writeItem(entry.item)
            writeInt(entry.beads)
            writeInt(entry.family.ordinal)
        }
    }

    private fun DataInputStream.readDecomposes(): List<ShopDecomposeEntry> {
        val count = readInt()
        require(count in 0..MaxDecomposes) { "分解条目数异常：$count" }
        return List(count) {
            ShopDecomposeEntry(item = readItem(), beads = readInt(), family = readFamily())
        }
    }

    private fun DataOutputStream.writeCallSets(sets: List<ShopCallSet>) {
        writeInt(sets.size)
        sets.forEach { set ->
            writeInt(set.id)
            writeInt(set.steps.size)
            set.steps.forEach { step ->
                writeInt(step.id)
                writeItem(step.item)
                writeInt(step.needNum)
                writeInt(step.preNeedIds.size)
                step.preNeedIds.forEach { writeInt(it) }
            }
        }
    }

    private fun DataInputStream.readCallSets(): List<ShopCallSet> {
        val setCount = readInt()
        require(setCount in 0..MaxCallSets) { "召唤组数异常：$setCount" }
        return List(setCount) {
            val setId = readInt()
            val stepCount = readInt()
            require(stepCount in 0..MaxSteps) { "召唤步数异常：$stepCount" }
            val steps = List(stepCount) {
                val stepId = readInt()
                val item = readItem()
                val needNum = readInt()
                val preNeedCount = readInt()
                require(preNeedCount in 0..MaxPreNeeds) { "前置步数异常：$preNeedCount" }
                ShopCallStep(
                    id = stepId,
                    item = item,
                    needNum = needNum,
                    preNeedIds = List(preNeedCount) { readInt() },
                )
            }
            ShopCallSet(id = setId, steps = steps)
        }
    }

    private fun DataInputStream.readFamily(): ShopItemFamily {
        val ordinal = readInt()
        return ShopItemFamily.entries.getOrNull(ordinal) ?: error("道具类别异常：$ordinal")
    }
}
