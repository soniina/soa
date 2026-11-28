import { defineConfig } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig({
  plugins: [vue()],
  base: './',
  server: {
    proxy: {
      '^/(human-beings|heroes)(/|\\?|$)': {
        target: 'https://localhost:28443',
        secure: false
      }
    }
  }
});
