import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
export default defineConfig({
  plugins: [
    vue(),
    vueDevTools(),
  ],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    // 本地只跑前端，后端跑在共用中间件栈所在主机；/api/v1/** 原样转发，不做 rewrite
    // 可用 VITE_API_PROXY_TARGET 覆盖（默认 192.168.20.88:8080）
    proxy: {
      '/api': {
        target: process.env.VITE_API_PROXY_TARGET || 'http://192.168.20.88:8080',
        changeOrigin: true,
      },
    },
  },
})
