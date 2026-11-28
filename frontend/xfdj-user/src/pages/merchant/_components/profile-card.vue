<script lang="ts" setup>
/**
 * 商户详情 · 资料主卡 + 资料网格（原型 c-merchant-detail.html `.profile` / `.facts`）。
 *
 * props: name、shopName、city、orders、favs、distance、badge、eta —— 原型示例数据的口径字段
 *        facts —— 资料网格键值（`{ label, value }[]`）
 * emits: fav（收藏，后续版本提示）
 * 依赖：`--geo-profile-*` 几何令牌；`<b>` 改 `<text class="b">` 后按类名补齐选择器。
 */
defineOptions({ name: 'ProfileCard' })

interface IFact { label: string, value: string }

defineProps<{
  name: string
  shopName: string
  city: string
  orders: string
  favs: string
  distance: string
  badge: string
  eta: string
  facts: IFact[]
}>()
const emit = defineEmits<{ fav: [] }>()
</script>

<template>
  <view>
    <!-- 资料主卡（向上叠压封面） -->
    <section class="profile">
      <view class="profile__head">
        <view class="profile__avatar">
          <image src="/static/proto/avatars/tech-senior.jpg" mode="aspectFill" />
        </view>
        <view class="profile__id">
          <text class="profile__name">{{ name }}</text>
          <text class="profile__sub">商家：<text class="b">{{ shopName }}</text> 地址：<text class="b">{{ city }}</text></text>
        </view>
        <view class="profile__fav" hover-class="press-hover" :hover-stay-time="80" @tap="emit('fav')">
          收藏
        </view>
      </view>
      <view class="profile__stats">
        <text>全部 <text class="num b">{{ orders }}</text> 单</text>
        <text>收藏 <text class="num b">{{ favs }}</text></text>
        <view class="spacer" />
        <text>直线 <text class="num b">{{ distance }}</text></text>
      </view>
      <view class="profile__meta">
        <text class="profile__badge">{{ badge }}</text>
        <text class="profile__eta">最早可约今 <text class="b">{{ eta }}</text></text>
      </view>
    </section>

    <!-- 资料网格 -->
    <section class="facts" aria-label="商户资料">
      <view class="facts__grid">
        <view v-for="f in facts" :key="f.label" class="fact">
          {{ f.label }} <text class="b">{{ f.value }}</text>
        </view>
      </view>
    </section>
  </view>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-merchant-detail.html <style>（16-78 行）
 * uni-app 适配：<img>→<image> 后共享层 `img/image` 不匹配 uni-image，尺寸用 :deep 补齐；
 * <b>→<text class="b"> 后元素选择器按类名补齐，值不变。 */
.profile {
  position: relative;
  margin: var(--geo-profile-offset) var(--page-gutter) 0;
  padding: var(--geo-card-pad);
  background: var(--color-cat-green);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-lg);
  box-shadow: var(--shadow-card);
}

.profile__head {
  display: flex;
  gap: var(--space-md);
  align-items: center;
}

.profile__avatar {
  flex: none;
  width: var(--geo-profile-avatar);
  height: var(--geo-profile-avatar);
  overflow: hidden;
  background: var(--color-accent-mid);
  border: 3px solid var(--color-paper);
  border-radius: 50%;
}

.profile__avatar :deep(uni-image) {
  width: 100%;
  height: 100%;
}

.profile__id {
  flex: 1;
  min-width: 0;
}

/* 原型 .profile__name 是 <div>（块级，宽度撑满 .profile__id）；vue 用 text 需补 display:block */
.profile__name {
  display: block;
  padding-right: var(--space-3xl);
  font-size: var(--text-title-xl);
  font-weight: 800;
  color: var(--color-ink);
}

.profile__sub {
  display: block;
  margin-top: var(--space-2xs);
  font-size: var(--text-xs);
  color: var(--color-muted);
}

/* 原型 .profile__sub b（元素选择器），vue 用 .b 承载 */
.profile__sub .b {
  font-weight: 500;
  color: var(--color-ink-2);
}

.profile__fav {
  position: absolute;
  top: var(--space-md);
  right: var(--space-md);
  display: inline-flex;
  gap: var(--space-2xs);
  align-items: center;
  min-height: 34px;
  padding: 0 var(--space-md);
  font-family: inherit;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink-inverse);
  background: var(--color-orange-deep);
  border: 0;
  border-radius: var(--radius-pill);
}

.profile__stats {
  display: flex;
  gap: var(--space-md);
  align-items: center;
  margin-top: 6px;
  font-size: var(--text-sm);
  color: var(--color-muted);
}

/* 原型 .profile__stats b */
.profile__stats .b {
  font-weight: 700;
  color: var(--color-ink);
}

.profile__stats .spacer {
  flex: 1;
}

.profile__meta {
  display: flex;
  align-items: center;
  margin-top: var(--space-2xs);
}

.profile__badge {
  flex: none;
  padding: var(--space-3xs) var(--space-2xs);
  font-size: var(--text-2xs);
  font-weight: 700;
  color: var(--color-gold-ink);
  background: var(--color-gold);
  border-radius: var(--radius-xs);
}

.profile__eta {
  margin-left: auto;
  padding: var(--space-2xs) var(--space-sm);
  font-size: var(--text-sm);
  font-weight: 500;
  color: var(--color-accent-deep);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-pill);
}

/* 原型 .profile__eta b */
.profile__eta .b {
  font-weight: 700;
  color: var(--color-accent-ink);
}

.facts {
  margin: var(--geo-facts-gap) var(--page-gutter) 0;
  padding: var(--geo-card-pad);
  background: var(--color-card-green);
  border-radius: var(--radius-card);
}

.facts__grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  row-gap: var(--geo-facts-row-gap);
}

.fact {
  font-size: var(--text-sm);
  color: var(--color-muted);
  /* 原型口径：单行不折行（「营业时间 09:00-23:00」在 83px 列宽下会折两行，整卡多 20px） */
  white-space: nowrap;
}

/* 原型 .fact b */
.fact .b {
  font-weight: 700;
  color: var(--color-ink);
}

@media (max-width: 360px) {
  .facts__grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    row-gap: var(--space-sm);
  }

  .fact {
    display: flex;
    flex-direction: column;
    gap: var(--space-3xs);
    min-width: 0;
    white-space: normal;
    overflow-wrap: anywhere;
  }
}
</style>
