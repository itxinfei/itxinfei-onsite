<script setup lang="ts">
defineOptions({ name: 'LoginPage' })

import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, type FormInstance, type FormRules } from 'element-plus'
import AppIcon from '@/components/AppIcon.vue'
import logoMark from '@/assets/brand/logo-mark-mint-40.png'
import { merchantLogin, merchantRegister } from '@/api/merchant'
import type { IMerchantRegisterReq, IMerchantRegisterResp } from '@/api/merchant'
import { useAuthStore } from '@/store/auth'
import { setToken } from '@/utils/request'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const formRef = ref<FormInstance>()
const loading = ref(false)

const form = reactive({
  mobile: '',
  password: '',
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

/* ---------- 入驻申请（08 §4.1 POST /register） ---------- */
const registerVisible = ref(false)
const registerLoading = ref(false)
const registerFormRef = ref<FormInstance>()
const registerForm = reactive({
  merchantType: 1 as number,
  name: '',
  contactPhone: '',
  idCard: '',
  businessLicense: '',
  cityId: undefined as number | undefined,
  address: '',
  longitude: undefined as number | undefined,
  latitude: undefined as number | undefined,
  intro: '',
})

const registerRules: FormRules = {
  merchantType: [{ required: true, message: '请选择商户类型', trigger: 'change' }],
  name: [{ required: true, message: '请输入商户名称', trigger: 'blur' }],
  contactPhone: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  idCard: [
    { required: true, message: '请输入身份证号', trigger: 'blur' },
    { pattern: /^[1-9]\d{16}[\dXx]$/, message: '身份证号格式不正确', trigger: 'blur' },
  ],
  cityId: [{ required: true, message: '请输入城市 ID', trigger: 'blur' }],
  address: [{ required: true, message: '请输入经营地址', trigger: 'blur' }],
  longitude: [{ required: true, message: '请输入经度', trigger: 'blur' }],
  latitude: [{ required: true, message: '请输入纬度', trigger: 'blur' }],
}

function openRegister() {
  Object.assign(registerForm, {
    merchantType: 1,
    name: '',
    contactPhone: '',
    idCard: '',
    businessLicense: '',
    cityId: undefined,
    address: '',
    longitude: undefined,
    latitude: undefined,
    intro: '',
  })
  registerVisible.value = true
}

async function submitRegister() {
  await registerFormRef.value?.validate()
  registerLoading.value = true
  try {
    const payload: IMerchantRegisterReq = {
      merchantType: registerForm.merchantType,
      name: registerForm.name,
      contactPhone: registerForm.contactPhone,
      idCard: registerForm.idCard,
      ...(registerForm.businessLicense ? { businessLicense: registerForm.businessLicense } : {}),
      cityId: registerForm.cityId!,
      address: registerForm.address,
      longitude: registerForm.longitude!,
      latitude: registerForm.latitude!,
      ...(registerForm.intro ? { intro: registerForm.intro } : {}),
    }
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
    <el-card class="login-card" shadow="always">
      <div class="login-brand">
        <img class="login-brand__logo" :src="logoMark" alt="心飞到家">
        <h1 class="login-brand__title">心飞到家 · 商户后台</h1>
      </div>
      <p class="login-tip">请使用商户子账号登录</p>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        size="large"
        @keyup.enter="handleLogin"
      >
        <el-form-item prop="mobile">
          <el-input v-model="form.mobile" placeholder="手机号" clearable>
            <template #prefix><AppIcon name="i-phone" :size="16" aria-hidden="true" /></template>
          </el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="密码"
            show-password
          >
            <template #prefix><AppIcon name="i-lock" :size="16" aria-hidden="true" /></template>
          </el-input>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            class="login-submit"
            :loading="loading"
            @click="handleLogin"
          >
            登录
          </el-button>
        </el-form-item>
      </el-form>

      <el-divider>或</el-divider>
      <el-button class="register-link" @click="openRegister">
        申请入驻
      </el-button>
    </el-card>

    <!-- 入驻申请弹窗（08 §4.1） -->
    <el-dialog v-model="registerVisible" title="商户入驻申请" width="560px">
      <el-alert
        type="info"
        :closable="false"
        show-icon
        title="提交后进入待审核状态，运营通过后即可用申请手机号登录。"
        style="margin-bottom: var(--space-md)"
      />
      <el-form
        ref="registerFormRef"
        :model="registerForm"
        :rules="registerRules"
        label-width="90px"
      >
        <el-form-item label="商户类型" prop="merchantType">
          <el-radio-group v-model="registerForm.merchantType">
            <el-radio-button :value="1">
              个体
            </el-radio-button>
            <el-radio-button :value="2">
              企业
            </el-radio-button>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="商户名称" prop="name">
          <el-input v-model="registerForm.name" placeholder="商户/门店名称" />
        </el-form-item>
        <el-form-item label="联系电话" prop="contactPhone">
          <el-input v-model="registerForm.contactPhone" placeholder="11 位手机号" maxlength="11" />
        </el-form-item>
        <el-form-item label="身份证号" prop="idCard">
          <el-input v-model="registerForm.idCard" placeholder="18 位身份证号" maxlength="18" />
        </el-form-item>
        <el-form-item label="营业执照">
          <el-input v-model="registerForm.businessLicense" placeholder="企业商户填写（可选）" />
        </el-form-item>
        <el-form-item label="城市 ID" prop="cityId">
          <el-input-number v-model="registerForm.cityId" :min="1" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="经营地址" prop="address">
          <el-input v-model="registerForm.address" type="textarea" :rows="2" placeholder="详细经营地址" />
        </el-form-item>
        <el-form-item label="经度" prop="longitude">
          <el-input-number v-model="registerForm.longitude" :precision="6" :step="0.0001" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="纬度" prop="latitude">
          <el-input-number v-model="registerForm.latitude" :precision="6" :step="0.0001" controls-position="right" style="width: 100%" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="registerForm.intro" type="textarea" :rows="2" placeholder="商户简介（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="registerVisible = false">
          取消
        </el-button>
        <el-button type="primary" :loading="registerLoading" @click="submitRegister">
          提交申请
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-login-bg);
  background-image: var(--color-login-grad);
}

.login-card {
  width: 400px;
  max-width: calc(100vw - var(--space-lg));
  border-radius: var(--radius-lg);
  padding: var(--space-xl) var(--space-xl) var(--space-lg);
}

.login-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: var(--space-xs);
}

.login-brand__logo {
  display: block;
  width: var(--space-2xl);
  height: var(--space-2xl);
}

.login-brand__title {
  margin: 0;
  font-size: var(--text-title-xl);
  font-weight: 700;
  color: var(--color-ink);
}

.login-tip {
  margin: var(--space-2xs) 0 var(--space-lg);
  text-align: center;
  font-size: var(--text-sm);
  color: var(--color-muted);
}

.login-submit {
  width: 100%;
}

.register-link {
  width: 100%;
}
</style>
