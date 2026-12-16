package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.component.card.LineSectionTitle
import com.careful.hyperfvm.compose.component.card.WarningCard
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalogDataVersion
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierAdjustment
import com.careful.hyperfvm.compose.data.cardDetail.AmplifierSelection
import com.careful.hyperfvm.compose.data.cardDetail.AttackInputs
import com.careful.hyperfvm.compose.data.cardDetail.CalculationBonus
import com.careful.hyperfvm.compose.data.cardDetail.CalculationSource
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.data.cardDetail.CarrySelection
import com.careful.hyperfvm.compose.data.cardDetail.CrystalSelection
import com.careful.hyperfvm.compose.data.cardDetail.DefenseCard
import com.careful.hyperfvm.compose.data.cardDetail.FusionSelection
import com.careful.hyperfvm.compose.data.cardDetail.GoldenSupportSelection
import com.careful.hyperfvm.compose.data.cardDetail.ProductionInputs
import com.careful.hyperfvm.compose.data.cardDetail.RelatedCard
import com.careful.hyperfvm.compose.data.cardDetail.affectsAttackCalculation
import com.careful.hyperfvm.compose.data.cardDetail.affectsAttackSpeedCalculation
import com.careful.hyperfvm.compose.data.cardDetail.affectsProductionCalculation
import com.careful.hyperfvm.compose.shared.Res
import com.careful.hyperfvm.compose.shared.app_icon
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.MarkdownText
import com.careful.hyperfvm.compose.ui.TagLabel
import org.jetbrains.compose.resources.painterResource
import top.yukonga.miuix.kmp.basic.BasicComponent
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 单列（基本资料的左右两列与售后服务列）的逻辑宽度：与手机竖屏页面的排版宽度一致。 */
internal val ExportSideColumnWidth = 420.dp

/** 相邻版块之间的横向间隙：与各列自身的 12dp 版心留白叠加，把几块内容明确分开。 */
internal val ExportColumnGap = 16.dp

/** 「基本资料」有两列时的总宽度：左列到人话解释之前，右列从人话解释开始到基本资料结束。 */
internal val ExportBaseColumnWidth = ExportSideColumnWidth * 2 + ExportColumnGap

/** 「各种数据」列的逻辑宽度：宽屏布局最多要在一行里排下 19 个星级列与 9 个技能等级列。 */
internal val ExportStatsColumnWidth = 1040.dp

/** 顶部水印的图标与文字规格：miuix 主色圆角底 + 白色字标本体，与启动页 / 关于页的 logo 同一套视觉。 */
private val ExportWatermarkIconSize = 32.dp
private val ExportWatermarkIconCornerRadius = 8.dp
private val ExportWatermarkGlyphSize = 20.dp
private val ExportWatermarkTitleSize = 22.sp
private val ExportWatermarkVersionSize = 16.sp
private val ExportWatermarkSidePadding = 24.dp
private val ExportWatermarkVerticalPadding = 14.dp

/**
 * 这张卡导出时「基本资料」是否有第二列：人话解释、相关卡片、卡片属性、小贴士全都没有时只画一列。
 */
internal fun DefenseCard.hasExportBaseSecondColumn(): Boolean =
    traits.isNotEmpty() || relatedCards.isNotEmpty() || attributes.isNotEmpty() || notes.isNotBlank()

/** 基本资料实际占用的宽度：有第二列时两列并排，没有时只占一列。 */
internal fun exportBaseColumnWidth(card: DefenseCard): Dp =
    if (card.hasExportBaseSecondColumn()) ExportBaseColumnWidth else ExportSideColumnWidth

/**
 * 这张卡导出时是否要画「售后服务」列：与 [ExportServiceSection] 的空态判断同一口径，
 * 没有任何参与计算的项目时整列不出现，画布宽度也相应收窄。
 */
internal fun DefenseCard.hasExportService(sources: List<CalculationSource>): Boolean =
    affectsAttackCalculation || affectsAttackSpeedCalculation || affectsProductionCalculation ||
        sources.isNotEmpty() || fusion != null || crystal != null || amplifyToggle != null ||
        stackAmplify != null || crossRowBoost?.attackMultiplier != null ||
        goldenSupport != null || carry != null || amplifierSlots.isNotEmpty()

