<template>
  <div class="login-page">
    <el-card class="login-card">
      <h2>HRMS 登录</h2>
      <el-form :model="form" label-position="top" @submit.prevent="onSubmit">
        <el-form-item label="工号">
          <el-input v-model="form.staff_id" placeholder="admin" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input
            v-model="form.user_password"
            type="password"
            show-password
            placeholder="admin1"
            autocomplete="current-password"
          />
        </el-form-item>
        <el-form-item label="分公司">
          <el-input v-model="form.branch_id" placeholder="C001" />
        </el-form-item>
        <el-alert v-if="error" :title="error" type="error" show-icon :closable="false" class="error" />
        <el-button type="primary" native-type="submit" :loading="loading" class="submit">登录</el-button>
      </el-form>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

import { ApiError } from '../api/http'
import { useSession } from '../stores/session'

const session = useSession()
const router = useRouter()
const route = useRoute()

const form = reactive({ staff_id: 'admin', user_password: '', branch_id: 'C001' })
const loading = ref(false)
const error = ref('')

async function onSubmit() {
  if (!form.staff_id || !form.user_password || !form.branch_id) {
    error.value = '请填写工号、密码和分公司'
    return
  }
  loading.value = true
  error.value = ''
  try {
    await session.login({ ...form })
    ElMessage.success('登录成功')
    const redirect = typeof route.query.redirect === 'string' ? route.query.redirect : '/staff'
    router.push(redirect)
  } catch (e) {
    error.value = e instanceof ApiError ? e.message : '登录失败'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #1f2d3d, #3a4a5d);
}
.login-card {
  width: 360px;
}
h2 {
  margin: 0 0 16px;
  text-align: center;
}
.error {
  margin-bottom: 12px;
}
.submit {
  width: 100%;
}
</style>
