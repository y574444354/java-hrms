<template>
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
        <el-button v-if="can('example', 'create')" @click="openCreate">新增考试</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="name" label="考试名称" min-width="180" />
        <el-table-column prop="date" label="考试日期" width="130" />
        <el-table-column prop="describe" label="说明" min-width="200" show-overflow-tooltip />
        <el-table-column prop="limit" label="时长(分钟)" width="110" />
        <el-table-column label="操作" width="230" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" :disabled="!row.content" @click="take(row)">去作答</el-button>
            <el-button v-if="can('example', 'update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="can('example', 'delete')" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑考试' : '新增考试'" width="640px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="考试名称" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="考试日期">
          <el-date-picker v-model="form.date" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="时长(分钟)">
          <el-input-number v-model="form.limit" :min="0" :step="10" />
        </el-form-item>
        <el-form-item label="说明">
          <el-input v-model="form.describe" />
        </el-form-item>
        <el-form-item label="题目内容">
          <div class="upload-row">
            <el-upload :auto-upload="false" :show-file-list="false" accept=".xlsx" :on-change="onFile">
              <el-button>上传 xlsx 题库</el-button>
            </el-upload>
            <span v-if="parsedCount > 0" class="hint">已解析 {{ parsedCount }} 题</span>
          </div>
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="6"
            placeholder="按题库格式填写；解析与评分引擎尚未移植，暂只做保存"
          />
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
import { usePermission } from '../composables/usePermission'
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { ApiError } from '../api/http'
import {

  createExample,
  deleteExample,
  listExamples,
  parseExampleFile,
  searchExamples,
  updateExample,
  type ExampleRow,
} from '../api/example'

const { can } = usePermission()

const router = useRouter()
const rows = ref<ExampleRow[]>([]);
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const parsedCount = ref(0)
const form = reactive<Partial<ExampleRow>>({})

function emptyForm(): Partial<ExampleRow> {
  return { name: '', date: new Date().toISOString().slice(0, 10), describe: '', limit: 60, content: '' }
}

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await searchExamples(keyword.value, page.value, limit.value)
      : await listExamples(page.value, limit.value)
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

function take(row: ExampleRow) {
  router.push('/exams/' + row.id + '/take')
}

async function onFile(file: { raw?: File }) {
  if (!file.raw) {
    return
  }
  try {
    const result = await parseExampleFile(file.raw)
    const items = result.msg ?? []
    form.content = JSON.stringify(items, null, 2)
    parsedCount.value = items.length
    ElMessage.success('已解析 ' + items.length + ' 题')
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '解析失败')
  }
}

function openCreate() {
  editing.value = false
  parsedCount.value = 0
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(row: ExampleRow) {
  editing.value = true
  parsedCount.value = 0
  Object.assign(form, emptyForm(), row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.name) {
    ElMessage.warning('考试名称必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateExample({ id: form.id, name: form.name, date: form.date, describe: form.describe, limit: form.limit })
    } else {
      await createExample({ ...form })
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

async function remove(row: ExampleRow) {
  try {
    await ElMessageBox.confirm('确定删除考试「' + row.name + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteExample(row.example_id)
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
</style>