/** 按这张卡实际要画的列（基本资料一或两列、有没有售后服务）取导出画布的逻辑宽度。 */
internal fun exportCanvasWidth(card: DefenseCard, calculationSources: List<CalculationSource>): Dp {
    val baseWidth = exportBaseColumnWidth(card)
    val serviceWidth = if (card.hasExportService(calculationSources)) {
        ExportColumnGap + ExportSideColumnWidth
    } else {
        0.dp
    }
    return baseWidth + ExportColumnGap + ExportStatsColumnWidth + serviceWidth
}

/**
 * 导出长图的完整内容：基本资料、各种数据与售后服务并排铺开；没有内容的列不画，画布随之收窄。
 *
 * 与页面里两个版块不同，这里不使用 `LazyColumn`、不读取窗口尺寸，也不挂任何跳转回调：
 * 内容一次性铺开，由离屏渲染器按实际高度测量后画到一张 PNG 上。
 * 基本资料与售后服务沿用手机竖屏宽度，基本资料第二列没内容时只占一列；
 * 中间「各种数据」栏按宽屏布局排布（数据横向展开）。
 * 整张长图最上方是一条完全不透明的顶部水印（左侧 App 图标与名称，右侧数据来源与数据库版本）。
 * 售后服务当前的全部选择都直接体现在组件状态里（开关的 checked、滑杆的位置），
 * 没启用的部分同样完整展示。
 */
@Composable
internal fun CardExportContent(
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
    carrySelection: CarrySelection,
    carryAttack: Int,
) {
    val hasService = card.hasExportService(calculationSources)
    val baseColumnWidth = exportBaseColumnWidth(card)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        // 顶部水印独立成行：App 图标与名称靠左，数据来源与数据库版本靠右，不遮挡下方正文。
        ExportBrandBar()
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
        ) {
            Column(modifier = Modifier.width(baseColumnWidth)) {
                ExportBaseInfoSection(
                    card = card,
                    bonus = bonus,
                    productionInputs = productionInputs,
                )
            }
            Spacer(modifier = Modifier.width(ExportColumnGap))
            Column(modifier = Modifier.width(ExportStatsColumnWidth)) {
                ExportStatsSection(
                    card = card,
                    amplifyBonus = amplifyBonus,
                    inputs = inputs,
                    productionInputs = productionInputs,
                    fusionSelection = fusionSelection,
                )
            }
            if (hasService) {
                Spacer(modifier = Modifier.width(ExportColumnGap))
                Column(modifier = Modifier.width(ExportSideColumnWidth)) {
                    ExportServiceSection(
                        card = card,
                        sources = calculationSources,
                        enabled = enabledSources,
                        fusionSelection = fusionSelection,
                        crystalSelection = crystalSelection,
                        amplifyToggleEnabled = amplifyToggleEnabled,
                        stackCount = stackCount,
                        crossRowBoostEnabled = crossRowBoostEnabled,
                        amplifierSelection = amplifierSelection,
                        amplifierServices = amplifierAdjustments,
                        goldenSupportSelection = goldenSupportSelection,
                        carrySelection = carrySelection,
                        carryAttack = carryAttack,
                    )
                }
            }
        }
    }
}

/**
 * 导出长图顶部的品牌水印：左侧是 App 图标与「HyperFVM - 防御卡全能数据库」，
 * 右侧是数据来源与当前数据库版本。
 *
 * 图标沿用 miuix 主色圆角底 + 白色字标本体，与启动页 / 关于页的 logo 同一套视觉；
 * 整行完全不透明，放在正文上方独立一行，不遮挡表格内容。
 */
@Composable
private fun ExportBrandBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ExportWatermarkSidePadding, vertical = ExportWatermarkVerticalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(ExportWatermarkIconSize)
                .clip(RoundedCornerShape(ExportWatermarkIconCornerRadius))
                .background(MiuixTheme.colorScheme.primary),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                modifier = Modifier.size(ExportWatermarkGlyphSize),
                painter = painterResource(Res.drawable.app_icon),
                contentDescription = null,
                colorFilter = ColorFilter.tint(Color.White),
            )
        }
        Text(
            text = "HyperFVM - 防御卡全能数据库",
            modifier = Modifier.padding(start = 12.dp),
            color = MiuixTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold,
            fontSize = ExportWatermarkTitleSize,
            maxLines = 1,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "数据来自So陌路の，数据库版本：$CardCatalogDataVersion",
            modifier = Modifier.padding(start = 12.dp),
            color = MiuixTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Medium,
            fontSize = ExportWatermarkVersionSize,
            maxLines = 1,
        )
    }
}

