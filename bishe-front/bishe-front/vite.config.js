import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'
// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    proxy: {
      "/api": {
        target: "http://localhost:10010",
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/api/, ""),
      },
      "/file": {
        target: "http://localhost:10010",
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/file/, "/file"), // 明确保留路径
      },
      "/image": {
        target: "http://localhost:10010",
        changeOrigin: true,
        rewrite: (path) => path.replace(/^\/image/, "/image"), // 明确保留路径
      }
    }
  }
});