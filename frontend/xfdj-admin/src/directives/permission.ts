import type { Directive } from 'vue'
import { useAuthStore } from '@/store/auth'

/**
 * 按钮级权限指令：v-permission="'order:force-cancel'"
 * 无权限则移除元素（权限码来源 14.sql sys_permission，不发明码）
 */
export const permission: Directive<HTMLElement, string> = {
  mounted(el, binding) {
    const auth = useAuthStore()
    if (binding.value && !auth.hasPermission(binding.value)) {
      el.parentNode?.removeChild(el)
    }
  },
}
