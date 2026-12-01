<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">HRMS</div>
      <el-menu :default-active="active" router>
        <el-menu-item index="/staff">
          <el-icon><User /></el-icon>
          <span>员工管理</span>
        </el-menu-item>
        <el-menu-item index="/departments">
          <el-icon><OfficeBuilding /></el-icon>
          <span>部门管理</span>
        </el-menu-item>
        <el-menu-item index="/ranks">
          <el-icon><Medal /></el-icon>
          <span>职级管理</span>
        </el-menu-item>
        <el-menu-item index="/notifications">
          <el-icon><Bell /></el-icon>
          <span>通知管理</span>
        </el-menu-item>
        <el-menu-item index="/recruitments">
          <el-icon><Briefcase /></el-icon>
          <span>招聘管理</span>
        </el-menu-item>
        <el-menu-item index="/candidates">
          <el-icon><UserFilled /></el-icon>
          <span>候选人管理</span>
        </el-menu-item>
        <el-menu-item index="/salaries">
          <el-icon><Money /></el-icon>
          <span>薪资管理</span>
        </el-menu-item>
        <el-menu-item index="/salary-records">
          <el-icon><Wallet /></el-icon>
          <span>薪资发放</span>
        </el-menu-item>
        <el-menu-item index="/attendance-records">
          <el-icon><Timer /></el-icon>
          <span>考勤记录</span>
        </el-menu-item>
        <el-menu-item index="/examples">
          <el-icon><Document /></el-icon>
          <span>考试管理</span>
        </el-menu-item>
        <el-menu-item index="/authorities">
          <el-icon><Lock /></el-icon>
          <span>权限管理</span>
        </el-menu-item>
        <!-- scaffold:menus -->
        <el-menu-item index="/messages">
          <el-icon><Message /></el-icon>
          <span>消息中心</span>
        </el-menu-item>
        <el-menu-item index="/exam-history">
          <el-icon><Tickets /></el-icon>
          <span>考试成绩</span>
        </el-menu-item>
        <el-menu-item index="/passwords">
          <el-icon><Key /></el-icon>
          <span>密码管理</span>
        </el-menu-item>
        <el-menu-item index="/attendance">
          <el-icon><Calendar /></el-icon>
          <span>考勤审批</span>
        </el-menu-item>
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
          <span class="name">{{ session.user?.name }}</span>
          <el-tag size="small" type="info">{{ session.roleLabel }}</el-tag>
          <span class="branch">{{ session.user?.branchId }}</span>
          <el-button link type="danger" @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElNotification } from 'element-plus'
import { Bell, Briefcase, Calendar, Document, Key, Lock, Medal, Message, Money, OfficeBuilding, Tickets, Timer, User, UserFilled, Wallet } from '@element-plus/icons-vue'

import { unreadCount } from '../api/message'
import { useSession } from '../stores/session'

const session = useSession()
const route = useRoute()
const router = useRouter()

const active = computed(() => route.path)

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
  background: #1f2d3d;
}
.brand {
  height: 56px;
  line-height: 56px;
  text-align: center;
  color: #fff;
  font-weight: 600;
  letter-spacing: 2px;
}
.aside :deep(.el-menu) {
  background: transparent;
  border-right: none;
}
.aside :deep(.el-menu-item) {
  color: #c0c4cc;
}
.aside :deep(.el-menu-item.is-active) {
  color: #fff;
  background: #2b3a4a;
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
.name {
  font-weight: 600;
}
.branch {
  color: #909399;
  font-size: 12px;
}
</style>
