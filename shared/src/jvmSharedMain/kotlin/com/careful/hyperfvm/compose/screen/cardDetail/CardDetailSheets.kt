package com.careful.hyperfvm.compose.screen.cardDetail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.careful.hyperfvm.compose.data.cardDetail.CalculationSource
import com.careful.hyperfvm.compose.data.cardDetail.CardAttribute
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.MarkdownText
import com.careful.hyperfvm.compose.ui.TagLabel
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 「查看卡片属性」弹层：一行一条属性。
 *
 * 属性名做成带底色的标签（与道具查询的类型标签同一枚 [TagLabel]），
 * 具体说明直接排在标签右侧，不用 Markdown——这里都是短句，标签 + 正文最清楚。
 */
@Composable
internal fun CardAttributesSheet(
    show: Boolean,
    attributes: List<CardAttribute>,
    onDismissRequest: () -> Unit,
) {
    // 弹层内容会一直铺到手势条底下，最后一行下面补出导航栏高度。
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    AppBottomSheet(
        show = show,
        title = "卡片属性",
        onDismissRequest = onDismissRequest,
        // 属性条数不多，列表拖到尽头继续下滑就收起弹层，不用长列表那套防护。
        enableNestedScroll = true,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp + navigationBarBottom),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // 下标进 key：同一张卡可能出现同名属性小节，不能拿标题当 key。
            itemsIndexed(attributes, key = { index, _ -> "attribute-$index" }) { _, attribute ->
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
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

/**
 * 计算项弹层（标题按需求叫「售后服务」）：这张卡所有可开关的计算项，按来源分组逐项列出。
 *
 * 增幅卡不会被别的增幅卡增幅，所以列表里只有食神谱与图鉴；星级 / 品阶 / 技能是这张卡
 * 自身的主数据，不在这里。开关默认全关，只有打开的项才参与「各种数据」与基础资料里的计算。
 *
 * 每一项单独一张卡（与仪表盘的卡片管理一致），不用一张大卡把同组开关装在一起。
 * 组标题用自定义 Text 而不是 SmallTitle：弹层内容已经比页面内缩一档，
 * SmallTitle 的 28dp 内边距会让组标题和卡内文字对不齐。
 */
@Composable
internal fun CardCalculationSheet(
    show: Boolean,
    sources: List<CalculationSource>,
    enabled: Set<String>,
    onToggle: (String, Boolean) -> Unit,
    onDismissRequest: () -> Unit,
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // 组顺序按来源顺序（先食神谱、后图鉴）：groupBy 用的是 LinkedHashMap。
    val groups = remember(sources) { sources.groupBy { it.group } }
    AppBottomSheet(
        show = show,
        title = "售后服务",
        onDismissRequest = onDismissRequest,
        // 开关项不多，列表拖到尽头继续下滑就收起弹层，省得找关闭按钮。
        enableNestedScroll = true,
    ) {
        if (sources.isEmpty()) {
            // 能量喵这类没有食神谱、也没有图鉴的卡：说明为什么这里是空的。
            Text(
                text = "这张卡目前没有其它参与计算的项目",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onBackgroundVariant,
                textAlign = TextAlign.Center,
            )
            return@AppBottomSheet
        }
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            // 左右边距由弹层自己的 insideMargin 负责，这里只留上下。
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp + navigationBarBottom),
        ) {
            groups.forEach { (group, groupSources) ->
                item(key = "group-$group") {
                    Text(
                        text = group,
                        modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 6.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                }
                itemsIndexed(groupSources, key = { _, source -> source.id }) { _, source ->
                    AppCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        cornerRadius = 20.dp,
                        // 同其它弹层：换成弹层内容卡底色才能分辨出卡片边界。
                        colors = CardDefaults.defaultColors(color = sheetCardColor()),
                    ) {
                        SwitchPreference(
                            title = source.title,
                            summary = source.summary.ifBlank { null },
                            checked = source.id in enabled,
                            onCheckedChange = { enabled -> onToggle(source.id, enabled) },
                        )
                    }
                }
            }
        }
    }
}

/**
 * 附加说明弹层（标题用「小贴士」）：不套卡，整段直接按 Markdown 渲染。
 *
 * 数据是 CSV 里第一个 🤔 标题往后的全部小节（含之后出现的其它小节），
 * 所以这里必须保留 `## 标题` 与列表结构，交给 [MarkdownText] 排版。
 */
@Composable
internal fun CardNotesSheet(
    show: Boolean,
    notes: String,
    onDismissRequest: () -> Unit,
) {
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    AppBottomSheet(
        show = show,
        title = "小贴士",
        onDismissRequest = onDismissRequest,
        // 说明再长也不该一滑到底就把弹层带下去。
        enableNestedScroll = false,
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 16.dp + navigationBarBottom),
        ) {
            item(key = "notes") {
                MarkdownText(markdown = notes, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
