import type { ITherapistLoginReq, ITherapistLoginResp } from '@/api/therapist/types'
import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { therapistLogin, therapistMiniLogin } from '@/api/therapist/auth'
import { useUserStore } from './user'

// 08 §3.1 技师端登录响应为 Sa-Token 单 token（token + expiresIn），无双 token 模式
const tokenInfoState: ITherapistLoginResp = {
  token: '',
  expiresIn: 0,
  isNew: false,
  therapistId: '',
}

/** 获取微信登录凭证（uni.login，与业务无关） */
function getWxCode() {
  return new Promise<UniApp.LoginRes>((resolve, reject) => {
    uni.login({
      provider: 'weixin',
      success: res => resolve(res),
      fail: err => reject(new Error(err)),
    })
  })
}

/** 单 token 判定（08 §3.1 therapist login/mini-login 响应） */
function isSingle(val: ITherapistLoginResp) {
  return 'token' in val && !('refreshToken' in val)
}

export const useTokenStore = defineStore(
  'token',
  () => {
    const tokenInfo = ref<ITherapistLoginResp>({ ...tokenInfoState })

    // 时间戳 ref 作为响应式依赖，确保过期判断实时
    const nowTime = ref(Date.now())
    const updateNowTime = () => {
      nowTime.value = Date.now()
      return useTokenStore()
    }

    const setTokenInfo = (val: ITherapistLoginResp) => {
      updateNowTime()
      tokenInfo.value = val
      const now = Date.now()
      if (isSingle(val)) {
        // 单 token：存过期时间
        const expireTime = now + val.expiresIn * 1000
        uni.setStorageSync('accessTokenExpireTime', expireTime)
      }
    }

    const isTokenExpired = computed(() => {
      if (!isSingle(tokenInfo.value) || !tokenInfo.value.token) {
        return true
      }
      const now = nowTime.value
      const expireTime = uni.getStorageSync('accessTokenExpireTime')
      if (!expireTime) {
        return true
      }
      return now >= expireTime
    })

    // 单 token 模式无 refresh token，始终视为过期（不启用刷新）
    const isRefreshTokenExpired = computed(() => true)

    async function _postLogin(res: ITherapistLoginResp) {
      setTokenInfo(res)
      const userStore = useUserStore()
      try {
        await userStore.fetchUserInfo()
      }
      catch (error) {
        await logout()
        throw error
      }
    }

    /** 手机号 + 验证码登录（08 §3.1 POST /api/v1/therapist/auth/login） */
    const login = async (loginForm: ITherapistLoginReq) => {
      try {
        const res = await therapistLogin(loginForm)
        await _postLogin(res)
        uni.showToast({ title: '登录成功', icon: 'success' })
        return res
      }
      catch (error) {
        console.error('登录失败:', error)
        uni.showToast({ title: '登录失败，请重试', icon: 'error' })
        throw error
      }
      finally {
        updateNowTime()
      }
    }

    /** 微信一键登录（08 §3.1 POST /api/v1/therapist/auth/mini-login，M1 Mock） */
    const wxLogin = async () => {
      try {
        const wxCode = await getWxCode()
        const res = await therapistMiniLogin({ code: wxCode.code })
        await _postLogin(res)
        uni.showToast({ title: '登录成功', icon: 'success' })
        return res
      }
      catch (error) {
        console.error('微信登录失败:', error)
        uni.showToast({ title: '微信登录失败，请重试', icon: 'error' })
        throw error
      }
      finally {
        updateNowTime()
      }
    }

    /**
     * 退出登录：08 §3.1 未提供 therapist logout 契约，仅清本地登录态。
     */
    const logout = async () => {
      updateNowTime()
      uni.removeStorageSync('accessTokenExpireTime')
      uni.removeStorageSync('refreshTokenExpireTime')
      uni.removeStorageSync('token')
      tokenInfo.value = { ...tokenInfoState }
      const userStore = useUserStore()
      userStore.clearUserInfo()
    }

    const refreshToken = async () => {
      // 技师端单 token 模式不支持刷新
      throw new Error('单 token 模式不支持刷新 token')
    }

    const getValidToken = computed(() => {
      if (isTokenExpired.value) {
        return ''
      }
      return isSingle(tokenInfo.value) ? tokenInfo.value.token : ''
    })

    const hasLoginInfo = computed(() => {
      return isSingle(tokenInfo.value) && !!tokenInfo.value.token
    })

    const hasValidLogin = computed(() => {
      return hasLoginInfo.value && !isTokenExpired.value
    })

    const tryGetValidToken = async (): Promise<string> => {
      updateNowTime()
      return getValidToken.value
    }

    return {
      // 核心 API
      login,
      wxLogin,
      logout,

      // 认证状态
      hasLogin: hasValidLogin,

      // 内部
      refreshToken,
      tryGetValidToken,
      validToken: getValidToken,

      // 调试
      tokenInfo,
      setTokenInfo,
      updateNowTime,
    }
  },
  {
    persist: true,
  },
)
