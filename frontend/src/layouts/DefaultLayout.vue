<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">HRMS</div>
      <el-menu :default-active="active" :default-openeds="openeds" router>
        <template v-for="group in menus" :key="group.title">
          <el-sub-menu v-if="group.children" :index="group.title" class="group-title">
            <template #title>
              <el-icon><Menu /></el-icon>
              <span>{{ group.title }}</span>
            </template>
            <template v-for="item in group.children" :key="item.title">
              <el-sub-menu v-if="item.children" :index="group.title + '-' + item.title" class="module-title">
                <template #title><span>{{ item.title }}</span></template>
                <el-menu-item v-for="leaf in item.children" :key="leaf.title" :index="leaf.path">
                  <span>{{ leaf.title }}</span>
                </el-menu-item>
              </el-sub-menu>
              <el-menu-item v-else :index="item.path" class="module-item">
                <span>{{ item.title }}</span>
              </el-menu-item>
            </template>
          </el-sub-menu>
          <el-menu-item v-else :index="group.path">
            <span>{{ group.title }}</span>
          </el-menu-item>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="header">
        <div />
        <div class="user">
          <el-badge :value="unread" :hidden="unread === 0" class="bell">
            <el-button link @click="router.push('/messages')">
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
          <el-tag v-if="session.roleLabel !== session.user?.name" size="small" type="info">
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
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElNotification } from 'element-plus'
import { Bell, CaretBottom, Menu } from '@element-plus/icons-vue'

import { unreadCount } from '../api/message'
import { resetPassword } from '../api/password'
import { menuFor } from '../menu'
import { useSession } from '../stores/session'

const session = useSession()
const route = useRoute()
const router = useRouter()

const active = computed(() => route.path)
// 菜单由角色决定，结构与 go 版 init_{role}.json 对齐
const menus = computed(() => menuFor(session.user?.role))
const openeds = computed(() => menus.value.map((m) => m.title))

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
  refreshUnread(false)
  pollTimer = window.setInterval(() => refreshUnread(true), 60_000)
})

onUnmounted(() => {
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
.brand {
  height: 56px;
  line-height: 56px;
  text-align: center;
  color: #ffffff;
  font-weight: 700;
  letter-spacing: 2px;
  background: #2c3e50;
}
.aside :deep(.el-menu) {
  background: transparent;
  border-right: none;
}
/* ===== 一级：分组标题（常用功能），最深一档做区段头 ===== */
.aside :deep(.group-title > .el-sub-menu__title) {
  background-color: #2c3e50;
  color: #ffffff;
  font-weight: 600;
  letter-spacing: 0.5px;
  height: 46px;
  line-height: 46px;
}
/* ===== 二级：模块行，侧栏底色 ===== */
.aside :deep(.module-item),
.aside :deep(.module-title > .el-sub-menu__title) {
  color: #d6e0ea;
  background-color: transparent;
  height: 46px;
  line-height: 46px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}
.aside :deep(.module-item:hover),
.aside :deep(.module-title > .el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.08);
  color: #ffffff;
}
/* 展开中的模块标题压暗一档，和下面的子项连成一组 */
.aside :deep(.module-title.is-opened > .el-sub-menu__title) {
  background-color: #2b3a48;
  color: #ffffff;
}
/* ===== 三级：子页面，明显更深的底 + 缩进 + 小一号字 ===== */
.aside :deep(.module-title .el-menu) {
  background-color: #263544;
}
.aside :deep(.module-title .el-menu-item) {
  color: #a9bacd;
  background-color: transparent;
  font-size: 13px;
  height: 40px;
  line-height: 40px;
  box-shadow: inset 2px 0 0 rgba(255, 255, 255, 0.06);
}
.aside :deep(.module-title .el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.06);
  color: #ffffff;
}
/* 选中：蓝底白字 + 左侧亮条，父级子级都适用 */
.aside :deep(.el-menu-item.is-active) {
  color: #ffffff;
  background-color: #409eff;
  font-weight: 600;
  box-shadow: inset 3px 0 0 #a9d3ff;
}
.header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
}
.user {
  display: flex;
  align-items: center;
  gap: 10px;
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
}
.branch {
  color: #909399;
  font-size: 12px;
}
</style>
