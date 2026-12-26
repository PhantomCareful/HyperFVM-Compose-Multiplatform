import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * miuix-nav 0.9.5-rc06 的本地源码模块（fork）。
 *
 * 原版 `replace` 是瞬时切换（没有任何转场动画），而防御卡详情页的「上一张 / 下一张」需要
 * 带动画的栈顶替换：普通转场下正/反向走 push/pop 曲线，一镜到底下以翻页按钮为锚点展开。
 * 引擎改动集中在 NavPresentation / LiveNavTransitionScope / NavDisplay 三个文件，其余源码
 * 与上游 0.9.5-rc06 保持一致，等上游支持后再移除本模块换回 Maven 依赖。
 */
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    android {
        namespace = "com.careful.hyperfvm.compose.miuixnav"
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
        // skikoMain：桌面（JVM + Skiko）与 Android 共用的 expect/actual 声明在 commonMain，
        // 非 Android 实现放这里，由 desktopMain 依赖。
        val skikoMain by creating {
            dependsOn(commonMain.get())
        }
        val desktopMain by getting {
            dependsOn(skikoMain)
        }

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.animation)
            implementation(compose.ui)

            api(libs.miuix.squircle)
            implementation(libs.miuix.material)
            // 与上游 miuix-nav 0.9.5-rc06 的依赖保持一致（见 maven .module 元数据）。
            api("androidx.navigationevent:navigationevent-compose:1.2.0")
            api("org.jetbrains.androidx.lifecycle:lifecycle-runtime:2.11.0")
            api("org.jetbrains.androidx.lifecycle:lifecycle-runtime-compose:2.11.0")
            api("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel:2.11.0")
            api("org.jetbrains.androidx.lifecycle:lifecycle-viewmodel-compose:2.11.0")
            implementation("org.jetbrains.kotlinx:kotlinx-collections-immutable:0.5.2")
            implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.13.0")
        }
    }
}
