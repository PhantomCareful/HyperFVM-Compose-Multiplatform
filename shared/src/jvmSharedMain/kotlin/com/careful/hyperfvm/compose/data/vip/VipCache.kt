package com.careful.hyperfvm.compose.data.vip

import com.careful.hyperfvm.compose.data.configCache.ParseCache
import com.careful.hyperfvm.compose.data.configCache.readIntOrNull
import com.careful.hyperfvm.compose.data.configCache.readText
import com.careful.hyperfvm.compose.data.configCache.writeIntOrNull
import com.careful.hyperfvm.compose.data.configCache.writeText
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.DataInputStream
import java.io.DataOutputStream

/**
 * VIP 解析结果的磁盘缓存（`cache/vip_award.idx`）。
 *
 * 存整份 `activity_award.xml` 里 `<vip_award>` 的解析结果（全部等级）；包没换时
 * 下次启动直接读回，页面不必重新解析。有效性靠文件头的格式版本与来源标记，
 * 对不上就当作没有缓存。
 */
internal object VipCache {

    private const val Name = "vip_award"
    // 福利条目按「说明 / 加成」两类编码（见 VipBenefit）；版本对不上的旧缓存直接失效。
    private const val Version = 2
    private const val MaxLevels = 200
    private const val MaxBenefits = 200

    /** 福利条目的类型标记：与 [VipBenefit] 的两个分支一一对应。 */
    private const val BenefitText = 0
    private const val BenefitStat = 1

    fun read(env: AppEnv, stamp: String): VipConfig? =
        ParseCache.read(env, Name, Version, stamp) {
            VipConfig(readLevels())
        }

    fun write(env: AppEnv, stamp: String, config: VipConfig) {
        ParseCache.write(env, Name, Version, stamp, config) { value ->
            writeInt(value.levels.size)
            value.levels.forEach { level ->
                writeInt(level.level)
                writeLong(level.requiredGrowth)
                writeIntOrNull(level.dailyGrowth)
                writeText(level.salaryItemId)
                writeText(level.giftItemId)
                writeInt(level.benefits.size)
                level.benefits.forEach { benefit ->
                    when (benefit) {
                        is VipBenefit.Text -> {
                            writeInt(BenefitText)
                            writeText(benefit.text)
                        }
                        is VipBenefit.Stat -> {
                            writeInt(BenefitStat)
                            writeText(benefit.label)
                            writeText(benefit.value)
                        }
                    }
                }
            }
        }
    }

    private fun DataInputStream.readLevels(): List<VipLevel> {
        val count = readInt()
        require(count in 0..MaxLevels) { "VIP 等级数异常：$count" }
        return List(count) {
            VipLevel(
                level = readInt(),
                requiredGrowth = readLong(),
                dailyGrowth = readIntOrNull(),
                salaryItemId = readText(),
                giftItemId = readText(),
                benefits = readBenefits(),
            )
        }
    }

    private fun DataInputStream.readBenefits(): List<VipBenefit> {
        val count = readInt()
        require(count in 0..MaxBenefits) { "VIP 福利条数异常：$count" }
        return List(count) {
            when (val type = readInt()) {
                BenefitText -> VipBenefit.Text(readText())
                BenefitStat -> VipBenefit.Stat(label = readText(), value = readText())
                else -> throw IllegalArgumentException("未知的 VIP 福利类型：$type")
            }
        }
    }
}
