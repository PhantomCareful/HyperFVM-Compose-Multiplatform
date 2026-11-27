package com.careful.hyperfvm.compose.navigation

import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.platform.supportsExpansionTransition
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource

/** 全站卡片的圆角：与 AppCard 的 20dp 一致，展开的起点才能贴合卡片轮廓。 */
private val ExpansionSourceCornerRadius: Dp = 20.dp

/**
 * 把 [route] 对应的二级页绑定到当前组件的「一镜到底」展开转场。
 *
 * 只负责标记源：动画由目标页 entry 上的 `NavTransitions.Expansion` 驱动，
 * 目标页没开 Expansion、或这次入栈根本没有源（弹层里的跳转、外部链接直达、
 * 返回栈恢复）时，miuix 会自动退回默认转场，不会留下空动画。
 *
 * 必须挂在卡片自身的外边距之后、背景与裁切之前：源节点记录的是它之后的整棵内容。
 * 弹层（NavDisplay 之外）里不能挂，会触发 miuix 的断言。
 *
 * [sourceKey] 用 [route] 自己的 id：三级以上返回栈里，非相邻的下层页面会被
 * NavDisplay 按相对深度裁出组合，源节点连同它捕获的锚点一起失效；回到那一层
 * 时节点是重建的，miuix 只有拿到 sourceKey 才会把旧锚点重连到新节点上，返回的
 * 收缩动画才拿得到起点。route.id 在同一 origin 内对同一目标唯一（`instance` 为 0
 * 时就是页面标识），同一目标挂多张卡这种极端情况退化为默认转场，不影响功能。
 *
 * Android 12 及更早的系统上 miuix 的展开渲染实测异常（见 [supportsExpansionTransition]），
 * 这些设备上直接不挂源：连源图层的捕获与 retain 都省掉，目标页那边也会退回默认转场。
 */
fun Modifier.navExpansionSource(
    route: Route,
    cornerRadius: Dp = ExpansionSourceCornerRadius,
): Modifier = if (supportsExpansionTransition) {
    navTransitionSource(
        route = route,
        cornerRadius = cornerRadius,
        sourceKey = route.id,
    )
} else {
    this
}
