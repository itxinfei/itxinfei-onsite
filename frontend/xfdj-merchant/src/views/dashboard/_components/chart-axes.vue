<script setup lang="ts">
defineProps<{
  ticks: Array<{ v: number, y: number, label: string }>
}>()

const CHART_W = 520
const PAD = { l: 36, r: 20 }
</script>

<template>
  <g stroke="var(--color-rule)" stroke-width="1">
    <line
      v-for="(t, i) in ticks"
      :key="i"
      x1="36"
      :x2="CHART_W - PAD.r"
      :y1="t.y"
      :y2="t.y"
    />
  </g>
  <g class="chart__axis" text-anchor="end">
    <text v-for="(t, i) in ticks" :key="i" :x="PAD.l - 6" :y="t.y + 4">{{ t.label }}</text>
  </g>
</template>
