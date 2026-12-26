package com.careful.hyperfvm.compose.data.cardDetail

/**
 * 一条攻击路线：这一路打出去的子弹能吃哪些类别的增幅。
 *
 * 游戏里同一张卡的子弹可能分别往不同方向飞，每一路能吃到的增幅不一样，
 * 所以增幅攻击力要一路一路算。反弹增伤不列在 [categories] 里：反弹回来的子弹
 * 从哪一路打出去都带同一份附伤，默认每一路都加；某一路的子弹不能被反弹时
 * 用 [rebound] 关掉（蜂蜜史莱姆本体、糖人马的小糖马这类投掷路线，不叠反弹附伤）。
 */
internal class AttackRoute(
    /** 这一路的叫法（「水平」「垂直」）；只有一条路时为空串，表头不写方向。 */
    val label: String,
    /** 这一路能命中的增幅类别。 */
    val categories: Set<AmplifierCategory>,
    /**
     * 这一路只作用于标签命中的攻击力 [StatRow]；空集合表示作用于所有行。
     *
     * 猪猪料理机与赫丘利神使是分行配路的卡（方向两行 / 形态三行）：每行有自己的
     * 攻击力曲线与路线，命中后每行只出自己那一路的增幅攻击力，不会出现错配的交叉列。
     * 不要和「空集合 = 所有行」的路线混用在同一张卡上，否则该行会被算两次。
     */
    val rows: Set<String> = emptySet(),
    /**
     * 这一路不吃食神谱加成（其他加成照常）。
     *
     * 猪猪料理机的后方子弹就是这种情况：食神谱的攻击力提升只作用在其他方向，
     * 背向仍是未加食神谱的数值——只开食神谱时背向列不变，也不换强调色。
     */
    val noCookery: Boolean = false,
    /**
     * 这一路能不能吃反弹增伤；默认能吃。
     *
     * 投掷物不会被反弹，混编卡里某一行的攻击方式不能被反弹时关掉：
     * 蜂蜜史莱姆的本体行是投掷物写 false（狂暴小史莱姆平射能吃反弹）；
     * 糖人马的两行只有本体糖弹能被反弹，小糖马是投掷攻击，小糖马行写 false。
     */
    val rebound: Boolean = true,
)

/** 攻击路线的预设，卡数据直接引用。 */
internal object AttackRoutes {

