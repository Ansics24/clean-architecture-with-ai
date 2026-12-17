import vue from '@vitejs/plugin-vue'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      // Forward API calls to the Spring Boot backend so the browser sees one origin.
      '/api': 'http://localhost:8080',
    },
  },
})
