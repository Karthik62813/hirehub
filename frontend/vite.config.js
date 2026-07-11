import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// 'global: globalThis' is needed because sockjs-client references Node's `global`,
// which doesn't exist in the browser.
export default defineConfig({
  plugins: [react()],
  define: {
    global: 'globalThis',
  },
})
