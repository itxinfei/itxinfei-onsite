<script setup lang="ts">
/**
 * 订单列表 · 详情抽屉（39 §3.6 右侧抽屉 60% 宽）。
 *
 * 内容顺序与服务口径：服务信息 → 用户信息（08 detail 无用户名字段，M1 走匿名保护）
 * → 派单操作（仅态 1 待接单露出）→ 履约时间轴（08 §4.4 order/track）。
 * 派单表单三个字段（技师/微信通知/短信提醒）由本组件持有，确认时整体回传，
 * 页面不再维护三份与抽屉绑定的原始状态；每次打开回到默认值，避免残留上一单的选择。
 *
 * props
 * - modelValue / loading / orderNo / detail / track：抽屉开关、加载态与数据
 * - detailError / trackError：详情与轨迹的独立失败态，避免把请求失败显示成空数据
 * - dispatchMode：态=1 待接单时露出派单区
 * - dispatchOptions：派单候选（08 §4.4 nearby-therapists 优先，页面拉取）
 * - assigning：派单请求进行中
 * emits
 * - update:modelValue / assign({therapistId, notifyWechat, notifySms}) / cancel(orderNo)
 */
import { computed, ref, watch } from 'vue'
import AppIcon from '@/components/AppIcon.vue'
import { enumLabel, fenToYuan, formatTime, ONLINE_STATUS_MAP, ORDER_STATUS_MAP } from '@/utils/format'
import type { IDispatchOrderResp, IOrderDetailResp, ITrackPointResp } from '@/api/merchant'
import { parseAddressSnapshot, statusTagType, trackIconType, trackLabel } from './order-utils'

defineOptions({ name: 'OrderDrawer' })

const props = defineProps<{
  modelValue: boolean
  loading: boolean
  orderNo: string
  detail: IOrderDetailResp | null
  track: ITrackPointResp[]
  detailError: boolean
  trackError: boolean
  dispatchMode: boolean
  dispatchOptions: { id: string, name: string, onlineStatus: number, distance?: number }[]
  assigning: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  retry: []
  assign: [payload: { therapistId: string, notifyWechat: boolean, notifySms: boolean }]
  cancel: [orderNo: string]
}>()

/** 地址快照（07 §2）：用户地址、联系手机、用户称呼都从这里取 */
const addressInfo = computed(() => parseAddressSnapshot(props.detail?.addressSnapshot))

const selectedTherapistId = ref<string>('')
const notifyWechat = ref(true)
const notifySms = ref(true)

watch(() => props.modelValue, (open) => {
  if (!open)
    return
  selectedTherapistId.value = ''
  notifyWechat.value = true
  notifySms.value = true
})

function handleAssign() {
  if (props.assigning || !selectedTherapistId.value || !props.detail || props.detail.orderNo !== props.orderNo)
    return
  emit('assign', {
    therapistId: selectedTherapistId.value,
    notifyWechat: notifyWechat.value,
    notifySms: notifySms.value,
  })
}

function therapistLabel(t: { name: string, onlineStatus: number, distance?: number }) {
  const status = enumLabel(ONLINE_STATUS_MAP, t.onlineStatus)
  return `${t.name}（${status}${t.distance != null ? ` · ${t.distance}km` : ''}）`
}

function drawerStatusText(detail: IOrderDetailResp | IDispatchOrderResp) {
  return detail.statusLabel || enumLabel(ORDER_STATUS_MAP, detail.status)
}
</script>

