<script setup lang="ts">
defineOptions({ name: 'LoginIndex' })
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import { adminLogin } from '@/api/admin'
import { setToken } from '@/utils/request'
import { useAuthStore } from '@/store/auth'

const router = useRouter()
const route = useRoute()
const authStore = useAuthStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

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
</script>

<template>
  <div class="login-page">
    <el-card class="login-page__card">
      <h1 class="login-page__title">
        心飞到家 · 运营后台
      </h1>
      <p class="login-page__subtitle">
        运营管理系统登录
      </p>
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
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
            placeholder="请输入密码"
            size="large"
            show-password
            autocomplete="current-password"
          />
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            size="large"
            class="login-page__submit"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  align-items: center;
  justify-content: center;
  background: var(--color-sider-bg);
}

.login-page__card {
  width: 400px;
  padding: 20px 12px;
}

.login-page__title {
  margin: 0 0 4px;
  font-size: 22px;
  text-align: center;
  color: var(--el-text-color-primary);
}

.login-page__subtitle {
  margin: 0 0 24px;
  font-size: 14px;
  text-align: center;
  color: var(--el-text-color-secondary);
}

.login-page__submit {
  width: 100%;
}
</style>