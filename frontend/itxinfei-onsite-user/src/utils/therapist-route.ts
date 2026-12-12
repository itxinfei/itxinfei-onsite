const PENDING_TAG_KEY = 'itxinfei-onsite:therapist:pending-tag'
const ROUTE_PREFIX = '/pages/therapist/list?tag='
const TAGS = new Set(['shoulder', 'fullbody', 'foot', 'waist', 'spa'])

export function therapistTagFromRoute(route: string) {
  if (!route.startsWith(ROUTE_PREFIX))
    return ''
  const tag = route.slice(ROUTE_PREFIX.length)
  return TAGS.has(tag) ? tag : ''
}

export function queueTherapistTag(tag: string) {
  uni.setStorageSync(PENDING_TAG_KEY, tag)
}

export function consumePendingTherapistTag() {
  const tag = uni.getStorageSync(PENDING_TAG_KEY)
  if (typeof tag !== 'string' || !TAGS.has(tag))
    return ''
  uni.removeStorageSync(PENDING_TAG_KEY)
  return tag
}

export function clearPendingTherapistTag(tag: string) {
  if (uni.getStorageSync(PENDING_TAG_KEY) === tag)
    uni.removeStorageSync(PENDING_TAG_KEY)
}
