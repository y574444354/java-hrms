<template>
  <div class="side">
    <div class="brand">HRMS</div>
    <el-menu :default-active="active" :default-openeds="openeds" router @select="emit('select')">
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
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { Menu } from '@element-plus/icons-vue'

import { menuFor } from '../menu'
import { useSession } from '../stores/session'

/**
 * 侧边栏内容（品牌 + 按角色分组的菜单）。
 * 宽屏放在固定 aside 里，窄屏放进抽屉，两边共用这一份。
 */
const emit = defineEmits<{ select: [] }>()

const session = useSession()
const route = useRoute()

const active = computed(() => route.path)
// 菜单由角色决定，结构与 go 版 init_{role}.json 对齐
const menus = computed(() => menuFor(session.user?.role))
const openeds = computed(() => menus.value.map((m) => m.title))
</script>

<style scoped>
.side {
  height: 100%;
  background: #34495e;
  overflow-y: auto;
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
.side :deep(.el-menu) {
  background: transparent;
  border-right: none;
}
/* ===== 一级：分组标题（常用功能），最深一档做区段头 ===== */
.side :deep(.group-title > .el-sub-menu__title) {
  background-color: #2c3e50;
  color: #ffffff;
  font-weight: 600;
  letter-spacing: 0.5px;
  height: 46px;
  line-height: 46px;
}
/* ===== 二级：模块行，侧栏底色 ===== */
.side :deep(.module-item),
.side :deep(.module-title > .el-sub-menu__title) {
  color: #d6e0ea;
  background-color: transparent;
  height: 46px;
  line-height: 46px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}
.side :deep(.module-item:hover),
.side :deep(.module-title > .el-sub-menu__title:hover) {
  background-color: rgba(255, 255, 255, 0.08);
  color: #ffffff;
}
/* 展开中的模块标题压暗一档，和下面的子项连成一组 */
.side :deep(.module-title.is-opened > .el-sub-menu__title) {
  background-color: #2b3a48;
  color: #ffffff;
}
/* ===== 三级：子页面，明显更深的底 + 缩进 + 小一号字 ===== */
.side :deep(.module-title .el-menu) {
  background-color: #263544;
}
.side :deep(.module-title .el-menu-item) {
  color: #a9bacd;
  background-color: transparent;
  font-size: 13px;
  height: 40px;
  line-height: 40px;
  box-shadow: inset 2px 0 0 rgba(255, 255, 255, 0.06);
}
.side :deep(.module-title .el-menu-item:hover) {
  background-color: rgba(255, 255, 255, 0.06);
  color: #ffffff;
}
/* 选中：蓝底白字 + 左侧亮条，父级子级都适用 */
.side :deep(.el-menu-item.is-active) {
  color: #ffffff;
  background-color: #409eff;
  font-weight: 600;
  box-shadow: inset 3px 0 0 #a9d3ff;
}
</style>
