package com.careful.hyperfvm.compose.navigation

/**
 * 精简包（hyperfvm.extraFeature=false）：没有可选一级版块。
 *
 * 与 src/extraFull 里的同名文件二选一编译（见 shared/build.gradle.kts），
 * 含版块实现的源码目录不参与编译，因此安装包里不会出现它的任何代码。
 */
internal val OptionalMainTabEntry: OptionalMainTab? = null
