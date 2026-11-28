import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import {
  createEmergencyContact,
  deleteEmergencyContact,
  getCurrentTrip,
  getEmergencyContacts,
  RELATIONSHIP_MAP,
  setDefaultEmergencyContact,
  shareTrip,
  updateEmergencyContact,
} from '@/api/safety'
import type { EmergencyContactFormPayload, IEmergencyContact } from '@/api/safety'
import { errorMessage, getGps } from '@/utils/safety'

/**
 * 紧急联系人页的数据与接口逻辑（08 §5.28）：列表加载 / 默认切换 / 删除 / 新增编辑 / 行程分享。
 * 约定：页面只提供 `say` 提示通道，本 composable 不直接碰 UI 组件。
 */

interface Contact {
  id: string
  name: string
  rel: string
  phone: string
  isDefault: boolean
  avatar: string
}

const AVATARS = ['/static/proto/avatars/avatar-w1.jpg', '/static/proto/avatars/avatar-w2.jpg']

/** 关系标签反查码值（编辑回填用，与 RELATIONSHIP_MAP 同源） */
const REL_LABEL_TO_VALUE: Record<string, number> = Object.fromEntries(
  Object.entries(RELATIONSHIP_MAP).map(([value, label]) => [label, Number(value)]),
)

export function useEmergency(say: (msg: string) => void) {
  /* 示例联系人（接口无数据时回退，保持原型观感） */
  const fallback = ref<Contact[]>([
    { id: '1', name: '王芳', rel: '母亲', phone: '138****1234', isDefault: true, avatar: '/static/proto/avatars/avatar-w1.jpg' },
    { id: '2', name: '李雷', rel: '朋友', phone: '139****5678', isDefault: false, avatar: '/static/proto/avatars/avatar-w2.jpg' },
  ])

  /** 真实联系人（08 §5.28） */
  const remote = ref<Contact[]>([])
  const usingRemote = ref(false)

  /** 进行中行程（08 §5.28 current-trip）：状态域 status∈[2,5] 内才允许一键报警/行程分享 */
  const hasTrip = ref(false)

  /* 新增 / 编辑表单（页内视图切换，私有子组件 contact-form.vue；无独立原型页） */
  const formRef = ref<{ submit: () => void } | null>(null)
  const editing = ref(false)
  const editingId = ref('')
  const formName = ref('')
  const formRel = ref(-1)
  const submitting = ref(false)

  const source = computed(() => (usingRemote.value ? remote.value : fallback.value))
  const isFull = computed(() => source.value.length >= 3)

  function toContact(c: IEmergencyContact, i: number): Contact {
    return {
      id: c.id,
      name: c.contactName,
      rel: RELATIONSHIP_MAP[c.relationship] || '其他',
      phone: c.mobileMasked,
      isDefault: c.isDefault === 1,
      // 后端不下发头像，延用原型头像位（UI 占位，不新增字段）
      avatar: AVATARS[i % AVATARS.length],
    }
  }

  async function loadContacts() {
    try {
      const list = await getEmergencyContacts()
      if (Array.isArray(list)) {
        remote.value = list.map(toContact)
        usingRemote.value = true
      }
    }
    catch (e) {
      console.error('加载紧急联系人失败:', e)
    }
    try {
      hasTrip.value = !!(await getCurrentTrip())
    }
    catch (e) {
      // 未登录/无进行中订单均按不可用处理，后端仍会二次校验状态域
      hasTrip.value = false
      console.error('加载当前行程失败:', e)
    }
  }

  onLoad(loadContacts)

  /* 设为默认（1 条默认，互斥；接口失败回退本地态） */
  async function setDefault(id: string) {
    if (!usingRemote.value) {
      fallback.value.forEach((c) => {
        c.isDefault = c.id === id
      })
      say('已设为默认联系人')
      return
    }
    try {
      await setDefaultEmergencyContact(id)
      await loadContacts()
      say('已设为默认联系人')
    }
    catch (e) {
      console.error('设为默认联系人失败:', e)
    }
  }

  /** 删除（默认联系人需二次确认：删除后报警短信无默认接收人） */
  async function remove(c: Contact) {
    if (!usingRemote.value) {
      say('删除默认联系人需二次确认：删除后报警短信无默认接收人')
      return
    }
    try {
      const res = await uni.showModal({
        title: '删除联系人',
        content: c.isDefault
          ? '该联系人为默认接收人，删除后报警短信将无默认接收人，确认删除？'
          : `确认删除「${c.name}」？`,
      })
      if (!res.confirm)
        return
    }
    catch {
      return
    }
    try {
      await deleteEmergencyContact(c.id)
      await loadContacts()
      say('已删除')
    }
    catch (e) {
      console.error('删除联系人失败:', e)
    }
  }

  /** 打开新增表单（未登录演示态不给假成功，口径同 address 页） */
  function openCreate() {
    if (!usingRemote.value) {
      say('当前为演示数据，登录后操作')
      return
    }
    if (isFull.value) {
      say('最多 3 位，请先删除')
      return
    }
    editingId.value = ''
    formName.value = ''
    formRel.value = -1
    editing.value = true
  }

  /** 打开编辑表单（列表仅脱敏手机号，手机号留空 = 不改） */
  function openEdit(c: Contact) {
    if (!usingRemote.value) {
      say('当前为演示数据，登录后操作')
      return
    }
    editingId.value = c.id
    formName.value = c.name
    formRel.value = REL_LABEL_TO_VALUE[c.rel] ?? -1
    editing.value = true
  }

  function closeForm() {
    submitting.value = false
    editing.value = false
  }

  async function submit(payload: EmergencyContactFormPayload) {
    if (submitting.value)
      return
    submitting.value = true
    try {
      if (payload.mode === 'create') {
        await createEmergencyContact(payload.data)
        say('联系人已新增')
      }
      else {
        await updateEmergencyContact(payload.id, payload.data)
        say('联系人已更新')
      }
      editing.value = false
      await loadContacts()
    }
    catch (e) {
      console.error('保存联系人失败:', e)
      say(errorMessage(e, '保存失败，请稍后重试'))
    }
    finally {
      submitting.value = false
    }
  }

  /** 行程分享（08 §5.28 share-trip）：推送当前行程给默认联系人，间隔 300s */
  async function shareCurrentTrip() {
    if (!hasTrip.value) {
      say('当前无进行中的订单，无可分享的行程')
      return
    }
    try {
      const resp = await shareTrip(await getGps())
      say(resp.message)
    }
    catch (e) {
      console.error('行程分享失败:', e)
      say(errorMessage(e, '行程分享失败，请稍后重试'))
    }
  }

  return {
    source,
    isFull,
    hasTrip,
    formRef,
    editing,
    editingId,
    formName,
    formRel,
    submitting,
    setDefault,
    remove,
    openCreate,
    openEdit,
    closeForm,
    submit,
    shareCurrentTrip,
  }
}
