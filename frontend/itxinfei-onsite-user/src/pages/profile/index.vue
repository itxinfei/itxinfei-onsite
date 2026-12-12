<script lang="ts" setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { uploadImage } from '@/api/common'
import { getUserInfo, updateProfile } from '@/api/login'
import { useUserStore } from '@/stores/user'
import { errorMessage } from '@/utils/error'

defineOptions({ name: 'ProfilePage' })

definePage({
  style: {
    navigationBarTitleText: '个人信息',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · C 端个人信息
 * 1:1 复刻 docs/prototypes/c-profile.html（结构 / 文案 / 素材）
 * 样式来源：c-profile.html <style>（仅 body 底色）+ app.css 共享类
 *
 * 数据与交互（08 §2.9 PUT /user/profile）：昵称自助修改 + 头像更换。
 * 头像链路：选图（30 §9.1.1）→ `POST /api/v1/common/upload/image`（08 §6.2，
 * 后端 itxinfei-onsite-catalog CommonUploadController，M1 本地磁盘）→ 随资料一起保存；
 * 无独立 `/user/avatar` 契约（30 §9.1.1 第 6 批已明确）。
 * 常驻城市、性别无 08 user 侧更新契约，维持只读展示。
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

/** 08 §2.9 用户资料；加载完成前不展示示例身份 */
const nickname = ref('')
/** 服务端已保存的昵称：用于「未修改不重复提交」判定 */
const savedNickname = ref('')
const genderText = ref('未知')
const mobile = ref('')
const realnameText = ref('—')
const loading = ref(false)
const loadError = ref(false)

/** 保存中：防连点重复提交 */
const saving = ref(false)

const GENDER_MAP = ['未知', '男', '女']

const userStore = useUserStore()

/** 当前展示的头像 URL（空串 = 无真实头像，回退文字头像） */
const avatarUrl = ref('')
/** 服务端已保存的头像 URL：用于「未修改不重复提交」判定 */
const savedAvatar = ref('')
/** 上传中：防连点重复选图 */
const uploading = ref(false)

const avatarText = computed(() => nickname.value.slice(0, 1))

/** 30 §9.1.1：自动 JPG 压缩、≤2MB（后端技术上限 5MB，见 CommonUploadController） */
const AVATAR_MAX_BYTES = 2 * 1024 * 1024
/** 与后端图片扩展名白名单一致（08 §6.2；取不到扩展名时交给后端校验） */
const AVATAR_EXT_WHITELIST = new Set(['jpg', 'jpeg', 'png', 'webp', 'gif'])

async function loadProfile() {
  if (loading.value)
    return
  loading.value = true
  loadError.value = false
  try {
    const info = await getUserInfo()
    if (!info)
      throw new Error('用户资料为空')
    nickname.value = info.nickname || ''
    savedNickname.value = info.nickname || ''
    avatarUrl.value = info.avatar || ''
    savedAvatar.value = info.avatar || ''
    genderText.value = GENDER_MAP[info.gender ?? 0] || '未知'
    mobile.value = info.mobile || ''
    // 实名状态以 realName 非空为准（O-121，第 222 批裁决）：
    // 后端二要素认证只落 real_name，不写 face_verify；face_verify 语义保留给 M2 人脸核身
    realnameText.value = info.realName ? '已认证' : '未认证'
  }
  catch (e) {
    console.error('加载个人资料失败:', e)
    nickname.value = ''
    savedNickname.value = ''
    avatarUrl.value = ''
    savedAvatar.value = ''
    genderText.value = '未知'
    mobile.value = ''
    realnameText.value = '—'
    loadError.value = true
  }
  finally {
    loading.value = false
  }
}

onLoad(loadProfile)

/** 资料是否有变化（昵称或头像），无变化不重复提交 */
function isProfileDirty() {
  return nickname.value.trim() !== savedNickname.value
    || (!!avatarUrl.value && avatarUrl.value !== savedAvatar.value)
}

/**
 * 保存资料（08 §2.9 PUT /user/profile）。
 *
 * 昵称与头像随同一次请求整体更新（30 §9.1.1）；常驻城市 / 性别无 user 侧更新契约，
 * 页面维持只读展示。
 */
async function onSave() {
  if (loading.value || loadError.value || saving.value)
    return
  const next = nickname.value.trim()
  if (next.length < 2 || next.length > 20) {
    say('昵称需 2–20 个字符')
    return
  }
  if (!isProfileDirty()) {
    say('资料未修改')
    return
  }
  saving.value = true
  try {
    await updateProfile({
      nickname: next,
      ...(avatarUrl.value && avatarUrl.value !== savedAvatar.value ? { avatar: avatarUrl.value } : {}),
    })
    savedNickname.value = next
    nickname.value = next
    if (avatarUrl.value && avatarUrl.value !== savedAvatar.value) {
      savedAvatar.value = avatarUrl.value
      // 同步「我的」页头像缓存，避免两处口径不一致
      userStore.setUserAvatar(avatarUrl.value)
    }
    say('保存成功')
  }
  catch (e) {
    console.error('保存个人资料失败:', e)
    say(errorMessage(e, '保存失败，请稍后重试'))
  }
  finally {
    saving.value = false
  }
}

/**
 * 更换头像（30 §9.1.1：入口点击头像区域，选项「从相册选择 / 拍照」，≤2MB）。
 * 选图后先上传拿 URL，不立即落库——随「保存修改」一并提交。
 */
async function onChangeAvatar() {
  if (loading.value || loadError.value || uploading.value || saving.value)
    return
  let tapIndex = -1
  try {
    const res = await uni.showActionSheet({ itemList: ['从相册选择', '拍照'], alertText: '更换头像' })
    tapIndex = res.tapIndex
  }
  catch {
    return // 用户取消
  }
  if (tapIndex !== 0 && tapIndex !== 1)
    return
  const sourceType: Array<'album' | 'camera'> = tapIndex === 0 ? ['album'] : ['camera']
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType,
    success: (res) => {
      // uni 类型为「单对象 | 数组」联合，此处归一化取第一张
      const picked = res.tempFiles
      const file = (Array.isArray(picked) ? picked[0] : picked) as unknown as UniApp.ChooseImageSuccessCallbackResultFile | undefined
      if (!file?.path)
        return
      if (file.size > AVATAR_MAX_BYTES) {
        say('图片需 ≤2MB')
        return
      }
      // H5 临时路径常无扩展名（blob:...），此时跳过本地校验交由后端白名单兜底
      const ext = file.path.split('.').pop()?.toLowerCase() || ''
      if (ext && !AVATAR_EXT_WHITELIST.has(ext)) {
        say('仅支持 JPG / PNG / WEBP / GIF')
        return
      }
      void doUploadAvatar(file.path)
    },
    fail: () => {},
  })
}

/** 上传头像到 08 §6.2 common/upload/image，成功仅暂存待保存 */
async function doUploadAvatar(tempFilePath: string) {
  uploading.value = true
  try {
    const resp = await uploadImage(tempFilePath, { hideErrorToast: true })
    if (!resp?.url)
      throw new Error('上传成功但未返回地址')
    avatarUrl.value = resp.url
    say('头像已更换，点击「保存修改」生效')
  }
  catch (e) {
    console.error('上传头像失败:', e)
    say('头像上传失败，请稍后重试')
  }
  finally {
    uploading.value = false
  }
}

// data-page 目标页 → 已存在 src/pages/ 的路由
const PAGE_MAP: Record<string, string> = {
  'c-realname.html': '/pages/realname/index',
}

function go(page: string) {
  const url = PAGE_MAP[page]
  if (url) {
    uni.navigateTo({ url })
    return
  }
  say('页面开发中')
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">个人信息</text>
    <app-page-head title="个人信息">
      <template #right>
        <view class="head-action" hover-class="press-hover" :hover-stay-time="80" @tap="onSave">
          <image class="icon" src="/static/proto/icons/i-check.svg" mode="aspectFit" />
          <text>保存</text>
        </view>
      </template>
    </app-page-head>

    <view class="page-body" aria-label="个人信息">
      <view v-if="loadError" class="card stack stack--sm" role="alert">
        <text class="sm">个人资料加载失败，请重试</text>
        <view class="btn btn--sm btn--quiet" role="button" tabindex="0" @tap="loadProfile" @keydown.enter="loadProfile" @keyup.space="loadProfile">
          <text>{{ loading ? '加载中…' : '重试' }}</text>
        </view>
      </view>
      <text v-else-if="loading" class="xs muted">个人资料加载中…</text>
      <template v-else>
        <view class="card row row--sm">
          <image v-if="avatarUrl" class="avatar avatar--lg" :src="avatarUrl" mode="aspectFill" hover-class="press-hover" :hover-stay-time="80" @tap="onChangeAvatar" />
          <text v-else class="avatar avatar--lg" hover-class="press-hover" :hover-stay-time="80" @tap="onChangeAvatar">{{ avatarText }}</text>
          <view class="spacer stack">
            <text class="strong">{{ nickname }}</text>
            <text class="xs muted">支持 JPG / PNG，≤2MB</text>
          </view>
          <view class="btn btn--sm btn--quiet" hover-class="press-hover" :hover-stay-time="80" @tap="onChangeAvatar">
            <text>{{ uploading ? '上传中…' : '更换头像' }}</text>
          </view>
        </view>

        <text class="sec-title">基本资料</text>
        <view class="card stack stack--sm">
          <view class="form-row">
            <text class="form-row__label">昵称</text>
            <input v-model="nickname" class="input" type="text" :maxlength="20">
            <text class="form-row__hint">2–20 个字符，仅在本人与技师可见姓名处展示</text>
          </view>
          <view class="form-row">
            <text class="form-row__label">性别</text>
            <input class="input" type="text" :value="genderText" readonly>
          </view>
          <view class="form-row">
            <text class="form-row__label">手机号</text>
            <input class="input num" type="tel" :value="mobile" readonly>
            <text class="form-row__hint">更换手机号需原手机号验证</text>
          </view>
          <view class="form-row">
            <text class="form-row__label">常驻城市</text>
            <input class="input" type="text" value="武汉市" readonly>
            <text class="form-row__hint">城市切换即将开放，影响可预约的商户范围</text>
          </view>
        </view>

        <text class="sec-title">账号与认证</text>
        <view class="list-group" aria-label="账号与认证">
          <view class="list-row" data-page="c-realname.html" hover-class="press-hover" :hover-stay-time="80" @tap="go('c-realname.html')">
            <text class="list-row__label">实名认证</text>
            <text class="list-row__value">{{ realnameText }}</text>
            <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
          </view>
          <view class="list-row" hover-class="press-hover" :hover-stay-time="80" @tap="say('继续填写非关键字段，需隐私审批')">
            <text class="list-row__label">关键资料修改</text>
            <text class="list-row__value">需审批</text>
            <image class="list-row__chevron icon" src="/static/proto/icons/i-chevron-right.svg" mode="aspectFit" />
          </view>
        </view>

        <text class="xs muted">关键资料（姓名 / 身份证 / 手机号）修改需走隐私审批；昵称、常驻城市可自助修改。</text>
      </template>
    </view>

    <view v-if="!loading && !loadError" class="submit-bar">
      <view class="btn btn--primary" hover-class="press-hover" :hover-stay-time="80" @tap="onSave">
        <text>{{ saving ? '保存中…' : '保存修改' }}</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style scoped lang="scss">
/* ── 动效层（design-taste-frontend 微交互口径）──
 * 入场：资料编辑内容加载即一次轻升（仅一次）。
 * 点按反馈：顶栏操作、保存按钮、设置行按下微缩，过渡走令牌。 */
@keyframes pf-rise {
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
  animation: pf-rise var(--dur-long) var(--ease-out) both;
}

.head-action,
.list-row,
/* .btn 基类与交互口径由 controls.scss 唯一承载，本页不再重复定义 */

.list-row:active {
  background-color: var(--color-paper-2);
}
</style>
