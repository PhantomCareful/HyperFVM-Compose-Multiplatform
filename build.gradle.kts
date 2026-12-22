// Top-level build file where you can add configuration options common to all sub-projects/modules.
// 所有插件都在根工程声明版本：子工程重复声明会让 Gradle 报「已在 classpath 且版本未知」。
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.android.kmp.library) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.jvm) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.compose.multiplatform) apply false
}

// 数据包打包：调用 tool/build_data_pack.py，产出 tool/_datapack_out 下的
// hyperfvm_data.zip 与 hyperfvm_data_version.json；版本号由脚本自动取号。
// 脚本会先联网刷新官方 config.data 里的 card_desc.xml 等配置，再开始打包。
tasks.register<Exec>("packDataPack") {
    group = "datapack"
    description = "刷新官方 XML 后生成 hyperfvm_data.zip 与 hyperfvm_data_version.json（tool/_datapack_out）"
    workingDir = rootDir
    // Gradle 按 UTF-8 解码子进程输出，脚本也用 -X utf8，Run 控制台里的中文才不乱码
    commandLine("python", "-X", "utf8", "tool/build_data_pack.py")
}

// 可选一级版块开关（hyperfvm.extraFeature，与 :shared 的源集二选一同一取值）：
// 含公会页的完整包产物为 HyperFVM-Android-Consortia.Apk，不含公会页的精简包
// （也不含其任何代码）为 HyperFVM-Android.Apk（后缀 .Apk 按分发约定大写 A）。
// 未显式指定时按本地是否存在 shared/src/extraFull 的私有实现自动判断（该目录不入库）。
val extraFeaturePrivateEntry = rootProject.file(
    "shared/src/extraFull/kotlin/com/careful/hyperfvm/compose/navigation/OptionalMainTabEntry.kt",
)
val extraFeatureProperty = providers.gradleProperty("hyperfvm.extraFeature").orNull?.toBooleanStrictOrNull()
if (extraFeatureProperty == true && !extraFeaturePrivateEntry.isFile) {
    throw GradleException(
        "hyperfvm.extraFeature=true，但找不到私有实现：${extraFeaturePrivateEntry.path}。" +
            "该目录含公会页的隐私内容，不入库；请先放回本地实现，或改用 false 打精简包。",
    )
}
val extraFeatureEnabled: Boolean = extraFeatureProperty ?: extraFeaturePrivateEntry.isFile
val releaseApkName = if (extraFeatureEnabled) "HyperFVM-Android-Consortia.Apk" else "HyperFVM-Android.Apk"
// 校验用的元数据跟着包名走，两包各存一份不互相覆盖。
val releaseMetadataName = if (extraFeatureEnabled) {
    "HyperFVM-Android-Consortia.output-metadata.json"
} else {
    "HyperFVM-Android.output-metadata.json"
}

// Android 正式版：:app:assembleRelease 的壳，构建完把 APK 复制到 app/release/（沿用向导的输出位置）。
// versionCode +1 由 :app 在带 -PreleaseBuild 时自动完成，见 app/build.gradle.kts。
tasks.register("androidRelease") {
    group = "release"
    description = "打包 Android 正式版 APK（versionCode 自动 +1，产物复制到 app/release）"
    dependsOn(":app:assembleRelease")
    val apkDir = layout.projectDirectory.dir("app/build/outputs/apk/release").asFile
    val pickupDir = layout.projectDirectory.dir("app/release").asFile
    doLast {
        val apk = apkDir.resolve("app-release.apk")
        if (!apk.isFile) throw GradleException("没有找到正式版 APK：$apk（检查签名配置是否生效）")
        pickupDir.mkdirs()
        val target = pickupDir.resolve(releaseApkName)
        apk.copyTo(target, overwrite = true)
        apkDir.resolve("output-metadata.json").takeIf { it.isFile }
            ?.copyTo(pickupDir.resolve(releaseMetadataName), overwrite = true)
        val variantName = if (extraFeatureEnabled) "含公会页" else "不含公会页"
        println("正式版 APK（$variantName）：$target（${target.length() / 1024 / 1024} MB）")
    }
}