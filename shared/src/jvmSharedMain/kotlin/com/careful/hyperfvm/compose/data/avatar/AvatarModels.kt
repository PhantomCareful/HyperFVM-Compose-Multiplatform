package com.careful.hyperfvm.compose.data.avatar

import com.careful.hyperfvm.compose.data.catalog.CatalogSex

/**
 * 试衣间的 7 个可穿戴槽位，对应游戏 `UserSmallAvatar` 的绘制槽位。
 *
 * [nibble] 是道具 id 的槽位编码（16 进制 id 第 20~23 位）：
 * 2 帽子 / 3 眼镜 / 4 头发 / 5 脸饰 / 6 衣服 / 7 眼睛 / 11 翅膀；
 * 其它编码（徽章、戒指、功能道具等）不在试衣间里出现。
 */
enum class AvatarSlot(val label: String, val nibble: Int) {
    Hat("帽子", 2),
    Glasses("眼镜", 3),
    Hair("头发", 4),
    Face("脸饰", 5),
    Clothes("衣服", 6),
    Eye("眼睛", 7),
    Wing("翅膀", 11),
    ;

    companion object {
        private val byNibble = entries.associateBy { it.nibble }

        /** 槽位编码转槽位；不是 7 个可穿戴槽位之一时返回 null。 */
        fun fromNibble(nibble: Int): AvatarSlot? = byNibble[nibble]
    }
}

/**
 * 一件可试穿的饰品：来自 `card_desc.xml` 的 0x14 段道具。
 *
 * [id] 是图床 / 数据包统一用的 `x` + 十六进制写法（如 `x14204010`），
 * 兼做列表 key 与图片文件名；[sex] 来自 id 第 4~7 位的性别编码。
 */
data class AvatarItem(
    val id: String,
    val name: String,
    val slot: AvatarSlot,
    val sex: CatalogSex,
)

/**
 * 一套搭配：性别 + 每个槽位选中的饰品 id。
 *
 * [slots] 只存实际穿戴的槽位，没穿的槽位四舍五入用对应性别的底图兜底
 * （见 `AvatarPreview` 的合成规则）；[isEmpty] 表示整套都是底图。
 */
data class AvatarOutfit(
    val sex: CatalogSex = CatalogSex.Female,
    val slots: Map<AvatarSlot, String> = emptyMap(),
) {
    /** 某个槽位当前穿戴的饰品 id；没穿返回 null。 */
    fun itemId(slot: AvatarSlot): String? = slots[slot]

    /** 一件饰品都没穿：预览面板据此收掉「重置」「保存到衣橱」。 */
    val isEmpty: Boolean get() = slots.isEmpty()

    /** 已穿戴的饰品数：只用于顶栏副标题。 */
    val wornCount: Int get() = slots.size

    /** 换掉 / 脱下某个槽位：传 null 表示脱下。 */
    fun withSlot(slot: AvatarSlot, itemId: String?): AvatarOutfit =
        copy(slots = if (itemId == null) slots - slot else slots + (slot to itemId))
}

/** 衣橱里保存下来的一套搭配。[id] 是本地生成、不与其它条目重复的稳定标识。 */
data class WardrobeEntry(
    val id: String,
    val outfit: AvatarOutfit,
    val savedAt: Long,
)
