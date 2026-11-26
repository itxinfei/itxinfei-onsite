<script lang="ts" setup>
import { computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useTokenStore } from '@/stores/token'
import { useUserStore } from '@/stores/user'

defineOptions({ name: 'Me' })

definePage({
  style: {
    navigationBarTitleText: '我的',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端我的
 * 1:1 复刻 docs/prototypes/c-mine.html（结构 / 文案 / 素材）
 * 样式来源：c-mine.html <style> + app.css（.page-head / .btn / .link-more）
 * ============================================================ */

const tokenStore = useTokenStore()
const userStore = useUserStore()

const isLoggedIn = computed(() => tokenStore.hasLogin)
const userInfo = computed(() => userStore.userInfo)
// 昵称：未登录用原型占位文案（c-mine.html「用户_4S6N13」），登录后取真实昵称
const nickname = computed(() => (isLoggedIn.value && userInfo.value?.nickname) || '用户_4S6N13')

// 已登录时刷新个人资料（08 §2.9 GET /api/v1/user/profile）
onShow(() => {
  if (tokenStore.hasLogin) {
    userStore.fetchUserInfo().catch(() => {})
  }
})

function toast(title: string) {
  uni.showToast({ title, icon: 'none' })
}

function handleAvatarTap() {
  if (!isLoggedIn.value) {
    uni.navigateTo({ url: '/pages/login/index' })
  }
}

function handleService() {
  // M1 客服入口置灰（35 #23 / 05 §7）
  toast('在线客服暂未开放，后续版本接入')
}

function handleSettings() {
  uni.navigateTo({ url: '/pages/settings/index' })
}

function handleAssetMore() {
  toast('券包一期不做，视觉占位')
}

function handleCouponUse() {
  toast('去使用跳转券包（一期占位）')
}

function toggleBalance() {
  toast('余额隐藏切换')
}

function handleTopup() {
  toast('会员储值卡一期不做，占位')
}

function goOrderList(query?: string) {
  uni.navigateTo({ url: `/pages/order/list${query ? `?tab=${query}` : ''}` })
}

function goHome() {
  uni.switchTab({ url: '/pages/index/index' })
}

function handleFn(page: string) {
  const map: Record<string, string> = {
    favorites: '/pages/favorites/index',
    footprint: '/pages/footprint/index',
    complaint: '/pages/complaint/index',
    merchants: '/pages/merchant/list',
    discover: '/pages/discover/index',
  }
  const url = map[page]
  if (url) {
    uni.navigateTo({ url })
    return
  }
  toast(`${page}页面开发中`)
}
</script>

<template>
  <view class="app">
    <!-- 无障碍标题：与原型 c-mine.html 的 H1.vi 对齐（视觉隐藏，仅读屏可见） -->
    <text class="visually-hidden">我的</text>
    <!-- 浅绿顶区：资料头 -->
    <header class="page-head page-head--fixed">
      <view class="head-top">
        <view class="head-avatar" aria-label="用户头像" @tap="handleAvatarTap" hover-class="press-hover" hover-stay-time="80">
          <image class="head-avatar__img" :src="userInfo?.avatar || '/static/images/default-avatar.png'" mode="aspectFill" />
        </view>
        <view class="head-id">
          <view class="head-name">
            {{ nickname }}
          </view>
          <view class="head-level">
            一星用户
          </view>
        </view>
        <view class="head-actions">
          <view class="head-icon-action" @tap="handleService" hover-class="press-hover" hover-stay-time="80">
            <image class="icon" src="/static/proto/icons/i-service-ink2.svg" mode="aspectFit" />
            <text>客服</text>
          </view>
          <view class="head-icon-action" @tap="handleSettings" hover-class="press-hover" hover-stay-time="80">
            <image class="icon" src="/static/proto/icons/i-settings-ink2.svg" mode="aspectFit" />
            <text>设置</text>
          </view>
        </view>
      </view>
    </header>

    <!-- 资产双卡 -->
    <section class="asset-row" aria-label="资产概览">
      <view class="asset-card asset-card--coupon">
        <view class="asset-line">
          优惠券
          <b class="num">4</b>
          张
          <view class="asset-more" @tap="handleAssetMore" hover-class="press-hover" hover-stay-time="80">
            更多 ›
          </view>
        </view>
        <view class="coupon-strip">
          <view class="coupon-tag">
            <small>¥</small>40
          </view>
          <text class="coupon-text">40元优惠券待使用</text>
          <view class="btn btn--coupon btn--sm coupon-strip__cta" @tap="handleCouponUse" hover-class="press-hover" hover-stay-time="80">
            去使用
          </view>
        </view>
      </view>
      <view class="asset-card asset-card--card">
        <view class="asset-line">
          心飞卡余额
          <view class="asset-more" aria-label="隐藏余额" @tap="toggleBalance" hover-class="press-hover" hover-stay-time="80">
            <image class="icon" src="/static/proto/icons/i-eye-muted.svg" mode="aspectFit" />
          </view>
        </view>
        <view class="asset-balance num">
          ****
        </view>
        <view class="btn btn--topup btn--sm asset-cta" @tap="handleTopup" hover-class="press-hover" hover-stay-time="80">
          去充值
        </view>
      </view>
    </section>

    <!-- 我的订单 -->
    <section class="order-entry" aria-label="我的订单">
      <view class="order-head">
        <text class="order-head__title">我的订单</text>
        <view class="asset-more" @tap="goOrderList()" hover-class="press-hover" hover-stay-time="80">
          更多 ›
        </view>
      </view>
      <view class="order-states">
        <view class="order-state" @tap="goOrderList('pay')" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-order-pay-ink.svg" mode="aspectFit" />
          待付款
        </view>
        <view class="order-state" @tap="goOrderList('doing')" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-order-doing-ink.svg" mode="aspectFit" />
          进行中
        </view>
        <view class="order-state" @tap="goOrderList()" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-order-review-ink.svg" mode="aspectFit" />
          待评价
        </view>
        <view class="order-state" @tap="goOrderList('refund')" hover-class="press-hover" hover-stay-time="80">
          <image class="icon" src="/static/proto/icons/i-order-cancel-ink.svg" mode="aspectFit" />
          已取消
        </view>
      </view>
      <view class="order-empty">
        <view class="order-empty__art" aria-hidden="true">
          <image class="icon" src="/static/proto/icons/i-order-empty.svg" mode="aspectFit" />
        </view>
        <view class="order-empty__body">
          <text class="order-empty__title">暂无服务中订单哦~</text>
          <text class="order-empty__sub">快去首页下单吧</text>
        </view>
        <view class="btn btn--primary btn--sm order-empty__cta" @tap="goHome" hover-class="press-hover" hover-stay-time="80">
          去下单 ›
        </view>
      </view>
    </section>

    <!-- 功能三栏 -->
    <section class="fn-row" aria-label="个人功能">
      <view class="fn" @tap="handleFn('favorites')" hover-class="press-hover" hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-heart-ink2.svg" mode="aspectFit" />
        收藏
      </view>
      <view class="fn" @tap="handleFn('footprint')" hover-class="press-hover" hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-footprint-ink2.svg" mode="aspectFit" />
        足迹
      </view>
      <view class="fn" @tap="handleFn('complaint')" hover-class="press-hover" hover-stay-time="80">
        <image class="icon" src="/static/proto/icons/i-complaint-ink2.svg" mode="aspectFit" />
        投诉
      </view>
    </section>

    <!-- 城市快讯 -->
    <section class="news-card" aria-label="城市快讯">
      <text class="news-title">城市<text class="em">快讯</text></text>
      <view class="news-link" @tap="toast('城市开通快讯详情在后续版本开放')" hover-class="press-hover" hover-stay-time="80">
        毕节于2025-05-16日开通服务 ›
      </view>
    </section>

    <!-- APP 下载地址 banner -->
    <section class="banner-card" aria-label="APP 下载地址">
      <view class="banner-title">
        心飞到家官方APP<text class="em">下载地址</text>
      </view>
      <view class="banner-search">
        <image class="icon" src="/static/proto/icons/i-search-muted.svg" mode="aspectFit" />
        <text class="banner-url num">anmo.com</text>
      </view>
      <image class="banner-art" src="/static/proto/banner/banner-phone.jpg" mode="aspectFill" />
    </section>

    <!-- 服务保障背书 -->
    <section class="mine-note" aria-label="服务保障">
      <view class="guarantee__head">
        你的服务 我来保障
      </view>
      <view class="guarantee-grid">
        <view class="guarantee-item">
          <image class="icon" src="/static/proto/icons/i-guarantee-price-muted.svg" mode="aspectFit" />
          <b>价格透明</b>
          <span>全程无额外收费</span>
        </view>
        <view class="guarantee-item">
          <image class="icon" src="/static/proto/icons/i-guarantee-insurance-muted.svg" mode="aspectFit" />
          <b>服务保险</b>
          <span>中国人保财险承保</span>
        </view>
        <view class="guarantee-item">
          <image class="icon" src="/static/proto/icons/i-guarantee-protect-muted.svg" mode="aspectFit" />
          <b>消费保护</b>
          <span>企业消费维权站</span>
        </view>
        <view class="guarantee-item">
          <image class="icon" src="/static/proto/icons/i-heart-muted.svg" mode="aspectFit" />
          <b>售后保障</b>
          <span>24小时在线客服</span>
        </view>
      </view>
    </section>
  </view>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/app.css + c-mine.html <style>。
 * .app / .page-head / .page-head--fixed 已收敛到全局 style/app-shell.scss，此处不再重复。 */

.head-top {
  display: flex;
  align-items: center;
  gap: var(--space-md);
}

.head-avatar {
  flex: none;
  display: grid;
  place-items: center;
  width: 72px;
  height: 72px;
  overflow: hidden;
  background: var(--color-accent-mid);
  border-radius: 50%;

  .head-avatar__img {
    width: 100%;
    height: 100%;
  }
}

.head-id {
  flex: 1;
  min-width: 0;
}

.head-name {
  overflow: hidden;
  font-size: var(--text-title-xl);
  font-weight: 800;
  letter-spacing: -0.01em;
  color: var(--color-ink);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.head-level {
  display: inline-flex;
  align-items: center;
  margin-top: var(--space-2xs);
  padding: var(--space-3xs) var(--space-sm);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-accent-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-accent-mid);
  border-radius: var(--radius-pill);
}

.head-actions {
  flex: none;
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.head-icon-action {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  padding: 1px 6px;
  font-size: var(--text-2xs);
  color: var(--color-ink-2);

  .icon {
    width: var(--icon-lg);
    height: var(--icon-lg);
  }
}

/* ── 资产双卡 ── */
.asset-row {
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: var(--space-sm);
  margin: 0 var(--page-gutter) 0;
}

.asset-card {
  display: flex;
  flex-direction: column;
  height: var(--geo-asset-card-h);
  padding: var(--geo-card-pad);
  overflow: hidden;
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);

  &--coupon {
    justify-content: flex-start;
    background: var(--color-coupon-card);
  }

  &--card {
    justify-content: center;
    background: var(--color-card-green);
  }
}

.asset-line {
  display: flex;
  align-items: center;
  font-size: var(--text-md);
  color: var(--color-ink);

  b {
    margin-left: var(--space-3xs);
    font-weight: 700;
  }
}

.asset-card--card .asset-line {
  font-size: var(--text-sm);
  white-space: nowrap;
}

.asset-more {
  flex: none;
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  min-width: max-content;
  margin-left: auto;
  font-size: var(--text-sm);
  color: var(--color-muted);

  .icon {
    width: 18px;
    height: 18px;
  }
}

.coupon-strip {
  display: flex;
  align-items: center;
  gap: var(--space-2xs);
  margin-top: var(--space-xs);
  padding: var(--space-3xs);
  background: var(--color-coupon-strip);
  border-radius: var(--radius-sm);
}

.coupon-tag {
  flex: none;
  display: inline-flex;
  align-items: baseline;
  gap: 1px;
  min-width: 40px;
  height: 30px;
  padding: 0 var(--space-2xs);
  font-size: var(--text-md);
  font-weight: 800;
  color: var(--color-ink-inverse);
  background: var(--color-orange-deep);
  border-radius: var(--radius-sm);

  small {
    font-size: var(--text-2xs);
    font-weight: 600;
  }
}

.coupon-text {
  min-width: 0;
  overflow: hidden;
  font-size: var(--text-2xs);
  font-weight: 600;
  color: var(--color-alert-text);
  white-space: nowrap;
  text-overflow: ellipsis;
}

.asset-balance {
  margin-top: var(--space-xs);
  font-size: var(--text-lg);
  font-weight: 700;
  letter-spacing: 0.04em;
  color: var(--color-ink);
}

.asset-cta {
  margin-top: var(--space-xs);
}

/* ── 按钮原语（app.css .btn） ── */
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-xs);
  min-height: 36px;
  padding: 0 var(--space-md);
  font-size: var(--text-md);
  font-weight: 500;
  line-height: 1;
  color: var(--color-ink);
  background: var(--color-paper);
  border: 1px solid var(--color-rule-strong);
  border-radius: var(--radius-sm);
}

.btn--sm {
  min-height: 30px;
  padding: 0 var(--space-sm);
  font-size: var(--text-sm);
}

.btn--primary {
  font-weight: 600;
  color: var(--color-on-accent);
  background: var(--color-accent);
  border-color: var(--color-accent);
  box-shadow: var(--shadow-btn);
}

.btn--coupon {
  font-weight: 600;
  color: var(--color-ink-inverse);
  background: var(--color-orange-deep);
  border-color: transparent;
}

.btn--topup {
  font-weight: 600;
  color: var(--color-on-accent);
  white-space: nowrap;
  background: var(--color-accent);
  border-color: transparent;
}

/* 原型 c-mine.html 内联 .coupon-strip__cta 在 app.css 之后加载，padding 覆盖 .btn--sm；
 * 这里同样放到 .btn 原语之后，保持同优先级下的覆盖关系 */
.coupon-strip__cta {
  flex: none;
  min-height: 28px;
  padding: 0 var(--space-2xs);
  /* 原型 c-mine.html 内联：font-size: var(--text-2xs)（11px）。
   * 缺这条会继承 .btn--sm 的 13px，按钮宽 49（原型 43）并挤占 coupon-text。 */
  font-size: var(--text-2xs);
}

/* ── 订单卡 ── */
.order-entry {
  margin: var(--space-xs) var(--page-gutter) 0;
  padding: var(--space-sm);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.order-head {
  display: flex;
  align-items: center;
}

.order-head__title {
  flex: 1;
  font-size: var(--text-lg);
  font-weight: 700;
  /* 原型是 h2，走 base.css 的 --leading-tight（1.18）；vue 用 text 需显式对齐 */
  line-height: var(--leading-tight);
}

.order-states {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-xs);
  margin-top: var(--space-sm);
}

.order-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-2xs);
  padding: 1px 6px;
  font-size: var(--text-sm);
  color: var(--color-ink);

  .icon {
    width: 30px;
    height: 30px;
  }
}

