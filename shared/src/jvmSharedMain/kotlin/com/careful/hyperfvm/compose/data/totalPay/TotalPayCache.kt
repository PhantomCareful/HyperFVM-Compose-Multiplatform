package com.careful.hyperfvm.compose.data.totalPay

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readItemList
import com.careful.hyperfvm.compose.data.configCache.writeItemList
import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * 「累计充值」解析结果的磁盘缓存（`cache/total_pay.idx`）。
 *
 * 只存档位表：整份 `pay_award.xml` 解析出来就是这一份固定内容，
 * 包没换时下次启动直接读回，省掉整次解析。有效性靠文件头的格式版本与来源标记，
 * 对不上就当作没有缓存。
 */
internal object TotalPayCache {

    private const val Name = "total_pay"
    private const val Version = 1
    private const val MaxTiers = 200

    fun read(env: AppEnv, stamp: String): List<TotalPayTier>? =
        ParseCache.read(env, Name, Version, stamp) {
            val count = readInt()
            require(count in 0..MaxTiers) { "档位数异常：$count" }
            List(count) {
                TotalPayTier(level = readInt(), amount = readInt(), items = readItemList())
            }
        }

    fun write(env: AppEnv, stamp: String, tiers: List<TotalPayTier>) {
        ParseCache.write(env, Name, Version, stamp, tiers) { value ->
            writeInt(value.size)
            value.forEach { tier ->
                writeInt(tier.level)
                writeInt(tier.amount)
                writeItemList(tier.items)
            }
        }
    }
}
