// Funciones de apoyo que comparten las pruebas
import { render } from "@testing-library/react";
import { MemoryRouter } from "react-router";
import { vi } from "vitest";
import { ContextoSesion } from "../contexto/ContextoSesion";

/** Usuario que devolvería el servicio web después de iniciar sesión. */
export const USUARIO = { idUsuario: 8, nombres: "Rosa Elena", correo: "rosa.pardo@correo.com" };

/**
 * Dibuja un componente dentro de un enrutador en memoria y con una sesión simulada.
 *
 * @param elemento componente que se quiere probar
 * @param opciones ruta inicial (texto u objeto con state) y datos de la sesión
 */
export function dibujarConSesion(elemento, { ruta = "/", sesion = {} } = {}) {
  const valorSesion = {
    usuario: null,
    verificando: false,
    cierreVoluntario: false,
    iniciarSesion: vi.fn(),
    cerrarSesion: vi.fn(),
    ...sesion,
  };
  render(
    <ContextoSesion.Provider value={valorSesion}>
      <MemoryRouter initialEntries={[ruta]}>{elemento}</MemoryRouter>
    </ContextoSesion.Provider>
  );
  return valorSesion;
}

/**
 * Reemplaza fetch por un servidor simulado.
 *
 * @param respuestas objeto { "POST /agi/api/...": { estado, cuerpo } }
 * @returns función simulada, para revisar qué peticiones se hicieron
 */
export function simularApi(respuestas) {
  const fetchSimulado = vi.fn(async (url, opciones = {}) => {
    const clave = `${opciones.method ?? "GET"} ${url}`;
    const respuesta = respuestas[clave];
    if (!respuesta) {
      throw new Error(`La prueba no esperaba la petición ${clave}`);
    }
    const { estado = 200, cuerpo = null } = respuesta;
    return new Response(estado === 204 ? null : JSON.stringify(cuerpo), { status: estado });
  });
  vi.stubGlobal("fetch", fetchSimulado);
  return fetchSimulado;
}
