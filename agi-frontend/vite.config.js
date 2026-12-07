// Configuración de Vite (desarrollo y compilación) y de Vitest (pruebas) del front-end de AGI
import react from "@vitejs/plugin-react";
import { defineConfig } from "vitest/config";

export default defineConfig({
  plugins: [react()],
  // La aplicación se publica dentro de Spring Boot en http://localhost:8080/agi/app/
  base: "/agi/app/",
  build: {
    // El resultado de "npm run build" queda en los recursos estáticos de Spring Boot,
    // así la app se abre con solo ejecutar el back-end (no hace falta instalar Node.js)
    outDir: "../src/main/resources/static/app",
    emptyOutDir: true,
  },
  server: {
    port: 5173,
    // En desarrollo, las peticiones a /agi/api se envían al back-end de Spring Boot.
    // Así el navegador no bloquea las peticiones entre puertos distintos (CORS).
    proxy: { "/agi/api": "http://localhost:8080" },
  },
  test: {
    // jsdom simula el navegador para poder dibujar los componentes sin abrir Chrome
    environment: "jsdom",
    setupFiles: "./src/pruebas/configuracion.js",
    // Cada prueba empieza con las funciones simuladas limpias
    restoreMocks: true,
    unstubGlobals: true,
  },
});
