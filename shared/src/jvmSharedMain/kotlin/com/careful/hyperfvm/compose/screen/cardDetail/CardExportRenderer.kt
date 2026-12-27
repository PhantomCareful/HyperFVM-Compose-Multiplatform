package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.unit.Dp
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierAdjustment
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSelection
import com.careful.hyperfvm.compose.data.cardDetail.AttackInputs
import com.careful.hyperfvm.compose.data.cardDetail.CalculationBonus
import com.careful.hyperfvm.compose.data.cardDetail.CalculationSource
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.cardDetail.CarrySelection
import com.careful.hyperfvm.compose.data.cardDetail.CrystalSelection
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FusionSelection
import com.careful.hyperfvm.compose.data.cardDetail.GoldenSupportSelection
import com.careful.hyperfvm.compose.data.cardDetail.ProductionInputs
import com.careful.hyperfvm.compose.data.cardDetail.StarLevel
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemKind
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemSelection
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemWeapon
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.data.settings.AppSettings
import com.careful.hyperfvm.compose.data.settings.LocalAppSettings
import com.careful.hyperfvm.compose.platform.AppEnv
import com.careful.hyperfvm.compose.platform.ComposableImageRenderer
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.ui.LocalInOverlayPanel
import com.careful.hyperfvm.compose.ui.markdownImageIds
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_DARK
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_LIGHT
import com.careful.hyperfvm.compose.ui.theme.COLOR_MODE_MONET_SYSTEM
import com.careful.hyperfvm.compose.ui.theme.HyperFVMTheme
import com.careful.hyperfvm.compose.ui.theme.keyColorFor
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled

/**
 * 导出图的像素密度：固定 3x，不随窗口缩放与系统字体大小变化。
 *
 * 画布宽度随之放大到 5736px，文字与卡图都按高分辨率重绘，避免放大后发虚；
 * 输出为无损 PNG（不转有损格式、不降采样），文件体积增大可以接受。
 */
private const val ExportDensity = 3f

/** 导出图缓存的子目录名：与 FileProvider 的 `card_exports/` 路径一致。 */
private const val ExportCacheDirName = "card_exports"

/** 旧导出图的保留时长：超过 24 小时的缓存文件在下次导出时清理。 */
private const val OldExportAgeMillis = 24L * 60 * 60 * 1000

/** 品阶徽章图的最多档数：数据包里目前只有 `fusion_image_1..16`。 */
private const val MaxFusionTierImage = 16

/**
 * 把一张防御卡的完整内容（基本资料两列 + 各种数据 + 有则附上的售后服务）离屏渲染成一张多栏宽屏长图。
 *
 * 主题固定为浅色，但跟随用户设置的主题样式：开了 Monet 的走 Monet 浅色，
 * 否则走 miuix 静态浅色；高斯模糊与界面缩放都关掉，保证不同设备上排版一致。
 * 画布宽度按卡片实际要画的列换算（见 [exportCanvasWidth]），其中「各种数据」列宽由星级表决定（[statsColumnWidth]）；
 * [showServiceDerived] 与详情页同一口径，没开任何售后服务时导出图不排「增幅攻击力」「增幅产量」这类派生行。
 * 输出无损 PNG；
 * 结果落在缓存目录的 `card_exports` 下，每次导出顺手清理 24 小时前的旧图。
 *
 * 组合前先把所有会出现的图片并行解码进 [PackImages] 缓存：`PackImage` 首次组合
 * 只同步取 `peek`，缓存未命中时会先画空位并异步加载，离屏渲染在首次组合就截图，
 * 不预热会得到没有图的导出图。
 *
 * 渲染失败或产物为空时删掉残缺文件并返回 null。
 */
