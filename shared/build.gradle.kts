import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/**
 * 双端共用的 UI + 数据层。
 *
 * 源集划分：
 * - jvmSharedMain：**绝大部分代码放这里**。Android 与桌面都是 JVM，所以可以直接用 java.io.File、
 *   java.util.concurrent 等 JDK 类型，不必为了 KMP 把文件 API 全部抽象一遍。
 * - androidMain / desktopMain：只放真正的平台实现（Context vs java.awt），由 expect/actual
 *   或接口 + 启动时注入来打通。应用内解析哔哩哔哩内容（更新公告、官方号动态、图文阅读、
 *   站内视频、扫码 / 短信登录与极验验证）是 Android 专属功能，整套代码只在 androidMain 编译，
 *   桌面端不包含；桌面端遇到相关链接一律交给系统默认浏览器。
 * - commonMain：放 expect 声明与极简的公共模型（两端都是 JVM，不需要再往上抽一层）。
 */
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kmp.library)
    alias(libs.plugins.compose.multiplatform)
    alias(libs.plugins.kotlin.compose)
}

/**
 * 可选一级版块（主界面导航栏上防御卡与内容直达之间那一页，当前是「公会」页）的构建开关：
 * - true（Consortia 特供版）：编译 shared/src/extraFull/kotlin 与 shared/src/extraFullAndroid/kotlin，
 *   包含公会页的实现与页面；不跟随通用版更新，App 自更新不参与编译，入口为空。
 * - false（通用版）：编译 shared/src/extraLite/kotlin 与 shared/src/extraLiteAndroid/kotlin，
 *   公会页只有空实现；App 自更新（检查更新、更新页、Android 下载服务）随本变体提供。
 *
 * 两个 extraFull 目录含公会内部链接等隐私内容，整目录不入库（见 .gitignore）：未显式指定
 * hyperfvm.extraFeature 时按本地是否存在入口文件自动判断，开源仓库克隆下来默认走精简版；
 * 显式传 true 但本地没有私有实现时直接报错，避免静默打出空壳完整包。
 * 双包脚本（tool/package_android.ps1、tool/package_windows.ps1）按两种取值各构建一轮。
 */
val extraFeaturePrivateEntry = rootProject.file(
    "shared/src/extraFull/kotlin/com/careful/hyperfvm/compose/navigation/OptionalMainTabEntry.kt",
)
val extraFeatureAndroidPrivateEntry = rootProject.file(
    "shared/src/extraFullAndroid/kotlin/com/careful/hyperfvm/compose/platform/AndroidAppUpdateSupportEntry.kt",
)
val extraFeatureProperty = providers.gradleProperty("hyperfvm.extraFeature").orNull?.toBooleanStrictOrNull()
if (extraFeatureProperty == true &&
    (!extraFeaturePrivateEntry.isFile || !extraFeatureAndroidPrivateEntry.isFile)
) {
    throw GradleException(
        "hyperfvm.extraFeature=true，但找不到私有入口：${extraFeaturePrivateEntry.path} 或 " +
            "${extraFeatureAndroidPrivateEntry.path}。extraFull / extraFullAndroid 不入库；" +
            "请先放回本地实现，或改用 false 打精简包。",
    )
}
val extraFeatureEnabled: Boolean = extraFeatureProperty ?: extraFeaturePrivateEntry.isFile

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
            // 变体实现二选一进源集，另一份不参与编译：
            // Consortia 特供版（extraFull）含公会页、不含 App 自更新；
            // 通用版（extraLite）含 App 自更新，公会页只有空实现。
            kotlin.srcDir("src/${if (extraFeatureEnabled) "extraFull" else "extraLite"}/kotlin")
        }

        commonMain.dependencies {
            implementation(compose.runtime)
            implementation(compose.foundation)
            implementation(compose.animation)
            implementation(compose.ui)
            implementation(compose.components.resources)

            implementation(libs.miuix.ui)
            implementation(libs.miuix.icons.symbol)
            implementation(libs.miuix.preference)
            implementation(libs.miuix.blur)
            implementation(libs.miuix.squircle)
            // 本地 fork 的 miuix-nav（带动画的栈顶替换）：shared 的公共 API 暴露了导航类型，
            // 用 api 让 :app / :desktop 直接看到同一份类，避免与 Maven 版重名冲突。
            api(project(":miuix-nav"))
            // 玻璃组件：0.9.5-rc06 直接用 Maven 依赖。
            implementation(libs.miuix.glass)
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
        // Android 专属的变体实现（App 自更新下载服务与通知入口）与 extraFull/extraLite 用同一个
        // 开关二选一：通用版编译 extraLiteAndroid，Consortia 特供版编译 extraFullAndroid（只有空入口）。
        androidMain.get().kotlin.srcDir(
            "src/${if (extraFeatureEnabled) "extraFullAndroid" else "extraLiteAndroid"}/kotlin",
        )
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
            // 哔哩哔哩扫码登录（应用内解析 B 站内容是 Android 专属功能，相关源码全在 androidMain）：
            // ZXing 是纯 JVM 库，不发布 common 变体；它只负责把登录链接编成二维码矩阵，像素仍由 Compose Canvas 画。
            implementation(libs.zxing.core)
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
