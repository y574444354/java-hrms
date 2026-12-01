<template>
  <div>
    <el-card shadow="never">
      <el-empty v-if="forbidden" description="没有权限：此页面仅超级管理员可用" />
      <div v-if="!forbidden" class="toolbar">
        <span class="title">部门管理</span>
        <el-button v-if="can('department', 'create')" type="primary" @click="openCreate">新增部门</el-button>
      </div>

      <el-table v-if="!forbidden" v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="dep_name" label="部门名称" width="220" />
        <el-table-column prop="dep_describe" label="部门描述" min-width="280" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-if="can('department', 'update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="can('department', 'delete')" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑部门' : '新增部门'" width="480px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="部门名称" required>
          <el-input v-model="form.dep_name" placeholder="请输入部门名称" />
        </el-form-item>
        <el-form-item label="部门描述" required>
          <el-input v-model="form.dep_describe" type="textarea" :rows="3" placeholder="请输入部门描述" />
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

  createDepartment,
  deleteDepartment,
  listDepartments,
  updateDepartment,
  type DepartmentRow,
} from '../api/org'

const { can } = usePermission()

const forbidden = ref(false)
const rows = ref<DepartmentRow[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Partial<DepartmentRow>>({ dep_name: '', dep_describe: '' })

async function load() {
  loading.value = true
  try {
    const result = await listDepartments()
    rows.value = result.msg ?? []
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

function openCreate() {
  editing.value = false
  form.dep_id = undefined
  form.dep_name = ''
  form.dep_describe = ''
  dialogVisible.value = true
}

function openEdit(row: DepartmentRow) {
  editing.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.dep_name || !form.dep_describe) {
    ElMessage.warning('部门名称和描述都必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateDepartment({ dep_id: form.dep_id, dep_name: form.dep_name, dep_describe: form.dep_describe })
    } else {
      await createDepartment({ dep_name: form.dep_name, dep_describe: form.dep_describe })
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

async function remove(row: DepartmentRow) {
  try {
    await ElMessageBox.confirm('确定删除部门「' + row.dep_name + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteDepartment(row.dep_id)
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
  justify-content: space-between;
  margin-bottom: 16px;
}
.title {
  font-weight: 600;
}
</style>