internal suspend fun exportCardImage(
    renderer: ComposableImageRenderer,
    env: AppEnv,
    settings: AppSettings,
    card: DefenseCard,
    bonus: CalculationBonus,
    amplifyBonus: Double,
    inputs: AttackInputs,
    productionInputs: ProductionInputs,
    calculationSources: List<CalculationSource>,
    enabledSources: Set<String>,
    fusionSelection: FusionSelection,
    crystalSelection: CrystalSelection,
    amplifyToggleEnabled: Boolean,
    stackCount: Int,
    crossRowBoostEnabled: Boolean,
    amplifierSelection: AmplifierSelection,
    amplifierAdjustments: Map<String, AmplifierAdjustment>,
    goldenSupportSelection: GoldenSupportSelection,
    weaponGem: WeaponGemSelection,
    carrySelection: CarrySelection,
    carryAttack: Int,
    showServiceDerived: Boolean,
    statsColumnWidth: Dp = ExportStatsColumnWidth,
): File? {
    warmUpExportImages(card, calculationSources)
    val monet = settings.colorMode in COLOR_MODE_MONET_SYSTEM..COLOR_MODE_MONET_DARK
    val exportColorMode = if (monet) COLOR_MODE_MONET_LIGHT else COLOR_MODE_LIGHT
    // 导出图不开模糊（画面上没有可模糊的底层），界面缩放归 1 保证三栏排版稳定。
    val exportSettings = settings.copy(
        colorMode = exportColorMode,
        enableBlur = false,
        uiScale = 1f,
    )
    val now = System.currentTimeMillis()
    val outputDir = File(env.cacheDir, ExportCacheDirName)
    val output = File(outputDir, "card_${card.id}_$now.png")
    withContext(Dispatchers.IO) {
        outputDir.mkdirs()
        val expireBefore = now - OldExportAgeMillis
        outputDir.listFiles()?.forEach { file ->
            if (file.isFile && file.lastModified() < expireBefore) file.delete()
        }
    }
    val canvasWidth = exportCanvasWidth(card, calculationSources, statsColumnWidth)
    val ok = renderer.render(
        widthPx = (canvasWidth.value * ExportDensity).toInt(),
        density = ExportDensity,
        outputPath = output.absolutePath,
    ) {
        HyperFVMTheme(
            colorMode = exportColorMode,
            keyColor = keyColorFor(settings.keyColorIndex),
            paletteStyle = settings.paletteStyle,
            colorSpec = settings.colorSpec,
        ) {
            CompositionLocalProvider(
                LocalAppSettings provides exportSettings,
                LocalAppEnv provides env,
                // 离屏渲染走软件 Canvas，Android 的软件 Canvas 不支持 squircle 的 AGSL RuntimeShader，
                // 导出图改用普通圆角矩形（几何样式与屏幕基本一致）。
                LocalSquircleEnabled provides false,
                LocalInOverlayPanel provides true,
            ) {
                CardExportContent(
                    card = card,
                    bonus = bonus,
                    amplifyBonus = amplifyBonus,
                    inputs = inputs,
                    productionInputs = productionInputs,
                    calculationSources = calculationSources,
                    enabledSources = enabledSources,
                    fusionSelection = fusionSelection,
                    crystalSelection = crystalSelection,
                    amplifyToggleEnabled = amplifyToggleEnabled,
                    stackCount = stackCount,
                    crossRowBoostEnabled = crossRowBoostEnabled,
                    amplifierSelection = amplifierSelection,
                    amplifierAdjustments = amplifierAdjustments,
                    goldenSupportSelection = goldenSupportSelection,
                    weaponGem = weaponGem,
                    carrySelection = carrySelection,
                    carryAttack = carryAttack,
                    showServiceDerived = showServiceDerived,
                    statsColumnWidth = statsColumnWidth,
                )
            }
        }
    }
    val success = ok && output.exists() && output.length() > 0
    if (!success) {
        env.log("CardExport", "export failed: ok=$ok, exists=${output.exists()}, length=${output.length()}")
        output.delete()
    }
    return if (success) output else null
}

/**
 * 预热导出内容里会用到的全部数据包图片：卡面大图与小图、转职凭证、分解物品、技能书、
 * 食神谱卡图、结晶 / 承载 / 相关卡片图、拐卡各形态图、副武器图与增伤宝石图、附加说明里的图片、占位图、
 * 图鉴标识与星级 / 品阶徽章。
 * 解码失败返回 null 不抛异常，缺图的格子照常显示空位。
 */
private suspend fun warmUpExportImages(card: DefenseCard, sources: List<CalculationSource>) {
    val ids = buildSet {
        card.forms.forEach { form ->
            add(form.image)
            add(form.bigImage)
        }
        card.certificates.forEach { certificate ->
            certificate.pieces.forEach { piece -> add(piece.image) }
        }
        card.decompose?.entries?.forEach { entry -> add(entry.image) }
        card.skill.costImages.forEach { add(it) }
        sources.forEach { source -> add(source.image) }
        card.crystal?.let { add(it.image) }
        card.carry?.card?.forms?.forEach { form -> add(form.image) }
        card.relatedCards.forEach { relation -> add(relation.form.image) }
        markdownImageIds(card.notes).forEach { add(it) }
        card.amplifierSlots.forEach { slot ->
            slot.candidates.forEach { ref ->
                CardLibrary.cardOf(ref.cardId)?.forms?.forEach { form -> add(form.image) }
            }
        }
        // 副武器增伤宝石小节：副武器 chip 的副武器图与「携带XX宝石」开关左侧的宝石图。
        WeaponGemWeapon.entries.forEach { weapon -> add(weapon.image) }
        WeaponGemKind.entries.forEach { gem -> add(gem.image) }
        add(PlaceholderCardImage)
        add(HandbookImageId)
        StarLevel.Standard.forEach { level -> add("star_image_${level.label}") }
        for (tier in 1..MaxFusionTierImage) {
            add("fusion_image_$tier")
        }
    }
    val validIds = ids.filter { it.isNotBlank() }
    coroutineScope {
        validIds.map { id -> async { runCatching { PackImages.load(id) } } }.awaitAll()
    }
}
