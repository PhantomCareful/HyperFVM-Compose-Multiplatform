package com.careful.hyperfvm.compose.component.meishi

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.meishi.MeishiAccount
import com.careful.hyperfvm.compose.data.meishi.MeishiAccounts
import com.careful.hyperfvm.compose.platform.LocalAppEnv
import com.careful.hyperfvm.compose.platform.LocalToaster
import com.careful.hyperfvm.compose.ui.AppBottomSheet
import com.careful.hyperfvm.compose.ui.AppCard
import com.careful.hyperfvm.compose.ui.AppIcons
import com.careful.hyperfvm.compose.ui.AppTopBarIcon
import com.careful.hyperfvm.compose.ui.AppTopBarIconButton
import com.careful.hyperfvm.compose.ui.sheetCardColor
import top.yukonga.miuix.kmp.basic.BasicComponentDefaults
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Checkbox
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.PressFeedbackType

/** 已绑定在 App 里的账号卡片上附带的说明。 */
private const val BoundAccountHint = "（已添加，无需重复绑定）"

/** 弹层内容默认的底部留白（导航栏安全区之外），与其它弹层一致。 */
private val ImportSheetBottomPadding = 16.dp

/** 复选框与文字之间的间距，与收件箱多选卡一致。 */
private val ImportCheckboxGap = 12.dp

/**
 * 还原数据时的账号选择弹层：备份里的每个账号一张卡，默认全选未绑定的账号。
 *
 * 左上角全选按钮（非全选 → 全选，全选 → 全不选），右上角确认按钮。
 * 已经绑定在 App 里的账号卡片禁用，并在角色 ID 后注明无需重复绑定；
 * 点确认后先收起弹层，等退场动画播完再入库，避免退场期间卡片闪成已添加态。
 *
 * @param accounts 备份里解析出的候选账号（父级收起退场后才清空，动画面板里要一直有内容）。
 * @param onDismissFinished 弹层彻底收起后的回调，父级据此清空候选列表。
 */
@Composable
internal fun MeishiImportSheet(
    show: Boolean,
    accounts: List<MeishiAccount>,
    onDismissRequest: () -> Unit,
    onDismissFinished: () -> Unit = {},
) {
    val env = LocalAppEnv.current
    val toaster = LocalToaster.current
    val store = remember(env) { MeishiAccounts.of(env) }
    val navigationBarBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    // 备份里自己重复的 openid 只留第一条，避免同一账号出现两张卡。
    val candidates = remember(accounts) { accounts.distinctBy { it.openId } }
    val existingIds = store.accounts.mapTo(mutableSetOf()) { it.openId }
    val selectableIds = candidates
        .filterNot { it.openId in existingIds }
        .map { it.openId }
        .toSet()

    // 默认全选：只能勾未绑定的账号，已绑定的本来就不进勾选集合。
    // 每次拿到新的备份内容（accounts 换了一份）都重新初始化。
    var selectedIds by remember(accounts) { mutableStateOf(selectableIds) }
    val allSelected = selectableIds.isNotEmpty() && selectedIds.containsAll(selectableIds)

    // 确认后先收起弹层，退场动画播完再入库：退场期间卡片不能立刻变成已添加态。
    var pendingImport by remember { mutableStateOf<List<MeishiAccount>?>(null) }

    fun confirm() {
        val selected = candidates.filter { it.openId !in existingIds && it.openId in selectedIds }
        // 一个都没选也直接收起：点对勾就是确认关闭，不拦着用户。
        if (selected.isNotEmpty()) pendingImport = selected
        onDismissRequest()
    }

    AppBottomSheet(
        show = show,
        title = "选择需要导入的账号",
        startAction = {
            AppTopBarIconButton(
                onClick = { selectedIds = if (allSelected) emptySet() else selectableIds },
                enabled = selectableIds.isNotEmpty(),
            ) {
                AppTopBarIcon(
                    base = AppIcons.SelectAll,
                    glass = AppIcons.GlassSelectAll,
                    contentDescription = if (allSelected) "全不选" else "全选",
                )
            }
        },
        endAction = {
            AppTopBarIconButton(onClick = { confirm() }) {
                AppTopBarIcon(
                    base = AppIcons.Ok,
                    glass = AppIcons.GlassOk,
                    contentDescription = "确认导入",
                )
            }
        },
        onDismissRequest = onDismissRequest,
        // 内容可滚动：禁用下滑关闭，只保留拖手柄与返回手势，避免滑到尽头时误把面板拖下去。
        enableNestedScroll = false,
        onDismissFinished = {
            val pending = pendingImport
            pendingImport = null
            if (pending != null) {
                val (added, _) = store.importMissing(pending)
                toaster.show("导入完成：新增${added}条")
            }
            onDismissFinished()
        },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(bottom = ImportSheetBottomPadding + navigationBarBottom),
        ) {
            candidates.forEachIndexed { index, account ->
                if (index > 0) Spacer(modifier = Modifier.height(MeishiCardGap))
                val bound = account.openId in existingIds
                ImportAccountCard(
                    account = account,
                    bound = bound,
                    checked = !bound && account.openId in selectedIds,
                    onToggle = {
                        selectedIds = if (account.openId in selectedIds) {
                            selectedIds - account.openId
                        } else {
                            selectedIds + account.openId
                        }
                    },
                )
            }
        }
    }
}

/**
 * 选择弹层里的一张账号卡：左侧复选框，右侧角色 ID（标题）与所在区服（摘要）。
 *
 * 已绑定过的账号整卡禁用：复选框置灰，角色 ID 后面直接拼上一段说明。
 * 角色 ID 允许多行显示，长了换行而不是省略。
 * 禁用卡必须把 [PressFeedbackType] 设为 None，否则 miuix 的 Card 即使不传 onClick
 * 也会挂上 Sink 按压反馈，看起来像还能点。
 */
@Composable
private fun ImportAccountCard(
    account: MeishiAccount,
    bound: Boolean,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AppCard(
        modifier = modifier.fillMaxWidth(),
        cornerRadius = MeishiCardCornerRadius,
        colors = CardDefaults.defaultColors(color = sheetCardColor()),
        pressFeedbackType = if (bound) PressFeedbackType.None else PressFeedbackType.Sink,
        showIndication = !bound,
        onClick = if (bound) null else onToggle,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(BasicComponentDefaults.InsideMargin),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // 整卡接管点击，复选框只负责显示，避免一行里出现两套点击目标。
            Checkbox(
                state = if (checked) ToggleableState.On else ToggleableState.Off,
                enabled = !bound,
                onClick = null,
            )
            Spacer(modifier = Modifier.width(ImportCheckboxGap))
            Column(modifier = Modifier.weight(1f)) {
                // 已绑定的账号把说明直接拼在角色 ID 后面，同一个字号、允许换行。
                Text(
                    text = account.playerName.ifBlank { UnknownPlayerName } +
                        if (bound) BoundAccountHint else "",
                    fontSize = MiuixTheme.textStyles.headline1.fontSize,
                    fontWeight = FontWeight.Medium,
                    color = if (bound) {
                        MiuixTheme.colorScheme.onSurfaceContainerVariant
                    } else {
                        MiuixTheme.colorScheme.onSurfaceContainer
                    },
                )
                Text(
                    text = account.serverName.ifBlank { UnknownServerName },
                    fontSize = MiuixTheme.textStyles.body2.fontSize,
                    color = MiuixTheme.colorScheme.onSurfaceContainerVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}
