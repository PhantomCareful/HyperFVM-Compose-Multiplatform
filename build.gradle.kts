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
        val target = pickupDir.resolve("app-release.apk")
        apk.copyTo(target, overwrite = true)
        apkDir.resolve("output-metadata.json").takeIf { it.isFile }
            ?.copyTo(pickupDir.resolve("output-metadata.json"), overwrite = true)
        println("正式版 APK：$target（${target.length() / 1024 / 1024} MB）")
    }
}