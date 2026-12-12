<script setup lang="ts">
import { computed, onBeforeUnmount, onMounted, ref, watch } from 'vue'
import { RouterView, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { ADMIN_MENUS, filterMenus } from '@/router/permission'
import { enumLabel, USER_STATUS_MAP } from '@/utils/format'

defineOptions({ name: 'AppLayout' })

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const isNarrow = ref(false)
const desktopCollapsed = ref(false)
const mobileExpanded = ref(false)
const isCollapse = computed(() => isNarrow.value ? !mobileExpanded.value : desktopCollapsed.value)
let viewportQuery: MediaQueryList | undefined

const activeMenu = computed(() => route.path)

// 菜单按已注册权限码过滤（单一来源 router/permission.ts，不发明码）
const menus = computed(() =>
  filterMenus(ADMIN_MENUS, (code) => authStore.hasPermission(code)),
)

const profile = computed(() => authStore.profile)

function toggleCollapse() {
  if (isNarrow.value)
    mobileExpanded.value = !mobileExpanded.value
  else
    desktopCollapsed.value = !desktopCollapsed.value
}

function closeMobileSidebar() {
  mobileExpanded.value = false
}

function handleKeydown(event: KeyboardEvent) {
  if (event.key === 'Escape' && isNarrow.value)
    closeMobileSidebar()
}

function syncViewport() {
  isNarrow.value = viewportQuery?.matches ?? window.innerWidth < 1280
  if (!isNarrow.value)
    closeMobileSidebar()
}

watch(() => route.path, closeMobileSidebar)

async function handleLogout() {
  authStore.logout()
  router.replace('/login')
}

onMounted(() => {
  viewportQuery = window.matchMedia('(max-width: 1279px)')
  syncViewport()
  viewportQuery.addEventListener('change', syncViewport)
  window.addEventListener('keydown', handleKeydown)

  if (!authStore.loaded)
    // 初始化失败要留痕，便于排障（原来是空 catch 静默吞错）
    authStore.init().catch((e) => console.error('运营后台初始化失败:', e))
})

onBeforeUnmount(() => {
  viewportQuery?.removeEventListener('change', syncViewport)
  window.removeEventListener('keydown', handleKeydown)
})
</script>

<template>
  <el-container class="layout">
    <el-aside id="admin-sidebar" class="layout__aside" :class="{ 'layout__aside--collapsed': isCollapse }">
      <div class="layout__logo">
        <span v-if="!isCollapse">心飞到家 · 运营后台</span>
        <span v-else>心飞</span>
        <el-button
          v-if="isNarrow && !isCollapse"
          class="layout__close"
          text
          aria-label="折叠侧栏"
          @click="toggleCollapse"
        >
          <svg class="layout__collapse-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
            <line x1="6" y1="6" x2="18" y2="18" />
            <line x1="18" y1="6" x2="6" y2="18" />
          </svg>
        </el-button>
      </div>
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        class="layout__menu"
      >
        <template v-for="node in menus" :key="node.key">
          <el-menu-item v-if="!node.children" :index="node.path" class="layout__menu-item">
            <span>{{ node.title }}</span>
          </el-menu-item>
          <el-sub-menu v-else :index="node.key" class="layout__sub-menu">
            <template #title>
              <span>{{ node.title }}</span>
            </template>
            <el-menu-item
              v-for="child in node.children"
              :key="child.key"
              :index="child.path"
              class="layout__menu-item"
            >
              {{ child.title }}
            </el-menu-item>
          </el-sub-menu>
        </template>
      </el-menu>
    </el-aside>
    <div v-if="isNarrow && !isCollapse" class="layout__backdrop" aria-hidden="true" @click="closeMobileSidebar" />

    <el-container class="layout__body">
      <el-header class="layout__header">
        <div class="layout__header-left">
          <el-button
            class="layout__collapse"
            text
            :aria-label="isCollapse ? '展开侧栏' : '折叠侧栏'"
            :aria-expanded="!isCollapse"
            aria-controls="admin-sidebar"
            @click="toggleCollapse"
          >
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
          <el-breadcrumb class="layout__breadcrumb" separator="/">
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
              <span class="layout__user-name">{{ profile?.realName || profile?.username || '运营' }}</span>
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
  --layout-sidebar-expanded: calc(var(--space-4xl) + var(--space-3xl) + var(--space-2xl) + var(--space-sm));
  --layout-sidebar-collapsed: var(--space-3xl);
  --layout-header-height: var(--space-2xl);
  width: 100%;
  max-width: 100%;
  min-width: 0;
  min-height: 100dvh;
}

.layout__aside {
  flex: 0 0 auto;
  inline-size: var(--layout-sidebar-expanded);
  background: var(--color-sider-bg);
  overflow-x: hidden;
}

.layout__aside--collapsed {
  inline-size: var(--layout-sidebar-collapsed);
}

.layout__logo {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  block-size: var(--layout-header-height);
  color: var(--color-ink-inverse);
  font-size: var(--text-control);
  font-weight: 600;
  white-space: nowrap;
}

.layout__close {
  --el-button-text-color: var(--color-ink-inverse);
  position: absolute;
  inset-inline-end: var(--space-xs);
  inline-size: var(--control-h-touch);
  block-size: var(--control-h-touch);
}

.layout__menu {
  --el-menu-text-color: color-mix(in oklab, var(--color-ink-inverse) 75%, transparent);
  --el-menu-hover-text-color: var(--color-ink-inverse);
  --el-menu-hover-bg-color: color-mix(in oklab, var(--color-ink-inverse) 8%, transparent);
  --el-menu-active-color: var(--color-ink-inverse);
  --el-menu-bg-color: var(--color-sider-bg);
  border-right: none;
  background: var(--color-sider-bg);
}

.layout__menu-item.is-active {
  background: var(--color-accent);
}

.layout__sub-menu {
  --el-menu-bg-color: var(--color-sider-bg-dark);
}

.layout__body {
  flex: 1 1 0;
  width: 0;
  min-width: 0;
  max-width: 100%;
}

.layout__backdrop {
  position: fixed;
  inset: 0;
  z-index: calc(var(--z-sticky) - var(--z-base));
  background: color-mix(in oklab, var(--color-shade) 55%, transparent);
}

.layout__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-sm);
  min-width: 0;
  block-size: var(--layout-header-height);
  padding: 0 var(--space-md);
  background: var(--color-paper);
  border-bottom: 1px solid var(--el-border-color-light);
}

.layout__header-left {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  min-width: 0;
}

/* 折叠按钮图标：内联 Lucide menu（无 emoji；图标包未引入，见 13 §15.2 依赖清单） */
.layout__collapse {
  min-width: var(--control-h-touch);
  min-height: var(--control-h-touch);
}

.layout__collapse-icon {
  inline-size: var(--icon-md);
  block-size: var(--icon-md);
  display: block;
}

.layout__header-right {
  display: flex;
  align-items: center;
  min-width: 0;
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

.layout__user-name {
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.layout__main {
  width: 100%;
  max-width: 100%;
  min-width: 0;
  background: var(--el-bg-color-page);
  padding: var(--space-md);
}

@media (max-width: 1279px) {
  .layout__aside {
    position: fixed;
    inset-block: 0;
    inset-inline-start: 0;
    z-index: var(--z-sticky);
    block-size: 100dvh;
  }

  .layout__body {
    margin-inline-start: var(--layout-sidebar-collapsed);
  }
}

@media (max-width: 479px) {
  .layout__breadcrumb {
    display: none;
  }

  .layout__user {
    max-inline-size: calc(var(--space-4xl) + var(--space-3xl));
  }
}
</style>