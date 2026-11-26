/**
 * 服务详情页组件的共享类型（`<script setup>` 内不能 export，故单列一处）。
 */
export interface ServiceEntry {
  kind: 'therapist' | 'time' | 'address'
  icon: string
  title: string
  desc: string
  /** 已选值；为空表示「未选择」 */
  value?: string
}
