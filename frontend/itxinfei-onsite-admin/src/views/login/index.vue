<script setup lang="ts">
defineOptions({ name: 'LoginIndex' })

import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { adminLogin } from '@/api/admin'
import { setToken } from '@/utils/request'
import { useAuthStore } from '@/store/auth'
import logoMark from '@/assets/brand/logo-mark-mint-40.png'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

/* 登录方式：M1 仅账号密码登录可用，其余入口为原型占位（不发明通道） */
const loginTab = ref<'pwd' | 'sms' | 'wecom'>('pwd')

const formRef = ref<FormInstance>()
const loading = ref(false)
const autoLogin = ref(true)

const form = reactive({
  username: '',
  password: '',
})

const rules: FormRules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
}

async function handleLogin() {
  const valid = await formRef.value?.validate().catch(() => false)
  if (!valid)
    return
  loading.value = true
  try {
    const resp = await adminLogin({ username: form.username, password: form.password })
    setToken(resp.token)
    await authStore.init()
    ElMessage.success(`欢迎回来，${resp.realName || resp.username}`)
    const redirect = (route.query.redirect as string) || '/dashboard'
    router.replace(redirect)
  }
  finally {
    loading.value = false
  }
}

function handleForgot() {
  ElMessage.info('忘记密码请联系运营主管重置（需双人复核）')
}
</script>

<template>
  <div class="login-page">
    <div class="login-card">
      <div class="login-brand">
        <img class="login-brand__logo" :src="logoMark" alt="心飞到家">
        <div class="login-brand__text">
          <h1 class="login-brand__title">心飞到家 · 运营后台</h1>
          <p class="login-brand__sub">平台运营中台 · 统一登录</p>
        </div>
      </div>

      <div class="login-tabs" role="tablist" aria-label="登录方式">
        <button
          type="button"
          role="tab"
          class="login-tab"
          :class="{ 'login-tab--active': loginTab === 'pwd' }"
          :aria-selected="loginTab === 'pwd'"
          @click="loginTab = 'pwd'"
        >
          账号密码登录
        </button>
        <button
          type="button"
          role="tab"
          class="login-tab"
          :class="{ 'login-tab--active': loginTab === 'sms' }"
          :aria-selected="loginTab === 'sms'"
          @click="loginTab = 'sms'"
        >
          手机号登录
        </button>
        <button
          type="button"
          role="tab"
          class="login-tab"
          :class="{ 'login-tab--active': loginTab === 'wecom' }"
          :aria-selected="loginTab === 'wecom'"
          @click="loginTab = 'wecom'"
        >
          企业微信扫码
        </button>
      </div>

      <el-form
        v-if="loginTab === 'pwd'"
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        class="login-form"
        @keyup.enter="handleLogin"
      >
        <el-form-item label="账号" prop="username">
          <el-input
            v-model="form.username"
            placeholder="请输入运营账号"
            size="large"
            autocomplete="username"
          />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入登录密码"
            size="large"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>
        <div class="login-row">
          <label class="login-check">
            <input v-model="autoLogin" type="checkbox">
            7 天内自动登录
          </label>
          <a class="login-link" @click="handleForgot">忘记密码？</a>
        </div>
        <el-button
          type="primary"
          size="large"
          class="login-submit"
          :loading="loading"
          @click="handleLogin"
        >
          登 录
        </el-button>
        <p class="login-notice">安全提示：连续 3 次密码错误将强制图形验证码，并锁定账号 5 分钟</p>
      </el-form>
      <p v-else class="login-tip">
        {{ loginTab === 'sms' ? '手机号登录暂未开放，请使用账号密码登录' : '企业微信扫码暂未开放，请使用账号密码登录' }}
      </p>

      <div class="login-foot">
        <span>©2026 itxinfei-onsite</span>
        <span>版本 v1.0 · 运营中台</span>
      </div>
    </div>
  </div>
</template>

<style scoped>
/* 对齐原型 o-login.html：居中宽版卡片 · 品牌头 · 三登录方式 tabs · 安全提示 · 页脚 */
.login-page {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: var(--space-2xl) var(--space-lg);
  background: var(--color-login-bg);
}

.login-card {
  width: 100%;
  max-width: 440px;
  padding: var(--space-2xl) var(--space-xl) var(--space-xl);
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

.login-brand__title {
  margin: 0;
  font-size: var(--text-xl);
  font-weight: 600;
  line-height: var(--leading-tight);
  letter-spacing: 0.02em;
  color: var(--color-ink);
}

.login-brand__sub {
  margin: 0;
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-muted);
}

.login-tabs {
  display: flex;
  gap: var(--space-2xs);
  margin-top: var(--space-lg);
  padding: 3px;
  border-radius: var(--radius-pill);
  background: var(--color-paper-3);
}

.login-tab {
  flex: 1;
  min-height: 34px;
  border: 0;
  border-radius: var(--radius-pill);
  background: transparent;
  color: var(--color-ink-2);
  font: inherit;
  font-size: var(--text-sm);
  font-weight: 500;
  white-space: nowrap;
  cursor: pointer;
  transition: background-color var(--dur-micro) var(--ease-out), color var(--dur-micro) var(--ease-out);
}

.login-tab--active {
  background: var(--color-paper);
  color: var(--color-accent-ink);
  font-weight: 600;
  box-shadow: var(--shadow-card);
}

.login-form {
  margin-top: var(--space-md);
}

.login-form :deep(.el-form-item) {
  margin-bottom: var(--space-md);
}

.login-form :deep(.el-form-item__label) {
  margin-bottom: var(--space-2xs);
  font-size: var(--text-sm);
  font-weight: 500;
  line-height: var(--leading-tight);
  color: var(--color-ink-2);
}

.login-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: var(--space-sm);
  font-size: var(--text-sm);
  line-height: var(--leading-body);
  color: var(--color-ink-2);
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

.login-link {
  color: var(--color-accent-deep);
  cursor: pointer;
  text-decoration: none;
}

.login-link:hover {
  text-decoration: underline;
}

.login-submit {
  width: 100%;
  min-height: 42px;
  margin-top: var(--space-lg);
  font-size: var(--text-md);
}

.login-notice {
  margin: var(--space-md) 0 0;
  padding: var(--space-xs) var(--space-sm);
  border: 1px dashed var(--color-rule-strong);
  border-radius: var(--radius-xs);
  font-size: var(--text-2xs);
  line-height: var(--leading-body);
  color: var(--color-muted);
  text-align: center;
}

.login-tip {
  margin: var(--space-lg) 0;
  font-size: var(--text-sm);
  color: var(--color-muted);
  text-align: center;
}

.login-foot {
  display: flex;
  justify-content: space-between;
  margin-top: var(--space-lg);
  padding-top: var(--space-md);
  border-top: 1px solid var(--color-rule);
  font-size: var(--text-2xs);
  line-height: var(--leading-body);
  color: var(--color-muted);
}
</style>
