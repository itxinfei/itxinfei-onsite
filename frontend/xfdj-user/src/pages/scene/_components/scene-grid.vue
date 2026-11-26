<script lang="ts" setup>
/**
 * 场景页 · 服务场景单选九宫格（原型 c-scene.html `.scene-grid` / `.scene-chip`）。
 *
 * props: modelValue —— 选中 scene_type（'1'..'5'）
 * emits: update:modelValue —— 点选后回传 key
 * 依赖：共享 `.section--panel` / `.sec-label` / `.req` / `.sec-hint`；按压走全局 `press-hover`。
 */
defineOptions({ name: 'SceneGrid' })

interface IScene {
  key: string
  name: string
  tag?: string
  wide?: boolean
}

/** 5 类场景对应 14 sys_dict.scene_type id80-84（家庭/酒店/写字楼/医院/其他） */
const SCENES: IScene[] = [
  { key: '1', name: '家庭上门', tag: '默认' },
  { key: '2', name: '酒店上门' },
  { key: '3', name: '写字楼' },
  { key: '4', name: '医院·康复' },
  { key: '5', name: '其他', wide: true },
]

withDefaults(defineProps<{ modelValue?: string }>(), { modelValue: '1' })
const emit = defineEmits<{ 'update:modelValue': [key: string] }>()
</script>

<template>
  <section class="section section--panel" aria-label="服务场景">
    <view class="sec-label">
      服务场景<text class="req">*</text>
      <text class="sec-hint">scene_type</text>
    </view>
    <view class="scene-grid">
      <view
        v-for="scene in SCENES"
        :key="scene.key"
        class="scene-chip"
        :class="{ 'scene-chip--wide': scene.wide }"
        :aria-pressed="modelValue === scene.key"
        hover-class="press-hover"
        :hover-stay-time="80"
        @tap="emit('update:modelValue', scene.key)"
      >
        <view class="scene-chip__icon">
          <svg viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path v-if="scene.key === '1'" d="M4 11 12 4l8 7M6 10v9h12v-9" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            <path v-else-if="scene.key === '2'" d="M4 21V6l8-3 8 3v15M9 21v-6h6v6" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            <path v-else-if="scene.key === '3'" d="M5 21V8l7-5 7 5v13M9 21v-5h6v5" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
            <template v-else-if="scene.key === '4'">
              <path d="M5 21V9l7-5 7 5v12M9 21v-4h6v4" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
              <path d="M12 8v3" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" />
            </template>
            <path v-else d="M5 4h14v16H5zM9 8h6M9 12h6M9 16h3" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" />
          </svg>
        </view>
        <text class="scene-chip__name">{{ scene.name }}</text>
        <text v-if="scene.tag" class="scene-chip__tag">{{ scene.tag }}</text>
      </view>
    </view>
  </section>
</template>

<style scoped lang="scss">
/* 口径：docs/prototypes/c-scene.html <style>（组件私有；chip 尺寸按原型） */
.scene-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: var(--space-sm);
  margin-top: var(--space-sm);
}

.scene-chip {
  position: relative;
  display: flex;
  flex-direction: column;
  gap: var(--space-xs);
  align-items: center;
  padding: var(--space-md) var(--space-sm);
  cursor: pointer;
  background: var(--color-paper);
  border: 1.5px solid var(--color-rule-strong);
  border-radius: var(--radius-sm);
  transition:
    border-color var(--dur-micro) var(--ease-out),
    background-color var(--dur-micro) var(--ease-out);
}

.scene-chip__icon {
  display: grid;
  place-items: center;
  width: 44px;
  height: 44px;
  color: var(--color-ink-2);
  background: var(--color-paper-2);
  border-radius: var(--radius-sm);
}

.scene-chip__icon svg {
  width: var(--icon-lg);
  height: var(--icon-lg);
}

.scene-chip__name {
  font-size: var(--text-md);
  font-weight: 600;
  color: var(--color-ink);
}

.scene-chip__tag {
  position: absolute;
  top: 6px;
  right: 6px;
  padding: var(--space-3xs) var(--space-2xs);
  font-size: var(--text-xs);
  font-weight: 600;
  color: var(--color-accent-ink);
  background: var(--color-accent-soft);
  border-radius: var(--radius-2xs);
}

.scene-chip[aria-pressed="true"] {
  background: var(--color-accent-soft);
  border-color: var(--color-accent-deep);
}

.scene-chip[aria-pressed="true"] .scene-chip__icon {
  color: var(--color-on-accent);
  background: var(--color-accent);
}

.scene-chip[aria-pressed="true"] .scene-chip__name {
  font-weight: 700;
  color: var(--color-accent-ink);
}

/* 「其他」占两列（原型 .scene-chip--wide） */
.scene-chip--wide {
  grid-column: span 2;
}
</style>
