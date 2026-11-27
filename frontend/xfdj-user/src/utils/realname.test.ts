import { describe, expect, it } from 'vitest'
import { isRealNameVerified } from './realname'

/**
 * 实名认证判定口径（O-121）：M1 已实名 = realName 非空。
 * face_verify 不参与判定（语义保留 M2 人脸核身）。
 */
describe('isRealNameVerified', () => {
  it('已完成二要素认证时返回 true', () => {
    expect(isRealNameVerified({ realName: '测试员' })).toBe(true)
  })

  it('未实名（realName 为 null）返回 false', () => {
    expect(isRealNameVerified({ realName: null })).toBe(false)
  })

  it('未实名（realName 为空串）返回 false', () => {
    expect(isRealNameVerified({ realName: '' })).toBe(false)
  })

  it('资料缺失（undefined）返回 false', () => {
    expect(isRealNameVerified(undefined)).toBe(false)
  })

  it('faceVerify=0 但 realName 非空仍判已实名（实证 O-121 口径）', () => {
    // 运行时冒烟实测：二要素通过后 profile 返回 realName="测试员"、faceVerify=0
    expect(isRealNameVerified({ realName: '测试员', faceVerify: 0 } as any)).toBe(true)
  })
})
