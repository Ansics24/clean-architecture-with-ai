import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    // Forward API calls to the backend so the frontend needs no CORS setup.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
