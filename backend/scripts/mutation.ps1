# M6 变异测试：故意改坏实现，看测试能不能变红
# 用法: pwsh scripts/mutation.ps1

$ErrorActionPreference = 'Stop'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}
$root = Split-Path -Parent $PSScriptRoot
Set-Location $root
$utf8 = New-Object System.Text.UTF8Encoding($false)

$mutants = @(
    @{ name = '算薪：工作日 22.25 → 22'; file = 'src/main/java/com/hrms/service/AttendanceService.java'; find = 'MONTH_WORKDAYS = 22.25'; replace = 'MONTH_WORKDAYS = 22.00'; test = 'AttendanceSalaryE2ETest' },
    @{ name = '算薪：税率档位 10% 的速算扣除数 210 → 200'; file = 'src/main/java/com/hrms/service/AttendanceService.java'; find = 'return taxable * 0.10 - 210;'; replace = 'return taxable * 0.10 - 200;'; test = 'AttendanceSalaryE2ETest' },
    @{ name = '判分：得分 +1'; file = 'src/main/java/com/hrms/service/ExamService.java'; find = 'return (long) (((double) right / items.size()) * 100);'; replace = 'return (long) (((double) right / items.size()) * 100) + 1;'; test = 'ExamE2ETest' },
    @{ name = '空列表：2001 改成 2000'; file = 'src/main/java/com/hrms/common/PageResult.java'; find = 'rows.isEmpty() ? 2001 : 2000'; replace = '2000'; test = 'StaffE2ETest' }
)

$results = @()
foreach ($m in $mutants) {
    $path = Join-Path $root $m.file
    $backup = [System.IO.Path]::GetTempFileName()
    [System.IO.File]::WriteAllText($backup, [System.IO.File]::ReadAllText($path), $utf8)
    $killed = $false
    $detail = ''
    try {
        $text = [System.IO.File]::ReadAllText($path)
        if (-not $text.Contains($m.find)) { throw ('找不到变异点: ' + $m.find) }
        [System.IO.File]::WriteAllText($path, $text.Replace($m.find, $m.replace), $utf8)
        $log = Join-Path $env:TEMP ('mut-' + [guid]::NewGuid() + '.log')
        $ErrorActionPreference = 'Continue'
        & mvn -q test "-DforkCount=0" ("-Dtest=" + $m.test) *> $log
        $code = $LASTEXITCODE
        $ErrorActionPreference = 'Stop'
        $killed = ($code -ne 0)
        $detail = if ($killed) { '测试变红' } else { '测试仍然全绿（存活）' }
        Remove-Item $log -Force -ErrorAction SilentlyContinue
    } catch {
        $detail = $_.Exception.Message
    } finally {
        [System.IO.File]::WriteAllText($path, [System.IO.File]::ReadAllText($backup), $utf8)
        Remove-Item $backup -Force -ErrorAction SilentlyContinue
    }
    $results += [pscustomobject]@{ 变异 = $m.name; 结果 = $(if ($killed) { 'KILLED' } else { 'SURVIVED' }); 说明 = $detail }
}

Write-Host ''
$results | Format-Table -AutoSize | Out-String -Width 160 | Write-Host
$killedCount = @($results | Where-Object { $_.结果 -eq 'KILLED' }).Count
Write-Host ('杀死 ' + $killedCount + ' / ' + $results.Count + ' 个变异') -ForegroundColor Green
if ($killedCount -ne $results.Count) { exit 1 }
exit 0
