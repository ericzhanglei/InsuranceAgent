import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    port: 3002,
    proxy: {
      '/api/v1/regulations': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/parsing': {
        target: 'http://localhost:8082',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/rules': {
        target: 'http://localhost:8083',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/compliance': {
        target: 'http://localhost:8084',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/products': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/data-collection': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/companies': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/excel-import': {
        target: 'http://localhost:8085',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/clause-generation': {
        target: 'http://localhost:8086',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/templates': {
        target: 'http://localhost:8086',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/historical-clauses': {
        target: 'http://localhost:8086',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1/ai': {
        target: 'http://localhost:8000',
        changeOrigin: true,
        rewrite: (path) => path
      },
      '/api/v1': {
        target: 'http://localhost:8081',
        changeOrigin: true,
        rewrite: (path) => path
      }
    }
  }
})

