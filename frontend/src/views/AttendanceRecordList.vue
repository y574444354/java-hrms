<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="按姓名精确搜索"
          clearable
          class="search"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button v-if="can('attendance', 'create')" @click="openCreate">上报考勤</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="staff_name" label="姓名" width="110" />
        <el-table-column prop="staff_id" label="工号" width="110" />
        <el-table-column prop="date" label="月份" width="110" />
        <el-table-column prop="work_days" label="出勤" width="90" />
        <el-table-column prop="leave_days" label="缺勤" width="90" />
        <el-table-column prop="overtime_days" label="加班" width="90" />
        <el-table-column label="审批状态" width="120">
          <template #default="{ row }">
            <el-tag :type="statusType(row.approve)" size="small">{{ STATUS[row.approve] ?? '未知' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canOnRow('attendance', 'update', row.staff_id)" link type="primary" :disabled="row.approve !== 0" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="canOnRow('attendance', 'delete', row.staff_id)" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑考勤' : '上报考勤'" width="520px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="工号" required>
          <el-input v-model="form.staff_id" :disabled="editing" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.staff_name" />
        </el-form-item>
        <el-form-item label="月份" required>
          <el-input v-model="form.date" placeholder="如 2026-12" />
        </el-form-item>
        <el-form-item label="出勤天数">
          <el-input-number v-model="form.work_days" :min="0" :max="31" />
        </el-form-item>
        <el-form-item label="缺勤天数">
          <el-input-number v-model="form.leave_days" :min="0" :max="31" />
        </el-form-item>
        <el-form-item label="加班天数">
          <el-input-number v-model="form.overtime_days" :min="0" :max="31" />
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
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  createAttendance,
  deleteAttendance,
  listAttendance,
  listAttendanceByName,
  updateAttendance,
  type AttendanceRow,
} from '../api/attendance'
import { ApiError } from '../api/http'

const { can, canOnRow } = usePermission()


const route = useRoute()

const STATUS: Record<number, string> = { 0: '待审批', 1: '已通过', 2: '已拒绝' }

const rows = ref<AttendanceRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Partial<AttendanceRow>>({})

function statusType(status: number) {
  if (status === 1) return 'success'
  if (status === 2) return 'danger'
  return 'warning'
}

function emptyForm(): Partial<AttendanceRow> {
  return {
    staff_id: '',
    staff_name: '',
    date: new Date().toISOString().slice(0, 7),
    work_days: 22,
    leave_days: 0,
    overtime_days: 0,
  }
}

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await listAttendanceByName(keyword.value, page.value, limit.value)
      : await listAttendance(page.value, limit.value)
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

function openEdit(row: AttendanceRow) {
  editing.value = true
  Object.assign(form, emptyForm(), row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.staff_id || !form.staff_name || !form.date) {
    ElMessage.warning('工号、姓名、月份必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateAttendance({ ...form })
    } else {
      await createAttendance({ ...form })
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

async function remove(row: AttendanceRow) {
  try {
    await ElMessageBox.confirm('确定删除「' + row.staff_name + '」' + row.date + ' 的考勤？', '提示', {
      type: 'warning',
    })
  } catch {
    return
  }
  try {
    await deleteAttendance(row.attendance_id)
    ElMessage.success('已删除')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '删除失败')
  }
}

onMounted(async () => {
  await load()
  if (route.query.create === '1') {
    openCreate()
  }
})
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}
</style>
