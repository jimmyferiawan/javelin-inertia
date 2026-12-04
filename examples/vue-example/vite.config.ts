import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// Build output lands on the Spring Boot classpath, and the manifest is what
// javelin.inertia.vite.manifest-path reads in production.
export default defineConfig({
  plugins: [vue()],
  build: {
    manifest: true,
    outDir: 'src/main/resources/static',
    emptyOutDir: true,
    rollupOptions: {
      input: 'src/main.ts'
    }
  }
})
