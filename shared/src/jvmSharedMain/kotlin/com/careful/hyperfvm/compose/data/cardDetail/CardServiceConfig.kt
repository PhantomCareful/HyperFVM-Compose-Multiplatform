package com.careful.hyperfvm.compose.data.cardDetail

import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.KeyValueStore
import org.json.JSONArray
import org.json.JSONObject

/**
 * 一张卡「售后服务」的全部选择。
 *
 * 关掉弹层、换一张卡再回来、甚至重启 App 再进来，读到的都是上次停下的样子；
 * 字段与详情页里那组状态一一对应：食神谱 / 图鉴开关、品阶、真爱结晶、独立开关、
 * 拐卡槽位、各拐卡自己的售后服务、金卡援护、副武器增伤宝石、承载与承载卡的售后服务、
 * 叠加增幅的只数。
 *
 * 只存选择、不存数据：卡片条目有增删时，读不到的 id 自然不生效，
 * 不会因为存档里留着旧条目而打不开详情页。
 *
 * 新增一种售后服务选择时，除这里的字段，还要同步 [CardServiceConfigStore] 的编解码
 * 与详情页（CardDetailScreen）的状态初始化 / 汇总，否则重启后会静默丢失。
 */
internal data class CardServiceConfig(
    /** 打开的食神谱 / 图鉴条目 id；默认全关。 */
    val enabledSources: Set<String> = emptySet(),
    val fusion: FusionSelection = FusionSelection(),
    val crystal: CrystalSelection = CrystalSelection(),
    /** 「四转攻击力提升」这类独立开关。 */
    val amplifyToggle: Boolean = false,
    /**
     * 攻击卡自己的档位增幅开关（里格神使的四转/终转叠加、赫斯提亚神使的终转叠加、
     * 雪球兔的一转叠加）：打开后只给增幅攻击力里补出的那一列乘倍率。
     *
     * 与拐卡槽位里的 [AmplifierPick.crossRowBoost] 是两回事：这里存的是这张卡自己的开关。
     */
    val crossRowBoost: Boolean = false,
    /** 拐卡槽位：按增幅类别各挑一枚形态。 */
    val amplifiers: AmplifierSelection = AmplifierSelection(),
    /** 长按拐卡调出来的售后服务：按拐卡 id 存它自己的选择。 */
    val amplifierAdjustments: Map<String, AmplifierAdjustment> = emptyMap(),
    val goldenSupport: GoldenSupportSelection = GoldenSupportSelection(),
    /** 副武器增伤宝石：房主 / 房客两把副武器，各增伤宝石的等级、内外圈与是否携带。 */
    val weaponGem: WeaponGemSelection = WeaponGemSelection(),
    val carry: CarrySelection = CarrySelection(),
    /** 长按「承载」说明行调出来的被承载卡售后服务。 */
    val carryAdjustment: AmplifierAdjustment = AmplifierAdjustment(),
    /**
     * 叠加增幅小节的场上同类卡数量（元气牛专属）：1 表示只有这一张、系数 ×1。
     *
     * 滑杆从 1 拖到 [CardStackAmplify.maxCount]（元气牛是 11），系数按
     * [CardStackAmplify.scaleAt] 算；没有这一节的卡恒为 1。
     */
    val stackCount: Int = 1,
)

/**
 * 这份售后服务选择里有没有任何一项真的开启（且对这张卡生效）。
 *
 * 详情页「各种数据」与导出图用它决定要不要展示派生列（增幅攻击力 / 增幅产量）：
 * 一项都没开时这些列与原始列数值完全一致，摆在那里只会让没了解过计算公式的用户困惑。
 *
 * 按实际生效口径判断，不把禁用项或空选择算成开启：
 * - 食神谱 / 图鉴：条目本身可开关（[CalculationSource.switchEnabled]）且在 [enabledSources] 里；
 * - 品阶：卡有可调品阶项（[CardFusion.hasServiceItems]）且任一段开关打开；
 * - 真爱结晶：卡上有可用结晶且开关打开；
 * - 独立开关（[CardAmplifyToggle]）与攻击卡自己的档位增幅（[CardCrossRowBoost.attackMultiplier]）：开关打开；
 * - 拐卡：有任一槽位选出有效数值（[DefenseCard.amplifierValues] 非空，含产能增幅卡）；
 * - 金卡援护：两轴滑杆任意一轴离开 0 级（0 级加值为 0）；
 * - 副武器增伤宝石：会走攻击力公式且合并倍率不是 1.0（没选副武器或未携带宝石不算）；
 * - 承载：开关打开；
 * - 叠加增幅：只数大于 1（只有这一张时系数 ×1，不算开启）。
 */