    /**
     * 前后直飞（水管类、星座水管卡，金卡阿瑞斯神使同样走这一路）。
     *
     * 子弹都在水平一条线上，全部吃平射增幅，不拆方向。金卡不是只做援护的辅助卡：
     * 它自己的攻击力照常算，子弹照样吃平射倍率与反弹增伤。
     */
    val ForwardBack: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 三线齐射（管线类/三线类）：中路与上下两条侧路各射一行子弹。
     *
     * 三行子弹都沿正前方直飞，从哪一路打出去都是水平直线，全部吃平射增幅，
     * 所以不拆方向，与 [ForwardBack] 同构；单独列一项是为了让卡数据写明「三线」。
     * 反弹增伤照旧每一路都加（见 [AttackRoute] 的说明）。
     */
    val ThreeLane: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 单向直线（管线类/传统直线类）：子弹只往正前方一条直线飞。
     *
     * 与 [ForwardBack] 同构——子弹全部落在水平线上、只吃平射增幅，不拆方向；
     * 单独列一项是为了让卡数据写明「单向」。
     */
    val StraightLine: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 名单「无」的单向直线（水上茶杯、激光汪、彩虹蛇）：子弹只往正前方一条直线飞。
     *
     * 与 [StraightLine] 形状相同，但 拐卡名单是「无」，不在平射增幅的名单里：
     * 这一路吃不到任何名单类 / 子弹类增幅，只吃内部四段与全能增幅（战旗马）。
     * 子弹同样不能被反弹（[AttackRoute.rebound] 关闭），三张卡都不挂反弹槽：
     * 激光汪（直线射击类/特殊直线类）的三个成长阶段行共用这一路；
     * 彩虹蛇（护罩类/C.攻击护罩）实机确认吃不到平射增幅与反弹增伤，只接全能增幅。
     */
    val StraightLineNoAmplifier: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet(), rebound = false),
    )

    /**
     * 特殊直线（直线射击类/特殊直线类，阴阳蛇）：子弹沿正前方直线飞行。
     *
     * 阴蛇 / 阳蛇子弹都沿水平直线飞行，能过火（吃平射增幅）、可被反弹并吃反弹增伤，
     * 所以这一路同时吃平射与反弹；二转阳蛇子弹附带穿透，不另配路，也不拆行。
     * 与 [StraightLine] 同构，单独列一项是为了让卡数据写明「特殊直线」这一小类。
     */
    val SpecialStraight: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 直线子弹 + 冲击波（直线射击类/特殊直线类，焚寂马）：三条攻击力行各配一路。
     *
     * 向前发射的直线子弹能过火（吃平射增幅）、可被反弹，所以「直线子弹」行同时吃平射与反弹；
     * 命中后分裂出的穿透冲击波不吃平射、不可反弹，只能用内部四段与全能增幅，
     * 所以「不转冲击波」「一转冲击波」两行 categories 为空、rebound 关掉。
     */
    val StraightShockwave: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Straight),
            rows = setOf("直线子弹"),
        ),
        AttackRoute(
            label = "",
            categories = emptySet(),
            rows = setOf("不转冲击波"),
            rebound = false,
        ),
        AttackRoute(
            label = "",
            categories = emptySet(),
            rows = setOf("一转冲击波"),
            rebound = false,
        ),
    )

    /**
     * 喷壶增幅的弹射子弹（直线射击类/特殊直线类，弹珠汽水）：吃喷壶增幅、不吃平射。
     *
     * 弹珠子弹命中后在目标周围 3×3/5×5 范围内弹射，拐卡名单是「喷壶增幅卡」，
     * 实际生效的是魔杖蛇与塔拉萨神使（海洋女神），所以这一路吃喷壶增幅（名单类）
     * 而不是平射；子弹不能被反弹，卡数据里不挂反弹槽。
     * 与 [SprayLine] 同为喷壶增幅，但那边喷的是气体 / 火焰，这边是弹射的弹珠子弹。
     */
    val StraightSpray: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Spray)),
    )

    /**
     * A 型穿透类·直射类（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类，名单「无」）：
     * 天蝎座精灵 / 工程猪 / 双刃蛇 / 元素蛇共用这一路。
     *
     * 子弹沿正前方直飞并附带穿透效果，但不可过火、不可反弹——A 型穿透类不在平射增幅
     * 的名单里，也吃不到反弹增伤（[AttackRoute.rebound] 关闭）；四张卡的拐卡名单
     * 全是「无」，吃不到任何名单类 / 子弹类增幅，只吃内部四段与全能增幅（战旗马）。
     * 子弹穿透本身只是命中沿途多只老鼠，不改变路线类别，也不拆行。
     */
    val StraightPiercing: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet(), rebound = false),
    )

    /**
     * A 型穿透类·直射类 + 追踪增幅（御风马）：龙卷风贯穿整行，不可过火、不可反弹。
     *
     * 御风马（直线射击类/A型穿透类（不可过火，不可反弹）/A.直射类）的 拐卡名单是
     * 「塔利亚神使」，实际塔利亚神使全部形态都能增幅，所以这一路吃追踪增幅（名单类）
     * 而不是平射；塔利亚的倍率乘进每一行的增幅攻击力列（不限形态，见 `thaliaTrackingSlot`）。
     * 龙卷风不能被反弹，[AttackRoute.rebound] 关闭；另挂全能槽（战旗马）。
     */
    val StraightPiercingTracking: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Tracking),
            rebound = false,
        ),
    )

    /**
     * A 型穿透类·直射类 + 喷壶增幅（云霞马）：云雾子弹向前方三行依次喷射，不可过火、不可反弹。
     *
     * 云霞马的 拐卡名单是「喷壶增幅卡」（图标 x11122530 魔杖蛇），实际可被魔杖蛇与
     * 塔拉萨神使增幅（`spraySlot`），所以这一路吃喷壶增幅（名单类）而不是平射；
     * 云雾子弹不可被反弹，[AttackRoute.rebound] 关闭；另挂全能槽（战旗马）。
     * 与 [StraightSpray] 同为喷壶增幅，但那边是弹珠汽水的弹射子弹，
     * 这边是 A 型穿透类的直射云雾子弹。
     */
    val StraightPiercingSpray: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Spray),
            rebound = false,
        ),
    )

    /**
     * A 型穿透类·回旋类（直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类，名单「无」）：
     * 15周年猴赛雷 / 回旋虎共用这一路。
     *
     * 香蕉子弹 / 回旋镖子弹向前飞出后再飞回，附带穿透效果，但不可过火、不可反弹——
     * A 型穿透类不在平射增幅的名单里，也吃不到反弹增伤（[AttackRoute.rebound] 关闭）；
     * 两张卡的 拐卡名单全是「无」，吃不到任何名单类 / 子弹类增幅，只吃内部四段
     * 与全能增幅（战旗马）。飞出 / 飞回的背击倍数与穿透只是命中判定，不改变路线类别，
     * 也不拆行。
     */
    val StraightPiercingBoomerang: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet(), rebound = false),
    )

    /**
     * A 型穿透类·回旋类 + 五向增幅（大师兔）：向前方三行各发回旋子弹，不可过火、不可反弹。
     *
     * 大师兔（直线射击类/A型穿透类（不可过火，不可反弹）/B.回旋类）的 拐卡名单是
     * 「五向增幅卡」（图标 x1112258a 弗雷神使），但名单比 5 方向类窄——只有三转及以后的
     * 弗雷神使能增幅多向类卡（`multiDirectionFiveWaySlot`），龙须面 / 五谷丰登 / 五行蛇都不列，
     * 所以这一路吃五向增幅（名单类）；回旋子弹不可被反弹，[AttackRoute.rebound] 关闭；
     * 另挂全能槽（战旗马）。
     */
    val StraightPiercingBoomerangFiveWay: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.FiveWay),
            rebound = false,
        ),
    )

    /**
     * B 型穿透类·直射类，可过火、可反弹（直线射击类/B型穿透类（可过火，可反弹）/A.直射类）：
     * 奥丁神使 / 派派鸡 / 小猪米花机 / 卖萌喵共用这一路。
     *
     * 子弹沿正前方直飞并附带穿透，能过火——也就是吃平射增幅（[AmplifierCategory.Straight]），
     * 也能被反弹吃反弹增伤（[AttackRoute.rebound] 默认开启）；四张卡的 拐卡名单都是
     * 「平射增幅卡」，另挂全能槽（战旗马）。小猪米花机需玉蜀黍底座、子弹附带穿透（见 [CardTrait]），
     * 穿透只是命中沿途多只老鼠，不改变路线类别，也不拆行。同小类不可反弹的
     * 焦油喷壶 / 喷壶汪用 [StraightPiercingFireNoRebound]，喷气牛一转后才可过火用
     * [StraightPiercingFireAfterFirst]。
     */
    val StraightPiercingFire: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * B 型穿透类·直射类，可过火、不可反弹（直线射击类/B型穿透类（可过火，不可反弹）/A.直射类）：
     * 焦油喷壶 / 喷壶汪共用这一路。
     *
     * 子弹沿正前方直飞并附带穿透，能过火吃平射增幅（[AmplifierCategory.Straight]）；
     * 两张卡的 拐卡名单都是「平射增幅卡」，但属于不可反弹的 B 型穿透类，
     * 子弹不能被反弹——[AttackRoute.rebound] 关闭，卡数据里不挂反弹槽；
     * 另挂全能槽（战旗马）。两张卡的星级表都不拆行，整卡共用这一路。
     */
    val StraightPiercingFireNoRebound: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Straight),
            rebound = false,
        ),
    )

    /**
     * B 型穿透类·直射类，一转后才可过火（喷气牛）：单行「攻击力」配两路增幅列。
     *
     * 喷气牛（直线射击类/B型穿透类（可过火，可反弹）/A.直射类）的星级表只有一行
     * 「攻击力」（不转与一转数值相同），但附加说明写明不转时不可过火、一转后才能过火，
     * 而平射增幅只跟能过火的形态算：星级表保留原样的「攻击力」一行，增幅攻击力
     * 用 [AttackRoute.label] 拆成「不转」「一转」两列（两路都不限 rows，作用于这唯一一行）：
     * 不转列 categories 为空——吃不到平射增幅，只能吃内部四段、全能增幅（战旗马）与反弹增伤；
     * 一转列（含二转）categories 带上平射，平射增幅的倍率只乘进这一列。
     * 子弹可以被反弹，两路 [AttackRoute.rebound] 都保持默认开启。
     */
    val StraightPiercingFireAfterFirst: List<AttackRoute> = listOf(
        AttackRoute(label = "不转", categories = emptySet()),
        AttackRoute(
            label = "一转",
            categories = setOf(AmplifierCategory.Straight),
        ),
    )

    /**
     * B 型穿透类·穿透整行类（直线射击类/B型穿透类（可过火，可反弹）/B.穿透整行类）：
     * 街头烤肉大师 / 后羿神使 / 法师蛇共用这一路。
     *
     * 串串子弹 / 穿透箭矢 / 蛇形魔法子弹均从场地最左侧射出，沿整行固定轨迹直飞并附带穿透，
     * 能过火——吃平射增幅（[AmplifierCategory.Straight]），也能被反弹吃反弹增伤
     * （[AttackRoute.rebound] 默认开启）；三张卡都挂「平射增幅卡」，另挂全能槽（战旗马）。
     * 三张卡的星级表都只有单行「攻击力」、不拆行，整卡共用这一路。
     * 与同属 B 型穿透类的直射类（[StraightPiercingFire]）区分：这一小类的子弹均从场地最左侧射出。
     */
    val StraightPiercingWholeRow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 枪塔（管线类/枪塔类）：前方三行各一发、正后方一发，四发子弹都沿水平线直飞。
     *
     * 正后方那发只是方向相反，仍落在水平线上，与前后直飞的水管同一口径，
     * 四发全部吃平射增幅。三向卡里少数吃五向增幅的（弩箭牛）用 [GunTowerFiveWay]。
     */
    val GunTower: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 枪塔 + 五向（弩箭牛）：四发子弹照旧水平直飞，另外每一发都吃五向增幅。
     *
     * 游戏里三转弗雷本该增幅散弹牛，实装时却填成了弩箭牛的代码（见 [CardTrait] 里的讲故事），
     * 所以五向增幅卡对这张卡的每一发子弹都生效。五向是名单类增幅，按路线类别判定，
     * 这一路同时带上平射与五向。
     */
    val GunTowerFiveWay: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Straight, AmplifierCategory.FiveWay),
        ),
    )

    /**
     * 三线投掷（投掷类/多线投手·三线投手）：向前方三行分别投出一个投掷物。
     *
     * 投掷物是抛物线，不是直飞子弹，吃的是投掷增幅（子弹类）而不是平射；
     * 溅射伤害同样受投掷增幅加成。不分方向，一路通吃。
     */
    val ThreeLaneThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Throw)),
    )

    /**
     * 追踪投掷（投掷类/多线投手·追踪投手）：投掷物在 3 行（幻影蛇二转 5 行）范围内追踪老鼠。
     *
     * 「追踪」只是索敌方式：这张卡不属于追踪类，追踪增幅的名单不认它；
     * 拐卡名单也只有「投手增幅卡」，所以这一路吃投掷增幅。
     */
    val TrackingThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Throw)),
    )

    /**
     * 灼烧投掷（投掷类/灼烧投手）：向前方投出会持续燃烧的投掷物。
     *
     * 与 [SingleLineThrow] 一样是抛物线投掷物，吃投掷增幅而不是平射；
     * 单独列一项是为了让「灼烧投手」这一组卡数据写明自己的类别。
     */
    val BurnThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Throw)),
    )

    /**
     * 灼烧投掷 + 追踪增幅（马卡龙烤箱）：投掷物追踪 3 行（二转 5 行）范围内最近的鼠军。
     *
     * 与 [TrackingThrow] 不同：马卡龙烤箱的 拐卡名单是「精灵龙 / 宴飨女神」，
     * 它真的在追踪增幅的名单里，所以这一路吃追踪增幅（名单类）而不是投掷增幅。
     * 追踪增幅是名单类，按路线类别判定，与子弹类增幅用同一套 [AttackRoute] 结构。
     */
    val TrackingRosterThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Tracking)),
    )

    /**
     * 飞镖追踪（追踪类/飞镖追踪）：全屏索敌单个目标，造成单体伤害，可对空，飞镖会被岩浆阻挡。
     *
     * 章鱼烧 / 巨蟹座精灵 / 忍忍鸡 / 飞盘汪 / 铁甲飞镖猪 / 海盗兔 / 金卡狄安娜神使共用这一路：
     * 飞镖不分方向，全部吃追踪增幅（名单类，`dartTrackingSlot`）；海盗兔分裂出的子弹
     * 同样享受追踪增幅（附加说明写明），也不拆行。与马卡龙烤箱的投掷物路线
     * （[TrackingRosterThrow]）区分：那是抛物线投掷物，只是碰巧在追踪名单里。
     */
    val TrackingDart: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Tracking)),
    )

    /**
     * 群轰追踪（追踪类/群轰追踪）：全屏索敌单个目标，对目标所在位置造成 3×3 群体伤害，可对空。
     *
     * 咖喱龙虾炮 / 雅典娜守护 / 火箭猪 / 金卡宙斯神使共用这一路：炮弹 / 激光 / 导弹
     * 都是全屏砸向单个目标再炸开一圈群伤，不分方向，全部吃追踪增幅（名单类）。
     * 但四张卡的名单各不相同（只认精灵龙 / 精灵龙 + 塔利亚四转起 / 香料虎 + 塔利亚任意形态），
     * 由各卡自己的槽位限定，见 `spiritDragonTrackingSlot` / `spiritDragonThaliaLateTrackingSlot` /
     * `spiceTigerThaliaTrackingSlot`。与飞镖追踪（[TrackingDart]）区分：那是飞镖单体伤害、
     * 会被岩浆阻挡；群轰追踪的投射物越过岩浆直接砸向目标。
     */
    val GroupBombardTracking: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Tracking)),
    )

    /**
     * 轰炸型·投掷 / 追踪增幅（炸弹I类/轰炸型，盖亚神使 / 导弹蛇）：固定位置轰炸，
     * 可被投掷增幅卡与追踪增幅卡（香料虎 / 塔利亚神使 / 精灵龙）增幅。
     *
     * 两张卡的拐卡槽位把投掷与追踪候选并进同一排 chip 单选（[throwTrackingSlot]，
     * 小标题「投掷增幅&追踪增幅」）：游戏里同时出现多个增幅卡时只取倍率最高的一张，
     * 选了哪一枚就按那一枚的类别落进公式——投掷增幅（子弹类）或追踪增幅（名单类），
     * 所以这一路同时声明两类，无论挂的是哪一类都能乘进公式。
     * 炮弹 / 导弹落下即炸，不能被反弹（[AttackRoute.rebound] 关闭）。不分形态行与方向，
     * [AttackRoute.rows] 留空作用于全部攻击力行。
     */
    val BombardThrowTracking: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Throw, AmplifierCategory.Tracking),
            rebound = false,
        ),
    )

    /**
     * 轰炸型·追踪增幅（炸弹I类/轰炸型，银河马）：本行陨石轰炸，可被精灵龙与塔利亚神使增幅。
     *
     * 银河马的 拐卡名单是「精灵龙 / 塔利亚神使」（[trackingSlot]），不限形态，只吃追踪增幅；
     * 陨石落下即炸，不能被反弹（[AttackRoute.rebound] 关闭）。不分形态行与方向，
     * [AttackRoute.rows] 留空作用于全部攻击力行。
     */
    val BombardTracking: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Tracking),
            rebound = false,
        ),
    )

    /**
     * 控制型爆炸（炸弹II类/瞬爆型/C.控制型，石榴爆爆冰）：爆炸与石榴籽碾压都是范围伤害，
     * 没有子弹飞行过程。
     *
     * 石榴爆爆冰的 拐卡名单是「无」，吃不到任何名单类 / 子弹类增幅，[AttackRoute.categories]
     * 为空；食神谱、图鉴、结晶这些落在内部四段的加成照常生效，另挂全能槽（战旗马）。
     * 范围伤害不会被反弹，[AttackRoute.rebound] 关闭，卡数据里不挂反弹槽。
     * 同组另外三张卡（冰桶炸弹 / 冰兔菓子 / 冰弹喵）没有攻击力星级表，不做攻击力计算、不挂拐槽。
     * 不分形态行与方向，[AttackRoute.rows] 留空作用于全部攻击力行。
     */
    val ControlBurst: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet(), rebound = false),
    )

    /**
     * 持续型 A 小类·攻击跟随时间轴（炸弹I类/持续型/A.攻击跟随时间轴）：榴莲 / 美味电鳗 /
     * 镭射喵 / 金卡黑暗神使共用这一路。
     *
     * 四张卡都在范围内按固定间隔持续造成伤害（附加说明的「时效型·固定间隔攻击」），
     * 没有子弹飞行过程，也不发子弹；拐卡名单全是「无」，吃不到任何名单类 / 子弹类增幅，
     * [AttackRoute.categories] 为空。食神谱、图鉴、结晶这些落在内部四段的加成照常生效，
     * 另挂全能槽（战旗马）。范围伤害不会被反弹，卡数据里不挂反弹槽。
     * 不分形态行与方向，[AttackRoute.rows] 留空作用于全部攻击力行；美味电鳗虽有
     * 「不转 / 一转」两条攻击力行，两行吃同一套加成，同样共用这一路。
     */
    val PersistentTimeline: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet()),
    )

    /**
     * 持续型 B 小类·攻击跟随自身（炸弹I类/持续型/B.攻击跟随自身）：火龙果 / 桥头米线 /
     * 泡椒春笋 / 金卡巴德尔神使 / 星座卡摩羯座精灵 / 生肖卡龙珠果共用这一路。
     *
     * 六张卡都以自身为中心持续输出：火龙果 / 摩羯座精灵是「时效型·固定间隔攻击」，
     * 桥头米线是「常驻型·有目标才攻击」，泡椒春笋是「时效型·有目标才攻击」，
     * 巴德尔神使 / 龙珠果是「常驻型·固定间隔攻击」；都没有子弹飞行过程，也不发子弹。
     * 拐卡名单全是「无」，吃不到任何名单类 / 子弹类增幅，[AttackRoute.categories] 为空。
     * 食神谱、图鉴、结晶这些落在内部四段的加成照常生效，另挂全能槽（战旗马）。
     * 范围伤害不会被反弹，卡数据里不挂反弹槽。不分形态行与方向，[AttackRoute.rows] 留空
     * 作用于全部攻击力行；桥头米线虽有「不转 / 二转」两条攻击力行，两行吃同一套加成，
     * 同样共用这一路。
     */
    val PersistentSelf: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet()),
    )

    /**
     * 散点追踪（追踪类/散点追踪）：全屏索敌单个目标，造成单体 / 群体伤害，可对空。
     *
     * 冰块冷萃机 / 典伊神使 / 魔法猪 / 招财喵 / 雪球兔 / 冰晶龙共用这一路：冰块 / 冰晶 /
     * 雪球 / 金币全屏飞向单个目标，不分方向，全部吃追踪增幅（名单类）；
     * 溅射是转职后附加的效果，不单独配路。六张卡的名单都是精灵龙 + 塔利亚四转 / 终转
     * （[spiritDragonThaliaLateTrackingSlot]），冰块冷萃机另加莓果点心
     * （[berryDessertThaliaLateTrackingSlot]），由各卡自己的槽位限定。
     * 与群轰追踪（[GroupBombardTracking]）区分：那边的投射物砸向目标后炸开一圈 3×3 群伤；
     * 这边的投射物直接落在目标身上，一发只打一个目标。
     */
    val ScatterTracking: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Tracking)),
    )

    /**
     * 直线追踪（追踪类/直线追踪）：全屏索敌单个目标，追踪子弹穿透攻击沿途陆、空鼠军，命中后直线飞出。
     *
     * 金刚马 / 红柳烤串机 / 金卡俱吠罗神使共用这一路：金刚马索敌最远，另两张索敌最近；
     * 子弹沿直线一路穿透，不分方向，也不拆行。
     * 与其余追踪类的差别在拐卡名单：这一组的 拐卡名单是「喷壶增幅卡」，
     * 实际候选是加速榨汁机、魔杖蛇、塔拉萨神使（[lineTrackingSpraySlot]）——
     * 魔杖蛇的能力写明增幅「本行直线喷射类卡片」，所以这一路吃喷壶增幅（名单类），
     * 而不是飞镖 / 群轰 / 散点追踪那几类吃的追踪增幅（[dartTrackingSlot] 等）。
     */
    val LineTracking: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Spray)),
    )

    /**
     * 专注追踪（追踪类/专注追踪）：全屏索敌单个目标，追踪攻击专注系目标，不分方向。
     *
     * 蜜糖陷阱（召唤蜜蜂）/ 仙笛马（召唤飞马）/ 萌海马（连续发射追踪子弹）/
     * 笼草马（飞蚁持续伤害）共用这一路：子弹与召唤物都全屏飞向单个目标，不拆行。
     * 拐卡名单只有萌海马写了追踪增幅（莓果点心 / 香料虎 / 塔利亚神使，`focusTrackingSlot`）；
     * 另外三张的 拐卡名单是「无」，只挂全能增幅槽（战旗马），这一路的
     * [AmplifierCategory.Tracking] 实际只对萌海马生效。与飞镖追踪（[TrackingDart]）区分：
     * 这组的攻击是「专注」系召唤物 / 子弹，不是回旋镖飞镖。
     */
    val FocusTracking: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Tracking)),
    )

    /**
     * 特殊追踪（追踪类/特殊追踪）：追踪电流、闪电链、雷云与回溯子弹，不分方向。
     *
     * 椒麻靓仔鸡（麻辣电流）/ 电流虎（闪电链）/ 霹雳马（雷云）/ 归元马（回溯子弹）
     * 共用这一路：攻击都带追踪 / 索敌效果，不分方向，也不拆行。
     * 拐卡名单只有霹雳马与归元马写了追踪增幅（莓果点心 / 香料虎 / 塔利亚神使，
     * `specialTrackingSlot`）；椒麻靓仔鸡与电流虎的 拐卡名单是「无」，只挂全能增幅槽
     * （战旗马），这一路的 [AmplifierCategory.Tracking] 实际只对霹雳马 / 归元马生效。
     * 同组的鼠鼠蛋糕空投器与风力空投猪只有冷却时间星级表、没有攻击力，不走攻击路线，
     * 拐槽留空。与专注追踪（[FocusTracking]）区分：那组是「专注」系召唤物 / 子弹，
     * 这组是电流 / 雷云 / 回溯类特殊追踪攻击。
     */
    val SpecialTracking: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Tracking)),
    )

    /**
     * 单线投掷（投掷类/单线投手）：向前方一行投出一个投掷物。
     *
     * 与 [StraightLine] 同为单向，但投掷物是抛物线，吃的是投掷增幅（子弹类）而不是平射；
     * 溅射伤害同样受投掷增幅加成，投掷物不会被反弹，不挂反弹槽。
     */
    val SingleLineThrow: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Throw)),
    )

    /**
     * 一行一列（传统直线类里的三向卡）：正前方一行吃平射，横过来的一列不吃。
     *
     * 结果与 [FourDirection] 相同，但语义不同：三向卡只打「一行 + 一列」，
     * 不是四方向卡的一半，所以单独列一项，免得卡数据借用四方向的叫法。
     */
    val RowAndColumn: List<AttackRoute> = listOf(
        AttackRoute(label = "水平", categories = setOf(AmplifierCategory.Straight)),
        AttackRoute(label = "垂直", categories = emptySet()),
    )

    /**
     * 四方向（散弹牛）：水平（前后）吃平射，垂直（左右）不吃。
     */
    val FourDirection: List<AttackRoute> = listOf(
        AttackRoute(label = "水平", categories = setOf(AmplifierCategory.Straight)),
        AttackRoute(label = "垂直", categories = emptySet()),
    )

    /**
     * 五向（威风虎）：水平方向同时吃五向与平射，其余方向只吃五向。
     */
    val FiveWay: List<AttackRoute> = listOf(
        AttackRoute(
            label = "水平",
            categories = setOf(AmplifierCategory.FiveWay, AmplifierCategory.Straight),
        ),
        AttackRoute(label = "垂直", categories = setOf(AmplifierCategory.FiveWay)),
    )

    /**
     * 五向（海星类）：五个方向的子弹对增幅卡一视同仁，不拆方向。
     *
     * 海星类的子弹向 ±35.26°、±90°、180° 五个方向斜射，五向增幅、反弹增伤、
     * 全能增幅对五个方向全部有效，所以这里只有一条不带方向的路线。
     * 猪猪料理机的背向子弹另有一套数值且能过火（吃平射），用 [SeaStarBackward]。
     */
    val SeaStarFiveWay: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.FiveWay)),
    )

    /**
     * 五向扇形 + 中路过火（星星兔）：中路同时吃五向与平射，侧路只吃五向。
     *
     * 类海星类/扇形类的子弹向 0°、±22.5°、±45° 五个方向射出；中路是水平直线，
     * 能过火，所以这一路同时带五向与平射。海星类里只有星星兔的拐卡名单同时写了
     * 「平射增幅卡」与「五向增幅卡」，所以单独列一项，不并进 [SeaStarFiveWay]。
     */
    val SeaStarFanFire: List<AttackRoute> = listOf(
        AttackRoute(
            label = "中路",
            categories = setOf(AmplifierCategory.FiveWay, AmplifierCategory.Straight),
        ),
        AttackRoute(label = "侧路", categories = setOf(AmplifierCategory.FiveWay)),
    )

    /**
     * 八方向 + 中路过火（融合卡火影怪味鱿鱼）：中路同时吃五向与平射，其余方向只吃五向。
     *
     * 火影怪味鱿鱼的子弹向 0°、±30°、±60°、±90°、±135°、180° 十个方向射出；
     * 拐卡名单同时写了「平射增幅卡」与「五向增幅卡」，但附加说明写明
     * 只有深度融合后中路子弹能过火——平射增幅按「子弹走直线能过火」判定，
     * 只点亮中路这一路，其余方向只吃五向增幅。与 [SeaStarFanFire] 同构、方向集合不同；
     * 本体怪味鱿鱼的名单里没有平射，仍用 [SeaStarFiveWay] 不分方向。
     */
    val SeaStarMiddleFire: List<AttackRoute> = listOf(
        AttackRoute(
            label = "中路",
            categories = setOf(AmplifierCategory.FiveWay, AmplifierCategory.Straight),
        ),
        AttackRoute(label = "其他方向", categories = setOf(AmplifierCategory.FiveWay)),
    )

    /**
     * 五向分背向（猪猪料理机）：其他方向与背向各一行攻击力，两行各配一路。
     *
     * 背向子弹在正后方 180° 射出，能过火——也就是吃平射增幅，所以这一路带上
     * 五向与平射；其他方向只吃五向。背向还不吃食神谱加成（[AttackRoute.noCookery]），
     * 其他加成照常。两路靠 [AttackRoute.rows] 绑到各自的行上（「其他方向」「后方向」）。
     */
    val SeaStarBackward: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.FiveWay),
            rows = setOf("其他方向"),
        ),
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.FiveWay, AmplifierCategory.Straight),
            rows = setOf("后方向"),
            noCookery = true,
        ),
    )

    /**
     * 固定轨迹（类海星类/旋涡类的元宝饺子鼎 + 直线射击类/A型穿透类（不可过火，不可反弹）/
     * C.固定轨迹类的 6 张卡：迷你披萨炉 / 灯影花糕 / 鲁班神使 / 神农氏神使 / 赖皮蛇 / 炎凰马 +
     * 炸弹I类/持续型/C.固定轨迹类的 2 张卡：啵啵跳跳糖 / 奇门马）：
     * 子弹 / 召唤物沿固定轨迹飞行，或跳跳糖 / 阵法固定在轨迹格上持续攻击。
     *
     * 固定轨迹是名单类增幅，按「子弹沿固定轨迹飞行」整类生效，
     * 与平射 / 投掷这些按弹道判定的子弹类增幅无关；不分方向，一路通吃。
     * A 型穿透类 6 张与持续型 C 小类 2 张卡的 拐卡名单都是「固定轨迹增幅卡」，全部形态都能增幅
     * （音盒马 / 浮生茶 / 阿斯特神使，见 `fixedPathSlot`），另挂全能槽（战旗马）；
     * A 型穿透类不可过火、不可反弹，持续型的跳跳糖 / 阵法同样不会被反弹，
     * 元宝饺子鼎的子弹也不会被反弹，[AttackRoute.rebound] 一律关闭，卡数据里都不挂反弹槽。
     */
    val FixedPath: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.FixedPath), rebound = false),
    )

    /**
     * 直线喷射（喷壶类/咖啡喷壶类）：向前、向上 / 下或前方一片区域喷出穿透气体 / 火焰。
     *
     * 喷射物不是子弹，更不是抛物线投掷物：不吃平射 / 投掷这些子弹类增幅。
     * 拐卡名单是「喷壶增幅卡」——魔杖蛇只增幅落在自己所在行的喷射子弹、
     * 塔拉萨神使按形态覆盖周围或全屏；详情页不区分行列，整卡按喷壶增幅（名单类）计算。
     * 喷射物不会被反弹，卡数据里不挂反弹槽。
     */
    val SprayLine: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Spray)),
    )

    /**
     * 纯对空炮弹（专业防空/纯对空类）：炮弹自动索敌、只打空中鼠军。
     *
     * 糖葫芦炮弹 / 跳跳鸡 / 防空喵的炮弹不在任何子弹类或名单类增幅的名单里
     * （拐卡名单全是「无」），这一路吃不到任何外部倍率；食神谱（冰糖葫芦
     * 攻击力提升15%）、图鉴（跳跳鸡5%）、真爱结晶与全能增幅照常生效。
     * 纯对空类不支持反弹，卡数据里不挂反弹槽。
     */
    val AntiAir: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet()),
    )

    /**
     * 纯对空追踪弹（赫丘利神使）：子弹追踪空中鼠军，吃追踪增幅（名单类）。
     *
     * 名单里只有宴飨女神（塔利亚神使的四转 / 终转形态，见 `antiAirTrackingSlot`），
     * 精灵龙不增幅专业防空卡；赫丘利神使自己也只有终转形态的子弹在名单里。
     * 三条攻击力行各配一路：不转（四转沿用三转单发）与三转走无外部倍率的纯对空路线，
     * 只有「终转攻击力」一行带追踪增幅——塔利亚的倍率不会乘进不转 / 三转的增幅列。
     */
    val AntiAirTracking: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet(), rows = setOf("不转攻击力")),
        AttackRoute(label = "", categories = emptySet(), rows = setOf("三转攻击力")),
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Tracking),
            rows = setOf("终转攻击力"),
        ),
    )

    /**
     * 陆空兼备 A 小类（香肠 / 热狗大炮 / 爱心便当 / 梦幻多拿滋 / 弹簧虎 / 泡泡龙）：
     * 对空对地都是直线炮弹，优先对空、对地不过火，但炮弹不在任何子弹类或名单类
     * 增幅的名单里（拐卡名单全是「无」），这一路吃不到任何外部倍率；
     * 食神谱、真爱结晶、金卡援护与全能增幅照常生效。陆空兼备类不支持反弹，
     * 卡数据里不挂反弹槽。
     */
    val GroundAir: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet()),
    )

    /**
     * 陆空兼备 A 小类的追踪名单卡（埃罗斯神使）：同样是对空对地直线炮弹，
     * 但 拐卡名单写了「宴飨女神·塔利亚」，全形态的子弹都在追踪增幅的名单里。
     *
     * 与 [AntiAirTracking] 的区别：赫丘利神使只有终转形态的子弹在名单里，
     * 要按形态分行配路；埃罗斯神使的不转 / 三转 / 四转 / 终转全部吃增幅，
     * 所以只出一条不分行的路线，塔利亚四转 / 终转的倍率乘进每一行的增幅攻击力列
     * （形态限制在 `antiAirTrackingSlot`）。
     */
    val GroundAirTracking: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Tracking)),
    )

    /**
     * 陆空兼备 B 小类（耗油双菇）：对空对地都是直线炮弹，空地同级、对地可过火。
     *
     * 拐卡名单是「平射增幅卡」，对地 / 对空两行子弹都沿直线飞行、能过火，
     * 两行都吃平射增幅（[AmplifierCategory.Straight]）。陆空兼备类不支持反弹，
     * 卡数据里不挂反弹槽。融合卡热狗耗油双菇的对空子弹来自热狗大炮（名单是「无」），
     * 只有对地行吃平射，用 [GroundStraightOnly]。
     */
    val GroundAirStraight: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = setOf(AmplifierCategory.Straight)),
    )

    /**
     * 陆空兼备 B 小类且只有对地过火（热狗耗油双菇）：两行各配一路。
     *
     * 对地子弹来自耗油双菇——沿直线飞行、能过火，吃平射增幅；
     * 对空子弹来自热狗大炮（A 小类）——拐卡名单是「无」，吃不到任何外部倍率。
     * 所以只有「对地攻击力」行吃平射增幅，「对空攻击力」行只吃内部四段与全能增幅。
     */
    val GroundStraightOnly: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Straight),
            rows = setOf("对地攻击力"),
        ),
        AttackRoute(label = "", categories = emptySet(), rows = setOf("对空攻击力")),
    )

    /**
     * 直接攻击对方区域（竞技类）：卡片不对着场地发子弹，而是直接打对面的格子。
     *
     * 没有子弹飞行过程，任何子弹类 / 名单类增幅都不作用于它，[AttackRoute.categories]
     * 为空；食神谱、图鉴、结晶这些落在内部四段的加成照常生效——烧鸡的「劲爆鸡米花」
     * 攻击力提升 10% 就乘在这一路的基础攻击力上。
     */
    val ArenaStrike: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet()),
    )

    /**
     * 连携类（结界马）：与同伴连成结界攻击内部老鼠，没有子弹飞行过程。
     *
     * 拐卡名单是「无」，吃不到任何子弹类 / 名单类增幅，[AttackRoute.categories]
     * 为空；食神谱、图鉴、结晶这些落在内部四段的加成照常生效，另挂全能槽（战旗马）。
     * 同组的雷电长棍面包与三指兔只有攻击间隔星级表、伤害是固定 900 灰烬伤害，
     * 不做攻击力计算、不挂拐槽。
     */
    val LinkStrike: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet()),
    )

    /**
     * 近战类（A.拳击类 / B.鱼刺类（无法被啃食））：贴近身前拍击或刺破路过的老鼠，
     * 没有子弹飞行过程。
     *
     * 七张卡（普通卡新疆拉面 / 丸子厨师 / 鱼刺 / 钢鱼刺 / 糖渍刺梨 + 生肖卡功夫汪 / 拳皇马）
     * 的 拐卡名单全是「无」，吃不到任何名单类 / 子弹类增幅，[AttackRoute.categories]
     * 为空；食神谱、图鉴、结晶这些落在内部四段的加成照常生效，另挂全能槽（战旗马）。
     * 糖渍刺梨的食神谱「营地炖肉」是冷却时间减少 3 秒；功夫汪的图鉴冷却时间减少 2 秒，
     * 两者都只参与冷却计算，不进攻击力。
     */
    val MeleeStrike: List<AttackRoute> = listOf(
        AttackRoute(label = "", categories = emptySet()),
    )

    /**
     * 衍生类 1（蜂蜜史莱姆）：两条攻击力行分别对应本体与召唤物，各吃一种子弹类增幅。
     *
     * 蜂蜜史莱姆向前投射蜂蜜子弹（3×3十字溅射同样吃投掷增幅），走投掷增幅，
     * 投掷物不会被反弹（[AttackRoute.rebound] 关闭）；
     * 狂暴小史莱姆是平射子弹，走平射增幅，能被反弹并吃反弹增伤。
     * 两行各配一路，只命中自己那一路的行（[AttackRoute.rows]），没有错配的交叉列。
     */
    val HoneySlime: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Throw),
            rows = setOf("蜂蜜史莱姆攻击力"),
            rebound = false,
        ),
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Straight),
            rows = setOf("狂暴小史莱姆攻击力"),
        ),
    )

    /**
     * 衍生类 2（糖人马）：两条攻击力行分别对应本体与召唤物，各吃一种子弹类增幅；
     * 且只有本体糖弹能被反弹。
     *
     * 糖人马向前/向后发射糖弹（附带穿透），走平射增幅，能被反弹并吃反弹增伤；
     * 小糖马是投掷攻击，走投掷增幅，投掷物不会被反弹（[AttackRoute.rebound] 关闭）。
     */
    val CandyHorse: List<AttackRoute> = listOf(
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Straight),
            rows = setOf("糖人马攻击力"),
        ),
        AttackRoute(
            label = "",
            categories = setOf(AmplifierCategory.Throw),
            rows = setOf("小糖马攻击力"),
            rebound = false,
        ),
    )
}

