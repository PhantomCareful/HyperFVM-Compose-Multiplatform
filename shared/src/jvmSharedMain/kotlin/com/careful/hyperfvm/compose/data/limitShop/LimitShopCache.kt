package com.careful.hyperfvm.compose.data.limitShop

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readText
import com.careful.hyperfvm.compose.data.configCache.writeText
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.DataInputStream
import java.io.DataOutputStream
import java.time.LocalDate

/**
 * 商城抢购解析结果的磁盘缓存（`cache/limit_shop.idx`）。
 *
 * 存整份 `limit_shop.xml` 的解析结果（全部日期段）；包没换时下次启动直接读回，
 * 页面不必重新解析。有效性靠文件头的格式版本与来源标记，对不上就当作没有缓存。
 *
 * 两个分页的条目分开存：限量抢购带 `count`，限时抢购没有，格式上就不混。
 */
internal object LimitShopCache {

    private const val Name = "limit_shop"
    private const val Version = 1
    private const val MaxSegments = 200
    private const val MaxItems = 1_000

    fun read(env: AppEnv, stamp: String): LimitShopConfig? =
        ParseCache.read(env, Name, Version, stamp) {
            LimitShopConfig(readSegments())
        }

    fun write(env: AppEnv, stamp: String, config: LimitShopConfig) {
        ParseCache.write(env, Name, Version, stamp, config) { value ->
            writeInt(value.segments.size)
            value.segments.forEach { segment ->
                writeText(segment.start.toString())
                writeText(segment.end.toString())
                writeItems(segment.countItems, withCount = true)
                writeItems(segment.timeItems, withCount = false)
            }
        }
    }

    private fun DataOutputStream.writeItems(items: List<LimitShopItem>, withCount: Boolean) {
        writeInt(items.size)
        items.forEach { item ->
            writeText(item.itemId)
            writeText(item.name)
            writeInt(item.price)
            writeBoolean(item.bound)
            if (withCount) writeInt(item.count ?: 0)
        }
    }

    private fun DataInputStream.readSegments(): List<LimitShopSegment> {
        val count = readInt()
        require(count in 0..MaxSegments) { "日期段数量异常：$count" }
        return List(count) {
            LimitShopSegment(
                start = LocalDate.parse(readText()),
                end = LocalDate.parse(readText()),
                countItems = readItems(withCount = true),
                timeItems = readItems(withCount = false),
            )
        }
    }

    private fun DataInputStream.readItems(withCount: Boolean): List<LimitShopItem> {
        val count = readInt()
        require(count in 0..MaxItems) { "商品数异常：$count" }
        return List(count) {
            LimitShopItem(
                itemId = readText(),
                name = readText(),
                price = readInt(),
                bound = readBoolean(),
                count = if (withCount) readInt().takeIf { it > 0 } else null,
            )
        }
    }
}
