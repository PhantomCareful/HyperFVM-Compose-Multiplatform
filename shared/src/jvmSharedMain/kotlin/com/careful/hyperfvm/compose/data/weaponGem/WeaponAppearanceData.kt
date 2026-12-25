package com.careful.hyperfvm.compose.data.weaponGem

/**
 * 武器外显数据（变身外观 + 子弹样式），按武器图 id 查。
 *
 * 变身外观：海神镖枪与 7 周年版共用魔影圣衣 / 魔影迅疾两颗宝石，外观一致——魔影圣衣分
 * 0-5 / 6-9 / 10-15 星三档，魔影迅疾 0-15 星同一套，各男女一件。静态图取道具表
 * `card_desc.xml` 里对应的 8 个套装条目（x14d02610 等），图床 0x14 档 142×184 直接展示。
 *
 * 子弹样式：来自《1.主武器.xlsx》的「子弹样式」行，共 6 档（无宝石 + 魔影圣衣五档星级），
 * 不分男女；两版不同：
 * - 海神镖枪（x14120300）：无宝石走 0x010001.swf 的 TakoyakiFollowShotMovie，五档走
 *   0xF00001.swf 的 AvatarStarFishFollow*TransShotMovie；
 * - 海神镖枪-7周年版（x14120330）：无宝石走 0x010002.swf 的 Follow7ShotMovie，五档走
 *   0xF00001.swf 的 AvatarStarFish7Follow*TransShotMovie。
 * 角色名都是 SWF 的 SymbolClass 简单类名，动图由 CardAnimations 按 400% 比例渲染。
 *
 * 目前只有这两把武器有外显，其余武器不显示「外观&子弹」版块。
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

    /** 子弹样式五档星级对应的文字：都来自魔影圣衣。 */
    private fun shadowBulletLabel(startStar: Int, endStar: Int): String = "魔影圣衣（$startStar-$endStar）"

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
            label = shadowBulletLabel(0, 5),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowFirstTransShotMovie",
        ),
        WeaponBulletStyle(
            label = shadowBulletLabel(6, 9),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowSecondTransShotMovie",
        ),
        WeaponBulletStyle(
            label = shadowBulletLabel(10, 11),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowThirdTransShotMovie",
        ),
        WeaponBulletStyle(
            label = shadowBulletLabel(12, 13),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFishFollowForthTransShotMovie",
        ),
        WeaponBulletStyle(
            label = shadowBulletLabel(14, 15),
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
            label = shadowBulletLabel(0, 5),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowFirstTransShotMovie",
        ),
        WeaponBulletStyle(
            label = shadowBulletLabel(6, 9),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowSecondTransShotMovie",
        ),
        WeaponBulletStyle(
            label = shadowBulletLabel(10, 11),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowThirdTransShotMovie",
        ),
        WeaponBulletStyle(
            label = shadowBulletLabel(12, 13),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowForthTransShotMovie",
        ),
        WeaponBulletStyle(
            label = shadowBulletLabel(14, 15),
            swfId = "0xF00001",
            rootSymbol = "AvatarStarFish7FollowFifthTransShotMovie",
        ),
    )

    private val appearances: Map<String, WeaponAppearance> = mapOf(
        "x14120300" to WeaponAppearance(sets = ShadowAppearanceSets, bullets = SeaTridentBullets),
        "x14120330" to WeaponAppearance(sets = ShadowAppearanceSets, bullets = SeaTridentSevenWeekBullets),
    )

    /** 按武器图 id 找外显；没有外显数据的武器返回 null。 */
    fun appearanceOf(weaponImage: String): WeaponAppearance? = appearances[weaponImage]
}
