<template>
  <div>
    <el-card shadow="never">
      <el-empty v-if="forbidden" description="没有权限：此页面仅超级管理员可用" />
      <div v-if="!forbidden" class="toolbar">
        <span class="title">职级管理</span>
        <el-button v-if="can('rank', 'create')" type="primary" @click="openCreate">新增职级</el-button>
      </div>

      <el-table v-if="!forbidden" v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="rank_name" label="职级名称" width="260" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button v-if="can('rank', 'update')" link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button v-if="can('rank', 'delete')" link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>

    <el-dialog v-model="dialogVisible" :title="editing ? '编辑职级' : '新增职级'" width="420px">
      <el-form :model="form" label-width="90px">
        <el-form-item label="职级名称" required>
          <el-input v-model="form.rank_name" placeholder="请输入职级名称" />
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
import { createRank, deleteRank, listRanks, updateRank, type RankRow } from '../api/org'

const { can } = usePermission()


const forbidden = ref(false)
const rows = ref<RankRow[]>([])
const loading = ref(false)
const dialogVisible = ref(false)
const editing = ref(false)
const saving = ref(false)
const form = reactive<Partial<RankRow>>({ rank_name: '' })

async function load() {
  loading.value = true
  try {
    const result = await listRanks()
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
  form.rank_id = undefined
  form.rank_name = ''
  dialogVisible.value = true
}

function openEdit(row: RankRow) {
  editing.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

async function submit() {
  if (!form.rank_name) {
    ElMessage.warning('职级名称必填')
    return
  }
  saving.value = true
  try {
    if (editing.value) {
      await updateRank({ rank_id: form.rank_id, rank_name: form.rank_name })
    } else {
      await createRank({ rank_name: form.rank_name })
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

async function remove(row: RankRow) {
  try {
    await ElMessageBox.confirm('确定删除职级「' + row.rank_name + '」？', '提示', { type: 'warning' })
  } catch {
    return
  }
  try {
    await deleteRank(row.rank_id)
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
