/**
 * 评价页的数据与提交层（08 §2.8 POST /api/v1/user/review/submit）。
 *
 * 只管状态与动作；版式在 review-*.vue 组件里，两处不重叠。
 * 口径：图片为原型演示占位（M1 未接真实上传）；正文上限 500 字；默认 5/5/5/4。
 */
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { submitReview } from '@/api/review'
import type { ScoreKey, SubScores } from './types'

export function useReviewSubmit(tip: (msg: string) => void) {
  // 订单上下文：由订单详情「评价」入口携带（08 §2.8 以 orderId 关联订单）
  const orderId = ref('')
  const orderNo = ref('')

  onLoad((options) => {
    orderId.value = options?.orderId || ''
    orderNo.value = options?.orderNo || ''
  })

  // 总体 + 分项评分（原型默认 5 / 5·5·4）
  const overall = ref(5)
  const values = ref<SubScores>({ skill: 5, service: 5, punctual: 4 })

  function setSubScore(payload: { key: ScoreKey, value: number }) {
    values.value = { ...values.value, [payload.key]: payload.value }
  }

  // 标签多选（原型默认选中：手法专业 / 准时）
  const tags = ref<string[]>(['手法专业', '准时'])

  function setTags(next: string[]) {
    const added = next.filter(t => !tags.value.includes(t))
    const removed = tags.value.filter(t => !next.includes(t))
    tags.value = next
    if (added.length)
      tip(`已选：${added[added.length - 1]}`)
    else if (removed.length)
      tip(`已取消：${removed[removed.length - 1]}`)
  }

  // 图文评价（占位图，演示流程）
  const images = ref<string[]>([
    '/static/proto/deals/deal-shoulder.jpg',
    '/static/proto/deals/deal-thai.jpg',
  ])

  function addImage() {
    tip('图片上传（演示流程）')
  }

  function removeImage(index: number) {
    images.value.splice(index, 1)
    tip('已删除该图片')
  }

  // 文字评价
  const content = ref('')
  const CONTENT_MAX = 500
  const textCount = computed(() => `${content.value.length} / ${CONTENT_MAX} 字`)

  function setContent(v: string) {
    content.value = v
  }

  // 匿名评价
  const anonymous = ref(false)

  function toggleAnonymous() {
    anonymous.value = !anonymous.value
    tip(anonymous.value ? '已开启匿名评价' : '已关闭匿名评价')
  }

  // 提交
  const submitting = ref(false)

  async function handleSubmit() {
    if (!orderId.value) {
      tip('订单信息缺失，请从订单详情进入评价')
      return
    }
    if (submitting.value)
      return
    submitting.value = true
    try {
      await submitReview({
        orderId: orderId.value,
        overallRating: overall.value,
        skillRating: values.value.skill,
        serviceRating: values.value.service,
        punctualRating: values.value.punctual,
        content: content.value.trim() || undefined,
        tags: tags.value.length ? tags.value : undefined,
        isAnonymous: anonymous.value,
      })
      tip('评价已提交，感谢您的反馈')
      // 留 1.5s 让 toast 读完再返回（原型节奏）
      setTimeout(() => {
        uni.navigateBack()
      }, 1500)
    }
    catch (err) {
      console.error('评价提交失败', err)
      tip('评价提交失败，请稍后重试')
    }
    finally {
      submitting.value = false
    }
  }

  return {
    orderNo,
    overall,
    values,
    setSubScore,
    tags,
    setTags,
    images,
    addImage,
    removeImage,
    content,
    CONTENT_MAX,
    textCount,
    setContent,
    anonymous,
    toggleAnonymous,
    submitting,
    handleSubmit,
  }
}
