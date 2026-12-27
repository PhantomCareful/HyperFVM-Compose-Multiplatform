package com.careful.hyperfvm.compose.data.weaponGem

/**
 * 武器宝石全能数据库的目录数据：主武器 24 把 / 副武器 12 把 / 超级武器 14 把，共 50 把；其中 50 把有详情数据。
 *
 * 名字、描述与图片 id 都是游戏内口径，取自 `card_desc.xml` 中类型为主武器 / 副武器 /
 * 超级武器的条目（数据表里的叫法可能与游戏内不一致，以这里为准）；只收录三个数据表里
 * 有的武器，没上线的废案已剔除；图片 id 与数据包里的图片文件一一对应（武器为图床 0x24 高清档，宝石为 0x14 低清档）。
 * 详情数据来自数据表，目前收录主武器表的全部 24 把、副武器表的全部 12 把与超级武器表的全部 14 把：
 * 主武器通用分组 7 把 + 专属分组 17 把，6 颗通用宝石对所有主武器共用且数据一致，
 * 海神镖枪与海神镖枪-7周年版共用同一张表、各有自己的攻击力与描述，变身外观暂不收录；
 * 副武器通用宝石分组（小圆饼盾牌）1 把 + 专属分组 9 组 11 把（流血宝石 / 守护宝石各对应两把盾牌），
 * 生产 / 体力 / 反伤 3 颗通用宝石按游戏配置只作用于 9 把副武器，
 * 诸神之盾 / 主宰之盾 / 荆棘玫瑰只镶各自的专属宝石；
 * 超级武器 13 个分组 14 把（(加强)榴弹炮 / (加强)散弹炮各两把共用一张表，加强散弹炮为废稿剔除），
 * 强力 / 疾风宝石对所有超级武器通用，器灵外观 / 子弹样式 / 外观&子弹 / 子弹轨迹等外观占位行照常保留。
 * 由 `tool/weapon_gem_gen.py` 生成，勿手改。
 */
internal object WeaponGemData {

    /** 数据表里缺数据的格子写的占位符。 */
    const val MissingValue: String = "——"

    /** 目录页的三个分组。 */
    val sections: List<WeaponGemSection> = listOf(
        WeaponGemSection(
            title = "主武器",
            weapons = listOf(
                WeaponGem(
                    name = "小笼机枪(轻型机枪)",
                    description = "冒险家基本武器",
                    image = "x14110100",
                ),
                WeaponGem(
                    name = "星星枪(中型机枪)",
                    description = "射速较高的机枪",
                    image = "x14110200",
                ),
                WeaponGem(
                    name = "威武枪(重型机枪)",
                    description = "射速极高的机枪",
                    image = "x14120100",
                ),
                WeaponGem(
                    name = "冰块枪",
                    description = "减速子弹机枪",
                    image = "x14110b00",
                ),
                WeaponGem(
                    name = "双向水枪",
                    description = "向前后发射水弹",
                    image = "x14110300",
                ),
                WeaponGem(
                    name = "钢爪枪",
                    description = "同时3行发射",
                    image = "x14110400",
                ),
                WeaponGem(
                    name = "猫猫枪",
                    description = "猫猫弹吓跑老鼠",
                    image = "x14110500",
                ),
                WeaponGem(
                    name = "泡泡枪",
                    description = "发射强穿透泡泡",
                    image = "x14110600",
                ),
                WeaponGem(
                    name = "冰威武枪",
                    description = "射速极高冰弹枪",
                    image = "x14120200",
                ),
                WeaponGem(
                    name = "冰勺弩枪",
                    description = "溅射强力冰鸡蛋",
                    image = "x14110800",
                ),
                WeaponGem(
                    name = "冰三路枪",
                    description = "三路发射冰弹枪",
                    image = "x14110900",
                ),
                WeaponGem(
                    name = "海神镖枪",
                    description = "超高伤害跟踪弹",
                    image = "x14120300",
                ),
                WeaponGem(
                    name = "海神镖枪-7周年版",
                    description = "发射全屏追踪子弹,伤害比原版高那么一丢丢~",
                    image = "x14120330",
                ),
                WeaponGem(
                    name = "圣诞枪",
                    description = "射速较高的机枪\n(圣诞纪念武器)",
                    image = "x14120400",
                ),
                WeaponGem(
                    name = "MP5",
                    description = "射速极高的机枪",
                    image = "x14120500",
                ),
                WeaponGem(
                    name = "火箭炮",
                    description = "每隔一定时间，自动释放2枚追踪导弹",
                    image = "x14120600",
                ),
                WeaponGem(
                    name = "汪汪枪",
                    description = "发射1枚可以吓跑老鼠的狗狗子弹",
                    image = "x14110700",
                ),
                WeaponGem(
                    name = "宙斯神弩",
                    description = "高伤害全屏追踪攻击，并有一定几率触发定身效果",
                    image = "x14111800",
                ),
                WeaponGem(
                    name = "冰霜连弩",
                    description = "连续发射2发有溅射效果的冰晶子弹",
                    image = "x14111900",
                ),
                WeaponGem(
                    name = "月光流星枪",
                    description = "射出流星子弹，追踪攻击全屏范围内老鼠",
                    image = "x14120700",
                ),
                WeaponGem(
                    name = "音速穿透炮",
                    description = "发射高速穿透型子弹，攻击固定轨迹上的敌人",
                    image = "x14120800",
                ),
                WeaponGem(
                    name = "12周年章鱼炮",
                    description = "发射8方向直线水泡子弹，攻击固定轨迹上的敌人",
                    image = "x14120900",
                ),
                WeaponGem(
                    name = "悠悠枪",
                    description = "向本行前方发射1个悠悠球子弹，秒杀沿途小老鼠",
                    image = "x14130100",
                ),
                WeaponGem(
                    name = "星之神杖",
                    description = "召唤3个星之力攻击全屏范围老鼠，几率眩晕",
                    image = "x14130200",
                ),
            ),
        ),
        WeaponGemSection(
            title = "副武器",
            weapons = listOf(
                WeaponGem(
                    name = "小圆饼盾牌",
                    description = "装备后增加10点体力",
                    image = "x14a10100",
                ),
                WeaponGem(
                    name = "奥利奥盾牌",
                    description = "装备后增加20点体力",
                    image = "x14a10200",
                ),
                WeaponGem(
                    name = "勇士之盾",
                    description = "装备后增加20点体力",
                    image = "x14a10300",
                ),
                WeaponGem(
                    name = "队长之盾",
                    description = "装备后增加25点体力",
                    image = "x14a10400",
                ),
                WeaponGem(
                    name = "会长之盾",
                    description = "装备后增加30点体力",
                    image = "x14a10500",
                ),
                WeaponGem(
                    name = "蛋挞盾牌",
                    description = "装备后增加30点体力",
                    image = "x14a10600",
                ),
                WeaponGem(
                    name = "切糕盾牌",
                    description = "装备后增加25点体力",
                    image = "x14a10700",
                ),
                WeaponGem(
                    name = "诸神之盾",
                    description = "装备后增加35点体力",
                    image = "x14a10800",
                ),
                WeaponGem(
                    name = "主宰之盾",
                    description = "增加40点体力，镶嵌专属宝石时增加额外属性",
                    image = "x14a10900",
                ),
                WeaponGem(
                    name = "国王披萨盾",
                    description = "装备后增加35点体力，并且物品掉率提高8%",
                    image = "x14a20200",
                ),
                WeaponGem(
                    name = "曲奇盾牌",
                    description = "装备后增加33点体力，并且技能熟练度提高6%",
                    image = "x14a20300",
                ),
                WeaponGem(
                    name = "荆棘玫瑰",
                    description = "增加大量体力，强力辅助战斗",
                    image = "x14a20400",
                ),
            ),
        ),
        WeaponGemSection(
            title = "超级武器",
            weapons = listOf(
                WeaponGem(
                    name = "榴弹炮",
                    description = "一定间隔时间自动释放1枚强力炮弹",
                    image = "x14e00130",
                ),
                WeaponGem(
                    name = "加强榴弹炮",
                    description = "一定间隔时间自动释放2枚强力炮弹",
                    image = "x14e00230",
                ),
                WeaponGem(
                    name = "散弹炮",
                    description = "一定间隔时间自动释放3行导弹",
                    image = "x14e00530",
                ),
                WeaponGem(
                    name = "死神镰刀",
                    description = "一定间隔时间自动释放死神镰刀幻影攻击",
                    image = "x14e00730",
                ),
                WeaponGem(
                    name = "冥王战镰",
                    description = "召唤不死亡灵作战，发射固定轨迹穿透子弹",
                    image = "x14e00930",
                ),
                WeaponGem(
                    name = "8周年旋转水枪",
                    description = "连续发出2发水波攻击，陆、地、空兼顾",
                    image = "x14e00a30",
                ),
                WeaponGem(
                    name = "电磁炮",
                    description = "向地图中心射出1发产生收缩电磁场的炮弹",
                    image = "x14e01130",
                ),
                WeaponGem(
                    name = "9周年烈焰星爆",
                    description = "射出巨大威力的爆弹，并产生大范围燃烧",
                    image = "x14e01230",
                ),
                WeaponGem(
                    name = "嗡嗡炮弹枪",
                    description = "发射出追踪类型的溅射蜜蜂炮弹，并几率眩晕",
                    image = "x14e01330",
                ),
                WeaponGem(
                    name = "影子猫拐杖",
                    description = "召唤影子猫来清理老鼠",
                    image = "x14e01430",
                ),
                WeaponGem(
                    name = "10周年许愿精灵",
                    description = "召唤许愿精灵，沿固定轨迹发射穿透魔法",
                    image = "x14e01530",
                ),
                WeaponGem(
                    name = "爆破专家",
                    description = "召唤投掷炸弹的暴力兔子与你共同作战",
                    image = "x14e01630",
                ),
                WeaponGem(
                    name = "阿拉丁神灯",
                    description = "驱动灯神之力沿固定轨迹飞行，攻击鼠军",
                    image = "x14e01730",
                ),
                WeaponGem(
                    name = "16周年蛋糕礼炮",
                    description = "召唤蛋糕天使，发射固定轨迹飞行彩弹",
                    image = "x14e01830",
                ),
            ),
        ),
    )

    /**
     * 已收录详情数据的武器，按图片 id 查。
     *
     * 详情按源码行数拆成多个 detailsPart 函数：object 的属性初始化器都会合进同一个
     * <clinit>，几十把详情全部内联会超出 JVM 单个方法 64KB 的字节码上限。
     */
    val details: List<WeaponDetail> = buildList {
        addAll(detailsPart1())
        addAll(detailsPart2())
        addAll(detailsPart3())
        addAll(detailsPart4())
        addAll(detailsPart5())
        addAll(detailsPart6())
        addAll(detailsPart7())
        addAll(detailsPart8())
    }

