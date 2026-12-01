<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="按姓名搜索"
          clearable
          class="search"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button v-if="can('candidate', 'create')" @click="openCreate">新增候选人</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="name" label="姓名" width="110" />
        <el-table-column prop="job_name" label="应聘职位" width="140" />
        <el-table-column prop="edu_level" label="学历" width="90" />
        <el-table-column prop="major" label="专业" width="130" />
        <el-table-column prop="experience" label="经验" width="100" />
        <el-table-column prop="email" label="邮箱" min-width="170" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="statusType(row.status)" size="small">{{ STATUS_LABEL[row.status] }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <el-button v-if="can('candidate', 'update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="can('candidate', 'update')" link type="success" :disabled="row.status === 2" @click="decide(row, true)">录取</el-button>
            <el-button v-if="can('candidate', 'update')" link type="warning" :disabled="row.status === 1" @click="decide(row, false)">拒绝</el-button>
            <el-button v-if="can('candidate', 'delete')" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑候选人' : '新增候选人'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="应聘职位" required>
          <el-input v-model="form.job_name" />
        </el-form-item>
        <el-form-item label="学历">
          <el-input v-model="form.edu_level" placeholder="如 本科" />
        </el-form-item>
        <el-form-item label="专业">
          <el-input v-model="form.major" />
        </el-form-item>
        <el-form-item label="工作经验">
          <el-input v-model="form.experience" placeholder="如 3 年" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="面试官工号">
          <el-input v-model="form.staff_id" placeholder="指派面试官，可留空" />
        </el-form-item>
        <el-form-item label="简历说明">
          <el-input v-model="form.describe" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="面试评价">
          <el-input v-model="form.evaluation" type="textarea" :rows="3" />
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

import {
  acceptCandidate,
  createCandidate,
  deleteCandidate,
  listCandidates,
  rejectCandidate,
  searchCandidates,
  STATUS_LABEL,
  updateCandidate,
  type CandidateRow,
} from '../api/candidate'
import { ApiError } from '../api/http'

const { can } = usePermission()


const rows = ref<CandidateRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Partial<CandidateRow>>({})

function statusType(status: number) {
  if (status === 2) return 'success'
  if (status === 1) return 'danger'
  return 'warning'
}

function emptyForm(): Partial<CandidateRow> {
  return {
    name: '',
    job_name: '',
    edu_level: '本科',
    major: '',
    experience: '',
    describe: '',
    email: '',
    evaluation: '',
    staff_id: '',
  }
}

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await searchCandidates(keyword.value, page.value, limit.value)
      : await listCandidates(page.value, limit.value)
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

function openEdit(row: CandidateRow) {
  editing.value = true
  Object.assign(form, emptyForm(), row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.name || !form.job_name) {
    ElMessage.warning('姓名和应聘职位必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateCandidate({ ...form })
    } else {
      await createCandidate({ ...form })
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

async function decide(row: CandidateRow, accepted: boolean) {
  const action = accepted ? '录取' : '拒绝'
  try {
    await ElMessageBox.confirm('确认' + action + '候选人「' + row.name + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    if (!row.id) {
      ElMessage.error('缺少候选人 ID')
      return
    }
    if (accepted) {
      await acceptCandidate(row.id)
    } else {
      await rejectCandidate(row.id)
    }
    ElMessage.success(action + '成功')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : action + '失败')
  }
}

async function remove(row: CandidateRow) {
  try {
    await ElMessageBox.confirm('确定删除候选人「' + row.name + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteCandidate(row.candidate_id)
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
