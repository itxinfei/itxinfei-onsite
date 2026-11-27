<script lang="ts" setup>
import { onLoad } from '@dcloudio/uni-app'
import { computed, ref } from 'vue'
import { getUserInfo, realName } from '@/api/login'
import DemoBadge from '@/components/demo-badge.vue'
import SkeletonList from '@/components/skeleton-list.vue'
import { useTokenStore } from '@/stores/token'
import { errorMessage } from '@/utils/error'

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
 * 样式来源：c-realname.html <style>（仅 body 底色）+ app.css / controls.scss 共享类
 *
 * 数据口径（O-121，2026-11-27 第 222 批裁决）：
 * - 已实名 = realName 非空。后端 POST /user/auth/real-name 只落 user.real_name / id_card_no，
 *   不写 face_verify；且 08 无 C 端 face-verify 契约，故状态判定不依赖 faceVerify。
 *   face_verify 语义保留给 M2 人脸核身穿析（07 列注释）。
 * - 认证方式按实际能力标注：M1 = 二要素核验；演示态维持原型「人脸核验」。
 * - 08 §2.9 明确 idCardNo 不返回，真实态不展示证件号；认证时间无对应字段，仅演示态保留原型值。
 * - 姓名前端再掩一次（后端当前返回明文 realName）——展示口径不依赖后端脱敏。
 *
 * UI 口径：30 §1.3.1 第 3 步给出未认证表单流程（输入姓名 → 输入身份证号 → 核验）；
 * 原型 c-realname.html 只画「已通过」终态，未认证态由本批按手册补齐。
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

const tokenStore = useTokenStore()

/** 演示态：未登录时直接展示原型示例，不发请求（数据层不做任何鉴权绕过） */
const isDemo = ref(true)
const loading = ref(false)
const loadError = ref('')
const realNameValue = ref('')
/** 人脸核身状态：M1 恒为 0（M2 通道接入后才有值），此处仅保留读取 */
const faceVerify = ref(0)

/** 已实名判定：真实态以 realName 非空为准（O-121） */
const verified = computed(() => !isDemo.value && !!realNameValue.value)
/** 顶部卡是否展示「已通过实名认证」：演示态按原型固定已认证 */
const showVerified = computed(() => isDemo.value || verified.value)

/** 认证方式：真实态按 M1 实际能力标注，演示态维持原型值 */
const verifyWayText = computed(() => (isDemo.value ? '人脸核验' : '二要素核验'))

/** 姓名掩码：保留首字，其余 *（不依赖后端脱敏） */
const maskedName = computed(() => {
  const n = realNameValue.value
  if (!n)
    return ''
  return n.length <= 1 ? `${n}*` : `${n.slice(0, 1)}${'*'.repeat(n.length - 1)}`
})

const nameText = computed(() => (isDemo.value ? '王**' : maskedName.value))

/** 未认证表单 */
const formName = ref('')
const formIdCard = ref('')
/** 提交中：防连点重复提交 */
const submitting = ref(false)

/** 身份证号格式与后端 RealNameReq 正则保持一致（^\d{17}[\dXx]$） */
const ID_CARD_PATTERN = /^\d{17}[\dX]$/i

function validateForm(): string {
  const name = formName.value.trim()
  if (!name)
    return '请填写姓名'
  if (name.length > 20)
    return '姓名不能超过 20 个字符'
  const idCard = formIdCard.value.trim()
  if (!idCard)
    return '请填写身份证号'
  if (!ID_CARD_PATTERN.test(idCard))
    return '身份证号格式不正确'
  return ''
}

async function onSubmit() {
  if (submitting.value)
    return
  const invalid = validateForm()
  if (invalid) {
    say(invalid)
    return
  }
  submitting.value = true
  try {
    await realName({ realName: formName.value.trim(), idCardNo: formIdCard.value.trim().toUpperCase() })
    say('实名认证成功')
    // 成功后重新拉取资料，切换到真实已认证态
    await loadProfile()
  }
  catch (e) {
    console.error('实名认证失败：', e)
    say(errorMessage(e, '认证失败，请稍后重试'))
  }
  finally {
    submitting.value = false
  }
}

