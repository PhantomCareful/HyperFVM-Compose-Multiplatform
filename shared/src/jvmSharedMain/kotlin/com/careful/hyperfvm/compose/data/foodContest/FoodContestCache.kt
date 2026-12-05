package com.careful.hyperfvm.compose.data.foodContest

import com.careful.hyperfvm.compose.data.rechargeActivity.RechargeItem
import com.careful.hyperfvm.compose.platform.AppEnv
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.File

/**
 * 美食大赛配置的磁盘缓存（`cache/food_contest.idx`）。
 *
 * 两份配置的解析结果在包没换时是固定的：把 [FoodContestConfig] 按顺序写成二进制，
 * 下次启动直接读回，省掉整次解析，也不必在启动时给仪表盘弹一次「正在构建数据索引」。
 *
 * 有效性靠文件头里的两项：格式版本、来源标记（`food_contest.xml` 与 `newtask.xml`
 * 的包时间拼成，见 FoodContestRepository）。任何一项对不上、文件被截断、缓存目录被
 * 系统清掉，都当作「没有缓存」，由调用方回退到解析并重写；读取失败一律不外抛，
 * 用户最多多等一次解析。
 *
 * 写入走「临时文件 + 改名」：解析完才落盘，写一半被杀掉不会留下半个缓存。
 */
internal object FoodContestCache {

    /** 文件头魔数（"FCC1"）：防止把别的文件误当成缓存。 */
    private const val Magic = 0x46434331

    /**
     * 序列化格式与解析规则的版本：模型字段增删、解析口径变化时 +1，旧缓存自动作废。
     */
    private const val FormatVersion = 1

    /** 各类集合的条数上限：文件损坏时不能按一个巨大的数字去预分配。 */
    private const val MaxLevels = 1_000
    private const val MaxWeeks = 200
    private const val MaxSections = 100
    private const val MaxTasks = 5_000

    /** 单个字符串的字节上限：一条任务文案最长也就几 KB，超了必然是坏文件。 */
    private const val MaxStringBytes = 1024 * 1024

    private const val BufferSize = 32 * 1024

    fun file(env: AppEnv): File = File(env.cacheDir, "food_contest.idx")

    /** 读回上次的解析结果；没有缓存、文件头不符或内容坏了都返回 null。 */
    fun read(env: AppEnv, stamp: String): FoodContestConfig? {
        val target = file(env)
        if (!target.isFile) return null
        return runCatching {
            DataInputStream(BufferedInputStream(target.inputStream(), BufferSize)).use { input ->
                if (input.readInt() != Magic) return@use null
                if (input.readInt() != FormatVersion) return@use null
                if (input.readString() != stamp) return@use null
                val config = input.readConfig()
                // 读完应当正好到文件末尾：还有剩余字节说明格式不是这一版，宁可重解析。
                if (input.read() != -1) return@use null
                config
            }
        }.getOrNull()
    }

    /** 写一份新缓存；[config] 与 [stamp] 来自刚刚完成的那次解析。失败静默忽略。 */
    fun write(env: AppEnv, stamp: String, config: FoodContestConfig) {
        val target = file(env)
        val temp = File(target.parentFile, "${target.name}.tmp")
        val written = runCatching {
            target.parentFile?.mkdirs()
            DataOutputStream(BufferedOutputStream(temp.outputStream(), BufferSize)).use { output ->
                output.writeInt(Magic)
                output.writeInt(FormatVersion)
                output.writeString(stamp)
                output.writeConfig(config)
            }
            // Windows 上改名不能覆盖已有文件，先删旧的再改名。
            temp.renameTo(target) || run {
                target.delete()
                temp.renameTo(target)
            }
        }.getOrDefault(false)
        if (!written) temp.delete()
    }

    private fun DataOutputStream.writeConfig(config: FoodContestConfig) {
        writeNullableInt(config.activePrice)
        writeInt(config.upgradeTotalPrice)
        writeInt(config.levels.size)
        for (level in config.levels) {
            writeInt(level.level)
            writeNullableItem(level.cookerAward)
            writeNullableItem(level.cookerGodAward)
            writeNullableInt(level.upgradePrice)
        }
        writeInt(config.weeks.size)
        for (week in config.weeks) {
            writeInt(week.index)
            writeInt(week.sections.size)
            for (section in week.sections) {
                writeString(section.name)
                writeTasks(section.tasks)
            }
        }
        writeTasks(config.advancedTasks)
    }

    private fun DataInputStream.readConfig(): FoodContestConfig {
        val activePrice = readNullableInt()
        val upgradeTotalPrice = readInt()
        val levelCount = readInt()
        require(levelCount in 0..MaxLevels) { "等级数异常：$levelCount" }
        val levels = ArrayList<FoodContestLevel>(levelCount)
        repeat(levelCount) {
            levels += FoodContestLevel(
                level = readInt(),
                cookerAward = readNullableItem(),
                cookerGodAward = readNullableItem(),
                upgradePrice = readNullableInt(),
            )
        }
        val weekCount = readInt()
        require(weekCount in 0..MaxWeeks) { "周数异常：$weekCount" }
        val weeks = ArrayList<FoodContestWeek>(weekCount)
        repeat(weekCount) {
            val index = readInt()
            val sectionCount = readInt()
            require(sectionCount in 0..MaxSections) { "版块数异常：$sectionCount" }
            val sections = ArrayList<FoodContestSection>(sectionCount)
            repeat(sectionCount) {
                sections += FoodContestSection(name = readString(), tasks = readTasks())
            }
            weeks += FoodContestWeek(index = index, sections = sections)
        }
        return FoodContestConfig(
            activePrice = activePrice,
            upgradeTotalPrice = upgradeTotalPrice,
            levels = levels,
            weeks = weeks,
            advancedTasks = readTasks(),
        )
    }

    private fun DataOutputStream.writeTasks(tasks: List<FoodContestTask>) {
        writeInt(tasks.size)
        for (task in tasks) {
            writeString(task.id)
            writeString(task.title)
            writeString(task.story)
        }
    }

    private fun DataInputStream.readTasks(): List<FoodContestTask> {
        val count = readInt()
        require(count in 0..MaxTasks) { "任务数异常：$count" }
        val tasks = ArrayList<FoodContestTask>(count)
        repeat(count) {
            tasks += FoodContestTask(id = readString(), title = readString(), story = readString())
        }
        return tasks
    }

    private fun DataOutputStream.writeNullableItem(item: RechargeItem?) {
        writeBoolean(item != null)
        if (item == null) return
        writeString(item.itemId)
        writeInt(item.level)
        writeInt(item.num)
        writeNullableInt(item.days)
        writeBoolean(item.bound)
        writeInt(item.sex)
    }

    private fun DataInputStream.readNullableItem(): RechargeItem? {
        if (!readBoolean()) return null
        return RechargeItem(
            itemId = readString(),
            level = readInt(),
            num = readInt(),
            days = readNullableInt(),
            bound = readBoolean(),
            sex = readInt(),
        )
    }

    private fun DataOutputStream.writeNullableInt(value: Int?) {
        writeBoolean(value != null)
        if (value != null) writeInt(value)
    }

    private fun DataInputStream.readNullableInt(): Int? = if (readBoolean()) readInt() else null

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
