package com.careful.hyperfvm.compose.data.wedding

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readText
import com.careful.hyperfvm.compose.data.configCache.writeText
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * 婚礼解析结果的磁盘缓存（`cache/wedding.idx`）。
 *
 * 存套装表与四档规格（整份 `wedding.xml` 的解析结果）；包没换时下次启动
 * 直接读回，进页面不再重新解析。有效性靠文件头的格式版本与来源标记，
 * 对不上就当作没有缓存。
 */
internal object WeddingCache {

    private const val Name = "wedding"
    private const val Version = 1
    private const val MaxDresses = 500
    private const val MaxLevels = 50

    fun read(env: AppEnv, stamp: String): WeddingConfig? =
        ParseCache.read(env, Name, Version, stamp) {
            WeddingConfig(dresses = readDresses(), levels = readLevels())
        }

    fun write(env: AppEnv, stamp: String, config: WeddingConfig) {
        ParseCache.write(env, Name, Version, stamp, config) { value ->
            writeInt(value.dresses.size)
            value.dresses.forEach { dress ->
                writeInt(dress.type)
                writeText(dress.name)
                writeText(dress.maleItemId)
                writeText(dress.femaleItemId)
            }
            writeInt(value.levels.size)
            value.levels.forEach { level ->
                writeInt(level.level)
                writeText(level.name)
                writeInt(level.needMoney)
                writeInt(level.maxDressType)
            }
        }
    }

    private fun DataInputStream.readDresses(): List<WeddingDress> {
        val count = readInt()
        require(count in 0..MaxDresses) { "套装数异常：$count" }
        return List(count) {
            WeddingDress(
                type = readInt(),
                name = readText(),
                maleItemId = readText(),
                femaleItemId = readText(),
            )
        }
    }

    private fun DataInputStream.readLevels(): List<WeddingLevel> {
        val count = readInt()
        require(count in 0..MaxLevels) { "规格数异常：$count" }
        return List(count) {
            WeddingLevel(
                level = readInt(),
                name = readText(),
                needMoney = readInt(),
                maxDressType = readInt(),
            )
        }
    }
}
