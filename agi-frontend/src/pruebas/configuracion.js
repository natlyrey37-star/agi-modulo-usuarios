// Se ejecuta antes de cada archivo de pruebas
import "@testing-library/jest-dom/vitest";
import { cleanup } from "@testing-library/react";
import { afterEach } from "vitest";

// Borra la pantalla al terminar cada prueba para que no afecte a la siguiente
afterEach(() => {
  cleanup();
});
