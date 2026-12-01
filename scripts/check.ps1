# Java HRMS 护栏：提交前必须全绿
# 用法: pwsh scripts/check.ps1

$ErrorActionPreference = 'Continue'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$script:failed = 0

function Section($n) { Write-Host ""; Write-Host ("[" + $n + "]") -ForegroundColor Cyan }
function Pass($m)    { Write-Host ("  [OK]   " + $m) -ForegroundColor Green }
function Fail($m)    { $script:failed++; Write-Host ("  [FAIL] " + $m) -ForegroundColor Red }

$src = Join-Path $root 'src\main\java'
$javaFiles = @(Get-ChildItem -Path $src -Recurse -Filter *.java -ErrorAction SilentlyContinue)

Section "1/7 mvn compile"
$out = & mvn -q -DskipTests compile 2>&1
if ($LASTEXITCODE -ne 0) { Fail "编译失败"; $out | Select-Object -Last 15 | ForEach-Object { Write-Host ("         " + $_) } } else { Pass "mvn compile" }

Section "2/7 controller 不得依赖 mapper"
$hits = @(Select-String -Path (Join-Path $src 'com\hrms\controller\*.java') -Pattern 'com\.hrms\.mapper' -ErrorAction SilentlyContinue)
if ($hits.Count -gt 0) { $hits | ForEach-Object { Fail ("controller 直接用了 mapper: " + $_.Filename + ":" + $_.LineNumber) } } else { Pass "controller 未引用 mapper" }

Section "3/7 禁止 @Autowired 字段注入"
$hits = @($javaFiles | Select-String -Pattern '@Autowired' -ErrorAction SilentlyContinue)
if ($hits.Count -gt 0) { $hits | ForEach-Object { Fail ("改用构造器注入: " + $_.Filename + ":" + $_.LineNumber) } } else { Pass "无 @Autowired" }

Section "4/7 禁止 System.out / printStackTrace"
$hits = @($javaFiles | Select-String -Pattern 'System\.out\.|printStackTrace\(' -ErrorAction SilentlyContinue)
if ($hits.Count -gt 0) { $hits | ForEach-Object { Fail ("用 slf4j: " + $_.Filename + ":" + $_.LineNumber) } } else { Pass "无裸输出" }

Section "5/7 应答码只能来自 ResultCode"
# 只看 controller：service 里的 "status" 可能是数据库列名，不该误伤
$hits = @(Get-ChildItem -Path (Join-Path $src 'com\hrms\controller') -Recurse -Filter *.java -ErrorAction SilentlyContinue |
  Select-String -Pattern '"status"' -SimpleMatch -ErrorAction SilentlyContinue)
if ($hits.Count -gt 0) { $hits | ForEach-Object { Fail ("手写 status，改用 ApiResult: " + $_.Filename + ":" + $_.LineNumber) } } else { Pass "未手写 status" }

Section "6/7 DTO 必须在 dto 包"
$files = @(Get-ChildItem -Path $src -Recurse -Filter *DTO.java -ErrorAction SilentlyContinue)
$bad = @($files | Where-Object { $_.FullName -notmatch '\\dto\\' })
if ($bad.Count -gt 0) { $bad | ForEach-Object { Fail ("DTO 放错位置: " + $_.FullName.Replace($root + '\','')) } } else { Pass ("DTO 数量 " + $files.Count) }

Section "7/7 禁止通配 import"
$hits = @($javaFiles | Select-String -Pattern '^import .*\.\*;' -ErrorAction SilentlyContinue)
if ($hits.Count -gt 0) { $hits | ForEach-Object { Fail ("通配 import: " + $_.Filename + ":" + $_.LineNumber) } } else { Pass "无通配 import" }

Write-Host ""
if ($script:failed -eq 0) { Write-Host "全部通过。" -ForegroundColor Green; exit 0 }
Write-Host ("有 " + $script:failed + " 项失败，先修再提交。") -ForegroundColor Red
exit 1
