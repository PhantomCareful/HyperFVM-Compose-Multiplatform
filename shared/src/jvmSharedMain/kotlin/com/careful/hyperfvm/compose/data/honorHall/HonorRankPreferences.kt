package com.careful.hyperfvm.compose.data.honorHall

import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * 列表的上次筛选选择：看哪个平台、具体区服号码。
 *
 * [platformId] 为 null 表示大总榜（全部平台的所有区服一起排）。
 * [serverInput] 为空表示看所选平台的总榜；非空表示看该区服的榜单。
 * 这是一个榜单内部的选择；跨榜单保存时按 [HonorRankKind.id] 分键，
 * 经验榜看「4399 · 5服」不会影响富豪榜仍停在大总榜。
 */
data class HonorRankFilterSelection(
    val platformId: String? = null,
    val serverInput: String = "",
)

/**
 * 把 [HonorRankFilterSelection] 按榜单分别存进 SharedPreferences。
 *
 * 只记选择，不记数据：榜单数据本身按 08:00 周期缓存在别处，
 * 打开页面时仍然抓取全部平台区服的数据，这里只决定进来后先看哪一段。
 *
 * 键都带榜单前缀（如 `experience.platformId`），六个榜单各记一套。
 * 旧版本存的是无前缀的共用键，升级后不再读取：各榜首次进入从大总榜开始，
 * 这正是「筛选互不影响」的预期行为。
 */
class HonorRankPreferences(env: AppEnv) {

    private val prefs = env.prefs(PrefsName)

    /** 该榜单上次的选择；没存过时返回默认值（大总榜）。 */
    fun readSelection(kind: HonorRankKind): HonorRankFilterSelection {
        val platformId = prefs.getString(key(kind, KeyPlatform), null)?.takeIf { it.isNotEmpty() }
        // 旧版本用单独的「是否查询具体区服榜单」开关（serverMode）决定是否看区服，
        // 开关关着时 serverInput 里可能还残留着上次选的号码；按新语义（号码非空即区服视图）
        // 会误进区服榜单，所以旧开关为 false 时把残留号码当作没选，回到平台总榜。
        val serverInput = if (prefs.getBoolean(key(kind, KeyServerMode), false)) {
            prefs.getString(key(kind, KeyServerInput), null).orEmpty()
        } else {
            ""
        }
        return HonorRankFilterSelection(platformId = platformId, serverInput = serverInput)
    }

    /** 平台与区服一起写入，只落一次盘。 */
    fun saveSelection(kind: HonorRankKind, selection: HonorRankFilterSelection) {
        prefs.putString(key(kind, KeyPlatform), selection.platformId)
        // 旧开关已取消，仍按新语义同步写一份（号码非空即区服视图），回退到旧版本时行为一致。
        prefs.putBoolean(key(kind, KeyServerMode), selection.serverInput.isNotEmpty())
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