/**
 * 攻击力表的一列：一列就是一条曲线（某一行攻击力、某一路的增幅攻击力），
 * 19 个星级各一格，缺数据的星级留空串（表里画「—」）。
 *
 * 表头拆成两段：[title] 固定写「增幅攻击力」，[detail] 写限定这一列的范围
 * （「不转·水平」这类形态 + 方向）；既没有形态前缀也没有方向时 [detail] 为空串。
 * 手机竖屏分两行写、列宽只按较长的那一行量，不会被整串长标题撑开；
 * PAD 布局再拼回一行「增幅攻击力（不转·水平）」。
 *
 * [amplified] 表示这一路有没有吃到任何一段增益，决定这一列要不要换强调色：
 * 平射增幅只点亮「水平」那一路，其余方向仍是常规色。
 */
internal class AttackSeries(
    /** 表头第一行：固定是「增幅攻击力」。 */
    val title: String,
    /** 表头第二行：形态与方向（「不转·水平」）；没有限定条件时为空串。 */
    val detail: String,
    val values: List<String>,
    val amplified: Boolean,
)

/**
 * 攻击力计算的全部输入。
 *
 * [bonus] 是食神谱 / 图鉴算出的倍率（体力、冷却也在这里，星级表与技能表各自取用）；
 * [tierBonus] / [tierBonusRows] 是融合卡品阶表里的品阶附加攻击力（雪芭煮蛋器灵魂融合走
 * [tierBonus]，热狗耗油双菇的对地 / 对空分行附加与机枪咖啡杯、仙人球海星刺身的单行附加走
 * [tierBonusRows]）；
 * [crystal] 与 [goldenSupport] 是售后服务里真爱结晶与金卡援护选出来的两段；
 * [weaponGem] 是售后服务里房主 / 房客副武器增伤宝石连乘出来的倍率（乘在总攻击力上）；
 * [amplifiers] 是拐小节选出来的拐卡数值，按类别索引；[carry] 是国王体内小笼包的总攻击力。
 */
