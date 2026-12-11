// Pruebas de integración: la aplicación completa con el servicio web simulado.
// Recorren lo mismo que haría una persona: iniciar sesión, seguir una guía y salir.
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { beforeEach, describe, expect, it } from "vitest";
import App from "./App";
import { simularApi, USUARIO } from "./pruebas/utilidades";

const GUIA = {
  idGuia: 1,
  titulo: "Hacer una llamada",
  categoria: "comunicación",
  totalPasos: 2,
  pasos: [
    { numeroPaso: 1, tituloPaso: "Abra el teléfono", instruccion: "Toque el ícono verde." },
    { numeroPaso: 2, tituloPaso: "Marque el número", instruccion: "Toque los números uno por uno." },
  ],
};

const SIN_SESION = {
  "GET /agi/api/autenticacion/sesion": { estado: 401, cuerpo: { detail: "No hay una sesión iniciada." } },
};
const CON_SESION = { "GET /agi/api/autenticacion/sesion": { cuerpo: USUARIO } };
const CATALOGO = {
  "GET /agi/api/categorias": { cuerpo: [{ idCategoria: 1, nombreCategoria: "comunicación" }] },
  "GET /agi/api/guias": { cuerpo: [GUIA] },
  "GET /agi/api/guias?categoria=1": { cuerpo: [GUIA] },
  "GET /agi/api/guias/1": { cuerpo: GUIA },
  // Servicio de progreso (versión 6.0)
  "GET /agi/api/progreso": { cuerpo: [] },
  "GET /agi/api/progreso/resumen": {
    cuerpo: { totalGuias: 1, completadas: 0, enCurso: 0, sinEmpezar: 1, porcentajeAvance: 0 },
  },
  "GET /agi/api/progreso/guias/1": { estado: 404, cuerpo: { detail: "No hay avance registrado en la guía 1." } },
  "PUT /agi/api/progreso/guias/1": { cuerpo: { idGuia: 1, estado: "en curso" } },
};
const INGRESO_CORRECTO = {
  "POST /agi/api/autenticacion/ingresar": {
    cuerpo: { mensaje: "Autenticación satisfactoria.", usuario: USUARIO },
  },
};

// Abre la aplicación en una dirección, como si se escribiera en el navegador
function abrirEn(ruta) {
  window.history.pushState({}, "", `/agi/app${ruta}`);
  render(<App />);
}

async function ingresarConDatos() {
  await userEvent.type(await screen.findByLabelText("Correo electrónico"), "rosa.pardo@correo.com");
  await userEvent.type(screen.getByLabelText("Contraseña"), "Rosa2026");
  await userEvent.click(screen.getByRole("button", { name: "Ingresar" }));
}

beforeEach(() => {
  window.history.replaceState({}, "", "/");
});

describe("Inicio de sesión", () => {
  it("con autenticación satisfactoria abre el panel con el saludo y las guías", async () => {
    simularApi({ ...SIN_SESION, ...INGRESO_CORRECTO, ...CATALOGO });
    abrirEn("/login");
    await ingresarConDatos();

    expect(await screen.findByRole("heading", { name: "Hola, Rosa" })).toBeInTheDocument();
    expect(await screen.findByText("Hacer una llamada")).toBeInTheDocument();
  });

  it("con error en la autenticación abre la pantalla de error y permite reintentar", async () => {
    simularApi({
      ...SIN_SESION,
      "POST /agi/api/autenticacion/ingresar": { estado: 401, cuerpo: { detail: "Error en la autenticación" } },
    });
    abrirEn("/login");
    await ingresarConDatos();

    expect(await screen.findByRole("heading", { name: "Error al iniciar sesión" })).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "Reintentar" }));
    expect(screen.getByRole("button", { name: "Ingresar" })).toBeInTheDocument();
  });

  it("con los campos vacíos avisa y no llama al servicio de ingreso", async () => {
    const fetchSimulado = simularApi(SIN_SESION);
    abrirEn("/login");
    await userEvent.click(await screen.findByRole("button", { name: "Ingresar" }));

    expect(screen.getByLabelText("Correo electrónico")).toHaveAccessibleDescription("Escriba su correo.");
    expect(fetchSimulado).toHaveBeenCalledOnce(); // solo la consulta inicial de la sesión
  });

  it("después de ingresar vuelve a la guía que se había pedido", async () => {
    simularApi({ ...SIN_SESION, ...INGRESO_CORRECTO, ...CATALOGO });
    abrirEn("/guias/1");
    await ingresarConDatos();

    expect(await screen.findByText("Abra el teléfono")).toBeInTheDocument();
  });
});

