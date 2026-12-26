package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierAdjustment
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierCategory
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierPick
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSelection
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSlot
import com.careful.hyperfvm.compose.data.cardDetail.CalculationSource
import com.careful.hyperfvm.compose.data.cardDetail.CardCarry
import com.careful.hyperfvm.compose.data.cardDetail.CardCrystal
import com.careful.hyperfvm.compose.data.cardDetail.CardFusion
import com.careful.hyperfvm.compose.data.cardDetail.CardLibrary
import com.careful.hyperfvm.compose.data.cardDetail.CarrySelection
import com.careful.hyperfvm.compose.data.cardDetail.CollectionSourceGroup
import com.careful.hyperfvm.compose.data.cardDetail.CookerySourceGroup
import com.careful.hyperfvm.compose.data.cardDetail.CrystalSelection
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FusionSelection
import com.careful.hyperfvm.compose.data.cardDetail.GoldenSupportSelection
import com.careful.hyperfvm.compose.data.cardDetail.StarLevel
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemKind
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemPick
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemSelection
import com.careful.hyperfvm.compose.data.cardDetail.WeaponGemSide
import com.careful.hyperfvm.compose.data.cardDetail.affectsAttackCalculation
import com.careful.hyperfvm.compose.data.cardDetail.affectsAttackSpeedCalculation
import com.careful.hyperfvm.compose.data.cardDetail.affectsProductionCalculation
import com.careful.hyperfvm.compose.data.cardDetail.affectsWeaponGemCalculation
import com.careful.hyperfvm.compose.data.cardDetail.amplifierBonus
import com.careful.hyperfvm.compose.data.cardDetail.amplifierValue
import com.careful.hyperfvm.compose.data.cardDetail.formOf
import com.careful.hyperfvm.compose.data.cardDetail.hasCalculationItems
import com.careful.hyperfvm.compose.data.cardDetail.inFormulaOrder
import com.careful.hyperfvm.compose.data.cardDetail.selectedRef
import com.careful.hyperfvm.compose.data.cardDetail.stackedGrainHarvestValue
import com.careful.hyperfvm.compose.data.cardDetail.starLevelCount
import com.careful.hyperfvm.compose.data.cardDetail.tierNumeral
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.SliderPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 「售后服务」一整节：把页面上主弹层里的全部计算项按同样的顺序铺成静态长图。
 *
 * 与弹层不同，这里不收起任何未启用的组件：品阶的三段开关与滑杆、结晶 / 承载的滑杆、
 * 拐卡当前选中的那一枚形态 chip 与星级滑杆、金卡援护的两把滑杆都直接打印出来，
 * 当前选择体现为开关的 checked、滑杆的位置与选中 chip 的强调色。
 * 公式说明卡固定展开打印正文（弹层里默认只露标题行，点 show 图标才展开）。
 * 品阶小节与弹层同口径，只在融合卡的品阶有可调计算项时出现（[CardFusion.hasServiceItems]）：
 * 火炉菠萝面包的品阶没有开关与滑杆，导出图也不出品阶卡。
 * 所有回调都是空实现——图片只负责把当前状态画清楚。
 */