internal class AttackInputs(
    val bonus: CalculationBonus,
    /**
     * 品阶附加攻击力：先加到基础攻击力上，再乘食神谱 / 结晶 / 图鉴；0 表示没开。
     *
     * 只有融合卡才有这一段，取值见 [CardFusion.attackAt]；作用于所有攻击力行
     * （雪芭煮蛋器的灵魂融合附加）。按行区分的附加见 [tierBonusRows]。
     */
    val tierBonus: Double = 0.0,
    /**
     * 按攻击力行的品阶附加攻击力（行标签 → 附加量）：热狗耗油双菇的对地 / 对空附加各加在
     * 对应行上，机枪咖啡杯与仙人球海星刺身的单行附加挂在「攻击力」行上；取值见
     * [CardFusion.primaryAttackAt]。
     *
     * 某行在这里没有附加时回退到 [tierBonus]。
     */
    val tierBonusRows: Map<String, Double> = emptyMap(),
    /** 真爱结晶的攻击力倍率；1.0 表示没开或没有攻击型结晶。 */
    val crystal: Double = 1.0,
    /** 金卡援护的固定加值；只有金卡有这一项。 */
    val goldenSupport: Double = 0.0,
    /**
     * 副武器增伤宝石倍率：房主与房客各自携带的增伤宝石逐颗按 (1 + 增幅) 连乘后的合并倍率
     * （先房主、后房客，倍乘关系）；1.0 表示没选副武器或没有携带增伤宝石。
     *
     * 与金卡援护同一层：乘在总攻击力上（金卡援护之后、外层增幅之前），只向下取整一次。
     */
    val weaponGem: Double = 1.0,
    val amplifiers: Map<AmplifierCategory, Double> = emptyMap(),
    /**
     * 承载的附加攻击力：被承载卡自己的总攻击力，在增幅攻击力之后整体加上；0 表示没开。
     *
     * 它不参与任何拐的乘算——（三向）小笼包直接放在国王体内，吃不到外面的拐卡增幅。
     */
    val carry: Int = 0,
    /**
     * 攻击卡自己的档位增幅开关（里格神使的四转/终转叠加、赫斯提亚神使的终转叠加、雪球兔的一转叠加）；
     * 默认关。
     *
     * 打开后 [DefenseCard.attackSeries] 补出的那一列（列头写 [DefenseCard.crossRowBoost]
     * 的 attackLabel，「四转/终转」/「终转」/「一转」）乘上 attackMultiplier 再走公式；
     * 这一列常驻（基础取 baseRow），关着时与基础列的数值一致。
     * 拐卡的档位增幅不是这一项，存在槽位选择里。
     */
    val crossRowBoost: Boolean = false,
    /**
     * 叠加增幅的基础攻击力系数（元气牛）：1.0 表示场上只有 1 只或没有这一节。
     *
     * 取值见 [CardStackAmplify.scaleAt]：场上每多 1 只同类卡 +10%，11 只时封顶 ×2。
     * 它与品阶附加同一层，直接乘在基础攻击力上（先乘系数再加品阶附加），
     * 星级表攻击力行与增幅攻击力列都跟着变。自身叠加走开关的卡（[crossRowBoost]）
     * 不经过这里。
     */
    val stackScale: Double = 1.0,
) {
    /**
     * 内部四段里除了食神谱以外的增益、品阶附加、副武器宝石与承载里有没有任何一项生效。
     *
     * 不吃食神谱的行（猪猪料理机后方子弹）用它判断强调色：只开食神谱时那一列不变、不点亮。
     */
    fun hasBaseBoostExceptCookery(): Boolean =
        bonus.collectionAttack != 1.0 || crystal != 1.0 ||
            goldenSupport != 0.0 || weaponGem != 1.0 || tierBonus != 0.0 ||
            tierBonusRows.values.any { it != 0.0 } || carry != 0 || stackScale != 1.0

    /** 内部四段（食神谱 / 结晶 / 图鉴 / 金卡援护）、副武器宝石、品阶附加与承载里有没有任何一项生效。 */
    fun hasBaseBoost(): Boolean =
        hasBaseBoostExceptCookery() || bonus.cookeryAttack != 1.0
}

