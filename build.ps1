# 构建 UI（Compose + Miuix）模块
#   .\build.ps1                 # debug
#   .\build.ps1 -Task assembleRelease
param(
    [string]$Task = 'assembleDebug',
    [string]$JavaHome = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot',
    [string]$GradleBat = 'D:\tools\gradle\gradle-9.8.2\bin\gradle.bat'
)

$ErrorActionPreference = 'Stop'
$Root = $PSScriptRoot

if (Test-Path $JavaHome) { $env:JAVA_HOME = $JavaHome }
if (-not (Test-Path $GradleBat)) {
    $cmd = Get-Command gradle -ErrorAction SilentlyContinue
    if (-not $cmd) { throw "找不到 gradle，请用 -GradleBat 指定" }
    $GradleBat = $cmd.Source
}

Write-Host "==> gradle :app:$Task" -ForegroundColor Cyan
Push-Location $Root
try {
    & $GradleBat ":app:$Task" --no-daemon --console=plain
    if ($LASTEXITCODE -ne 0) { throw "构建失败 ($LASTEXITCODE)" }
} finally {
    Pop-Location
}

$apk = if ($Task -like '*Release*') {
    Join-Path $Root 'app\build\outputs\apk\release\app-release.apk'
} else {
    Join-Path $Root 'app\build\outputs\apk\debug\app-debug.apk'
}
if (Test-Path $apk) {
    Write-Host "产物：$apk" -ForegroundColor Green
    Write-Host "安装：adb install -r `"$apk`"" -ForegroundColor Green
}
