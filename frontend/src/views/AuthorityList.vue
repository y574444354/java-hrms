<template>
  <div>
    <el-card shadow="never">
      <el-empty v-if="forbidden" description="没有权限：此页面仅超级管理员可用" />
      <div v-if="!forbidden" class="toolbar">
        <span class="title">权限管理</span>
        <el-select v-model="role" class="role" @change="load">
          <el-option v-for="r in ROLES" :key="r.value" :label="r.label" :value="r.value" />
        </el-select>
        <el-button v-if="can('authority', 'update')" type="primary" @click="openCreate">新增权限</el-button>
        <span class="total">共 {{ rows.length }} 条</span>
      </div>

      <el-table v-if="!forbidden" v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="model" label="页面标识" width="220" />
        <el-table-column prop="name" label="页面名称" width="160" />
        <el-table-column label="动作" min-width="260">
          <template #default="{ row }">
            <el-tag v-for="a in actionsOf(row.authority_content)" :key="a" size="small" class="tag">{{ a }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="can('authority', 'update')" link type="primary" @click="openEdit(row)">编辑</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑权限' : '新增权限'" width="560px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="角色" required>
          <el-select v-model="form.user_type" :disabled="editing">
            <el-option v-for="r in ROLES" :key="r.value" :label="r.label" :value="r.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="页面标识" required>
          <el-input v-model="form.model" :disabled="editing" placeholder="如 staff_manage" />
        </el-form-item>
        <el-form-item label="页面名称" required>
          <el-input v-model="form.name" :disabled="editing" placeholder="如 员工管理" />
        </el-form-item>
        <el-form-item label="动作">
          <el-checkbox-group v-model="checked">
            <el-checkbox v-for="a in ACTIONS" :key="a.value" :value="a.value">{{ a.label }}</el-checkbox>
          </el-checkbox-group>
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
import { ElMessage } from 'element-plus'

import { ACTIONS, createAuthority, listByUserType, ROLES, updateAuthority, type AuthorityRow } from '../api/authority'
import { ApiError } from '../api/http'

const { can } = usePermission()


const role = ref('sys')
const forbidden = ref(false)
const rows = ref<AuthorityRow[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const checked = ref<string[]>([])
const form = reactive<Partial<AuthorityRow>>({})

function actionsOf(content: string) {
  return (content ?? '').split('|').filter(Boolean)
}

async function load() {
  loading.value = true
  try {
    const result = await listByUserType(role.value)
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
  Object.assign(form, { user_type: role.value, model: '', name: '' })
  checked.value = ['query']
  dialogVisible.value = true
}

function openEdit(row: AuthorityRow) {
  editing.value = true
  Object.assign(form, row)
  checked.value = actionsOf(row.authority_content)
  dialogVisible.value = true
}

async function submit() {
  if (!form.user_type || !form.model || !form.name) {
    ElMessage.warning('角色、页面标识、页面名称必填')
    return
  }
  if (checked.value.length === 0) {
    ElMessage.warning('至少选择一个动作')
    return
  }
  saving.value = true
  try {
    const content = checked.value.join('|')
    if (editing.value && form.id) {
      await updateAuthority({ id: form.id, authority_content: content })
    } else {
      await createAuthority({ ...form, authority_content: content })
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
.role {
  width: 160px;
}
.tag {
  margin-right: 6px;
}
</style>
