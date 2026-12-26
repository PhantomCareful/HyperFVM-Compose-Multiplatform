pluginManagement {
    repositories {
        google {
            content {
                includeGroupByRegex("com\\.android.*")
                includeGroupByRegex("com\\.google.*")
                includeGroupByRegex("androidx.*")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}
plugins {
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "HyperFVMCompose"
include(":app")
// :miuix-nav 是 miuix-nav 0.9.5-rc06 的本地源码 fork（带动画的栈顶替换）。
include(":miuix-nav")
// :shared 是双端共用的 UI + 数据层（KMP），:desktop 是 Windows 入口。
include(":shared")
include(":desktop")
 