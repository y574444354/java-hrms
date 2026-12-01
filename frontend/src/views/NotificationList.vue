<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="按标题搜索"
          clearable
          class="search"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button v-if="can('notification', 'create')" @click="openCreate">新增通知</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="notice_title" label="通知标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="type" label="类型" width="120">
          <template #default="{ row }">
            <el-tag :type="row.type === '紧急通知' ? 'danger' : 'info'" size="small">{{ row.type }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="date" label="通知日期" width="130" />
        <el-table-column prop="notice_content" label="内容" min-width="220" show-overflow-tooltip />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="can('notification', 'update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="can('notification', 'delete')" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="detailVisible" :title="detail?.notice_title" width="600px">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="类型">{{ detail?.type }}</el-descriptions-item>
        <el-descriptions-item label="日期">{{ detail?.date }}</el-descriptions-item>
        <el-descriptions-item label="内容">
          <div class="detail-content">{{ detail?.notice_content }}</div>
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑通知' : '新增通知'" width="600px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="标题" required>
          <el-input v-model="form.notice_title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="类型" required>
          <el-select v-model="form.type" placeholder="选择通知类型">
            <el-option v-for="t in NOTICE_TYPES" :key="t" :label="t" :value="t" />
          </el-select>
        </el-form-item>
        <el-form-item label="日期" required>
          <el-date-picker v-model="form.date" type="date" value-format="YYYY-MM-DD" placeholder="选择日期" />
        </el-form-item>
        <el-form-item label="内容" required>
          <el-input v-model="form.notice_content" type="textarea" :rows="5" placeholder="请输入通知内容" />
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
import { ElMessage, ElMessageBox } from 'element-plus'

import { ApiError } from '../api/http'
import {

  createNotification,
  deleteNotification,
  listNotifications,
  NOTICE_TYPES,
  searchNotifications,
  updateNotification,
  type NotificationRow,
} from '../api/notification'

const { can } = usePermission()

const rows = ref<NotificationRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const detailVisible = ref(false)
const detail = ref<NotificationRow | null>(null)
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Partial<NotificationRow>>({})

function emptyForm(): Partial<NotificationRow> {
  return {
    notice_title: '',
    type: '新闻通知',
    date: new Date().toISOString().slice(0, 10),
    notice_content: '',
  }
}

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await searchNotifications(keyword.value, page.value, limit.value)
      : await listNotifications(page.value, limit.value)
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
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openDetail(row: NotificationRow) {
  detail.value = row
  detailVisible.value = true
}

function openEdit(row: NotificationRow) {
  editing.value = true
  Object.assign(form, emptyForm(), row, { date: (row.date ?? '').slice(0, 10) })
  dialogVisible.value = true
}

async function submit() {
  if (!form.notice_title || !form.type || !form.date || !form.notice_content) {
    ElMessage.warning('标题、类型、日期、内容都必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateNotification({ ...form })
    } else {
      await createNotification({ ...form })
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

async function remove(row: NotificationRow) {
  try {
    await ElMessageBox.confirm('确定删除通知「' + row.notice_title + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteNotification(row.notice_id)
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
