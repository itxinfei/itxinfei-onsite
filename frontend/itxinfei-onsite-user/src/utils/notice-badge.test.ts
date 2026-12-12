import { describe, expect, it } from 'vitest'
import { aggregateCatBadges } from './notice-badge'

/**
 * 消息中心分类未读角标聚合（30 §9.9 + 08 §2.9 五类口径）：
 * 订单服务 = 售后(1)+工单(4)+退款(5)，活动 = 3，系统 = 2，在线客服不计。
 */
describe('aggregateCatBadges', () => {
  it('空计数时四类均为 0', () => {
    expect(aggregateCatBadges({})).toEqual({ order: 0, activity: 0, system: 0, service: 0 })
  })

  it('订单服务合并售后/工单/退款三类', () => {
    expect(aggregateCatBadges({ 1: 2, 4: 1, 5: 3 })).toMatchObject({ order: 6 })
  })

  it('活动与系统各计本类', () => {
    expect(aggregateCatBadges({ 2: 4, 3: 5 })).toEqual({ order: 0, activity: 5, system: 4, service: 0 })
  })

  it('在线客服恒为 0（无客服未读口径）', () => {
    expect(aggregateCatBadges({ 1: 9, 2: 9, 3: 9, 4: 9, 5: 9 }).service).toBe(0)
  })

  it('缺失的类型码按 0 计，不抛错', () => {
    expect(aggregateCatBadges({ 3: 2 }).system).toBe(0)
  })
})