@Composable
internal fun ExportServiceSection(
    card: DefenseCard,
    sources: List<CalculationSource>,
    enabled: Set<String>,
    fusionSelection: FusionSelection,
    crystalSelection: CrystalSelection,
    amplifyToggleEnabled: Boolean,
    stackCount: Int,
    crossRowBoostEnabled: Boolean,
    amplifierSelection: AmplifierSelection,
    amplifierServices: Map<String, AmplifierAdjustment>,
    goldenSupportSelection: GoldenSupportSelection,
    weaponGem: WeaponGemSelection,
    carrySelection: CarrySelection,
    carryAttack: Int,
) {
    LineSectionTitle(text = "售后服务", horizontalPadding = ContentSidePadding)
    // 与服务右上角入口、导出列显隐同一口径：只有真实存在的计算项才算有售后服务，
    // 公式小抄只是已有项目之后的附加提示，不能单独撑起这一列。
    if (!card.hasCalculationItems(sources)) {
        Text(
            text = "这张卡目前没有其它参与计算的项目",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ContentSidePadding)
                .padding(vertical = 32.dp),
            style = MiuixTheme.textStyles.footnote1,
            color = MiuixTheme.colorScheme.onBackgroundVariant,
            textAlign = TextAlign.Center,
        )
        return
    }

    // 版块顺序与主弹层一致：公式小抄 → 品阶 → 档位增幅 → 叠加增幅 → 食神谱 →
    // 真爱结晶 → 图鉴加成 → 金卡援护 → 副武器宝石 → 承载 → 拐卡（按公式顺序）→ 独立开关 → 其他分组。
    // 组顺序按来源顺序（先食神谱、后图鉴）：groupBy 用的是 LinkedHashMap。
    val groups = sources.groupBy { it.group }
    val crossRowBoost = card.crossRowBoost?.takeIf { it.attackMultiplier != null }
    if (card.affectsAttackCalculation) {
        FormulaTipsCard(
            title = AttackFormulaTitle,
            markdown = AttackFormulaMarkdown,
            // 导出图是静态长图：公式正文固定展开打印，看长图也能看到完整规则。
            expanded = true,
            onExpandedChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ContentSidePadding)
                .padding(bottom = 10.dp),
        )
    }
    if (card.affectsAttackSpeedCalculation) {
        FormulaTipsCard(
            title = AttackSpeedTitle,
            markdown = AttackSpeedMarkdown,
            expanded = true,
            onExpandedChange = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ContentSidePadding)
                .padding(bottom = 10.dp),
        )
    }
    if (card.affectsProductionCalculation) {
        TipsCard(tips = ProductionFormulaTips)
    }
    card.fusion?.takeIf { it.hasServiceItems }?.let { fusion ->
        SmallTitle("品阶")
        ExportFusionCard(fusion, fusionSelection)
        // 品阶小节下方的提示文案（脆心死神大炮：附加攻击力是额外的物理伤害、击杀灰烬）；
        // 导出图与页面同样挂在品阶卡下面，默认外边距与 ContentSidePadding 对齐。
        fusion.tips?.let { tips -> TipsCard(tips = tips) }
    }
    crossRowBoost?.let { boost ->
        SmallTitle(boost.section)
        CrossRowBoostCard(
            boost = boost,
            enabled = crossRowBoostEnabled,
            onEnabledChange = {},
            horizontalPadding = ContentSidePadding,
        )
    }
    card.stackAmplify?.let { stack ->
        SmallTitle(stack.section)
        StackAmplifyCard(
            stack = stack,
            count = stackCount,
            onCountChange = {},
            horizontalPadding = ContentSidePadding,
        )
    }
    groups[CookerySourceGroup]?.let { cookerySources ->
        ExportCalculationGroup(CookerySourceGroup, cookerySources, enabled)
    }
    card.crystal?.let { crystal ->
        SmallTitle("真爱结晶")
        ExportCrystalCard(crystal, crystalSelection)
    }
    groups[CollectionSourceGroup]?.let { collectionSources ->
        ExportCalculationGroup(CollectionSourceGroup, collectionSources, enabled)
    }
    card.goldenSupport?.let { goldenSupport ->
        SmallTitle("金卡援护")
        GoldenSupportCard(
            goldenSupport = goldenSupport,
            // 产能卡的援护加在火苗单值上，其余卡加在总攻击力上。
            amountTitle = if (card.amplifierSlots.any { it.category == AmplifierCategory.Production }) {
                "火苗单值提升"
            } else {
                "攻击力提升"
            },
            selection = goldenSupportSelection,
            onSelectionChange = {},
            horizontalPadding = ContentSidePadding,
        )
    }
    if (card.affectsWeaponGemCalculation) {
        WeaponGemSide.entries.forEach { side ->
            SmallTitle(side.sectionTitle)
            ExportWeaponGemSlotCard(
                pick = weaponGem.pickOf(side),
                combinedMultiplier = weaponGem.multiplier,
            )
        }
    }
    card.carry?.let { carry ->
        SmallTitle("承载")
        ExportCarryCard(carry, carrySelection, carryAttack)
    }
    card.amplifierSlots.inFormulaOrder().forEach { slot ->
        SmallTitle(slot.sectionTitle)
        ExportAmplifierSlotCard(
            slot = slot,
            pick = amplifierSelection.pickAt(slot.category),
            services = amplifierServices,
        )
    }
    card.amplifyToggle?.let { toggle ->
        SmallTitle(toggle.section)
        AmplifyToggleCard(
            toggle = toggle,
            enabled = amplifyToggleEnabled,
            onEnabledChange = {},
            horizontalPadding = ContentSidePadding,
        )
    }
    // 来源里如果有未预置的分组，跟在最后，不至于悄悄漏掉。
    groups.forEach { (group, groupSources) ->
        if (group != CookerySourceGroup && group != CollectionSourceGroup) {
            ExportCalculationGroup(group, groupSources, enabled)
        }
    }
}

