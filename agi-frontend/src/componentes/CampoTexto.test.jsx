// Pruebas del campo de formulario: etiqueta, escritura y accesibilidad del error
import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import CampoTexto from "./CampoTexto";

describe("CampoTexto", () => {
  it("asocia la etiqueta con la caja de texto", () => {
    render(<CampoTexto etiqueta="Cédula" nombre="cedula" valor="52123456" onChange={() => {}} />);
    expect(screen.getByLabelText("Cédula")).toHaveValue("52123456");
  });

  it("avisa cada vez que la persona escribe", async () => {
    const manejarCambio = vi.fn();
    render(<CampoTexto etiqueta="Cédula" nombre="cedula" valor="" onChange={manejarCambio} />);
    await userEvent.type(screen.getByLabelText("Cédula"), "52");
    expect(manejarCambio).toHaveBeenCalledTimes(2);
  });

  it("enlaza el mensaje de error con el campo para los lectores de pantalla", () => {
    render(<CampoTexto etiqueta="Cédula" nombre="cedula" valor="" onChange={() => {}} error="Escriba la cédula." />);
    const campo = screen.getByLabelText("Cédula");
    expect(campo).toBeInvalid();
    expect(campo).toHaveAccessibleDescription("Escriba la cédula.");
  });

  it("sin error no muestra ningún mensaje", () => {
    render(<CampoTexto etiqueta="Cédula" nombre="cedula" valor="" onChange={() => {}} />);
    expect(screen.getByLabelText("Cédula")).toBeValid();
  });
});