.order-empty {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-sm);
  padding: var(--space-sm);
  background: var(--color-accent-soft-2);
  border-radius: var(--radius-sm);
}

.order-empty__art {
  flex: none;
  display: grid;
  place-items: center;
  width: 52px;
  height: 52px;

  .icon {
    width: 52px;
    height: 52px;
  }
}

.order-empty__body {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: var(--space-2xs);
  min-width: 0;
}

.order-empty__title {
  font-weight: 700;
  color: var(--color-ink);
}

.order-empty__sub {
  align-self: flex-start;
  padding: var(--space-3xs) var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-ink-2);
  background: var(--color-paper);
  border-radius: var(--radius-pill);
}

.order-empty__cta {
  flex: none;
}

/* ── 功能三栏 ── */
.fn-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 1px;
  margin: var(--space-xs) var(--page-gutter) 0;
  overflow: hidden;
  background: var(--color-rule);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.fn {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: var(--space-2xs);
  padding: var(--space-sm) 0;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-ink);
  background: var(--color-paper);

  .icon {
    width: var(--icon-md);
    height: var(--icon-md);
    color: var(--color-ink-2);
  }
}

/* ── 城市快讯 ── */
.news-card {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  height: var(--geo-news-card-h);
  margin: var(--space-xs) var(--page-gutter) 0;
  padding: 6px var(--space-md);
  background: var(--color-paper);
  border: 1px solid var(--card-border);
  border-radius: var(--radius-card);
  box-shadow: var(--shadow-card);
}

