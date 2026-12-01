# 审计 go 版视图：页面清单、调用的接口、需要的权限位
# 用法: pwsh scripts/audit-views.ps1
# 产物: docs/views-audit.md / docs/views-audit.json

$ErrorActionPreference = 'Stop'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}
$root = Split-Path -Parent $PSScriptRoot
# backend/scripts -> backend -> java-hrms -> code-lean，go-hrms 与 java-hrms 同级
$codeLean = Split-Path -Parent (Split-Path -Parent $root)
$viewsDir = Join-Path $codeLean 'go-hrms\views'
if (-not (Test-Path $viewsDir)) { Write-Host ('找不到视图目录: ' + $viewsDir) -ForegroundColor Red; exit 1 }
Set-Location $root

$moduleOf = {
    param($name)
    if ($name -match 'staff') { return 'staff' }
    if ($name -match 'notification') { return 'notification' }
    if ($name -match 'attendance') { return 'attendance' }
    if ($name -match 'salary') { return 'salary' }
    if ($name -match 'candidate') { return 'candidate' }
    if ($name -match 'recruitment') { return 'recruitment' }
    if ($name -match 'example') { return 'example' }
    if ($name -match '^dep_') { return 'department' }
    if ($name -match '^rank_') { return 'rank' }
    if ($name -match 'authority') { return 'authority' }
    if ($name -match 'password') { return 'account' }
    if ($name -match 'login|index') { return 'shell' }
    return 'other'
}

$rows = @()
foreach ($f in Get-ChildItem $viewsDir -Filter *.html | Sort-Object Name) {
    $text = Get-Content $f.FullName -Raw -Encoding UTF8

    $endpoints = @()
    foreach ($m in [regex]::Matches($text, 'url:\s*[''"]([^''"]+)[''"]')) { $endpoints += $m.Groups[1].Value }
    foreach ($m in [regex]::Matches($text, '\.(?:post|get)\(\s*[''"]([^''"]+)[''"]')) { $endpoints += $m.Groups[1].Value }
    foreach ($m in [regex]::Matches($text, 'action=[''"]([^''"]+)[''"]')) { $endpoints += $m.Groups[1].Value }
    $endpoints = @($endpoints | Where-Object { $_ -like '/*' } | Sort-Object -Unique)

    $flags = @()
    foreach ($m in [regex]::Matches($text, '\{\{\s*if\s+\.([A-Za-z_][A-Za-z0-9_]*)')) { $flags += $m.Groups[1].Value }
    $flags = @($flags | Sort-Object -Unique)

    $rows += [pscustomobject]@{
        file      = $f.Name
        module    = (& $moduleOf $f.Name)
        lines     = ($text -split [char]10).Count
        endpoints = $endpoints
        flags     = $flags
        goExpr    = ([regex]::Matches($text, '\{\{[^}]*\}\}')).Count
    }
}

$endpointCount = @{}
foreach ($r in $rows) { foreach ($e in $r.endpoints) { $endpointCount[$e] = 1 + [int]$endpointCount[$e] } }
$allEndpoints = @($endpointCount.Keys | Sort-Object)
$allFlags = @($rows | ForEach-Object { $_.flags } | Sort-Object -Unique)

$md = New-Object System.Collections.Generic.List[string]
$md.Add('# go 版视图审计')
$md.Add('')
$md.Add('> 作者：鄢桥志  ')
$md.Add('> 由 `scripts/audit-views.ps1` 生成，勿手改。数据来源：`../go-hrms/views/*.html`')
$md.Add('')
$md.Add('## 总量')
$md.Add('')
$md.Add('- 页面数：' + $rows.Count)
$md.Add('- 去重接口：' + $allEndpoints.Count)
$md.Add('- 权限位：' + ($allFlags -join ' / '))
$md.Add('')
$md.Add('## 按模块')
$md.Add('')
$md.Add('| 模块 | 页面数 | 行数 | 去重接口 | 模板表达式 |')
$md.Add('| --- | ---: | ---: | ---: | ---: |')
foreach ($g in ($rows | Group-Object module | Sort-Object Name)) {
    $eps = @($g.Group | ForEach-Object { $_.endpoints } | Sort-Object -Unique).Count
    $md.Add('| ' + $g.Name + ' | ' + $g.Count + ' | ' + (($g.Group | Measure-Object lines -Sum).Sum) + ' | ' + $eps + ' | ' + (($g.Group | Measure-Object goExpr -Sum).Sum) + ' |')
}
$md.Add('')
$md.Add('## 页面明细')
$md.Add('')
$md.Add('| 页面 | 模块 | 行数 | 接口 | 权限位 |')
$md.Add('| --- | --- | ---: | --- | --- |')
foreach ($r in $rows) {
    $md.Add('| ' + $r.file + ' | ' + $r.module + ' | ' + $r.lines + ' | ' + ($r.endpoints -join ', ') + ' | ' + ($r.flags -join ', ') + ' |')
}
$md.Add('')
$md.Add('## 全部接口（按引用页面数倒序）')
$md.Add('')
$md.Add('| 接口 | 引用页面数 |')
$md.Add('| --- | ---: |')
foreach ($e in ($allEndpoints | Sort-Object { -$endpointCount[$_] })) {
    $md.Add('| `' + $e + '` | ' + $endpointCount[$e] + ' |')
}

Set-Content -Path (Join-Path $root 'docs/views-audit.md') -Value ($md -join [char]10) -Encoding UTF8
$rows | ConvertTo-Json -Depth 6 | Set-Content -Path (Join-Path $root 'docs/views-audit.json') -Encoding UTF8
Write-Host ('页面 ' + $rows.Count + '，接口 ' + $allEndpoints.Count + '，权限位 ' + $allFlags.Count) -ForegroundColor Green
