<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterView, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { ADMIN_MENUS, filterMenus } from '@/router/permission'
import { enumLabel, USER_STATUS_MAP } from '@/utils/format'

defineOptions({ name: 'AppLayout' })

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

// 菜单按已注册权限码过滤（单一来源 router/permission.ts，不发明码）
const menus = computed(() =>
  filterMenus(ADMIN_MENUS, (code) => authStore.hasPermission(code)),
)

const profile = computed(() => authStore.profile)

function toggleCollapse() {
  isCollapse.value = !isCollapse.value
}

async function handleLogout() {
  authStore.logout()
  router.replace('/login')
}

onMounted(() => {
if (!authStore.loaded)
// 初始化失败要留痕，便于排障（原来是空 catch 静默吞错）
authStore.init().catch((e) => console.error('运营后台初始化失败:', e))
})
</script>

<template>
  <el-container class="layout">
    <el-aside :width="isCollapse ? '64px' : '220px'" class="layout__aside">
      <div class="layout__logo">
        <span v-if="!isCollapse">心飞到家 · 运营后台</span>
        <span v-else>心飞</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        class="layout__menu"
      >
        <template v-for="node in menus" :key="node.key">
          <el-menu-item v-if="!node.children" :index="node.path">
            <span>{{ node.title }}</span>
          </el-menu-item>
          <el-sub-menu v-else :index="node.key">
            <template #title>
              <span>{{ node.title }}</span>
            </template>
            <el-menu-item
              v-for="child in node.children"
              :key="child.key"
              :index="child.path"
            >
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout__header">
        <div class="layout__header-left">
          <el-button class="layout__collapse" text :aria-label="isCollapse ? '展开侧栏' : '折叠侧栏'" @click="toggleCollapse">
            <svg
              class="layout__collapse-icon"
              xmlns="http://www.w3.org/2000/svg"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
              aria-hidden="true"
            >
              <line x1="4" x2="20" y1="6" y2="6" />
              <line x1="4" x2="20" y1="12" y2="12" />
              <line x1="4" x2="20" y1="18" y2="18" />
            </svg>
          </el-button>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">
              首页
            </el-breadcrumb-item>
            <el-breadcrumb-item v-if="route.meta.title">
              {{ route.meta.title }}
            </el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="layout__header-right">
          <el-dropdown popper-class="layout__user-menu">
            <span class="layout__user">
              {{ profile?.realName || profile?.username || '运营' }}
              <el-tag v-if="profile" size="small" :type="profile.status === 1 ? 'success' : 'danger'">
                {{ enumLabel(USER_STATUS_MAP, profile.status) }}
              </el-tag>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item disabled>
                  {{ profile?.username }}
                </el-dropdown-item>
                <el-dropdown-item divided @click="handleLogout">
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="layout__main">
        <RouterView />
      </el-main>
    </el-container>
  </el-container>
</template>

<style scoped>
.layout {
  min-height: 100vh;
}

.layout__aside {
  background: var(--color-sider-bg);
  transition: width 0.2s;
  overflow-x: hidden;
}

.layout__logo {
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-ink-inverse);
  font-size: var(--text-control);
  font-weight: 600;
  white-space: nowrap;
}

.layout__menu {
  border-right: none;
  background: var(--color-sider-bg);
}

.layout__menu :deep(.el-menu-item),
.layout__menu :deep(.el-sub-menu__title) {
  color: color-mix(in oklab, var(--color-ink-inverse) 75%, transparent);
}

.layout__menu :deep(.el-menu-item:hover),
.layout__menu :deep(.el-sub-menu__title:hover) {
  background: color-mix(in oklab, var(--color-ink-inverse) 8%, transparent);
  color: var(--color-ink-inverse);
}

.layout__menu :deep(.el-menu-item.is-active) {
  background: var(--color-accent);
  color: var(--color-ink-inverse);
}

.layout__menu :deep(.el-sub-menu .el-menu) {
  background: var(--color-sider-bg-dark);
}

.layout__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: var(--color-paper);
  border-bottom: 1px solid var(--el-border-color-light);
  height: 48px;
  padding: 0 var(--space-md);
}

.layout__header-left {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

/* 折叠按钮图标：内联 Lucide menu（无 emoji；图标包未引入，见 13 §15.2 依赖清单） */
.layout__collapse {
  min-width: var(--control-h-touch);
  min-height: var(--control-h-touch);
}

.layout__collapse-icon {
  width: var(--icon-md);
  height: var(--icon-md);
  display: block;
}

.layout__header-right {
  display: flex;
  align-items: center;
}

.layout__user {
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  min-width: var(--control-h-touch);
  min-height: var(--control-h-touch);
  cursor: pointer;
  font-size: var(--text-md);
}

.layout__main {
  background: var(--el-bg-color-page);
  padding: var(--space-md);
}
</style>