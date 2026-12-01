<template>
  <div>
    <el-card shadow="never">
      <div class="toolbar">
        <el-radio-group v-model="scope" @change="reload">
          <el-radio-button :value="'all'">全部记录</el-radio-button>
          <el-radio-button :value="'paid'">已发放</el-radio-button>
        </el-radio-group>
        <el-button @click="load">刷新</el-button>
        <span class="total">共 {{ total }} 条</span>
      </div>

      <el-table v-loading="loading" :data="rows" border stripe>
        <el-table-column prop="staff_name" label="姓名" width="100" />
        <el-table-column prop="staff_id" label="工号" width="100" />
        <el-table-column prop="salary_date" label="月份" width="100" />
        <el-table-column prop="base" label="基本工资" width="100" />
        <el-table-column prop="subsidy" label="住房补贴" width="100" />
        <el-table-column prop="bonus" label="绩效" width="90" />
        <el-table-column prop="commission" label="提成" width="90" />
        <el-table-column prop="other" label="其他" width="90" />
        <el-table-column prop="overtime" label="加班" width="90" />
        <el-table-column label="养老保险" width="100">
          <template #default="{ row }">{{ money(row.pension_insurance) }}</template>
        </el-table-column>
        <el-table-column label="失业保险" width="100">
          <template #default="{ row }">{{ money(row.unemployment_insurance) }}</template>
        </el-table-column>
        <el-table-column label="医疗保险" width="100">
          <template #default="{ row }">{{ money(row.medical_insurance) }}</template>
        </el-table-column>
        <el-table-column label="公积金" width="100">
          <template #default="{ row }">{{ money(row.housing_fund) }}</template>
        </el-table-column>
        <el-table-column label="个税" width="100">
          <template #default="{ row }">{{ money(row.tax) }}</template>
        </el-table-column>
        <el-table-column label="税后实发" width="110">
          <template #default="{ row }">{{ money(row.total) }}</template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.is_pay === 2 ? 'success' : 'warning'" size="small">
              {{ row.is_pay === 2 ? '已发放' : '未发放' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" fixed="right">
          <template #default="{ row }">
            <el-button v-if="can('salary_record', 'pay')" link type="primary" :disabled="row.is_pay === 2" @click="pay(row)">发放</el-button>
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
  </div>
</template>

<script setup lang="ts">
import { usePermission } from '../composables/usePermission'
import { onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'

import { ApiError } from '../api/http'
import { listSalaryRecords, paySalaryRecord, type SalaryRecordRow } from '../api/salary'

const { can } = usePermission()


const rows = ref<SalaryRecordRow[]>([])
const total = ref(0)
const page = ref(1)
const limit = ref(10)
const route = useRoute()
const scope = ref<'all' | 'paid'>(route.query.scope === 'paid' ? 'paid' : 'all')
const loading = ref(false)

/** 金额统一保留两位，避免 862.0000000001 这种尾巴 */
function money(value: number | undefined) {
  return Number(value ?? 0).toFixed(2)
}

async function load() {
  loading.value = true
  try {
    const result = await listSalaryRecords(scope.value === 'paid', page.value, limit.value)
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

async function pay(row: SalaryRecordRow) {
  try {
    await ElMessageBox.confirm(
      '确认发放「' + row.staff_name + '」' + row.salary_date + ' 的薪资，实发 ' + row.total + ' 元？',
      '提示',
      { type: 'warning' },
    )
  } catch {
    return
  }
  try {
    await paySalaryRecord(row.id)
    ElMessage.success('已发放')
    load()
  } catch (e) {
    ElMessage.error(e instanceof ApiError ? e.message : '发放失败')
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
