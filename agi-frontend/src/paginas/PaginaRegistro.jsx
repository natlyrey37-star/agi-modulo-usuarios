// Pantalla para crear una cuenta (HU-02)
import { useState } from "react";
import { Link, useNavigate } from "react-router";
import BotonApp from "../componentes/BotonApp";
import CampoTexto from "../componentes/CampoTexto";
import MensajeAlerta from "../componentes/MensajeAlerta";
import { registrarUsuario } from "../servicios/apiAgi";
import { validarRegistro } from "../utilidades/validaciones";

const FORMULARIO_VACIO = {
  nombres: "",
  apellidos: "",
  cedula: "",
  correo: "",
  fechaNacimiento: "",
  contrasena: "",
  confirmarContrasena: "",
};

// Fecha máxima del calendario de nacimiento: hoy (AAAA-MM-DD)
const FECHA_HOY = new Date().toISOString().slice(0, 10);

function PaginaRegistro() {
  const navigate = useNavigate();
  const [formulario, setFormulario] = useState(FORMULARIO_VACIO);
  const [errores, setErrores] = useState({});
  const [mensajeError, setMensajeError] = useState("");
  const [enviando, setEnviando] = useState(false);

  // Un solo manejador para todos los campos: usa el atributo name de cada caja
  const manejarCambio = (evento) => {
    const { name, value } = evento.target;
    setFormulario((anterior) => ({ ...anterior, [name]: value }));
    // Al corregir un campo se quita su mensaje de error
    setErrores((anteriores) => ({ ...anteriores, [name]: "" }));
  };

  const manejarEnvio = async (evento) => {
    evento.preventDefault();
    setMensajeError("");
    const erroresEncontrados = validarRegistro(formulario);
    setErrores(erroresEncontrados);
    if (Object.keys(erroresEncontrados).length > 0) {
      setMensajeError("Revise los datos marcados en el formulario.");
      return;
    }

    setEnviando(true);
    try {
      await registrarUsuario({ ...formulario, correo: formulario.correo.trim() });
      navigate("/login", {
        replace: true,
        state: { mensaje: "Su cuenta quedó registrada. Ya puede iniciar sesión." },
      });
    } catch (error) {
      // El servidor puede rechazar datos repetidos (cédula o correo ya registrados)
      setErrores(error.errores ?? {});
      setMensajeError(error.message);
    } finally {
      setEnviando(false);
    }
  };

  return (
    <main className="pantalla pantalla-centrada">
      <div className="tarjeta-formulario">
        <header className="header">
          <h1 className="logo">AGI</h1>
          <p className="subtitle">Crear cuenta</p>
        </header>

        {mensajeError && <MensajeAlerta tipo="error">{mensajeError}</MensajeAlerta>}

        <form onSubmit={manejarEnvio} noValidate>
          <CampoTexto etiqueta="Nombres" nombre="nombres" valor={formulario.nombres}
            onChange={manejarCambio} error={errores.nombres} placeholder="Su nombre" autoComplete="given-name" />
          <CampoTexto etiqueta="Apellidos" nombre="apellidos" valor={formulario.apellidos}
            onChange={manejarCambio} error={errores.apellidos} placeholder="Su apellido" autoComplete="family-name" />
          <CampoTexto etiqueta="Cédula" nombre="cedula" valor={formulario.cedula}
            onChange={manejarCambio} error={errores.cedula} placeholder="1234567890"
            inputMode="numeric" maxLength={15} />
          <CampoTexto etiqueta="Correo electrónico" nombre="correo" tipo="email" valor={formulario.correo}
            onChange={manejarCambio} error={errores.correo} placeholder="tucorreo@correo.com" autoComplete="email" />
          <CampoTexto etiqueta="Fecha de nacimiento" nombre="fechaNacimiento" tipo="date"
            valor={formulario.fechaNacimiento} onChange={manejarCambio} error={errores.fechaNacimiento}
            min="1900-01-01" max={FECHA_HOY} />
          <CampoTexto etiqueta="Contraseña" nombre="contrasena" tipo="password" valor={formulario.contrasena}
            onChange={manejarCambio} error={errores.contrasena} placeholder="Mínimo 6 caracteres"
            autoComplete="new-password" />
          <CampoTexto etiqueta="Confirmar contraseña" nombre="confirmarContrasena" tipo="password"
            valor={formulario.confirmarContrasena} onChange={manejarCambio} error={errores.confirmarContrasena}
            placeholder="Repita la contraseña" autoComplete="new-password" />
          <BotonApp tipo="submit" deshabilitado={enviando}>
            {enviando ? "Registrando..." : "Registrarse"}
          </BotonApp>
        </form>

        <p className="link-row">
          <Link className="link" to="/login">
            ¿Ya tiene cuenta? Inicie sesión
          </Link>
        </p>
      </div>
    </main>
  );
}

export default PaginaRegistro;
