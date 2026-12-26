// Copyright 2026, compose-miuix-ui contributors
// SPDX-License-Identifier: Apache-2.0

package top.yukonga.miuix.kmp.nav.core

/**
 * 带动画栈顶替换（replace）的转场方向，由实现了 [NavReplaceAnimated] 的路由给出。
 */
enum class NavReplaceDirection {
    /** 向前：按入栈（push）方向的转场播放。 */
    Forward,

    /** 向后：按出栈（pop）方向的转场反向播放。 */
    Backward,
}

/**
 * 标记一个 [NavKey] 在作为「栈顶替换」的新目标时需要带动画过渡，而不是原版的瞬时切换。
 *
 * 仅当 `navigator.replace(newKey)` 造成的栈变化恰好是单步替换（[top.yukonga.miuix.kmp.nav.runtime.NavChange.Replace]，
 * 即栈长度不变、仅栈顶 key 被换掉），且新栈顶实现了本接口并返回非空 [replaceDirection] 时生效：
 * - [NavReplaceDirection.Forward]：旧栈顶从顶层退为被覆盖层（d: 0 -> 1），新栈顶从 d = -1 进入顶层，
 *   与普通 push 的深度轨迹一致，一镜到底据此以新目标的 `navTransitionSource` 为锚点展开；
 * - [NavReplaceDirection.Backward]：旧栈顶从顶层滑出（d: 0 -> -1，isRemoving），新栈顶从被覆盖层回到顶层
 *   （d: 1 -> 0），并借 [NavPresentation.changeOverride] 把变化类型临时覆写为 [NavChange.Pop]，
 *   让按方向分派的转场（如 `CrossActivityTransition`）走 pop 分支，即普通的「返回」动效。
 *
 * 路由通过 `copy` 之类的值拷贝更新参数时须保留该属性；它不参与路由 id（存档恢复后回到默认的 null，
 * 视为普通无动画替换）。
 */
interface NavReplaceAnimated {
    /** 本次替换的转场方向；`null` 表示不启用带动画的替换。 */
    val replaceDirection: NavReplaceDirection? get() = null
}
