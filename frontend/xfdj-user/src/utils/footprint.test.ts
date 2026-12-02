import { describe, expect, it } from 'vitest'
import { FOOTPRINT_SOURCE_LABEL, normalizeFootprintSource } from './footprint'

describe('footprint 来源枚举', () => {
  it('来源标签与 08 §2.9 source 一致', () => {
    expect(FOOTPRINT_SOURCE_LABEL).toEqual({
      1: '搜索',
      2: '运营位',
      3: '分享',
      4: '复购',
    })
  })

  it('合法值原样返回', () => {
    expect(normalizeFootprintSource(1)).toBe(1)
    expect(normalizeFootprintSource('4')).toBe(4)
  })

  it('缺失/越界/非整数一律返回 null（不发明来源）', () => {
    expect(normalizeFootprintSource(undefined)).toBeNull()
    expect(normalizeFootprintSource('')).toBeNull()
    expect(normalizeFootprintSource(0)).toBeNull()
    expect(normalizeFootprintSource(5)).toBeNull()
    expect(normalizeFootprintSource('abc')).toBeNull()
    expect(normalizeFootprintSource(2.5)).toBeNull()
  })
})
