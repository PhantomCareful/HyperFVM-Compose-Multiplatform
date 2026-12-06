package com.careful.hyperfvm.compose.data.image

/**
 * 一张数据图的静态元数据。
 *
 * [name] 是本地文件的基础名（不含目录，也不含 `_dark` / `_light` 深浅色变体后缀）。
 * Java 版每个分类是一个 Activity、每张图是一个 ArrowPreference；Compose 版把它们拍平成
 * 一个瀑布流，靠 [group] 在流里插分组标题。
 */
data class DataImageEntry(
    val name: String,
    val title: String,
    /** 卡片副标题：作者署名或图表说明。 */
    val summary: String? = null,
    /** 分类内的分组标题；同组连续的图片共享一个标题，null 表示不分组。 */
    val group: String? = null,
)

/** 数据图的一个分类，对应 Java 版的一个 `DataImage*Activity`。 */
data class DataImageCategory(
    /** 稳定标识，用作列表 key。 */
    val id: String,
    val title: String,
    /** 分类作者署名，显示在分类标题右侧。 */
    val author: String? = null,
    /** 分类说明，显示为分类下方的一张 tips 卡。 */
    val tips: String? = null,
    val images: List<DataImageEntry>,
)

private const val MouseHpTip = "数据图中的体力均为标准值，实际关卡内可能会修改百分比。"

private const val OthersTip =
    "这些数据图的作者仅代表开发者本人第一次在哪里看到这些数据。部分数据图经过开发者重新制作，" +
        "支持在App开启深色模式时展示深色版本的图片。"

private val CardImages = listOf(
    DataImageEntry("data_image_card_0_1", "新卡速递", "看看最近出了哪些卡片"),
    DataImageEntry("data_image_card_0_2_1", "防御卡名称(Part1)", "包含：普通卡、融合卡、星座卡、纪念卡"),
    DataImageEntry("data_image_card_0_2_2", "防御卡名称(Part2)", "包含：生肖卡、至尊金卡"),
    DataImageEntry("data_image_card_0_3", "神级进化", "包含：合成金卡需要哪些材料卡"),
    DataImageEntry("data_image_card_1", "1.管线类"),
    DataImageEntry("data_image_card_2", "2.投掷类"),
    DataImageEntry("data_image_card_3", "3.(类)海星类&竞技类"),
    DataImageEntry("data_image_card_4", "4.增幅类"),
    DataImageEntry("data_image_card_5", "5.产能类"),
    DataImageEntry("data_image_card_6", "6.反弹类&承载类"),
    DataImageEntry("data_image_card_7", "7.专业防空"),
    DataImageEntry("data_image_card_8", "8.喷壶类"),
    DataImageEntry("data_image_card_9", "9.追踪类"),
    DataImageEntry("data_image_card_10", "10.杂项类"),
    DataImageEntry("data_image_card_11", "11.直线射击类"),
    DataImageEntry("data_image_card_12", "12.炸弹I类"),
    // 注意这张的名字带尾部下划线，与上面那张是两张不同的图，匹配变体时不能按前缀判断。
    DataImageEntry("data_image_card_12_", "12'.炸弹II类"),
    DataImageEntry("data_image_card_13", "13.“强力”辅助类"),
    DataImageEntry("data_image_card_14", "14.防御类"),
    DataImageEntry("data_image_card_15", "15.融合卡", "全新玩法"),
    DataImageEntry("data_image_card_16", "16.真爱结晶", "包含：结晶合成、强化、分解"),
    DataImageEntry("data_image_card_17", "17.食神谱", "包含：开启食神谱需要的卡片、加成、同时可开启食谱数"),
    DataImageEntry("data_image_card_18", "18.特别说明", "针对一些卡片的各种补充说明"),
)

private val WeaponAndGemImages = listOf(
    DataImageEntry("data_image_weapon_and_gem_0_1", "神级进化", "旧三神→新三神→超三神→补强宝石"),
    DataImageEntry("data_image_weapon_and_gem_1", "1.主武器"),
    DataImageEntry("data_image_weapon_and_gem_2", "2.副武器"),
    DataImageEntry("data_image_weapon_and_gem_3", "3.超级武器"),
    DataImageEntry("data_image_weapon_and_gem_4", "4.外观模型&子弹样式"),
    DataImageEntry("data_image_weapon_and_gem_5", "5.宝石强化&分解&进化返还"),
)

private val DecomposeAndGetTitles = listOf(
    "1.至尊金卡", "2.星座卡", "3.鸡年生肖卡", "4.狗年生肖卡", "5.猪年生肖卡", "6.鼠年生肖卡",
    "7.牛年生肖卡", "8.虎年生肖卡", "9.兔年生肖卡", "10.龙年生肖卡", "11.蛇年生肖卡", "12.马年生肖卡",
)

private val DecomposeAndGetImages = DecomposeAndGetTitles.mapIndexed { index, title ->
    DataImageEntry("data_image_decompose_and_get_${index + 1}", title)
}

private val MouseHpTitles = listOf(
    "1.美味岛&火山岛&浮空岛",
    "2.星际穿越&海底&转职&竞技岛",
    "3.暑假岛",
    "4.跨服远征–小兵",
    "5.魔塔蛋糕–小兵",
    "6.巅峰对决",
    "7.跨服远征–BOSS",
    "8.魔塔蛋糕–BOSS",
    "9.萌宠神殿",
    "10.特殊召唤物",
)

