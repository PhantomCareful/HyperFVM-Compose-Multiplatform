package com.careful.hyperfvm.compose.component.bilibili

/**
 * 登录态失效后，公告页与合集页顶部那张WarningCard的文案。
 *
 * 登录过期只影响「以账号身份请求」这一件事：接口会自动回退到免登录方式，
 * 功能本身不受影响，所以只亮卡提醒，不弹窗打断阅读。
 */
const val BiliSessionExpiredTip =
    "登录已过期，当前已回退为免登录方式获取更新公告。请点击右上角的按钮重新登录。"
