# 装 APK -> 同步 LSPosed 里的 apk_path -> 重启手机
#   .\tools\deploy.ps1 -Apk dist\mifit-watch6-v1.1.0.apk [-NoReboot]
param(
    [Parameter(Mandatory = $true)][string]$Apk,
    [string]$Serial = '79487e6e',
    [switch]$NoReboot
)
$ErrorActionPreference = 'Stop'
$Root = Split-Path $PSScriptRoot -Parent
$Pkg = 'io.github.jumaoli.mifitwatch6'
$Py = 'C:\Users\23125\.dsh\dsh-runtimes\dsh-primary-runtime\dependencies\python\python.exe'

if (-not [System.IO.Path]::IsPathRooted($Apk)) { $Apk = Join-Path $Root $Apk }

Write-Host "==> install $Apk" -ForegroundColor Cyan
adb -s $Serial install -r $Apk | Select-Object -Last 1

$line = adb -s $Serial shell "pm path $Pkg"
$remote = ($line -join '').Trim() -replace '^package:', ''
if (-not $remote.StartsWith('/data/app/')) { throw "拿不到安装路径: $line" }
Write-Host "    path: $remote" -ForegroundColor DarkGray

Write-Host '==> pull LSPosed config' -ForegroundColor Cyan
adb -s $Serial shell 'su -c "am force-stop org.lsposed.manager; rm -f /data/local/tmp/modules_config.db*; cp -f /data/adb/lspd/config/modules_config.db* /data/local/tmp/; chmod 666 /data/local/tmp/modules_config.db*"' | Out-Null
$dbDir = Join-Path $Root 'lsposed'
New-Item -ItemType Directory -Force -Path $dbDir | Out-Null
foreach ($f in 'modules_config.db', 'modules_config.db-wal', 'modules_config.db-shm') {
    adb -s $Serial pull "/data/local/tmp/$f" (Join-Path $dbDir $f) | Out-Null
}

Write-Host '==> patch apk_path / enabled / scope' -ForegroundColor Cyan
& $Py (Join-Path $PSScriptRoot 'set_apk_path.py') (Join-Path $dbDir 'modules_config.db') $remote

Write-Host '==> push back' -ForegroundColor Cyan
adb -s $Serial push (Join-Path $dbDir 'modules_config.db') /data/local/tmp/modules_config.db.new | Out-Null
adb -s $Serial push (Join-Path $Root 'lsp_apply.sh') /data/local/tmp/lsp_apply.sh | Out-Null
adb -s $Serial shell 'su -c "sh /data/local/tmp/lsp_apply.sh"' | Select-Object -Last 1

if (-not $NoReboot) {
    Write-Host '==> reboot' -ForegroundColor Cyan
    adb -s $Serial reboot
    Start-Sleep -Seconds 25
    for ($i = 0; $i -lt 15; $i++) {
        Start-Sleep -Seconds 8
        $b = adb -s $Serial shell getprop sys.boot_completed 2>&1
        if ($b -match '1') { Write-Host "    booted ~$($i * 8 + 25)s" -ForegroundColor Green; break }
    }
}
Write-Host 'done' -ForegroundColor Green
