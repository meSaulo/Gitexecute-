import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// VITE_BASE: caminho do site no GitHub Pages (ex.: /gitexecute-landing/). Padrão './' funciona em qualquer pasta.
export default defineConfig({
  plugins: [react()],
  base: process.env.VITE_BASE ?? './',
});
