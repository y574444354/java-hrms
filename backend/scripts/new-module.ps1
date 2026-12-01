# 生成一个后端模块的骨架：entity / mapper / dto / service / controller + H2 建表 + 台账行
# 用法: pwsh scripts/new-module.ps1 <id> <Name>
# 例:   pwsh scripts/new-module.ps1 expense Expense   ->  /expense/*  + Expense 类

param(
    [Parameter(Mandatory = $true)][string]$Id,
    [Parameter(Mandatory = $true)][string]$Name
)

$ErrorActionPreference = 'Stop'
try { [Console]::OutputEncoding = [System.Text.Encoding]::UTF8 } catch {}

if ($Id -notmatch '^[a-z][a-z0-9]*$') { throw "id 必须是小写字母开头的 camelCase，例如 expense" }
if ($Name -notmatch '^[A-Z][A-Za-z0-9]*$') { throw "Name 必须是 PascalCase，例如 Expense" }

$root = Split-Path -Parent $PSScriptRoot
$javaRoot = Join-Path $root 'src/main/java/com/hrms'
$table = $Id
$camelId = $Id + 'Id'
$lower = $Id.Substring(0, 1).ToLower() + $Id.Substring(1)

function WriteJava($rel, $text) {
    $full = Join-Path $javaRoot $rel
    New-Item -ItemType Directory -Force -Path (Split-Path -Parent $full) | Out-Null
    [System.IO.File]::WriteAllText($full, $text, (New-Object System.Text.UTF8Encoding($false)))
}
function Fill($text) {
    return $text.Replace('@@NAME@@', $Name).Replace('@@ID@@', $Id).Replace('@@CAMEL@@', $camelId).Replace('@@SNAKE@@', ($table + '_id')).Replace('@@TABLE@@', $table)
}

$entity = @'
package com.hrms.entity;

import java.time.LocalDate;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;

/**
 * @@TABLE@@ 表，由 scripts/new-module.ps1 生成。
 *
 * <p>先保持这个最小字段集跑通，再按业务补字段；补字段同时改 schema-h2.sql 与 docs/port-ledger.json。
 */
@TableName("@@TABLE@@")
public class @@NAME@@ {

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    private String @@CAMEL@@;

    private String name;

    /** 软删除时间。 */
    private LocalDate deletedAt;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String get@@CAP@@() { return @@CAMEL@@; }
    public void set@@CAP@@(String @@CAMEL@@) { this.@@CAMEL@@ = @@CAMEL@@; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDate getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDate deletedAt) { this.deletedAt = deletedAt; }
}
'@

$mapper = @'
package com.hrms.mapper;

import java.util.List;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hrms.entity.@@NAME@@;

import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/** @@TABLE@@ 数据访问。limit 为 null 表示不分页。 */
public interface @@NAME@@Mapper extends BaseMapper<@@NAME@@> {

    String COLS = "id, @@SNAKE@@, name";

    @Select("<script>select " + COLS + " from @@TABLE@@ where deleted_at is null "
            + "<if test='name != null'> and name like concat('%', #{name}, '%') </if>"
            + "order by id"
            + "<if test='limit != null'> limit #{limit} offset #{offset} </if></script>")
    List<@@NAME@@> page(@Param("name") String name,
                       @Param("offset") Integer offset,
                       @Param("limit") Integer limit);

    @Select("<script>select count(*) from @@TABLE@@ where deleted_at is null "
            + "<if test='name != null'> and name like concat('%', #{name}, '%') </if></script>")
    long total(@Param("name") String name);
}
'@

$createDto = @'
package com.hrms.dto;

import jakarta.validation.constraints.NotBlank;

/** 新增 @@NAME@@ 入参。 */
public class @@NAME@@CreateDTO {

    @NotBlank(message = "name 不能为空")
    private String name;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
'@

$editDto = @'
package com.hrms.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 编辑 @@NAME@@ 入参。 */
public class @@NAME@@EditDTO {

    @NotNull(message = "id 不能为空")
    private Long id;

    @NotBlank(message = "name 不能为空")
    private String name;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
}
'@

$service = @'
package com.hrms.service;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.hrms.dto.@@NAME@@CreateDTO;
import com.hrms.dto.@@NAME@@EditDTO;
import com.hrms.entity.@@NAME@@;
import com.hrms.mapper.@@NAME@@Mapper;

import org.springframework.stereotype.Service;

/** @@NAME@@ 业务，由 scripts/new-module.ps1 生成。 */
@Service
public class @@NAME@@Service {

    private final @@NAME@@Mapper mapper;

    public @@NAME@@Service(@@NAME@@Mapper mapper) {
        this.mapper = mapper;
    }

    /** 列表结果；空列表也返回 2000。 */
    public record Page(int code, long total, List<@@NAME@@> rows) {
    }

    public void create(@@NAME@@CreateDTO dto) {
        @@NAME@@ row = new @@NAME@@();
        row.set@@CAP@@("@@ID@@" + "_" + ThreadLocalRandom.current().nextInt(1, Integer.MAX_VALUE));
        row.setName(dto.getName());
        mapper.insert(row);
    }

    public void edit(@@NAME@@EditDTO dto) {
        mapper.update(null, new UpdateWrapper<@@NAME@@>()
                .set("name", dto.getName())
                .eq("id", dto.getId()));
    }

    public void delete(String businessId) {
        mapper.update(null, new UpdateWrapper<@@NAME@@>()
                .set("deleted_at", LocalDate.now())
                .eq("@@SNAKE@@", businessId));
    }

