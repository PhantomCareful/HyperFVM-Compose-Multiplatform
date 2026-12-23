# 一键打包 Android 正式版双包：
#   1. 含公会页的完整包   → app\release\HyperFVM-Android-Consortia.Apk
#   2. 不含公会页（也不含其任何代码）的精简包 → app\release\HyperFVM-Android.Apk
#
# 两轮都带 -PreleaseBuild：第一轮由 :app 把 gradle.properties 的 app.versionCode +1 一次并回写，
# 同时记下首包变体（-Phyperfvm.newRelease 强制开启新一轮，忽略可能遗留的配对）；
# 第二轮识别为配对的另一变体，沿用同一个 versionCode，所以两个 APK 版本号一致。
# 用法：在仓库根目录或任意位置执行  .\tool\package_android.ps1
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

& .\gradlew.bat :androidRelease -PreleaseBuild "-Phyperfvm.newRelease" "-Phyperfvm.extraFeature=true"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& .\gradlew.bat :androidRelease -PreleaseBuild "-Phyperfvm.extraFeature=false"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host ''
Write-Host 'Android 正式版双包：'
Write-Host '  完整包（含公会页）：app\release\HyperFVM-Android-Consortia.Apk'
Write-Host '  精简包（不含公会页）：app\release\HyperFVM-Android.Apk'