private val MouseHpImages = MouseHpTitles.mapIndexed { index, title ->
    DataImageEntry("data_image_mouse_hp_${index + 1}", title)
}

private val OthersImages = listOf(
    DataImageEntry("data_image_others_1", "1.跨服徽章掉落数据", "By Phantom_Careful"),
    DataImageEntry("data_image_others_2", "2.转运数据", "By 夏夜浅酌"),
    DataImageEntry("data_image_others_3", "3.大富翁", "By So陌路の"),
    DataImageEntry("data_image_others_4", "4.垫卡概率对照表", "By Phantom_Careful"),
    DataImageEntry("data_image_others_5", "5.宠物数据", "By So陌路の"),
    DataImageEntry("data_image_others_6", "6.世界BOSS段位数据", "By Phantom_Careful"),
    DataImageEntry("data_image_others_7", "7.角色等级数据", "By Phantom_Careful"),
    DataImageEntry("data_image_others_8", "8.游戏功能解锁条件对照表", "By 哪片花火"),
)

/**
 * 仪表盘活动详情专用的两张米鼠图：三岛兑换图与营地任务解谜图。
 *
 * 这两张图只在仪表盘的「三岛」「营地任务」弹层里展示，不进数据图合集的目录与气泡；
 * 为保证时效性，它们也不参与数据图合集的整包更新，而是每次仪表盘刷新时
 * 按云端清单单独增量下载，见 [DashboardDataImageSync]。
 */
val DashboardDataImages: List<DataImageEntry> = listOf(
    DataImageEntry("tiramisu_image_1", "三岛兑换图"),
    DataImageEntry("tiramisu_image_2", "营地任务解谜图"),
)

/**
 * 数据图全目录，顺序与 Java 版 `activity_data_image_index.xml` 的卡片顺序一致。
 *
 * 云端清单（`DataImagesUrl.m3u`）与 Java 版共用，凡是在这里登记过的图都参与整包更新；
 * 只给 Java 版旧入口的几张（如大赛任务图 2–4 号）、已下架的米鼠图，以及
 * [DashboardDataImages] 里单独维护的两张图都不在目录里，拉取清单时会被过滤掉。
 */
val DataImageCategories: List<DataImageCategory> = listOf(
    DataImageCategory(
        id = "card",
        title = "防御卡数据图",
        author = "By So陌路の",
        images = CardImages,
    ),
    DataImageCategory(
        id = "weapon_and_gem",
        title = "武器宝石数据图",
        author = "By So陌路の",
        images = WeaponAndGemImages,
    ),
    DataImageCategory(
        id = "decompose_and_get",
        title = "分解兑换数据图",
        author = "By So陌路の",
        images = DecomposeAndGetImages,
    ),
    DataImageCategory(
        id = "mouse_hp",
        title = "老鼠血量数据图",
        author = "By So陌路の",
        tips = MouseHpTip,
        images = MouseHpImages,
    ),
    DataImageCategory(
        id = "others",
        title = "其他数据图",
        tips = OthersTip,
        images = OthersImages,
    ),
)

/**
 * 内容直达里的一个入口：一个分类，或分类内的一个分组。
 *
 * [group] 为 null 表示整个分类；否则只取该分类里 [DataImageEntry.group] 相同的图。
 * 气泡标题在分类名后接分组名（「分类名·分组名」），三级页顶栏也用同一个标题。
 */
data class DataImageCollection(
    val category: DataImageCategory,
    val group: String? = null,
) {
    val title: String get() = group?.let { "${category.title}·$it" } ?: category.title

    /** 本入口包含的图片；目录顺序原样保留。 */
    val images: List<DataImageEntry>
        get() = group?.let { name -> category.images.filter { it.group == name } } ?: category.images
}

/**
 * 内容直达「数据图合集」大卡下的全部气泡入口，顺序与 [DataImageCategories] 一致。
 *
 * 分类里声明过分组的按分组拆成多个入口，其余分类各一个入口。
 */
val DataImageCollections: List<DataImageCollection> = buildList {
    DataImageCategories.forEach { category ->
        val groups = category.images.mapNotNull { it.group }.distinct()
        if (groups.isEmpty()) {
            add(DataImageCollection(category))
        } else {
            groups.forEach { group -> add(DataImageCollection(category, group)) }
        }
    }
}

/** 按分类 id 与分组名找回入口；老存档里只剩分类时 group 为 null。 */
fun dataImageCollection(categoryId: String, group: String?): DataImageCollection? =
    DataImageCollections.firstOrNull { it.category.id == categoryId && it.group == group }

/**
 * 数据图合集参与整包更新的全部基础图，按目录顺序展开。
 *
 * 不含 [DashboardDataImages]：那两张图由仪表盘刷新单独同步，不混进整包版本号。
 */
val AllDataImages: List<DataImageEntry> = DataImageCategories.flatMap { it.images }

/** 按基础名找一张图的元数据：先查数据图目录，再查仪表盘专用的两张图。 */
fun dataImageByName(name: String): DataImageEntry? =
    AllDataImages.firstOrNull { it.name == name } ?: DashboardDataImages.firstOrNull { it.name == name }
