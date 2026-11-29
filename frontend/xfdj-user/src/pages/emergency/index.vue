<script lang="ts" setup>
import { ref } from 'vue'
import DemoBadge from '@/components/demo-badge.vue'
import { handleControlKeydown, handleControlKeyup } from '@/composables/use-control-keyboard'
import ContactCard from './_components/contact-card.vue'
import ContactForm from './_components/contact-form.vue'
import SafetyActions from './_components/safety-actions.vue'
import { useEmergency } from './_components/use-emergency'

defineOptions({ name: 'EmergencyPage' })

definePage({
  style: {
    // 自绘页头（page-head），隐藏原生导航栏
    navigationBarTitleText: '紧急联系人',
    navigationStyle: 'custom',
  },
})

/* ============================================================
 * 心飞到家 · G2 紧急联系人管理（C 端）
 * 1:1 复刻 docs/prototypes/c-emergency-contact.html（结构 / 文案 / 素材）
 * 样式来源：c-emergency-contact.html <style>（逐字）+ app.css 共享类
 * 图标：#i-54（圆圈感叹）→ i-complaint-ink2.svg；#i-55（盾牌）→ i-guarantee-insurance-muted.svg；
 *       #i-45（加号）→ i-plus-accent.svg
 * 拆分：数据逻辑收 use-emergency，联系人卡 / 安全操作区各自成组件（13 §19.2 页面 ≤400 行）。
 * ============================================================ */

const toastRef = ref<{ show: (text: string) => void } | null>(null)

function say(msg: string) {
  toastRef.value?.show(msg)
}

const {
  source,
  isFull,
  hasTrip,
  isDemo,
  loading,
  loadError,
  loadContacts,
  formRef,
  editing,
  editingId,
  formName,
  formRel,
  submitting,
  sharePending,
  setDefault,
  remove,
  openCreate,
  openEdit,
  closeForm,
  submit,
  shareCurrentTrip,
} = useEmergency(say)

function activate(event: KeyboardEvent, action: () => void) {
  handleControlKeydown(event, action)
}

function activateOnKeyup(event: KeyboardEvent, action: () => void) {
  handleControlKeyup(event, action)
}
</script>

<template>
  <view class="app">
    <text class="visually-hidden">紧急联系人</text>
    <app-page-head :title="editing ? (editingId ? '编辑联系人' : '新增联系人') : '紧急联系人'" />

    <view v-if="!editing" class="limit-note rise">
      <image class="icon" src="/static/proto/icons/i-complaint-ink2.svg" mode="aspectFit" />
      最多可添加 3 位紧急联系人，其中须有 1 位默认联系人
    </view>

    <view v-if="isDemo && !editing" class="demo-bar">
      <DemoBadge />
      <text>未登录开发演示态，当前展示示例联系人</text>
    </view>
    <view v-if="loading && !editing" class="contact-state" role="status" aria-live="polite">
      紧急联系人加载中…
    </view>
    <view v-if="loadError && !editing" class="contact-state contact-state--error" role="alert">
      <text>{{ loadError }}</text>
      <view
        class="contact-state__retry"
        role="button"
        tabindex="0"
        @tap="loadContacts"
        @keydown="activate($event, loadContacts)"
        @keyup="activateOnKeyup($event, loadContacts)"
      >
        重试
      </view>
    </view>

    <!-- 联系人列表 -->
    <view v-if="!editing && !loading && !loadError" class="contact-list rise rise--d1">
      <ContactCard
        v-for="c in source"
        :key="c.id"
        :contact="c"
        @edit="openEdit(c)"
        @make-default="setDefault(c.id)"
        @remove="remove(c)"
      />
    </view>

    <!-- 新增联系人 -->
    <view
      v-if="!editing && !loading && !loadError"
      class="add-btn rise rise--d2"
      :class="{ 'is-disabled': isFull }"
      role="button"
      tabindex="0"
      :aria-disabled="isFull"
      hover-class="press-hover"
      :hover-stay-time="80"
      @tap="openCreate"
      @keydown="activate($event, openCreate)"
      @keyup="activateOnKeyup($event, openCreate)"
    >
      <image class="icon" src="/static/proto/icons/i-plus-accent.svg" mode="aspectFit" />
      添加联系人
    </view>

    <!-- 空态 -->
    <view v-if="!editing && !loading && !loadError && source.length === 0" class="empty-state">
      <image src="/static/proto/icons/i-16.svg" mode="aspectFit" />
      <view>添加紧急联系人，关键时刻自动通知</view>
      <view
        class="btn btn--primary"
        role="button"
        tabindex="0"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="openCreate"
        @keydown="activate($event, openCreate)"
        @keyup="activateOnKeyup($event, openCreate)"
      >
        <text>添加联系人</text>
      </view>
    </view>

    <!-- 说明 -->
    <view v-if="!editing" class="info-note rise rise--d3">
      <image class="icon" src="/static/proto/icons/i-complaint-ink2.svg" mode="aspectFit" />
      <text>默认联系人用于一键报警短信与行程分享；手机号加密存储，仅展示姓名与尾号</text>
    </view>

    <!-- 安全操作（一键报警走共享组件：长按 3s + 后端冷却双防，08 §5.28） -->
    <SafetyActions
      v-if="!editing && !loading && !loadError"
      class="rise rise--d4"
      :enabled="hasTrip"
      :share-pending="sharePending"
      :toast="say"
      @share="shareCurrentTrip"
    />

    <!-- 新增 / 编辑表单（私有子组件：校验内聚，提交回父页调接口） -->
    <ContactForm
      v-if="editing"
      ref="formRef"
      :visible="editing"
      :editing-id="editingId"
      :initial-name="formName"
      :initial-relationship="formRel"
      :locked="submitting"
      @close="closeForm"
      @submit="submit"
      @invalid="say"
    />

    <view v-if="editing" class="submit-bar">
      <view
        class="btn btn--quiet"
        :class="{ 'is-disabled': submitting }"
        role="button"
        :tabindex="submitting ? -1 : 0"
        :aria-disabled="submitting"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="closeForm"
        @keydown="activate($event, closeForm)"
        @keyup="activateOnKeyup($event, closeForm)"
      >
        <text>取消</text>
      </view>
      <view
        class="btn btn--primary"
        :class="{ 'is-disabled': submitting }"
        role="button"
        :tabindex="submitting ? -1 : 0"
        :aria-disabled="submitting"
        :aria-busy="submitting"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="formRef?.submit()"
        @keydown="activate($event, () => formRef?.submit())"
        @keyup="activateOnKeyup($event, () => formRef?.submit())"
      >
        <text>{{ submitting ? '保存中…' : '保存' }}</text>
      </view>
    </view>

    <app-toast ref="toastRef" />
  </view>