/** 增幅攻击力列表头的第一行；形态与方向写进第二行，不拼在这一串里。 */
private const val AmplifiedAttackLabel = "增幅攻击力"

/** 没有数据的星级留空串，由表格画成「—」。 */
private const val AttackMissing = ""

/**
 * 「各种数据」里攻击力部分的全部列，直接接在星级表的后面。
 *
 * 每条攻击力行（不转 / 一转 / 二转）按 [DefenseCard.attackRoutes] 逐路算一条
 * 「增幅攻击力」：内部四段倍率（食神谱 / 结晶 / 图鉴 / 金卡援护）走完，再乘这一路的
 * 名单类 / 子弹类增幅、加反弹增伤、叠全能增幅。不单列中间的总攻击力——它不是玩家
 * 真正打出去的数值，留在表里只会多一列噪声。
 *
 * 内部公式的两段（食神谱 / 图鉴）来自 [AttackInputs.bonus]，真爱结晶与金卡援护
 * 分别来自 [AttackInputs.crystal]、[AttackInputs.goldenSupport]，与游戏内两段式公式一致。
 * 标了 [AttackRoute.noCookery] 的路线（猪猪料理机后方子弹）跳过食神谱那一段，其余照常。
 *
 * 表头不拼成一长串：形态与方向放进 [AttackSeries.detail]，由表格决定分两行还是括号一行。
 *
 * 攻击卡自己的叠加（里格神使的四转/终转、赫斯提亚神使的终转、雪球兔的一转）不在星级表里加行——
 * 叠加生效形态的增幅前攻击力与基础行相同；在基础行（里格 / 赫斯提亚是「三转攻击力」，
 * 雪球兔是「攻击力」）的正常增幅列之后补一列「四转/终转」/「终转」/「一转」常驻，
 * 单行卡的基础列列头写「不转」，与补出的「一转」列成对；
 * 售后服务打开叠加增幅开关后，只给这一列乘上倍率。
 * 拐卡的叠满倍率行（欧若拉 / 弗雷 / 塔利亚）只供长按售后服务取倍率，
 * 不在自己的星级表里出列。
 * 叠加增幅滑杆（元气牛）整张卡吃系数，星级表攻击力行与增幅攻击力列都变。
 */
