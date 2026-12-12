<script setup lang="ts">
/**
 * 技师管理 · 右侧详情卡（39 §4：点击「详情」后才出现，原型默认不展示）。
 *
 * 只读展示 7 项资料 + 两个动作入口（待审核=审核、非待审核=解除绑定），
 * 动作回给页面，接口与二次确认都留在页面。
 *
 * props detail / loading
 * emits audit(row) / fire(row)
 */
import { enumLabel, formatTime, ONLINE_STATUS_MAP, THERAPIST_LEVEL_MAP, THERAPIST_STATUS_MAP } from '@/utils/format'
import type { IMerchantTherapistResp } from '@/api/merchant'
import { onlineTagType, statusTagType } from './therapist-utils'

defineOptions({ name: 'TherapistDetailCard' })

const props = defineProps<{
  detail: IMerchantTherapistResp | null
  loading: boolean
}>()

const emit = defineEmits<{
  audit: [row: IMerchantTherapistResp]
  fire: [row: IMerchantTherapistResp]
}>()
</script>

<template>
  <el-card shadow="never" class="detail-card">
    <template #header>
      <span>技师详情</span>
    </template>
    <div v-loading="props.loading">
      <el-descriptions :column="1" border>
        <el-descriptions-item label="技师姓名">
          {{ props.detail?.name }}
        </el-descriptions-item>
        <el-descriptions-item label="手机号">
          {{ props.detail?.mobile }}
        </el-descriptions-item>
        <el-descriptions-item label="入驻状态">
          <el-tag :type="props.detail ? statusTagType(props.detail.status) : 'info'" size="small">
            {{ props.detail ? enumLabel(THERAPIST_STATUS_MAP, props.detail.status) : '' }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="在线状态">
          <el-tag v-if="props.detail" :type="onlineTagType(props.detail.onlineStatus)" size="small" effect="plain">
            {{ enumLabel(ONLINE_STATUS_MAP, props.detail.onlineStatus) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="等级">
          {{ props.detail ? enumLabel(THERAPIST_LEVEL_MAP, props.detail.level) : '' }}
        </el-descriptions-item>
        <el-descriptions-item label="累计接单">
          {{ props.detail?.totalOrders ?? '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="评分">
          {{ props.detail?.rating || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="入驻时间">
          {{ props.detail ? formatTime(props.detail.createdAt) : '' }}
        </el-descriptions-item>
      </el-descriptions>
      <div v-if="props.detail" class="detail-actions">
        <el-button v-if="props.detail.status === 0" type="primary" @click="emit('audit', props.detail)">
          审核
        </el-button>
        <el-button v-if="props.detail.status !== 0" type="danger" plain @click="emit('fire', props.detail)">
          解除绑定
        </el-button>
      </div>
    </div>
  </el-card>
</template>

<style scoped>
.detail-card {
  min-height: 320px;
}

.detail-actions {
  margin-top: var(--space-md);
  display: flex;
  gap: var(--space-sm);
}
</style>
