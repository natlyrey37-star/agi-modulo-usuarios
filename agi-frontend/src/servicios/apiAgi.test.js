// Pruebas de la comunicación con el servicio web (fetch simulado)
import { describe, expect, it, vi } from "vitest";
import { simularApi, USUARIO } from "../pruebas/utilidades";
import {
  consultarSesion,
  ingresar,
  obtenerGuias,
  obtenerProgresoGuia,
  registrarAvance,
  registrarUsuario,
  salir,
} from "./apiAgi";

const URL_INGRESAR = "POST /agi/api/autenticacion/ingresar";
const URL_REGISTRO = "POST /agi/api/autenticacion/registro";
const URL_SESION = "GET /agi/api/autenticacion/sesion";

describe("Servicio de inicio de sesión", () => {
  it("envía el usuario y la contraseña en JSON y devuelve el usuario autenticado", async () => {
    const fetchSimulado = simularApi({
      [URL_INGRESAR]: { cuerpo: { mensaje: "Autenticación satisfactoria.", usuario: USUARIO } },
    });

    await expect(ingresar("rosa.pardo@correo.com", "Rosa2026")).resolves.toEqual(USUARIO);

    const [, opciones] = fetchSimulado.mock.calls[0];
    expect(opciones.headers["Content-Type"]).toBe("application/json");
    expect(JSON.parse(opciones.body)).toEqual({ usuario: "rosa.pardo@correo.com", contrasena: "Rosa2026" });
  });

  it("lanza un error 401 con el mensaje del servicio si la autenticación falla", async () => {
    simularApi({
      [URL_INGRESAR]: {
        estado: 401,
        cuerpo: { detail: "Error en la autenticación: el usuario o la contraseña no son correctos." },
      },
    });

    await expect(ingresar("rosa.pardo@correo.com", "errada")).rejects.toMatchObject({
      estado: 401,
      message: "Error en la autenticación: el usuario o la contraseña no son correctos.",
    });
  });
});

describe("Servicio de registro", () => {
  it("entrega los errores de cada campo cuando un dato está repetido (409)", async () => {
    const errores = { correo: "Ya existe un usuario registrado con ese correo." };
    simularApi({ [URL_REGISTRO]: { estado: 409, cuerpo: { detail: errores.correo, errores } } });

    await expect(registrarUsuario({})).rejects.toMatchObject({ estado: 409, errores });
  });
});

describe("Sesión y conexión", () => {
  it("devuelve null si no hay sesión (401)", async () => {
    simularApi({ [URL_SESION]: { estado: 401, cuerpo: { detail: "No hay una sesión iniciada." } } });
    await expect(consultarSesion()).resolves.toBeNull();
  });

  it("cierra la sesión aunque la respuesta no tenga contenido (204)", async () => {
    simularApi({ "POST /agi/api/autenticacion/salir": { estado: 204 } });
    await expect(salir()).resolves.toBeNull();
  });

  it("muestra un mensaje claro si el servidor está apagado", async () => {
    vi.stubGlobal("fetch", vi.fn().mockRejectedValue(new TypeError("Failed to fetch")));
    await expect(obtenerGuias()).rejects.toThrow(/No fue posible conectarse con el servidor/);
  });

  it("muestra el código HTTP si la respuesta de error no es JSON", async () => {
    vi.stubGlobal("fetch", vi.fn().mockResolvedValue(new Response("<h1>Error</h1>", { status: 500 })));
    await expect(obtenerGuias()).rejects.toThrow("Ocurrió un error (código 500).");
  });

  it("filtra las guías por categoría", async () => {
    const fetchSimulado = simularApi({ "GET /agi/api/guias?categoria=2": { cuerpo: [] } });
    await obtenerGuias(2);
    expect(fetchSimulado).toHaveBeenCalledOnce();
  });
});

describe("Servicio de progreso (versión 6.0)", () => {
  it("guarda el avance con PUT y el estado en JSON", async () => {
    const avance = { idGuia: 2, estado: "completada" };
    const fetchSimulado = simularApi({ "PUT /agi/api/progreso/guias/2": { cuerpo: avance } });

    await expect(registrarAvance(2, "completada")).resolves.toEqual(avance);

    const [, opciones] = fetchSimulado.mock.calls[0];
    expect(opciones.method).toBe("PUT");
    expect(JSON.parse(opciones.body)).toEqual({ estado: "completada" });
  });

  it("devuelve null si la persona todavía no ha abierto la guía (404)", async () => {
    simularApi({ "GET /agi/api/progreso/guias/3": { estado: 404, cuerpo: { detail: "No hay avance." } } });
    await expect(obtenerProgresoGuia(3)).resolves.toBeNull();
  });

  it("sin sesión el servicio de progreso responde 401", async () => {
    simularApi({ "GET /agi/api/progreso/guias/3": { estado: 401, cuerpo: { detail: "Inicie sesión." } } });
    await expect(obtenerProgresoGuia(3)).rejects.toMatchObject({ estado: 401 });
  });
});