internal fun DefenseCard.attackSeries(inputs: AttackInputs): List<AttackSeries> {
    // 块与行两级 kind 都要是攻击力：块里的辅助行（哈迪斯的蓝子弹，只有正常子弹 20% 的攻击力）
    // 归入 Other 只作展示，不出增幅攻击力列，也不参与任何加成计算。
    val rows = blocks.filter { it.kind == StatKind.Attack }.flatMap { block ->
        block.rows.filter { it.kind == StatKind.Attack }
    }
    if (rows.isEmpty() || attackRoutes.isEmpty()) return emptyList()
    // 拐卡的叠满行（欧若拉 / 弗雷 / 塔利亚的「终转×1.4」这类）只供 amplifierValue
    // 按开关取倍率，在自己的详情页星级表里始终不出列：叠满值需要场上真有同类卡，
    // 与底倍率行并排展示会把没有同类的场景误导成已叠加。
    val boostRow = crossRowBoost?.boostedRow
    // 攻击卡自己的叠加增幅（里格神使 / 赫斯提亚神使 / 雪球兔）：叠加生效形态的增幅前攻击力
    // 与 baseRow 相同，所以不加行，只在基础行的正常增幅列之后补一列 attackLabel；
    // 开关打开时这一列乘 attackMultiplier，关着时与基础列的数值一致。
    val selfBoost = crossRowBoost?.let { boost ->
        val multiplier = boost.attackMultiplier ?: return@let null
        val baseRow = boost.baseRow ?: return@let null
        val label = boost.attackLabel ?: return@let null
        Triple(baseRow, label, multiplier)
    }
    return buildList {
        rows.forEach { row ->
            if (boostRow != null && row.label == boostRow) return@forEach
            // 只带自己那一路：空 rows 的路线作用于所有行，带 rows 的路线只作用于命中行
            // （猪猪料理机的其他方向 / 背向两行各配一路，不出错配的交叉列）。
            val rowRoutes = attackRoutes.filter { it.rows.isEmpty() || row.label in it.rows }
            require(rowRoutes.isNotEmpty()) { "攻击力行「${row.label}」没有匹配的攻击路线" }
            // 品阶附加攻击力按行取：单行 / 分行附加（热狗耗油双菇、机枪咖啡杯、仙人球海星刺身）优先，没有时用不分行的灵魂附加。
            val rowTierBonus = inputs.tierBonusRows[row.label] ?: inputs.tierBonus
            // 多条攻击力行时，表头第二行带上形态前缀；只有一行时不带。
            val form = row.label.removeSuffix(StatKind.Attack.label)
            // 单行攻击卡另有自身叠加时（雪球兔），这一行就是不转：基础列列头补「不转」，
            // 与补出的「一转」列成对。
            val baseForm = if (form.isEmpty() && selfBoost != null && row.label == selfBoost.first) {
                "不转"
            } else {
                form
            }
            rowRoutes.forEach { route ->
                val outer = inputs.amplifiers.outerFactors(route)
                // 不吃食神谱的路线（猪猪料理机后方子弹）跳过食神谱那一段，其余增益照常。
                val cookery = if (route.noCookery) 1.0 else inputs.bonus.cookeryAttack
                val values = List(StarLevel.Count) { index ->
                    baseAt(row, index)?.let { attackFinal(it, inputs, outer, cookery, rowTierBonus) }
                }
                add(
                    AttackSeries(
                        title = AmplifiedAttackLabel,
                        // 形态与方向用「·」连起来：两者都有时是「不转·水平」，只有一项时只写这一项。
                        detail = listOfNotNull(
                            baseForm.ifEmpty { null },
                            route.label.ifEmpty { null },
                        ).joinToString("·"),
                        values = values.map { it?.toString() ?: AttackMissing },
                        // 这一路真的吃到增益才换强调色：平射增幅只点亮水平那一路；
                        // 不吃食神谱的列也不因只开食神谱而点亮。
                        amplified = (if (route.noCookery) {
                            inputs.hasBaseBoostExceptCookery()
                        } else {
                            inputs.hasBaseBoost()
                        }) || outer.boosted,
                    ),
                )
            }
            // 叠加增幅列：基础取 baseRow，列头写 attackLabel；开关打开时乘上叠满倍率。
            if (selfBoost != null && row.label == selfBoost.first) {
                val factor = if (inputs.crossRowBoost) selfBoost.third else 1.0
                rowRoutes.forEach { route ->
                    val outer = inputs.amplifiers.outerFactors(route)
                    val cookery = if (route.noCookery) 1.0 else inputs.bonus.cookeryAttack
                    val values = List(StarLevel.Count) { index ->
                        baseAt(row, index)?.let { attackFinal(it * factor, inputs, outer, cookery, rowTierBonus) }
                    }
                    add(
                        AttackSeries(
                            title = AmplifiedAttackLabel,
                            detail = listOfNotNull(
                                selfBoost.second,
                                route.label.ifEmpty { null },
                            ).joinToString("·"),
                            values = values.map { it?.toString() ?: AttackMissing },
                            // 开关打开时这一列乘了叠满倍率，直接点亮；关着时与基础列同口径。
                            amplified = inputs.crossRowBoost ||
                                (if (route.noCookery) {
                                    inputs.hasBaseBoostExceptCookery()
                                } else {
                                    inputs.hasBaseBoost()
                                }) ||
                                outer.boosted,
                        ),
                    )
                }
            }
        }
    }
}