.news-title {
  flex: none;
  font-size: var(--text-lg);
  font-weight: 800;

  .em {
    font-style: normal;
    color: var(--color-accent-deep);
  }
}

.news-link {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: flex-end;
  gap: var(--space-2xs);
  min-width: 0;
  overflow: hidden;
  font-size: var(--text-sm);
  font-weight: 600;
  color: var(--color-accent-deep);
  white-space: nowrap;
}

/* ── APP 下载地址 banner ── */
.banner-card {
  position: relative;
  height: var(--geo-banner-card-h);
  margin: var(--space-xs) var(--page-gutter) 0;
  padding: var(--space-xs) var(--space-md);
  overflow: hidden;
  background: var(--color-banner-grad);
  border-radius: var(--radius-card);
}

.banner-title {
  font-size: var(--text-lg);
  font-weight: 800;
  color: var(--color-ink);

  .em {
    font-style: normal;
    color: var(--color-accent-deep);
  }
}

.banner-search {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  min-height: 32px;
  margin-top: var(--space-xs);
  padding: 0 var(--space-md);
  background: var(--color-paper);
  border: 1.5px solid var(--color-accent);
  border-radius: var(--radius-pill);

  .icon {
    width: 18px;
    height: 18px;
  }
}

.banner-url {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

.banner-art {
  position: absolute;
  right: var(--space-md);
  bottom: 0;
  width: 84px;
  height: 84px;
  opacity: 0.95;
  object-fit: cover;
  object-position: top right;
}

/* ── 服务保障背书 ── */
.mine-note {
  margin: var(--space-sm) var(--page-gutter) 0;
  text-align: center;
}

.guarantee__head {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-muted);

  &::before,
  &::after {
    content: '';
    width: 32px;
    height: 1px;
    background: var(--color-rule-strong);
  }
}

