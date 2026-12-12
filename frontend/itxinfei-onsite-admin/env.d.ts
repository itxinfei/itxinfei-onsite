/// <reference types="vite/client" />

interface ImportMetaEnv {
  /** 后端接口基地址（08 §1 路径前缀）；未配置时走同源 /api */
  readonly VITE_API_BASE_URL?: string
}
