<script lang="ts" setup>
const emit = defineEmits<{ join: [] }>()
</script>

<template>
  <view class="join" aria-labelledby="join-title">
    <view class="join__head">
      <view class="join__icon" aria-hidden="true">
        <wd-icon name="info-circle-fill" size="20" />
      </view>
      <view class="join__text">
        <text id="join-title" class="join__title">技师入驻</text>
        <text class="join__sub">完成资质审核，开启接单赚钱</text>
      </view>
    </view>
    <view class="join__steps">
      <view class="join__step">
        <text class="join__num">1</text>
        <view class="join__step-text">
          <text class="join__step-title">提交资质材料</text>
          <text class="join__step-desc">身份证、健康证、技能证书等，线上拍照上传即可</text>
        </view>
      </view>
      <view class="join__step">
        <text class="join__num">2</text>
        <view class="join__step-text">
          <text class="join__step-title">等待平台审核</text>
          <text class="join__step-desc">平台 1-3 个工作日完成审核，结果通过短信与站内消息通知</text>
        </view>
      </view>
      <view class="join__step">
        <text class="join__num">3</text>
        <view class="join__step-text">
          <text class="join__step-title">审核通过，上线接单</text>
          <text class="join__step-desc">设置服务区域与排班后，即可在抢单池中接单履约</text>
        </view>
      </view>
    </view>
    <view
      class="join__cta"
      role="button"
      tabindex="0"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="emit('join')"
      @keydown.enter.prevent="emit('join')"
      @keyup.space.prevent="emit('join')"
    >
      立即申请入驻
    </view>
    <text class="join__note">入驻审核全程免费，平台不收取任何入驻费用</text>
  </view>
</template>

<style lang="scss" scoped>
.join {
  margin: var(--space-lg) 0 0;
  padding: var(--space-lg) var(--space-md);
  background: var(--color-paper);
  border: var(--rule-hair) solid var(--card-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}
.join__head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}
.join__icon {
  display: grid;
  flex: none;
  place-items: center;
  width: var(--control-h);
  height: var(--control-h);
  border-radius: var(--radius-sm);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
}
.join__text {
  display: flex;
  flex-direction: column;
  gap: var(--space-3xs);
}
.join__title {
  font-size: var(--text-lg);
  font-weight: 700;
  color: var(--color-ink);
}
.join__sub {
  font-size: var(--text-xs);
  color: var(--color-muted);
}
.join__steps {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  margin-top: var(--space-md);
}
.join__step {
  display: flex;
  align-items: flex-start;
  gap: var(--space-sm);
}
.join__num {
  display: grid;
  flex: none;
  place-items: center;
  width: var(--icon-lg);
  height: var(--icon-lg);
  border-radius: 50%;
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-xs);
  font-weight: 700;
}
.join__step-text {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: var(--space-3xs);
  min-width: 0;
}
.join__step-title {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}
.join__step-desc {
  font-size: var(--text-xs);
  line-height: var(--leading-body);
  color: var(--color-muted);
}
.join__cta {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  min-height: var(--control-h-lg);
  margin-top: var(--space-md);
  border: var(--rule-hair) solid var(--color-accent-deep);
  border-radius: var(--radius-pill);
  background: var(--color-accent-soft);
  color: var(--color-accent-ink);
  font-size: var(--text-base);
  font-weight: 700;
}
.join__note {
  display: block;
  margin-top: var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-muted);
  text-align: center;
}
</style>
