import { privacyCall } from '@/api/order'
import type { IPrivacyCallResp } from '@/api/types/order'
import { errorMessage } from '@/utils/error'

/**
 * 虚拟号拨打联系技师（08 §2.5 POST /api/v1/user/order/{orderNo}/privacy-call）。
 *
 * 口径：隐私号 AXB，仅订单存续期可用；M1 Mock 通道（axbNo 由订单 ID 确定性生成、
 * 同单同号，expireAt 为 24h 后），M2 换真实运营商通道。绑定失败统一 24 码 90013。
 *
 * 交互：取中转号 → 二次确认弹窗展示号码与有效期 → 用户确认后调起系统拨号。
 * 列表页与详情页共用本方法，避免两处各写一遍（AGENTS §10）。
 */
export async function callTherapist(orderNo: string): Promise<void> {
  let resp: IPrivacyCallResp
  try {
    resp = await privacyCall(orderNo)
  }
  catch (err) {
    uni.showModal({
      title: '无法拨打',
      content: errorMessage(err, '虚拟号绑定失败，请稍后重试'),
      showCancel: false,
    })
    return
  }

  uni.showModal({
    title: '联系技师',
    content: `为保护双方隐私，请通过平台中转号联系：\n${resp.axbNo}\n有效期至 ${resp.expireAt}`,
    confirmText: '立即拨打',
    success: (res) => {
      if (!res.confirm)
        return
      uni.makePhoneCall({
        phoneNumber: resp.axbNo,
        fail: () => uni.showToast({ title: '拨打失败，请手动输入中转号', icon: 'none' }),
      })
    },
  })
}