    private fun detailsPart1(): List<WeaponDetail> = listOf(
        WeaponDetail(
            image = "x14110100",
            name = "小笼机枪(轻型机枪)",
            type = "主武器",
            description = "冒险家基本武器",
            renewal30Days = "",
            renewalPermanent = "",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14110400",
            name = "钢爪枪",
            type = "主武器",
            description = "同时3行发射",
            renewal30Days = "1200",
            renewalPermanent = "3000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14120400",
            name = "圣诞枪",
            type = "主武器",
            description = "射速较高的机枪\n(圣诞纪念武器)",
            renewal30Days = "800",
            renewalPermanent = "2000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14110900",
            name = "冰三路枪",
            type = "主武器",
            description = "三路发射冰弹枪",
            renewal30Days = "800",
            renewalPermanent = "2000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14120500",
            name = "MP5",
            type = "主武器",
            description = "射速极高的机枪",
            renewal30Days = "1200",
            renewalPermanent = "3000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14110b00",
            name = "冰块枪",
            type = "主武器",
            description = "减速子弹机枪",
            renewal30Days = "200",
            renewalPermanent = "500",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
    )

    private fun detailsPart2(): List<WeaponDetail> = listOf(
        WeaponDetail(
            image = "x14120100",
            name = "威武枪(重型机枪)",
            type = "主武器",
            description = "射速极高的机枪",
            renewal30Days = "1200",
            renewalPermanent = "3000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14110500",
            name = "猫猫枪",
            type = "主武器",
            description = "猫猫弹吓跑老鼠",
            renewal30Days = "800",
            renewalPermanent = "2000",
            gems = listOf(
                WeaponGemSocket(
                    name = "猫眼宝石",
                    description = "镶嵌后，武器会召唤出强力猫猫冲击老鼠",
                    image = "x1480a010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "猫眼宝石",
                    gemImage = "x1480a010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "300", "280", "260", "240", "220", "200", "190",
                        "180", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "猫眼宝石",
                    gemImage = "x1480a010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "猫眼宝石",
                    entries = listOf(
                        "以4路为中心上下均摊,优先上方",
                        "冲撞伤害",
                        "无法撞飞的造成900伤害",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14110700",
            name = "汪汪枪",
            type = "主武器",
            description = "发射1枚可以吓跑老鼠的狗狗子弹",
            renewal30Days = "1000",
            renewalPermanent = "2500",
            gems = listOf(
                WeaponGemSocket(
                    name = "哨声宝石",
                    description = "可以召唤一批训练有素的狗狗，来冲击老鼠",
                    image = "x1480a011",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "哨声宝石",
                    gemImage = "x1480a011",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "300", "280", "260", "240", "220", "200", "190",
                        "180", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "哨声宝石",
                    gemImage = "x1480a011",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "哨声宝石",
                    entries = listOf(
                        "以4路为中心上下均摊,优先上方",
                        "冲撞伤害",
                        "无法撞飞的造成900伤害",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14110200",
            name = "星星枪(中型机枪)",
            type = "主武器",
            description = "射速较高的机枪",
            renewal30Days = "400",
            renewalPermanent = "1000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "星光宝石",
                    description = "镶嵌后，会落下巨大的星星，轧扁的老鼠会变为火苗",
                    image = "x14807010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "星光宝石",
                    gemImage = "x14807010",
                    title = "星星数量",
                    values = listOf(
                        "0", "2", "3", "4", "5", "6", "7", "8",
                        "9", "10", "12", "14", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "星光宝石",
                    entries = listOf(
                        "冷却60s",
                        "单格碾压",
                        "每个星星转化25火",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14110600",
            name = "泡泡枪",
            type = "主武器",
            description = "发射强穿透泡泡",
            renewal30Days = "800",
            renewalPermanent = "2000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "绿宝石",
                    description = "镶嵌后，会出现一片毒气，所有老鼠持续减血",
                    image = "x14809010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "绿宝石",
                    gemImage = "x14809010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5", "6", "7", "9",
                        "11", "13", "15", "17", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "绿宝石",
                    entries = listOf(
                        "冷却90s",
                        "全屏20伤害/s",
                        "视觉仅右3列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
    )

    private fun detailsPart3(): List<WeaponDetail> = listOf(
        WeaponDetail(
            image = "x14110300",
            name = "双向水枪",
            type = "主武器",
            description = "向前后发射水弹",
            renewal30Days = "400",
            renewalPermanent = "1000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "水源宝石",
                    description = "镶嵌后，会在阵地前方出现水墙，一定时间内挡住所有老鼠",
                    image = "x14808010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "水源宝石",
                    gemImage = "x14808010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "180", "——", "——", "——", "——", "——", "——",
                        "——", "——", "——", "——", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "水源宝石",
                    entries = listOf(
                        "(未开放)貌似是在前排“架起”一道5.5s的水遁",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14120200",
            name = "冰威武枪",
            type = "主武器",
            description = "射速极高冰弹枪",
            renewal30Days = "800",
            renewalPermanent = "2000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "面粉宝石",
                    description = "镶嵌后，所有空白的地面上凭空产生面粉袋",
                    image = "x1480b010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "10", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "50", "62", "67", "72", "77", "82",
                        "87",
                    ),
                ),
                WeaponStatRow(
                    gemName = "面粉宝石",
                    gemImage = "x1480b010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "130", "100", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "面粉宝石",
                    gemImage = "x1480b010",
                    title = "作用列数",
                    values = listOf(
                        "0", "1", "1", "1", "1", "2", "2", "2",
                        "3", "3", "4", "4", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "面粉宝石",
                    entries = listOf(
                        "(未开放)在场地右侧[作用列数]列空位放置面粉袋",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14110800",
            name = "冰勺弩枪",
            type = "主武器",
            description = "溅射强力冰鸡蛋",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "回火宝石",
                    description = "镶嵌后，战斗中火苗数自动增加",
                    image = "x1480c010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "50", "60", "70", "80", "90", "100", "110", "130",
                        "160", "200", "250", "310", "335", "360", "385", "410",
                        "435",
                    ),
                ),
                WeaponStatRow(
                    gemName = "回火宝石",
                    gemImage = "x1480c010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "25", "25", "25", "50", "50", "50", "75",
                        "75", "75", "100", "125", "130", "135", "145", "155",
                        "165",
                    ),
                ),
                WeaponStatRow(
                    gemName = "回火宝石",
                    gemImage = "x1480c010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "40", "40", "35", "40", "35", "30", "35",
                        "30", "20", "20", "15", "15", "15", "15", "15",
                        "15",
                    ),
                ),
                WeaponStatRow(
                    gemName = "回火宝石",
                    gemImage = "x1480c010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.625", "0.625", "0.71", "1.25", "1.43", "1.67", "2.14",
                        "2.5", "3.75", "5", "8.33", "8.67", "9", "9.67", "10.33",
                        "11",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "每3s投射一/两枚冰蛋，3*3范围25%溅射",
                        "回火宝石双人衰减至60%，产能宝石无衰减",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14111900",
            name = "冰霜连弩",
            type = "主武器",
            description = "连续发射2发有溅射效果的冰晶子弹",
            renewal30Days = "3000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "产能宝石",
                    description = "镶嵌后可每隔20秒自动生产能量",
                    image = "x1480c011",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "50", "60", "70", "80", "90", "100", "110", "130",
                        "160", "200", "250", "310", "335", "360", "385", "410",
                        "435",
                    ),
                ),
                WeaponStatRow(
                    gemName = "产能宝石",
                    gemImage = "x1480c011",
                    title = "火苗产量",
                    values = listOf(
                        "0", "20", "25", "30", "40", "50", "60", "69",
                        "78", "90", "120", "180", "200", "220", "240", "260",
                        "280",
                    ),
                ),
                WeaponStatRow(
                    gemName = "产能宝石",
                    gemImage = "x1480c011",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "20", "20", "20", "20", "20", "20", "20",
                        "20", "20", "20", "20", "20", "20", "20", "20",
                        "20",
                    ),
                ),
                WeaponStatRow(
                    gemName = "产能宝石",
                    gemImage = "x1480c011",
                    title = "秒产",
                    values = listOf(
                        "0", "1", "1.25", "1.5", "2", "2.5", "3", "3.45",
                        "3.9", "4.5", "6", "9", "10", "11", "12", "13",
                        "14",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "每3s投射一/两枚冰蛋，3*3范围25%溅射",
                        "回火宝石双人衰减至60%，产能宝石无衰减",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14120600",
            name = "火箭炮",
            type = "主武器",
            description = "每隔一定时间，自动释放2枚追踪导弹",
            renewal30Days = "3000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "溅射宝石",
                    description = "镶嵌后，攻击中对老鼠造成溅射伤害",
                    image = "x14819010",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "30", "36", "42", "48", "54", "60", "66", "78",
                        "96", "120", "150", "186", "201", "216", "231", "246",
                        "261",
                    ),
                ),
                WeaponStatRow(
                    gemName = "溅射宝石",
                    gemImage = "x14819010",
                    title = "溅射伤害",
                    values = listOf(
                        "无", "3", "4", "4", "5", "5", "6", "6",
                        "7", "8", "9", "10", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "溅射宝石",
                    entries = listOf(
                        "攻击间隔1.5s",
                        "3*3固定伤害溅射",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
    )

    private fun detailsPart4(): List<WeaponDetail> = listOf(
        WeaponDetail(
            image = "x14120700",
            name = "月光流星枪",
            type = "主武器",
            description = "射出流星子弹，追踪攻击全屏范围内老鼠",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "流星宝石",
                    description = "镶嵌后增加子弹数量",
                    image = "x14841411",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "45", "54", "63", "72", "81", "90", "99", "117",
                        "144", "180", "225", "279", "301", "324", "346", "369",
                        "391",
                    ),
                ),
                WeaponStatRow(
                    gemName = "流星宝石",
                    gemImage = "x14841411",
                    title = "子弹数量",
                    values = listOf(
                        "2", "2", "2", "2", "2", "2", "2", "3",
                        "3", "3", "4", "4", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "流星宝石",
                    gemImage = "x14841411",
                    title = "溅射伤害",
                    values = listOf(
                        "无", "0.2", "0.23", "0.24", "0.25", "0.26", "0.27", "0.28",
                        "0.29", "0.3", "0.32", "0.35", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "攻击间隔2s",
                        "攻击陆地&潜水鼠军",
                        "10%定身3s",
                        "3*3溅射,目标老鼠也会受到溅射",
                        "可集火",
                        "无法定身[(僵尸)非主流鼠|熊孩子鼠]",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14120800",
            name = "音速穿透炮",
            type = "主武器",
            description = "发射高速穿透型子弹，攻击固定轨迹上的敌人",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "音速宝石",
                    description = "镶嵌后，为主武器-音速穿透炮增加子弹数量和速度",
                    image = "x14841611",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "20", "24", "28", "32", "36", "40", "44", "52",
                        "64", "80", "100", "124", "134", "144", "154", "164",
                        "174",
                    ),
                ),
                WeaponStatRow(
                    gemName = "音速宝石",
                    gemImage = "x14841611",
                    title = "子弹数量",
                    values = listOf(
                        "1", "1", "1", "1", "2", "2", "2", "2",
                        "3", "3", "3", "4", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "音速宝石",
                    gemImage = "x14841611",
                    title = "攻击间隔",
                    values = listOf(
                        "3.5", "3.45", "3.4", "3.35", "3.3", "3.25", "3.2", "3.15",
                        "3.1", "3", "2.9", "2.8", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "音速宝石",
                    entries = listOf(
                        "范围3行",
                        "固定从最左侧发射",
                        "不可反弹",
                        "不可过火",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14120900",
            name = "12周年章鱼炮",
            type = "主武器",
            description = "发射8方向直线水泡子弹，攻击固定轨迹上的敌人",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "攻击宝石",
                    description = "镶嵌后，武器基础攻击力提升",
                    image = "x1480d010",
                ),
                WeaponGemSocket(
                    name = "海洋之心",
                    description = "为主武器-12周年章鱼炮增加子弹数量和速度",
                    image = "x14841711",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "攻击宝石",
                    gemImage = "x1480d010",
                    title = "攻击力",
                    values = listOf(
                        "150", "180", "210", "240", "270", "300", "330", "390",
                        "480", "600", "750", "930", "1005", "1080", "1155", "1230",
                        "1305",
                    ),
                ),
                WeaponStatRow(
                    gemName = "海洋之心",
                    gemImage = "x14841711",
                    title = "子弹数量",
                    values = listOf(
                        "1", "1", "1", "1", "1", "1", "1", "2",
                        "2", "2", "2", "3", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "海洋之心",
                    gemImage = "x14841711",
                    title = "攻击间隔",
                    values = listOf(
                        "3.5", "3.45", "3.4", "3.35", "3.3", "3.25", "3.2", "3.15",
                        "3.1", "3", "2.9", "2.8", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "海洋之心",
                    entries = listOf(
                        "0°,±45°.±90°,±135°,180°",
                        "可被反弹",
                        "不可过火",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14130100",
            name = "悠悠枪",
            type = "主武器",
            description = "向本行前方发射1个悠悠球子弹，秒杀沿途小老鼠",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "悠悠宝石",
                    description = "缩短悠悠球子弹攻击间隔，同时增加子弹数量",
                    image = "x14842011",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "悠悠宝石",
                    gemImage = "x14842011",
                    title = "子弹数量",
                    values = listOf(
                        "1", "1", "1", "1", "1", "1", "1", "2",
                        "2", "2", "2", "3", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "悠悠宝石",
                    gemImage = "x14842011",
                    title = "攻击间隔",
                    values = listOf(
                        "35", "34", "33", "32", "31", "30", "28", "26",
                        "24", "22", "20", "15", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "子弹分配顺序:中→上→下(上下为小角度斜向)固定间隔攻击陆,空鼠军",
                        "回旋子弹,向右死亡击飞效果",
                        "900伤害且死亡消失(BOSS仅900伤害)",
                        "秒杀[(主线/番外)平民鼠,球迷鼠,铁锅鼠|大祭司鼠|瓦力鼠|神风滑翔鼠|雪球鼠|气球鼠|仙人球鼠|热气球鼠]",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14120300",
            name = "海神镖枪",
            type = "主武器",
            description = "超高伤害跟踪弹",
            renewal30Days = "8000",
            renewalPermanent = "19000",
            gems = listOf(
                WeaponGemSocket(
                    name = "魔影圣衣",
                    description = "被动变身技能宝石。变身圣衣。",
                    image = "x14810010",
                ),
                WeaponGemSocket(
                    name = "魔影蛮力",
                    description = "永久大幅增加海神镖枪攻击力",
                    image = "x14811010",
                ),
                WeaponGemSocket(
                    name = "魔影超刃",
                    description = "永久增加回旋镖数量",
                    image = "x14812010",
                ),
                WeaponGemSocket(
                    name = "魔影迅疾",
                    description = "永久增加海神标枪攻击力",
                    image = "x14812110",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "魔影圣衣",
                    gemImage = "x14810010",
                    title = "溅射伤害",
                    values = listOf(
                        "0", "0.1", "0.13", "0.16", "0.19", "0.21", "0.24", "0.27",
                        "0.3", "0.33", "0.36", "0.4", "0.41", "0.42", "0.43", "0.44",
                        "0.45",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影圣衣",
                    gemImage = "x14810010",
                    title = "子弹样式",
                    values = listOf(
                        "A", "B", "B", "B", "B", "B", "B", "C",
                        "C", "C", "C", "D", "D", "E", "E", "F",
                        "F",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影蛮力",
                    gemImage = "x14811010",
                    title = "攻击力",
                    values = listOf(
                        "50", "60", "70", "80", "90", "100", "110", "120",
                        "130", "140", "150", "175", "185", "195", "205", "215",
                        "225",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影超刃",
                    gemImage = "x14812010",
                    title = "子弹数量",
                    values = listOf(
                        "2", "2", "2", "2", "3", "3", "3", "4",
                        "4", "5", "5", "6", "6", "6", "6", "6",
                        "7",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影迅疾",
                    gemImage = "x14812110",
                    title = "攻击附加",
                    values = listOf(
                        "0", "18", "19", "20", "21", "22", "23", "24",
                        "26", "28", "30", "33", "38", "43", "48", "53",
                        "60",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影迅疾",
                    gemImage = "x14812110",
                    title = "攻击前摇",
                    values = listOf(
                        "0.5", "0.45", "0.45", "0.45", "0.45", "0.45", "0.45", "0.45",
                        "0.4", "0.4", "0.4", "0.4", "0.35", "0.35", "0.35", "0.35",
                        "0.35",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "全屏追踪攻击最左的陆、空鼠军",
                        "攻击间隔2s",
                        "3*3溅射(不对空)",
                        "无魔影圣衣子弹上限5发",
                        "魔影迅疾的攻击附加不响应魔影蛮力倍率",
                    ),
                ),
            ),
        ),
    )

    private fun detailsPart5(): List<WeaponDetail> = listOf(
        WeaponDetail(
            image = "x14120330",
            name = "海神镖枪-7周年版",
            type = "主武器",
            description = "发射全屏追踪子弹,伤害比原版高那么一丢丢~",
            renewal30Days = "8000",
            renewalPermanent = "19000",
            gems = listOf(
                WeaponGemSocket(
                    name = "魔影圣衣",
                    description = "被动变身技能宝石。变身圣衣。",
                    image = "x14810010",
                ),
                WeaponGemSocket(
                    name = "魔影蛮力",
                    description = "永久大幅增加海神镖枪攻击力",
                    image = "x14811010",
                ),
                WeaponGemSocket(
                    name = "魔影超刃",
                    description = "永久增加回旋镖数量",
                    image = "x14812010",
                ),
                WeaponGemSocket(
                    name = "魔影迅疾",
                    description = "永久增加海神标枪攻击力",
                    image = "x14812110",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "魔影圣衣",
                    gemImage = "x14810010",
                    title = "溅射伤害",
                    values = listOf(
                        "0", "0.1", "0.13", "0.16", "0.19", "0.21", "0.24", "0.27",
                        "0.3", "0.33", "0.36", "0.4", "0.41", "0.42", "0.43", "0.44",
                        "0.45",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影圣衣",
                    gemImage = "x14810010",
                    title = "子弹样式",
                    values = listOf(
                        "A", "B", "B", "B", "B", "B", "B", "C",
                        "C", "C", "C", "D", "D", "E", "E", "F",
                        "F",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影蛮力",
                    gemImage = "x14811010",
                    title = "攻击力",
                    values = listOf(
                        "55", "66", "77", "88", "99", "110", "121", "132",
                        "143", "154", "165", "192", "203", "214", "225", "236",
                        "247",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影超刃",
                    gemImage = "x14812010",
                    title = "子弹数量",
                    values = listOf(
                        "2", "2", "2", "2", "3", "3", "3", "4",
                        "4", "5", "5", "6", "6", "6", "6", "6",
                        "7",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影迅疾",
                    gemImage = "x14812110",
                    title = "攻击附加",
                    values = listOf(
                        "0", "18", "19", "20", "21", "22", "23", "24",
                        "26", "28", "30", "33", "38", "43", "48", "53",
                        "60",
                    ),
                ),
                WeaponStatRow(
                    gemName = "魔影迅疾",
                    gemImage = "x14812110",
                    title = "攻击前摇",
                    values = listOf(
                        "0.5", "0.45", "0.45", "0.45", "0.45", "0.45", "0.45", "0.45",
                        "0.4", "0.4", "0.4", "0.4", "0.35", "0.35", "0.35", "0.35",
                        "0.35",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "全屏追踪攻击最左的陆、空鼠军",
                        "攻击间隔2s",
                        "3*3溅射(不对空)",
                        "无魔影圣衣子弹上限5发",
                        "魔影迅疾的攻击附加不响应魔影蛮力倍率",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14111800",
            name = "宙斯神弩",
            type = "主武器",
            description = "高伤害全屏追踪攻击，并有一定几率触发定身效果",
            renewal30Days = "8000",
            renewalPermanent = "19000",
            gems = listOf(
                WeaponGemSocket(
                    name = "天神之影",
                    description = "镶嵌后化身天神，并使子弹附加3*3范围溅射伤害",
                    image = "x14810011",
                ),
                WeaponGemSocket(
                    name = "天神之力",
                    description = "镶嵌后提升宙斯神弩的攻击力百分比",
                    image = "x14811011",
                ),
                WeaponGemSocket(
                    name = "天神之怒",
                    description = "镶嵌后可增加宙斯神弩的子弹数量",
                    image = "x14812011",
                ),
                WeaponGemSocket(
                    name = "天神之刃",
                    description = "镶嵌后可提高武器的基础攻击力和攻速",
                    image = "x14813011",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "天神之影",
                    gemImage = "x14810011",
                    title = "溅射伤害",
                    values = listOf(
                        "0", "0.15", "0.16", "0.18", "0.2", "0.23", "0.26", "0.29",
                        "0.32", "0.35", "0.4", "0.45", "0.47", "0.49", "0.52", "0.55",
                        "0.6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "天神之影",
                    gemImage = "x14810011",
                    title = "子弹样式",
                    values = listOf(
                        "A", "A", "A", "A", "A", "A", "A", "B",
                        "B", "B", "B", "C", "C", "D", "D", "E",
                        "E",
                    ),
                ),
                WeaponStatRow(
                    gemName = "天神之力",
                    gemImage = "x14811011",
                    title = "攻击力",
                    values = listOf(
                        "65", "78", "91", "104", "117", "130", "143", "156",
                        "169", "182", "195", "227", "240", "253", "266", "279",
                        "292",
                    ),
                ),
                WeaponStatRow(
                    gemName = "天神之怒",
                    gemImage = "x14812011",
                    title = "子弹数量",
                    values = listOf(
                        "2", "2", "2", "2", "3", "3", "3", "4",
                        "4", "4", "5", "5", "5", "6", "6", "6",
                        "7",
                    ),
                ),
                WeaponStatRow(
                    gemName = "天神之刃",
                    gemImage = "x14813011",
                    title = "攻击附加",
                    values = listOf(
                        "0", "5", "5", "5", "5", "8", "8", "8",
                        "11", "11", "11", "14", "14", "17", "17", "20",
                        "30",
                    ),
                ),
                WeaponStatRow(
                    gemName = "天神之刃",
                    gemImage = "x14813011",
                    title = "攻击间隔",
                    values = listOf(
                        "2", "1.9", "1.9", "1.9", "1.8", "1.8", "1.8", "1.7",
                        "1.7", "1.7", "1.6", "1.6", "1.6", "1.5", "1.5", "1.5",
                        "1.5",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "全屏追踪攻击最左的陆、空鼠军",
                        "3*3溅射(不对空)",
                        "30%定身3s",
                        "攻击前摇0.5s",
                        "天神之刃的攻击附加不响应天神之力倍率",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14130200",
            name = "星之神杖",
            type = "主武器",
            description = "召唤3个星之力攻击全屏范围老鼠，几率眩晕",
            renewal30Days = "12000",
            renewalPermanent = "30000",
            gems = listOf(
                WeaponGemSocket(
                    name = "星之焕",
                    description = "镶嵌后变身，并且提高3*3范围溅射伤害",
                    image = "x14842211",
                ),
                WeaponGemSocket(
                    name = "星之耀",
                    description = "镶嵌后变身，并提高溅射范围和伤害",
                    image = "x14843611",
                ),
                WeaponGemSocket(
                    name = "星之吻",
                    description = "镶嵌后按百分比提升星之神杖攻击力",
                    image = "x14842311",
                ),
                WeaponGemSocket(
                    name = "星之雨",
                    description = "镶嵌后增加星之神杖子弹数量",
                    image = "x14842411",
                ),
                WeaponGemSocket(
                    name = "星之闪",
                    description = "镶嵌后改变子弹效果，并提升攻速",
                    image = "x14842511",
                ),
                WeaponGemSocket(
                    name = "激光宝石",
                    description = "镶嵌后，武器会发出强力激光清除整行鼠兵",
                    image = "x14801010",
                ),
                WeaponGemSocket(
                    name = "轰炸宝石",
                    description = "镶嵌后，武器会发射出炮弹随机轰炸(5个炮弹3X3)",
                    image = "x14803010",
                ),
                WeaponGemSocket(
                    name = "冰冻宝石",
                    description = "镶嵌后，武器会发出冰柱冷冻整行的老鼠",
                    image = "x14802010",
                ),
                WeaponGemSocket(
                    name = "神圣宝石",
                    description = "镶嵌后，一定时间内鼠兵对卡片的攻击无效",
                    image = "x14805010",
                ),
                WeaponGemSocket(
                    name = "对战轰炸宝石",
                    description = "镶嵌后，武器会发射炮弹随机轰炸对方的多个格子(1个炮弹1格)",
                    image = "x14804010",
                ),
                WeaponGemSocket(
                    name = "对战雾宝石",
                    description = "镶嵌后，会让对方阵地前方出现雾",
                    image = "x14806010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "星之焕",
                    gemImage = "x14842211",
                    title = "溅射伤害",
                    values = listOf(
                        "0.1", "0.15", "0.16", "0.17", "0.18", "0.2", "0.22", "0.25",
                        "0.3", "0.35", "0.4", "0.45", "0.5", "0.6", "0.7", "0.8",
                        "1",
                    ),
                ),
                WeaponStatRow(
                    gemName = "星之耀",
                    gemImage = "x14843611",
                    title = "溅射伤害",
                    values = listOf(
                        "0.1", "0.21", "0.22", "0.23", "0.24", "0.25", "0.3", "0.35",
                        "0.4", "0.45", "0.55", "0.7", "0.85", "1", "1.15", "1.3",
                        "1.5",
                    ),
                ),
                WeaponStatRow(
                    gemName = "星之吻",
                    gemImage = "x14842311",
                    title = "攻击力",
                    values = listOf(
                        "125", "150", "175", "200", "225", "250", "275", "300",
                        "325", "350", "375", "400", "437", "475", "512", "562",
                        "625",
                    ),
                ),
                WeaponStatRow(
                    gemName = "星之雨",
                    gemImage = "x14842411",
                    title = "子弹数量",
                    values = listOf(
                        "3", "4", "4", "4", "5", "5", "5", "6",
                        "6", "6", "7", "7", "7", "8", "8", "8",
                        "9",
                    ),
                ),
                WeaponStatRow(
                    gemName = "星之闪",
                    gemImage = "x14842511",
                    title = "攻击间隔",
                    values = listOf(
                        "3", "2.9", "2.85", "2.8", "2.75", "2.7", "2.65", "2.6",
                        "2.55", "2.5", "2.45", "2.4", "2.3", "2.2", "2.1", "2",
                        "1.8",
                    ),
                ),
                WeaponStatRow(
                    gemName = "星之闪",
                    gemImage = "x14842511",
                    title = "子弹样式",
                    values = listOf(
                        "A", "B", "B", "B", "B", "B", "B", "C",
                        "C", "C", "C", "C", "D", "D", "D", "D",
                        "E",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "205", "200", "195", "190", "185", "180",
                        "175", "170", "160", "150", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "激光宝石",
                    gemImage = "x14801010",
                    title = "作用行数",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "5", "6", "7", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "轰炸宝石",
                    gemImage = "x14803010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "320", "300", "280", "260", "240", "220", "200",
                        "180", "160", "140", "120", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "冰冻宝石",
                    gemImage = "x14802010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "210", "200", "190", "180", "170", "160", "150",
                        "140", "130", "120", "110", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣宝石",
                    gemImage = "x14805010",
                    title = "持续时间",
                    values = listOf(
                        "0", "2", "3", "4", "5.5", "7", "8.5", "10.5",
                        "12.5", "14.5", "17", "19.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "115", "110", "105", "100", "95", "90", "85",
                        "80", "75", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战轰炸宝石",
                    gemImage = "x14804010",
                    title = "子弹数量",
                    values = listOf(
                        "0", "1", "1", "1", "2", "2", "3", "3",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "冷却时间",
                    values = listOf(
                        "∞", "120", "115", "110", "105", "100", "95", "90",
                        "85", "80", "70", "60", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "对战雾宝石",
                    gemImage = "x14806010",
                    title = "持续时间",
                    values = listOf(
                        "0", "3", "5", "5", "10", "10", "10", "15",
                        "15", "15", "20", "20", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "激光宝石",
                    entries = listOf(
                        "以人物所在行为中心上下均摊,行数为偶数时优先分配上方,超出上下边界的分配会触发边路补偿",
                        "单个1行900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "轰炸宝石",
                    entries = listOf(
                        "固定落在(8,2)(6,3)(8,4)(6,5)(8,6)五个点位",
                        "单个4*3范围900灰烬爆炸",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "冰冻宝石",
                    entries = listOf(
                        "全屏冰冻8s，后减速20s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "神圣宝石",
                    entries = listOf(
                        "冷却120s",
                        "每0.2s为全屏体力<50的卡直接补到50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战轰炸宝石",
                    entries = listOf(
                        "每个炮弹伤害50",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "对战雾宝石",
                    entries = listOf(
                        "邪恶竹笋说是4列",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "全屏攻击陆、空鼠军",
                        "3*3溅射,星之焕/星之耀15星时5*5",
                        "5%眩晕1.5s",
                        "可集火",
                        "装备星之闪时击杀灰烬",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a10100",
            name = "小圆饼盾牌",
            type = "副武器",
            description = "装备后增加10点体力",
            renewal30Days = "200",
            renewalPermanent = "500",
            gems = listOf(
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a10300",
            name = "勇士之盾",
            type = "副武器",
            description = "装备后增加20点体力",
            renewal30Days = "400",
            renewalPermanent = "1000",
            gems = listOf(
                WeaponGemSocket(
                    name = "流血宝石",
                    description = "镶嵌后，3*3范围内的老鼠都会受到流血伤害",
                    image = "x14814010",
                ),
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "流血宝石",
                    gemImage = "x14814010",
                    title = "流血伤害",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "流血宝石",
                    entries = listOf(
                        "范围3×3",
                        "作用间隔2s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a10400",
            name = "队长之盾",
            type = "副武器",
            description = "装备后增加25点体力",
            renewal30Days = "800",
            renewalPermanent = "2000",
            gems = listOf(
                WeaponGemSocket(
                    name = "流血宝石",
                    description = "镶嵌后，3*3范围内的老鼠都会受到流血伤害",
                    image = "x14814010",
                ),
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "流血宝石",
                    gemImage = "x14814010",
                    title = "流血伤害",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "流血宝石",
                    entries = listOf(
                        "范围3×3",
                        "作用间隔2s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
            ),
        ),
    )

    private fun detailsPart6(): List<WeaponDetail> = listOf(
        WeaponDetail(
            image = "x14a10600",
            name = "蛋挞盾牌",
            type = "副武器",
            description = "装备后增加30点体力",
            renewal30Days = "1600",
            renewalPermanent = "4000",
            gems = listOf(
                WeaponGemSocket(
                    name = "守护宝石",
                    description = "镶嵌后，3*3范围内的人物和卡牌低于一定体力后会恢复血量",
                    image = "x14816010",
                ),
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "守护宝石",
                    gemImage = "x14816010",
                    title = "体力下限",
                    values = listOf(
                        "0", "55", "60", "65", "70", "80", "90", "100",
                        "120", "140", "170", "200", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "守护宝石",
                    entries = listOf(
                        "每1s为3*3低于体力下限的卡+10体力",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a10500",
            name = "会长之盾",
            type = "副武器",
            description = "装备后增加30点体力",
            renewal30Days = "1600",
            renewalPermanent = "4000",
            gems = listOf(
                WeaponGemSocket(
                    name = "守护宝石",
                    description = "镶嵌后，3*3范围内的人物和卡牌低于一定体力后会恢复血量",
                    image = "x14816010",
                ),
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "守护宝石",
                    gemImage = "x14816010",
                    title = "体力下限",
                    values = listOf(
                        "0", "55", "60", "65", "70", "80", "90", "100",
                        "120", "140", "170", "200", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "守护宝石",
                    entries = listOf(
                        "每1s为3*3低于体力下限的卡+10体力",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a10700",
            name = "切糕盾牌",
            type = "副武器",
            description = "装备后增加25点体力",
            renewal30Days = "800",
            renewalPermanent = "2000",
            gems = listOf(
                WeaponGemSocket(
                    name = "蓄力宝石",
                    description = "镶嵌后，3*3范围内的防御卡增加相应的攻击力",
                    image = "x14817010",
                ),
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "蓄力宝石",
                    gemImage = "x14817010",
                    title = "增幅比例",
                    values = listOf(
                        "0", "0.05", "0.06", "0.07", "0.09", "0.11", "0.13", "0.16",
                        "0.19", "0.22", "0.26", "0.3", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "蓄力宝石",
                    entries = listOf(
                        "增加3*3范围内的卡片攻击力",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a10200",
            name = "奥利奥盾牌",
            type = "副武器",
            description = "装备后增加20点体力",
            renewal30Days = "400",
            renewalPermanent = "1000",
            gems = listOf(
                WeaponGemSocket(
                    name = "迟缓宝石",
                    description = "镶嵌后，3*3范围内的老鼠一定几率会被冻住并减速",
                    image = "x14815010",
                ),
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "迟缓宝石",
                    gemImage = "x14815010",
                    title = "作用间隔",
                    values = listOf(
                        "∞", "20", "19", "18", "17", "16", "15", "14",
                        "12", "10", "9", "5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "迟缓宝石",
                    entries = listOf(
                        "3*3范围减速4s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a20200",
            name = "国王披萨盾",
            type = "副武器",
            description = "装备后增加35点体力，并且物品掉率提高8%",
            renewal30Days = "6000",
            renewalPermanent = "15000",
            gems = listOf(
                WeaponGemSocket(
                    name = "泡椒宝石",
                    description = "对范围内老鼠受到流血伤害，同时提高卡片攻击力",
                    image = "x14841811",
                ),
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "泡椒宝石",
                    gemImage = "x14841811",
                    title = "攻击增幅",
                    values = listOf(
                        "0", "0.05", "0.06", "0.07", "0.08", "0.09", "0.1", "0.11",
                        "0.12", "0.13", "0.14", "0.15", "0.2", "0.25", "0.3", "0.35",
                        "0.4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "泡椒宝石",
                    gemImage = "x14841811",
                    title = "流血伤害",
                    values = listOf(
                        "0", "10", "12", "14", "16", "20", "24", "28",
                        "34", "40", "46", "52", "58", "68", "78", "88",
                        "100",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "范围3*3，15星时5*5",
                        "增加范围内防御卡攻击力，无衰减",
                        "每2.5s对范围内鼠军造成一次流血伤害",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a20300",
            name = "曲奇盾牌",
            type = "副武器",
            description = "装备后增加33点体力，并且技能熟练度提高6%",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "莓果宝石",
                    description = "每隔一段时间，在最右侧一列布置伤害陷阱",
                    image = "x14841911",
                ),
                WeaponGemSocket(
                    name = "生产宝石",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14826010",
                ),
                WeaponGemSocket(
                    name = "体力宝石",
                    description = "镶嵌后，增加人物体力",
                    image = "x14825010",
                ),
                WeaponGemSocket(
                    name = "反伤宝石",
                    description = "镶嵌后，攻击人物盾牌的老鼠都会受到对应老鼠体力的反弹伤害",
                    image = "x14813010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "莓果宝石",
                    gemImage = "x14841911",
                    title = "单次流血伤害",
                    values = listOf(
                        "0", "5", "6", "7", "8", "9", "10", "12",
                        "15", "20", "25", "30", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "莓果宝石",
                    gemImage = "x14841911",
                    title = "攻击次数",
                    values = listOf(
                        "0", "2", "2", "2", "2", "2", "3", "3",
                        "3", "4", "4", "5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "莓果宝石",
                    gemImage = "x14841911",
                    title = "特效持续时间",
                    values = listOf(
                        "0", "3", "3", "3", "3", "3", "5", "5",
                        "5", "7", "7", "10", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "25", "25", "25", "25", "25", "25", "25",
                        "25", "25", "25", "25", "25", "25", "25", "25",
                        "25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生产宝石",
                    gemImage = "x14826010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.2", "0.4", "0.6", "0.8", "1", "1.2", "1.6",
                        "2", "2.4", "3.2", "4", "4.4", "4.8", "5.2", "5.6",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "体力宝石",
                    gemImage = "x14825010",
                    title = "体力附加",
                    values = listOf(
                        "0", "10", "20", "30", "40", "50", "60", "80",
                        "100", "120", "150", "180", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "反伤宝石",
                    gemImage = "x14813010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "莓果宝石",
                    entries = listOf(
                        "每20s对第9列鼠军造成[攻击次数]次[流血伤害]伤害的流血效果，间隔2s",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "体力宝石",
                    entries = listOf(
                        "关卡外体力附加为1/10",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "反伤宝石",
                    entries = listOf(
                        "每2.5s对4*3范围(左2右1)内鼠军造成[老鼠当前体力×反伤比例]伤害，上限2100",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a10800",
            name = "诸神之盾",
            type = "副武器",
            description = "装备后增加35点体力",
            renewal30Days = "10000",
            renewalPermanent = "25000",
            gems = listOf(
                WeaponGemSocket(
                    name = "光能之源",
                    description = "镶嵌后，间隔一定时间产出能量",
                    image = "x14836010",
                ),
                WeaponGemSocket(
                    name = "撕裂之源",
                    description = "镶嵌后，3*3范围内老鼠都会受到流血伤害及对应老鼠体力的反弹伤害",
                    image = "x14837010",
                ),
                WeaponGemSocket(
                    name = "永恒之源",
                    description = "镶嵌后，5*5范围内的防御卡极大增加相应的攻击力",
                    image = "x14838010",
                ),
                WeaponGemSocket(
                    name = "生命之源",
                    description = "镶嵌后，在战斗中给角色和5*5范围内的卡片增加体力",
                    image = "x14838110",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "光能之源",
                    gemImage = "x14836010",
                    title = "火苗产量",
                    values = listOf(
                        "0", "6", "12", "18", "24", "30", "36", "48",
                        "60", "72", "96", "120", "130", "140", "150", "160",
                        "180",
                    ),
                ),
                WeaponStatRow(
                    gemName = "光能之源",
                    gemImage = "x14836010",
                    title = "生产间隔",
                    values = listOf(
                        "∞", "15", "15", "15", "14", "14", "14", "13",
                        "13", "12", "11", "10", "10", "10", "10", "10",
                        "10",
                    ),
                ),
                WeaponStatRow(
                    gemName = "光能之源",
                    gemImage = "x14836010",
                    title = "秒产",
                    values = listOf(
                        "0", "0.4", "0.8", "1.2", "1.71", "2.14", "2.57", "3.69",
                        "4.62", "6", "8.73", "12", "13", "14", "15", "16",
                        "18",
                    ),
                ),
                WeaponStatRow(
                    gemName = "撕裂之源",
                    gemImage = "x14837010",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "0.19", "0.2", "0.23", "0.24",
                        "0.26",
                    ),
                ),
                WeaponStatRow(
                    gemName = "撕裂之源",
                    gemImage = "x14837010",
                    title = "流血伤害",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "110", "120", "130", "140",
                        "150",
                    ),
                ),
                WeaponStatRow(
                    gemName = "永恒之源",
                    gemImage = "x14838010",
                    title = "攻击增幅\n内圈",
                    values = listOf(
                        "0", "0.05", "0.06", "0.07", "0.09", "0.11", "0.13", "0.16",
                        "0.19", "0.22", "0.26", "0.3", "0.32", "0.34", "0.36", "0.38",
                        "0.4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "永恒之源",
                    gemImage = "x14838010",
                    title = "攻击增幅\n外圈",
                    values = listOf(
                        "0", "0.025", "0.03", "0.035", "0.045", "0.055", "0.065", "0.08",
                        "0.095", "0.11", "0.13", "0.15", "0.16", "0.17", "0.18", "0.19",
                        "0.2",
                    ),
                ),
                WeaponStatRow(
                    gemName = "生命之源",
                    gemImage = "x14838110",
                    title = "体力增幅",
                    values = listOf(
                        "0", "0.15", "0.2", "0.25", "0.3", "0.35", "0.4", "0.45",
                        "0.5", "0.55", "0.6", "0.65", "0.7", "0.75", "0.8", "0.85",
                        "0.95",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "撕裂之源每2s对3*3范围鼠军造成[老鼠当前体力×反伤比例+流血伤害]伤害,上限2200,四舍五入",
                        "永恒之源增加5*5范围防御卡攻击力(5*5外圈衰减50%)生命之源增加5*5范围生产卡、攻击卡、人物的体力，每个只作用1次",
                        "特别说明：增伤类宝石在双人叠加情况下，优先计算房主的倍率加成，后计算房客的倍率加成，倍乘关系（感谢 空间2f 爱在春风中 提供的帮助）",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14a10900",
            name = "主宰之盾",
            type = "副武器",
            description = "增加40点体力，镶嵌专属宝石时增加额外属性",
            renewal30Days = "10000",
            renewalPermanent = "25000",
            gems = listOf(
                WeaponGemSocket(
                    name = "神佑之眼",
                    description = "镶嵌后可每隔一段时间便自动生产能量",
                    image = "x14836011",
                ),
                WeaponGemSocket(
                    name = "神忌之眼",
                    description = "镶嵌后可对3*3范围内的老鼠产生流血伤害，以及对应体力的反弹效果",
                    image = "x14837011",
                ),
                WeaponGemSocket(
                    name = "神护之眼",
                    description = "镶嵌后可大幅提升5*5范围内卡片的攻击力",
                    image = "x14838011",
                ),
                WeaponGemSocket(
                    name = "神圣之眼",
                    description = "镶嵌后可使范围内老鼠减速并降低生命值",
                    image = "x14839011",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "神佑之眼",
                    gemImage = "x14836011",
                    title = "火苗产量",
                    values = listOf(
                        "0", "20", "30", "40", "50", "60", "75", "90",
                        "105", "120", "135", "150", "170", "190", "210", "230",
                        "260",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神佑之眼",
                    gemImage = "x14836011",
                    title = "产火间隔",
                    values = listOf(
                        "∞", "15", "15", "15", "14", "14", "14", "13",
                        "13", "12", "11", "10", "10", "10", "10", "10",
                        "10",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神佑之眼",
                    gemImage = "x14836011",
                    title = "秒产",
                    values = listOf(
                        "0", "1.33", "2", "2.67", "3.57", "4.29", "5.36", "6.92",
                        "8.08", "10", "12.27", "15", "17", "19", "21", "23",
                        "26",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神忌之眼",
                    gemImage = "x14837011",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.02", "0.025", "0.03", "0.04", "0.05", "0.06", "0.08",
                        "0.1", "0.12", "0.15", "0.18", "0.19", "0.2", "0.23", "0.24",
                        "0.26",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神忌之眼",
                    gemImage = "x14837011",
                    title = "流血伤害",
                    values = listOf(
                        "0", "12", "14", "16", "18", "20", "22", "26",
                        "32", "40", "55", "70", "85", "100", "120", "140",
                        "160",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神护之眼",
                    gemImage = "x14838011",
                    title = "攻击增幅\n内圈",
                    values = listOf(
                        "0", "0.07", "0.08", "0.09", "0.11", "0.14", "0.17", "0.2",
                        "0.23", "0.26", "0.29", "0.32", "0.35", "0.38", "0.42", "0.46",
                        "0.5",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神护之眼",
                    gemImage = "x14838011",
                    title = "攻击增幅\n外圈",
                    values = listOf(
                        "0", "0.035", "0.04", "0.045", "0.055", "0.07", "0.085", "0.1",
                        "0.115", "0.13", "0.145", "0.16", "0.175", "0.19", "0.21", "0.23",
                        "0.25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣之眼",
                    gemImage = "x14839011",
                    title = "体力削减",
                    values = listOf(
                        "0", "150", "200", "250", "300", "350", "400", "450",
                        "500", "550", "600", "650", "700", "750", "800", "850",
                        "1000",
                    ),
                ),
                WeaponStatRow(
                    gemName = "神圣之眼",
                    gemImage = "x14839011",
                    title = "减速时间",
                    values = listOf(
                        "0", "3", "3", "3", "3.5", "3.5", "3.5", "4",
                        "4", "4", "4.5", "4.5", "4.5", "5", "5", "5",
                        "6",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "神忌之眼每2.5s对5*5范围鼠军造成[老鼠当前体力×反伤比例+流血伤害]伤害,上限3000,四舍五入",
                        "神护之眼增加5*5范围防御卡攻击力(5*5外圈衰减50%)神佑之眼特效未启用",
                        "神圣之眼每2.5s对5*5范围鼠军造成[体力削减]伤害并减速[减速时间]秒，每只鼠军仅作用1次",
                    ),
                ),
            ),
        ),
    )

    private fun detailsPart7(): List<WeaponDetail> = listOf(
        WeaponDetail(
            image = "x14a20400",
            name = "荆棘玫瑰",
            type = "副武器",
            description = "增加大量体力，强力辅助战斗",
            renewal30Days = "12000",
            renewalPermanent = "30000",
            gems = listOf(
                WeaponGemSocket(
                    name = "光合作用",
                    description = "镶嵌后每隔一段时间产出能量",
                    image = "x14843011",
                ),
                WeaponGemSocket(
                    name = "荆棘之刺",
                    description = "镶嵌后可向固定方向发射荆棘刺",
                    image = "x14843111",
                ),
                WeaponGemSocket(
                    name = "玫瑰之护",
                    description = "镶嵌后提升周围卡片攻击力，5*5范围内递减",
                    image = "x14843211",
                ),
                WeaponGemSocket(
                    name = "玫瑰之心",
                    description = "镶嵌后大幅提升5*7范围卡片攻击力",
                    image = "x14843511",
                ),
                WeaponGemSocket(
                    name = "狡诈伪装",
                    description = "镶嵌后可以让范围内的老鼠降低生命值并产生流血伤害，附加火爆",
                    image = "x14843311",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "光合作用",
                    gemImage = "x14843011",
                    title = "火苗产量",
                    values = listOf(
                        "0", "30", "45", "60", "75", "90", "105", "120",
                        "135", "150", "170", "190", "220", "260", "310", "360",
                        "410",
                    ),
                ),
                WeaponStatRow(
                    gemName = "光合作用",
                    gemImage = "x14843011",
                    title = "产火间隔",
                    values = listOf(
                        "∞", "15", "15", "15", "14", "14", "14", "13",
                        "13", "13", "12", "12", "11", "11", "10", "9",
                        "8",
                    ),
                ),
                WeaponStatRow(
                    gemName = "光合作用",
                    gemImage = "x14843011",
                    title = "秒产",
                    values = listOf(
                        "0", "2", "3", "4", "5.36", "6.43", "7.5", "9.23",
                        "10.38", "11.54", "14.17", "15.83", "20", "23.64", "31", "40",
                        "51.25",
                    ),
                ),
                WeaponStatRow(
                    gemName = "荆棘之刺",
                    gemImage = "x14843111",
                    title = "攻击力",
                    values = listOf(
                        "0", "80", "90", "100", "110", "120", "130", "150",
                        "170", "190", "210", "230", "260", "290", "320", "350",
                        "385",
                    ),
                ),
                WeaponStatRow(
                    gemName = "荆棘之刺",
                    gemImage = "x14843111",
                    title = "子弹数量\n单方向",
                    values = listOf(
                        "0", "1", "1", "1", "1", "1", "1", "1",
                        "2", "2", "2", "2", "2", "3", "3", "3",
                        "3",
                    ),
                ),
                WeaponStatRow(
                    gemName = "荆棘之刺",
                    gemImage = "x14843111",
                    title = "攻击间隔",
                    values = listOf(
                        "∞", "20", "19.5", "19", "18.5", "18", "17.5", "17",
                        "16.5", "16", "15.5", "15", "14", "13", "12", "11",
                        "9",
                    ),
                ),
                WeaponStatRow(
                    gemName = "荆棘之刺",
                    gemImage = "x14843111",
                    title = "子弹模型",
                    values = listOf(
                        "无", "A", "A", "A", "A", "A", "A", "A",
                        "A", "A", "B", "B", "B", "B", "C", "C",
                        "D",
                    ),
                ),
                WeaponStatRow(
                    gemName = "玫瑰之护",
                    gemImage = "x14843211",
                    title = "攻击增幅\n内圈",
                    values = listOf(
                        "0", "0.24", "0.26", "0.28", "0.3", "0.32", "0.35", "0.38",
                        "0.41", "0.44", "0.47", "0.5", "0.55", "0.6", "0.65", "0.7",
                        "0.75",
                    ),
                ),
                WeaponStatRow(
                    gemName = "玫瑰之护",
                    gemImage = "x14843211",
                    title = "攻击增幅\n外圈",
                    values = listOf(
                        "0", "0.12", "0.13", "0.14", "0.15", "0.16", "0.175", "0.19",
                        "0.205", "0.22", "0.235", "0.25", "0.4125", "0.45", "0.4875", "0.525",
                        "0.5625",
                    ),
                ),
                WeaponStatRow(
                    gemName = "玫瑰之护",
                    gemImage = "x14843211",
                    title = "阵法外观",
                    values = listOf(
                        "无", "A", "A", "A", "A", "A", "A", "A",
                        "B", "B", "B", "B", "B", "B", "B", "B",
                        "C",
                    ),
                ),
                WeaponStatRow(
                    gemName = "玫瑰之心",
                    gemImage = "x14843511",
                    title = "攻击增幅",
                    values = listOf(
                        "0", "0.31", "0.33", "0.35", "0.37", "0.39", "0.43", "0.47",
                        "0.51", "0.55", "0.59", "0.63", "0.67", "0.71", "0.75", "0.8",
                        "0.85",
                    ),
                ),
                WeaponStatRow(
                    gemName = "玫瑰之心",
                    gemImage = "x14843511",
                    title = "阵法外观",
                    values = listOf(
                        "无", "A", "A", "A", "A", "A", "A", "A",
                        "B", "B", "B", "B", "B", "B", "B", "B",
                        "C",
                    ),
                ),
                WeaponStatRow(
                    gemName = "狡诈伪装",
                    gemImage = "x14843311",
                    title = "体力削减",
                    values = listOf(
                        "0", "3500", "3500", "3500", "3500", "3500", "3500", "3500",
                        "3500", "3500", "3500", "3500", "4000", "4000", "4000", "4000",
                        "4500",
                    ),
                ),
                WeaponStatRow(
                    gemName = "狡诈伪装",
                    gemImage = "x14843311",
                    title = "反伤比例",
                    values = listOf(
                        "0", "0.25", "0.26", "0.27", "0.28", "0.29", "0.3", "0.31",
                        "0.32", "0.33", "0.34", "0.35", "0.36", "0.37", "0.38", "0.39",
                        "0.4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "狡诈伪装",
                    gemImage = "x14843311",
                    title = "流血伤害",
                    values = listOf(
                        "0", "20", "25", "30", "35", "40", "50", "60",
                        "70", "80", "90", "100", "120", "140", "160", "180",
                        "220",
                    ),
                ),
                WeaponStatRow(
                    gemName = "狡诈伪装",
                    gemImage = "x14843311",
                    title = "反伤流血上限",
                    values = listOf(
                        "0", "3500", "3500", "3500", "3500", "3500", "3500", "3500",
                        "3500", "3500", "3500", "3500", "4000", "4000", "4000", "4000",
                        "9000",
                    ),
                ),
                WeaponStatRow(
                    gemName = "狡诈伪装",
                    gemImage = "x14843311",
                    title = "阵法外观",
                    values = listOf(
                        "无", "A", "A", "A", "A", "A", "A", "A",
                        "A", "A", "B", "B", "B", "B", "B", "C",
                        "C",
                    ),
                ),
                WeaponStatRow(
                    gemName = "狡诈伪装",
                    gemImage = "x14843311",
                    title = "击杀产量",
                    values = listOf(
                        "0", "9", "10", "11", "12", "13", "14", "15",
                        "16", "17", "18", "20", "22", "25", "30", "35",
                        "40",
                    ),
                ),
                WeaponStatRow(
                    gemName = "狡诈伪装",
                    gemImage = "x14843311",
                    title = "转化概率",
                    values = listOf(
                        "0", "0.1", "0.1", "0.1", "0.11", "0.11", "0.11", "0.12",
                        "0.13", "0.14", "0.16", "0.18", "0.2", "0.25", "0.3", "0.35",
                        "0.4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "狡诈伪装",
                    gemImage = "x14843311",
                    title = "转化单值",
                    values = listOf(
                        "0", "100", "115", "130", "145", "150", "165", "180",
                        "195", "210", "225", "240", "270", "300", "350", "400",
                        "450",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "装备荆棘玫瑰时放置人物立即返还100火苗，定身3*3范围内鼠军2s，每只鼠军仅作用1次",
                        "荆棘之刺子弹穿透，不反弹，不过火，可穿岩浆；攻击路径上全部鼠军",
                        "对非精英鼠造成900灰烬爆炸；对精英鼠造成[攻击力]伤害",
                        "方向:A:28.5°，169°，321.5°",
                        "B:-151.1°,-48.5°,-7°,38°,157.8°",
                        "C:-55°,-19°,17.3°,52.7°,159.7°,206.8°",
                        "D:0°,±45°,±90°,±135°,180°",
                        "玫瑰之护增加5*5范围防御卡攻击力(5*5外圈衰减)",
                        "玫瑰之心增加5*7范围防御卡攻击力(无衰减)",
                        "狡诈伪装每2.5s对范围(A:3*3;B:5*5;C:5*7)鼠军造成[体力削减+(老鼠当前体力×反伤比例+流血伤害)]伤害(\"反伤流血\"上限如上,“体力削减”每只鼠军仅作用1次);击杀灰烬;每个击杀目标产生[击杀产量]火苗;有[转化概率]将3*3范围生产类卡转化为2朵[转化单值]火苗",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e00130",
            name = "榴弹炮",
            type = "超级武器",
            description = "一定间隔时间自动释放1枚强力炮弹",
            renewal30Days = "800",
            renewalPermanent = "1900",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "转化宝石",
                    description = "镶嵌后，攻击时有概率使老鼠转化为能量",
                    image = "x14820010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "200", "220", "240", "260", "280", "320", "360", "400",
                        "440", "480", "540", "600", "640", "680", "720", "760",
                        "800",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "20", "19.8", "19.4", "19", "18.6", "17.8", "17", "16.2",
                        "15", "13.8", "12.6", "11", "10", "9", "8", "7",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "转化宝石",
                    gemImage = "x14820010",
                    title = "火苗单值",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "105", "110", "115", "125",
                        "140",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔发射(榴弹炮1发，加强榴弹炮2发)子弹固定落在人物所在行第8列",
                        "攻击3*3全部鼠军",
                        "每发落地生产[火苗单值]火苗",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e00230",
            name = "加强榴弹炮",
            type = "超级武器",
            description = "一定间隔时间自动释放2枚强力炮弹",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "转化宝石",
                    description = "镶嵌后，攻击时有概率使老鼠转化为能量",
                    image = "x14820010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "200", "220", "240", "260", "280", "320", "360", "400",
                        "440", "480", "540", "600", "640", "680", "720", "760",
                        "800",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "20", "19.8", "19.4", "19", "18.6", "17.8", "17", "16.2",
                        "15", "13.8", "12.6", "11", "10", "9", "8", "7",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "转化宝石",
                    gemImage = "x14820010",
                    title = "火苗单值",
                    values = listOf(
                        "0", "5", "10", "15", "20", "25", "30", "40",
                        "50", "60", "80", "100", "105", "110", "115", "125",
                        "140",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔发射(榴弹炮1发，加强榴弹炮2发)子弹固定落在人物所在行第8列",
                        "攻击3*3全部鼠军",
                        "每发落地生产[火苗单值]火苗",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e00530",
            name = "散弹炮",
            type = "超级武器",
            description = "一定间隔时间自动释放3行导弹",
            renewal30Days = "1000",
            renewalPermanent = "3000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "定身宝石",
                    description = "镶嵌后，攻击时有概率定住老鼠",
                    image = "x14818010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "200", "220", "240", "260", "280", "320", "360", "400",
                        "440", "480", "540", "600", "640", "680", "720", "760",
                        "800",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "4", "3.95", "3.85", "3.8", "3.7", "3.55", "3.4", "3.2",
                        "3", "2.75", "2.5", "2.2", "2", "1.8", "1.6", "1.4",
                        "1.2",
                    ),
                ),
                WeaponStatRow(
                    gemName = "定身宝石",
                    gemImage = "x14818010",
                    title = "定身时间",
                    values = listOf(
                        "0", "0.2", "0.5", "0.8", "1.2", "1.6", "2", "2.5",
                        "3", "3.5", "4", "4.5", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔发射3行直线子弹攻击力陆军，不反弹不过火",
                        "命中100%定身[定身时间]秒",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e00a30",
            name = "8周年旋转水枪",
            type = "超级武器",
            description = "连续发出2发水波攻击，陆、地、空兼顾",
            renewal30Days = "1900",
            renewalPermanent = "5000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "60", "66", "72", "78", "84", "96", "108", "120",
                        "132", "144", "162", "180", "192", "204", "216", "228",
                        "240",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "15", "14.85", "14.55", "14.25", "13.95", "13.35", "12.75", "12.15",
                        "11.25", "10.35", "9.45", "8.25", "7.5", "6.75", "6", "5.25",
                        "4.5",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔造成2次5*5范围[攻击力]伤害攻击全部鼠军，间隔1.2s",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e01130",
            name = "电磁炮",
            type = "超级武器",
            description = "向地图中心射出1发产生收缩电磁场的炮弹",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "减速宝石",
                    description = "镶嵌后，使每次攻击额外附加减速效果",
                    image = "x14841011",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "250", "275", "300", "325", "350", "400", "450", "500",
                        "550", "600", "675", "750", "800", "850", "900", "950",
                        "1000",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "20", "19.8", "19.4", "19", "18.6", "17.8", "17", "16.2",
                        "15", "13.8", "12.6", "11", "10", "9", "8", "7",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "减速宝石",
                    gemImage = "x14841011",
                    title = "减速时间",
                    values = listOf(
                        "0", "0.2", "1", "1.5", "2", "2", "2.5", "2.5",
                        "3", "3", "3.5", "3.5", "4", "5", "6", "7",
                        "9",
                    ),
                ),
                WeaponStatRow(
                    gemName = "减速宝石",
                    gemImage = "x14841011",
                    title = "减速概率",
                    values = listOf(
                        "0", "0.2", "0.2", "0.25", "0.25", "0.3", "0.3", "0.35",
                        "0.35", "0.4", "0.4", "0.45", "0.45", "0.5", "0.5", "0.55",
                        "0.6",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "以地图中央(5,4)为中心，固定间隔造成2次7*7范围[攻击力]伤害攻击全部鼠军，间隔1.7s",
                        "命中[减速概率]减速[减速时间]秒",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e01230",
            name = "9周年烈焰星爆",
            type = "超级武器",
            description = "射出巨大威力的爆弹，并产生大范围燃烧",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "圣火宝石",
                    description = "镶嵌后，为超级武器-9周年烈焰星爆，增加燃烧时间",
                    image = "x14841111",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "200", "220", "240", "260", "280", "320", "360", "400",
                        "440", "480", "540", "600", "640", "680", "720", "760",
                        "800",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "25", "24.75", "24.25", "23.75", "23.25", "22.25", "21.25", "20.25",
                        "18.75", "17.25", "15.75", "13.75", "12.5", "11.25", "10", "8.75",
                        "7.5",
                    ),
                ),
                WeaponStatRow(
                    gemName = "圣火宝石",
                    gemImage = "x14841111",
                    title = "燃烧时间",
                    values = listOf(
                        "2", "3", "3", "4", "4", "5", "5", "6",
                        "7", "8", "9", "10", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "圣火宝石",
                    gemImage = "x14841111",
                    title = "燃烧次数",
                    values = listOf(
                        "1", "2", "2", "2", "3", "3", "3", "4",
                        "4", "4", "5", "6", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "圣火宝石",
                    gemImage = "x14841111",
                    title = "燃烧间隔",
                    values = listOf(
                        "——", "1.5", "1.5", "2", "1.3", "1.65", "1.65", "1.5",
                        "1.75", "2", "1.8", "1.65", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔发射爆弹对第7-9列造成[攻击力]伤害攻击全部鼠军",
                        "在\"9\"字型范围造成[燃烧次数]次50伤害的灼烧",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e01330",
            name = "嗡嗡炮弹枪",
            type = "超级武器",
            description = "发射出追踪类型的溅射蜜蜂炮弹，并几率眩晕",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "嗡嗡宝石",
                    description = "镶嵌后，增加炮弹溅射伤害和数量",
                    image = "x14841211",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "250", "275", "300", "325", "350", "400", "450", "500",
                        "550", "600", "675", "750", "800", "850", "900", "950",
                        "1000",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "20", "19.8", "19.4", "19", "18.6", "17.8", "17", "16.2",
                        "15", "13.8", "12.6", "11", "10", "9", "8", "7",
                        "6",
                    ),
                ),
                WeaponStatRow(
                    gemName = "嗡嗡宝石",
                    gemImage = "x14841211",
                    title = "子弹数量",
                    values = listOf(
                        "2", "2", "2", "2", "2", "2", "2", "2",
                        "2", "2", "3", "3", "3", "3", "4", "4",
                        "4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "嗡嗡宝石",
                    gemImage = "x14841211",
                    title = "溅射伤害",
                    values = listOf(
                        "0.2", "0.21", "0.22", "0.23", "0.24", "0.25", "0.26", "0.27",
                        "0.28", "0.29", "0.3", "0.32", "0.34", "0.36", "0.38", "0.4",
                        "0.45",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔全屏追踪攻击最左的陆、空鼠军",
                        "3*3溅射(不对空)",
                        "30%眩晕2s",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e01430",
            name = "影子猫拐杖",
            type = "超级武器",
            description = "召唤影子猫来清理老鼠",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "影子宝石",
                    description = "镶嵌后，为超级武器-影子猫拐杖，增加子弹数量",
                    image = "x14841311",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "180", "198", "216", "234", "252", "288", "324", "360",
                        "396", "432", "486", "540", "576", "612", "648", "684",
                        "720",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "15", "14.85", "14.55", "14.25", "13.95", "13.35", "12.75", "12.15",
                        "11.25", "10.35", "9.45", "8.25", "7.5", "6.75", "6", "5.25",
                        "4.5",
                    ),
                ),
                WeaponStatRow(
                    gemName = "影子宝石",
                    gemImage = "x14841311",
                    title = "子弹数量",
                    values = listOf(
                        "1", "2", "2", "2", "2", "2", "2", "2",
                        "3", "3", "3", "4", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "影子宝石",
                    gemImage = "x14841311",
                    title = "器灵外观",
                    values = listOf(
                        "A", "B", "B", "B", "B", "B", "B", "C",
                        "C", "C", "C", "D", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "影子宝石",
                    gemImage = "x14841311",
                    title = "子弹样式",
                    values = listOf(
                        "A", "B", "B", "B", "B", "B", "B", "B",
                        "B", "B", "B", "B", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔子弹从(9,1)格出发依次经过(9.7)格和(9,1)格最终到达(1,1)格后消失",
                        "攻击沿途陆地鼠军",
                        "受第7行投掷增幅卡加成",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e01530",
            name = "10周年许愿精灵",
            type = "超级武器",
            description = "召唤许愿精灵，沿固定轨迹发射穿透魔法",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "精灵宝石",
                    description = "为超级武器-10周年许愿精灵增加眩晕和产火效果",
                    image = "x14841511",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "100", "110", "120", "130", "140", "160", "180", "200",
                        "220", "240", "270", "300", "320", "340", "360", "380",
                        "400",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "8", "7.9", "7.75", "7.6", "7.4", "7.1", "6.8", "6.45",
                        "6", "5.5", "5", "4.4", "4", "3.6", "3.2", "2.8",
                        "2.4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "精灵宝石",
                    gemImage = "x14841511",
                    title = "眩晕概率",
                    values = listOf(
                        "0", "0.03", "0.03", "0.04", "0.05", "0.06", "0.07", "0.08",
                        "0.09", "0.1", "0.11", "0.12", "——", "——", "——", "——",
                        "——",
                    ),
                ),
                WeaponStatRow(
                    gemName = "精灵宝石",
                    gemImage = "x14841511",
                    title = "火苗单值",
                    values = listOf(
                        "无", "0", "1", "1", "2", "2", "3", "4",
                        "5", "6", "7", "8", "——", "——", "——", "——",
                        "——",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔固定轨迹攻击全部鼠军",
                        "每个击杀目标生产[火苗单值]火苗",
                        "[眩晕概率]眩晕1.5s",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e01630",
            name = "爆破专家",
            type = "超级武器",
            description = "召唤投掷炸弹的暴力兔子与你共同作战",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "爆破宝石",
                    description = "为超级武器-爆破专家增加爆弹数量",
                    image = "x14842111",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "攻击力",
                    values = listOf(
                        "350", "385", "420", "455", "490", "560", "630", "700",
                        "770", "840", "945", "1050", "1120", "1190", "1260", "1330",
                        "1400",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "18", "17.8", "17.45", "17.1", "16.7", "16", "15.3", "14.55",
                        "13.5", "12.4", "11.3", "9.9", "9", "8.1", "7.2", "6.3",
                        "5.4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "爆破宝石",
                    gemImage = "x14842111",
                    title = "溅射伤害",
                    values = listOf(
                        "0.5", "0.52", "0.54", "0.56", "0.58", "0.6", "0.64", "0.68",
                        "0.72", "0.76", "0.8", "0.8", "0.85", "0.9", "0.95", "1",
                        "1",
                    ),
                ),
                WeaponStatRow(
                    gemName = "爆破宝石",
                    gemImage = "x14842111",
                    title = "子弹数量",
                    values = listOf(
                        "1", "1", "1", "1", "2", "2", "2", "2",
                        "2", "2", "2", "3", "3", "3", "3", "3",
                        "4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "爆破宝石",
                    gemImage = "x14842111",
                    title = "子弹位置",
                    values = listOf(
                        "A", "A", "A", "A", "B", "B", "B", "B",
                        "B", "B", "B", "C", "C", "C", "C", "C",
                        "D",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定间隔子弹落在固定位置[A:(9,4)；B:(9,2)(9,6)；C:(9,1)(9,4)(9,7)；D:(9,1)(9,3)(9,5)(9,7)]攻击全部鼠军",
                        "3*3溅射",
                        "击杀灰烬",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e01830",
            name = "16周年蛋糕礼炮",
            type = "超级武器",
            description = "召唤蛋糕天使，发射固定轨迹飞行彩弹",
            renewal30Days = "4000",
            renewalPermanent = "9000",
            gems = listOf(
                WeaponGemSocket(
                    name = "强力宝石",
                    description = "镶嵌后，提升超级武器的攻击力",
                    image = "x14821010",
                ),
                WeaponGemSocket(
                    name = "疾风宝石",
                    description = "镶嵌后，减少超级武器的攻击间隔时间",
                    image = "x14822010",
                ),
                WeaponGemSocket(
                    name = "礼炮宝石",
                    description = "为超级武器-16周年蛋糕礼炮增加轨迹和攻击力，击杀老鼠后变火苗",
                    image = "x14843711",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "强力宝石",
                    gemImage = "x14821010",
                    title = "增幅倍率",
                    values = listOf(
                        "1", "1.1", "1.2", "1.3", "1.4", "1.6", "1.8", "2",
                        "2.2", "2.4", "2.7", "3", "3.2", "3.4", "3.6", "3.8",
                        "4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "疾风宝石",
                    gemImage = "x14822010",
                    title = "攻击间隔",
                    values = listOf(
                        "18", "17.8", "17.45", "17.1", "16.7", "16", "15.3", "14.55",
                        "13.5", "12.4", "11.3", "9.9", "9", "8.1", "7.2", "6.3",
                        "5.4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "礼炮宝石",
                    gemImage = "x14843711",
                    title = "攻击附加",
                    values = listOf(
                        "0", "80", "90", "100", "110", "120", "130", "140",
                        "150", "160", "180", "200", "230", "260", "290", "320",
                        "420",
                    ),
                ),
                WeaponStatRow(
                    gemName = "礼炮宝石",
                    gemImage = "x14843711",
                    title = "火苗总值",
                    values = listOf(
                        "0", "1", "2", "3", "4", "5", "6", "7",
                        "8", "9", "10", "11", "12", "13", "14", "15",
                        "16",
                    ),
                ),
                WeaponStatRow(
                    gemName = "礼炮宝石",
                    gemImage = "x14843711",
                    title = "火苗数量",
                    values = listOf(
                        "0", "1", "1", "1", "1", "1", "1", "1",
                        "1", "1", "1", "1", "2", "2", "2", "2",
                        "2",
                    ),
                ),
                WeaponStatRow(
                    gemName = "礼炮宝石",
                    gemImage = "x14843711",
                    title = "子弹样式",
                    values = listOf(
                        "A", "B", "B", "B", "B", "B", "B", "B",
                        "B", "B", "B", "B", "C", "C", "C", "C",
                        "D",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "方向①:子弹从左侧出发攻击第1,2行，装备礼炮宝石则继续下行攻击第8,9列",
                        "方向②:子弹从右侧出发攻击第6,7行，装备礼炮宝石则继续上行攻击第1,2列",
                        "单方向子弹数1",
                        "最终攻击力=(300+攻击附加)×增幅倍率",
                        "穿透攻击沿途陆军",
                        "可穿岩浆",
                        "装备礼炮宝石击杀目标生产[火苗数量]朵火苗,共计[火苗总值]火苗",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e00730",
            name = "死神镰刀",
            type = "超级武器",
            description = "一定间隔时间自动释放死神镰刀幻影攻击",
            renewal30Days = "8000",
            renewalPermanent = "19000",
            gems = listOf(
                WeaponGemSocket(
                    name = "死神一击",
                    description = "永久大幅增加死神镰刀攻击力",
                    image = "x14831010",
                ),
                WeaponGemSocket(
                    name = "死神收割",
                    description = "永久大幅增加死神镰刀攻击速度",
                    image = "x14830010",
                ),
                WeaponGemSocket(
                    name = "死神苏醒",
                    description = "增加死神镰刀幻影数量",
                    image = "x14832010",
                ),
                WeaponGemSocket(
                    name = "死神意志",
                    description = "镶嵌后，增加死神镰刀攻击力，且改变死神模型",
                    image = "x14832110",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "死神一击",
                    gemImage = "x14831010",
                    title = "攻击力",
                    values = listOf(
                        "200", "260", "300", "340", "380", "440", "500", "560",
                        "640", "720", "800", "900", "950", "1000", "1050", "1100",
                        "1200",
                    ),
                ),
                WeaponStatRow(
                    gemName = "死神收割",
                    gemImage = "x14830010",
                    title = "攻击间隔",
                    values = listOf(
                        "15", "14.7", "14.25", "13.8", "13.35", "12.75", "12.15", "11.55",
                        "10.65", "9.75", "8.25", "6.75", "6.6", "6.45", "6.25", "6",
                        "5.7",
                    ),
                ),
                WeaponStatRow(
                    gemName = "死神苏醒",
                    gemImage = "x14832010",
                    title = "子弹数量",
                    values = listOf(
                        "1", "1", "1", "1", "1", "1", "1", "2",
                        "2", "2", "2", "3", "3", "3", "3", "3",
                        "4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "死神意志",
                    gemImage = "x14832110",
                    title = "攻击附加",
                    values = listOf(
                        "0", "50", "60", "70", "80", "90", "100", "120",
                        "150", "180", "210", "300", "350", "370", "390", "410",
                        "450",
                    ),
                ),
                WeaponStatRow(
                    gemName = "死神意志",
                    gemImage = "x14832110",
                    title = "外观&子弹",
                    values = listOf(
                        "A", "B", "B", "B", "B", "B", "B", "C",
                        "C", "C", "C", "D", "D", "E", "E", "F",
                        "F",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定轨迹攻击沿途全部鼠军",
                        "死神意志旧名为\"死神卍解\"(数值远超当前)",
                    ),
                ),
            ),
        ),
    )

    private fun detailsPart8(): List<WeaponDetail> = listOf(
        WeaponDetail(
            image = "x14e00930",
            name = "冥王战镰",
            type = "超级武器",
            description = "召唤不死亡灵作战，发射固定轨迹穿透子弹",
            renewal30Days = "8000",
            renewalPermanent = "19000",
            gems = listOf(
                WeaponGemSocket(
                    name = "亡灵强袭",
                    description = "镶嵌后大幅度提升冥王战镰的攻击力",
                    image = "x14830011",
                ),
                WeaponGemSocket(
                    name = "亡灵星火",
                    description = "镶嵌后可提升冥王战镰的攻击速度",
                    image = "x14831011",
                ),
                WeaponGemSocket(
                    name = "亡灵契约",
                    description = "镶嵌后可增加冥王战镰幻影的子弹数量",
                    image = "x14832011",
                ),
                WeaponGemSocket(
                    name = "亡灵裁决",
                    description = "镶嵌后武器攻击附加溅射效果",
                    image = "x14833011",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "亡灵强袭",
                    gemImage = "x14830011",
                    title = "攻击力",
                    values = listOf(
                        "230", "356", "414", "471", "529", "609", "690", "782",
                        "908", "1035", "1161", "1380", "1495", "1575", "1656", "1736",
                        "1897",
                    ),
                ),
                WeaponStatRow(
                    gemName = "亡灵强袭",
                    gemImage = "x14830011",
                    title = "器灵外观",
                    values = listOf(
                        "A", "A", "A", "A", "A", "A", "A", "A",
                        "A", "A", "A", "A", "A", "B", "B", "C",
                        "C",
                    ),
                ),
                WeaponStatRow(
                    gemName = "亡灵强袭",
                    gemImage = "x14830011",
                    title = "子弹样式",
                    values = listOf(
                        "A", "A", "A", "A", "A", "A", "A", "B",
                        "B", "B", "A", "C", "C", "D", "D", "E",
                        "E",
                    ),
                ),
                WeaponStatRow(
                    gemName = "亡灵星火",
                    gemImage = "x14831011",
                    title = "攻击间隔",
                    values = listOf(
                        "15", "13.45", "13", "12.55", "12.1", "11.5", "10.9", "10.3",
                        "9.4", "9.5", "8", "6.5", "6.25", "6", "5.75", "5.5",
                        "5",
                    ),
                ),
                WeaponStatRow(
                    gemName = "亡灵契约",
                    gemImage = "x14832011",
                    title = "子弹数量",
                    values = listOf(
                        "1", "1", "1", "1", "1", "2", "2", "2",
                        "2", "3", "3", "3", "3", "4", "4", "4",
                        "5",
                    ),
                ),
                WeaponStatRow(
                    gemName = "亡灵裁决",
                    gemImage = "x14833011",
                    title = "溅射伤害",
                    values = listOf(
                        "0.15", "0.15", "0.17", "0.19", "0.21", "0.23", "0.25", "0.27",
                        "0.29", "0.31", "0.33", "0.35", "0.37", "0.39", "0.41", "0.44",
                        "0.5",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "亡灵裁决",
                    entries = listOf(
                        "亡灵裁决：强化可大幅度提升强化水晶、高级强化水晶、四叶草&RMB的消耗量",
                    ),
                ),
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定轨迹攻击沿途全部鼠军",
                        "最后1发子弹减速4s,装备亡灵裁决时所有子弹减速4s",
                        "去中心3*3十字范围溅射(未生效)",
                    ),
                ),
            ),
        ),
        WeaponDetail(
            image = "x14e01730",
            name = "阿拉丁神灯",
            type = "超级武器",
            description = "驱动灯神之力沿固定轨迹飞行，攻击鼠军",
            renewal30Days = "12000",
            renewalPermanent = "30000",
            gems = listOf(
                WeaponGemSocket(
                    name = "灯神原力",
                    description = "镶嵌后改变幻影外显，并大幅提高攻击力",
                    image = "x14842611",
                ),
                WeaponGemSocket(
                    name = "灯神涅槃",
                    description = "镶嵌后升级幻影外显，拥有更强攻击",
                    image = "x14843411",
                ),
                WeaponGemSocket(
                    name = "灯神疾速",
                    description = "镶嵌后提高幻影攻击速度",
                    image = "x14842711",
                ),
                WeaponGemSocket(
                    name = "灯神召唤",
                    description = "镶嵌后增加子弹数量，并改变轨迹",
                    image = "x14842811",
                ),
                WeaponGemSocket(
                    name = "灯神迷雾",
                    description = "镶嵌后改变子弹效果，并提升溅射伤害",
                    image = "x14842911",
                ),
            ),
            stats = listOf(
                WeaponStatRow(
                    gemName = "灯神原力",
                    gemImage = "x14842611",
                    title = "攻击力",
                    values = listOf(
                        "500", "700", "750", "800", "850", "900", "950", "1000",
                        "1050", "1150", "1250", "1350", "1500", "1700", "1900", "2200",
                        "2600",
                    ),
                ),
                WeaponStatRow(
                    gemName = "灯神原力",
                    gemImage = "x14842611",
                    title = "器灵外观",
                    values = listOf(
                        "A", "A", "A", "A", "A", "A", "A", "A",
                        "A", "A", "B", "B", "B", "B", "B", "B",
                        "C",
                    ),
                ),
                WeaponStatRow(
                    gemName = "灯神涅槃",
                    gemImage = "x14843411",
                    title = "攻击力",
                    values = listOf(
                        "500", "1100", "1200", "1300", "1400", "1500", "1600", "1700",
                        "1800", "2000", "2200", "2400", "2700", "3000", "3300", "3600",
                        "4000",
                    ),
                ),
                WeaponStatRow(
                    gemName = "灯神涅槃",
                    gemImage = "x14843411",
                    title = "器灵外观",
                    values = listOf(
                        "A", "A", "A", "A", "A", "A", "A", "A",
                        "A", "A", "B", "B", "B", "B", "B", "B",
                        "C",
                    ),
                ),
                WeaponStatRow(
                    gemName = "灯神疾速",
                    gemImage = "x14842711",
                    title = "攻击间隔",
                    values = listOf(
                        "15", "14.5", "14", "13.5", "13", "12.5", "12", "11.5",
                        "11", "10.5", "10", "9.5", "9", "8", "7", "6",
                        "5",
                    ),
                ),
                WeaponStatRow(
                    gemName = "灯神召唤",
                    gemImage = "x14842811",
                    title = "单组子弹数",
                    values = listOf(
                        "2", "2", "2", "2", "2", "2", "2", "2",
                        "2", "3", "3", "3", "3", "3", "3", "3",
                        "4",
                    ),
                ),
                WeaponStatRow(
                    gemName = "灯神召唤",
                    gemImage = "x14842811",
                    title = "子弹轨迹",
                    values = listOf(
                        "A", "A", "A", "A", "A", "B", "B", "B",
                        "B", "B", "B", "B", "C", "C", "C", "C",
                        "C",
                    ),
                ),
                WeaponStatRow(
                    gemName = "灯神迷雾",
                    gemImage = "x14842911",
                    title = "溅射倍率",
                    values = listOf(
                        "0.05", "0.15", "0.16", "0.17", "0.18", "0.19", "0.2", "0.21",
                        "0.22", "0.23", "0.24", "0.25", "0.27", "0.29", "0.32", "0.37",
                        "0.45",
                    ),
                ),
                WeaponStatRow(
                    gemName = "灯神迷雾",
                    gemImage = "x14842911",
                    title = "子弹样式",
                    values = listOf(
                        "A", "B", "B", "B", "B", "B", "B", "C",
                        "C", "C", "C", "C", "D", "D", "D", "D",
                        "E",
                    ),
                ),
            ),
            notes = listOf(
                WeaponNoteSection(
                    gemName = "武器说明",
                    entries = listOf(
                        "固定轨迹[A:9↓ 6↑ 3↓；B:5&9↑ 3&7↓；C:1&5&9↓ 3&7↑(1,5,9列下行;后从3,7列上行)]攻击沿途本格&左边1格全部鼠军",
                        "3*3溅射",
                        "击杀灰烬",
                    ),
                ),
            ),
        ),
    )
}
