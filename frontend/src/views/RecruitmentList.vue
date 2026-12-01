<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="按职位搜索"
          clearable
          class="search"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button v-if="can('recruitment', 'create')" @click="openCreate">发布职位</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="job_name" label="职位" width="140" />
        <el-table-column prop="job_type" label="类型" width="100" />
        <el-table-column prop="base_location" label="地点" width="100" />
        <el-table-column prop="base_salary" label="薪资" width="120" />
        <el-table-column prop="edu_level" label="学历" width="100" />
        <el-table-column prop="experience" label="经验" width="110" />
        <el-table-column prop="email" label="投递邮箱" min-width="180" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button link type="primary" @click="openDetail(row)">详情</el-button>
            <el-button v-if="can('recruitment', 'update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="can('recruitment', 'delete')" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="detailVisible" :title="detail?.job_name" width="640px">
      <el-descriptions :column="2" border>
        <el-descriptions-item label="类型">{{ detail?.job_type }}</el-descriptions-item>
        <el-descriptions-item label="地点">{{ detail?.base_location }}</el-descriptions-item>
        <el-descriptions-item label="薪资">{{ detail?.base_salary }}</el-descriptions-item>
        <el-descriptions-item label="学历">{{ detail?.edu_level }}</el-descriptions-item>
        <el-descriptions-item label="经验">{{ detail?.experience }}</el-descriptions-item>
        <el-descriptions-item label="邮箱">{{ detail?.email }}</el-descriptions-item>
      </el-descriptions>
      <div class="detail-desc">{{ detail?.describe }}</div>
    </el-dialog>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑职位' : '发布职位'" width="640px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="职位名称" required>
          <el-input v-model="form.job_name" />
        </el-form-item>
        <el-form-item label="职位类型" required>
          <el-input v-model="form.job_type" placeholder="全职 / 兼职 / 实习" />
        </el-form-item>
        <el-form-item label="工作地点" required>
          <el-input v-model="form.base_location" />
        </el-form-item>
        <el-form-item label="薪资范围">
          <el-input v-model="form.base_salary" placeholder="如 20k-30k" />
        </el-form-item>
        <el-form-item label="学历要求">
          <el-input v-model="form.edu_level" placeholder="如 本科" />
        </el-form-item>
        <el-form-item label="经验要求">
          <el-input v-model="form.experience" placeholder="如 3 年" />
        </el-form-item>
        <el-form-item label="投递邮箱" required>
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="岗位描述">
          <el-input v-model="form.describe" type="textarea" :rows="4" />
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

  createRecruitment,
  deleteRecruitment,
  listRecruitments,
  searchRecruitments,
  updateRecruitment,
  type RecruitmentRow,
} from '../api/recruitment'

const { can } = usePermission()

const rows = ref<RecruitmentRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const detailVisible = ref(false)
const detail = ref<RecruitmentRow | null>(null)
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Partial<RecruitmentRow>>({})

function emptyForm(): Partial<RecruitmentRow> {
  return {
    job_name: '',
    job_type: '全职',
    base_location: '',
    // 后端这几个字段是必填的，给可用的默认值，避免只填名称就保存失败
    base_salary: '面议',
    edu_level: '本科',
    experience: '不限',
    describe: '暂无描述',
    email: '',
  }
}

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await searchRecruitments(keyword.value, page.value, limit.value)
      : await listRecruitments(page.value, limit.value)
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

function openDetail(row: RecruitmentRow) {
  detail.value = row
  detailVisible.value = true
}

function openEdit(row: RecruitmentRow) {
  editing.value = true
  Object.assign(form, emptyForm(), row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.job_name || !form.job_type || !form.base_location || !form.email) {
    ElMessage.warning('职位名称、类型、地点、邮箱必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateRecruitment({ ...form })
    } else {
      await createRecruitment({ ...form })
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

async function remove(row: RecruitmentRow) {
  try {
    await ElMessageBox.confirm('确定删除职位「' + row.job_name + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteRecruitment(row.recruitment_id)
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
