package com.careful.hyperfvm.compose.data.itemQuery

import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

/**
 * 道具表的磁盘缓存（`cache/item_query.idx`）。
 *
 * 整表解析要扫 5 MB XML，而只要配置包没换，解析结果就是固定的：
 * 把 [ItemEntry] 列表按顺序写成二进制，下次启动直接读回，省掉整次解析。
 *
 * 有效性靠文件头里的两项：格式版本、来源标记（`card_desc.xml` 来自 config.data 的包时间，
 * 后面拼上 `card_desc_fix` 纠正表指纹，见 ItemQueryRepository）。任何一项对不上、
 * 文件被截断、缓存目录被系统清掉，都当作「没有缓存」，由调用方回退到解析并重写；
 * 读取失败一律不外抛，用户最多多等一次解析。
 *
 * 写入走「临时文件 + 改名」：解析完才落盘，写一半被杀掉不会留下半个索引。
 */
internal object ItemQueryCache {

    /** 文件头魔数（"IQU1"）：防止把别的文件误当成缓存。 */
    private const val Magic = 0x49515531

    /**
     * 条目序列化格式与解析规则的版本：字段增删、礼包拆法或展示名处理变化时 +1，旧缓存自动作废。
     *
     * 4：体力属性从源数据的整句「体力+30」剥成纯数字，旧缓存里的原始值不能再凑合用。
     * 5：数据源改为 config.data 包优先，文件头改记来源标记。
     * 6：礼包行去掉 isWeapon（取图策略统一到 CatalogRepository）。
     * 7：礼包补充单行顿号清单与单件礼包的拆法，并用 market_goods.xml 修正描述里认不出的条目。
     * 8：接入 card_desc_fix 纠正表，来源标记带上表内容指纹；错别字道具按纠正表反查并改名。
     * 9：礼包行记录星级（BagEntry.starLevel），括号里「（12星，…）」的写法也认。
     * 10：礼包行星级改为可空（没标为 null、显式「0星」记 0），角标改用数据包 star_image_0..16。
     * 11：行首「N星」若是道具规范名自带的文字（如「9星卡片随机大宝箱」），不再误当成礼包标注的星级。
     */
    private const val FormatVersion = 11

    /** 条数上限：文件损坏时不能按一个巨大的数字去预分配。 */
    private const val MaxEntries = 200_000

    /** 单个字符串的字节上限：一条描述最长也就几 KB，超了必然是坏文件。 */
    private const val MaxStringBytes = 4 * 1024 * 1024

    /** 单个礼包的候选行上限，同 [MaxEntries] 的作用。 */
    private const val MaxBagEntries = 5_000

    /** 礼包行没标星级时写盘的占位值（星级本身非负）。 */
    private const val NoStarLevel = -1

    private const val BufferSize = 64 * 1024

    fun file(env: AppEnv): File = File(env.cacheDir, "item_query.idx")

    /** 配置包换新、需要强制重建时删除：新旧来源可能同名同大小，不能只靠文件头判断。 */
    fun delete(env: AppEnv) {
        file(env).delete()
    }

    /**
     * 读回上次的解析结果；没有缓存、文件头不符或内容坏了都返回 null。
     *
     * [stamp] 是当前来源标记（`card_desc.xml` 的包时间 + `card_desc_fix` 纠正表指纹，
     * 见 ItemQueryRepository），与文件头里记录的完全一致才认为缓存仍然对应当前这份数据。
     */
    fun read(env: AppEnv, stamp: String): List<ItemEntry>? {
        val target = file(env)
        if (!target.isFile) return null
        return runCatching {
            DataInputStream(BufferedInputStream(target.inputStream(), BufferSize)).use { input ->
                if (input.readInt() != Magic) return@use null
                if (input.readInt() != FormatVersion) return@use null
                if (input.readString() != stamp) return@use null
                val count = input.readInt()
                if (count !in 0..MaxEntries) return@use null
                val result = ArrayList<ItemEntry>(count)
                repeat(count) { result += readEntry(input) }
                // 读完应当正好到文件末尾：还有剩余字节说明格式不是这一版，宁可重解析。
                if (input.read() != -1) return@use null
                result
            }
        }.getOrNull()
    }

    /** 写一份新缓存；[entries] 与 [stamp] 来自刚刚完成的那次解析。失败静默忽略。 */
    fun write(env: AppEnv, stamp: String, entries: List<ItemEntry>) {
        val target = file(env)
        val temp = File(target.parentFile, "${target.name}.tmp")
        val written = runCatching {
            target.parentFile?.mkdirs()
            DataOutputStream(BufferedOutputStream(temp.outputStream(), BufferSize)).use { output ->
                output.writeInt(Magic)
                output.writeInt(FormatVersion)
                output.writeString(stamp)
                output.writeInt(entries.size)
                for (entry in entries) writeEntry(output, entry)
            }
            // Windows 上改名不能覆盖已有文件，先删旧的再改名。
            temp.renameTo(target) || run {
                target.delete()
                temp.renameTo(target)
            }
        }.getOrDefault(false)
        if (!written) temp.delete()
    }

    private fun writeEntry(output: DataOutputStream, entry: ItemEntry) {
        output.writeString(entry.id)
        output.writeString(entry.name)
        output.writeString(entry.type)
        output.writeNullableString(entry.description)
        output.writeNullableString(entry.energy)
        output.writeNullableString(entry.hp)
        val bag = entry.bag
        output.writeBoolean(bag != null)
        if (bag != null) {
            output.writeNullableString(bag.header)
            output.writeNullableString(bag.note)
            output.writeInt(bag.entries.size)
            for (row in bag.entries) {
                output.writeString(row.name)
                output.writeNullableString(row.quantity)
                output.writeNullableString(row.itemId)
                output.writeInt(row.starLevel ?: NoStarLevel)
            }
        }
    }

    private fun readEntry(input: DataInputStream): ItemEntry {
        val id = input.readString()
        val name = input.readString()
        val type = input.readString()
        val description = input.readNullableString()
        val energy = input.readNullableString()
        val hp = input.readNullableString()
        val bag = if (input.readBoolean()) {
            val header = input.readNullableString()
            val note = input.readNullableString()
            val count = input.readInt()
            require(count in 0..MaxBagEntries) { "礼包行数异常：$count" }
            val rows = ArrayList<BagEntry>(count)
            repeat(count) {
                rows += BagEntry(
                    name = input.readString(),
                    quantity = input.readNullableString(),
                    itemId = input.readNullableString(),
                    starLevel = input.readInt().takeIf { it != NoStarLevel },
                )
            }
            ItemBag(header = header, note = note, entries = rows)
        } else {
            null
        }
        return ItemEntry(
            id = id,
            name = name,
            description = description,
            type = type,
            energy = energy,
            hp = hp,
            bag = bag,
        )
    }

    private fun DataOutputStream.writeString(value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        writeInt(bytes.size)
        write(bytes)
    }

    private fun DataOutputStream.writeNullableString(value: String?) {
        writeBoolean(value != null)
        if (value != null) writeString(value)
    }

    private fun DataInputStream.readString(): String {
        val size = readInt()
        require(size in 0..MaxStringBytes) { "字符串长度异常：$size" }
        val bytes = ByteArray(size)
        readFully(bytes)
        return bytes.toString(Charsets.UTF_8)
    }

    private fun DataInputStream.readNullableString(): String? = if (readBoolean()) readString() else null
}
