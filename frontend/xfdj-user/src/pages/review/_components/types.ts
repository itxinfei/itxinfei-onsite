/**
 * 评价页组件的共享类型（`<script setup>` 内不能 export，故单列一处）。
 */

/** 分项评分的三项键 */
export type ScoreKey = 'skill' | 'service' | 'punctual'

/** 分项评分值集合 */
export type SubScores = Record<ScoreKey, number>
