package com.careful.hyperfvm.compose.data.weaponGem

/**
 * 武器外显数据（变身外观 + 若干组动态图），按武器图 id 查。
 *
 * 变身外观：静态图取道具表 `card_desc.xml` 里对应的套装条目（x14d02610 等），
 * 图床 0x14 档 142×184 直接展示，每套男女各一件：
 * - 海神镖枪与 7 周年版共用魔影圣衣 0-5 / 6-9 / 10-15 星三档、魔影迅疾 0-15 星同一套；
 * - 宙斯神弩由天神之影控制，0-8 / 9-14 / 15 星三档；
 * - 星之神杖由星之焕 / 星之耀控制，两颗宝石各 0-8 / 9-14 / 15 星三档（道具表里叫
 *   星之焕变身1 / 2 / 3、星之耀变身1 / 2 / 3）。
 *
 * 动态图按分组（[WeaponAnimSection]）自上而下展示，不分男女；角色名都是 SWF 的 SymbolClass
 * 简单类名，动图由 CardAnimations 按 400% 比例渲染：
 * - 主武器的「子弹样式」来自《1.主武器.xlsx》的「子弹样式」行：
 *   - 海神镖枪（x14120300）：无宝石走 0x010001.swf 的 TakoyakiFollowShotMovie，五档走
 *     0xF00001.swf 的 AvatarStarFishFollow*TransShotMovie；
 *   - 海神镖枪-7周年版（x14120330）：无宝石走 0x010002.swf 的 Follow7ShotMovie，五档走
 *     0xF00001.swf 的 AvatarStarFish7Follow*TransShotMovie；
 *   - 宙斯神弩（x14111800）：由天神之影控制，无宝石与 0-5 星共用 OneShot（拆成两张卡展示），
 *     之后 6-9 / 10-11 / 12-13 / 14-15 各一档，都走 0xF00001.swf 的 ZeusCrossbow*ShotMovie；
 *   - 星之神杖（x14130200）：由星之闪控制，无宝石、0-5 / 6-10 / 11-14 / 15 各一档，
 *     都走 0xF00001.swf 的 AvatarStarStaff*ShotMovie。
 * - 副武器的外显数据表里没写，从游戏 AS 与特效 SWF 里找出来：
 *   - 诸神之盾（x14a10800）：「光球样式」3 档，由前 3 颗宝石（光能 / 撕裂 / 永恒之源）总等级
 *     0-23 / 24-29 / 30-45 控制（生命之源不参与），游戏里 a_3927 把底环（Bottom）与顶光（Top）
 *     两层特效叠在 60×64 格子里，这里按内容包围盒舞台换算相对位置叠加展示；两层在游戏里都是
 *     `BlendMode.ADD` 加色混合，这里给层标了 additive；「阵法外观」撕裂之源 / 永恒之源 / 生命之源
 *     各一档（均不分星级），走 0x030001.swf 的对应 SourceOf*SkillEffectMovie；
 *   - 主宰之盾（x14a10900）：「光球样式」神佑之眼 + 「阵法外观」神护之眼 / 神忌之眼（均不分档），
 *     都走 0x030001.swf 的 masterShield 特效符号（神圣之眼未收录）；
 *   - 荆棘玫瑰（x14a20400）：「子弹模型」荆棘之刺 0-8 / 9-12 / 13-15（走 0x030001.swf）；
 *     「阵法外观」玫瑰之护 / 玫瑰之心各 0-8 / 9-14 / 15 + 狡诈伪装 0-8 / 9-13 / 14-15
 *     （走 0x040001.swf 的 ThornRoseShield 特效符号）；
 *   - 国王披萨盾（x14a20200）：「阵法外观」泡椒宝石 0-14 星 3×3、15 星 5×5（走 0x030001.swf）。
 * - 超级武器的数据表只给外显档位字母（A/B/C…）没写对应符号，同样从游戏 AS（a_3927 的
 *   超级武器分支与 getLampGodAttackAppearanceByGemLev）与特效 SWF 里找出来；同画面的档位（如
 *   冥王战镰无宝石与 0-11 同为 OneShot）也按数据表逐档拆卡：
 *   - 影子猫拐杖（x14e01430）：影子宝石控制「器灵外观」4 档（无宝石 / 0-5 / 6-9 / 10）与子弹 2 档
 *     （无宝石 / 0-10），走 0xF00001.swf 的 ShadowMeow*AvatarMovie 与 AvatarSuperShadowMeow*ShotMovie；
 *   - 10 周年许愿精灵（x14e01530）：不分档，走 0xF00001.swf 的 SecretWishAvatarMovie 与
 *     AvatarSuperSecretWishShotMovie（精灵宝石只加眩晕 / 火苗，不切动画）；
 *   - 爆破专家（x14e01630）：器灵固定 ExplosivesOutsideAvaterMovie；子弹位置由爆破宝石分 4 条路径，
 *     共用 0xF00001.swf 的 AvatarSuperExplosivesShotMovie 一条 128 帧时间轴（每段 32 帧），
 *     按帧标签「路径N ~ 路径N+1」切片展示；
 *   - 16 周年蛋糕礼炮（x14e01830，0x040001.swf）：器灵固定 CakeSaluteAppearanceMovie；子弹样式
 *     礼炮宝石无宝石 / 0-10 / 11-14 / 15 四档，走 AvatarSuperCakeSalute*ShotMovie；
 *   - 死神镰刀（x14e00730，0xF00001.swf）：死神意志同一档同时切幻影与镰刀子弹，拆「器灵外观」
 *     「子弹样式」两节各 6 档（无宝石 / 0-5 / 6-9 / 10-11 / 12-13 / 14-15）；
 *   - 冥王战镰（x14e00930，0xF00001.swf）：亡灵强袭控制「器灵外观」3 档（无宝石与 0-11 / 12-13 / 14-15）
 *     与子弹 5 档（无宝石、0-5、9 / 6-8 / 10-11 / 12-13 / 14-15），亡灵裁决不切外观；
 *   - 阿拉丁神灯（x14e01730）：器灵合并灯神原力（0xF00001.swf）与灯神涅槃（0x040001.swf，
 *     装备时优先）各 0-8 / 9-14 / 15，无宝石同原力 0-8 单独一张卡；子弹样式灯神迷雾 5 档（0xF00001.swf）；
 *     灯神召唤的「子弹轨迹」只改起点 / 轨迹 / 发数，无独立动画，未收录。
 *
 * 目前收录了这十五把武器（四把主武器 + 四把副武器 + 七把超级武器）的外显，其余武器不显示「外观&子弹」版块。
 */
