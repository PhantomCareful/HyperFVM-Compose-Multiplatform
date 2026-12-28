package com.careful.hyperfvm.compose.data.avatar

import com.careful.hyperfvm.compose.data.catalog.CatalogSex
import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readText
import com.careful.hyperfvm.compose.data.configCache.writeText
import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * 试衣间饰品条目的磁盘缓存（`cache/avatar_items.idx`）。
 *
 * 存 `card_desc.xml` 解析出来的全部可穿戴饰品（约 800 条）；
 * 配置包没换时下次启动直接读回，进页面不必再扫一遍整份道具表。
 * 有效性靠文件头的格式版本与来源标记，对不上就当作没有缓存。
 */
internal object AvatarCache {

    private const val Name = "avatar_items"
    private const val Version = 1
    private const val MaxItems = 5_000

    fun read(env: AppEnv, stamp: String): List<AvatarItem>? =
        ParseCache.read(env, Name, Version, stamp) {
            val count = readInt()
            require(count in 0..MaxItems) { "饰品数异常：$count" }
            List(count) {
                val id = readText()
                val name = readText()
                val slot = AvatarSlot.fromNibble(readInt()) ?: error("饰品槽位异常：$id")
                val sex = when (readInt()) {
                    1 -> CatalogSex.Male
                    2 -> CatalogSex.Female
                    else -> error("饰品性别异常：$id")
                }
                AvatarItem(id = id, name = name, slot = slot, sex = sex)
            }
        }

    fun write(env: AppEnv, stamp: String, items: List<AvatarItem>) {
        ParseCache.write(env, Name, Version, stamp, items) { value ->
            writeInt(value.size)
            value.forEach { item ->
                writeText(item.id)
                writeText(item.name)
                writeInt(item.slot.nibble)
                writeInt(if (item.sex == CatalogSex.Male) 1 else 2)
            }
        }
    }
}
