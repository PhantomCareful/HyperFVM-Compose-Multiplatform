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
// :shared 是双端共用的 UI + 数据层（KMP），:desktop 是 Windows 入口。
include(":shared")
include(":desktop")
// 本地 vendored miuix-glass：Maven 最新 0.9.5-beta04 缺少菜单收起回弹修复
// （上游 commit 03d1578），先内嵌源码顶上，等 beta05 发布后删掉本模块换回 Maven。
include(":miuix-glass-local")
 