internal object WeaponAppearanceData {

    /** 魔影圣衣三档 + 魔影迅疾一档，按星级从低到高，两版共用。 */
    private val ShadowAppearanceSets: List<WeaponAppearanceSet> = listOf(
        WeaponAppearanceSet(
            name = "魔影圣衣",
            startStar = 0,
            endStar = 5,
            maleImage = "x14d02610",
            femaleImage = "x14d02620",
        ),
        WeaponAppearanceSet(
            name = "魔影圣衣",
            startStar = 6,
            endStar = 9,
            maleImage = "x14d02710",
            femaleImage = "x14d02720",
        ),
        WeaponAppearanceSet(
            name = "魔影圣衣",
            startStar = 10,
            endStar = 15,
            maleImage = "x14d02810",
            femaleImage = "x14d02820",
        ),
        WeaponAppearanceSet(
            name = "魔影迅疾",
            startStar = 0,
            endStar = 15,
            maleImage = "x14d05510",
            femaleImage = "x14d05520",
        ),
    )

    /** 动态图档位的文字：「宝石名（起-止）」，单星档只写一个星级。 */
    private fun gemStyleLabel(gem: String, startStar: Int, endStar: Int): String =
        "$gem（${starRangeText(startStar, endStar)}）"

    /** 没有范围 / 爆炸特效的纯弹体（海神镖枪无宝石、荆棘之刺）在画布里占比偏大，展示时单独缩小一档。 */
    private const val PlainBulletScale = 0.55f

