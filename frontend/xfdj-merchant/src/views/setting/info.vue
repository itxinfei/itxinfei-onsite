<script setup lang="ts">
defineOptions({ name: 'SettingInfoPage' })

import { onMounted, onUnmounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { FormInstance, FormRules } from 'element-plus'
import { getMerchantInfo, updateMerchantInfo } from '@/api/merchant'
import type { IMerchantInfoResp } from '@/api/merchant'
import LoadError from '@/components/load-error.vue'
import { enumLabel, formatTime, MERCHANT_STATUS_MAP, MERCHANT_TYPE_MAP } from '@/utils/format'
import { useAuthStore } from '@/store/auth'

const authStore = useAuthStore()
const compactLayout = window.matchMedia('(max-width: 620px)')
const descriptionColumns = ref(compactLayout.matches ? 1 : 3)

function syncDescriptionColumns(event: MediaQueryListEvent) {
  descriptionColumns.value = event.matches ? 1 : 3
}

compactLayout.addEventListener('change', syncDescriptionColumns)
onUnmounted(() => compactLayout.removeEventListener('change', syncDescriptionColumns))

const loading = ref(false)
const loadError = ref(false)
const editing = ref(false)
const submitting = ref(false)
const info = ref<IMerchantInfoResp | null>(null)
const formRef = ref<FormInstance>()
let infoRequestSeq = 0

const form = reactive({
  merchantName: '',
  logo: '',
  contactName: '',
  mobile: '',
  province: '',
  district: '',
  address: '',
  longitude: 0,
  latitude: 0,
  intro: '',
  businessHours: '',
})

const rules: FormRules = {
  merchantName: [{ required: true, message: '请输入商户名称', trigger: 'blur' }],
  contactName: [{ required: true, message: '请输入联系人姓名', trigger: 'blur' }],
  mobile: [
    { required: true, message: '请输入联系电话', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' },
  ],
  address: [{ required: true, message: '请输入详细地址', trigger: 'blur' }],
}

async function loadInfo() {
  const seq = ++infoRequestSeq
  loading.value = true
  loadError.value = false
  editing.value = false
  info.value = null
  try {
    const data = await getMerchantInfo()
    if (seq !== infoRequestSeq)
      return
    info.value = data
    syncForm()
  }
  catch {
    if (seq === infoRequestSeq)
      loadError.value = true
  }
  finally {
    if (seq === infoRequestSeq)
      loading.value = false
  }
}

function syncForm() {
  if (!info.value)
    return
  form.merchantName = info.value.merchantName
  form.logo = info.value.logo
  form.contactName = info.value.contactName
  form.mobile = info.value.mobile
  form.province = info.value.province
  form.district = info.value.district
  form.address = info.value.address
  form.longitude = info.value.longitude
  form.latitude = info.value.latitude
  form.intro = info.value.intro
  form.businessHours = info.value.businessHours
}

function startEdit() {
  syncForm()
  editing.value = true
}

function cancelEdit() {
  editing.value = false
}

async function saveForm() {
  if (submitting.value || loading.value || loadError.value || !editing.value || !info.value)
    return
  await formRef.value?.validate()
  submitting.value = true
  try {
    await updateMerchantInfo({
      merchantName: form.merchantName,
      logo: form.logo || undefined,
      contactName: form.contactName,
      mobile: form.mobile,
      province: form.province || undefined,
      district: form.district || undefined,
      address: form.address,
      longitude: form.longitude || undefined,
      latitude: form.latitude || undefined,
      intro: form.intro || undefined,
      businessHours: form.businessHours || undefined,
    })
    ElMessage.success('商户信息已更新')
    editing.value = false
    await loadInfo()
    // 同步刷新 authStore 中的商户名
    authStore.loadMerchantInfo()
  }
  finally {
    submitting.value = false
  }
}

function statusTagType(status: number) {
  if (status === 1)
    return 'success'
  if (status === 2)
    return 'danger'
  return 'warning'
}

onMounted(loadInfo)
</script>

<template>
  <div v-loading="loading">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>商户信息</span>
          <div v-if="!editing && info">
            <el-button type="primary" @click="startEdit">
              编辑信息
            </el-button>
          </div>
          <div v-else-if="editing && info">
            <el-button :disabled="submitting" @click="cancelEdit">
              取消
            </el-button>
            <el-button type="primary" :loading="submitting" :disabled="submitting" @click="saveForm">
              保存
            </el-button>
          </div>
        </div>
      </template>

      <LoadError
        v-if="loadError"
        message="商户资料加载失败，请检查网络后重试。"
        retry-label="重新加载商户资料"
        :loading="loading"
        @retry="loadInfo"
      />

      <template v-else-if="info">
        <!-- 查看模式 -->
        <template v-if="!editing">
          <el-descriptions :column="descriptionColumns" border class="merchant-descriptions">
            <el-descriptions-item label="商户名称">
              {{ info.merchantName }}
            </el-descriptions-item>
            <el-descriptions-item label="商户类型">
              {{ enumLabel(MERCHANT_TYPE_MAP, info.merchantType) }}
            </el-descriptions-item>
            <el-descriptions-item label="状态">
              <el-tag :type="statusTagType(info.status)" size="small">
                {{ enumLabel(MERCHANT_STATUS_MAP, info.status) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="联系人">
              {{ info.contactName }}
            </el-descriptions-item>
            <el-descriptions-item label="联系电话">
              {{ info.mobile }}
            </el-descriptions-item>
            <el-descriptions-item label="评分">
              {{ info.avgRating || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="所在省市" :span="2">
              {{ info.province }} {{ info.cityName }} {{ info.district }}
            </el-descriptions-item>
            <el-descriptions-item label="入驻时间">
              {{ formatTime(info.joinedAt) }}
            </el-descriptions-item>
            <el-descriptions-item label="详细地址" :span="3">
              {{ info.address }}
            </el-descriptions-item>
            <el-descriptions-item label="营业时间">
              {{ info.businessHours || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="坐标">
              ({{ info.longitude }}, {{ info.latitude }})
            </el-descriptions-item>
            <el-descriptions-item label="审核备注">
              {{ info.auditRemark || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="商户简介" :span="3">
              {{ info.intro || '-' }}
            </el-descriptions-item>
          </el-descriptions>
        </template>

        <!-- 编辑模式 -->
        <el-form
          v-else
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="90px"
          class="edit-form"
        >
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="商户名称" prop="merchantName">
                <el-input v-model="form.merchantName" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="Logo URL">
                <el-input v-model="form.logo" placeholder="商户 Logo 图片地址" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="联系人" prop="contactName">
                <el-input v-model="form.contactName" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="联系电话" prop="mobile">
                <el-input v-model="form.mobile" maxlength="11" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="省份">
                <el-input v-model="form.province" placeholder="如：北京市" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="区/县">
                <el-input v-model="form.district" placeholder="如：朝阳区" />
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="营业时间">
                <el-input v-model="form.businessHours" placeholder="如：09:00-22:00" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="详细地址" prop="address">
            <el-input v-model="form.address" placeholder="街道门牌详细地址" />
          </el-form-item>
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="经度">
                <el-input-number v-model="form.longitude" :precision="6" :step="0.001" controls-position="right" class="coordinate-input" />
              </el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="纬度">
                <el-input-number v-model="form.latitude" :precision="6" :step="0.001" controls-position="right" class="coordinate-input" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-form-item label="商户简介">
            <el-input v-model="form.intro" type="textarea" :rows="3" placeholder="商户介绍文字" />
          </el-form-item>
        </el-form>
      </template>

      <el-empty v-else-if="!loading && !loadError" description="暂无商户信息" />
    </el-card>
  </div>
</template>

<style scoped>
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.edit-form {
  max-width: 900px;
}

.coordinate-input {
  width: 100%;
}

.merchant-descriptions {
  min-width: 0;
  overflow-wrap: anywhere;
}

@media (max-width: 620px) {
  .card-header { align-items: flex-start; gap: var(--space-sm); }
  .edit-form { max-width: 100%; }
}
</style>