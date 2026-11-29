package com.careful.hyperfvm.compose.data.honorHall

import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * 列表的上次筛选选择：看哪个平台、是否查具体区服、区服号码。
 *
 * [platformId] 为 null 表示大总榜（三个平台的全部区服一起排）。
 * 五个榜单共用一份选择：换榜单或下次启动都按同一份选择展示，不各记一套。
 */
data class HonorRankFilterSelection(
    val platformId: String? = null,
    val serverMode: Boolean = false,
    val serverInput: String = "",
)

/**
 * 把 [HonorRankFilterSelection] 存进 SharedPreferences。
 *
 * 只记选择，不记数据：榜单数据本身按 08:00 周期缓存在别处，
 * 打开页面时仍然抓取全部平台区服的数据，这里只决定进来后先看哪一段。
 */
class HonorRankPreferences(env: AppEnv) {

    private val prefs = env.prefs(PrefsName)

    /** 上次的选择；没存过时返回默认值（大总榜）。 */
    fun readSelection(): HonorRankFilterSelection = HonorRankFilterSelection(
        platformId = prefs.getString(KeyPlatform, null)?.takeIf { it.isNotEmpty() },
        serverMode = prefs.getBoolean(KeyServerMode, false),
        serverInput = prefs.getString(KeyServerInput, null).orEmpty(),
    )

    /** 三处选择一起写入，只落一次盘。 */
    fun saveSelection(selection: HonorRankFilterSelection) {
        prefs.putString(KeyPlatform, selection.platformId)
        prefs.putBoolean(KeyServerMode, selection.serverMode)
        prefs.putString(KeyServerInput, selection.serverInput)
        prefs.commit()
    }

    private companion object {
        const val PrefsName = "hyperfvm_honor_rank"
        const val KeyPlatform = "platformId"
        const val KeyServerMode = "serverMode"
        const val KeyServerInput = "serverInput"
    }
}