/** 一组计算项：分节标题 + 每项一张开关卡（食神谱带卡图与跳转提示，图鉴带图鉴标识）。 */
@Composable
private fun ExportCalculationGroup(
    group: String,
    sources: List<CalculationSource>,
    enabled: Set<String>,
) {
    SmallTitle(group)
    sources.forEach { source ->
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ContentSidePadding)
                .padding(bottom = 10.dp),
            cornerRadius = 20.dp,
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
        ) {
            if (group == CookerySourceGroup) {
                BasicComponent(
                    title = source.title,
                    summary = source.summary.ifBlank { null },
                    endActions = {
                        PackImage(
                            id = source.image,
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(CookeryThumbSize),
                            contentDescription = source.title,
                            contentScale = ContentScale.Fit,
                        )
                    },
                )
                SwitchPreference(
                    title = "启用该食神谱",
                    summary = "将自动计算出启用后的数据",
                    checked = source.id in enabled,
                    onCheckedChange = {},
                )
            } else {
                BasicComponent(
                    title = source.title,
                    summary = source.summary.ifBlank { null },
                    endActions = {
                        PackImage(
                            id = HandbookImageId,
                            modifier = Modifier
                                .padding(start = 12.dp)
                                .size(width = HandbookBadgeWidth, height = HandbookBadgeHeight),
                            contentDescription = CollectionSourceGroup,
                            contentScale = ContentScale.Fit,
                        )
                    },
                )
                SwitchPreference(
                    title = source.switchTitle ?: "启用图鉴加成",
                    summary = source.switchSummary ?: "将自动计算出启用后的数据",
                    checked = source.switchEnabled && source.id in enabled,
                    onCheckedChange = {},
                    enabled = source.switchEnabled,
                )
            }
        }
    }
}

/**
 * 品阶卡：三段开关与滑杆全部打印（不按启用状态收起），
 * 滑杆标题直接写当前档位与「当前真的开了的几段」数据。
 */
@Composable
private fun ExportFusionCard(fusion: CardFusion, selection: FusionSelection) {
    val hasFirstStage = fusion.hasPrimaryAmplify || fusion.hasPrimaryAttack || fusion.hasDeepHealth
    val hasSoulStage = fusion.hasSoulAmplify || fusion.hasSoulAttack || fusion.hasSoulAirAttack ||
        fusion.hasSoulSingleAttack || fusion.hasSoulRowAttack || fusion.hasSoulHealth
    val level = selection.level.coerceIn(1, fusion.maxLevel)
    val activeText = fusionActiveText(fusion, selection)
    val levelText = if (activeText.isEmpty()) {
        "当前品阶：${tierNumeral(level)}"
    } else {
        "当前品阶：${tierNumeral(level)}，$activeText"
    }
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        if (hasFirstStage) {
            SwitchPreference(
                title = fusionStageTitle(fusion, firstStage = true),
                summary = "将自动计算出启用后的数据",
                checked = selection.primaryEnabled,
                onCheckedChange = {},
            )
        }
        if (fusion.hasDeepAttack) {
            SwitchPreference(
                title = "启用深度融合附加攻击力",
                summary = "将自动计算出启用后的数据",
                checked = selection.deepEnabled,
                onCheckedChange = {},
            )
        }
        if (hasSoulStage) {
            SwitchPreference(
                title = fusionStageTitle(fusion, firstStage = false),
                summary = "将自动计算出启用后的数据",
                checked = selection.soulEnabled,
                onCheckedChange = {},
            )
        }
        SliderPreference(
            value = level.toFloat(),
            onValueChange = {},
            title = levelText,
            // 没开任何一段时滑杆禁用：档位只在启用某段附加后才有意义。
            enabled = selection.primaryEnabled || selection.deepEnabled || selection.soulEnabled,
            valueRange = 1f..fusion.maxLevel.toFloat(),
            // 1~16 共 16 档：两端之外再插 14 个离散档位。
            steps = (fusion.maxLevel - 2).coerceAtLeast(0),
            showKeyPoints = true,
            keyPoints = (1..fusion.maxLevel).map { it.toFloat() },
        )
    }
}

