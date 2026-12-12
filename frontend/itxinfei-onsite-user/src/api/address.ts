import { http } from '@/utils/request'

/** 地址项（UserAddressResp） */
export interface IUserAddress {
  id: string
  name: string
  mobile: string
  province: string
  city: string
  district: string
  street: string
  address: string
  longitude: number | null
  latitude: number | null
  isDefault: number
}

/** 新建地址请求（UserAddressCreateReq） */
export interface IAddressCreateReq {
  name: string
  mobile: string
  province?: string
  city: string
  district?: string
  street?: string
  address: string
  longitude?: number
  latitude?: number
  isDefault?: boolean
}

/** 地址簿列表（08 §2.9 GET /api/v1/user/address/list） */
export function getAddressList() {
  return http.get<IUserAddress[]>('/api/v1/user/address/list')
}

/** 新建地址（08 §2.9 POST /api/v1/user/address/create） */
export function createAddress(data: IAddressCreateReq) {
  return http.post<string>('/api/v1/user/address/create', data)
}

/** 编辑地址（08 §2.9 PUT /api/v1/user/address/{id}） */
export function updateAddress(id: string, data: Partial<IAddressCreateReq>) {
  return http.put<void>(`/api/v1/user/address/${id}`, data)
}

/** 删除地址（08 §2.9 DELETE /api/v1/user/address/{id}） */
export function deleteAddress(id: string) {
  return http.delete<void>(`/api/v1/user/address/${id}`)
}

/** 设为默认地址（08 §2.9 POST /api/v1/user/address/{id}/set-default） */
export function setDefaultAddress(id: string) {
  return http.post<void>(`/api/v1/user/address/${id}/set-default`)
}
