<script lang="ts" setup>
import { computed } from 'vue'
import { useTokenStore } from '@/stores/token'
import { useUserStore } from '@/stores/user'

defineOptions({ name: 'Me' })

definePage({
  style: {
    navigationBarTitleText: '我的',
  },
})

const tokenStore = useTokenStore()
const userStore = useUserStore()

const isLoggedIn = computed(() => tokenStore.hasLogin)
const userInfo = computed(() => userStore.userInfo)

// 菜单项（M1 基础；url 为空表示 M1 暂未开放）
const menuItems = [
  { icon: '📍', label: '地址管理', url: '' },
  { icon: '⭐', label: '我的评价', url: '/pages/review/list' },
  { icon: '🎫', label: '卡券', url: '' },
  { icon: '📞', label: '联系客服', url: '' },
  { icon: '📄', label: '用户协议', url: '' },
  { icon: '🔒', label: '隐私政策', url: '' },
]

function handleLoginTap() {
  if (isLoggedIn.value)
    return
  uni.navigateTo({ url: '/pages/login/index' })
}

async function handleLogout() {
  uni.showModal({
    title: '退出登录',
    content: '确定退出登录吗？',
    success: async (res) => {
      if (res.confirm) {
        await tokenStore.logout()
        uni.showToast({ title: '已退出登录', icon: 'success' })
      }
    },
  })
}

function handleMenuTap(item: typeof menuItems[0]) {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/index' })
    return
  }
  if (item.url) {
    uni.navigateTo({ url: item.url })
    return
  }
  uni.showToast({ title: '功能开发中', icon: 'none' })
}
</script>

<template>
  <view class="me-page">
    <!-- 用户信息区 -->
    <view class="profile-section">
      <view class="profile-card" @tap="handleLoginTap">
        <image :src="userInfo.avatar || '/static/images/default-avatar.png'" mode="aspectFill" class="avatar" />
        <view class="profile-info">
          <template v-if="isLoggedIn">
            <text class="nickname">{{ userInfo.nickname }}</text>
            <text class="mobile">{{ userInfo.mobile }}</text>
          </template>
          <template v-else>
            <text class="nickname nickname--guest">点击登录</text>
            <text class="mobile">登录后享受更多服务</text>
          </template>
        </view>
        <text class="arrow">›</text>
      </view>
    </view>

    <!-- 菜单区 -->
    <view class="menu-section">
      <view
        v-for="item in menuItems"
        :key="item.label"
        class="menu-item"
        @tap="handleMenuTap(item)"
      >
        <text class="menu-icon">{{ item.icon }}</text>
        <text class="menu-label">{{ item.label }}</text>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <!-- 退出登录 -->
    <view v-if="isLoggedIn" class="logout-section">
      <view class="logout-btn" @tap="handleLogout">
        退出登录
      </view>
    </view>
  </view>
</template>

<style lang="scss" scoped>
.me-page {
  min-height: 100vh;
  background: var(--color-page-bg);
}

.profile-section {
  padding: calc(env(safe-area-inset-top) + $space-md) $space-md $space-md;
  background: linear-gradient(180deg, var(--color-accent-ink) 0%, var(--color-accent-ink) 100%);

  .profile-card {
    display: flex;
    align-items: center;

    .avatar {
      flex-shrink: 0;
      width: 120rpx;
      height: 120rpx;
      border: 4rpx solid rgba(255, 255, 255, 0.3);
      border-radius: 50%;
    }

    .profile-info {
      flex: 1;
      margin-left: $space-sm;

      .nickname {
        font-size: $text-lg;
        font-weight: 700;
        color: #fff;

        &--guest {
          opacity: 0.9;
        }
      }

      .mobile {
        display: block;
        margin-top: $space-2xs;
        font-size: $text-sm;
        color: rgba(255, 255, 255, 0.75);
      }
    }

    .arrow {
      font-size: $text-xl;
      color: rgba(255, 255, 255, 0.5);
    }
  }
}

.menu-section {
  margin: $space-sm $space-md;
  background: #fff;
  border-radius: $radius-card;
  overflow: hidden;

  .menu-item {
    display: flex;
    align-items: center;
    padding: $space-md;
    border-bottom: 1rpx solid var(--color-paper-2);

    &:last-child {
      border-bottom: none;
    }

    .menu-icon {
      margin-right: $space-snug;
      font-size: $text-lg;
    }

    .menu-label {
      flex: 1;
      font-size: $text-control;
      color: #333;
    }

    .menu-arrow {
      font-size: $text-base;
      color: #ccc;
    }
  }
}

.logout-section {
  margin: $space-lg $space-md;

  .logout-btn {
    height: 96rpx;
    font-size: $text-base;
    font-weight: 600;
    line-height: 96rpx;
    color: var(--color-alert-cta);
    text-align: center;
    background: #fff;
    border-radius: $radius-pill;
  }
}
</style>