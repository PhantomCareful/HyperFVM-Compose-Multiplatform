package com.careful.hyperfvm.compose.data.honorHall

import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

/**
 * 排行榜数据的磁盘缓存（`honor_rank_<kind>.bin`）。
 *
 * 榜单每天 08:00 才换一次，同一天里反复进出页面没必要把几十个区服 / 合服组重新拉一遍：
 * 整份合并结果按二进制落盘，下次直接读回。文件头带上更新周期与格式版本，
 * 换榜或解析规则变了就自动作废，回退到重新抓取。
 *
 * 与道具表缓存一样走「临时文件 + 改名」：写一半被杀掉不会留下半个榜单。
 */
internal object HonorRankCache {

    /** 文件头魔数（"HRK1"）：防止把别的缓存误当成榜单数据。 */
    private const val Magic = 0x48524B31

    /** 序列化格式版本：字段增删或解析规则变化时 +1，旧缓存自动作废。 */
    private const val FormatVersion = 3

    /** 条目数上限：文件损坏时不能按一个巨大的数字去预分配（满量约 4~5 万条）。 */
    private const val MaxEntries = 2_000_000

    /** 合服分组数上限：正常只有几十组。 */
    private const val MaxGroups = 10_000

    /** 单个合服分组的区服数上限。 */
    private const val MaxGroupSize = 4_096

    /** 单个字符串的字节上限：角色名 / 公会名不可能这么长，超了必然是坏文件。 */
    private const val MaxStringBytes = 64 * 1024

    private const val BufferSize = 64 * 1024

    fun file(env: AppEnv, kind: HonorRankKind): File = File(env.cacheDir, "honor_rank_${kind.id}.bin")

    /** 4399 区服上限的探测结果，单独存一份小文件：筛选弹层在数据加载前也要显示范围。 */
    private fun metaFile(env: AppEnv): File = File(env.cacheDir, "honor_rank_meta.txt")

    data class Meta(val periodKey: String, val maxServer4399: Int)

    /** 读回 [periodKey] 这一期的榜单；没有缓存、周期不符或文件坏了都返回 null。 */
    fun read(env: AppEnv, kind: HonorRankKind, periodKey: String): HonorRankBoard? {
        val target = file(env, kind)
        if (!target.isFile) return null
        return runCatching {
            DataInputStream(BufferedInputStream(target.inputStream(), BufferSize)).use { input ->
                if (input.readInt() != Magic) return@use null
                if (input.readInt() != FormatVersion) return@use null
                if (input.readString() != periodKey) return@use null
                if (input.readString() != kind.id) return@use null
                val maxServer4399 = input.readInt()
                val failedServers = input.readInt()
                // 合服分组先读：条目只存代表区服的一份，组员列表据此回填到条目上。
                val groupCount = input.readInt()
                if (groupCount !in 0..MaxGroups) return@use null
                val groups = ArrayList<MergedServerGroup>(groupCount)
                repeat(groupCount) {
                    val platform = HonorPlatform.entries.getOrNull(input.readByte().toInt() and 0xFF)
                        ?: return@use null
                    val size = input.readInt()
                    if (size !in 2..MaxGroupSize) return@use null
                    val servers = ArrayList<Int>(size)
                    repeat(size) { servers += input.readInt() }
                    groups += MergedServerGroup(platform = platform, servers = servers)
                }
                val mergedByRepresentative = groups.associateBy(
                    keySelector = { it.platform to it.servers.first() },
                    valueTransform = { it.servers },
                )
                val count = input.readInt()
                if (count !in 0..MaxEntries) return@use null
                val entries = ArrayList<HonorRankEntry>(count)
                repeat(count) {
                    val platform = HonorPlatform.entries.getOrNull(input.readByte().toInt() and 0xFF)
                        ?: return@use null
                    val entry = HonorRankEntry(
                        platform = platform,
                        server = input.readInt(),
                        serverRank = input.readInt(),
                        rank = input.readInt(),
                        value = input.readLong(),
                        guildLevel = input.readInt(),
                        name = input.readString(),
                        unionName = input.readString(),
                    )
                    // 代表区服才可能在表里；合服组的数据量小，回填只是几次哈希查找。
                    val mergedServers = mergedByRepresentative[entry.platform to entry.server]
                    entries += if (mergedServers != null) entry.copy(mergedServers = mergedServers) else entry
                }
                // 读完应当正好到文件末尾：还有剩余字节说明格式不是这一版，宁可重抓。
                if (input.read() != -1) return@use null
                HonorRankBoard(
                    kind = kind,
                    periodKey = periodKey,
                    maxServer4399 = maxServer4399,
                    failedServers = failedServers,
                    entries = entries,
                    mergedServerGroups = groups,
                )
            }
        }.getOrNull()
    }

