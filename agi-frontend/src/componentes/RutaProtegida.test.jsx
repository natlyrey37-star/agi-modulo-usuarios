// Pruebas de la protección de las pantallas internas (HU-11)
import { screen } from "@testing-library/react";
import { Route, Routes, useLocation } from "react-router";
import { describe, expect, it } from "vitest";
import { dibujarConSesion, USUARIO } from "../pruebas/utilidades";
import RutaProtegida from "./RutaProtegida";

// Pantalla de inicio de sesión simulada: muestra lo que recibe de RutaProtegida
function LoginSimulado() {
  const { state } = useLocation();
  return <p>Login {state?.mensaje ?? state?.desde}</p>;
}

const RUTAS = (
  <Routes>
    <Route path="/login" element={<LoginSimulado />} />
    <Route path="/guias/:idGuia" element={<RutaProtegida>Contenido privado</RutaProtegida>} />
  </Routes>
);

describe("RutaProtegida", () => {
  it("con sesión muestra el contenido", () => {
    dibujarConSesion(RUTAS, { ruta: "/guias/1", sesion: { usuario: USUARIO } });
    expect(screen.getByText("Contenido privado")).toBeInTheDocument();
  });

  it("sin sesión lleva al inicio de sesión y recuerda la pantalla pedida", () => {
    dibujarConSesion(RUTAS, { ruta: "/guias/1" });
    expect(screen.getByText("Login /guias/1")).toBeInTheDocument();
    expect(screen.queryByText("Contenido privado")).not.toBeInTheDocument();
  });

  it("mientras verifica la sesión no muestra el contenido ni redirige", () => {
    dibujarConSesion(RUTAS, { ruta: "/guias/1", sesion: { verificando: true } });
    expect(screen.getByRole("status")).toHaveTextContent("Verificando su sesión...");
    expect(screen.queryByText("Contenido privado")).not.toBeInTheDocument();
  });

  it("si la persona tocó Salir, le confirma que cerró la sesión", () => {
    dibujarConSesion(RUTAS, { ruta: "/guias/1", sesion: { cierreVoluntario: true } });
    expect(screen.getByText("Login Cerró la sesión correctamente.")).toBeInTheDocument();
  });
});
