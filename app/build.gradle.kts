// android.newDsl=false（见 gradle.properties）：miuix 0.9.5 需要 Kotlin 2.5，而 AGP 内置 Kotlin 仍为 2.2.10，
// 外部 KGP 只能搭配旧 DSL，所以 android { } 的 BaseAppModuleExtension 入口被标记为 deprecated。
// 这是有意的临时停用，等 AGP 内置 Kotlin >= 2.5 迁移到新 DSL 后连同本行一起删除。
@file:Suppress("DEPRECATION")

import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Properties
import javax.inject.Inject

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

// 本机私有配置（该文件已被 .gitignore 排除，不入库）：查黑接口 KEY 与正式版签名都从这里读。
val localProperties = Properties().apply {
    val file = rootProject.file("local.properties")
    if (file.exists()) file.inputStream().use { load(it) }
}
val fraudAuthKey = localProperties.getProperty("fraud.authKey").orEmpty()

// 版本号唯一来源在根目录的 gradle.properties，桌面端的安装包版本读的是同一组值。
val appVersionName = providers.gradleProperty("app.versionName").get()
val configuredVersionCode = providers.gradleProperty("app.versionCode").get().toInt()

// 当前打包变体（含公会页 / 精简包）：与根、:shared、:desktop 的判定逻辑一致。
val extraFeaturePrivateEntry = rootProject.file(
    "shared/src/extraFull/kotlin/com/careful/hyperfvm/compose/navigation/OptionalMainTabEntry.kt",
)
val extraFeatureProperty = providers.gradleProperty("hyperfvm.extraFeature").orNull?.toBooleanStrictOrNull()
val releaseVariant = if (extraFeatureProperty ?: extraFeaturePrivateEntry.isFile) "consortia" else "lite"

// 打正式版（AndroidRelease 运行配置会带 -PreleaseBuild）：本次构建的 versionCode 自动 +1，
// 并回写 gradle.properties，下一次构建沿用新号；数据包版本与它无关。
// 公会包与无公会包同一轮发布必须同号：第一包分配新号后把「新号 + 变体」记进配对文件，
// 紧接着打另一个变体时沿用该号并清掉配对，两包共用一个 versionCode。
// 打包脚本的首轮额外带 -Phyperfvm.newRelease，强制开启新一轮发布（不沿用遗留配对）。
val releaseBuild = providers.gradleProperty("releaseBuild").isPresent
val releaseNewVersion = providers.gradleProperty("hyperfvm.newRelease").isPresent
val releasePairingFile = layout.projectDirectory.file("release/.release-version-pairing").asFile
val appVersionCode = if (releaseBuild) {
    val pending = readReleasePairing()
    if (!releaseNewVersion && pending != null &&
        pending.first == configuredVersionCode && pending.second != releaseVariant
    ) {
        releasePairingFile.delete()
        logger.lifecycle("正式版版本号：沿用双包配对的 $configuredVersionCode")
        configuredVersionCode
    } else {
        val next = nextVersionCode(configuredVersionCode)
        writeVersionCode(next)
        writeReleasePairing(next, releaseVariant)
        logger.lifecycle("正式版版本号：$configuredVersionCode -> $next")
        next
    }
} else {
    configuredVersionCode
}

/**
 * 读取上一轮正式版配对状态（已分配的 versionCode + 首个打包变体）。
 * 只认版本号与当前配置一致的状态；文件缺失、损坏或配置被改过都视为没有配对。
 */
fun readReleasePairing(): Pair<Int, String>? {
    if (!releasePairingFile.isFile) return null
    val lines = releasePairingFile.readLines()
    val version = lines.firstOrNull { it.startsWith("versionCode=") }
        ?.substringAfter('=')?.toIntOrNull() ?: return null
    val variant = lines.firstOrNull { it.startsWith("variant=") }
        ?.substringAfter('=')?.takeIf { it.isNotBlank() } ?: return null
    return version to variant
}

