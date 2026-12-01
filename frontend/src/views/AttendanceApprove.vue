<template>
  <el-card shadow="never">
    <div class="toolbar">
      <span class="title">待我审批的考勤</span>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="staff_name" label="员工" width="120" />
      <el-table-column prop="staff_id" label="工号" width="120" />
      <el-table-column prop="date" label="月份" width="120" />
      <el-table-column prop="work_days" label="出勤天数" width="110" />
      <el-table-column prop="leave_days" label="缺勤天数" width="110" />
      <el-table-column prop="overtime_days" label="加班天数" width="110" />
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button v-if="can('attendance_approve', 'update')" link type="success" @click="decide(row, true)">通过</el-button>
          <el-button v-if="can('attendance_approve', 'update')" link type="danger" @click="decide(row, false)">拒绝</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-empty v-if="!loading && rows.length === 0" description="没有待审批的考勤" />
  </el-card>
</template>

<script setup lang="ts">
import { usePermission } from '../composables/usePermission'
import { onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import { approve, queryPending, reject, type PendingRow } from '../api/attendance'
import { ApiError } from '../api/http'
import { useSession } from '../stores/session'

const { can } = usePermission()


const session = useSession()
const rows = ref<PendingRow[]>([])
const loading = ref(false)

async function load() {
  const leader = session.user?.staffId
  if (!leader) {
    return
  }
  loading.value = true
  try {
    const result = await queryPending(leader)
    rows.value = result.msg ?? []
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '加载失败')
  } finally {
    loading.value = false
  }
}

async function decide(row: PendingRow, accepted: boolean) {
  const action = accepted ? '通过' : '拒绝'
  try {
    await ElMessageBox.confirm(
      '确认' + action + '「' + row.staff_name + '」' + row.date + ' 的考勤？' +
        (accepted ? '通过后会按考勤重算当月薪资。' : ''),
      '提示',
      { type: 'warning' },
    )
  } catch {
    return
  }
  try {
    if (accepted) {
      await approve(row.attendance_id)
    } else {
      await reject(row.attendance_id)
    }
    ElMessage.success(action + '成功')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : action + '失败')
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.title {
  font-weight: 600;
}
</style>
