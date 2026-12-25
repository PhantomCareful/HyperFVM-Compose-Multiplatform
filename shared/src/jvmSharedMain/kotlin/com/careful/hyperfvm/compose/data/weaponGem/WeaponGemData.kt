package com.careful.hyperfvm.compose.data.weaponGem

/**
 * 武器宝石全能数据库的目录数据：主武器 24 把 / 副武器 12 把 / 超级武器 14 把，共 50 把；其中 7 把有详情数据。
 *
 * 名字、描述与图片 id 都是游戏内口径，取自 `card_desc.xml` 中类型为主武器 / 副武器 /
 * 超级武器的条目（数据表里的叫法可能与游戏内不一致，以这里为准）；只收录三个数据表里
 * 有的武器，没上线的废案已剔除；图片 id 与数据包里的图片文件一一对应（武器为图床 0x24 高清档，宝石为 0x14 低清档）。
 * 详情数据来自三个数据表，目前收录主武器表「无专属宝石の武器」分组的 7 把。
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
    )
}
