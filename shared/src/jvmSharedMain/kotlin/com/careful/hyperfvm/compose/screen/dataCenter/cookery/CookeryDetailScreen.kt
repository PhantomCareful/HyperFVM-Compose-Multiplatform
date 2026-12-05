package com.careful.hyperfvm.compose.screen.dataCenter.cookery

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.DefenseCardRow
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.component.card.WarningCard
import com.careful.hyperfvm.compose.component.image.PackImage
import com.careful.hyperfvm.compose.component.image.RemoteItemImage
import com.careful.hyperfvm.compose.data.cardCatalog.CardCatalog
import com.careful.hyperfvm.compose.data.cookery.CookeryAuxiliaryCard
import com.careful.hyperfvm.compose.data.cookery.CookeryCard
import com.careful.hyperfvm.compose.data.cookery.CookeryData
import com.careful.hyperfvm.compose.data.cookery.CookeryRecipe
import com.careful.hyperfvm.compose.data.cookery.CookerySource
import com.careful.hyperfvm.compose.data.datapack.PackImages
import com.careful.hyperfvm.compose.navigation.LocalNavigator
import com.careful.hyperfvm.compose.navigation.Route
import com.careful.hyperfvm.compose.navigation.navExpansionSource
import com.careful.hyperfvm.compose.navigation.rememberNavExpansionTarget
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.ui.AppCard
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/**
 * 内容卡之间、卡与分节标题之间的标准间距。
 * Java 版里普通卡是 10dp、段末是 25dp，这里统一成 10dp，交给标题的上边距补段间距。
 */
private val CardBottomPadding = 10.dp

/**
 * 页面内容区的左右边距，与防御卡详情页一致。
 * 分节标题用 SmallTitle 默认的 28dp 水平内边距（12dp 页面边距 + 16dp 卡内边距），与卡内文字对齐。
 */
private val SidePadding = 12.dp

/**
 * 单个食神谱的数据详情页，对应 Java 版 `fragment_bottom_sheet_cookery_X_Y` 的内容。
 *
 * 原来用底部弹层展示，但 miuix 弹层在开合动画期间会盖一层满屏的指针拦截层：
 * 收起后马上点页面上的卡会被吞掉一次（表现为「要点两次」），所以改成独立页面。
 * 标题固定在顶栏，下面依次是基础信息、描述、获取途径、合成材料与辅助卡组。
 *
 * 增幅名单里点中某张防御卡时，把那张卡的目标 key 交给 [Route.CardDetail] 入栈：
 * 同一张卡允许叠多层（见 [Route.Repeatable]），返回时按原路一层层退。
 * 「一镜到底」的起点绑定的是这次实际入栈的 key（见 [rememberNavExpansionTarget]）。
 */
@Composable
internal fun CookeryDetailScreen(image: String, onBack: () -> Unit) {
    val card = remember(image) { CookeryData.cardOf(image) }
    val navigator = LocalNavigator.current

    ScreenScaffold(
        title = card?.name ?: "食神谱",
        outerPadding = PaddingValues(0.dp),
        // 固定小标题：与防御卡详情页一致，标题不随滚动折叠。
        compactTitle = true,
        onBack = onBack,
    ) { padding ->
        if (card == null) {
            // 目录页只在登记过的食神谱上跳转，这里兜住存档恢复失败之类的极端情况。
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "这张食神谱的数据还没有重制完成",
                    style = MiuixTheme.textStyles.footnote1,
                    color = MiuixTheme.colorScheme.onBackgroundVariant,
                )
            }
            return@ScreenScaffold
        }

        CookeryDetailContent(
            card = card,
            padding = padding,
            onOpenCard = { target -> navigator.push(target) },
        )
    }
}

