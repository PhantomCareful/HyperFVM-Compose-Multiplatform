package com.careful.hyperfvm.compose.platform

/**
 * App 版本的完整展示文案：`vA.B.C(版本号) | Release` 或 `vA.B.C(版本号) | Beta`。
 *
 * vA.B.C 中 C 为 0 是正式版（Release），其余都按内测版（Beta）处理；
 * 版本名缺失第三段（异常值）时同样按 Beta。
 */
fun formatAppVersion(versionName: String, versionCode: Long): String {
    val name = versionName.trim().removePrefix("v").removePrefix("V")
    return "v$name($versionCode) | ${releaseChannel(name)}"
}

/** 版本名对应的发布通道：第三段为 0 是 Release，否则 Beta。 */
private fun releaseChannel(versionName: String): String {
    val parts = versionName.trim().removePrefix("v").removePrefix("V").split('.')
    val patch = parts.getOrNull(2)
        ?.substringBefore('(')
        ?.substringBefore('-')
        ?.trim()
    return if (patch == "0") "Release" else "Beta"
}
