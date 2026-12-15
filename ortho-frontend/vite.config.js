import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import AutoImport from 'unplugin-auto-import/vite'
import Components from 'unplugin-vue-components/vite'
import { ElementPlusResolver } from 'unplugin-vue-components/resolvers'
import viteCompression from 'vite-plugin-compression'

export default defineConfig({
  plugins: [
    vue(),
    // Element Plus 按需自动引入（组件与 ElMessage 等 API），大幅减小包体积
    AutoImport({ resolvers: [ElementPlusResolver()] }),
    Components({ resolvers: [ElementPlusResolver()] }),
    // 预生成 .gz 文件，配合 nginx gzip_static，缓解 1 Mbps 带宽首屏压力
    viteCompression({ algorithm: 'gzip', threshold: 10240, deleteOriginFile: false }),
  ],
  server: {
    port: 5173,
    // 开发期代理：解决跨域；生产环境由 nginx 同源反向代理 /api
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
  build: {
    chunkSizeWarningLimit: 700,
  },
})
