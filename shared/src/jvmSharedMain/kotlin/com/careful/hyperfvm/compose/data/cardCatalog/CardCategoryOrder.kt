package com.careful.hyperfvm.compose.data.cardCatalog

import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.platform.Logs

/**
 * 目录页在「按数据表类别顺序」模式下的所属分类顺序。
 *
 * 目录页按每张卡的「所属分类」排序：分类原文取自详情库的 `profile.category`，
 * 这里按游戏内的分类顺序列出全部 80 个分类，文案须与详情库逐字一致。
 * 肉松清明粿所属分类有两行，只取第一行参与排序。
 *
 * 同一分类内的卡片按 [CardLibrary.cards] 的登记顺序排；不在本表里的分类
 * （例如以后新增卡时忘了登记）排在目录最后，并在首次构建排序索引时告警一次。
 */
internal object CardCategoryOrder {

    /** 全部所属分类，顺序即分类顺序模式下目录页的展示顺序。 */
    val categories: List<String> = listOf(
        "管线类/水管类",
        "管线类/三线类",
        "管线类/传统直线类",
        "管线类/枪塔类",
        "投掷类/多线投手/A.三线投手",
        "投掷类/多线投手/B.追踪投手",
        "投掷类/单线投手",
        "投掷类/灼烧投手",
        "海星类",
        "类海星类/A.扇形类",
        "类海星类/B.章鱼类",
        "类海星类/C.旋涡类",
        "竞技类",
        "增幅类/子弹类增幅/A.平射增幅",
        "增幅类/子弹类增幅",
        "增幅类/子弹类增幅/B.投掷增幅",
        "增幅类/名单类增幅/A.追踪增幅",
        "增幅类/名单类增幅/B.五向增幅",
        "增幅类/名单类增幅/C.喷壶增幅",
        "增幅类/名单类增幅/D.固定轨迹增幅",
        "增幅类/名单类增幅/E.产能增幅",
        "增幅类/全能增幅",
        "产能类/主职产火/A.常规型",
        "产能类/主职产火/B.特殊型",
        "产能类/储能产火",
        "反弹类",
        "承载类/A.木盘类",
        "承载类",
        "承载类/B.棉花类",
        "专业防空/纯对空类",
        "专业防空/陆空兼备类/A.对空对地均为直线，优先对空，对地不过火",
        "专业防空/陆空兼备类/B.对空对地均为直线，空地同级，对地可过火",
        "专业防空/陆空兼备类/C.直线对地，全屏追踪对空，优先对空，对地可过火",
        "咖啡喷壶类",
        "旋转喷壶类",
        "追踪类/飞镖追踪",
        "追踪类/群轰追踪",
        "追踪类/散点追踪",
        "追踪类/直线追踪",
        "追踪类/专注追踪",
        "追踪类/特殊追踪",
        "杂项类/吞噬类",
        "杂项类/连携类",
        "杂项类/近战类/A.拳击类",
        "杂项类/近战类/B.鱼刺类（无法被啃食）",
        "杂项类/衍生类",
        "直线射击类/特殊直线类",
        "直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类",
        "直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类",
        "直线射击类/A型穿透类（不可过火，不可反弹）/C.固定轨迹类",
        "直线射击类/B型穿透类（可过火，不可反弹）/A.直射类",
        "直线射击类/B型穿透类（可过火，可反弹）/A.直射类",
        "直线射击类/B型穿透类（可过火，可反弹）/B.穿透整行类",
        "炸弹I类/轰炸型",
        "炸弹I类/持续型/A.攻击跟随时间轴",
        "炸弹I类/持续型/B.攻击跟随自身",
        "炸弹I类/持续型/C.固定轨迹类",
        "炸弹II类/瞬爆型/A.常规型（没有特别说明的均为900灰烬爆炸）",
        "炸弹II类/瞬爆型/B.生产型",
        "炸弹II类/瞬爆型/C.控制型",
        "炸弹II类/瞬爆型/D.冲撞型",
        "炸弹II类/触发型/A.碾压型",
        "炸弹II类/触发型/B.常规型",
        "炸弹II类/触发型/C.生产型（固定生产2朵火苗，某些鼹鼠不算作击杀目标）",
        "强力辅助类/冷却&复制&变星/A.冷却类",
        "强力辅助类/冷却&复制&变星/B.复制类",
        "强力辅助类/冷却&复制&变星/C.星级变换",
        "强力辅助类/清除场地事件/A.照明（驱散场地迷雾，照亮特定老鼠）",
        "强力辅助类/清除场地事件/B.吹风（吹走迷雾、沙尘暴或特定老鼠）",
        "强力辅助类/清除场地事件/C.清障（清除关卡事件造成的障碍物）",
        "强力辅助类/清除场地事件/D.去冰（将范围内冰块还原成卡片）",
        "强力辅助类/特殊增益/A.定点保护",
        "强力辅助类/特殊增益/B.体力强化",
        "强力辅助类/特殊增益/C.情绪价值增益",
        "强力辅助类/特殊增益/D.伤害转移",
        "强力辅助类/变道控制聚怪",
        "防御类/面包类",
        "防御类/护罩类/A.反伤护罩",
        "防御类/护罩类/B.产能护罩",
        "防御类/护罩类/C.攻击护罩",
    )

    /** 分类 → 展示顺序下标。 */
    private val orderByCategory: Map<String, Int> = categories.withIndex().associate { (index, category) ->
        category to index
    }

    /**
     * 目录卡在详情库里的排序信息。
     *
     * @param category 详情卡 `profile.category` 的第一行（所属分类）。
     * @param rank 在 [CardLibrary.cards] 里的登记下标，同一分类内按它排。
     */
    class DetailEntry(
        val category: String,
        val rank: Int,
    )

    /** 形态卡图 → 详情卡排序信息；目录卡用主形态的卡图反查，详情库与目录卡表 1:1 对应。 */
    private val detailEntriesByImage: Map<String, DetailEntry> by lazy {
        buildMap {
            CardLibrary.cards.forEachIndexed { rank, card ->
                val category = card.profile.category.lineSequence()
                    .map { it.trim() }
                    .firstOrNull { it.isNotEmpty() }
                    ?: return@forEachIndexed
                val entry = DetailEntry(category, rank)
                card.forms.forEach { form -> put(form.image, entry) }
            }
        }
    }

    /** 目录卡对应的详情库排序信息；找不到返回 null（排序时排在最后）。 */
    fun detailEntryOf(card: DefenseCard): DetailEntry? =
        card.forms.firstOrNull()?.let { detailEntriesByImage[it.image] }

    /** 分类的展示顺序下标；未登记的分类返回 [categories] 的长度，排在已登记分类之后。 */
    fun orderOf(category: String?): Int = category?.let(orderByCategory::get) ?: categories.size

    /** 详情库里出现过、但未登记展示顺序的分类。用于首次构建排序索引时告警。 */
    val unknownCategories: List<String> by lazy {
        detailEntriesByImage.values
            .map { it.category }
            .filter { it !in orderByCategory }
            .distinct()
            .sorted()
            .also { unknown ->
                if (unknown.isNotEmpty()) {
                    Logs.w(LogTag, "以下所属分类未登记展示顺序，将排在目录最后：$unknown")
                }
            }
    }
}

private const val LogTag = "CardCategoryOrder"
