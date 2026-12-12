import { afterEach, describe, expect, it, vi } from 'vitest'
import { clearPendingTherapistTag, consumePendingTherapistTag, queueTherapistTag, therapistTagFromRoute } from './therapist-route'

function mockStorage() {
  const values = new Map<string, unknown>()
  vi.stubGlobal('uni', {
    getStorageSync: (key: string) => values.get(key),
    setStorageSync: (key: string, value: unknown) => values.set(key, value),
    removeStorageSync: (key: string) => values.delete(key),
  })
  return values
}

afterEach(() => {
  vi.unstubAllGlobals()
})

describe('therapistTagFromRoute', () => {
  it('accepts only registered category routes', () => {
    expect(therapistTagFromRoute('/pages/therapist/list?tag=shoulder')).toBe('shoulder')
    expect(therapistTagFromRoute('/pages/therapist/list?tag=spa')).toBe('spa')
    expect(therapistTagFromRoute('/pages/therapist/list?tag=unknown')).toBe('')
    expect(therapistTagFromRoute('/pages/order/list')).toBe('')
    expect(therapistTagFromRoute('/pages/therapist/list?tag=shoulder&from=home')).toBe('')
  })
})

describe('pending therapist tag', () => {
  it('queues and consumes the tag once', () => {
    mockStorage()
    queueTherapistTag('waist')
    expect(consumePendingTherapistTag()).toBe('waist')
    expect(consumePendingTherapistTag()).toBe('')
  })

  it('ignores invalid stored values without consuming them', () => {
    const values = mockStorage()
    values.set('itxinfei-onsite:therapist:pending-tag', 'invalid')
    expect(consumePendingTherapistTag()).toBe('')
    expect(values.get('itxinfei-onsite:therapist:pending-tag')).toBe('invalid')
  })

  it('clears only the matching queued tag after navigation failure', () => {
    mockStorage()
    queueTherapistTag('foot')
    clearPendingTherapistTag('spa')
    expect(consumePendingTherapistTag()).toBe('foot')
    queueTherapistTag('spa')
    clearPendingTherapistTag('spa')
    expect(consumePendingTherapistTag()).toBe('')
  })
})
