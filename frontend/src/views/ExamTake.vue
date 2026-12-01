<template>
  <el-card v-loading="loading" shadow="never">
    <template v-if="paper && !submitted">
      <div class="head">
        <span class="title">{{ paper.example.name }}</span>
        <span class="meta">时长 {{ paper.example.limit }} 分钟 · 共 {{ paper.items.length }} 题</span>
      </div>

      <div v-for="item in paper.items" :key="item.num" class="question">
        <div class="q-title">{{ item.num }}. {{ item.title }}</div>
        <el-radio-group v-model="answers[item.num]">
          <el-radio v-for="opt in item.items" :key="opt" :value="opt">{{ opt }}</el-radio>
        </el-radio-group>
      </div>

      <div class="actions">
        <el-button type="primary" :loading="saving" @click="submit">交卷</el-button>
        <el-button @click="router.back()">返回</el-button>
      </div>
    </template>

    <el-result v-else-if="submitted" icon="success" title="交卷完成" :sub-title="'得分：' + score">
      <template #extra>
        <el-button type="primary" @click="router.push('/exam-history')">查看成绩</el-button>
        <el-button @click="router.push('/examples')">返回列表</el-button>
      </template>
    </el-result>

    <el-empty v-else description="试卷不存在或已删除" />
  </el-card>
</template>

<script setup lang="ts">
import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { renderExam, submitExam, type ExamPaper } from '../api/exam'
import { ApiError } from '../api/http'
import { useSession } from '../stores/session'

const route = useRoute()
const router = useRouter()
const session = useSession()

const paper = ref<ExamPaper | null>(null)
const answers = reactive<Record<number, string>>({})
const loading = ref(false)
const saving = ref(false)
const submitted = ref(false)
const score = ref(0)

async function load() {
  loading.value = true
  try {
    paper.value = (await renderExam(Number(route.params.id))).msg
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '加载失败')
  } finally {
    loading.value = false
  }
}

async function submit() {
  if (!paper.value || !session.user) {
    return
  }
  const unanswered = paper.value.items.filter((i) => !answers[i.num]).length
  if (unanswered > 0) {
    ElMessage.warning('还有 ' + unanswered + ' 题未作答')
    return
  }
  saving.value = true
  try {
    const commit: Record<string, string> = {}
    for (const [num, ans] of Object.entries(answers)) {
      commit[String(num)] = ans
    }
    const result = await submitExam({
      example_id: paper.value.example.example_id,
      staff_id: session.user.staffId,
      staff_name: session.user.name,
      name: paper.value.example.name,
      date: new Date().toISOString().slice(0, 10),
      content: paper.value.example.content ?? '',
      commit: JSON.stringify(commit),
    })
    score.value = result.msg
    submitted.value = true
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '交卷失败')
  } finally {
    saving.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.head {
  display: flex;
  align-items: baseline;
  gap: 12px;
  margin-bottom: 20px;
}
.title {
  font-size: 18px;
  font-weight: 600;
}
.meta {
  color: #909399;
  font-size: 13px;
}
.question {
  padding: 12px 0;
  border-top: 1px solid #f0f0f0;
}
.q-title {
  margin-bottom: 8px;
}
.actions {
  margin-top: 20px;
}
</style>