/** 页面内容：一屏放不下时整段滚动，顶部留给折叠后的顶栏。 */
@Composable
private fun CookeryDetailContent(
    card: CookeryCard,
    padding: PaddingValues,
    onOpenCard: (Route.CardDetail) -> Unit,
) {
    LazyColumn(
        // 铺满内容区：内容不满一屏时空白处的手势也能进列表，顶栏折叠与回弹才会响应。
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            top = padding.calculateTopPadding() + 4.dp,
            bottom = padding.calculateBottomPadding() + 24.dp,
        ),
    ) {
        item(key = "base-title") { SmallTitle("基础信息") }
        item(key = "base") { BaseInfoCard(card) }
        item(key = "description") { DescriptionCard(card.description) }

        item(key = "sources-title") { SmallTitle("获取途径(不含各种返利活动)") }
        itemsIndexed(
            items = card.sources,
            key = { index, _ -> "source-$index" },
        ) { _, source ->
            SourceCard(source)
        }

        item(key = "recipes-title") { SmallTitle("合成材料") }
        // 每行只放两张材料卡，最后一行的空位补 Spacer 保持列宽一致。
        itemsIndexed(
            items = card.recipes.chunked(2),
            key = { index, _ -> "recipe-row-$index" },
        ) { _, row ->
            RecipeRow(row)
        }

        card.auxiliaryGroups.forEachIndexed { groupIndex, group ->
            item(key = "aux-title-$groupIndex") {
                // 个别分组的标题在数据里是空串，空标题不占位。
                if (group.title.isNotEmpty()) SmallTitle(group.title)
            }
            itemsIndexed(
                items = group.tips,
                key = { index, _ -> "aux-tip-$groupIndex-$index" },
            ) { _, tip ->
                if (tip.isWarning) {
                    WarningCard(
                        text = tip.text,
                        outerPadding = tipPadding(),
                    )
                } else {
                    TipsCard(
                        tips = tip.text,
                        outerPadding = tipPadding(),
                    )
                }
            }
            if (group.cards.isNotEmpty()) {
                itemsIndexed(
                    items = group.cards,
                    key = { index, _ -> "aux-card-$groupIndex-$index" },
                ) { _, auxiliary ->
                    AuxiliaryCardRow(auxiliary, onOpenCard)
                }
            }
        }
    }
}

/** 提示卡 / WarningCard的外边距：页面左右边距 + 卡间距。 */
private fun tipPadding(): PaddingValues = PaddingValues(
    start = SidePadding,
    end = SidePadding,
    bottom = CardBottomPadding,
)

