package com.careful.hyperfvm.compose.data.configPackage

import com.careful.hyperfvm.compose.platform.AppEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** 一份游戏配置正文与它的来源标记。 */
data class GameConfigText(val body: String, val stamp: String)

/**
 * 游戏明文配置的唯一取数口：全部来自官方配置包 `config.data`。
 *
 * 道具表 `card_desc.xml`、续费表 `market_item.xml` 与欢乐扭蛋 `active_egg.xml`
 * 都不再打进 App 数据包：数据包只放图片与概率公示，配置一律读官方包，
 * 数据包更新也就不必再为了几份 XML 重发一遍。
 *
 * 来源标记 [GameConfigText.stamp] 用来校验本地的解析缓存：
 * `pkg:<包时间>`，每次换包都会变；包不可用（首次启动没网、缓存也没有）时
 * 返回 null，由使用方按自己的失败态处理。
 */
object GameConfigSource {

    /** 包来源标记的前缀。 */
    private const val PackageStampPrefix = "pkg:"

    /**
     * 读一份配置正文；包不可用或包里没有这个条目时返回 null。
     *
     * 取包走 [ConfigPackageRepository.load]（内存 → 磁盘 → 在线），
     * 因此首次使用时会为配置包联网一次，之后都走缓存。
     */
    suspend fun read(env: AppEnv, name: String): GameConfigText? = withContext(Dispatchers.IO) {
        val state = ConfigPackageRepository.load(env)
        if (state !is ConfigPackageState.Ready) return@withContext null
        val body = ConfigPackageRepository.entry(state, name) ?: return@withContext null
        GameConfigText(body, packageStamp(state))
    }

    /**
     * 只算来源标记、不读正文：给「本地缓存还要不要重建」这类判断用。
     *
     * 会把 config.data 加载进内存（内存 → 磁盘 → 网络），与 [read] 同一口径。
     */
    suspend fun stamp(env: AppEnv, name: String): String? = withContext(Dispatchers.IO) {
        stampOf(name, ConfigPackageRepository.load(env))
    }

    /**
     * 用调用方手里的包直接读一份正文，不联网。
     *
     * 启动预热（[com.careful.hyperfvm.compose.data.datapack.DataPackRepository]）本来就
     * 拿着包状态，再走 [read] 只会多做一次内存命中判断；这里直接把包传进来。
     */
    fun read(state: ConfigPackageState.Ready, name: String): GameConfigText? {
        val body = ConfigPackageRepository.entry(state, name) ?: return null
        return GameConfigText(body, packageStamp(state))
    }

    /** 用调用方手里的包直接算来源标记，不联网；包里没有这个条目时返回 null。 */
    fun stamp(state: ConfigPackageState.Ready, name: String): String? = stampOf(name, state)

    /**
     * 同步版本：只用内存里的包，不联网。
     *
     * 启动阶段的 [com.careful.hyperfvm.compose.data.datapack.DataPackRepository.check]
     * 会先调 [ConfigPackageRepository.peek] 把磁盘上的包装进内存，这里就能拿到包时间；
     * 内存里还没有包时返回 null。
     */
    fun peekStamp(env: AppEnv, name: String): String? =
        stampOf(name, ConfigPackageRepository.cached())

    private fun stampOf(name: String, state: ConfigPackageState?): String? {
        if (state !is ConfigPackageState.Ready || !state.packageData.contains(name)) return null
        return packageStamp(state)
    }

    private fun packageStamp(state: ConfigPackageState.Ready): String =
        "$PackageStampPrefix${state.updatedAtEpochSecond}"
}
