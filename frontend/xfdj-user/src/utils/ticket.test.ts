import { describe, expect, it } from 'vitest'
import { buildTicketSteps, TICKET_RESOLUTION_MAP, TICKET_STATUS_LABEL } from './ticket'

/**
 * 工单六态进度（25 §8.1）：节点状态推导与时间可得性。
 */
describe('ticket 六态状态标签', () => {
  it('六态标签与 25 §8.1 一致', () => {
    expect(TICKET_STATUS_LABEL).toEqual({
      90: '投诉提交',
      91: '客服受理',
      92: '双方举证',
      93: '运营裁决',
      94: '执行中',
      95: '已关闭',
    })
  })
})

describe('buildTicketSteps', () => {
  it('初始态：仅 90 为 now，其余 pending', () => {
    const steps = buildTicketSteps(90, '2026-10-26 10:12:00')
    expect(steps.map(s => s.state)).toEqual(['now', 'pending', 'pending', 'pending', 'pending', 'pending'])
    expect(steps[0].label).toBe('投诉提交')
    expect(steps[0].time).toBe('10-26 10:12')
  })

  it('中间态：之前 done、当前 now、之后 pending', () => {
    const steps = buildTicketSteps(92, '2026-10-26 10:12:00')
    expect(steps.map(s => s.state)).toEqual(['done', 'done', 'now', 'pending', 'pending', 'pending'])
  })

  it('已关闭：全部 done，95 取 closedAt', () => {
    const steps = buildTicketSteps(95, '2026-10-26 10:12:00', '2026-10-27 09:00:00')
    expect(steps.every(s => s.state === 'done')).toBe(true)
    expect(steps[5].time).toBe('10-27 09:00')
  })

  it('中间节点时间不可得时留空（M1 无 ticket_log，不编造）', () => {
    const steps = buildTicketSteps(93, '2026-10-26 10:12:00')
    expect(steps[1].time).toBe('')
    expect(steps[2].time).toBe('')
  })

  it('非法状态值回退为 90，不抛错', () => {
    expect(buildTicketSteps(999)[0].state).toBe('now')
  })
})

describe('ticket 裁决结果字典', () => {
  it('裁决结果字典与 07 resolution_type 一致', () => {
    expect(TICKET_RESOLUTION_MAP).toEqual({
      1: '退款',
      2: '赔付',
      3: '道歉',
      4: '解释',
      5: '处罚',
      6: '无需',
      7: '撤诉',
    })
  })
})
