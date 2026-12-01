<template>
  <el-container class="layout">
    <!-- 宽屏：固定侧栏；窄屏：收进抽屉，顶栏出 ☰ 按钮 -->
    <el-aside v-if="!narrow" width="220px" class="aside">
      <SideMenu />
    </el-aside>
    <el-drawer
      v-else
      v-model="drawer"
      direction="ltr"
      size="220px"
      :with-header="false"
      class="aside-drawer"
    >
      <SideMenu @select="drawer = false" />
    </el-drawer>

    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-button v-if="narrow" link class="menu-toggle" aria-label="打开菜单" @click="drawer = true">
            <el-icon><Menu /></el-icon>
          </el-button>
        </div>
        <div class="user">
          <el-badge :value="unread" :hidden="unread === 0" class="bell">
            <el-button link @click="router.push('/messages')">
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
          <el-tag v-if="session.roleLabel !== session.user?.name" size="small" type="info" class="role">
            {{ session.roleLabel }}
          </el-tag>
          <span class="branch">{{ session.user?.branchId }}</span>
          <el-dropdown @command="onUserCommand">
            <span class="user-name">
              {{ session.user?.name }}
              <el-icon><CaretBottom /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="password">修改密码</el-dropdown-item>
                <el-dropdown-item command="logout" divided>退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>

    <el-dialog v-model="pwdVisible" title="修改密码" width="420px">
      <el-form label-width="90px">
        <el-form-item label="工号">
          <el-input :model-value="session.user?.staffId" disabled />
        </el-form-item>
        <el-form-item label="新密码" required>
          <el-input v-model="newPassword" type="password" show-password placeholder="至少 6 位" />
        </el-form-item>
        <el-form-item label="确认密码" required>
          <el-input v-model="confirmPassword" type="password" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="pwdVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingPwd" @click="submitPassword">保存</el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup lang="ts">
import { onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import { Bell, CaretBottom, Menu } from '@element-plus/icons-vue'

import { unreadCount } from '../api/message'
import { resetPassword } from '../api/password'
import { useSession } from '../stores/session'
import SideMenu from './SideMenu.vue'

const session = useSession()
const router = useRouter()

// 992px 以下侧栏收进抽屉，表格不再被挤成一条
const NARROW = 992
const narrow = ref(typeof window !== 'undefined' ? window.innerWidth < NARROW : false)
const drawer = ref(false)
function onResize() {
  narrow.value = window.innerWidth < NARROW
  if (!narrow.value) drawer.value = false
}

const unread = ref(0)
let pollTimer: number | undefined

async function refreshUnread(notify: boolean) {
  const staffId = session.user?.staffId
  if (!staffId) {
    return
  }
  try {
    const next = Number((await unreadCount(staffId)).msg ?? 0)
    if (notify && next > unread.value) {
      ElNotification({ title: '新消息', message: '你有 ' + next + ' 条未读站内消息' })
    }
    unread.value = next
  } catch {
    // 角标失败不影响页面
  }
}

onMounted(() => {
  window.addEventListener('resize', onResize)
  refreshUnread(false)
  pollTimer = window.setInterval(() => refreshUnread(true), 60_000)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
  if (pollTimer) {
    window.clearInterval(pollTimer)
  }
})

const pwdVisible = ref(false)
const newPassword = ref('')
const confirmPassword = ref('')
const savingPwd = ref(false)

function onUserCommand(command: string) {
  if (command === 'password') {
    newPassword.value = ''
    confirmPassword.value = ''
    pwdVisible.value = true
    return
  }
  onLogout()
}

async function submitPassword() {
  const staffId = session.user?.staffId
  if (!staffId) {
    return
  }
  if (newPassword.value.length < 6) {
    ElMessage.warning('新密码至少 6 位')
    return
  }
  if (newPassword.value !== confirmPassword.value) {
    ElMessage.warning('两次输入不一致')
    return
  }
  savingPwd.value = true
  try {
    await resetPassword(staffId, newPassword.value)
    ElMessage.success('密码已修改')
    pwdVisible.value = false
  } catch (e) {
    ElMessage.error('修改失败')
  } finally {
    savingPwd.value = false
  }
}

async function onLogout() {
  await session.logout()
  router.push({ name: 'login' })
}
</script>

<style scoped>
.layout {
  height: 100%;
}
.aside {
  background: #34495e;
  border-right: 1px solid #2c3e50;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}
.header-left {
  display: flex;
  align-items: center;
}
.menu-toggle {
  font-size: 20px;
}
.user {
  display: flex;
  align-items: center;
  gap: 10px;
  white-space: nowrap;
}
.bell {
  margin-right: 4px;
}
.user-name {
  cursor: pointer;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  white-space: nowrap;
}
.branch {
  color: #909399;
  font-size: 12px;
}
/* 手机宽度：只留姓名，分公司和角色标签收起来 */
@media (max-width: 600px) {
  .branch,
  .role {
    display: none;
  }
}
</style>

<style>
/* 抽屉本体不带内边距，和侧栏一个底色 */
.aside-drawer .el-drawer__body {
  padding: 0;
  background: #34495e;
}
</style>
