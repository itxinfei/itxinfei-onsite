<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { RouterView, useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/store/auth'
import { enumLabel, USER_STATUS_MAP } from '@/utils/format'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const isCollapse = ref(false)

const activeMenu = computed(() => route.path)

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
        <el-menu-item index="/dashboard">
          <span>经营看板</span>
        </el-menu-item>

        <el-sub-menu index="order-group">
          <template #title>
            <span>订单管理</span>
          </template>
          <el-menu-item index="/order/list">
            订单监控
          </el-menu-item>
          <el-menu-item index="/refund/list">
            退款审核
          </el-menu-item>
          <el-menu-item index="/dispatch">
            强制派单
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="finance-group">
          <template #title>
            <span>财务管理</span>
          </template>
          <el-menu-item index="/finance/payments">
            支付流水
          </el-menu-item>
          <el-menu-item index="/finance/splits">
            分账记录
          </el-menu-item>
          <el-menu-item index="/finance/settlements">
            结算单
          </el-menu-item>
          <el-menu-item index="/finance/platform-income">
            平台收入
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="marketing-group">
          <template #title>
            <span>营销管理</span>
          </template>
          <el-menu-item index="/coupon/list">
            优惠券模板
          </el-menu-item>
          <el-menu-item index="/activity/list">
            营销活动
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="content-group">
          <template #title>
            <span>内容审核</span>
          </template>
          <el-menu-item index="/review/list">
            评价管理
          </el-menu-item>
          <el-menu-item index="/complaint/list">
            投诉处理
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="cs-group">
          <template #title>
            <span>客服工单</span>
          </template>
          <el-menu-item index="/ticket/list">
            工单列表
          </el-menu-item>
          <el-menu-item index="/alert">
            预警中心
          </el-menu-item>
        </el-sub-menu>

        <el-sub-menu index="sys-group">
          <template #title>
            <span>系统管理</span>
          </template>
          <el-menu-item index="/audit">
            入驻审核
          </el-menu-item>
          <el-menu-item index="/user/list">
            用户管理
          </el-menu-item>
          <el-menu-item index="/sys/user">
            运营账号
          </el-menu-item>
          <el-menu-item index="/sys/role">
            角色权限
          </el-menu-item>
          <el-menu-item index="/sys/dict">
            字典管理
          </el-menu-item>
          <el-menu-item index="/sys/audit-log">
            审计日志
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="layout__header">
        <div class="layout__header-left">
          <el-button text @click="toggleCollapse">
            {{ isCollapse ? '☰' : '☰' }}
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
          <el-dropdown>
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
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  white-space: nowrap;
}

.layout__menu {
  border-right: none;
  background: var(--color-sider-bg);
}

.layout__menu :deep(.el-menu-item),
.layout__menu :deep(.el-sub-menu__title) {
  color: rgba(255, 255, 255, 0.75);
}

.layout__menu :deep(.el-menu-item:hover),
.layout__menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
}

.layout__menu :deep(.el-menu-item.is-active) {
  background: var(--color-accent);
  color: #fff;
}

.layout__menu :deep(.el-sub-menu .el-menu) {
  background: var(--color-sider-bg-dark);
}

.layout__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: #fff;
  border-bottom: 1px solid var(--el-border-color-light);
  height: 48px;
  padding: 0 16px;
}

.layout__header-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.layout__header-right {
  display: flex;
  align-items: center;
}

.layout__user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  font-size: 14px;
}

.layout__main {
  background: var(--el-bg-color-page);
  padding: 16px;
}
</style>