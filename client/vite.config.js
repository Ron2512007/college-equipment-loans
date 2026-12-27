import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// The browser only talks to this address. Requests to /api are passed on to the Spring Boot server,
// so the session cookie works and the server needs no CORS settings.
const proxy = { '/api': 'http://localhost:8081' };

export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true, proxy },
  preview: { port: 5173, strictPort: true, proxy },
});
