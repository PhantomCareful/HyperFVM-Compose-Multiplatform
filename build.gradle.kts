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

// Android 正式版双包一键入口：调用 tool/package_android.ps1 依次打含公会页的完整包与无公会页的精简包，
// 两包共用同一个 versionCode（配对逻辑见 app/build.gradle.kts）。
// 单变体仍可用 :androidRelease -PreleaseBuild -Phyperfvm.extraFeature=true/false 单独打包。
tasks.register("packageAndroidBoth") {
    group = "release"
    description = "一键打包 Android 正式版双包（含公会页 + 无公会页，两包版本号相同）"
    doLast { runPackagingScript("tool/package_android.ps1", "package-android.log") }
}

// Windows 双包一键入口：与 Android 一样调用 PowerShell 脚本依次生成公会包与无公会包。
tasks.register("packageWindowsBoth") {
    group = "compose desktop"
    description = "一键生成 Windows 双包安装包（含公会页 + 无公会页）"
    doLast { runPackagingScript("tool/package_windows.ps1", "package-windows.log") }
}

/**
 * 在独立进程里运行打包脚本，并把脚本（含内层 Gradle）的输出实时转发到 Run 面板。
 *
 * 不用 Gradle 的 Exec 任务：脚本内部会再次调用 gradlew，内层拉起的 Kotlin 编译守护进程
 * 会长期存活并继承 Exec 的输出管道，导致外层任务一直等不到管道关闭、Run 面板永远不结束。
 * 这里把子进程输出直接重定向到日志文件（守护进程只占文件句柄），再另起线程 tail 日志。
 */
fun runPackagingScript(script: String, logName: String) {
    val scriptFile = rootProject.file(script)
    val logFile = layout.buildDirectory.file("tmp/$logName").get().asFile
    logFile.parentFile.mkdirs()
    logFile.writeText("")
    val scriptPath = scriptFile.absolutePath.replace("'", "''")
    val psCommand =
        "[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new(\$false); & '$scriptPath'"
    val process = ProcessBuilder(
        "powershell.exe", "-NoProfile", "-ExecutionPolicy", "Bypass", "-Command", psCommand,
    )
        .directory(rootDir)
        .redirectErrorStream(true)
        .redirectOutput(logFile)
        .start()

    var offset = 0L
    val pump = Thread {
        try {
            while (true) {
                val length = logFile.length()
                if (length > offset) {
                    val bytes = logFile.readBytes()
                    // 只输出完整的行，避免多字节 UTF-8 字符刚好被截断时出现乱码。
                    var end = bytes.size
                    while (end > offset && bytes[end - 1] != '\n'.code.toByte()) end--
                    if (end > offset) {
                        print(String(bytes, offset.toInt(), end - offset.toInt(), Charsets.UTF_8))
                        System.out.flush()
                        offset = end.toLong()
                    }
                }
                if (!process.isAlive && logFile.length() <= offset) break
                Thread.sleep(200)
            }
        } catch (_: InterruptedException) {
        } catch (_: Throwable) {
        }
    }
    pump.isDaemon = true
    pump.start()
    val exitCode = process.waitFor()
    pump.join(5_000)
    val remaining = logFile.readBytes()
    if (remaining.size > offset) {
        print(String(remaining, offset.toInt(), remaining.size - offset.toInt(), Charsets.UTF_8))
        System.out.flush()
    }
    if (exitCode != 0) {
        throw GradleException("打包脚本 $script 执行失败（退出码 $exitCode），完整日志见 $logFile")
    }
}

// Android 正式版：:app:assembleRelease 的壳，构建完把 APK 复制到 app/release/（沿用向导的输出位置）。
// versionCode 自动 +1 与公会/无公会双包同号配对由 :app 在带 -PreleaseBuild 时完成，见 app/build.gradle.kts。
tasks.register("androidRelease") {
    group = "release"
    description = "打包单个 Android 正式版 APK（versionCode 自动 +1，公会/无公会双包同号，产物复制到 app/release）"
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