/** 基础信息卡：左边卡名 + 分类·奖励，右边 60dp 卡图。字号对齐 BasicComponent。 */
@Composable
private fun BaseInfoCard(card: CookeryCard) {
    PageCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp),
            ) {
                Text(
                    text = card.name,
                    // 食神谱名称是整张基础信息卡的主角，比 BasicComponent 的
                    // headline1 大两档（title2）。
                    fontSize = MiuixTheme.textStyles.title2.fontSize,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = card.subtitle,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                )
            }
            PackImage(
                id = card.image,
                modifier = Modifier.size(60.dp),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

/** 描述卡：一句话介绍，Java 版是 Summary 色的 15sp 文本。 */
@Composable
private fun DescriptionCard(description: String) {
    PageCard {
        Text(
            text = description,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            fontSize = MiuixTheme.textStyles.body2.fontSize,
        )
    }
}

/** 获取途径的一条来源：左标题 + 说明，右侧一排 44dp 图标（数量不定）。 */
@Composable
private fun SourceCard(source: CookerySource) {
    PageCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 16.dp),
            ) {
                Text(
                    text = source.title,
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = source.description,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                )
            }
            source.icons.forEach { icon ->
                RemoteItemImage(
                    id = icon,
                    modifier = Modifier.size(44.dp),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

/** 配方的一行：最多两格，不满时补空位，保证每格宽度与满行一致。 */
@Composable
private fun RecipeRow(row: List<CookeryRecipe>) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SidePadding)
            .padding(bottom = CardBottomPadding),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        row.forEach { recipe ->
            RecipeCell(recipe = recipe, modifier = Modifier.weight(1f))
        }
        repeat(2 - row.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

/**
 * 配方的一格：卡图与星级图分列左右两端，中间留白；图高与增幅名单卡图一致。
 *
 * 内边距与 BasicComponent 保持一致（16dp）。点击暂不响应：防御卡详情页在 Compose 端尚未重制。
 */
@Composable
private fun RecipeCell(recipe: CookeryRecipe, modifier: Modifier = Modifier) {
    AppCard(
        modifier = modifier,
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = {},
        cornerRadius = 20.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RecipeImage(id = recipe.cardRes)
            RecipeImage(id = recipe.starRes)
        }
    }
}

/** 配方图高度：与增幅名单卡（DefenseCardRow）的卡图等高，宽度随原图比例。 */
private val RecipeImageHeight = 50.dp

/**
 * 配方图：高度固定，宽度按原图宽高比反推；由所在行的 SpaceBetween 实现左右靠边。
 *
 * 不能只给 height：这批 webp 是 40×50 / 57×55 像素的小图，宽度未约束时按原图像素
 * 尺寸作画会非常小。宽高比改从数据包解码出的 bitmap 取，再配一个固定高度，
 * 实际显示尺寸才与增幅名单卡图（40×50dp）一致。
 */
@Composable
private fun RecipeImage(id: String) {
    // 位图状态按 id 记住：同一槽位换到另一张配方图时直接换成新图，不会沿用上一张。
    var bitmap by remember(id) { mutableStateOf<ImageBitmap?>(PackImages.peek(id)) }
    LaunchedEffect(id) {
        if (bitmap == null) bitmap = PackImages.load(id)
    }
    val current = bitmap ?: return
    val aspectRatio = if (current.height > 0) current.width.toFloat() / current.height else 1f
    Image(
        modifier = Modifier
            .height(RecipeImageHeight)
            .aspectRatio(aspectRatio),
        bitmap = current,
        contentDescription = null,
        contentScale = ContentScale.Fit,
    )
}

/**
 * 增幅名单的一行：与防御卡全能数据库共用 [DefenseCardRow]。
 *
 * 生成数据里只记了主名和一张形态图，这里用卡图反查出完整的防御卡，
 * 卡片因此能像目录页一样展示全部名字与形态图；目录里没登记的图
 * （目前不存在）才回退到生成时的名字与单图。
 *
 * 点中一行就把那张卡的入栈 key 交给 [onOpenCard]，由页面入栈到那张卡的详情页。
 */
@Composable
private fun AuxiliaryCardRow(card: CookeryAuxiliaryCard, onOpenCard: (Route.CardDetail) -> Unit) {
    val defenseCard = remember(card.image) { CardCatalog.cardOf(card.image) }
    // 一镜到底的起点绑定这次入栈实际使用的 key：同一张卡已经在栈里时会换实例号。
    val target = rememberNavExpansionTarget(Route.CardDetail(card.image))
    if (defenseCard != null) {
        DefenseCardRow(
            card = defenseCard,
            modifier = Modifier
                .padding(horizontal = SidePadding)
                .padding(bottom = CardBottomPadding)
                .navExpansionSource(target),
            onClick = { onOpenCard(target) },
        )
    } else {
        PageCard(
            onClick = { onOpenCard(target) },
            modifier = Modifier.navExpansionSource(target),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = card.name,
                    modifier = Modifier.weight(1f),
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                )
                PackImage(
                    id = card.image,
                    modifier = Modifier.size(AuxiliaryCardImageSize),
                    contentScale = ContentScale.Fit,
                )
            }
        }
    }
}

/** 回退行的卡图尺寸：Java 版是 wrap_content（随图自身像素），统一到 48dp 更整齐。 */
private val AuxiliaryCardImageSize: Dp = 48.dp

/** 页面里通用内容卡的壳：20dp 圆角、卡片默认底色、底部 10dp 间距。 */
@Composable
private fun PageCard(
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    AppCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SidePadding)
            .padding(bottom = CardBottomPadding)
            .then(modifier),
        pressFeedbackType = PressFeedbackType.Sink,
        showIndication = true,
        onClick = onClick,
        cornerRadius = 20.dp,
    ) {
        content()
    }
}