/** 记录本轮新分配的版本号与首个打包变体，供另一个变体复用后清除。 */
fun writeReleasePairing(version: Int, variant: String) {
    releasePairingFile.parentFile?.mkdirs()
    releasePairingFile.writeText("versionCode=$version\nvariant=$variant\n")
}

/** 日期式版本号 +1：同日递增当日序号，跨天换成「当天日期 + 01」，始终比旧值大。 */
fun nextVersionCode(current: Int): Int {
    val today = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE).toInt()
    return maxOf(today * 100 + 1, current + 1)
}

/** 把新版本号写回根目录 gradle.properties 的 app.versionCode 行，其余内容与换行原样保留。 */
fun writeVersionCode(version: Int) {
    val file = rootProject.file("gradle.properties")
    val text = file.readText()
    val updated = Regex("(?m)^app\\.versionCode=\\d+").replace(text) { "app.versionCode=$version" }
    if (updated != text) file.writeText(updated)
}

// 正式版签名：local.properties 里配齐下面四项才会启用。
//   release.storeFile      keystore 路径（绝对路径或相对工程根目录）
//   release.storePassword  keystore 密码
//   release.keyAlias       密钥别名
//   release.keyPassword    密钥密码
val releaseStorePath = localProperties.getProperty("release.storeFile")?.takeIf { it.isNotBlank() }
val releaseStoreFile = releaseStorePath?.let { path ->
    val direct = File(path)
    if (direct.isAbsolute) direct else rootProject.file(path)
}
if (releaseBuild && releaseStoreFile == null) {
    throw GradleException(
        "打正式版需要签名：请在 local.properties 填写 release.storeFile / release.storePassword " +
            "/ release.keyAlias / release.keyPassword"
    )
}

android {
    namespace = "com.careful.hyperfvm.compose"
    compileSdk = 37
    // miuix 0.9.5 的 AAR 元数据要求 compileSdk >= 37.2（compileSdk = 37 等价于 37.0），
    // 必须与 :shared 的小版本保持一致。targetSdk 不受影响，仍为 37。
    compileSdkMinor = 2

    defaultConfig {
        applicationId = "com.careful.hyperfvm.compose"
        minSdk = 31
        targetSdk = 37
        // 日期式版本号：YYYYMMDD + 当日构建序号，实际值见根目录 gradle.properties。
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"

        // 通过 BuildConfig 注入，R8 会把常量直接内联到调用点。
        buildConfigField("String", "FRAUD_AUTH_KEY", "\"$fraudAuthKey\"")
    }

    // 正式版签名：四项配齐才创建 release 签名配置，否则 release 仍是不签名产物。
    signingConfigs {
        if (releaseStoreFile != null) {
            create("release") {
                storeFile = releaseStoreFile
                storePassword = localProperties.getProperty("release.storePassword")
                keyAlias = localProperties.getProperty("release.keyAlias")
                keyPassword = localProperties.getProperty("release.keyPassword")
            }
        }
    }

    buildTypes {
        release {
            // 资源缩减只作用在 Android 的 res/ 上：res/drawable 是指向
            // shared/src/commonMain/composeResources/drawable 的目录联接（junction），
            // 只为让 Android 视图和 Resource Manager 能浏览图片，代码里没有任何 R 引用，
            // 所以 release 会被收缩器全部裁掉，不会把这 5 MB 重复打进安装包。
            // Compose 资源真正生效靠 assets（见文件末尾的复制任务）。
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (releaseStoreFile != null) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }
    lint {
        // 日期式版本号按天递增，距离 Google Play 上限 2100000000 还有约 7390 万空间（可用至 2099 年底）
        disable += "HighAppVersionCode"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_21
        targetCompatibility = JavaVersion.VERSION_21
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    // 不再排除 libandroidx.graphics.path.so：以前确实不用图形路径 API，但「一镜到底」
    // 展开转场的裁剪动画（miuix NavExpandRenderer）内部走 graphics-path 的 native
    // PathIterator，库不在包里的话点卡片的瞬间就会 dlopen 失败闪退。
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_21)
    }
}