describe("Uso de la aplicación con la sesión iniciada", () => {
  it("recorre una guía hasta la felicitación y guarda el avance", async () => {
    const fetchSimulado = simularApi({ ...CON_SESION, ...CATALOGO });
    abrirEn("/");
    await userEvent.click(await screen.findByText("Hacer una llamada"));

    expect(await screen.findByText("Paso 1 de 2")).toBeInTheDocument();
    expect(screen.getByRole("button", { name: "Anterior" })).toBeDisabled();
    await userEvent.click(screen.getByRole("button", { name: "Siguiente" }));
    expect(screen.getByText("Marque el número")).toBeInTheDocument();
    await userEvent.click(screen.getByRole("button", { name: "Terminar" }));
    expect(screen.getByRole("heading", { name: "¡Lo logró!" })).toBeInTheDocument();

    // Al abrir la guía queda "en curso" y al terminarla queda "completada"
    const estadosEnviados = fetchSimulado.mock.calls
      .filter(([url, opciones]) => url === "/agi/api/progreso/guias/1" && opciones.method === "PUT")
      .map(([, opciones]) => JSON.parse(opciones.body).estado);
    expect(estadosEnviados).toEqual(["en curso", "completada"]);
  });

  it("muestra el avance de la persona en el panel", async () => {
    simularApi({
      ...CON_SESION,
      ...CATALOGO,
      "GET /agi/api/progreso": { cuerpo: [{ idGuia: 1, estado: "completada" }] },
      "GET /agi/api/progreso/resumen": {
        cuerpo: { totalGuias: 1, completadas: 1, enCurso: 0, sinEmpezar: 0, porcentajeAvance: 100 },
      },
    });
    abrirEn("/");

    expect(await screen.findByRole("heading", { name: "Mi avance" })).toBeInTheDocument();
    expect(screen.getByRole("progressbar", { name: "Avance total: 100 %" })).toBeInTheDocument();
    expect(await screen.findByText("✓ Completada")).toBeInTheDocument();
  });

  it("si el servicio de progreso falla, el catálogo se sigue mostrando", async () => {
    simularApi({
      ...CON_SESION,
      ...CATALOGO,
      "GET /agi/api/progreso/resumen": { estado: 500, cuerpo: { detail: "Error interno." } },
    });
    abrirEn("/");

    expect(await screen.findByText("Hacer una llamada")).toBeInTheDocument();
    expect(screen.queryByRole("heading", { name: "Mi avance" })).not.toBeInTheDocument();
  });

  it("filtra las guías por categoría", async () => {
    const fetchSimulado = simularApi({ ...CON_SESION, ...CATALOGO });
    abrirEn("/");
    const filtro = await screen.findByRole("button", { name: "Comunicación" });
    await userEvent.click(filtro);

    expect(filtro).toHaveAttribute("aria-pressed", "true");
    expect(fetchSimulado).toHaveBeenCalledWith("/agi/api/guias?categoria=1", expect.anything());
  });

  it("al tocar Salir cierra la sesión y vuelve al inicio de sesión", async () => {
    simularApi({ ...CON_SESION, ...CATALOGO, "POST /agi/api/autenticacion/salir": { estado: 204 } });
    abrirEn("/");
    await userEvent.click(await screen.findByRole("button", { name: "Salir" }));

    expect(await screen.findByText("Cerró la sesión correctamente.")).toBeInTheDocument();
  });

  it("una dirección que no existe muestra la página no encontrada", async () => {
    simularApi(CON_SESION);
    abrirEn("/no-existe");
    expect(await screen.findByRole("heading", { name: "No encontramos esta página" })).toBeInTheDocument();
  });
});
