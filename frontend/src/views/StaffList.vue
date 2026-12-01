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
        <el-button v-if="can('staff', 'create')" @click="openCreate">新增员工</el-button>
        <el-upload v-if="can('staff', 'import')" :auto-upload="false" :show-file-list="false" accept=".xlsx" :on-change="onImport">
          <el-button>导入 Excel</el-button>
        </el-upload>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="staff_id" label="工号" width="110" />
        <el-table-column prop="staff_name" label="姓名" width="110" />
        <el-table-column prop="dep_name" label="部门" width="120" />
        <el-table-column prop="rank_name" label="职级" width="90" />
        <el-table-column prop="base_salary" label="基本工资" width="110" />
        <el-table-column prop="phone" label="手机" width="130" />
        <el-table-column prop="email" label="邮箱" min-width="180" />
        <el-table-column prop="user_type_name" label="角色" width="110" />
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button v-if="canOnRow('staff', 'update', row.staff_id)" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="can('authority', 'update')" link type="warning" @click="switchRole(row, true)">设为管理员</el-button>
            <el-button v-if="can('authority', 'update')" link type="info" @click="switchRole(row, false)">设为员工</el-button>
            <el-button v-if="can('staff', 'delete')" link type="danger" @click="remove(row)">删除</el-button>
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

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑员工' : '新增员工'" width="620px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="姓名" required>
          <el-input v-model="form.staff_name" />
        </el-form-item>
        <el-form-item label="身份证" required>
          <el-input v-model="form.identity_num" :disabled="editing" />
        </el-form-item>
        <el-form-item label="部门" required>
          <el-select v-model="form.dep_id" placeholder="选择部门">
            <el-option v-for="d in departments" :key="d.dep_id" :label="d.dep_name" :value="d.dep_id" />
          </el-select>
        </el-form-item>
        <el-form-item label="职级" required>
          <el-select v-model="form.rank_id" placeholder="选择职级">
            <el-option v-for="r in ranks" :key="r.rank_id" :label="r.rank_name" :value="r.rank_id" />
          </el-select>
        </el-form-item>
        <el-form-item label="上级工号">
          <el-input v-model="form.leader_staff_id" placeholder="可留空" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex_str">
            <el-radio value="男">男</el-radio>
            <el-radio value="女">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="民族" required>
          <el-input v-model="form.nation" />
        </el-form-item>
        <el-form-item label="毕业院校" required>
          <el-input v-model="form.school" />
        </el-form-item>
        <el-form-item label="专业" required>
          <el-input v-model="form.major" />
        </el-form-item>
        <el-form-item label="学历" required>
          <el-input v-model="form.edu_level" />
        </el-form-item>
        <el-form-item label="银行卡号" required>
          <el-input v-model="form.card_num" />
        </el-form-item>
        <el-form-item label="基本工资">
          <el-input-number v-model="form.base_salary" :min="0" :step="1000" />
        </el-form-item>
        <el-form-item label="手机">
          <el-input v-model.number="form.phone" />
        </el-form-item>
        <el-form-item label="邮箱" required>
          <el-input v-model="form.email" />
        </el-form-item>
        <el-form-item label="生日">
          <el-date-picker v-model="form.birthday_str" type="date" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="入职日期">
          <el-date-picker v-model="form.entry_date_str" type="date" value-format="YYYY-MM-DD" />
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

import { setAdmin, setNormal } from '../api/authority'
import { ApiError } from '../api/http'
import { listDepartments, listRanks } from '../api/org'
import {

  createStaff,
  deleteStaff,
  importStaffExcel,
  queryStaff,
  queryStaffByName,
  updateStaff,
  type StaffRow,
} from '../api/staff'

const { can, canOnRow } = usePermission()

interface DeptRow {
  dep_id: string
  dep_name: string
}

interface RankRow {
  rank_id: string
  rank_name: string
}

const rows = ref<StaffRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const keyword = ref('')
const loading = ref(false)

const departments = ref<DeptRow[]>([])
const ranks = ref<RankRow[]>([])

const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
interface StaffForm extends Partial<StaffRow> {
  birthday_str?: string
  entry_date_str?: string
  sex_str?: string
}

const form = reactive<StaffForm>({})

function emptyForm() {
  return {
    id: undefined,
    staff_id: '',
    staff_name: '',
    identity_num: '',
    dep_id: '',
    rank_id: '',
    base_salary: 10000,
    phone: undefined,
    email: '',
    birthday_str: '1995-01-01',
    entry_date_str: new Date().toISOString().slice(0, 10),
    sex_str: '男',
    nation: '汉',
    school: '',
    major: '',
    edu_level: '本科',
    card_num: '',
    leader_staff_id: '',
  }
}

async function load() {
  loading.value = true
  try {
    const result = keyword.value
      ? await queryStaffByName(keyword.value, page.value, limit.value)
      : await queryStaff(page.value, limit.value)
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

async function onImport(file: { raw?: File }) {
  if (!file.raw) {
    return
  }
  try {
    const result = await importStaffExcel(file.raw)
    ElMessage.success(result.msg ?? '导入完成')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '导入失败')
  }
}

function openCreate() {
  editing.value = false
  Object.assign(form, emptyForm())
  dialogVisible.value = true
}

function openEdit(row: StaffRow) {
  editing.value = true
  Object.assign(form, emptyForm(), {
    ...row,
    birthday_str: row.birthday ?? '1995-01-01',
    entry_date_str: row.entry_date ?? new Date().toISOString().slice(0, 10),
    sex_str: row.sex === 2 ? '女' : '男',
  })
  dialogVisible.value = true
}

async function submit() {
  if (!form.staff_name || !form.identity_num || !form.dep_id || !form.rank_id || !form.email) {
    ElMessage.warning('姓名、身份证、部门、职级、邮箱为必填')
    return
  }
  if (!form.nation || !form.school || !form.major || !form.edu_level || !form.card_num) {
    ElMessage.warning('民族、院校、专业、学历、银行卡号为必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateStaff({ ...form })
    } else {
      await createStaff({ ...form })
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

async function switchRole(row: StaffRow, toAdmin: boolean) {
  try {
    if (toAdmin) {
      await setAdmin(row.staff_id)
    } else {
      await setNormal(row.staff_id)
    }
    ElMessage.success('角色已更新')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '角色更新失败')
  }
}

async function remove(row: StaffRow) {
  try {
    await ElMessageBox.confirm('确定删除员工「' + row.staff_name + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteStaff(row.staff_id)
    ElMessage.success('已删除')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '删除失败')
  }
}

onMounted(async () => {
  try {
    const [dep, rank] = await Promise.all([listDepartments(), listRanks()])
    departments.value = (dep.msg ?? []) as DeptRow[]
    ranks.value = (rank.msg ?? []) as RankRow[]
  } catch {
    // 下拉数据失败不阻塞列表
  }
  load()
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
