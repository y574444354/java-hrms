<template>
  <div>
    <el-card shadow="never">
      <el-empty v-if="forbidden" description="没有权限：此页面仅超级管理员可用" />
      <div v-if="!forbidden" class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="按工号搜索"
          clearable
          class="search"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-button type="primary" @click="reload">查询</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-if="!forbidden" v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="staff_id" label="工号" width="140" />
        <el-table-column prop="staff_name" label="姓名" width="140" />
        <el-table-column label="密码摘要（MD5）" min-width="320">
          <template #default="{ row }">
            <span class="hash">{{ row.password }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="140" fixed="right">
          <template #default="{ row }">
            <el-button v-if="can('password', 'query')" link type="primary" @click="openReset(row)">重置密码</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination v-if="!forbidden"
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

    <el-dialog v-model="dialogVisible" title="重置密码" width="420px">
      <el-form label-width="90px">
        <el-form-item label="工号">
          <el-input :model-value="editing?.staff_id" disabled />
        </el-form-item>
        <el-form-item label="新密码" required>
          <el-input v-model="newPassword" type="password" show-password placeholder="至少 6 位" />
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
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { ApiError } from '../api/http'
import { listPasswords, resetPassword, searchPasswords, type PasswordRow } from '../api/password'

const { can } = usePermission()


const forbidden = ref(false)
const rows = ref<PasswordRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const saving = ref(false)
const newPassword = ref('')
const editing = ref<PasswordRow | null>(null)

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await searchPasswords(keyword.value, page.value, limit.value)
      : await listPasswords(page.value, limit.value)
    rows.value = result.msg ?? []
    total.value = result.total ?? 0
  } catch (e) {
    if (e instanceof ApiError && e.code === 403) {
      forbidden.value = true
      return
    }
    ElMessage.error(e instanceof ApiError ? e.message : '加载失败')
  } finally {
    loading.value = false
  }
}

function reload() {
  page.value = 1
  load()
}

function openReset(row: PasswordRow) {
  editing.value = row
  newPassword.value = ''
  dialogVisible.value = true
}

async function submit() {
  if (!editing.value) {
    return
  }
  if (newPassword.value.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  saving.value = true
  try {
    await resetPassword(editing.value.staff_id, newPassword.value)
    ElMessage.success('保存成功')
    dialogVisible.value = false
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '保存失败')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.hash {
  font-family: Consolas, Monaco, monospace;
  color: #606266;
  font-size: 12px;
}
</style>