internal fun CardServiceConfig.hasActiveService(
    card: DefenseCard,
    sources: List<CalculationSource>,
): Boolean =
    sources.any { it.switchEnabled && it.id in enabledSources } ||
        (card.fusion?.hasServiceItems == true &&
            (fusion.primaryEnabled || fusion.deepEnabled || fusion.soulEnabled)) ||
        (card.crystal?.enabled == true && crystal.enabled) ||
        (card.amplifyToggle != null && amplifyToggle) ||
        (card.crossRowBoost?.attackMultiplier != null && crossRowBoost) ||
        card.amplifierValues(amplifiers, amplifierAdjustments).isNotEmpty() ||
        (card.goldenSupport != null && (goldenSupport.horizontal > 0 || goldenSupport.vertical > 0)) ||
        (card.affectsWeaponGemCalculation && weaponGem.multiplier != 1.0) ||
        (card.carry != null && carry.enabled) ||
        (card.stackAmplify != null && stackCount > 1)

/**
 * 售后服务选择的存储。
 *
 * 按卡 id（[DefenseCard.id]，即不转形态的卡图 id）各存一段 JSON，与设置、
 * 温馨礼包账号表一样走 [KeyValueStore]：Android 是 SharedPreferences，桌面是 Properties 文件。
 *
 * 读盘一律容错：整段 JSON 坏掉或某个字段类型不对，都退回默认值，不让一份坏存档卡住详情页。
 */
internal class CardServiceConfigStore(env: AppEnv) {

    private val prefs: KeyValueStore = env.prefs(PrefsName)

    /**
     * 进程内缓存：同一张卡的详情页可能叠着好几层，重新进入时先拿到「刚改过的值」，
     * 不必等上一层的落盘完成。只由主线程（组合与输入回调）访问。
     */
    private val cache = mutableMapOf<String, CardServiceConfig>()

    /** 改过、还没落盘的卡：没改过的页子进出不产生多余写入。 */
    private val dirty = mutableSetOf<String>()

    /** 读一张卡的售后服务选择；没存过或数据坏掉时返回默认（全部不选）。 */
    fun read(cardId: String): CardServiceConfig = cache.getOrPut(cardId) { readDisk(cardId) }

    /** 只更新内存、不落盘：滑杆这类连续改动用它把最新值留给下一次读取。 */
    fun stage(cardId: String, config: CardServiceConfig) {
        if (cache[cardId] == config) return
        cache[cardId] = config
        dirty += cardId
    }

    /** 有改动才落盘：防抖结束后与页面退出时都走这里。 */
    fun flush(cardId: String) {
        if (cardId !in dirty) return
        cache[cardId]?.let { write(cardId, it) }
    }

    /** 写一张卡的选择；全默认时删掉这条记录，不让存储里堆一堆空 JSON。 */
    private fun write(cardId: String, config: CardServiceConfig) {
        dirty -= cardId
        cache[cardId] = config
        if (config == CardServiceConfig()) {
            prefs.remove(cardId)
        } else {
            prefs.putString(cardId, encode(config))
        }
        prefs.commit()
    }

    private fun readDisk(cardId: String): CardServiceConfig {
        val raw = prefs.getString(cardId, null)?.takeIf { it.isNotBlank() } ?: return CardServiceConfig()
        return runCatching { decode(JSONObject(raw)) }.getOrDefault(CardServiceConfig())
    }

    private fun encode(config: CardServiceConfig): String = JSONObject()
        .put("enabled", JSONArray(config.enabledSources.toList()))
        .put("fusion", encodeFusion(config.fusion))
        .put("crystal", encodeCrystal(config.crystal))
        .put("toggle", config.amplifyToggle)
        .put("crossRow", config.crossRowBoost)
        .put(
            "picks",
            JSONObject().apply {
                config.amplifiers.picks.forEach { (category, pick) ->
                    put(category.name, encodePick(pick))
                }
            },
        )
        .put(
            "adjust",
            JSONObject().apply {
                config.amplifierAdjustments.forEach { (cardId, adjustment) ->
                    put(cardId, encodeAdjustment(adjustment))
                }
            },
        )
        .put(
            "support",
            JSONObject()
                .put("horizontal", config.goldenSupport.horizontal)
                .put("vertical", config.goldenSupport.vertical),
        )
        .put("weaponGem", encodeWeaponGem(config.weaponGem))
        .put(
            "carry",
            JSONObject()
                .put("enabled", config.carry.enabled)
                .put("star", config.carry.star),
        )
        .put("carryAdjust", encodeAdjustment(config.carryAdjustment))
        .put("stack", config.stackCount)
        .toString()

