<template>
  <el-card shadow="never">
    <div class="toolbar">
      <span class="title">站内消息</span>
      <el-switch v-model="unreadOnly" active-text="只看未读" @change="reload" />
      <el-button @click="readAll">全部已读</el-button>
      <el-button @click="load">刷新</el-button>
      <span class="total">未读 {{ unread }} 条</span>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="title" label="标题" min-width="220" />
      <el-table-column prop="type" label="类型" width="110" />
      <el-table-column prop="created_at" label="时间" width="180" />
      <el-table-column label="状态" width="100">
        <template #default="{ row }">
          <el-tag :type="row.is_read === 1 ? 'info' : 'danger'" size="small">
            {{ row.is_read === 1 ? '已读' : '未读' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" :disabled="row.is_read === 1" @click="readOne(row)">标记已读</el-button>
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
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { ApiError } from '../api/http'
import { listMessages, markAllRead, markRead, unreadCount, type MessageRow } from '../api/message'
import { useSession } from '../stores/session'

const session = useSession()
const rows = ref<MessageRow[]>([])
const total = ref(0)
const unread = ref(0)
const page = ref(1)
const limit = ref(10)
const unreadOnly = ref(false)
const loading = ref(false)

async function load() {
  const staffId = session.user?.staffId
  if (!staffId) {
    return
  }
  loading.value = true
  try {
    const result = await listMessages(staffId, unreadOnly.value, page.value, limit.value)
    rows.value = result.msg ?? []
    total.value = result.total ?? 0
    unread.value = (await unreadCount(staffId)).msg ?? 0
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

async function readOne(row: MessageRow) {
  try {
    await markRead(row.id)
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '操作失败')
  }
}

async function readAll() {
  const staffId = session.user?.staffId
  if (!staffId) {
    return
  }
  try {
    await markAllRead(staffId)
    ElMessage.success('已全部标记为已读')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '操作失败')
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
.title {
  font-weight: 600;
}
</style>
