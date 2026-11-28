package com.careful.hyperfvm.compose.navigation

import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.staticCompositionLocalOf
import top.yukonga.miuix.kmp.nav.core.NavBackStack
import top.yukonga.miuix.kmp.nav.core.NavKey
import top.yukonga.miuix.kmp.nav.core.navBackStackOf

/**
 * 轻量的返回栈封装，支持 push / replace / pop / popUntil。
 *
 * 与 miuix 示例里的同名类一致：栈本身是 [NavBackStack]（一个 SnapshotStateList），
 * 所以增删会自动触发 NavDisplay 重组。
 */
class Navigator(
    val backStack: NavBackStack,
) {

    /**
     * 实例号发生器。用 [System.nanoTime] 起步再自增：进程重启后从存档恢复的旧实例号
     * 一定小于新值，同一页面再入栈时不会和栈里已有的那一份撞 key。
     */
    private var instanceSeed = System.nanoTime()

    /** 分配一个新的实例号；入口预测叠层 key 时使用（见 rememberNavExpansionTarget）。 */
    internal fun newInstance(): Long = instanceSeed++

    /**
     * 入栈。
     *
     * 可重复路由（[Route.Repeatable]）优先按自身带的实例号入栈：入口卡片的「一镜到底」
     * 起点绑定的是入口当时拿到的 key——同一页面已经在栈里时，入口会用
     * [rememberNavExpansionTarget] 预分配实例号，绑定与这里入栈必须是同一个 key，
     * miuix 才能按 key 找到源。只有没预分配（实例号为 0）且同一页面已在栈里时
     * 才在这里补一个，这一次没有匹配的起点，转场自动退回默认样式，不影响叠层。
     *
     * 其余路由保持去重：已在栈里的 key 直接跳过，避免重复内容 key 被运行时拒绝。
     */
    fun push(key: NavKey) {
        if (key is Route.Repeatable) {
            val top = backStack.lastOrNull()
            if (top is Route.Repeatable && top.pageId == key.pageId) return
            backStack.add(
                if (key.instance != 0L || !occupies(key.pageId)) key
                else key.withInstance(newInstance()),
            )
            return
        }
        if (key !in backStack) {
            backStack.add(key)
        }
    }

    /** 返回栈里是否已经有 [pageId] 标识的页面（不管实例号）。 */
    fun occupies(pageId: String): Boolean =
        backStack.any { it is Route.Repeatable && it.pageId == pageId }

    /**
     * 入口预测这次点击实际会入栈的 key（供 rememberNavExpansionTarget 使用）。
     *
     * - 栈顶就是同一页面：复用栈顶那份的 key。页面被 NavDisplay 按深度裁出组合后
     *   重建时（深栈逐层退出），miuix 靠 binding.destination 找到这次进入捕获的
     *   锚点并把旧源重连到新节点，返回的收缩动画才拿得到起点；换新号就找不到。
     *   栈顶那份就是「这个入口上次进入后留在下一层」的那份，它被 pop 之后
     *   同一个 key 可以再次入栈，绑定与入栈仍然一致。
     * - 栈里别处已有同一页面（作为更深层的祖先）：分配新实例号，保证 key 唯一。
     * - 都没有：原样返回（通常是 `instance = 0`）。
     */
    internal fun expansionTargetOf(route: Route.Repeatable): Route.Repeatable {
        val top = backStack.lastOrNull()
        return when {
            top is Route.Repeatable && top.pageId == route.pageId -> top
            occupies(route.pageId) -> route.withInstance(newInstance())
            else -> route
        }
    }

    fun replace(key: NavKey) {
        if (backStack.isNotEmpty()) {
            backStack[backStack.lastIndex] = key
        } else {
            backStack.add(key)
        }
    }

    /** 出栈；栈只剩一个元素时不动，保证根页面始终存在。 */
    fun pop() {
        if (backStack.size > 1) {
            backStack.removeLastOrNull()
        }
    }

    fun popUntil(predicate: (NavKey) -> Boolean) {
        while (backStack.size > 1 && !predicate(backStack.last())) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    fun current(): NavKey? = backStack.lastOrNull()

    fun canGoBack(): Boolean = backStack.size > 1
}

/** 供各级页面取出导航器的 CompositionLocal。 */
val LocalNavigator = staticCompositionLocalOf<Navigator> {
    error("No Navigator provided!")
}

/**
 * 返回栈的 Bundle 存档。
 *
 * [NavKey] 不是 Parcelable，不能直接交给 `rememberSaveable`，所以只存 [Route.id]
 * 字符串，恢复时用 [Route.fromId] 反查回原来的 data object。
 * 存档为空时回到根页面，保证 `NavDisplay` 拿到的永远不是空栈。
 */
val NavBackStackSaver: Saver<NavBackStack, Any> = listSaver<NavBackStack, String>(
    save = { stack -> stack.mapNotNull { (it as? Route)?.id } },
    restore = { ids ->
        val keys: List<NavKey> = ids.mapNotNull(Route::fromId)
        navBackStackOf(*keys.ifEmpty { listOf(Route.Main) }.toTypedArray())
    },
)
