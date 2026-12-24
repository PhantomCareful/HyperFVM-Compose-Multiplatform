package com.careful.hyperfvm.compose.data.cookery

/**
 * 食神谱合集的数据表：三个分组共 59 张卡。
 *
 * 卡片内容由 `tool/cookery_gen.ps1` 抽取到 CookeryCardsGrade1/2/3.kt；
 * 静态数据只求值一次，详情弹层直接引用卡对象。
 */
internal object CookeryData {

    /** 目录页的三个分组。 */
    val sections: List<CookerySection> = listOf(
        CookerySection("上等佳肴", CookeryGrade1Cards),
        CookerySection("秘制佳肴", CookeryGrade2Cards),
        CookerySection("极品佳肴", CookeryGrade3Cards),
    )

    /**
     * 卡图 id → 食神谱。
     *
     * 防御卡详情页只记着「这张卡吃哪几张食神谱」和它们的卡图，点开时按图反查
     * 完整内容，食神谱数据只需在 `CookeryCardsGrade*` 里保存一份。
     */
    private val byImage: Map<String, CookeryCard> =
        sections.flatMap { it.cards }.associateBy { it.image }

    /** 按卡图 id 反查食神谱；未登记的图返回 null。 */
    fun cardOf(image: String): CookeryCard? = byImage[image]
}
