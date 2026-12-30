package com.careful.hyperfvm.compose.data.bilibili

/** 短信登录手机号前的国际冠码。 */
internal data class BiliDialPrefix(val name: String, val code: Int)

/**
 * 手机号前的国际冠码选项：只保留中国大陆与港澳台四项，名称与顺序取自哔哩哔哩 passport 官方接口
 * `https://passport.bilibili.com/web/generic/country/list`，首条为默认选中的中国大陆。
 */
internal val BiliDialPrefixes: List<BiliDialPrefix> = listOf(
    BiliDialPrefix("中国大陆", 86),
    BiliDialPrefix("中国香港特别行政区", 852),
    BiliDialPrefix("中国澳门特别行政区", 853),
    BiliDialPrefix("中国台湾", 886),
)
