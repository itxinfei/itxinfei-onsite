<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterView, useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import AppIcon from '@/components/AppIcon.vue'
import { useAuthStore } from '@/store/auth'
import { getPendingOrders } from '@/api/merchant'
import logoMark from '@/assets/brand/logo-mark-mint-40.png'

defineOptions({ name: 'MerchantLayout' })

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

/** 侧栏折叠态：展开 232px / 折叠 64px（39 §1.2） */
const isCollapse = ref(false)

/** 待接单数（08 §4.4 GET /merchant/order/pending）：侧栏「订单管理」计数徽标 */
const pendingCount = ref(0)

/** 侧栏菜单（39 §1.2；图标取 docs/prototypes/merchant.html sprite，禁止 emoji） */
const menuGroups = [
  {
    label: '经营',
    items: [
      { index: '/dispatch/pending', title: '待派单', icon: 'i-send' },
      { index: '/dashboard', title: '工作台', icon: 'i-12' },
      { index: '/order/list', title: '订单管理', icon: 'i-list-text' },
      { index: '/therapist/list', title: '技师管理', icon: 'i-user' },
      { index: '/service/list', title: '服务管理', icon: 'i-trash' },
      { index: '/finance', title: '财务对账', icon: 'i-card-short' },
    ],
  },
  {
    label: '设置',
    items: [
      { index: '/staff/list', title: '子账号', icon: 'i-28' },
      { index: '/setting/info', title: '设置', icon: 'i-settings' },
    ],
  },
]

/** 面包屑：取匹配路由中非 hidden 的 meta.title（39 §1.3） */
const breadcrumbs = computed(() =>
  route.matched
    .filter((r) => r.meta?.title && !r.meta?.hidden)
    .map((r) => r.meta.title as string),
)

const displayName = computed(
  () => authStore.merchantInfo?.merchantName || authStore.session?.name || '商户',
)
const roleLabel = computed(() => {
  const role = authStore.session?.role
  return role === 1 ? '老板 · 主账号' : role ? '子账号' : ''
})
const userInitial = computed(() => (authStore.session?.name || displayName.value || '商').trim().charAt(0))
const businessHours = computed(() => authStore.merchantInfo?.businessHours || '未设置营业时间')

onMounted(() => {
  // 登录后初始化商户信息（顶栏/设置页共用，幂等）
  if (!authStore.loaded)
    authStore.init().catch(() => undefined)
  getPendingOrders()
    .then((list) => {
      pendingCount.value = list.length
    })
    .catch(() => undefined)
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
  <div class="app-shell">
    <header class="topbar">
      <RouterLink class="brand" to="/dashboard">
        <img :src="logoMark" alt="心飞到家">
        <span class="brand__name">心飞到家</span>
        <span class="brand__role">商户后台</span>
      </RouterLink>
      <div class="topbar__search" title="搜索功能尚未开放">
        <AppIcon name="i-search" :size="14" />
        <span>搜索功能尚未开放</span>
      </div>
      <div class="topbar__actions">
        <button class="icon-btn" type="button" title="通知中心尚未开放" aria-label="通知中心尚未开放" disabled>
          <AppIcon name="i-bell" :size="19" />
        </button>
        <button class="topbar__user" type="button" :aria-label="`退出登录：${authStore.session?.name || displayName}`" @click="handleLogout">
          <span class="avatar avatar--sm" aria-hidden="true">{{ userInitial }}</span>
          <span class="topbar__user-text">
            {{ authStore.session?.name || '未登录' }}
            <small v-if="roleLabel">{{ roleLabel }}</small>
          </span>
          <AppIcon name="i-06" :size="12" />
        </button>
      </div>
    </header>

    <div class="layout">
      <aside class="sidebar" :class="{ 'sidebar--collapse': isCollapse }">
        <nav class="nav">
          <template v-for="group in menuGroups" :key="group.label">
            <p class="nav__label">{{ group.label }}</p>
            <RouterLink
              v-for="item in group.items"
              :key="item.index"
              :to="item.index"
              class="nav__link"
              :aria-label="item.title"
              :aria-current="route.path === item.index ? 'page' : undefined"
            >
              <AppIcon :name="item.icon" :size="18" />
              <span>{{ item.title }}</span>
              <span v-if="item.index === '/order/list' && pendingCount > 0" class="nav__count">{{ pendingCount }}</span>
            </RouterLink>
          </template>
        </nav>

        <button class="btn btn--sm btn--quiet sidebar__toggle" type="button" :aria-label="isCollapse ? '展开侧栏' : '收起侧栏'" @click="isCollapse = !isCollapse">
          <AppIcon :name="isCollapse ? 'i-25' : 'i-06'" :size="14" />
          <span v-if="!isCollapse">收起</span>
        </button>

        <div class="sidebar__foot">
          <p>营业状态</p>
          <div class="sidebar__state"><i></i>{{ businessHours }}</div>
        </div>
      </aside>

      <main class="main">
        <div class="main__inner">
          <div class="crumbs">
            <template v-for="(t, i) in breadcrumbs" :key="i">
              <AppIcon v-if="i > 0" name="i-25" :size="11" />
              <span>{{ t }}</span>
            </template>
          </div>
          <RouterView />
        </div>
      </main>
    </div>

    <footer class="app-footer">
      ©2026 心飞到家 · itxinfei-onsite
    </footer>
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100dvh;
  display: flex;
  flex-direction: column;
}

.app-shell .layout {
  flex: 1;
  min-height: 0;
}

.topbar__user-text {
  text-align: left;
  line-height: 1.2;
}

.sidebar__toggle {
  margin-top: var(--space-sm);
  width: 100%;
  min-height: var(--control-h-touch);
}

/* 手动折叠态（39 §1.2 的 64px 档）：复用 pc.css 响应式口径 */
.sidebar--collapse {
  width: 64px;
  padding-inline: var(--space-xs);
}

.sidebar--collapse .nav__link {
  justify-content: center;
  padding: 0;
}

.sidebar--collapse .nav__link span,
.sidebar--collapse .nav__label,
.sidebar--collapse .sidebar__foot {
  display: none;
}

.sidebar--collapse .nav__count {
  position: absolute;
  margin-left: var(--space-lg);
  margin-top: calc(-1 * var(--space-lg));
}

.app-footer {
  height: var(--space-2xl);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: var(--text-2xs);
  color: var(--color-muted);
  border-top: 1px solid var(--color-rule);
  background: var(--color-paper);
}
</style>