.guarantee-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: var(--space-2xs);
  margin-top: var(--space-xs);
}

.guarantee-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0;

  .icon {
    width: 18px;
    height: 18px;
    color: var(--color-muted);
  }

  b {
    font-size: var(--text-xs);
    font-weight: 600;
    color: var(--color-ink-2);
  }

  span {
    font-size: var(--text-2xs);
    letter-spacing: -0.04em;
    color: var(--color-muted);
    white-space: nowrap;
  }
}

/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：资料头下方各区块加载即错峰轻升（仅一次，按区块次序递进）。
 * 点按反馈：功能行 / 订单状态 / 资产卡 / 按钮 / 快讯按下微缩，过渡走令牌。 */
@keyframes me-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-sm));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.app > section {
  animation: me-rise var(--dur-long) var(--ease-out) both;
}

.app > section:nth-of-type(1) {
  animation-delay: 40ms;
}
.app > section:nth-of-type(2) {
  animation-delay: 90ms;
}
.app > section:nth-of-type(3) {
  animation-delay: 140ms;
}
.app > section:nth-of-type(4) {
  animation-delay: 190ms;
}
.app > section:nth-of-type(5) {
  animation-delay: 240ms;
}
.app > section:nth-of-type(6) {
  animation-delay: 290ms;
}

