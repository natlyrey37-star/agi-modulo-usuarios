// Pruebas de la pantalla Crear cuenta con el servicio de registro simulado (HU-02)
import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { Route, Routes, useLocation } from "react-router";
import { describe, expect, it } from "vitest";
import { dibujarConSesion, simularApi, USUARIO } from "../pruebas/utilidades";
import PaginaRegistro from "./PaginaRegistro";

const URL_REGISTRO = "POST /agi/api/autenticacion/registro";

function LoginSimulado() {
  return <p>{useLocation().state?.mensaje}</p>;
}

function dibujarRegistro() {
  dibujarConSesion(
    <Routes>
      <Route path="/registro" element={<PaginaRegistro />} />
      <Route path="/login" element={<LoginSimulado />} />
    </Routes>,
    { ruta: "/registro" }
  );
}

// Llena el formulario como lo haría una persona
async function llenarFormulario() {
  await userEvent.type(screen.getByLabelText("Nombres"), "Rosa Elena");
  await userEvent.type(screen.getByLabelText("Apellidos"), "Pardo");
  await userEvent.type(screen.getByLabelText("Cédula"), "52123456");
  await userEvent.type(screen.getByLabelText("Correo electrónico"), "rosa.pardo@correo.com");
  await userEvent.type(screen.getByLabelText("Fecha de nacimiento"), "1958-04-12");
  await userEvent.type(screen.getByLabelText("Contraseña"), "Rosa2026");
  await userEvent.type(screen.getByLabelText("Confirmar contraseña"), "Rosa2026");
}

describe("PaginaRegistro", () => {
  it("con el formulario vacío marca los siete campos y no llama al servicio", async () => {
    const fetchSimulado = simularApi({});
    dibujarRegistro();
    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));

    expect(screen.getByRole("alert")).toHaveTextContent("Revise los datos marcados en el formulario.");
    expect(screen.getByLabelText("Nombres")).toHaveAccessibleDescription("Escriba los nombres.");
    expect(screen.getByLabelText("Contraseña")).toHaveAccessibleDescription("Escriba una contraseña.");
    expect(fetchSimulado).not.toHaveBeenCalled();
  });

  it("con datos válidos registra la cuenta y lleva al inicio de sesión", async () => {
    const fetchSimulado = simularApi({
      [URL_REGISTRO]: { estado: 201, cuerpo: { mensaje: "Registro satisfactorio.", usuario: USUARIO } },
    });
    dibujarRegistro();
    await llenarFormulario();
    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));

    expect(await screen.findByText("Su cuenta quedó registrada. Ya puede iniciar sesión.")).toBeInTheDocument();
    expect(JSON.parse(fetchSimulado.mock.calls[0][1].body)).toMatchObject({
      cedula: "52123456",
      correo: "rosa.pardo@correo.com",
      fechaNacimiento: "1958-04-12",
    });
  });

  it("si el correo ya existe (409) muestra el mensaje debajo de ese campo", async () => {
    const mensaje = "Ya existe un usuario registrado con ese correo.";
    simularApi({ [URL_REGISTRO]: { estado: 409, cuerpo: { detail: mensaje, errores: { correo: mensaje } } } });
    dibujarRegistro();
    await llenarFormulario();
    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));

    expect(await screen.findByRole("alert")).toHaveTextContent(mensaje);
    expect(screen.getByLabelText("Correo electrónico")).toHaveAccessibleDescription(mensaje);
  });

  it("al corregir un campo desaparece su mensaje de error", async () => {
    simularApi({});
    dibujarRegistro();
    await userEvent.click(screen.getByRole("button", { name: "Registrarse" }));
    await userEvent.type(screen.getByLabelText("Nombres"), "R");
    expect(screen.getByLabelText("Nombres")).toBeValid();
  });
});