/** 真爱结晶卡：说明行 + 开关 + 0~16 级滑杆全部常驻打印。 */
@Composable
private fun ExportCrystalCard(crystal: CardCrystal, selection: CrystalSelection) {
    val level = selection.level.coerceIn(0, CardCrystal.LevelCount - 1)
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        BasicComponent(
            title = crystal.name,
            summary = crystal.summary,
            endActions = {
                PackImage(
                    id = crystal.image,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(CookeryThumbSize),
                    contentDescription = crystal.name,
                    contentScale = ContentScale.Fit,
                )
            },
        )
        SwitchPreference(
            title = crystal.switchTitle,
            summary = crystal.switchSummary,
            checked = crystal.enabled && selection.enabled,
            onCheckedChange = {},
            enabled = crystal.enabled,
        )
        SliderPreference(
            value = level.toFloat(),
            onValueChange = {},
            title = "当前等级：$level，${crystal.kind.label}提升：" + crystalLevelValueText(crystal, level),
            enabled = crystal.enabled && selection.enabled,
            valueRange = 0f..(CardCrystal.LevelCount - 1).toFloat(),
            // 0~16 共 17 档：两端之外再插 15 个离散档位。
            steps = CardCrystal.LevelCount - 2,
            showKeyPoints = true,
            keyPoints = (0 until CardCrystal.LevelCount).map { it.toFloat() },
        )
    }
}

/** 承载卡：说明行（带被承载卡图）+ 开关 + 被承载卡星级滑杆全部常驻打印。 */
@Composable
private fun ExportCarryCard(carry: CardCarry, selection: CarrySelection, attack: Int) {
    val starCount = carry.card.starLevelCount
    val star = selection.star.coerceIn(0, starCount - 1)
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        BasicComponent(
            title = carry.title,
            summary = carry.summary,
            endActions = {
                // 小笼包 / 三向小笼包都没有转职形态，取第一个形态的卡图即可。
                PackImage(
                    id = carry.card.forms.first().image,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(CookeryThumbSize),
                    contentDescription = carry.title,
                    contentScale = ContentScale.Fit,
                )
            },
        )
        SwitchPreference(
            title = "启用此承载加成",
            summary = "将自动计算出启用后的数据",
            checked = selection.enabled,
            onCheckedChange = {},
        )
        SliderPreference(
            value = star.toFloat(),
            onValueChange = {},
            title = "${StarLevel.of(star).starText}：附加攻击力$attack",
            enabled = selection.enabled,
            valueRange = 0f..(starCount - 1).toFloat(),
            steps = (starCount - 2).coerceAtLeast(0),
            showKeyPoints = true,
            keyPoints = (0 until starCount).map { it.toFloat() },
        )
    }
}

/**
 * 拐卡槽位：状态行、当前选中的那一枚形态 chip、星级滑杆三张卡从上到下铺开。
 *
 * 页面里 chip 是一整排横滑的候选，导出图只打印当前选中的那一枚（没选则打印「不选」），
 * 并让它与其他卡片一样撑满整栏宽度；选中态与页面同一套强调色。
 *
 * 固定倍率拐卡（防萤草灯笼二转）没有星级曲线：状态行不写星级、也不打印拐卡星级卡片，
 * 只留状态行与形态 chip 两张卡。
 */
@Composable
private fun ExportAmplifierSlotCard(
    slot: AmplifierSlot,
    pick: AmplifierPick,
    services: Map<String, AmplifierAdjustment>,
) {
    val bonus = pick.cardId?.let { cardId ->
        CardLibrary.cardOf(cardId)?.amplifierBonus(services[cardId] ?: AmplifierAdjustment())
    } ?: 0.0
    val selectedRef = slot.selectedRef(pick)
    // 固定倍率拐卡（防萤草灯笼二转）：没有星级曲线，导出图不打印拐卡星级卡片。
    val fixed = selectedRef?.fixedValue != null
    val current = selectedRef?.let { ref -> amplifierValue(ref, pick, bonus) }
    val ownStack = pick.cardId?.let { services[it]?.stack }
    val stackResult = pick.cardId?.let { CardLibrary.cardOf(it) }?.let { card ->
        current?.let { value -> card.stackedGrainHarvestValue(pick, value, ownStack) }
    }
    val starCount = pick.cardId?.let { CardLibrary.cardOf(it)?.starLevelCount } ?: StarLevel.Standard.size
    val stateText = if (stackResult != null) {
        stackedSlotStateText(
            slot = slot,
            pick = pick,
            bonus = bonus,
            current = current,
            stack = stackResult,
            stackPick = ownStack?.pick,
        )
    } else {
        amplifierStateText(slot = slot, pick = pick, bonus = bonus, current = current)
    }
    Column {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ContentSidePadding)
                .padding(bottom = 10.dp),
            cornerRadius = 20.dp,
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
        ) {
            BasicComponent(title = stateText)
        }
        ExportSelectedAmplifierChip(slot = slot, pick = pick)
        // 固定倍率拐卡没有星级曲线：星级卡片整张不打印。
        if (!fixed) {
            AppCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = ContentSidePadding)
                    .padding(bottom = 10.dp),
                cornerRadius = 20.dp,
                colors = CardDefaults.defaultColors(color = sheetCardColor()),
            ) {
                SliderPreference(
                    value = pick.star.coerceIn(0, starCount - 1).toFloat(),
                    onValueChange = {},
                    title = "拐卡星级",
                    // 不选拐卡时滑杆禁用。
                    enabled = pick.cardId != null,
                    valueRange = 0f..(starCount - 1).toFloat(),
                    steps = (starCount - 2).coerceAtLeast(0),
                    showKeyPoints = true,
                    keyPoints = (0 until starCount).map { it.toFloat() },
                )
            }
        }
    }
}

