<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-input
          v-model="keyword"
          placeholder="按工号搜索"
          clearable
          class="search"
          @keyup.enter="reload"
          @clear="reload"
        />
        <el-button type="primary" @click="reload">查询</el-button>
        <el-button v-if="can('salary', 'create')" @click="openCreate">新增套账</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="staff_id" label="工号" width="110" />
        <el-table-column prop="staff_name" label="姓名" width="110" />
        <el-table-column prop="base" label="基本工资" width="110" />
        <el-table-column prop="subsidy" label="住房补贴" width="110" />
        <el-table-column prop="bonus" label="绩效奖金" width="110" />
        <el-table-column prop="commission" label="提成" width="100" />
        <el-table-column prop="other" label="其他" width="100" />
        <el-table-column label="五险一金" width="110">
          <template #default="{ row }">
            <el-tag :type="row.fund === 1 ? 'success' : 'info'" size="small">
              {{ row.fund === 1 ? '缴纳' : '不缴纳' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="can('salary', 'update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="can('salary', 'delete')" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑套账' : '新增套账'" width="560px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="工号" required>
          <el-input v-model="form.staff_id" :disabled="editing" />
        </el-form-item>
        <el-form-item label="姓名" required>
          <el-input v-model="form.staff_name" />
        </el-form-item>
        <el-form-item label="基本工资" required>
          <el-input-number v-model="form.base" :min="0" :step="1000" />
        </el-form-item>
        <el-form-item label="住房补贴">
          <el-input-number v-model="form.subsidy" :min="0" :step="100" />
        </el-form-item>
        <el-form-item label="绩效奖金">
          <el-input-number v-model="form.bonus" :min="0" :step="100" />
        </el-form-item>
        <el-form-item label="提成">
          <el-input-number v-model="form.commission" :min="0" :step="100" />
        </el-form-item>
        <el-form-item label="其他">
          <el-input-number v-model="form.other" :min="0" :step="100" />
        </el-form-item>
        <el-form-item label="五险一金">
          <el-radio-group v-model="form.fund">
            <el-radio :value="1">缴纳</el-radio>
            <el-radio :value="2">不缴纳</el-radio>
          </el-radio-group>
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

  createSalary,
  deleteSalary,
  listSalaries,
  querySalaryByStaff,
  updateSalary,
  type SalaryRow,
} from '../api/salary'

const { can } = usePermission()

const rows = ref<SalaryRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Partial<SalaryRow>>({})

function emptyForm(): Partial<SalaryRow> {
  return {
    staff_id: '',
    staff_name: '',
    base: 10000,
    subsidy: 0,
    bonus: 0,
    commission: 0,
    other: 0,
    fund: 1,
  }
}

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await querySalaryByStaff(keyword.value, page.value, limit.value)
      : await listSalaries(page.value, limit.value)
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

function openEdit(row: SalaryRow) {
  editing.value = true
  Object.assign(form, emptyForm(), row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.staff_id || !form.staff_name || form.base === undefined) {
    ElMessage.warning('工号、姓名、基本工资必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateSalary({ ...form })
    } else {
      await createSalary({ ...form })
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

async function remove(row: SalaryRow) {
  try {
    await ElMessageBox.confirm('确定删除「' + row.staff_name + '」的薪资套账？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteSalary(row.salary_id)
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
