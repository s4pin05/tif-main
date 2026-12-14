import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// En desarrollo, el proxy imita lo que hace Vercel en producción (vercel.json):
// el navegador siempre habla con el mismo origen y las rutas del backend se reenvían.
const BACKEND = process.env.BACKEND_URL || "http://localhost:8080";

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      "/api": { target: BACKEND, changeOrigin: false },
      "/auth": { target: BACKEND, changeOrigin: false },
      "/oauth2": { target: BACKEND, changeOrigin: false },
      "/login/oauth2": { target: BACKEND, changeOrigin: false },
    },
  },
});