/** 当前选中的拐卡形态 chip：只画一枚，撑满栏宽与其他卡片对齐；没选时画「不选」。 */
@Composable
private fun ExportSelectedAmplifierChip(
    slot: AmplifierSlot,
    pick: AmplifierPick,
) {
    val ref = slot.selectedRef(pick)
    val card = ref?.let { CardLibrary.cardOf(it.cardId) }
    val form = if (card != null) card.formOf(pick) else null
    val modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = ContentSidePadding)
        .padding(bottom = 10.dp)
    if (form != null) {
        AmplifierChip(
            image = form.image,
            title = form.name,
            summary = form.stage.formText,
            selected = true,
            onClick = {},
            modifier = modifier,
        )
    } else {
        AmplifierChip(
            image = PlaceholderCardImage,
            title = NoAmplifierLabel,
            summary = NoAmplifierSummary,
            selected = true,
            onClick = {},
            modifier = modifier,
        )
    }
}

/**
 * 副武器槽位（房主 / 房客各一节）：状态行、当前选中的那一枚副武器 chip、每颗增伤宝石的调参卡。
 *
 * 与拐卡槽位同一排法：页面里 chip 是一整排横滑的候选，导出图只打印当前选中的那一枚
 * （没选则打印「不选」），并让它与其他卡片一样撑满整栏宽度。选中副武器后每颗增伤宝石
 * 一张卡，携带开关、0~15 级滑杆与（有外圈衰减的宝石）「位于外圈」开关全部常驻打印。
 */
@Composable
private fun ExportWeaponGemSlotCard(
    pick: WeaponGemPick,
    combinedMultiplier: Double,
) {
    Column {
        AppCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = ContentSidePadding)
                .padding(bottom = 10.dp),
            cornerRadius = 20.dp,
            colors = CardDefaults.defaultColors(color = sheetCardColor()),
        ) {
            BasicComponent(
                title = weaponGemStateText(pick),
                summary = weaponGemStateSummary(pick, combinedMultiplier),
            )
        }
        val chipModifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp)
        val weapon = pick.weapon
        if (weapon != null) {
            AmplifierChip(
                image = weapon.image,
                title = weapon.weaponName,
                summary = weapon.gems.joinToString("、") { it.gemName },
                selected = true,
                onClick = {},
                modifier = chipModifier,
            )
            weapon.gems.forEach { gem ->
                ExportWeaponGemGemCard(gem = gem, pick = pick)
            }
        } else {
            AmplifierChip(
                image = PlaceholderCardImage,
                title = NoAmplifierLabel,
                summary = NoAmplifierSummary,
                selected = true,
                onClick = {},
                modifier = chipModifier,
            )
        }
    }
}

/** 一颗增伤宝石的调参卡：携带开关（左侧挂宝石图）+ 0~15 级滑杆 +（有外圈衰减时）外圈开关，全部常驻打印。 */
@Composable
private fun ExportWeaponGemGemCard(gem: WeaponGemKind, pick: WeaponGemPick) {
    val carried = gem !in pick.uncarried
    val level = pick.levelOf(gem)
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        cornerRadius = 20.dp,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
    ) {
        SwitchPreference(
            title = "携带${gem.gemName}",
            summary = weaponGemGemSummary(gem, pick),
            checked = carried,
            onCheckedChange = {},
            startAction = { WeaponGemThumb(gem = gem) },
        )
        SliderPreference(
            value = level.toFloat(),
            onValueChange = {},
            title = "${gem.gemName}等级：Lv$level",
            enabled = carried,
            valueRange = 0f..WeaponGemKind.MaxLevel.toFloat(),
            // 0~15 共 16 档：两端之外再插 14 个离散档位。
            steps = WeaponGemKind.MaxLevel - 1,
            showKeyPoints = true,
            keyPoints = (0..WeaponGemKind.MaxLevel).map { it.toFloat() },
        )
        if (gem.hasOuter) {
            SwitchPreference(
                title = "位于外圈",
                summary = gem.outerSummary.orEmpty(),
                checked = pick.isOuter(gem),
                enabled = carried,
                onCheckedChange = {},
            )
        }
    }
}