    public Page query(String keyword, Integer page, Integer limit) {
        String filter = (keyword == null || keyword.isBlank() || "all".equals(keyword)) ? null : keyword;
        Integer offset = null;
        Integer size = null;
        if (page != null && limit != null) {
            offset = (page - 1) * limit;
            size = limit;
        }
        List<@@NAME@@> rows = mapper.page(filter, offset, size);
        return new Page(2000, mapper.total(filter), rows);
    }
}
'@

$controller = @'
package com.hrms.controller;

import com.hrms.common.ApiResult;
import com.hrms.dto.@@NAME@@CreateDTO;
import com.hrms.dto.@@NAME@@EditDTO;
import com.hrms.service.@@NAME@@Service;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** @@NAME@@ 相关，路由由脚手架生成：/@@ID@@/... */
@RestController
@RequestMapping("/@@ID@@")
public class @@NAME@@Controller {

    private final @@NAME@@Service service;

    public @@NAME@@Controller(@@NAME@@Service service) {
        this.service = service;
    }

    @PostMapping("/create")
    public ApiResult<Void> create(@Valid @RequestBody @@NAME@@CreateDTO dto) {
        service.create(dto);
        return ApiResult.ok();
    }

    @PostMapping("/edit")
    public ApiResult<Void> edit(@Valid @RequestBody @@NAME@@EditDTO dto) {
        service.edit(dto);
        return ApiResult.ok();
    }

    @DeleteMapping("/delete/{businessId}")
    public ApiResult<Void> delete(@PathVariable("businessId") String businessId) {
        service.delete(businessId);
        return ApiResult.ok();
    }

    @GetMapping({"/query", "/query/{keyword}"})
    public ApiResult<Object> query(@PathVariable(value = "keyword", required = false) String keyword,
                                   @RequestParam(value = "page", required = false) Integer page,
                                   @RequestParam(value = "limit", required = false) Integer limit) {
        @@NAME@@Service.Page result = service.query(keyword, page, limit);
        return ApiResult.of(result.code(), result.total(), result.rows());
    }
}
'@

$cap = $Id.Substring(0, 1).ToUpper() + $Id.Substring(1)
$entityText = (Fill $entity).Replace('@@CAP@@', $cap)
$serviceText = (Fill $service).Replace('@@CAP@@', $cap)
WriteJava ("entity/$Name.java") $entityText
WriteJava ("mapper/$Name" + "Mapper.java") (Fill $mapper)
WriteJava ("dto/$Name" + "CreateDTO.java") (Fill $createDto)
WriteJava ("dto/$Name" + "EditDTO.java") (Fill $editDto)
WriteJava ("service/$Name" + "Service.java") $serviceText
WriteJava ("controller/$Name" + "Controller.java") (Fill $controller)

# H2 建表：插到 scaffold 锚点前
$schemaPath = Join-Path $root 'src/main/resources/schema-h2.sql'
$ddl = @"
create table if not exists $table (
  id bigint auto_increment primary key,
  $($table)_id varchar(32) not null,
  name varchar(64) not null,
  deleted_at date
);

-- scaffold:end
"@
$schemaText = [System.IO.File]::ReadAllText($schemaPath)
if ($schemaText -notmatch "create table if not exists $table") {
    $schemaText = $schemaText.Replace('-- scaffold:end', $ddl.TrimEnd())
    [System.IO.File]::WriteAllText($schemaPath, $schemaText, (New-Object System.Text.UTF8Encoding($false)))
    Write-Host ("已插入建表语句: " + $table) -ForegroundColor Green
}

# 台账追加一行（用 node 精确改 JSON，避免 PowerShell 重排中文）
$ledgerPath = Join-Path $root 'docs/port-ledger.json'
$rowJson = '{"id":"' + $Id + '","name":"' + $Name + '","go":"-","status":"missing","note":"脚手架生成，待补业务"}'
if (Get-Command node -ErrorAction SilentlyContinue) {
    $rowFile = [System.IO.Path]::GetTempFileName()
    [System.IO.File]::WriteAllText($rowFile, $rowJson, (New-Object System.Text.UTF8Encoding($false)))
    $nodeCode = @'
const fs = require('fs')
const ledgerPath = process.argv[1]
const rowPath = process.argv[2]
const row = JSON.parse(fs.readFileSync(rowPath, 'utf8'))
const ledger = JSON.parse(fs.readFileSync(ledgerPath, 'utf8'))
if (ledger.rows.some((r) => r.id === row.id)) {
  console.log('台账已存在，跳过')
} else {
  ledger.rows.push(row)
  ledger.updated = new Date().toISOString().slice(0, 10)
  fs.writeFileSync(ledgerPath, JSON.stringify(ledger, null, 2) + String.fromCharCode(10))
  console.log('台账已追加 ' + row.id)
}
'@
    node -e $nodeCode $ledgerPath $rowFile
    Remove-Item $rowFile -Force -ErrorAction SilentlyContinue
} else {
    Write-Host ("未找到 node，请手动把这一行加进 docs/port-ledger.json：" + $rowJson) -ForegroundColor Yellow
}

Write-Host ""
Write-Host "后端模块已生成：" -ForegroundColor Cyan
Write-Host ("  entity/$Name.java  mapper/$Name" + "Mapper.java  dto/2 个  service/  controller/")
Write-Host "下一步（必须做，否则不算完成）："
Write-Host "  1. 按业务补字段：entity + schema-h2.sql + 前端表单"
Write-Host "  2. 写 e2e 用例：src/test/java/com/hrms/e2e/<Name>E2ETest.java"
Write-Host "  3. 跑 pwsh scripts/check.ps1 与 pwsh scripts/verify.ps1 -E2E"
Write-Host "  4. 台账状态从 missing 改成 have it"