    private fun decode(json: JSONObject): CardServiceConfig = CardServiceConfig(
        enabledSources = json.optJSONArray("enabled").toStringSet(),
        fusion = json.optJSONObject("fusion").toFusion(),
        crystal = json.optJSONObject("crystal").toCrystal(),
        amplifyToggle = json.optBoolean("toggle", false),
        crossRowBoost = json.optBoolean("crossRow", false),
        amplifiers = json.optJSONObject("picks")?.let(::decodeSelection) ?: AmplifierSelection(),
        amplifierAdjustments = json.optJSONObject("adjust").toAdjustments(),
        goldenSupport = json.optJSONObject("support")?.let { support ->
            GoldenSupportSelection(
                // 援护表是 0 级起，负值是坏数据。
                horizontal = support.optInt("horizontal", 0).coerceAtLeast(0),
                vertical = support.optInt("vertical", 0).coerceAtLeast(0),
            )
        } ?: GoldenSupportSelection(),
        weaponGem = json.optJSONObject("weaponGem").toWeaponGem(),
        carry = json.optJSONObject("carry")?.let { carry ->
            CarrySelection(
                enabled = carry.optBoolean("enabled", false),
                star = carry.optInt("star", 0).coerceIn(0, StarLevel.Count - 1),
            )
        } ?: CarrySelection(),
        carryAdjustment = json.optJSONObject("carryAdjust").toAdjustment(),
        // 叠加增幅的只数从 1 起步，滑杆上限由卡数据决定，这里只防存档里的 0 / 负值。
        stackCount = json.optInt("stack", 1).coerceAtLeast(1),
    )

    private fun decodeSelection(json: JSONObject): AmplifierSelection = AmplifierSelection(
        picks = buildMap {
            json.keys().forEach { name ->
                // 认不出的类别名（存档来自更早 / 更新的版本）直接跳过。
                val category = AmplifierCategory.entries.firstOrNull { it.name == name } ?: return@forEach
                json.optJSONObject(name)?.let { put(category, decodePick(it)) }
            }
        },
    )

    private companion object {
        const val PrefsName = "hyperfvm_card_service"
    }
}

/** JSON 里的字符串数组 → 集合；缺项与非字符串项都跳过。 */
private fun JSONArray?.toStringSet(): Set<String> {
    if (this == null) return emptySet()
    return buildSet {
        for (index in 0 until length()) {
            optString(index).takeIf { it.isNotEmpty() }?.let(::add)
        }
    }
}

/** 品阶选择；缺项按默认（三个开关全关、滑杆停在 I 级）。 */
private fun JSONObject?.toFusion(): FusionSelection {
    if (this == null) return FusionSelection()
    return FusionSelection(
        primaryEnabled = optBoolean("primary", false),
        deepEnabled = optBoolean("deep", false),
        soulEnabled = optBoolean("soul", false),
        // 品阶从 I 开始（滑杆下限 1），负值与 0 都按 1 兜底。
        level = optInt("level", 1).coerceAtLeast(1),
    )
}

/** 真爱结晶选择；等级按 0~16 兜底。 */
private fun JSONObject?.toCrystal(): CrystalSelection {
    if (this == null) return CrystalSelection()
    return CrystalSelection(
        enabled = optBoolean("enabled", false),
        level = optInt("level", 0).coerceIn(0, CardCrystal.LevelCount - 1),
    )
}

/** 副武器增伤宝石选择；缺项按「不选副武器」算。 */
private fun JSONObject?.toWeaponGem(): WeaponGemSelection {
    if (this == null) return WeaponGemSelection()
    return WeaponGemSelection(
        host = optJSONObject("host").toWeaponGemPick(),
        guest = optJSONObject("guest").toWeaponGemPick(),
    )
}

/** 一侧副武器的选择；认不出的副武器 / 宝石名直接跳过，等级按 0~15 兜底。 */
private fun JSONObject?.toWeaponGemPick(): WeaponGemPick {
    if (this == null) return WeaponGemPick()
    val weapon = optString("weapon").takeIf { it.isNotEmpty() }
        ?.let { name -> WeaponGemWeapon.entries.firstOrNull { it.name == name } }
    val levelsJson = optJSONObject("levels")
    val levels = buildMap {
        levelsJson?.keys()?.forEach { name ->
            val gem = WeaponGemKind.entries.firstOrNull { it.name == name } ?: return@forEach
            put(gem, levelsJson.optInt(name, 0).coerceIn(0, WeaponGemKind.MaxLevel))
        }
    }
    return WeaponGemPick(
        weapon = weapon,
        levels = levels,
        uncarried = optJSONArray("uncarried").toGemSet(),
        outer = optJSONArray("outer").toGemSet(),
    )
}

/** JSON 里的宝石名数组 → 宝石集合；缺项与认不出的名字都跳过。 */
private fun JSONArray?.toGemSet(): Set<WeaponGemKind> {
    if (this == null) return emptySet()
    return buildSet {
        for (index in 0 until length()) {
            val name = optString(index)
            WeaponGemKind.entries.firstOrNull { it.name == name }?.let(::add)
        }
    }
}

