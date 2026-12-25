package com.careful.hyperfvm.compose.data.weaponGem

/**
 * 武器外显数据（变身外观 + 子弹样式），按武器图 id 查。
 *
 * 变身外观：静态图取道具表 `card_desc.xml` 里对应的套装条目（x14d02610 等），
 * 图床 0x14 档 142×184 直接展示，每套男女各一件：
 * - 海神镖枪与 7 周年版共用魔影圣衣 0-5 / 6-9 / 10-15 星三档、魔影迅疾 0-15 星同一套；
 * - 宙斯神弩由天神之影控制，0-8 / 9-14 / 15 星三档；
 * - 星之神杖由星之焕 / 星之耀控制，两颗宝石各 0-8 / 9-14 / 15 星三档（道具表里叫
 *   星之焕变身1 / 2 / 3、星之耀变身1 / 2 / 3）。
 *
 * 子弹样式：来自《1.主武器.xlsx》的「子弹样式」行，不分男女；角色名都是 SWF 的 SymbolClass
 * 简单类名，动图由 CardAnimations 按 400% 比例渲染：
 * - 海神镖枪（x14120300）：无宝石走 0x010001.swf 的 TakoyakiFollowShotMovie，五档走
 *   0xF00001.swf 的 AvatarStarFishFollow*TransShotMovie；
 * - 海神镖枪-7周年版（x14120330）：无宝石走 0x010002.swf 的 Follow7ShotMovie，五档走
 *   0xF00001.swf 的 AvatarStarFish7Follow*TransShotMovie；
 * - 宙斯神弩（x14111800）：由天神之影控制，无宝石与 0-5 星共用 OneShot（拆成两张卡展示），
 *   之后 6-9 / 10-11 / 12-13 / 14-15 各一档，都走 0xF00001.swf 的 ZeusCrossbow*ShotMovie；
 * - 星之神杖（x14130200）：由星之闪控制，无宝石、0-5 / 6-10 / 11-14 / 15 各一档，
 *   都走 0xF00001.swf 的 AvatarStarStaff*ShotMovie。
 *
 * 目前只有这四把武器有外显，其余武器不显示「外观&子弹」版块。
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

    /** 子弹样式的文字：「宝石名（起-止）」，单星档只写一个星级。 */
    private fun gemBulletLabel(gem: String, startStar: Int, endStar: Int): String =
        "$gem（${starRangeText(startStar, endStar)}）"

    /** 无宝石子弹没有爆炸特效，弹体在画布里占比偏大，展示时单独缩小一档。 */
    private const val NoGemBulletScale = 0.55f

    /** 海神镖枪的 6 种子弹样式。 */
    private val SeaTridentBullets: List<WeaponBulletStyle> = listOf(
        WeaponBulletStyle(
            label = "无宝石",
            swfId = "0x010001",
            rootSymbol = "TakoyakiFollowShotMovie",
            sizeScale = NoGemBulletScale,
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 0, 5),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowFirstTransShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 6, 9),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowSecondTransShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 10, 11),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowThirdTransShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 12, 13),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowForthTransShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 14, 15),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowFifthTransShotMovie",
        ),
    )

    /** 海神镖枪-7周年版的 6 种子弹样式。 */
    private val SeaTridentSevenWeekBullets: List<WeaponBulletStyle> = listOf(
        WeaponBulletStyle(
            label = "无宝石",
            swfId = "0x010002",
            rootSymbol = "Follow7ShotMovie",
            sizeScale = NoGemBulletScale,
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 0, 5),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowFirstTransShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 6, 9),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowSecondTransShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 10, 11),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowThirdTransShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 12, 13),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowForthTransShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("魔影圣衣", 14, 15),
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
    private val ZeusBullets: List<WeaponBulletStyle> = listOf(
        WeaponBulletStyle(
            label = "无宝石",
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowOneShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("天神之影", 0, 5),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowOneShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("天神之影", 6, 9),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowTwoShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("天神之影", 10, 11),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowThreeShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("天神之影", 12, 13),
            swfId = "0xF00001",
            rootSymbol = "ZeusCrossbowFourShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("天神之影", 14, 15),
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
    private val StarStaffBullets: List<WeaponBulletStyle> = listOf(
        WeaponBulletStyle(
            label = "无宝石",
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffFirstShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("星之闪", 0, 5),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffSecondShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("星之闪", 6, 10),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffThirdShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("星之闪", 11, 14),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffFourthShotMovie",
        ),
        WeaponBulletStyle(
            label = gemBulletLabel("星之闪", 15, 15),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarStaffFiveShotMovie",
        ),
    )

    private val appearances: Map<String, WeaponAppearance> = mapOf(
        "x14120300" to WeaponAppearance(sets = ShadowAppearanceSets, bullets = SeaTridentBullets),
        "x14120330" to WeaponAppearance(sets = ShadowAppearanceSets, bullets = SeaTridentSevenWeekBullets),
        "x14111800" to WeaponAppearance(sets = ZeusAppearanceSets, bullets = ZeusBullets),
        "x14130200" to WeaponAppearance(sets = StarStaffAppearanceSets, bullets = StarStaffBullets),
    )

    /** 按武器图 id 找外显；没有外显数据的武器返回 null。 */
    fun appearanceOf(weaponImage: String): WeaponAppearance? = appearances[weaponImage]
}
