package com.careful.hyperfvm.compose.data.weaponGem

/**
 * 武器宝石全能数据库的目录数据：主武器 24 把 / 副武器 12 把 / 超级武器 14 把，共 50 把；其中 24 把有详情数据。
 *
 * 名字、描述与图片 id 都是游戏内口径，取自 `card_desc.xml` 中类型为主武器 / 副武器 /
 * 超级武器的条目（数据表里的叫法可能与游戏内不一致，以这里为准）；只收录三个数据表里
 * 有的武器，没上线的废案已剔除；图片 id 与数据包里的图片文件一一对应（武器为图床 0x24 高清档，宝石为 0x14 低清档）。
 * 详情数据来自三个数据表，目前收录主武器表的全部 24 把（通用分组 7 把 + 专属分组 17 把；
 * 6 颗通用宝石对所有主武器共用且数据一致；海神镖枪与海神镖枪-7周年版共用同一张表、
 * 各有自己的攻击力与描述；变身外观暂不收录）。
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

    /** 已收录详情数据的武器，按图片 id 查。 */
    val details: List<WeaponDetail> = listOf(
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
                        "0", "0.625", "0.625", "0.714285714285714", "1.25", "1.42857142857143", "1.66666666666667", "2.14285714285714",
                        "2.5", "3.75", "5", "8.33333333333333", "8.66666666666667", "9", "9.66666666666667", "10.3333333333333",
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
    )
}
