import react from '@vitejs/plugin-react';
import { defineConfig } from 'vite';
const apiTarget = process.env.API_PROXY_TARGET || 'http://127.0.0.1:8080';
export default defineConfig({
  plugins: [react()],
  server: { host: '127.0.0.1', proxy: { '/api': apiTarget } },
  preview: { host: '127.0.0.1', proxy: { '/api': apiTarget } },
  test: {
    environment: 'jsdom',
    setupFiles: ['./src/test-setup.js'],
    include: ['src/**/*.test.{js,jsx}'],
  },
});
