<script lang="ts" setup>
/**
 * 验收页订单与技师信息卡：封面 + 项目名 + 技师 + 状态标签，下方订单号/项目费/实际服务三行。
 * props：serviceName 项目名（含时长）；techName 技师名；techInitial 技师头像首字；
 *        tagText / tagClass 状态标签文案与语义类；orderNo 订单号；
 *        amountText 项目费文本；serviceRange 实际服务时段。
 * 依赖令牌：--radius-card/--radius-sm/--text-md/--text-xs/--shadow-card。
 */
defineOptions({ name: 'ConfirmInfoCard' })

defineProps<{
  serviceName: string
  techName: string
  techInitial: string
  tagText: string
  tagClass: string
  orderNo: string
  amountText: string
  serviceRange: string
}>()
</script>

<template>
  <section class="info-card">
    <view class="info-card__top">
      <view class="info-card__cover">
        <image class="info-card__img" src="/static/proto/deals/deal-tuina.jpg" mode="aspectFill" />
      </view>
      <!-- 注：原型此容器为无类名 <div>，作 flex 项按 max-content 收缩（宽 133.4），
           不补 flex:1；.info-card__tech 用 <view> 而非 <text>，否则 uni-text 内层
           <span> 会把 flex 子项包成一块，gap 失效（实测差 4px）。 -->
      <view>
        <text class="info-card__name">{{ serviceName }}</text>
        <view class="info-card__tech">
          <text class="avatar avatar--sm">{{ techInitial }}</text>技师 {{ techName || '—' }}
        </view>
      </view>
      <text :class="tagClass">{{ tagText }}</text>
    </view>
    <view class="info-card__meta">
      <view class="meta-row">
        <text class="meta-label">订单号</text><text class="meta-val num">{{ orderNo || '—' }}</text>
      </view>
      <view class="meta-row">
        <text class="meta-label">项目费</text><text class="meta-val is-num">{{ amountText }}</text>
      </view>
      <view class="meta-row">
        <text class="meta-label">实际服务</text><text class="meta-val num">{{ serviceRange }}</text>
      </view>
    </view>
  </section>
</template>

<style lang="scss" scoped>
.info-card {
  padding: var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.info-card__top {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

/* 封面 56px：原型 1:1，刻度表无 56 档 */
.info-card__cover {
  flex: none;
  width: 56px;
  height: 56px;
  overflow: hidden;
  background: var(--color-accent-soft);
  border-radius: var(--radius-sm);
}

.info-card__img {
  display: block;
  width: 100%;
  height: 100%;
}

/* 原型 .info-card__name 是 <p>（块级，宽度撑满容器）；<text> 默认 inline 会收缩到
 * 文字宽（119.6 vs 133.4），需显式 block（口径同 order/detail 的标题修正）。 */
.info-card__name {
  display: block;
  font-size: var(--text-md);
  font-weight: 700;
  color: var(--color-ink-deep);
}

.info-card__tech {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-3xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 技师小头像 18px：原型 1:1，小于 --icon-md，按原型字面值 */
.info-card__tech .avatar--sm {
  width: 18px;
  height: 18px;
  font-size: var(--text-2xs);
}

.info-card__top .tag {
  margin-left: auto;
}

.info-card__meta {
  display: flex;
  flex-direction: column;
  gap: var(--space-2xs);
  margin-top: var(--space-sm);
  padding-top: var(--space-sm);
  border-top: 1px solid var(--color-rule);
}
</style>
