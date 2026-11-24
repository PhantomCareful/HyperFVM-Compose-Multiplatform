import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * 本地 vendored miuix-glass（0.9.5-beta04 源码 + 上游 close rebound 修复）。
 *
 * 为什么不让 Maven 依赖：beta04 是 Maven Central 上最新的版本，但顶栏玻璃按钮的菜单
 * 收起回弹（面板消失后按钮接着按残余几何/速度弹回）是上游 commit 03d1578
 * "fix(glass): preserve closing rebound on anchor button" 才有的（2026-11-24 10:50，
 * 晚于 beta04 发布），beta04 里面板收起只剩 80ms 淡出，观感生硬。
 * 这里直接内嵌 beta04 的 miuix-glass 源码并打上该补丁，等上游发 beta05 后
 * 删掉本模块、依赖换回 libs.miuix.glass 即可。
 *
 * 源码与官方模块一一对应（36 个文件全部在 commonMain），跨模块引用
 * （miuix-blur/material/ui 及经 miuix-ui 传递的 miuix-icons）均为公开 API。
 */
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    // namespace 与官方 AAR 的 top.yukonga.miuix.kmp.glass 错开：只影响本模块生成的
    // R/BuildConfig 与 manifest 包名，Kotlin 源码包名仍与官方一致。
    android {
        namespace = "com.careful.hyperfvm.compose.miuixglass"
        compileSdk {
            version = release(37) {
                minorApiLevel = 2
            }
        }
        minSdk = 31
        compilations.configureEach {
            compileTaskProvider.configure {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_21)
                }
            }
        }
    }

    jvm("desktop") {
        compilerOptions {
            jvmTarget.set(JvmTarget.JVM_21)
        }
    }

    sourceSets {
        commonMain.dependencies {
            // 与官方 miuix-glass 模块的依赖声明保持一致（api 对下游透传）。
            api(libs.miuix.blur)
            api(libs.miuix.material)
            api(libs.miuix.ui)
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.animation)
            implementation(compose.ui)
            // miuix-nav 内部依赖它，玻璃组件的返回手势也要用 NavigationEventInfo。
            implementation("androidx.navigationevent:navigationevent-compose:1.2.0")
        }
    }
}
