import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// Build output lands on the Spring Boot classpath, and the manifest is what
// javelin.inertia.vite.manifest-path reads in production.
export default defineConfig({
  plugins: [react()],
  build: {
    manifest: true,
    outDir: 'src/main/resources/static',
    emptyOutDir: true,
    rollupOptions: {
      input: 'src/main.tsx'
    }
  }
})