/**
 * 固定形态攻击力的增幅结果（目前只有导弹蛇）：按 [DefenseCard.fixedAttack] 的形态顺序，
 * 用这张卡第一条攻击路线按 [inputs] 逐形态算一遍 [attackFinal]（与 [attackSeries]
 * 同一套公式与同一份输入）。
 *
 * 固定形态攻击力的卡星级表不列攻击力行，[attackSeries] 不出增幅列；这份结果只给
 * 详情页与导出图人话解释里的「攻击力」条目用（见 traitDisplayContent），
 * 没有开任何增益时与基础值一致。
 * 没有 [DefenseCard.fixedAttack] 或没有攻击路线时返回 null。
 */
internal fun DefenseCard.amplifiedFixedAttack(inputs: AttackInputs): List<Int>? {
    val bases = fixedAttack ?: return null
    val route = attackRoutes.firstOrNull() ?: return null
    val outer = inputs.amplifiers.outerFactors(route)
    // 与 attackSeries 同一口径：不吃食神谱的路线跳过食神谱那一段。
    val cookery = if (route.noCookery) 1.0 else inputs.bonus.cookeryAttack
    return bases.map { base -> attackFinal(base, inputs, outer, cookery, inputs.tierBonus) }
}

/** 这一行在第 [index] 星的原始攻击力；缺格返回 null。 */
private fun baseAt(row: StatRow, index: Int): Double? =
    (row.values.getOrNull(index) as? StatValue.Num)?.value

