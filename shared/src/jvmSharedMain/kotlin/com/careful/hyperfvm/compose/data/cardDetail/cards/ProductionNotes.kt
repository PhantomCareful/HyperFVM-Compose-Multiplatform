package com.careful.hyperfvm.compose.data.cardDetail.cards

/**
 * 产火类真爱结晶的通用说明。
 *
 * CSV 的每张受结晶加成的产火卡都在 `additional_info` 末尾抄了同一段说明：
 * 产火结晶直接加火苗产量的固定值，不是算完百分比再取整。等级对应的加值有专门的
 * 结晶计算，小贴士里不再重复贴等级表。这里只存一份，
 * 各卡的 [com.careful.hyperfvm.compose.data.cardDetail.DefenseCard.notes] 拼上它即可。
 */
internal val ProductionCrystalNote: String = """
    ## 真爱结晶等级说明
    - 产火类真爱谱加成不是计算百分比加成后取整，是直接加固定值。因此会导致产火卡的真爱谱等级卡在中间的话会非常尴尬😅
""".trimIndent()
