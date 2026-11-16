<script lang="ts" setup>
/**
 * 通用空状态（列表/未登录/无数据）。
 * 用法：<EmptyState icon="🔒" text="登录后查看" subtext="可选说明" />
 * 尺寸与颜色统一走 rpx + 令牌色，禁止页内散写。
 */
defineOptions({ name: 'EmptyState' })

withDefaults(
  defineProps<{
    icon?: string
    text: string
    subtext?: string
  }>(),
  { icon: '📭', subtext: '' },
)
</script>

<template>
  <view class="empty-state">
    <text class="empty-icon">{{ icon }}</text>
    <text class="empty-text">{{ text }}</text>
    <text v-if="subtext" class="empty-subtext">{{ subtext }}</text>
  </view>
</template>

<style lang="scss" scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding-top: 200rpx;
}

.empty-icon {
  font-size: 80rpx;
}

.empty-text {
  margin-top: 24rpx;
  font-size: 28rpx;
  color: #999;
}

.empty-subtext {
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #bbb;
}
</style>