/**
 * 增幅攻击力：内部算出总攻击力（基础攻击力 × 自身叠加系数 + 品阶附加，乘内部三段、加金卡援护、
 * 乘副武器宝石倍率），再乘这一路的名单类 / 子弹类增幅、加反弹增伤、叠全能增幅，
 * 最后加上国王承载的小笼包攻击力。
 *
 * [cookery] 一般是食神谱的攻击力倍率；不吃食神谱的路线由调用方传 1.0。
 * [tierBonus] 是这一行的品阶附加攻击力（分行附加优先，回退到不分行的那一份）。
 * 自身叠加系数（[stackScale]）默认为 [AttackInputs.stackScale]（元气牛滑杆）；
 * 攻击卡的档位增幅开关（里格 / 赫斯提亚 / 雪球兔）不进这里——调用方先把倍率乘进 base。
 * 承载加在每一路的最后：子弹往哪个方向打，带的小笼包攻击力都一样，
 * 它也不参与外面的任何乘算。
 */
private fun attackFinal(
    base: Double,
    inputs: AttackInputs,
    outer: OuterFactors,
    cookery: Double,
    tierBonus: Double,
    stackScale: Double = inputs.stackScale,
): Int = computeAttack(
    AttackFactors(
        base = base * stackScale,
        tierBonus = tierBonus,
        cookery = cookery,
        crystal = inputs.crystal,
        collection = inputs.bonus.collectionAttack,
        goldenSupport = inputs.goldenSupport,
        weaponGem = inputs.weaponGem,
        listAmplifier = outer.listAmplifier,
        rebound = outer.rebound,
        bulletAmplifier = outer.bulletAmplifier,
        universal = outer.universal,
    ),
).final + inputs.carry

/**
 * 融合卡标了 [StatRow.fusionAttack] 的攻击力行（脆心死神大炮的「物理伤害」行）的最终攻击力。
 *
 * 这一行没有攻击路线，不吃名单类 / 子弹类 / 反弹，但品阶选中的不分行附加攻击力照样按完整
 * 攻击力公式算一遍：附加攻击力先进总攻击力（基础攻击力为 0），再乘食神谱 / 真爱结晶 /
 * 图鉴、加金卡援护，最后叠上战旗马这类全能增幅（落在 [inputs] 里）。
 * 附加攻击力为 0 时直接返回 0，只开结晶或战旗马不会凭空算出数值。
 */
internal fun fusionAttackFinal(bonus: Double, inputs: AttackInputs): Double {
    if (bonus == 0.0) return 0.0
    // 没有攻击路线：名单类 / 子弹类 / 反弹全不生效，外层只留全能增幅（战旗马）。
    val outer = inputs.amplifiers.outerFactors(
        AttackRoute(label = "", categories = emptySet(), rebound = false),
    )
    return attackFinal(
        base = 0.0,
        inputs = inputs,
        outer = outer,
        cookery = inputs.bonus.cookeryAttack,
        tierBonus = bonus,
    ).toDouble()
}

/**
 * 品阶表攻击力行（[StatRow.fusionTierAttack]）按完整攻击力公式算出来的最终值（火炉菠萝面包）。
 *
 * 这一行自己的原始品阶值就是品阶附加攻击力，直接进 [AttackFactors.tierBonus]（基础攻击力为 0），
 * 再按卡片的第一条攻击路线吃食神谱 / 结晶 / 图鉴 / 金卡援护与平射增幅 / 反弹增伤 / 全能增幅；
 * 每一档品阶各自用该格原始值算一遍，品阶表始终调用（这类卡没有品阶开关，售后服务不出品阶卡）。
 * 没有攻击路线时退回原始值。
 */
internal fun DefenseCard.fusionTierAttackFinal(raw: Double, inputs: AttackInputs): Double {
    val route = attackRoutes.firstOrNull() ?: return raw
    val outer = inputs.amplifiers.outerFactors(route)
    val cookery = if (route.noCookery) 1.0 else inputs.bonus.cookeryAttack
    return attackFinal(
        base = 0.0,
        inputs = inputs,
        outer = outer,
        cookery = cookery,
        tierBonus = raw,
    ).toDouble()
}

/** 一条路线的外层倍率。 */
private class OuterFactors(
    val listAmplifier: Double,
    val bulletAmplifier: Double,
    val universal: Double,
    val rebound: Double,
) {
    /** 这一路的名单类 / 子弹类 / 全能 / 反弹里有没有任何一项生效，决定这一列的强调色。 */
    val boosted: Boolean
        get() = listAmplifier != 1.0 || bulletAmplifier != 1.0 || universal != 0.0 || rebound != 0.0
}

/**
 * 把生效的拐折算成这一条路的外层倍率。
 *
 * 落在哪个乘位由 [AmplifierCategory.lane] 决定：名单类相乘、子弹类相乘、全能额外加一份、
 * 反弹是固定加值。路线吃不到的名单类 / 子弹类直接跳过；反弹只看路线能不能被反弹
 * （[AttackRoute.rebound]，蜂蜜史莱姆本体、糖人马的小糖马行走投掷路线不吃反弹），全能不看路线，每一路都加。
 */
private fun Map<AmplifierCategory, Double>.outerFactors(route: AttackRoute): OuterFactors {
    var list = 1.0
    var bullet = 1.0
    var universal = 0.0
    var rebound = 0.0
    forEach { (category, value) ->
        when (category.lane) {
            // 反弹是附在子弹上的固定加值，不分方向：能被反弹的路线都带这份附伤。
            AmplifierLane.Rebound -> if (route.rebound) rebound += value
            AmplifierLane.Roster -> if (category in route.categories) list *= value
            AmplifierLane.Bullet -> if (category in route.categories) bullet *= value
            // 全能增幅的数值就是附加比例（战旗马 0.76 即 +76%），在总攻击力之外再叠一份。
            AmplifierLane.Universal -> universal += value
        }
    }
    return OuterFactors(listAmplifier = list, bulletAmplifier = bullet, universal = universal, rebound = rebound)
}