/** 一条拐卡 / 被承载卡的售后服务选择。 */
private fun JSONObject?.toAdjustment(): AmplifierAdjustment {
    if (this == null) return AmplifierAdjustment()
    return AmplifierAdjustment(
        enabled = optJSONArray("enabled").toStringSet(),
        fusion = optJSONObject("fusion").toFusion(),
        crystal = optJSONObject("crystal").toCrystal(),
        amplifyToggle = optBoolean("toggle", false),
        stack = optJSONObject("stack").toStack(),
    )
}

/** 一个增幅槽位的选择；缺项按「不选」算。 */
private fun decodePick(json: JSONObject): AmplifierPick = AmplifierPick(
    cardId = json.optString("card").takeIf { it.isNotEmpty() },
    // 「没写形态」与「写了 0」不是一回事：前者是「用最后一种形态」。
    formIndex = if (json.has("form")) json.optInt("form") else null,
    star = json.optInt("star", 0).coerceIn(0, StarLevel.Count - 1),
    crossRowBoost = json.optBoolean("cross", false),
)

private fun encodePick(pick: AmplifierPick): JSONObject = JSONObject().apply {
    pick.cardId?.let { put("card", it) }
    pick.formIndex?.let { put("form", it) }
    put("star", pick.star)
    put("cross", pick.crossRowBoost)
}

/** 一条拐卡 / 被承载卡的售后服务选择。 */
private fun encodeAdjustment(adjustment: AmplifierAdjustment): JSONObject = JSONObject()
    .put("enabled", JSONArray(adjustment.enabled.toList()))
    .put("fusion", encodeFusion(adjustment.fusion))
    .put("crystal", encodeCrystal(adjustment.crystal))
    .put("toggle", adjustment.amplifyToggle)
    .apply { adjustment.stack?.let { put("stack", encodeStack(it)) } }

private fun encodeFusion(selection: FusionSelection): JSONObject = JSONObject()
    .put("primary", selection.primaryEnabled)
    .put("deep", selection.deepEnabled)
    .put("soul", selection.soulEnabled)
    .put("level", selection.level)

private fun encodeCrystal(selection: CrystalSelection): JSONObject = JSONObject()
    .put("enabled", selection.enabled)
    .put("level", selection.level)

private fun encodeWeaponGem(selection: WeaponGemSelection): JSONObject = JSONObject()
    .put("host", encodeWeaponGemPick(selection.host))
    .put("guest", encodeWeaponGemPick(selection.guest))

/**
 * 一侧副武器的选择：等级 / 未携带 / 外圈都按宝石整张存（不只存当前副武器的宝石）——
 * 换一把副武器再换回来时，上一把宝石的档位不会丢。
 */
private fun encodeWeaponGemPick(pick: WeaponGemPick): JSONObject = JSONObject().apply {
    pick.weapon?.let { put("weapon", it.name) }
    put(
        "levels",
        JSONObject().apply {
            pick.levels.forEach { (gem, level) -> put(gem.name, level) }
        },
    )
    put("uncarried", JSONArray(pick.uncarried.map { it.name }))
    put("outer", JSONArray(pick.outer.map { it.name }))
}

/** 五谷丰登一转 / 二转的叠加增幅：第二张五向增幅卡与它自己的售后服务。 */
private fun encodeStack(stack: AmplifierStack): JSONObject = JSONObject()
    .put("pick", encodePick(stack.pick))
    .put("adjust", encodeAdjustment(stack.adjustment))

/** 叠加增幅选择：第二张五向增幅卡的卡 / 形态 / 星级与它自己的售后服务；缺项按默认算。 */
private fun JSONObject?.toStack(): AmplifierStack? {
    if (this == null) return null
    return AmplifierStack(
        pick = optJSONObject("pick")?.let(::decodePick) ?: AmplifierPick(),
        adjustment = optJSONObject("adjust").toAdjustment(),
    )
}

/** 按拐卡 id 索引的售后服务表；单条坏掉只丢那一条。 */
private fun JSONObject?.toAdjustments(): Map<String, AmplifierAdjustment> {
    if (this == null) return emptyMap()
    return buildMap {
        keys().forEach { cardId ->
            optJSONObject(cardId)?.let { item -> put(cardId, item.toAdjustment()) }
        }
    }
}

/**
 * 进程内唯一的售后服务存储。
 *
 * 详情页可以叠好几层（从一张卡的相关卡、食神谱再跳进来），共享同一个实例才能读到
 * 彼此刚改过的值；按 env 缓存一份，写法与温馨礼包账号表（`MeishiAccounts`）一致。
 */
internal object CardServiceConfigs {

    @Volatile
    private var instance: CardServiceConfigStore? = null

    fun of(env: AppEnv): CardServiceConfigStore = instance ?: synchronized(this) {
        instance ?: CardServiceConfigStore(env).also { instance = it }
    }
}
