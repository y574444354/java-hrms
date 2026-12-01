# 前端护栏：类型检查 + 边界扫描（可加 -Build 跑一次生产构建）
# 用法: pwsh scripts/check.ps1 [-Build]

param([switch]$Build)

$ErrorActionPreference = 'Continue'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$script:failed = 0

function Section($n) { Write-Host ""; Write-Host ("[" + $n + "]") -ForegroundColor Cyan }
function Pass($m)    { Write-Host ("  [OK]   " + $m) -ForegroundColor Green }
function Fail($m)    { $script:failed++; Write-Host ("  [FAIL] " + $m) -ForegroundColor Red }

$hasRg = $null -ne (Get-Command rg -ErrorAction SilentlyContinue)
$src = Join-Path $root 'src'

Section "1/4 类型检查"
& npm run -s typecheck 2>&1 | Select-Object -Last 12
if ($LASTEXITCODE -ne 0) { Fail "vue-tsc 未通过" } else { Pass "vue-tsc" }

Section "2/4 网络调用只允许出现在 src/api"
$hits = @()
if ($hasRg) {
  $hits = @(& rg -n 'axios|fetch\(' $src 2>$null | Where-Object { $_ -notmatch '[\\/]api[\\/]' })
}
if ($hits.Count -gt 0) { $hits | ForEach-Object { Fail ("页面里直接发请求: " + $_) } } else { Pass "组件未直接调用网络" }

Section "3/4 禁止硬编码后端地址"
$hits = @()
if ($hasRg) { $hits = @(& rg -n 'localhost:8888|127\.0\.0\.1:8888|localhost:8081|127\.0\.0\.1:8081' $src 2>$null) }
if ($hits.Count -gt 0) { $hits | ForEach-Object { Fail ("硬编码地址: " + $_) } } else { Pass "统一走 /api" }

Section "4/4 每个页面都有 api 依赖"
$staticPages = @{}
$staticFile = Join-Path $PSScriptRoot 'static-pages.txt'
if (Test-Path $staticFile) {
  foreach ($line in (Get-Content $staticFile -Encoding UTF8)) {
    if (-not $line -or $line -match '^\s*#') { continue }
    $staticPages[($line -split '\|')[0].Trim()] = $true
  }
}
$missing = @()
foreach ($view in Get-ChildItem (Join-Path $src 'views') -Filter *.vue) {
  $text = Get-Content $view.FullName -Raw -Encoding UTF8
  if ($text -notmatch "from '\.\./api/" -and -not $staticPages.ContainsKey($view.Name)) {
    $missing += $view.Name
  }
}
if ($missing.Count -gt 0) { $missing | ForEach-Object { Fail ("页面没有调用 api 层: " + $_) } } else { Pass "页面均通过 api 层取数" }

if ($Build) {
  Section "5/5 生产构建"
  & npm run -s build 2>&1 | Select-Object -Last 6
  if ($LASTEXITCODE -ne 0) { Fail "vite build 失败" } else { Pass "vite build" }
}

Write-Host ""
if ($script:failed -eq 0) { Write-Host "前端全绿。" -ForegroundColor Green; exit 0 }
Write-Host ("有 " + $script:failed + " 项失败。") -ForegroundColor Red
exit 1
