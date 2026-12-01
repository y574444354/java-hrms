# 仓库总验证：后端编译级护栏 + 前端类型/边界护栏（-E2E 时加跑后端 e2e）
# 用法: pwsh scripts/verify.ps1 [-E2E]

param([switch]$E2E, [switch]$Web, [switch]$Parity)

$ErrorActionPreference = 'Continue'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}
$root = Split-Path -Parent $PSScriptRoot

Push-Location (Join-Path $root 'backend')
& powershell -NoProfile -ExecutionPolicy Bypass -File scripts/check.ps1
$backend = $LASTEXITCODE
Pop-Location

Push-Location (Join-Path $root 'frontend')
& powershell -NoProfile -ExecutionPolicy Bypass -File scripts/check.ps1
$frontend = $LASTEXITCODE
Pop-Location

$e2eCode = 0
if ($E2E) {
  Push-Location (Join-Path $root 'backend')
  & powershell -NoProfile -ExecutionPolicy Bypass -File scripts/e2e.ps1
  $e2eCode = $LASTEXITCODE
  Pop-Location
}

$parityCode = 0
if ($Parity) {
  & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $root 'parity/run.ps1')
  $parityCode = $LASTEXITCODE
}

$webCode = 0
if ($Web) {
  & powershell -NoProfile -ExecutionPolicy Bypass -File (Join-Path $root 'scripts/e2e-web.ps1')
  $webCode = $LASTEXITCODE
}

Write-Host ""
if ($backend -eq 0 -and $frontend -eq 0 -and $e2eCode -eq 0 -and $webCode -eq 0 -and $parityCode -eq 0) {
  Write-Host "全部通过。" -ForegroundColor Green
  exit 0
}
Write-Host "有失败项，先修再提交。" -ForegroundColor Red
exit 1
