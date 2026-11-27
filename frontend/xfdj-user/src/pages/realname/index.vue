<script lang="ts" setup>
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getUserInfo } from '@/api/login'
import DemoBadge from '@/components/demo-badge.vue'
import { useTokenStore } from '@/stores/token'
import { allowGuest } from '@/utils/guest'

defineOptions({ name: 'RealnamePage' })

definePage({
  style: {
    navigationBarTitleText: '实名认证',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端实名认证
 * 1:1 复刻 docs/prototypes/c-realname.html（结构 / 文案 / 素材）
 * 样式来源：c-realname.html <style>（仅 body 底色）+ app.css 共享类
 *
 * 数据：接 08 §2.9 `GET /api/v1/user/profile` 的 realName + faceVerify。
 * 08 明确 idCardNo 不返回，故真实态不展示证件号；认证时间无对应字段，仅演示态保留原型值。
 * 姓名前端再掩一次（后端当前返回明文 realName）——展示口径不依赖后端脱敏。
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

const tokenStore = useTokenStore()

const isDemo = ref(true)
const realName = ref('')
const faceVerify = ref(0)

const verified = computed(() => !isDemo.value && faceVerify.value === 1 && !!realName.value)
/** 顶部卡是否展示「已通过实名认证」：演示态按原型固定已认证 */
const showVerified = computed(() => isDemo.value || verified.value)

/** 姓名掩码：保留首字，其余 *（不依赖后端脱敏） */
const maskedName = computed(() => {
  const n = realName.value
  if (!n)
    return ''
  return n.length <= 1 ? `${n}*` : `${n.slice(0, 1)}${'*'.repeat(n.length - 1)}`
})

const nameText = computed(() => (isDemo.value ? '王**' : maskedName.value))

async function loadProfile() {
  if (!tokenStore.hasLogin && !allowGuest())
    return
  try {
    const info = await getUserInfo()
    realName.value = info?.realName ?? ''
    faceVerify.value = info?.faceVerify ?? 0
    isDemo.value = false
  }
  catch (e) {
    console.error('加载实名状态失败：', e)
    isDemo.value = true
  }
}

onLoad(() => loadProfile())
</script>

<template>
  <view class="app">
    <text class="visually-hidden">实名认证</text>
    <app-page-head title="实名认证" />

    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例实名信息，登录后可看真实状态</text>
    </view>

    <view class="page-body" aria-label="实名认证">
      <view class="card stack stack--xs">
        <view class="row row--sm">
          <text class="strong">{{ showVerified ? '已通过实名认证' : '未完成实名认证' }}</text>
          <text class="tag" :class="showVerified ? 'tag--ok' : 'tag--warn'">{{ showVerified ? '已认证' : '未认证' }}</text>
        </view>
        <view v-if="showVerified" class="small">
          姓名
          <text class="strong">{{ nameText }}</text>
          <text v-if="isDemo"> · 证件 4201**********1234</text>
        </view>
        <view class="xs muted">
          {{ showVerified ? '实名用于合规核验与保险投保；下单前必须完成，未认证不可预约（30 §1.3）。' : '下单前必须完成实名认证。当前版本暂不支持自助认证，请联系客服人工核验。' }}
        </view>
      </view>

      <template v-if="showVerified">
        <text class="sec-title">认证信息</text>
        <view class="list-group" aria-label="认证信息明细">
          <view class="list-row list-row--static">
            <text class="list-row__label">认证方式</text>
            <text class="list-row__value">人脸核验</text>
          </view>
          <view v-if="isDemo" class="list-row list-row--static">
            <text class="list-row__label">认证时间</text>
            <text class="list-row__value num">2026-10-08 09:31</text>
          </view>
          <view class="list-row list-row--static">
            <text class="list-row__label">有效期</text>
            <text class="list-row__value">长期有效</text>
          </view>
        </view>
      </template>

      <text class="sec-title">隐私说明</text>
      <view class="card stack stack--xs">
        <view class="small">
          身份证信息仅用于实名核验与保险投保，不做营销用途；存储与传输全程加密。
        </view>
        <view class="btn btn--sm btn--quiet" hover-class="press-hover" :hover-stay-time="80" @tap="say('查看《个人信息处理规则》全文（即将开放）')">
          <text>查看处理规则</text>
        </view>
      </view>
    </view>

    <view class="submit-bar">
      <view class="btn btn--quiet" hover-class="press-hover" :hover-stay-time="80" @tap="say('转人工客服处理认证异常')">
        <text>联系客服</text>
      </view>
      <view
        v-if="showVerified"
        class="btn btn--primary"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="say('重新认证需客服人工发起')"
      >
        <text>重新认证</text>
      </view>
      <view v-else class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="say('转人工客服完成实名核验')">
        <text>联系客服认证</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：认证信息与底部操作加载即错峰轻升（仅一次）。
 * 点按反馈：按钮按下微缩，过渡走令牌。 */
@keyframes rn-rise {
  from {
    opacity: 0;
    transform: translateY(var(--space-xs));
  }

  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.page-body {
  animation: rn-rise var(--dur-long) var(--ease-out) both;
}

.submit-bar {
  animation: rn-rise var(--dur-long) var(--ease-out) 90ms both;
}

/* 交互口径（hover/active/focus/过渡）已上收 controls.scss，本页只保留私有修饰 */
.btn {
  &--primary:active {
    box-shadow: var(--shadow-btn-press);
  }
}
</style>
