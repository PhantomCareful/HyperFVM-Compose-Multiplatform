package com.careful.hyperfvm.compose.data.honorHall

import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * 列表的上次筛选选择：看哪个平台、是否查具体区服、区服号码。
 *
 * [platformId] 为 null 表示大总榜（三个平台的全部区服一起排）。
 * 这是一个榜单内部的选择；跨榜单保存时按 [HonorRankKind.id] 分键，
 * 经验榜看「4399 · 5服」不会影响富豪榜仍停在大总榜。
 */
data class HonorRankFilterSelection(
    val platformId: String? = null,
    val serverMode: Boolean = false,
    val serverInput: String = "",
)

/**
 * 把 [HonorRankFilterSelection] 按榜单分别存进 SharedPreferences。
 *
 * 只记选择，不记数据：榜单数据本身按 08:00 周期缓存在别处，
 * 打开页面时仍然抓取全部平台区服的数据，这里只决定进来后先看哪一段。
 *
 * 键都带榜单前缀（如 `experience.platformId`），五个榜单各记一套。
 * 旧版本存的是无前缀的共用键，升级后不再读取：各榜首次进入从大总榜开始，
 * 这正是「筛选互不影响」的预期行为。
 */
class HonorRankPreferences(env: AppEnv) {

    private val prefs = env.prefs(PrefsName)

    /** 该榜单上次的选择；没存过时返回默认值（大总榜）。 */
    fun readSelection(kind: HonorRankKind): HonorRankFilterSelection = HonorRankFilterSelection(
        platformId = prefs.getString(key(kind, KeyPlatform), null)?.takeIf { it.isNotEmpty() },
        serverMode = prefs.getBoolean(key(kind, KeyServerMode), false),
        serverInput = prefs.getString(key(kind, KeyServerInput), null).orEmpty(),
    )

    /** 三处选择一起写入，只落一次盘。 */
    fun saveSelection(kind: HonorRankKind, selection: HonorRankFilterSelection) {
        prefs.putString(key(kind, KeyPlatform), selection.platformId)
        prefs.putBoolean(key(kind, KeyServerMode), selection.serverMode)
        prefs.putString(key(kind, KeyServerInput), selection.serverInput)
        prefs.commit()
    }

    /** 键带榜单前缀：`experience.platformId`、`consume.platformId`……各榜互不覆盖。 */
    private fun key(kind: HonorRankKind, name: String): String = "${kind.id}.$name"

    private companion object {
        const val PrefsName = "hyperfvm_honor_rank"
        const val KeyPlatform = "platformId"
        const val KeyServerMode = "serverMode"
        const val KeyServerInput = "serverInput"
    }
}
