<script setup lang="ts">
/**
 * 商户登录页 · 入驻申请弹窗（08 §4.1 POST /register）。
 *
 * 表单字段、校验规则与「打开即重置」都在这里；提交后由页面调接口、弹提示、关窗，
 * 组件只回传 payload，不自己发请求，避免同一个表单在两处维护。
 *
 * props
 * - modelValue / submitting：开关与提交中
 * emits
 * - update:modelValue / submit(payload)
 */
import { reactive, ref, watch } from 'vue'
import type { FormInstance, FormRules } from 'element-plus'
import type { IMerchantRegisterReq } from '@/api/merchant'

defineOptions({ name: 'MerchantRegisterDialog' })

const props = defineProps<{
  modelValue: boolean
  submitting: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'submit': [payload: IMerchantRegisterReq]
}>()

const formRef = ref<FormInstance>()

function emptyForm() {
  return {
    merchantType: 1,
    name: '',
    contactPhone: '',
    idCard: '',
    businessLicense: '',
    cityId: undefined as number | undefined,
    address: '',
    longitude: undefined as number | undefined,
    latitude: undefined as number | undefined,
    intro: '',
  }
}

const form = reactive(emptyForm())

const rules: FormRules = {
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

// 每次打开清空上一次填写（避免重开时残留脏数据被误提交）
watch(() => props.modelValue, (open) => {
  if (!open)
    return
  Object.assign(form, emptyForm())
  formRef.value?.clearValidate()
})

async function handleSubmit() {
  try {
    await formRef.value?.validate()
  }
  catch {
    return
  }
  const payload: IMerchantRegisterReq = {
    merchantType: form.merchantType,
    name: form.name,
    contactPhone: form.contactPhone,
    idCard: form.idCard,
    ...(form.businessLicense ? { businessLicense: form.businessLicense } : {}),
    cityId: form.cityId!,
    address: form.address,
    longitude: form.longitude!,
    latitude: form.latitude!,
    ...(form.intro ? { intro: form.intro } : {}),
  }
  emit('submit', payload)
}
</script>

<template>
  <el-dialog
    :model-value="props.modelValue"
    title="商户入驻申请"
    width="560px"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <el-alert
      type="info"
      :closable="false"
      show-icon
      class="register-tip"
      title="提交后进入待审核状态，运营通过后即可用申请手机号登录。"
    />
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="商户类型" prop="merchantType">
        <el-radio-group v-model="form.merchantType">
          <el-radio-button :value="1">
            个体
          </el-radio-button>
          <el-radio-button :value="2">
            企业
          </el-radio-button>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="商户名称" prop="name">
        <el-input v-model="form.name" placeholder="商户/门店名称" />
      </el-form-item>
      <el-form-item label="联系电话" prop="contactPhone">
        <el-input v-model="form.contactPhone" placeholder="11 位手机号" maxlength="11" />
      </el-form-item>
      <el-form-item label="身份证号" prop="idCard">
        <el-input v-model="form.idCard" placeholder="18 位身份证号" maxlength="18" />
      </el-form-item>
      <el-form-item label="营业执照">
        <el-input v-model="form.businessLicense" placeholder="企业商户填写（可选）" />
      </el-form-item>
      <el-form-item label="城市 ID" prop="cityId">
        <el-input-number v-model="form.cityId" :min="1" controls-position="right" class="register-num" />
      </el-form-item>
      <el-form-item label="经营地址" prop="address">
        <el-input v-model="form.address" type="textarea" :rows="2" placeholder="详细经营地址" />
      </el-form-item>
      <el-form-item label="经度" prop="longitude">
        <el-input-number v-model="form.longitude" :precision="6" :step="0.0001" controls-position="right" class="register-num" />
      </el-form-item>
      <el-form-item label="纬度" prop="latitude">
        <el-input-number v-model="form.latitude" :precision="6" :step="0.0001" controls-position="right" class="register-num" />
      </el-form-item>
      <el-form-item label="简介">
        <el-input v-model="form.intro" type="textarea" :rows="2" placeholder="商户简介（可选）" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="emit('update:modelValue', false)">
        取消
      </el-button>
      <el-button type="primary" :loading="props.submitting" :disabled="props.submitting" @click="handleSubmit">
        提交申请
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.register-tip {
  margin-bottom: var(--space-md);
}

.register-num {
  width: 100%;
}
</style>
