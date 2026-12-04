import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// L'interface compilée est copiée dans le .war : Tomcat la sert sur http://localhost:8080/gpc-rest/
export default defineConfig({
  plugins: [react()],
  base: "./",
  build: { outDir: "../gpc-rest/src/main/webapp", emptyOutDir: false },
  server: { port: 5173 },
});
