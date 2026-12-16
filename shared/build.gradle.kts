import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * 双端共用的 UI + 数据层。
 *
 * 源集划分：
 * - jvmSharedMain：**绝大部分代码放这里**。Android 与桌面都是 JVM，所以可以直接用 java.io.File、
 *   java.util.concurrent 等 JDK 类型，不必为了 KMP 把文件 API 全部抽象一遍。
 * - androidMain / desktopMain：只放真正的平台实现（Context vs java.awt），由 expect/actual
 *   或接口 + 启动时注入来打通。
 * - commonMain：暂时留空（两端都是 JVM，不需要再往上抽一层）。
 */
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    // AGP 9.2 起 KMP 的 android 目标用 android { }（旧名 androidLibrary 已废弃）。
    // namespace 必须与 :app 不同（同名会在 manifest 合并时直接被判非法）：
    // 它只影响本库生成的 R/BuildConfig 与合并后的 manifest 包名，Kotlin 源码包名不受影响。
    android {
        namespace = "com.careful.hyperfvm.compose.shared"
        // miuix 0.9.5 的 AAR 元数据要求 compileSdk >= 37.2：API 37 起平台哈希带小版本号
        // （android-37.0 / android-37.2），而 compileSdk = 37 等价于 37.0。KMP 插件的 DSL 没有
        // compileSdkMinor 属性，只能用块式写法表达小版本。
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
        // 自定义 JVM 中间源集：androidMain 与 desktopMain 都依赖它。
        val jvmSharedMain by creating {
            dependsOn(commonMain.get())
            dependencies {
                // 哔哩哔哩扫码登录：ZXing 是纯 JVM 库，不发布 common 变体，只能挂在 JVM 中间源集上。
                // 它只负责把登录链接编成二维码矩阵，像素仍由 Compose Canvas 画。
                implementation(libs.zxing.core)
            }
        }

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.animation)
            implementation(compose.ui)
            implementation(compose.components.resources)

            implementation(libs.miuix.ui)
            implementation(libs.miuix.icons)
            implementation(libs.miuix.preference)
            implementation(libs.miuix.blur)
            implementation(libs.miuix.squircle)
            implementation(libs.miuix.nav)
            // 玻璃组件：0.9.5-rc01 已含关闭回弹修复（上游 03d1578），直接用 Maven 依赖。
            implementation(libs.miuix.glass)
            implementation(libs.miuix.glass.icons)
            implementation(libs.miuix.material)

            implementation(libs.telephoto.subsampling)
            implementation(libs.telephoto.zoomable)

            implementation(libs.reorderable)
            // LruCache 的双端实现（android.util.LruCache 只在 Android 上有）。
            implementation(libs.androidx.collection)
            // miuix-nav 内部依赖它，公共代码也会直接用到 NavigationEventInfo；
            // 自 1.1 起官方也发布了 desktop 变体，两端同一坐标。
            implementation("androidx.navigationevent:navigationevent-compose:1.2.0")
        }

        androidMain.get().dependsOn(jvmSharedMain)
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.lifecycle.runtime.ktx)
            // 申请通知权限要用 rememberLauncherForActivityResult。
            implementation(libs.androidx.activity.compose)
            // WebView 文档起点注入：视口修补脚本要赶在首次排版之前就位。
            implementation(libs.androidx.webkit)
            // 官方号投稿视频的站内播放：Media3 ExoPlayer 播渐进 MP4 / DASH，
            // MediaSessionService 提供媒体通知与后台前台服务，PlayerView 管控制条。
            implementation(libs.androidx.media3.exoplayer)
            implementation(libs.androidx.media3.session)
            implementation(libs.androidx.media3.ui)
        }

        val desktopMain by getting {
            dependsOn(jvmSharedMain)
            dependencies {
                implementation(compose.desktop.currentOs)
                // 桌面侧没有 android.icu，用 ICU4J 补上同一个 Transliterator。
                implementation(libs.icu4j)
                // org.json 在 Android 上是系统自带的，桌面需要从 Maven 补。
                implementation(libs.org.json)
                // Dispatchers.Main 在桌面端要靠 Swing 调度器实现：共享层里有
                // withContext(Dispatchers.Main.immediate) 回主线程发布状态，缺了会直接抛
                // 「Module with the Main dispatcher had failed to initialize」。
                implementation(libs.kotlinx.coroutines.swing)
                // Windows Hello 的 WinRT 互操作：RoGetActivationFactory + 手工 vtable 调用，
                // 只在这个源集里用（Android 侧走系统 BiometricPrompt）。
                implementation(libs.jna)
            }
        }
    }
}

/**
 * 资源全部收在 shared 里，Android 与桌面共用同一套 drawable。
 * 生成的 `Res` 类放在包根下，公共代码直接 `Res.drawable.xxx`。
 */
compose.resources {
    publicResClass = true
    packageOfResClass = "com.careful.hyperfvm.compose.shared"
    generateResClass =
        org.jetbrains.compose.resources.ResourcesExtension.ResourceClassGeneration.Always
}
