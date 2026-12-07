// Pantalla de inicio de sesión (HU-01)
import { useState } from "react";
import { Link, Navigate, useLocation, useNavigate } from "react-router";
import BotonApp from "../componentes/BotonApp";
import CampoTexto from "../componentes/CampoTexto";
import MensajeAlerta from "../componentes/MensajeAlerta";
import { useSesion } from "../hooks/useSesion";
import { validarLogin } from "../utilidades/validaciones";

function PaginaLogin() {
  const { usuario, iniciarSesion } = useSesion();
  const navigate = useNavigate();
  const ubicacion = useLocation();

  const [correo, setCorreo] = useState("");
  const [contrasena, setContrasena] = useState("");
  const [errores, setErrores] = useState({});
  const [mensajeError, setMensajeError] = useState("");
  const [enviando, setEnviando] = useState(false);

  // Mensaje que llega desde otra pantalla (cuenta creada o sesión cerrada)
  const mensajeExito = ubicacion.state?.mensaje;

  // Al iniciar sesión (o si ya estaba iniciada) se abre la pantalla que se había pedido,
  // o el panel principal si la persona entró directo al inicio de sesión
  if (usuario) {
    return <Navigate to={ubicacion.state?.desde ?? "/"} replace />;
  }

  const manejarEnvio = async (evento) => {
    evento.preventDefault();
    const erroresEncontrados = validarLogin(correo, contrasena);
    setErrores(erroresEncontrados);
    setMensajeError("");
    if (Object.keys(erroresEncontrados).length > 0) {
      return;
    }

    setEnviando(true);
    try {
      // Si es correcto, cambia el usuario de la sesión y el <Navigate> de arriba cambia de pantalla
      await iniciarSesion(correo.trim(), contrasena);
    } catch (error) {
      if (error.estado === 401) {
        // Credenciales incorrectas: pantalla de error del diseño, con botón Reintentar
        navigate("/error-acceso", { state: { correo: correo.trim() } });
      } else {
        setMensajeError(error.message);
      }
    } finally {
      setEnviando(false);
    }
  };

  return (
    <main className="pantalla pantalla-centrada">
      <div className="tarjeta-formulario">
        <header className="header">
          <h1 className="logo">AGI</h1>
          <p className="subtitle">Iniciar sesión</p>
        </header>

        {mensajeExito && <MensajeAlerta tipo="exito">{mensajeExito}</MensajeAlerta>}
        {mensajeError && <MensajeAlerta tipo="error">{mensajeError}</MensajeAlerta>}

        <form onSubmit={manejarEnvio} noValidate>
          <CampoTexto
            etiqueta="Correo electrónico"
            nombre="correo"
            tipo="email"
            valor={correo}
            onChange={(evento) => setCorreo(evento.target.value)}
            error={errores.correo}
            placeholder="tucorreo@correo.com"
            autoComplete="username"
          />
          <CampoTexto
            etiqueta="Contraseña"
            nombre="contrasena"
            tipo="password"
            valor={contrasena}
            onChange={(evento) => setContrasena(evento.target.value)}
            error={errores.contrasena}
            placeholder="••••••••"
            autoComplete="current-password"
          />
          <BotonApp tipo="submit" deshabilitado={enviando}>
            {enviando ? "Ingresando..." : "Ingresar"}
          </BotonApp>
        </form>

        <p className="link-row">
          <Link className="link" to="/registro">
            ¿No tiene cuenta? Regístrese
          </Link>
        </p>
      </div>
    </main>
  );
}

export default PaginaLogin;
