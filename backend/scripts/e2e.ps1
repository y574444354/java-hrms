# Java HRMS 端到端测试：启动真实 HTTP 服务 + 内存库，跑 JUnit
# 用法: pwsh scripts/e2e.ps1 [Surefire 过滤表达式]
# 例:   pwsh scripts/e2e.ps1 "com.hrms.e2e.StaffE2ETest"

$ErrorActionPreference = 'Continue'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root

# forkCount=0：Windows 页面文件紧张时，surefire 另起 JVM 会 commit_memory 失败
$filter = $args[0]
if ($filter) {
    & mvn -q test "-DforkCount=0" "-Dtest=$filter" 2>&1 | Select-Object -Last 60
} else {
    & mvn -q test "-DforkCount=0" 2>&1 | Select-Object -Last 60
}

if ($LASTEXITCODE -ne 0) {
    Write-Host "e2e 失败，先修复再提交。" -ForegroundColor Red
    exit 1
}
Write-Host "e2e 全部通过。" -ForegroundColor Green
exit 0
