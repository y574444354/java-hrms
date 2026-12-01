#!/usr/bin/env node
// 生成一个前端页面骨架：api 模块 + 列表页 + 路由 + 菜单
// 用法: node scripts/new-page.mjs <Name> [route] [label]
// 例:   node scripts/new-page.mjs Expense expense 费用报销

import { readFileSync, writeFileSync } from 'node:fs'
import { dirname, join } from 'node:path'
import { fileURLToPath } from 'node:url'

const root = join(dirname(fileURLToPath(import.meta.url)), '..')
const name = process.argv[2]
const route = process.argv[3] || (name ? name.toLowerCase() : '')
const label = process.argv[4] || name

if (!name || !/^[A-Z][A-Za-z0-9]*$/.test(name)) {
  console.error('用法: node scripts/new-page.mjs <Name> [route] [label]')
  console.error('  Name 必须是 PascalCase，例如 Expense')
  process.exit(1)
}
if (!route || !/^[a-z][a-z0-9-]*$/.test(route)) {
  console.error('route 必须是 kebab-case，例如 expense')
  process.exit(1)
}

const apiModule = name.charAt(0).toLowerCase() + name.slice(1)
const businessId = apiModule + 'Id'

const api = `import { http, type ApiResult } from './http'

export interface ${name}Row {
  id?: number
  ${businessId}: string
  name: string
}

export function list${name}(page: number, limit: number) {
  return http.get<${name}Row[]>('/${route}/query/all', { params: { page, limit } })
}

export function search${name}(keyword: string, page: number, limit: number) {
  return http.get<${name}Row[]>('/${route}/query/' + encodeURIComponent(keyword), {
    params: { page, limit },
  })
}

export function create${name}(dto: Partial<${name}Row>) {
  return http.post('/${route}/create', dto)
}

export function update${name}(dto: Partial<${name}Row>) {
  return http.post('/${route}/edit', dto)
}

export function delete${name}(businessId: string) {
  return http.delete('/${route}/delete/' + businessId)
}
`

const view = `<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="按名称搜索"
          clearable
          class="search"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button @click="openCreate">新增</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="name" label="名称" min-width="220" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="page"
        v-model:page-size="limit"
        :total="total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        class="pager"
        @current-change="load"
        @size-change="reload"
      />
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑' : '新增'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  create${name},
  delete${name},
  list${name},
  search${name},
  update${name},
  type ${name}Row,
} from '../api/${apiModule}'
import { ApiError } from '../api/http'

const rows = ref<${name}Row[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Partial<${name}Row>>({ name: '' })

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await search${name}(keyword.value, page.value, limit.value)
      : await list${name}(page.value, limit.value)
    rows.value = result.msg ?? []
    total.value = result.total ?? 0
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '加载失败')
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
}

function openCreate() {
  editing.value = false
  form.id = undefined
  form.${businessId} = undefined
  form.name = ''
  dialogVisible.value = true
}

function openEdit(row: ${name}Row) {
  editing.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.name) {
    ElMessage.warning('名称必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await update${name}({ ...form })
    } else {
      await create${name}({ ...form })
    }
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '保存失败')
  } finally {
    saving.value = false
  }
}

async function remove(row: ${name}Row) {
  try {
    await ElMessageBox.confirm('确定删除「' + row.name + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await delete${name}(row.${businessId})
    ElMessage.success('已删除')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '删除失败')
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
.search {
  width: 240px;
}
.total {
  margin-left: auto;
  color: #909399;
  font-size: 13px;
}
.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
`

writeFileSync(join(root, 'src/api', apiModule + '.ts'), api, 'utf8')
writeFileSync(join(root, 'src/views', name + 'List.vue'), view, 'utf8')

const routerPath = join(root, 'src/router/index.ts')
let routerText = readFileSync(routerPath, 'utf8')
const routeMarker = '// scaffold:routes'
if (!routerText.includes(routeMarker)) {
  console.error('router 缺少 // scaffold:routes 锚点，跳过路由注入')
} else if (routerText.includes("path: '" + route + "'")) {
  console.log('路由已存在，跳过')
} else {
  const line = "        { path: '" + route + "', name: '" + route + "', component: () => import('../views/" + name + "List.vue') },"
  routerText = routerText.replace('        ' + routeMarker, line + '\n        ' + routeMarker)
  writeFileSync(routerPath, routerText, 'utf8')
}

const layoutPath = join(root, 'src/layouts/DefaultLayout.vue')
let layoutText = readFileSync(layoutPath, 'utf8')
const menuMarker = '<!-- scaffold:menus -->'
if (!layoutText.includes(menuMarker)) {
  console.error('layout 缺少 scaffold:menus 锚点，跳过菜单注入')
} else if (layoutText.includes("index=\"/" + route + "\"")) {
  console.log('菜单已存在，跳过')
} else {
  const item = '        <el-menu-item index="/' + route + '">\n          <el-icon><Document /></el-icon>\n          <span>' + label + '</span>\n        </el-menu-item>'
  layoutText = layoutText.replace('        ' + menuMarker, '        ' + menuMarker + '\n' + item)
  writeFileSync(layoutPath, layoutText, 'utf8')
}

console.log('')
console.log('前端页面已生成：')
console.log('  src/api/' + apiModule + '.ts')
console.log('  src/views/' + name + 'List.vue')
console.log('  路由 /' + route + '，菜单「' + label + '」')
console.log('下一步：补业务字段（api + 表单 + 表格列），然后跑 pwsh scripts/check.ps1')