</template>

<style lang="scss" scoped>
/* 口径：docs/prototypes/c-emergency-contact.html <style> 逐字（svg → uni image）。
 * 联系人卡与安全操作区的样式已随组件搬走，本页只留提示条 / 新增钮 / 说明条 */

.contact-state {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-sm);
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-sm);
  border-radius: var(--radius-sm);
  background: var(--color-paper-2);
  color: var(--color-ink-2);
  font-size: var(--text-sm);
}
.contact-state--error {
  background: var(--color-alert-soft);
  color: var(--color-alert-text);
}
.contact-state__retry {
  flex: none;
  min-height: var(--control-h-touch);
  padding: 0 var(--space-sm);
  display: inline-flex;
  align-items: center;
  border-radius: var(--radius-pill);
  background: var(--color-paper);
  color: var(--color-accent-ink);
  font-size: var(--text-xs);
  font-weight: 600;
}
.contact-state__retry:focus-visible,
.add-btn:focus-visible,
.empty-state .btn:focus-visible,
.submit-bar .btn:focus-visible {
  outline: var(--space-3xs) solid var(--color-focus);
  outline-offset: var(--space-3xs);
}
.submit-bar .btn.is-disabled {
  opacity: 0.6;
  pointer-events: none;
}

/* 上限提示条 */
.limit-note {
  display: flex;
  gap: var(--space-2xs);
  align-items: center;
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-xs) var(--space-sm);
  font-size: var(--text-xs);
  color: var(--color-warn-text);
  background: var(--color-warn-soft);
  border-radius: var(--radius-xs);

  .icon {
    flex: none;
    width: 14px;
    height: 14px;
  }
}

/* 联系人列表容器 */
.contact-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-sm);
  padding: var(--space-sm) var(--page-gutter) 0;
}

/* 新增按钮 */
.add-btn {
  display: flex;
  gap: var(--space-xs);
  align-items: center;
  justify-content: center;
  /* 原型是 <button>，UA 的 shrink-to-fit 让 width:auto 收到内容宽（122px）；
   * vue 用 view（块级）会撑满 366px，此处显式 fit-content 还原 1:1。 */
  width: fit-content;
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-sm);
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-accent-ink);
  background: transparent;
  border: 1px dashed var(--color-rule-strong);
  border-radius: var(--radius-card);

  .icon {
    width: 18px;
    height: 18px;
  }
}

.add-btn.is-disabled {
  color: var(--color-muted);
  background: var(--color-paper-2);
  border-color: var(--color-rule);
  pointer-events: none;
}

/* 说明条 */
.info-note {
  display: flex;
  gap: var(--space-2xs);
  align-items: flex-start;
  margin: var(--space-sm) var(--page-gutter) 0;
  padding: var(--space-xs) var(--space-sm);
  font-size: var(--text-xs);
  line-height: 1.5;
  color: var(--color-ink-2);
  background: var(--color-paper-2);
  border-radius: var(--radius-xs);

  .icon {
    flex: none;
    width: 14px;
    height: 14px;
    margin-top: var(--space-3xs);
    color: var(--color-accent-deep);
  }
}

/* 空态（原型内联 svg → uni image，尺寸沿用 app.css .empty-state svg） */
.empty-state image {
  width: 72px;
  height: 72px;
  color: var(--color-rule);
}
</style>
