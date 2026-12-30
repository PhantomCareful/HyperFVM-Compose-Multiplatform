package com.careful.hyperfvm.compose.data.bilibili

/**
 * 一次极验（Geetest）验证的会话参数。
 *
 * 来自发码接口返回的 `recaptcha_url` 查询串，或 safecenter 的 preCapture 兜底接口；
 * 三项缺一不可，都是拿去初始化极验页面的配置。
 */
data class GeetestChallenge(
    val gt: String,
    val challenge: String,
    val token: String,
)

/** 极验验证通过后拿到的结果，重新发码时原样回传给服务端。 */
data class GeetestProof(
    val challenge: String,
    val validate: String,
    val seccode: String,
    val token: String,
)
