import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 开发期把 /api 代理到后端，避免 CORS；生产用 nginx 做同样的转发
export default defineConfig({
  plugins: [vue()],
  build: {
    // Element Plus 全量引入约 950 KB（gzip 306 KB），先接受；后续可改按需引入
    chunkSizeWarningLimit: 1200,
    // 把 vue 运行时和 element-plus 拆开，避免单文件过大的警告，也利于浏览器缓存
    rollupOptions: {
      output: {
        manualChunks: {
          vue: ['vue', 'vue-router', 'pinia'],
          element: ['element-plus', '@element-plus/icons-vue'],
        },
      },
    },
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        // 默认代理到 java 版；VITE_API_TARGET=http://localhost:8082 可以接到 python 版（契约一致，前端不改）
        target: process.env.VITE_API_TARGET || 'http://localhost:8081',
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ''),
      },
    },
  },
})
