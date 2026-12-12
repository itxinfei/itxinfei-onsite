<script setup lang="ts">
/**
 * 商户登录页（原型 m-login.html）：居中宽版卡片 · 品牌头 · 账号密码 · 记住账号/忘记密码 · 底部申请入驻。
 *
 * 页面只留登录流程与「记住账号」的本地记忆；入驻申请弹窗（字段多、校验多）拆进
 * _components/register-dialog.vue，提交后的接口与提示留在页面。
 *
 * 表单内部节点的样式用 .login-page 命名空间类的全局写法（原 scoped :deep 对
 * el-form-item 的 label 并不总能落到，且项目口径禁新增穿透），不再新增 :deep()。
 */
defineOptions({ name: 'LoginPage' })

import { onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import AppIcon from '@/components/AppIcon.vue'
import logoMark from '@/assets/brand/logo-mark-mint-40.png'
import { merchantLogin, merchantRegister } from '@/api/merchant'
import type { IMerchantRegisterReq, IMerchantRegisterResp } from '@/api/merchant'
import { useAuthStore } from '@/store/auth'
import { setToken } from '@/utils/request'
import MerchantRegisterDialog from './_components/register-dialog.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

/* 记住账号：纯前端本地记忆（无接口），勾选后仅保存手机号 */
const REMEMBER_KEY = 'itxinfei-onsite:merchant:remembered-mobile'

const formRef = ref<FormInstance>()
const loading = ref(false)
const remember = ref(true)

const form = reactive({
  mobile: '',
  password: '',
})

onMounted(() => {
  const saved = localStorage.getItem(REMEMBER_KEY)
  if (saved) {
    form.mobile = saved
    remember.value = true
  }
})

const rules: FormRules = {
  mobile: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码至少 6 位', trigger: 'blur' },
  ],
}

async function handleLogin() {
  if (!formRef.value)
    return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid)
    return

  loading.value = true
  try {
    const resp = await merchantLogin({ mobile: form.mobile, password: form.password })
    if (remember.value)
      localStorage.setItem(REMEMBER_KEY, form.mobile)
    else
      localStorage.removeItem(REMEMBER_KEY)
    setToken(resp.token)
    authStore.setSession(resp)
    ElMessage.success('登录成功')
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.replace(redirect)
  }
  catch {
    // 错误提示已由 request 拦截器统一弹出，此处仅终止流程
  }
  finally {
    loading.value = false
  }
}

function handleForgot() {
  ElMessage.info('忘记密码请联系平台运营重置')
}

/* ---------- 入驻申请（08 §4.1 POST /register） ---------- */
const registerVisible = ref(false)
const registerLoading = ref(false)

function openRegister() {
  registerVisible.value = true
}

async function submitRegister(payload: IMerchantRegisterReq) {
  registerLoading.value = true
  try {
    const resp: IMerchantRegisterResp = await merchantRegister(payload)
    ElMessage.success(`入驻申请已提交（申请单 ${resp.merchantId}），请等待运营审核`)
    registerVisible.value = false
  }
  catch {
    // 错误已由拦截器提示
  }
  finally {
    registerLoading.value = false
  }
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-brand">
        <img class="login-brand__logo" :src="logoMark" alt="心飞到家">
        <div class="login-brand__text">
          <p class="login-brand__name">心飞到家</p>
          <p class="login-brand__sub">商户管理后台</p>
        </div>
      </div>
      <h1 class="login-title">商户登录</h1>
      <p class="login-sub">使用账号密码登录后台，管理订单、技师与经营数据</p>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        size="large"
        label-position="top"
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item label="账号" prop="mobile">
          <el-input v-model="form.mobile" placeholder="手机号或商户账号" autocomplete="username" clearable>
            <template #prefix>
              <AppIcon name="i-phone" :size="16" aria-hidden="true" />
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入登录密码"
            show-password
            autocomplete="current-password"
          >
            <template #prefix>
              <AppIcon name="i-lock" :size="16" aria-hidden="true" />
            </template>
          </el-input>
        </el-form-item>
        <div class="login-actions">
          <label class="login-check">
            <input v-model="remember" type="checkbox">
            记住账号
          </label>
          <a class="login-forgot" @click="handleForgot">忘记密码？</a>
        </div>
        <el-button
          type="primary"
          class="login-submit"
          :loading="loading"
          @click="handleLogin"
        >
          登 录
        </el-button>
      </el-form>

      <p class="login-foot">
        还没有商户账号？<a class="login-foot__link" @click="openRegister">申请入驻</a>
      </p>
    </div>

    <MerchantRegisterDialog
      v-model:model-value="registerVisible"
      :submitting="registerLoading"
      @submit="submitRegister"
    />
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: var(--space-2xl) var(--space-lg);
  background: var(--color-login-bg);
  background-image: var(--color-login-grad);
}

.login-card {
  width: 100%;
  max-width: 420px;
  padding: var(--space-xl) var(--space-xl) var(--space-lg);
  border: 1px solid var(--color-rule);
  border-radius: var(--radius-lg);
  background: var(--color-paper);
  box-shadow: var(--shadow-lift);
}

.login-brand {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.login-brand__logo {
  display: block;
  width: 44px;
  height: 44px;
  border-radius: var(--radius-sm);
}

.login-brand__name {
  margin: 0;
  font-size: var(--text-xl);
  font-weight: 600;
  line-height: var(--leading-body);
  color: var(--color-ink);
}

.login-brand__sub {
  margin: 0;
  font-size: var(--text-xs);
  line-height: var(--leading-body);
  color: var(--color-muted);
}

.login-title {
  margin: var(--space-lg) 0 0;
  font-size: var(--text-2xl);
  font-weight: 600;
  line-height: var(--leading-tight);
  color: var(--color-ink);
}

.login-sub {
  margin: var(--space-2xs) 0 0;
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-muted);
}

.login-form {
  margin-top: var(--space-lg);
}

.login-actions {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  margin-top: var(--space-2xs);
  margin-bottom: var(--space-xs);
  line-height: var(--leading-body);
}

.login-check {
  display: inline-flex;
  align-items: center;
  gap: var(--space-2xs);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
  cursor: pointer;
}

.login-check input {
  width: 15px;
  height: 15px;
  margin: 0;
  accent-color: var(--color-accent);
}

.login-forgot {
  margin-left: auto;
  font-size: var(--text-sm);
  color: var(--color-accent-deep);
  cursor: pointer;
  text-decoration: none;
}

.login-forgot:hover {
  text-decoration: underline;
}

.login-submit {
  width: 100%;
  min-height: 42px;
  margin-top: var(--space-xs);
}

.login-foot {
  margin-top: var(--space-lg);
  padding-top: var(--space-md);
  border-top: 1px solid var(--color-rule);
  text-align: center;
  font-size: var(--text-xs);
  line-height: var(--leading-body);
  color: var(--color-muted);
}

.login-foot__link {
  color: var(--color-accent-deep);
  cursor: pointer;
  text-decoration: none;
}

.login-foot__link:hover {
  text-decoration: underline;
}
</style>

<style>
/* el-form-item 的 label/间距由 element-plus 内部节点渲染，scoped :deep 不稳；
 * 这里用 .login-page 命名空间类的全局写法接管（与项目既有做法一致，不新增穿透）。 */
.login-page .login-form .el-form-item {
  margin-bottom: var(--space-md);
}

.login-page .login-form .el-form-item__label {
  margin-bottom: var(--space-2xs);
  font-size: var(--text-sm);
  font-weight: 500;
  line-height: var(--leading-tight);
  color: var(--color-ink-2);
}
</style>