/**
 * 「基本资料」一整节：大标题横跨两列（没有第二列时只占一列），下面并排两列。
 *
 * 左列到「人话解释」之前：劝退提示 → 大图墙 → 基础信息 → 转职凭证 → 固定属性；
 * 右列从「人话解释」开始到基本资料结束：人话解释 → 相关卡片 → 卡片属性 → 小贴士。
 * 右列没有任何内容时不画第二列，避免留下空白。
 * 页面里收进「更多」两张入口卡的属性与小贴士，在导出图上直接铺开正文，读者不点也能看全。
 */
@Composable
private fun ExportBaseInfoSection(
    card: DefenseCard,
    bonus: CalculationBonus,
    productionInputs: ProductionInputs,
) {
    val hasSecondColumn = card.hasExportBaseSecondColumn()
    // 大标题横跨基本资料的两列，居中在左列 + 间隙 + 右列的整体上方；只有一列时居中在左列上方。
    LineSectionTitle(text = "基本资料", horizontalPadding = ContentSidePadding)
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.width(ExportSideColumnWidth)) {
            if (card.warning.isNotBlank()) {
                WarningCard(title = "劝退提示", summary = card.warning)
            }
            FormGallery(card.forms)
            SmallTitle("基础信息")
            FormListCard(card.forms, card.profile)
            card.certificates.forEach { certificate ->
                CertificateCardPhone(certificate)
            }
            ProfileCards(card.profile, bonus, singleColumn = true)
        }
        if (hasSecondColumn) {
            Spacer(modifier = Modifier.width(ExportColumnGap))
            Column(modifier = Modifier.width(ExportSideColumnWidth)) {
                if (card.traits.isNotEmpty()) {
                    SmallTitle("人话解释")
                    card.traits.forEach { trait ->
                        TraitCard(
                            trait = trait,
                            productionInputs = productionInputs,
                            productionSingle = card.productionSingle,
                        )
                    }
                }
                if (card.relatedCards.isNotEmpty()) {
                    SmallTitle("相关卡片")
                    card.relatedCards.forEach { relation ->
                        ExportRelatedCard(relation)
                    }
                }
                if (card.attributes.isNotEmpty()) {
                    SmallTitle("卡片属性")
                    ExportAttributesCard(card.attributes)
                }
                if (card.notes.isNotBlank()) {
                    SmallTitle("小贴士")
                    ExportNotesCard(card.notes)
                }
            }
        }
    }
}

/** 相关卡片的一条：与页面里同一张卡，只是不带跳转与一镜到底绑定。 */
@Composable
private fun ExportRelatedCard(relation: RelatedCard) {
    val form = relation.form
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        cornerRadius = 20.dp,
    ) {
        BasicComponent(
            title = form.name,
            summary = relation.summary,
            endActions = {
                PackImage(
                    id = form.image,
                    modifier = Modifier
                        .padding(start = 12.dp)
                        .size(width = FormThumbWidth, height = FormThumbHeight),
                    contentDescription = form.name,
                    contentScale = ContentScale.Fit,
                )
            },
        )
    }
}

/** 卡片属性：复刻「查看卡片属性」弹层的行布局（标签 + 正文），直接铺在一张卡里。 */
@Composable
private fun ExportAttributesCard(attributes: List<CardAttribute>) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 20.dp,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            attributes.forEach { attribute ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TagLabel(text = attribute.title)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = attribute.content,
                        modifier = Modifier.weight(1f),
                        style = MiuixTheme.textStyles.body2,
                        color = MiuixTheme.colorScheme.onSurfaceContainer,
                    )
                }
            }
        }
    }
}

/** 小贴士：与弹层正文同源，直接按 Markdown 渲染在一张卡里。 */
@Composable
private fun ExportNotesCard(notes: String) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = ContentSidePadding)
            .padding(bottom = 10.dp),
        insideMargin = PaddingValues(0.dp),
        cornerRadius = 20.dp,
    ) {
        MarkdownText(
            markdown = notes,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        )
    }
}
