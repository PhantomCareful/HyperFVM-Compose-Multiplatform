package com.careful.hyperfvm.compose.component.bilibili

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.data.bilibili.GeetestChallenge
import com.careful.hyperfvm.compose.data.bilibili.GeetestProof
import com.careful.hyperfvm.compose.ui.AppDialog
import com.careful.hyperfvm.compose.ui.AppDialogButton
import com.careful.hyperfvm.compose.ui.AppDialogButtonRole
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/**
 * 桌面端的极验弹窗：桌面没有系统 WebView，承载不了极验页面。
 *
 * 实际流程里 [com.careful.hyperfvm.compose.screen.bilibili.BiliLoginScreen] 在桌面端
 * 遇到极验需求会直接提示改用扫码登录，不会走到这里；这层只为满足 expect 声明
 * 留一个明确的降级提示，避免误以为卡死。
 */
@Composable
actual fun GeetestDialog(
    challenge: GeetestChallenge,
    onSuccess: (GeetestProof) -> Unit,
    onFailed: (String) -> Unit,
    onDismissRequest: () -> Unit,
) {
    AppDialog(
        show = true,
        title = "安全验证",
        onDismissRequest = onDismissRequest,
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "当前平台暂不支持极验安全验证，请使用扫码登录。",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                color = MiuixTheme.colorScheme.onSurfaceSecondary,
                fontSize = MiuixTheme.textStyles.body1.fontSize,
                textAlign = TextAlign.Center,
            )
            AppDialogButton(
                text = "知道了",
                onClick = onDismissRequest,
                modifier = Modifier.fillMaxWidth(),
                role = AppDialogButtonRole.Primary,
            )
        }
    }
}
