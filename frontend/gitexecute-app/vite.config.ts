import { defineConfig } from 'vitest/config';
import react from '@vitejs/plugin-react';

// Em desenvolvimento o Vite repassa a API para o Spring (sem CORS).
// Hospedado separado (ex.: GitHub Pages), defina VITE_API_BASE_URL e habilite CORS no backend.
const api = ['/auth', '/users', '/repositories', '/branches', '/tasks', '/task-suggestions', '/subtasks', '/oauth', '/dashboard', '/pull-requests', '/activity', '/swagger-ui', '/v3/api-docs'];
const target = process.env.VITE_PROXY_TARGET ?? 'http://localhost:8080';

export default defineConfig({
  plugins: [react()],
  base: process.env.VITE_BASE ?? './',
  server: { port: 5173, proxy: Object.fromEntries(api.map((p) => [p, target])) },
  test: { environment: 'jsdom', globals: true },
});