    /** 写一份新缓存；失败静默忽略，用户最多下次重新抓取。 */
    fun write(env: AppEnv, board: HonorRankBoard) {
        val target = file(env, board.kind)
        val temp = File(target.parentFile, "${target.name}.tmp")
        val written = runCatching {
            target.parentFile?.mkdirs()
            DataOutputStream(BufferedOutputStream(temp.outputStream(), BufferSize)).use { output ->
                output.writeInt(Magic)
                output.writeInt(FormatVersion)
                output.writeString(board.periodKey)
                output.writeString(board.kind.id)
                output.writeInt(board.maxServer4399)
                output.writeInt(board.failedServers)
                // 合服分组单独存一份，条目不必逐条重复组员表；读取时再回填。
                output.writeInt(board.mergedServerGroups.size)
                for (group in board.mergedServerGroups) {
                    output.writeByte(group.platform.ordinal)
                    output.writeInt(group.servers.size)
                    for (server in group.servers) output.writeInt(server)
                }
                output.writeInt(board.entries.size)
                for (entry in board.entries) {
                    output.writeByte(entry.platform.ordinal)
                    output.writeInt(entry.server)
                    output.writeInt(entry.serverRank)
                    output.writeInt(entry.rank)
                    output.writeLong(entry.value)
                    output.writeInt(entry.guildLevel)
                    output.writeString(entry.name)
                    output.writeString(entry.unionName)
                }
            }
            // Windows 上改名不能覆盖已有文件，先删旧的再改名。
            temp.renameTo(target) || run {
                target.delete()
                temp.renameTo(target)
            }
        }.getOrDefault(false)
        if (!written) temp.delete()
    }

    /** 读 4399 区服上限：没有记录或文件坏了返回 null。 */
    fun readMeta(env: AppEnv): Meta? {
        val target = metaFile(env)
        if (!target.isFile) return null
        return runCatching {
            val lines = target.readLines()
            val periodKey = lines.getOrNull(0)?.takeIf { it.isNotBlank() } ?: return@runCatching null
            val maxServer = lines.getOrNull(1)?.toIntOrNull()?.takeIf { it > 0 } ?: return@runCatching null
            Meta(periodKey = periodKey, maxServer4399 = maxServer)
        }.getOrNull()
    }

    fun writeMeta(env: AppEnv, meta: Meta) {
        runCatching {
            metaFile(env).parentFile?.mkdirs()
            metaFile(env).writeText("${meta.periodKey}\n${meta.maxServer4399}\n")
        }
    }

    private fun DataOutputStream.writeString(value: String) {
        val bytes = value.toByteArray(Charsets.UTF_8)
        writeInt(bytes.size)
        write(bytes)
    }

    private fun DataInputStream.readString(): String {
        val size = readInt()
        require(size in 0..MaxStringBytes) { "字符串长度异常：$size" }
        val bytes = ByteArray(size)
        readFully(bytes)
        return bytes.toString(Charsets.UTF_8)
    }
}
