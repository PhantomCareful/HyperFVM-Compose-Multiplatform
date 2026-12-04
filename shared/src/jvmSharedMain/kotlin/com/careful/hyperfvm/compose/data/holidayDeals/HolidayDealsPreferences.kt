package com.careful.hyperfvm.compose.data.holidayDeals

import com.careful.hyperfvm.compose.platform.AppEnv

/**
 * 内容直达目录页的排序偏好：六张大卡的顺序。
 *
 * 与数据中心一样只存 id 的逗号串：卡片本身是代码里的固定列表，
 * 版本升级新增卡片时，没存过的 id 由界面按默认顺序接在末尾，不丢排序。
 */
class HolidayDealsPreferences(env: AppEnv) {

    private val prefs = env.prefs(PrefsName)

    /** 六张大卡的顺序；没存过时返回空列表，由界面按默认顺序展示。 */
    fun readCardOrder(): List<String> = read(KeyCardOrder)

    /** 拖动结束后落盘；顺序里只存卡片 id，未知 id 读回时由界面过滤。 */
    fun saveCardOrder(ids: List<String>) = write(KeyCardOrder, ids)

    private fun read(key: String): List<String> =
        prefs.getString(key, null)
            .orEmpty()
            .split(",")
            .filter { it.isNotEmpty() }
            .distinct()

    private fun write(key: String, ids: List<String>) {
        prefs.putString(key, ids.joinToString(separator = ","))
        prefs.commit()
    }

    companion object {
        private const val PrefsName = "hyperfvm_holiday_deals"
        private const val KeyCardOrder = "cardOrder"
    }
}