async function loadProfile() {
  loading.value = true
  loadError.value = ''
  try {
    const info = await getUserInfo()
    realNameValue.value = info?.realName ?? ''
    faceVerify.value = info?.faceVerify ?? 0
    isDemo.value = false
  }
  catch (e) {
    console.error('加载实名状态失败：', e)
    loadError.value = '加载失败，请稍后重试'
  }
  finally {
    loading.value = false
  }
}

onLoad(() => {
  // 未登录：不发请求，直接展示原型（避免受保护接口 401 后误判成错误态）
  if (!tokenStore.hasLogin) {
    isDemo.value = true
    return
  }
  void loadProfile()
})
</script>

<template>
  <view class="app">
    <text class="visually-hidden">实名认证</text>
    <app-page-head title="实名认证" />

    <view v-if="isDemo" class="demo-bar">
      <DemoBadge />
      <text class="demo-bar__tip">当前展示原型示例实名信息，登录后可看真实状态</text>
    </view>

    <!-- 加载态 -->
    <view v-if="loading" class="page-body" aria-label="实名认证" aria-busy="true">
      <SkeletonList :rows="2" :cover="false" />
    </view>

    <!-- 错误态 -->
    <view v-else-if="loadError" class="page-body" aria-label="实名认证">
      <view class="card stack stack--xs">
        <view class="error-box" role="alert">
          {{ loadError }}
        </view>
        <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="loadProfile">
          <text>重新加载</text>
        </view>
      </view>
    </view>

    <view v-else class="page-body" aria-label="实名认证">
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
          {{ showVerified ? '实名用于合规核验与保险投保；下单前必须完成，未认证不可预约（30 §1.3）。' : '下单前必须完成实名认证。填写姓名与身份证号即可完成二要素核验。' }}
        </view>
      </view>

      <template v-if="showVerified">
        <text class="sec-title">认证信息</text>
        <view class="list-group" aria-label="认证信息明细">
          <view class="list-row list-row--static">
            <text class="list-row__label">认证方式</text>
            <text class="list-row__value">{{ verifyWayText }}</text>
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
        <text v-if="!isDemo" class="xs muted">M2 将接入人脸核身穿析补强认证（30 §1.3.1 第三步）。</text>
      </template>

      <!-- 未认证：二要素表单（30 §1.3.1 第 3 步） -->
      <template v-else>
        <text class="sec-title">填写认证信息</text>
        <view class="card stack stack--sm">
          <view class="form-row">
            <text class="form-row__label">姓名</text>
            <input v-model="formName" class="input" type="text" placeholder="请输入本人真实姓名" :maxlength="20">
          </view>
          <view class="form-row">
            <text class="form-row__label">身份证号</text>
            <input v-model="formIdCard" class="input" type="text" placeholder="请输入 18 位身份证号" :maxlength="18">
            <text class="form-row__hint">与身份证保持一致，仅用于实名核验，加密存储</text>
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

    <view v-if="!loading && !loadError" class="submit-bar">
      <view v-if="showVerified" class="btn btn--quiet" hover-class="press-hover" :hover-stay-time="80" @tap="say('转人工客服处理认证异常')">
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
      <template v-else>
        <view class="btn btn--quiet" hover-class="press-hover" :hover-stay-time="80" @tap="say('转人工客服协助完成实名认证')">
          <text>联系客服</text>
        </view>
        <!-- 防连点由 submitting 拦截；不新造 disabled 修饰类（共享层无此令牌） -->
        <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="onSubmit">
          <text>{{ submitting ? '提交中…' : '提交认证' }}</text>
        </view>
      </template>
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