.head-icon-action,
.head-avatar {
  transition:
    transform var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out);

  &:hover {
    color: var(--color-accent-deep);
  }

  &:active {
    transform: scale(0.94);
  }
}

.asset-card {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out);

  &:hover {
    transform: translateY(-2px);
    box-shadow: var(--shadow-lift);
  }

  &:active {
    transform: scale(0.985);
    box-shadow: var(--shadow-lift);
  }
}

.order-state,
.fn,
.news-link {
  transition:
    transform var(--dur-micro) var(--ease-out),
    color var(--dur-micro) var(--ease-out);

  &:hover {
    color: var(--color-accent-deep);
  }

  &:active {
    transform: scale(0.94);
  }
}

.btn {
  transition:
    transform var(--dur-micro) var(--ease-out),
    box-shadow var(--dur-micro) var(--ease-out),
    outline-color var(--dur-micro) var(--ease-out);

  &:hover {
    transform: translateY(-1px);
  }

  &:focus-visible {
    outline: 2px solid var(--color-focus);
    outline-offset: 2px;
  }

  &:active {
    transform: scale(0.96);
  }

  &--primary,
  &--coupon,
  &--topup {
    &:hover {
      box-shadow: var(--shadow-btn);
    }

    &:active {
      box-shadow: var(--shadow-btn-press);
    }
  }
}
</style>
