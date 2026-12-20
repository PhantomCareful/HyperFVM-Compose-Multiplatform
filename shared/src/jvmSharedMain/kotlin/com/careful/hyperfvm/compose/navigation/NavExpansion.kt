package com.careful.hyperfvm.compose.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.careful.hyperfvm.compose.platform.supportsExpansionTransition
import top.yukonga.miuix.kmp.nav.transition.NavTransitionCorners
import top.yukonga.miuix.kmp.nav.transition.navTransitionSource

/**
 * 全站卡片的默认圆角：与 AppCard 的 20dp 一致，展开的起点才能贴合卡片轮廓。
 * 使用 miuix 默认 16dp 圆角的卡片或卡内行要显式传 `CardDefaults.CornerRadius`，
 * 卡内行再用 `corners` 区分贴着卡片外缘的角与和相邻行拼接的直边。
 */
private val ExpansionSourceCornerRadius: Dp = 20.dp

/**
 * 预测 [route] 这次点击实际会入栈的 key，供 [navExpansionSource] 绑定。
 *
 * miuix 的展开转场按完整的 destination key 匹配源：绑定时的 route 必须和真正
 * 入栈的 key 相等。可重复路由（[Route.Repeatable]）在同一页面已经占着返回栈时
 * 会换一个实例号入栈（见 [Navigator.push]），入口在组合时就按占用情况先算好
 * 这个 key（具体规则见 [Navigator.expansionTargetOf]），绑定与点击共用同一份，
 * 转场才能对上号。否则会出现「先开过 A 的详情页、再从别的页面点 A 的入口时
 * 一镜到底丢失」——绑定的是 `instance = 0` 的 key，入栈的却是换了号的那份。
 *
 * 尤其注意栈顶就是同一页面时复用栈顶 key 的规则：深栈逐层退出时，下层页面被
 * NavDisplay 裁出后重建，入口换新号会让 miuix 找不到这次进入捕获的锚点，
 * 返回的收缩动画全部退化成默认转场。
 *
 * 占用情况只在入口首次组合时用 [Snapshot.withoutReadObservation] 快照一次，
 * 之后不随返回栈重组：push 提交后那一份页面已经进了栈，若订阅，所有没换过
 * 号的同类入口会在同一帧改绑到新实例号——NavDisplay 捕获本次转场锚点时按
 * 点击时激活的 binding 找源，绑定刚被换掉就找不到，展开反而退化成默认转场
 * （表现为「点哪张卡丢哪张卡的一镜到底」）。入口只在本页处于栈顶时才能被
 * 点击，期间栈里不会新增同页面，快照是准确的；页面被 NavDisplay 裁出后重建
 * 时 remember 会重新快照。非可重复路由、或调用方已显式指定了实例号时原样返回。
 */
@Composable
fun <T : Route> rememberNavExpansionTarget(route: T): T {
    if (route !is Route.Repeatable || route.instance != 0L) return route
    val navigator = LocalNavigator.current
    val target = remember(route, navigator) {
        Snapshot.withoutReadObservation { navigator.expansionTargetOf(route) }
    }
    @Suppress("UNCHECKED_CAST")
    // withInstance 在各子类里都是 copy，运行时类型与 T 一致。
    return target as T
}

/**
 * 把 [route] 对应的二级页绑定到当前组件的「一镜到底」展开转场。
 *
 * 是否展开由设置里的「转场样式」全局决定：只有选「一镜到底」时目标路由才走
 * `NavTransitions.Expansion`，源才会真正参与动画；默认与安卓原生两档下源节点
 * 会静默跳过，不产生任何效果。即便在「一镜到底」档，这次入栈没有源（弹层里的
 * 跳转、外部链接直达、返回栈恢复）或容器色不是不透明色时，miuix 也会自动退回
 * 默认转场，不会留下空动画。
 *
 * 可重复路由的入口必须传 [rememberNavExpansionTarget] 算出的结果，不能自己
 * 重新构造 `Route.CardDetail(...)`：入口绑定的 key 要跟这次入栈实际使用的
 * key 完全相等，miuix 才能按 key 找到源（原因见 [rememberNavExpansionTarget]）。
 *
 * 必须挂在组件自身的外边距之后、背景与裁切之前：源节点记录的是它之后的整棵内容。
 * 弹层（NavDisplay 之外）里不能挂，会触发 miuix 的断言。
 *
 * [containerColor] 传组件自身的底色（卡片即 `MiuixTheme.colorScheme.surfaceContainer`、
 * 气泡即 `colors.color`）：展开时新页面从这个颜色过渡到宿主背景，底色对不上会在
 * 起手一帧出现色差。不传时 miuix 退回用宿主背景色，仍能正常展开。
 *
 * [corners] 描述四角的圆角：整张卡或整行入口用默认的 [cornerRadius] 即可；卡内某一行
 * 作入口时，贴着卡片外缘的角取卡片圆角，与相邻行拼接的边传 0.dp（首行上两角、末行
 * 下两角、中间行四角全 0），展开的轮廓才能贴合点击的那一行。
 *
 * [sourceKey] 默认用 [route] 自己的 id：三级以上返回栈里，非相邻的下层页面会被
 * NavDisplay 按相对深度裁出组合，源节点连同它捕获的锚点一起失效；回到那一层
 * 时节点是重建的，miuix 只有拿到 sourceKey 才会把旧锚点重连到新节点上，返回的
 * 收缩动画才拿得到起点。同一 origin 内同一目标挂了多个入口时（例如仪表盘两张卡
 * 与内容直达的气泡都指向同一页），按压激活的源优先；miuix 重连时按 sourceKey
 * 区分同页的多个源，各入口必须传互不相同的 sourceKey，才能找回被按下的那一个。
 *
 * Android 12 及更早的系统上 miuix 的展开渲染实测异常（见 [supportsExpansionTransition]），
 * 这些设备上直接不挂源：连源图层的捕获与 retain 都省掉，设置里的「一镜到底」
 * 也会退回默认转场。
 */
fun Modifier.navExpansionSource(
    route: Route,
    cornerRadius: Dp = ExpansionSourceCornerRadius,
    corners: NavTransitionCorners = NavTransitionCorners(cornerRadius),
    containerColor: Color = Color.Unspecified,
    sourceKey: String = route.id,
): Modifier = if (supportsExpansionTransition) {
    navTransitionSource(
        route = route,
        cornerRadius = cornerRadius,
        containerColor = containerColor,
        corners = corners,
        sourceKey = sourceKey,
    )
} else {
    this
}
