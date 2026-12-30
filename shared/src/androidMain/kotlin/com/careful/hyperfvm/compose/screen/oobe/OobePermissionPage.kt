package com.careful.hyperfvm.compose.screen.oobe

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.screen.settings.permissionCards
import com.careful.hyperfvm.compose.screen.settings.rememberPermissionStates

/** 权限申请页顶部的说明文案：与 Java 版一致，只是路径写成 Compose 版实际入口（设置页的授权检查）。 */
private const val OobePermissionTips =
    "为了您能使用HyperFVM的完整功能，建议您提前授予如下权限。HyperFVM不会收集您的任何个人隐私，请放心使用。\n" +
        "后续您也可以在设置页的授权检查处随时撤回授予的权限。"

@Composable
actual fun OobePermissionPage(onBack: () -> Unit, onNext: () -> Unit) {
    val context = LocalContext.current
    val states = rememberPermissionStates()
    OobePageScaffold(title = "权限申请", onBack = onBack, onNext = onNext) {
        item(key = "tips") {
            TipsCard(tips = OobePermissionTips)
        }
        // 四张授权卡与授权检查页共用：回到前台时状态会自动刷新。
        permissionCards(context, states)
    }
}
