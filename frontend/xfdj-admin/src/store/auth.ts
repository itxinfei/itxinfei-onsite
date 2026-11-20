// 运营后台认证状态（08 §5.1）：token 由 utils/request 管理，此处只管用户态
import { defineStore } from 'pinia'
import { ref } from 'vue'
import { getAdminProfile, getAdminPermissions } from '@/api/admin'
import type { IAdminProfileResp, IAdminPermissionResp } from '@/api/admin'
import { clearToken } from '@/utils/request'

export const useAuthStore = defineStore('auth', () => {
  const profile = ref<IAdminProfileResp | null>(null)
  const permissions = ref<IAdminPermissionResp[]>([])
  /** 扁平权限码集合，供 v-permission / hasPermission 快速判定 */
  const permCodes = ref<Set<string>>(new Set())
  const loaded = ref(false)

  async function loadProfile() {
    profile.value = await getAdminProfile()
    return profile.value
  }

  async function loadPermissions() {
    permissions.value = await getAdminPermissions()
    permCodes.value = new Set(flattenPermCodes(permissions.value))
    loaded.value = true
    return permissions.value
  }

  /** 登录后初始化：拉取本人资料 + 权限菜单树；幂等（守卫与布局可重复调用） */
  async function init() {
    if (loaded.value) return
    await Promise.all([loadProfile(), loadPermissions()])
  }

  function hasPermission(code: string) {
    return permCodes.value.has(code)
  }

  function logout() {
    clearToken()
    profile.value = null
    permissions.value = []
    permCodes.value = new Set()
    loaded.value = false
  }

  return { profile, permissions, permCodes, loaded, loadProfile, loadPermissions, init, hasPermission, logout }
})

function flattenPermCodes(nodes: IAdminPermissionResp[]): string[] {
  const codes: string[] = []
  for (const node of nodes) {
    if (node.permCode)
      codes.push(node.permCode)
    if (node.children?.length)
      codes.push(...flattenPermCodes(node.children))
  }
  return codes
}