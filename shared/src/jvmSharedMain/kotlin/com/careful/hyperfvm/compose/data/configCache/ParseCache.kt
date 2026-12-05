package com.careful.hyperfvm.compose.data.configCache

import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

/** 单个字符串的字节上限：配置里最长的一条文案也就几十 KB，超了必然是坏文件。 */
private const val MaxStringBytes = 1024 * 1024

/** 一份缓存里道具列表的条数上限：文件损坏时不能按一个巨大的数字去预分配。 */
private const val MaxItemListSize = 10_000

/**
 * 解析结果的通用二进制缓存（`cache/<名称>.idx`）。
 *
 * 假期特惠、累计充值、年活动、兑换商店、欢乐扭蛋与婚礼这些配置都来自官方包
 * `config.data`：包没换，解析结果就不会变。各仓库把结果按顺序写进自己的一个文件，
 * 文件头是魔数、格式版本与来源标记（包时间），下次启动对得上就直接读回，
 * 省掉整次 XML 解析，也不必再为它弹「正在构建数据索引」。
 *
 * 读取失败、文件被截断、缓存目录被系统清掉都返回 null，由调用方回退到解析；
 * 写入走「临时文件 + 改名」，写一半被杀掉不会留下半个缓存。
 */
internal object ParseCache {

    /** 文件头魔数（"HFC1"）：防止把别的文件误当成缓存。 */
    private const val Magic = 0x48464331

    private const val BufferSize = 32 * 1024

    /** 读回一份缓存；没有缓存、文件头不符或内容坏了都返回 null。 */
    fun <T> read(
        env: AppEnv,
        name: String,
        version: Int,
        stamp: String,
        decode: DataInputStream.() -> T,
    ): T? {
        val target = file(env, name)
        if (!target.isFile) return null
        return runCatching {
            DataInputStream(BufferedInputStream(target.inputStream(), BufferSize)).use { input ->
                if (input.readInt() != Magic) return@use null
                if (input.readInt() != version) return@use null
                if (input.readText() != stamp) return@use null
                val value = input.decode()
                // 读完应当正好到文件末尾：还有剩余字节说明格式不是这一版，宁可重解析。
                if (input.read() != -1) return@use null
                value
            }
        }.getOrNull()
    }

    /** 写一份缓存；失败静默忽略，最多下次重新解析。 */
    fun <T> write(
        env: AppEnv,
        name: String,
        version: Int,
        stamp: String,
        value: T,
        encode: DataOutputStream.(T) -> Unit,
    ) {
        val target = file(env, name)
        val temp = File(target.parentFile, "${target.name}.tmp")
        val written = runCatching {
            target.parentFile?.mkdirs()
            DataOutputStream(BufferedOutputStream(temp.outputStream(), BufferSize)).use { output ->
                output.writeInt(Magic)
                output.writeInt(version)
                output.writeText(stamp)
                output.encode(value)
            }
            // Windows 上改名不能覆盖已有文件，先删旧的再改名。
            temp.renameTo(target) || run {
                target.delete()
                temp.renameTo(target)
            }
        }.getOrDefault(false)
        if (!written) temp.delete()
    }

    private fun file(env: AppEnv, name: String): File = File(env.cacheDir, "$name.idx")
}

/** 写一个字符串：先写字节数，读回时据此校验长度。 */
internal fun DataOutputStream.writeText(value: String) {
    val bytes = value.toByteArray(Charsets.UTF_8)
    writeInt(bytes.size)
    write(bytes)
}

/** 读一个字符串；长度离谱说明文件坏了，抛给 [ParseCache.read] 统一兜底。 */
internal fun DataInputStream.readText(): String {
    val size = readInt()
    require(size in 0..MaxStringBytes) { "字符串长度异常：$size" }
    val bytes = ByteArray(size)
    readFully(bytes)
    return bytes.toString(Charsets.UTF_8)
}

/** 可空字符串：先写一个标记位（活动说明、截止提示都可能没有）。 */
internal fun DataOutputStream.writeTextOrNull(value: String?) {
    writeBoolean(value != null)
    if (value != null) writeText(value)
}

internal fun DataInputStream.readTextOrNull(): String? = if (readBoolean()) readText() else null

/** 可空整数：模型里 tab / 价格 / 有效天数都可能没有。 */
internal fun DataOutputStream.writeIntOrNull(value: Int?) {
    writeBoolean(value != null)
    if (value != null) writeInt(value)
}

internal fun DataInputStream.readIntOrNull(): Int? = if (readBoolean()) readInt() else null

/** 一件道具（[RechargeItem]）：多份配置的奖品都用同一套写法。 */
internal fun DataOutputStream.writeItem(item: RechargeItem?) {
    writeBoolean(item != null)
    if (item == null) return
    writeText(item.itemId)
    writeInt(item.level)
    writeInt(item.num)
    writeIntOrNull(item.days)
    writeBoolean(item.bound)
    writeInt(item.sex)
}

internal fun DataInputStream.readItemOrNull(): RechargeItem? {
    if (!readBoolean()) return null
    return RechargeItem(
        itemId = readText(),
        level = readInt(),
        num = readInt(),
        days = readIntOrNull(),
        bound = readBoolean(),
        sex = readInt(),
    )
}

internal fun DataInputStream.readItem(): RechargeItem = readItemOrNull() ?: error("道具缺失")

internal fun DataOutputStream.writeItemList(items: List<RechargeItem>) {
    writeInt(items.size)
    items.forEach { writeItem(it) }
}

internal fun DataInputStream.readItemList(): List<RechargeItem> {
    val count = readInt()
    require(count in 0..MaxItemListSize) { "道具数异常：$count" }
    return List(count) { readItem() }
}

/** 字符串表（名称补丁）：条数上限由调用方按各自规模给。 */
internal fun DataOutputStream.writeTextMap(map: Map<String, String>) {
    writeInt(map.size)
    map.forEach { (key, value) ->
        writeText(key)
        writeText(value)
    }
}

internal fun DataInputStream.readTextMap(maxEntries: Int): Map<String, String> {
    val count = readInt()
    require(count in 0..maxEntries) { "名称条目数异常：$count" }
    val result = HashMap<String, String>(count * 2)
    repeat(count) { result[readText()] = readText() }
    return result
}
