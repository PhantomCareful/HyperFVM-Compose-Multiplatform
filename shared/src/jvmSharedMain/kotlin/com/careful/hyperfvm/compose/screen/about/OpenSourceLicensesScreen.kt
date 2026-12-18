package com.careful.hyperfvm.compose.screen.about

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.component.card.TipsCard
import com.careful.hyperfvm.compose.screen.ScreenScaffold
import com.careful.hyperfvm.compose.shared.Res
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme

/** 许可证文本所在的资源目录（Compose Resources 的 files 区，双端同一路径）。 */
private const val LegalResourceDir = "files/legal"

/**
 * App 内置的许可证副本文件名。
 *
 * 这两份是仓库根 LICENSE / NOTICE 的逐字节副本：根目录那两份供 GitHub 识别与仓库阅读，
 * 资源目录这两份打进安装包。Apache-2.0 第 4 条要求分发时附带许可证副本，
 * 所以「关于」页要有入口能让使用者随时读到。
 */
private const val LicenseFileName = "LICENSE.txt"
private const val NoticeFileName = "NOTICE.txt"

/**
 * 开源许可页：展示 Apache License 2.0 全文与 NOTICE 声明。
 *
 * 文本在进入页面时从 Compose Resources 读一次并常驻；两份正文都较长，
 * 独立页面有足够的滚动空间，不再受弹层高度限制。
 */
@Composable
fun OpenSourceLicensesScreen(onBack: () -> Unit) {
    var licenseText by remember { mutableStateOf<String?>(null) }
    var noticeText by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val (license, notice) = withContext(Dispatchers.IO) {
            readLegalText(LicenseFileName) to readLegalText(NoticeFileName)
        }
        licenseText = license
        noticeText = notice
    }

    ScreenScaffold(
        title = "开源许可",
        subtitle = "Apache License 2.0",
        // 二级页没有外层 Pager 的底栏，底部安全区由内层 Scaffold 自己吃。
        outerPadding = PaddingValues(0.dp),
        onBack = onBack,
    ) { padding ->
        LazyColumn(
            // 铺满内容区：内容不满一屏时，空白处的手势也要能进列表，滚动与顶栏折叠才会响应。
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                top = padding.calculateTopPadding() + 12.dp,
                bottom = padding.calculateBottomPadding(),
            ),
        ) {
            item(key = "tips") {
                TipsCard(
                    "HyperFVM 以 Apache License 2.0 授权，以下文本随应用一同分发，" +
                        "内容与项目仓库中的 LICENSE 和 NOTICE 文件一致。",
                )
            }

            val license = licenseText
            if (license == null) {
                item(key = "loading") {
                    AboutContentCard {
                        Text(
                            text = "正在读取许可证文本…",
                            modifier = Modifier.padding(16.dp),
                            color = MiuixTheme.colorScheme.onSurfaceSecondary,
                            fontSize = MiuixTheme.textStyles.body2.fontSize,
                        )
                    }
                }
            } else {
                item(key = "license") {
                    AboutContentCard {
                        LegalSection(
                            title = "Apache License, Version 2.0",
                            body = license,
                        )
                    }
                }
                item(key = "notice") {
                    AboutContentCard {
                        LegalSection(
                            title = "NOTICE",
                            body = noticeText.orEmpty(),
                        )
                    }
                }
            }
        }
    }
}

/** 读取一份许可证文本；资源缺失时返回可读的提示，不让页面在展示环节崩掉。 */
private suspend fun readLegalText(name: String): String =
    runCatching { Res.readBytes("$LegalResourceDir/$name").decodeToString() }
        .getOrElse { "读取 $name 失败：${it.message ?: "未知错误"}" }

/** 一节许可证文本：标题 + 正文，装在内容卡里。 */
@Composable
private fun LegalSection(title: String, body: String) {
    val style = MiuixTheme.textStyles.body2
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
    ) {
        Text(
            text = title,
            modifier = Modifier.padding(bottom = 8.dp),
            color = MiuixTheme.colorScheme.onSurfaceContainer,
            fontSize = MiuixTheme.textStyles.title3.fontSize,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = body,
            color = MiuixTheme.colorScheme.onSurfaceContainer,
            fontSize = style.fontSize,
            lineHeight = style.fontSize * 1.45f,
        )
    }
}
