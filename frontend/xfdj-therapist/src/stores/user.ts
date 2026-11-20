import type { IUserInfoRes } from '@/api/types/login'
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getProfile } from '@/api/therapist/profile'

// 初始化状态
const userInfoState: IUserInfoRes = {
  userId: -1,
  username: '',
  nickname: '',
  avatar: '/static/images/default-avatar.png',
}

export const useUserStore = defineStore(
  'user',
  () => {
    // 用户信息
    const userInfo = ref<IUserInfoRes>({ ...userInfoState })
    // 设置用户信息
    const setUserInfo = (val: IUserInfoRes) => {
      // 若头像为空 则使用默认头像
      if (!val.avatar) {
        val.avatar = userInfoState.avatar
      }
      userInfo.value = val
    }
    const setUserAvatar = (avatar: string) => {
      userInfo.value.avatar = avatar
    }
    // 删除用户信息
    const clearUserInfo = () => {
      userInfo.value = { ...userInfoState }
      uni.removeStorageSync('user')
    }

    /**
     * 获取技师资料（08 §3.8 GET /api/v1/therapist/profile），映射到 userInfo。
     * 技师端无 RBAC 角色，roles 留空（tabbar 取不到即所有用户可见）。
     * profile.id 为雪花 ID（String 出参，10 §1），不映射进 number userId 以免精度丢失。
     */
    const fetchUserInfo = async () => {
      const profile = await getProfile()
      setUserInfo({
        userId: -1,
        username: profile.mobile,
        nickname: profile.name,
        avatar: profile.avatar ?? userInfoState.avatar,
      })
      return userInfo.value
    }

    return {
      userInfo,
      clearUserInfo,
      fetchUserInfo,
      setUserInfo,
      setUserAvatar,
    }
  },
  {
    persist: true,
  },
)