<template>
  <el-drawer
    :model-value="props.modelValue"
    size="60%"
    :with-header="false"
    class="order-drawer"
    @update:model-value="emit('update:modelValue', $event)"
  >
    <div class="drawer-head">
      <h2>{{ props.detail?.orderNo || props.orderNo }}</h2>
      <el-tag v-if="props.detail" :type="statusTagType(props.detail.status)">
        {{ drawerStatusText(props.detail) }}
      </el-tag>
      <el-button class="drawer-close" link aria-label="关闭抽屉" @click="emit('update:modelValue', false)">
        <AppIcon name="i-close" :size="16" aria-hidden="true" />
      </el-button>
    </div>

    <div v-loading="props.loading" class="drawer-body">
      <el-empty v-if="props.detailError" description="订单详情加载失败" :image-size="64">
        <el-button type="primary" plain @click="emit('retry')">重新加载</el-button>
      </el-empty>
      <template v-else-if="props.detail">
        <section class="detail-block">
          <h3>服务信息</h3>
          <div class="detail-row">
            <span class="k">服务项目</span>
            <span class="v">{{ props.detail.serviceName }} {{ props.detail.duration }}min</span>
          </div>
          <div class="detail-row">
            <span class="k">服务金额</span>
            <span class="v num">¥{{ fenToYuan(props.detail.payAmount) }}</span>
          </div>
          <div class="detail-row">
            <span class="k">服务时段</span>
            <span class="v">{{ formatTime(props.detail.appointTime) }}</span>
          </div>
          <div class="detail-row">
            <span class="k">用户地址</span>
            <span class="v">{{ addressInfo?.address || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="k">联系手机</span>
            <span class="v">{{ addressInfo?.mobile || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="k">订单备注</span>
            <span class="v">{{ props.detail.userRemark || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="k">下单时间</span>
            <span class="v">{{ formatTime(props.detail.createdAt) }}</span>
          </div>
        </section>

        <section class="detail-block">
          <h3>用户信息</h3>
          <div class="detail-row">
            <span class="k">用户</span>
            <span class="v">{{ addressInfo?.name || '匿名保护' }}</span>
          </div>
          <div class="detail-row">
            <span class="k">历史回购</span>
            <span class="v">-</span>
          </div>
        </section>

        <section v-if="props.dispatchMode" class="detail-block">
          <h3>派单操作</h3>
          <el-form label-position="top">
            <el-form-item label="选择技师">
              <el-select v-model="selectedTherapistId" placeholder="选择技师" style="width: 100%">
                <el-option
                  v-for="t in props.dispatchOptions"
                  :key="t.id"
                  :value="t.id"
                  :label="therapistLabel(t)"
                />
              </el-select>
            </el-form-item>
            <el-form-item label="通知技师">
              <el-checkbox v-model="notifyWechat">微信语音推送</el-checkbox>
              <el-checkbox v-model="notifySms">短信提醒</el-checkbox>
            </el-form-item>
          </el-form>
        </section>

        <section class="detail-block">
          <h3>履约时间轴</h3>
          <el-empty v-if="props.trackError" description="履约轨迹加载失败" :image-size="40">
            <el-button link type="primary" @click="emit('retry')">重新加载</el-button>
          </el-empty>
          <el-empty v-else-if="props.track.length === 0" description="暂无轨迹记录" :image-size="40" />
          <el-timeline v-else>
            <el-timeline-item
              v-for="(point, idx) in props.track"
              :key="idx"
              :timestamp="formatTime(point.createdAt)"
              :type="trackIconType(point.eventType)"
              placement="top"
            >
              <div class="track-item">
                <span class="track-item__label">{{ trackLabel(point) }}</span>
                <span v-if="point.longitude && point.latitude" class="track-item__geo">
                  ({{ point.longitude }}, {{ point.latitude }})
                </span>
              </div>
            </el-timeline-item>
          </el-timeline>
        </section>
      </template>
    </div>

    <div class="drawer-foot">
      <el-button
        v-if="props.detail && props.detail.status === 1"
        @click="emit('cancel', props.detail.orderNo)"
      >
        取消订单
      </el-button>
      <el-button v-if="props.dispatchMode" type="primary" :loading="props.assigning" @click="handleAssign">
        确认派单
      </el-button>
    </div>
  </el-drawer>
</template>

<style>
/* el-drawer 的内层 body 要清零内边距（39 §3.6：抽屉头/体/脚各自管内边距，body 不能再加一层）。
 * 这里必须是全局样式：el-drawer 的 `.el-drawer` / `.el-drawer__body` 不带本组件的 scope 标记，
 * scoped 的 `:deep()` 落不到，只有用命名空间类 `.order-drawer` 做全局覆盖才生效。 */
.order-drawer .el-drawer__body {
  padding: 0;
}
</style>

<style scoped>
.drawer-head {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
  padding: var(--space-md) 20px;
  border-bottom: 1px solid var(--el-border-color-lighter);
}

.drawer-head h2 {
  margin: 0;
  font-size: var(--text-lg);
  font-weight: 600;
}

.drawer-close {
  margin-left: auto;
}

.drawer-body {
  padding: var(--space-md) 20px;
}

.detail-block {
  margin-bottom: 20px;
}

.detail-block h3 {
  margin: 0 0 10px;
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

.detail-row {
  display: flex;
  justify-content: space-between;
  gap: var(--space-md);
  padding: 6px 0;
  font-size: var(--text-sm);
}

.detail-row .k {
  color: var(--color-ink-2);
}

.detail-row .v {
  text-align: right;
}

.detail-row .v.num {
  color: var(--color-alert-text);
  font-weight: 600;
}

.track-item {
  display: flex;
  align-items: center;
  gap: var(--space-sm);
}

.track-item__label {
  font-weight: 500;
}

.track-item__geo {
  font-size: var(--text-xs);
  color: var(--color-ink-2);
}

.drawer-foot {
  display: flex;
  gap: var(--space-sm);
  padding: var(--space-sm) 20px;
  border-top: 1px solid var(--el-border-color-lighter);
}

.drawer-foot .el-button {
  flex: 1;
}
</style>
