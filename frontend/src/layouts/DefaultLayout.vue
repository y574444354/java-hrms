<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">HRMS</div>
      <el-menu :default-active="active" :default-openeds="openeds" router>
        <template v-for="group in menus" :key="group.title">
          <el-sub-menu v-if="group.children" :index="group.title">
            <template #title>
              <el-icon><Menu /></el-icon>
              <span>{{ group.title }}</span>
            </template>
            <template v-for="item in group.children" :key="item.title">
              <el-sub-menu v-if="item.children" :index="group.title + '-' + item.title">
                <template #title><span>{{ item.title }}</span></template>
                <el-menu-item v-for="leaf in item.children" :key="leaf.title" :index="leaf.path">
                  <span>{{ leaf.title }}</span>
                </el-menu-item>
              </el-sub-menu>
              <el-menu-item v-else :index="item.path">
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
import { Bell, Menu } from '@element-plus/icons-vue'

import { unreadCount } from '../api/message'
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
