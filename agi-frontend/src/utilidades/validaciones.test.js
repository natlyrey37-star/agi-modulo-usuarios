// Pruebas unitarias de las validaciones del formulario (HU-01 y HU-02)
import { describe, expect, it } from "vitest";
import {
  validarCedula,
  validarCorreo,
  validarFechaNacimiento,
  validarLogin,
  validarRegistro,
} from "./validaciones";

const REGISTRO_VALIDO = {
  nombres: "Rosa Elena",
  apellidos: "Pardo Núñez",
  cedula: "52123456",
  correo: "rosa.pardo@correo.com",
  fechaNacimiento: "1958-04-12",
  contrasena: "Rosa2026",
  confirmarContrasena: "Rosa2026",
};

describe("Validación del correo", () => {
  it.each(["rosa@correo.com", "rosa.pardo+agi@correo.com.co", "  rosa@correo.com  "])("acepta «%s»", (correo) => {
    expect(validarCorreo(correo)).toBe("");
  });

  it.each(["rosa", "rosa@correo", "@correo.com", "rosa pardo@correo.com"])("rechaza «%s»", (correo) => {
    expect(validarCorreo(correo)).toMatch(/correo válido/);
  });

  it("exige el correo", () => {
    expect(validarCorreo("   ")).toBe("Escriba el correo electrónico.");
  });
});

describe("Validación de la cédula", () => {
  it.each(["123456", "123456789012345"])("acepta «%s»", (cedula) => {
    expect(validarCedula(cedula)).toBe("");
  });

  it.each(["12345", "1234567890123456", "52A23456", "52.123.456"])("rechaza «%s»", (cedula) => {
    expect(validarCedula(cedula)).toMatch(/solo números/);
  });
});

describe("Validación de la fecha de nacimiento", () => {
  it("acepta desde el 1 de enero de 1900 y rechaza las anteriores", () => {
    expect(validarFechaNacimiento("1900-01-01")).toBe("");
    expect(validarFechaNacimiento("1899-12-31")).toMatch(/anterior a 1900/);
  });

  it("rechaza fechas futuras", () => {
    expect(validarFechaNacimiento("2999-01-01")).toMatch(/anterior a hoy/);
  });
});

describe("Validación del registro completo", () => {
  it("no devuelve errores si todos los datos son válidos", () => {
    expect(validarRegistro(REGISTRO_VALIDO)).toEqual({});
  });

  it("rechaza números en los nombres y apellidos", () => {
    const errores = validarRegistro({ ...REGISTRO_VALIDO, nombres: "Rosa1", apellidos: "Pardo2" });
    expect(Object.keys(errores)).toEqual(["nombres", "apellidos"]);
  });

  it("rechaza una contraseña de menos de 6 caracteres", () => {
    const errores = validarRegistro({ ...REGISTRO_VALIDO, contrasena: "Ro26", confirmarContrasena: "Ro26" });
    expect(errores.contrasena).toMatch(/entre 6 y 50/);
  });

  it("rechaza una contraseña de solo espacios", () => {
    const errores = validarRegistro({ ...REGISTRO_VALIDO, contrasena: "        ", confirmarContrasena: "        " });
    expect(errores.contrasena).toBe("La contraseña no puede tener solo espacios.");
  });

  it("rechaza contraseñas que no coinciden", () => {
    const errores = validarRegistro({ ...REGISTRO_VALIDO, confirmarContrasena: "Otra2026" });
    expect(errores).toEqual({ confirmarContrasena: "Las contraseñas no coinciden." });
  });
});

describe("Validación del inicio de sesión", () => {
  it("exige el correo y la contraseña", () => {
    expect(validarLogin(" ", "")).toEqual({ correo: "Escriba su correo.", contrasena: "Escriba su contraseña." });
    expect(validarLogin("rosa@correo.com", "Rosa2026")).toEqual({});
  });
});
