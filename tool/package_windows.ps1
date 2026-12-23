# 一键打包 Windows 安装包双包：
#   1. 含公会页的完整包   → desktop\build\compose\binaries\main-release\inno\HyperFVM-Windows-Consortia.exe
#   2. 不含公会页（也不含其任何代码）的精简包 → 同目录 HyperFVM-Windows.exe
#
# 每轮都先跑 createReleaseDistributable 再调 Inno Setup；产物名带不同后缀，互不覆盖。
# 用法：在仓库根目录或任意位置执行  .\tool\package_windows.ps1
$ErrorActionPreference = 'Stop'
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

& .\gradlew.bat :desktop:packageInnoSetup "-Phyperfvm.extraFeature=true"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

& .\gradlew.bat :desktop:packageInnoSetup "-Phyperfvm.extraFeature=false"
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }

Write-Host ''
Write-Host 'Windows 双包输出目录：desktop\build\compose\binaries\main-release\inno'
Write-Host '  完整包（含公会页）：HyperFVM-Windows-Consortia.exe'
Write-Host '  精简包（不含公会页）：HyperFVM-Windows.exe'
