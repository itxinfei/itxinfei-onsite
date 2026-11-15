// 商户端认证状态（08 §4.1）：token 由 utils/request 管理，此处只管用户态
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getMerchantInfo } from '@/api/merchant'
import type { IMerchantInfoResp, IMerchantLoginResp } from '@/api/merchant'
import { clearToken } from '@/utils/request'

export const useAuthStore = defineStore('auth', () => {
  /** 登录响应中的子账号信息（内存态，刷新后需重新拉商户信息） */
  const session = ref<IMerchantLoginResp | null>(null)
  /** 商户详细信息（08 §4.7 GET /merchant/info） */
  const merchantInfo = ref<IMerchantInfoResp | null>(null)
  const loaded = ref(false)

  /** 登录成功后保存会话 */
  function setSession(resp: IMerchantLoginResp) {
    session.value = resp
  }

  /** 拉取商户信息（布局/设置页共用） */
  async function loadMerchantInfo() {
    merchantInfo.value = await getMerchantInfo()
    loaded.value = true
    return merchantInfo.value
  }

  /** 登录后初始化 */
  async function init() {
    await loadMerchantInfo()
  }

  function logout() {
    clearToken()
    session.value = null
    merchantInfo.value = null
    loaded.value = false
  }

  return { session, merchantInfo, loaded, setSession, loadMerchantInfo, init, logout }
})