/**
 * 把共享层的 Compose 资源铺成 Android 的 assets。
 *
 * Compose Multiplatform 在 Android 上不用 R 资源，而是把
 * composeResources/<包名>/drawable|files/... 当普通文件读（见 components-resources 的
 * DefaultAndroidResourceReader：assets 读不到就 ClassLoader 读，再读不到就抛异常），
 * 所以文件必须原样躺在 assets 里，路径里还要带 Res 类所在包名。
 *
 * 本来这活是 Compose 插件干的（copy<Variant>ComposeResourcesToAndroidAssets），
 * 但 1.12.0 在 AGP 9.2 的 KMP Library 上没接上：它注册的 copy 任务 outputDirectory
 * 没有值、也不在构建图里，结果 resources 一张都没进包，运行时启动即崩
 * 「Missing resource with path: composeResources/...」。这里在 app 侧自己补上。
 */
abstract class CopyComposeResourcesToAssetsTask : DefaultTask() {
    @get:InputFiles
    @get:PathSensitive(PathSensitivity.RELATIVE)
    abstract val resourcesDir: ConfigurableFileCollection

    @get:OutputDirectory
    abstract val outputDirectory: DirectoryProperty

    @get:Inject
    abstract val fileSystem: FileSystemOperations

    @TaskAction
    fun action() {
        // 拷贝前先清掉上一次的产物：资源包名改动后（比如多加一层 .shared），
        // 旧目录不会被增量清理，APK 里就会新老两份资源并存、把包撑大一倍。
        fileSystem.delete { delete(outputDirectory.dir("composeResources")) }
        fileSystem.copy {
            includeEmptyDirs = false
            from(resourcesDir)
            // 前缀就是 shared 里 packageOfResClass 的值，运行时按它拼路径。
            into(outputDirectory.dir("composeResources/com.careful.hyperfvm.compose.shared"))
        }
    }
}

val copyComposeResourcesToAndroidAssets = tasks.register<CopyComposeResourcesToAssetsTask>(
    "copyComposeResourcesToAndroidAssets"
) {
    resourcesDir.from(rootProject.layout.projectDirectory.dir("shared/src/commonMain/composeResources"))
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(
            copyComposeResourcesToAndroidAssets,
            CopyComposeResourcesToAssetsTask::outputDirectory
        )
        // 通用版（lite）才声明 App 自更新下载服务；Consortia 特供版不包含自更新。
        if (releaseVariant == "lite") {
            variant.sources.manifests?.addStaticManifestFile("src/lite/AndroidManifest.xml")
        }
    }
}

dependencies {
    // 界面与数据层全部在 :shared（KMP 模块）：app 只剩 Application / Activity / Service 三个壳。
    implementation(project(":shared"))

    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    // miuix (Compose Multiplatform UI library)
    implementation(libs.miuix.ui)
    implementation(libs.miuix.icons.symbol)
    implementation(libs.miuix.preference)
    implementation(libs.miuix.blur)
    implementation(libs.miuix.squircle)
    implementation(project(":miuix-nav"))
    // 玻璃组件：0.9.5-rc06 直接用 Maven 依赖。
    implementation(libs.miuix.glass)
    implementation(libs.miuix.material)

    // Compose 原生大图查看：区域解码 + 手势缩放，数据图查看器直接使用。
    implementation(libs.telephoto.subsampling)
    implementation(libs.telephoto.zoomable)

    // LazyColumn 长按拖动排序，仪表盘卡片排序用。
    implementation(libs.reorderable)

    // 预见式返回的运行时开关（Android 14+）：反射写 ApplicationInfo 的隐藏字段。
    implementation(libs.hidden.api.bypass)

    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)
}