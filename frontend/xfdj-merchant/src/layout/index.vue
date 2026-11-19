<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterView, useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useAuthStore } from '@/store/auth'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

/** 侧栏折叠态：展开 232px / 折叠 64px（39 §1.2，--sidebar 令牌） */
const isCollapse = ref(false)
const asideWidth = computed(() => (isCollapse.value ? '64px' : 'var(--sidebar)'))

/** 侧栏菜单（39 §1.2 菜单项，emoji 对齐原型口径） */
const menuItems = [
  { index: '/dashboard', title: '首页', icon: '📊' },
  { index: '/order/list', title: '订单管理', icon: '📋' },
  { index: '/therapist/list', title: '技师管理', icon: '👤' },
  { index: '/service/list', title: '服务管理', icon: '🛒' },
  { index: '/finance', title: '财务对账', icon: '💰' },
  { index: '/staff/list', title: '子账号', icon: '👥' },
  { index: '/setting/info', title: '设置', icon: '⚙' },
]

/** 面包屑：取匹配路由中非 hidden 的 meta.title（39 §1.3） */
const breadcrumbs = computed(() =>
  route.matched
    .filter((r) => r.meta?.title && !r.meta?.hidden)
    .map((r) => r.meta.title as string),
)

/** 顶栏展示名：优先商户名，回退子账号名 */
const displayName = computed(
  () => authStore.merchantInfo?.merchantName || authStore.session?.name || '商户',
)

onMounted(() => {
  // 登录后初始化商户信息（顶栏/设置页共用，幂等）
  if (!authStore.loaded)
    authStore.init().catch(() => undefined)
})

async function handleLogout() {
  try {
    await ElMessageBox.confirm('确认退出登录？', '提示', {
      confirmButtonText: '退出',
      cancelButtonText: '取消',
      type: 'warning',
    })
  }
  catch {
    return
  }
  authStore.logout()
  router.replace('/login')
}
</script>

<template>
  <el-container class="app-layout">
    <el-aside :width="asideWidth" class="app-layout__aside">
      <div class="sidebar-logo">
        <span class="sidebar-logo__mark">🟢</span>
        <span v-show="!isCollapse" class="sidebar-logo__text">心飞到家</span>
      </div>
      <el-menu
        :default-active="route.path"
        :collapse="isCollapse"
        router
        class="sidebar-menu"
      >
        <el-menu-item v-for="item in menuItems" :key="item.index" :index="item.index">
          <span class="menu-icon">{{ item.icon }}</span>
          <template #title>{{ item.title }}</template>
          <span v-if="!isCollapse" class="menu-title">{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container class="app-layout__body">
      <el-header class="app-layout__header">
        <div class="header-left">
          <el-button link class="collapse-btn" @click="isCollapse = !isCollapse">
            {{ isCollapse ? 'expand' : 'collapse' }}
          </el-button>
          <span class="header-title">{{ displayName }} · 商户后台</span>
        </div>
        <el-dropdown trigger="click" @command="(c: string) => c === 'logout' && handleLogout()">
          <span class="header-user">
            {{ authStore.session?.name || '未登录' }}
            <span class="header-user__caret">▾</span>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <el-main class="app-layout__main">
        <el-breadcrumb v-if="breadcrumbs.length" separator="/" class="breadcrumb">
          <el-breadcrumb-item v-for="(t, i) in breadcrumbs" :key="i">{{ t }}</el-breadcrumb-item>
        </el-breadcrumb>
        <RouterView />
      </el-main>

      <footer class="app-layout__footer">
        ©2026 心飞到家 · xfdj
      </footer>
    </el-container>
  </el-container>
</template>

<style scoped>
.app-layout {
  min-height: 100vh;
  background: var(--el-bg-color-page);
}

.app-layout__aside {
  background: var(--color-shell);
  transition: width var(--dur-short) var(--ease-out);
  overflow: hidden;
}

.sidebar-logo {
  height: var(--topbar);
  display: flex;
  align-items: center;
  gap: var(--space-xs);
  padding: 0 var(--space-md);
  color: var(--color-shell-ink);
  font-weight: 700;
  white-space: nowrap;
}

.sidebar-logo__mark {
  font-size: var(--text-base);
}

.sidebar-logo__text {
  font-size: var(--text-md);
}

.sidebar-menu {
  border-right: none;
  background: transparent;
}

.sidebar-menu :deep(.el-menu-item) {
  color: var(--color-shell-ink-2);
}

.sidebar-menu :deep(.el-menu-item:hover) {
  background: var(--color-shell-rule);
  color: var(--color-shell-ink);
}

.sidebar-menu :deep(.el-menu-item.is-active) {
  background: var(--color-accent);
  color: var(--color-on-accent);
}

.menu-icon {
  font-size: var(--text-md);
  width: var(--space-lg);
  display: inline-flex;
  justify-content: center;
}

.menu-title {
  margin-left: var(--space-xs);
}

.app-layout__body {
  min-width: 0;
}

.app-layout__header {
  height: var(--topbar);
  background: var(--el-bg-color);
  border-bottom: 1px solid var(--color-rule);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--space-lg);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.collapse-btn {
  color: var(--color-muted);
}

.header-title {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

.header-user {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  cursor: pointer;
  font-size: var(--text-sm);
  color: var(--color-ink-2);
}

.header-user__caret {
  font-size: var(--text-2xs);
  color: var(--color-muted);
}

.app-layout__main {
  padding: var(--space-lg);
  background: var(--el-bg-color-page);
}

.breadcrumb {
  margin-bottom: var(--space-md);
}

.app-layout__footer {
  height: var(--space-2xl);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-2xs);
  color: var(--color-muted);
  border-top: 1px solid var(--color-rule);
  background: var(--el-bg-color);
}
</style>
