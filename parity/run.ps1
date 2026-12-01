# 差分测试：起 go(8888) 与 java(8890)，跑 parity/run.mjs，出报告
# 用法: pwsh parity/run.ps1

$ErrorActionPreference = 'Continue'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}
$root = Split-Path -Parent $PSScriptRoot
$repo = Split-Path -Parent $root
$goDir = Join-Path $repo 'go-hrms'
$javaJar = Join-Path $root 'backend/target/java-hrms-0.1.0.jar'

if (-not (Test-Path $goDir)) { Write-Host ('找不到 go-hrms: ' + $goDir) -ForegroundColor Red; exit 1 }
# 每次先打包：jar 过期会让差分比对到旧实现（踩过）
if (-not $env:PARITY_SKIP_BUILD) {
    Push-Location (Join-Path $root 'backend')
    & mvn -q -DskipTests package
    Pop-Location
}

Get-NetTCPConnection -LocalPort 8888, 8890 -State Listen -ErrorAction SilentlyContinue |
    ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }
Get-CimInstance Win32_Process -Filter "Name='go.exe'" |
    Where-Object { $_.CommandLine -like '*main.go*' } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2

$go = Start-Process -FilePath 'go' -ArgumentList 'run','main.go' -WorkingDirectory $goDir -PassThru -WindowStyle Hidden -RedirectStandardOutput (Join-Path $root 'parity/go.log') -RedirectStandardError (Join-Path $root 'parity/go.err')
$java = Start-Process -FilePath 'java' -ArgumentList '-jar',$javaJar,'--spring.profiles.active=local','--server.port=8890' -WorkingDirectory (Join-Path $root 'backend') -PassThru -WindowStyle Hidden -RedirectStandardOutput (Join-Path $root 'parity/java.log') -RedirectStandardError (Join-Path $root 'parity/java.err')

function Wait-Up($url, $name) {
    for ($i = 0; $i -lt 90; $i++) {
        try { Invoke-WebRequest -UseBasicParsing -Uri $url -TimeoutSec 2 | Out-Null; return $true } catch { Start-Sleep -Seconds 1 }
    }
    Write-Host ($name + ' 没能起来，见 parity 日志') -ForegroundColor Red
    return $false
}

$goUp = Wait-Up 'http://localhost:8888/ping' 'go'
$javaUp = Wait-Up 'http://localhost:8890/ping' 'java'

$code = 1
if ($goUp -and $javaUp) {
    Push-Location $root
    & node parity/run.mjs
    $code = $LASTEXITCODE
    Write-Host ''
    Write-Host '--- 不变量（M5）---' -ForegroundColor Cyan
    & node parity/invariants.mjs
    if ($LASTEXITCODE -ne 0) { $code = 1 }
    Pop-Location
}

taskkill /F /T /PID $java.Id 2>&1 | Out-Null
taskkill /F /T /PID $go.Id 2>&1 | Out-Null
Get-CimInstance Win32_Process -Filter "Name='go.exe'" |
    Where-Object { $_.CommandLine -like '*main.go*' -or $_.CommandLine -like '*go-build*' } | ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }

if (Test-Path (Join-Path $root 'parity/report.md')) {
    Write-Host ('报告: ' + (Join-Path $root 'parity/report.md')) -ForegroundColor Green
}
exit $code
