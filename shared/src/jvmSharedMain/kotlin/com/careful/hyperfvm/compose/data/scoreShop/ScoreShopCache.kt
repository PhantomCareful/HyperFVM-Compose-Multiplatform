package com.careful.hyperfvm.compose.data.scoreShop

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readText
import com.careful.hyperfvm.compose.data.configCache.writeText
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * 积分商城解析结果的磁盘缓存（`cache/score_shop.idx`）。
 *
 * 存说明文案与两个商人各自的组分桶（整份 `scoreshop.xml` 的解析结果）；
 * 包没换时下次启动直接读回，页面不必重新解析。有效性靠文件头的格式版本
 * 与来源标记，对不上就当作没有缓存。
 */
internal object ScoreShopCache {

    private const val Name = "score_shop"
    private const val Version = 1
    private const val MaxGroups = 50
    private const val MaxItems = 1_000

    fun read(env: AppEnv, stamp: String): ScoreShopConfig? =
        ParseCache.read(env, Name, Version, stamp) {
            ScoreShopConfig(
                description = readText(),
                mysteryGroups = readGroups(),
                blackGroups = readGroups(),
            )
        }

    fun write(env: AppEnv, stamp: String, config: ScoreShopConfig) {
        ParseCache.write(env, Name, Version, stamp, config) { value ->
            writeText(value.description)
            writeGroups(value.mysteryGroups)
            writeGroups(value.blackGroups)
        }
    }

    private fun DataOutputStream.writeGroups(groups: List<List<ScoreShopItem>>) {
        writeInt(groups.size)
        groups.forEach { group ->
            writeInt(group.size)
            group.forEach { item ->
                writeText(item.itemId)
                writeText(item.name)
                writeInt(item.price)
                writeInt(item.discount)
                writeInt(item.group)
                writeBoolean(item.bound)
            }
        }
    }

    private fun DataInputStream.readGroups(): List<List<ScoreShopItem>> {
        val groupCount = readInt()
        require(groupCount in 0..MaxGroups) { "分组数异常：$groupCount" }
        return List(groupCount) {
            val itemCount = readInt()
            require(itemCount in 0..MaxItems) { "商品数异常：$itemCount" }
            List(itemCount) {
                ScoreShopItem(
                    itemId = readText(),
                    name = readText(),
                    price = readInt(),
                    discount = readInt(),
                    group = readInt(),
                    bound = readBoolean(),
                )
            }
        }
    }
}
