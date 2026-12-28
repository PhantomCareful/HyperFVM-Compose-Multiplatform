package com.careful.hyperfvm.compose.data.avatar

import com.careful.hyperfvm.compose.data.catalog.CatalogSex
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.KeyValueStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

/**
 * 试衣间的本地状态：当前搭配与衣橱里保存的搭配组合。
 *
 * 数据存在独立的键值存储（`hyperfvm_dress_up`）里：当前搭配一件饰品改一次就落盘，
 * 下次进试衣间原样穿回；衣橱按保存时间从新到旧排列，每套带独立 id。
 * 所有读回都按容错处理，存储损坏时退回空状态，不影响页面打开。
 */
object DressUpStore {

    private const val PrefsName = "hyperfvm_dress_up"
    private const val KeyOutfit = "outfit"
    private const val KeyWardrobe = "wardrobe"

    private var prefs: KeyValueStore? = null

    private val _outfit = MutableStateFlow(AvatarOutfit())
    val outfit: StateFlow<AvatarOutfit> = _outfit.asStateFlow()

    private val _wardrobe = MutableStateFlow<List<WardrobeEntry>>(emptyList())
    val wardrobe: StateFlow<List<WardrobeEntry>> = _wardrobe.asStateFlow()

    /** 进程里读一次本地存储：当前搭配与衣橱都从磁盘恢复。 */
    fun init(env: AppEnv) {
        if (prefs != null) return
        val store = env.prefs(PrefsName)
        prefs = store
        _outfit.value = runCatching { decodeOutfit(store.getString(KeyOutfit, null)) }
            .getOrDefault(AvatarOutfit())
        _wardrobe.value = runCatching { decodeWardrobe(store.getString(KeyWardrobe, null)) }
            .getOrDefault(emptyList())
    }

    /** 当前搭配有变化：更新内存并落盘；点同一件饰品时不重复写。 */
    fun updateOutfit(env: AppEnv, outfit: AvatarOutfit) {
        if (_outfit.value == outfit) return
        val store = ensurePrefs(env)
        _outfit.value = outfit
        store.putString(KeyOutfit, encodeOutfit(outfit))
        store.commit()
    }

    /**
     * 把一套搭配保存进衣橱（默认保存当前搭配）。
     *
     * 空搭配（一件饰品都没穿）不允许保存，返回 null；保存成功后新条目排在最前，
     * 返回新条目；id 用时间戳生成，撞上已有 id 时加下标避让。
     */
    fun saveOutfitToWardrobe(env: AppEnv, outfit: AvatarOutfit = _outfit.value): WardrobeEntry? {
        if (outfit.isEmpty) return null
        val store = ensurePrefs(env)
        val now = System.currentTimeMillis()
        val current = _wardrobe.value
        var id = "w$now"
        var suffix = 1
        while (current.any { it.id == id }) {
            id = "w${now}_${suffix++}"
        }
        val entry = WardrobeEntry(id = id, outfit = outfit, savedAt = now)
        _wardrobe.value = listOf(entry) + current
        store.putString(KeyWardrobe, encodeWardrobe(_wardrobe.value))
        store.commit()
        return entry
    }

    /** 从衣橱删掉一套搭配。 */
    fun removeWardrobeEntry(env: AppEnv, id: String) {
        val current = _wardrobe.value
        val remaining = current.filterNot { it.id == id }
        if (remaining.size == current.size) return
        val store = ensurePrefs(env)
        _wardrobe.value = remaining
        store.putString(KeyWardrobe, encodeWardrobe(remaining))
        store.commit()
    }

    private fun ensurePrefs(env: AppEnv): KeyValueStore {
        init(env)
        return prefs!!
    }

    // ==================== 本地存储格式 ====================

    /** 一套搭配的 JSON：`{"sex":"male"/"female","slots":{槽位名:饰品id}}`。 */
    private fun outfitJson(outfit: AvatarOutfit): JSONObject = JSONObject()
        .put("sex", if (outfit.sex == CatalogSex.Male) "male" else "female")
        .put(
            "slots",
            JSONObject().apply {
                outfit.slots.forEach { (slot, itemId) -> put(slot.name, itemId) }
            },
        )

    private fun encodeOutfit(outfit: AvatarOutfit): String = outfitJson(outfit).toString()

    private fun encodeWardrobe(entries: List<WardrobeEntry>): String {
        val array = JSONArray()
        entries.forEach { entry ->
            array.put(
                JSONObject()
                    .put("id", entry.id)
                    .put("savedAt", entry.savedAt)
                    .put("outfit", outfitJson(entry.outfit)),
            )
        }
        return array.toString()
    }

    private fun decodeOutfit(text: String?): AvatarOutfit {
        if (text.isNullOrBlank()) return AvatarOutfit()
        return decodeOutfit(JSONObject(text))
    }

    private fun decodeOutfit(json: JSONObject): AvatarOutfit {
        val sex = if (json.optString("sex") == "male") CatalogSex.Male else CatalogSex.Female
        val slotsJson = json.optJSONObject("slots") ?: return AvatarOutfit(sex = sex)
        val slots = buildMap {
            AvatarSlot.entries.forEach { slot ->
                val itemId = slotsJson.optString(slot.name)
                if (itemId.isNotEmpty()) put(slot, itemId)
            }
        }
        return AvatarOutfit(sex = sex, slots = slots)
    }

    private fun decodeWardrobe(text: String?): List<WardrobeEntry> {
        if (text.isNullOrBlank()) return emptyList()
        val array = JSONArray(text)
        val result = ArrayList<WardrobeEntry>(array.length())
        for (index in 0 until array.length()) {
            val json = array.optJSONObject(index) ?: continue
            val id = json.optString("id").takeIf { it.isNotEmpty() } ?: continue
            val outfitJson = json.optJSONObject("outfit") ?: continue
            val outfit = runCatching { decodeOutfit(outfitJson) }.getOrNull() ?: continue
            // 空搭配进不来（保存入口已拦），旧数据里万一带上也不展示一张全底图卡片。
            if (outfit.isEmpty) continue
            result += WardrobeEntry(id = id, outfit = outfit, savedAt = json.optLong("savedAt"))
        }
        return result
    }
}
