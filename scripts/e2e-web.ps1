# 前端 e2e：清端口 → 跑 Playwright（自动打包并启动后端 + Vite）
# 用法: pwsh scripts/e2e-web.ps1 [Playwright 过滤]

$ErrorActionPreference = 'Continue'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}
$root = Split-Path -Parent $PSScriptRoot

# 先清掉可能残留的进程，否则 Playwright 会复用到旧后端（内存库状态不对）
Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
    Where-Object { $_.CommandLine -like '*java-hrms*' -or $_.CommandLine -like '*spring-boot*' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Get-NetTCPConnection -LocalPort 8081, 5173 -State Listen -ErrorAction SilentlyContinue |
    ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }
Start-Sleep -Seconds 2

Push-Location (Join-Path $root 'frontend')
if ($args.Count -gt 0) {
    & npx playwright test $args[0]
} else {
    & npx playwright test
}
$code = $LASTEXITCODE
Pop-Location

Get-CimInstance Win32_Process -Filter "Name='java.exe'" |
    Where-Object { $_.CommandLine -like '*java-hrms*' -or $_.CommandLine -like '*spring-boot*' } |
    ForEach-Object { Stop-Process -Id $_.ProcessId -Force -ErrorAction SilentlyContinue }
Get-NetTCPConnection -LocalPort 8081, 5173 -State Listen -ErrorAction SilentlyContinue |
    ForEach-Object { Stop-Process -Id $_.OwningProcess -Force -ErrorAction SilentlyContinue }

if ($code -ne 0) {
    Write-Host "前端 e2e 失败。" -ForegroundColor Red
    exit 1
}
Write-Host "前端 e2e 全部通过。" -ForegroundColor Green
exit 0