    /** 海神镖枪的 6 种子弹样式。 */
    private val SeaTridentBullets: List<WeaponAnimStyle> = listOf(
        WeaponAnimStyle(
            label = "无宝石",
            swfId = "0x010001",
            rootSymbol = "TakoyakiFollowShotMovie",
            sizeScale = PlainBulletScale,
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 0, 5),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowFirstTransShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 6, 9),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowSecondTransShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 10, 11),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowThirdTransShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 12, 13),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowForthTransShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 14, 15),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowFifthTransShotMovie",
        ),
    )

    /** 海神镖枪-7周年版的 6 种子弹样式。 */
    private val SeaTridentSevenWeekBullets: List<WeaponAnimStyle> = listOf(
        WeaponAnimStyle(
            label = "无宝石",
            swfId = "0x010002",
            rootSymbol = "Follow7ShotMovie",
            sizeScale = PlainBulletScale,
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 0, 5),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowFirstTransShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 6, 9),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowSecondTransShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 10, 11),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowThirdTransShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 12, 13),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowForthTransShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("魔影圣衣", 14, 15),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowFifthTransShotMovie",
        ),
    )

    /** 宙斯神弩：天神之影三档，按星级从低到高；道具表里统一叫天神之影，靠 id 升序区分档位。 */
    private val ZeusAppearanceSets: List<WeaponAppearanceSet> = listOf(
        WeaponAppearanceSet(
            name = "天神之影",
            startStar = 0,
            endStar = 8,
            maleImage = "x14d07310",
            femaleImage = "x14d07320",
        ),
        WeaponAppearanceSet(
            name = "天神之影",
            startStar = 9,
            endStar = 14,
            maleImage = "x14d07410",
            femaleImage = "x14d07420",
        ),
        WeaponAppearanceSet(
            name = "天神之影",
            startStar = 15,
            endStar = 15,
            maleImage = "x14d07510",
            femaleImage = "x14d07520",
        ),
    )

    /** 宙斯神弩的 6 种子弹样式（由天神之影控制）：无宝石与 0-5 星同一个 OneShot，拆成两张卡。 */
    private val ZeusBullets: List<WeaponAnimStyle> = listOf(
        WeaponAnimStyle(
            label = "无宝石",
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowOneShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("天神之影", 0, 5),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowOneShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("天神之影", 6, 9),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowTwoShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("天神之影", 10, 11),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowThreeShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("天神之影", 12, 13),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowFourShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("天神之影", 14, 15),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowFiveShotMovie",
        ),
    )

    /** 星之神杖：星之焕 / 星之耀各三档（道具表里叫「…变身1 / 2 / 3」），按星级从低到高。 */
    private val StarStaffAppearanceSets: List<WeaponAppearanceSet> = listOf(
        WeaponAppearanceSet(
            name = "星之焕",
            startStar = 0,
            endStar = 8,
            maleImage = "x14d13810",
            femaleImage = "x14d13820",
        ),
        WeaponAppearanceSet(
            name = "星之焕",
            startStar = 9,
            endStar = 14,
            maleImage = "x14d13910",
            femaleImage = "x14d13920",
        ),
        WeaponAppearanceSet(
            name = "星之焕",
            startStar = 15,
            endStar = 15,
            maleImage = "x14d14010",
            femaleImage = "x14d14020",
        ),
        WeaponAppearanceSet(
            name = "星之耀",
            startStar = 0,
            endStar = 8,
            maleImage = "x14d17110",
            femaleImage = "x14d17120",
        ),
        WeaponAppearanceSet(
            name = "星之耀",
            startStar = 9,
            endStar = 14,
            maleImage = "x14d17210",
            femaleImage = "x14d17220",
        ),
        WeaponAppearanceSet(
            name = "星之耀",
            startStar = 15,
            endStar = 15,
            maleImage = "x14d17310",
            femaleImage = "x14d17320",
        ),
    )

    /** 星之神杖的 5 种子弹样式（由星之闪控制）。 */
    private val StarStaffBullets: List<WeaponAnimStyle> = listOf(
        WeaponAnimStyle(
            label = "无宝石",
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffFirstShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("星之闪", 0, 5),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffSecondShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("星之闪", 6, 10),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffThirdShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("星之闪", 11, 14),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffFourthShotMovie",
        ),
        WeaponAnimStyle(
            label = gemStyleLabel("星之闪", 15, 15),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffFiveShotMovie",
        ),
    )

    /**
     * 诸神之盾 3 档光球样式（0xF00001.swf）：集齐前 3 颗宝石（光能 / 撕裂 / 永恒之源）且
     * 总等级 0-23 / 24-29 / 30-45（生命之源不参与档位判断）。
     *
     * 游戏里由 a_3927 把底环（Bottom）与顶光（Top）两层特效叠在 60×64 的格子里
     * （bottom 贴底居中、top 偏高居中，均无缩放翻转）；这里按可见像素并集（内容包围盒）
     * 换算成公共舞台：stage 为两层并集大小，层坐标 / 尺寸都是 SWF 像素相对舞台左上角，
     * 卡片里与游戏内的相对位置一致。
     */
    private val GodsShieldOrbStyles: List<WeaponAnimStyle> = listOf(
        WeaponAnimStyle(
            label = "集齐前3个宝石\n且总等级为0-23",
            layers = listOf(
                WeaponAnimLayer(
                    swfId = "0xF00001",
                    rootSymbol = "GodsShieldBottomPrimaryEffectMovie",
                    left = 0f,
                    top = 33.5f,
                    width = 121f,
                    height = 25f,
                    additive = true,
                ),
                WeaponAnimLayer(
                    swfId = "0xF00001",
                    rootSymbol = "GodsShieldTopPrimaryEffectMovie",
                    left = 8f,
                    top = 0f,
                    width = 111f,
                    height = 46f,
                    additive = true,
                ),
            ),
            stageWidth = 121f,
            stageHeight = 58.5f,
        ),
        WeaponAnimStyle(
            label = "集齐前3个宝石\n且总等级为24-29",
            layers = listOf(
                WeaponAnimLayer(
                    swfId = "0xF00001",
                    rootSymbol = "GodsShieldBottomIntermediateEffectMovie",
                    left = 0f,
                    top = 33.5f,
                    width = 149f,
                    height = 30f,
                    additive = true,
                ),
                WeaponAnimLayer(
                    swfId = "0xF00001",
                    rootSymbol = "GodsShieldTopIntermediateEffectMovie",
                    left = 12.5f,
                    top = 0f,
                    width = 123f,
                    height = 57f,
                    additive = true,
                ),
            ),
            stageWidth = 149f,
            stageHeight = 63.5f,
        ),
        WeaponAnimStyle(
            label = "集齐前3个宝石\n且总等级为30-45",
            layers = listOf(
                WeaponAnimLayer(
                    swfId = "0xF00001",
                    rootSymbol = "GodsShieldBottomAdvancedEffectMovie",
                    left = 0f,
                    top = 42.5f,
                    width = 117f,
                    height = 24f,
                    additive = true,
                ),
                WeaponAnimLayer(
                    swfId = "0xF00001",
                    rootSymbol = "GodsShieldTopAdvancedEffectMovie",
                    left = 10f,
                    top = 0f,
                    width = 127f,
                    height = 60f,
                    additive = true,
                ),
            ),
            stageWidth = 137f,
            stageHeight = 66.5f,
        ),
    )

    /**
     * 诸神之盾的动态图分组：光球样式（3 档）+ 阵法外观（撕裂之源 / 永恒之源 / 生命之源，均不分星级）。
     */
    private val GodsShieldSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(title = "光球样式", styles = GodsShieldOrbStyles),
        WeaponAnimSection(
            title = "阵法外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "撕裂之源",
                    swfId = "0x030001",
                    rootSymbol = "SourceOfTearingSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = "永恒之源",
                    swfId = "0x030001",
                    rootSymbol = "SourceOfEternalSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = "生命之源",
                    swfId = "0x030001",
                    rootSymbol = "SourceOfLifeSkillEffectMovie",
                ),
            ),
        ),
    )

    /**
     * 主宰之盾：数据表没写外显，按游戏特效符号收录（均不分档）：
     * - 光球样式：神佑之眼；
     * - 阵法外观：神护之眼、神忌之眼（神圣之眼没有对应的特效符号，未收录）。
     */
    private val MasterShieldSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "光球样式",
            styles = listOf(
                WeaponAnimStyle(
                    label = "神佑之眼",
                    swfId = "0x030001",
                    rootSymbol = "GodBlessEyeSkillEffectMovie",
                ),
            ),
        ),
        WeaponAnimSection(
            title = "阵法外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "神护之眼",
                    swfId = "0x030001",
                    rootSymbol = "GodHuEyeSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = "神忌之眼",
                    swfId = "0x030001",
                    rootSymbol = "GodJiEyeSkillEffectMovie",
                ),
            ),
        ),
    )

    /**
     * 荆棘玫瑰的 2 组动态图（数据表只写了宝石，外观来自游戏特效符号）：
     * - 子弹模型（0x030001.swf）：荆棘之刺 0-8 / 9-12 / 13-15（15 级与 13-14 级同一颗子弹，合并展示），
     *   纯弹体在画布里占比偏大，按海神镖枪无宝石子弹同一比例缩小展示；
     * - 阵法外观（0x040001.swf）：玫瑰之护、玫瑰之心各 0-8 / 9-14 / 15，以及狡诈伪装 0-8 / 9-13 / 14-15
     *   （狡诈伪装的数据表行原文叫「外观&范围」，生成数据表时统一改称「阵法外观」，合并在这一节展示）。
     */
    private val ThornRoseSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "子弹模型",
            styles = listOf(
                WeaponAnimStyle(
                    label = gemStyleLabel("荆棘之刺", 0, 8),
                    swfId = "0x030001",
                    rootSymbol = "ThornThornsOneShotMovie",
                    sizeScale = PlainBulletScale,
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("荆棘之刺", 9, 12),
                    swfId = "0x030001",
                    rootSymbol = "ThornThornsTwoShotMovie",
                    sizeScale = PlainBulletScale,
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("荆棘之刺", 13, 15),
                    swfId = "0x030001",
                    rootSymbol = "ThornThornsThreeShotMovie",
                    sizeScale = PlainBulletScale,
                ),
            ),
        ),
        WeaponAnimSection(
            title = "阵法外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = gemStyleLabel("玫瑰之护", 0, 8),
                    swfId = "0x040001",
                    rootSymbol = "RosesProtectionOneSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("玫瑰之护", 9, 14),
                    swfId = "0x040001",
                    rootSymbol = "RosesProtectionTwoSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("玫瑰之护", 15, 15),
                    swfId = "0x040001",
                    rootSymbol = "RosesProtectionThreeSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("玫瑰之心", 0, 8),
                    swfId = "0x040001",
                    rootSymbol = "RosesHeartOneSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("玫瑰之心", 9, 14),
                    swfId = "0x040001",
                    rootSymbol = "RosesHeartTwoSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("玫瑰之心", 15, 15),
                    swfId = "0x040001",
                    rootSymbol = "RosesHeartThreeSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("狡诈伪装", 0, 8),
                    swfId = "0x040001",
                    rootSymbol = "CunningDisguiseOneSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("狡诈伪装", 9, 13),
                    swfId = "0x040001",
                    rootSymbol = "CunningDisguiseTwoSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("狡诈伪装", 14, 15),
                    swfId = "0x040001",
                    rootSymbol = "CunningDisguiseThreeSkillEffectMovie",
                ),
            ),
        ),
    )

    /**
     * 国王披萨盾：数据表没写外显，按游戏特效符号收录「阵法外观」（均走 0x030001.swf）：
     * 泡椒宝石 0-14 星 3×3 阵法、15 星 5×5 阵法（AS 里 `iAttackRange = m_iSkillDegree == 15 ? 2 : 1`，
     * 3×3 / 5×5 同时决定伤害范围、攻击 buff 范围与 ThreeRect / FiveRect 两个特效符号，故分两档展示）。
     */
    private val KingPizzaShieldSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "阵法外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = gemStyleLabel("泡椒宝石", 0, 14),
                    swfId = "0x030001",
                    rootSymbol = "PepperGemsThreeRectSkillEffectMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("泡椒宝石", 15, 15),
                    swfId = "0x030001",
                    rootSymbol = "PepperGemsFiveRectSkillEffectMovie",
                ),
            ),
        ),
    )

    /**
     * 影子猫拐杖（x14e01430，0xF00001.swf）：影子宝石（344199953）控制「器灵外观」与子弹：
     * - 器灵外观：无宝石 / 0-5 / 6-9 / 10 依次对应 ShadowMeow First / Second / Third / FourthAvatarMovie；
     * - 子弹样式：无宝石走 OneShotMovie，装备影子宝石（0-10）走 TwoShotMovie。
     */
    private val ShadowMeowSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "器灵外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "ShadowMeowFirstAvatarMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("影子宝石", 0, 5),
                    swfId = "0xF00001",
                    rootSymbol = "ShadowMeowSecondAvatarMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("影子宝石", 6, 9),
                    swfId = "0xF00001",
                    rootSymbol = "ShadowMeowThirdAvatarMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("影子宝石", 10, 10),
                    swfId = "0xF00001",
                    rootSymbol = "ShadowMeowFourthAvatarMovie",
                ),
            ),
        ),
        WeaponAnimSection(
            title = "子弹样式",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperShadowMeowOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("影子宝石", 0, 10),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperShadowMeowTwoShotMovie",
                ),
            ),
        ),
    )

    /**
     * 10 周年许愿精灵（x14e01530，0xF00001.swf）：数据表没写外观分档，游戏里精灵与子弹都只有
     * 一种样式（精灵宝石只影响眩晕概率与火苗单值，不切动画）：器灵 SecretWishAvatarMovie（许愿精灵）、
     * 子弹 AvatarSuperSecretWishShotMovie（穿透魔法；动画横向很长，分节标 wide 用双倍宽、双倍高的大卡展示）。
     */
    private val SecretWishSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "器灵外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "许愿精灵",
                    swfId = "0xF00001",
                    rootSymbol = "SecretWishAvatarMovie",
                ),
            ),
        ),
        WeaponAnimSection(
            title = "子弹样式",
            wide = true,
            styles = listOf(
                WeaponAnimStyle(
                    label = "穿透魔法",
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperSecretWishShotMovie",
                ),
            ),
        ),
    )

    /**
     * 爆破专家（x14e01630，0xF00001.swf）：
     * - 器灵外观不分档，固定为 ExplosivesOutsideAvaterMovie（武器说明里的暴力兔子）；
     * - 子弹位置由爆破宝石（344203537）控制：无宝石与 0-2 走路径1、3-9 走路径2、10-14 走路径3、
     *   15 走路径4。四条路径共用 AvatarSuperExplosivesShotMovie 一条 128 帧时间轴（每段 32 帧 =
     *   投掷 + 爆炸，标签「路径1」～「路径4爆炸」），按帧标签区间切片：路径1~路径2 / 路径2~路径3 /
     *   路径3~路径4 / 路径4~片尾。每段都是横向长动画，分节标 wide 用双倍宽、双倍高的大卡展示。
     */
    private val ExplosivesSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "器灵外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "暴力兔子",
                    swfId = "0xF00001",
                    rootSymbol = "ExplosivesOutsideAvaterMovie",
                ),
            ),
        ),
        WeaponAnimSection(
            title = "子弹位置",
            wide = true,
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperExplosivesShotMovie",
                    frameStartLabel = "路径1",
                    frameEndLabel = "路径2",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("爆破宝石", 0, 2),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperExplosivesShotMovie",
                    frameStartLabel = "路径1",
                    frameEndLabel = "路径2",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("爆破宝石", 3, 9),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperExplosivesShotMovie",
                    frameStartLabel = "路径2",
                    frameEndLabel = "路径3",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("爆破宝石", 10, 14),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperExplosivesShotMovie",
                    frameStartLabel = "路径3",
                    frameEndLabel = "路径4",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("爆破宝石", 15, 15),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperExplosivesShotMovie",
                    frameStartLabel = "路径4",
                ),
            ),
        ),
    )

    /**
     * 16 周年蛋糕礼炮（x14e01830，0x040001.swf）：
     * - 器灵外观不分档，固定为 CakeSaluteAppearanceMovie（武器说明里的蛋糕天使）；
     * - 子弹样式由礼炮宝石（344209169）控制（无宝石与 0-10 / 11-14 / 15 四档），依次走
     *   AvatarSuperCakeSalute / Blue / Gold / Red ShotMovie。
     */
    private val CakeSaluteSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "器灵外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "蛋糕天使",
                    swfId = "0x040001",
                    rootSymbol = "CakeSaluteAppearanceMovie",
                ),
            ),
        ),
        WeaponAnimSection(
            title = "子弹样式",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0x040001",
                    rootSymbol = "AvatarSuperCakeSaluteShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("礼炮宝石", 0, 10),
                    swfId = "0x040001",
                    rootSymbol = "AvatarSuperCakeSaluteBlueShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("礼炮宝石", 11, 14),
                    swfId = "0x040001",
                    rootSymbol = "AvatarSuperCakeSaluteGoldShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("礼炮宝石", 15, 15),
                    swfId = "0x040001",
                    rootSymbol = "AvatarSuperCakeSaluteRedShotMovie",
                ),
            ),
        ),
    )

    /**
     * 死神镰刀（x14e00730，0xF00001.swf）：数据表「外观&子弹」行由死神意志（344138000）控制，
     * 同一档位同时切换幻影器灵与镰刀子弹两套符号，共 6 档（无宝石 / 0-5 / 6-9 / 10-11 / 12-13 / 14-15）：
     * - 器灵外观：未装备（无宝石）走 AvatarSuperDeathGodShotMovie，其余依次走 AvatarSuperDeathGod One..FiveShotMovie；
     * - 子弹样式：无宝石走 AvatarSuperDeathScytheShotMovie，其余依次走 AvatarSuperDeathScythe One..FiveShotMovie。
     */
    private val DeathGodScytheSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "器灵外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathGodShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 0, 5),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathGodOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 6, 9),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathGodTwoShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 10, 11),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathGodThreeShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 12, 13),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathGodFourShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 14, 15),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathGodFiveShotMovie",
                ),
            ),
        ),
        WeaponAnimSection(
            title = "子弹样式",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathScytheShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 0, 5),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathScytheOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 6, 9),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathScytheTwoShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 10, 11),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathScytheThreeShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 12, 13),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathScytheFourShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("死神意志", 14, 15),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathScytheFiveShotMovie",
                ),
            ),
        ),
    )

    /**
     * 冥王战镰（x14e00930，0xF00001.swf）：亡灵强袭（344129553）控制「器灵外观」与子弹的两套符号，
     * 亡灵裁决只影响溅射伤害、不切外观：
     * - 器灵外观：无宝石与 0-11 走 AvatarSuperDogDeathGodOneShotMovie（符号内部再按等级切 state，
     *   不换符号），12-13 走 Two，14-15 走 Three；
     * - 子弹样式：无宝石、0-5、9 走 AvatarSuperDeathBulletOneShotMovie，6-8 走 Two，10-11 走 Three，
     *   12-13 走 Four，14-15 走 Five。
     */
    private val PlutoScytheSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "器灵外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDogDeathGodOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 0, 11),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDogDeathGodOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 12, 13),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDogDeathGodTwoShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 14, 15),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDogDeathGodThreeShotMovie",
                ),
            ),
        ),
        WeaponAnimSection(
            title = "子弹样式",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathBulletOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 0, 5),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathBulletOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 6, 8),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathBulletTwoShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 9, 9),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathBulletOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 10, 11),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathBulletThreeShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 12, 13),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathBulletFourShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("亡灵强袭", 14, 15),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperDeathBulletFiveShotMovie",
                ),
            ),
        ),
    )

    /**
     * 阿拉丁神灯（x14e01730）：
     * - 器灵外观（灯神涅槃优先于灯神原力，见 getLampGodAttackAppearanceByGemLev）：都未装备走 0xF00001.swf
     *   的 LampGodOneAppearanceMovie（同灯神原力 0-8）；装备灯神原力（344204817）按 0-8 / 9-14 / 15 走
     *   0xF00001.swf 的 LampGod One / Two / ThreedAppearanceMovie；装备灯神涅槃（344208401）按同样三档走
     *   0x040001.swf 的 LampGod Four / Five / SixAppearanceMovie（Threed 是 SWF 里的原拼写）；
     * - 子弹样式由灯神迷雾（344205585，0xF00001.swf）控制：无宝石与 0-5 / 6-10 / 11-14 / 15 依次走
     *   AvatarSuperLampGod One..FiveShotMovie；
     * - 灯神召唤的「子弹轨迹」只改起点 / 轨迹 / 发数，没有对应动画符号，未收录。
     */
    private val AladdinLampSections: List<WeaponAnimSection> = listOf(
        WeaponAnimSection(
            title = "器灵外观",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "LampGodOneAppearanceMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神原力", 0, 8),
                    swfId = "0xF00001",
                    rootSymbol = "LampGodOneAppearanceMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神原力", 9, 14),
                    swfId = "0xF00001",
                    rootSymbol = "LampGodTwoAppearanceMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神原力", 15, 15),
                    swfId = "0xF00001",
                    rootSymbol = "LampGodThreedAppearanceMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神涅槃", 0, 8),
                    swfId = "0x040001",
                    rootSymbol = "LampGodFourAppearanceMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神涅槃", 9, 14),
                    swfId = "0x040001",
                    rootSymbol = "LampGodFiveAppearanceMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神涅槃", 15, 15),
                    swfId = "0x040001",
                    rootSymbol = "LampGodSixAppearanceMovie",
                ),
            ),
        ),
        WeaponAnimSection(
            title = "子弹样式",
            styles = listOf(
                WeaponAnimStyle(
                    label = "无宝石",
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperLampGodOneShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神迷雾", 0, 5),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperLampGodTwoShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神迷雾", 6, 10),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperLampGodThreeShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神迷雾", 11, 14),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperLampGodFourShotMovie",
                ),
                WeaponAnimStyle(
                    label = gemStyleLabel("灯神迷雾", 15, 15),
                    swfId = "0xF00001",
                    rootSymbol = "AvatarSuperLampGodFiveShotMovie",
                ),
            ),
        ),
    )

    private val appearances: Map<String, WeaponAppearance> = mapOf(
        "x14120300" to WeaponAppearance(
            sets = ShadowAppearanceSets,
            sections = listOf(WeaponAnimSection("子弹样式", SeaTridentBullets)),
        ),
        "x14120330" to WeaponAppearance(
            sets = ShadowAppearanceSets,
            sections = listOf(WeaponAnimSection("子弹样式", SeaTridentSevenWeekBullets)),
        ),
        "x14111800" to WeaponAppearance(
            sets = ZeusAppearanceSets,
            sections = listOf(WeaponAnimSection("子弹样式", ZeusBullets)),
        ),
        "x14130200" to WeaponAppearance(
            sets = StarStaffAppearanceSets,
            sections = listOf(WeaponAnimSection("子弹样式", StarStaffBullets)),
        ),
        "x14a10800" to WeaponAppearance(sections = GodsShieldSections),
        "x14a10900" to WeaponAppearance(sections = MasterShieldSections),
        "x14a20200" to WeaponAppearance(sections = KingPizzaShieldSections),
        "x14a20400" to WeaponAppearance(sections = ThornRoseSections),
        "x14e00730" to WeaponAppearance(sections = DeathGodScytheSections),
        "x14e00930" to WeaponAppearance(sections = PlutoScytheSections),
        "x14e01430" to WeaponAppearance(sections = ShadowMeowSections),
        "x14e01530" to WeaponAppearance(sections = SecretWishSections),
        "x14e01630" to WeaponAppearance(sections = ExplosivesSections),
        "x14e01730" to WeaponAppearance(sections = AladdinLampSections),
        "x14e01830" to WeaponAppearance(sections = CakeSaluteSections),
    )

    /** 按武器图 id 找外显；没有外显数据的武器返回 null。 */
    fun appearanceOf(weaponImage: String): WeaponAppearance? = appearances[weaponImage]
}
