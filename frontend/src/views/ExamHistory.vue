<template>
  <el-card shadow="never">
    <div class="toolbar">
      <span class="title">我的考试成绩</span>
      <el-button @click="load">刷新</el-button>
    </div>

    <el-table v-loading="loading" :data="rows" border stripe>
      <el-table-column prop="name" label="考试名称" min-width="200" />
      <el-table-column prop="date" label="考试日期" width="140" />
      <el-table-column prop="score" label="得分" width="100">
        <template #default="{ row }">
          <el-tag :type="row.score >= 60 ? 'success' : 'danger'" size="small">{{ row.score }}</el-tag>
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
      @size-change="load"
    />
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'

import { listScoresByStaff, type ScoreRow } from '../api/exam'
import { ApiError } from '../api/http'
import { useSession } from '../stores/session'

const session = useSession()
const rows = ref<ScoreRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const loading = ref(false)

async function load() {
  if (!session.user) {
    return
  }
  loading.value = true
  try {
    const result = await listScoresByStaff(session.user.staffId, page.value, limit.value)
    rows.value = result.msg ?? []
    total.value = result.total ?? 0
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '加载失败')
  } finally {
    loading.value = false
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
