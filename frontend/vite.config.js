import { defineConfig } from 'vite'

const apiProxy = { '/urls': 'http://localhost:8081' }

export default defineConfig({
  server: { proxy: apiProxy },
  preview: { proxy: apiProxy },
})
