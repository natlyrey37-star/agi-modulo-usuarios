// Contexto de sesión: guarda al usuario conectado y lo comparte con toda la aplicación
import { useCallback, useEffect, useMemo, useState } from "react";
import { consultarSesion, ingresar, salir } from "../servicios/apiAgi";
import { ContextoSesion } from "./ContextoSesion";

function ProveedorSesion({ children }) {
  const [usuario, setUsuario] = useState(null);
  // Mientras se pregunta al servidor si ya hay sesión, no se decide a qué pantalla ir
  const [verificando, setVerificando] = useState(true);
  // Indica si la persona cerró la sesión con el botón Salir (para mostrarle un mensaje)
  const [cierreVoluntario, setCierreVoluntario] = useState(false);

  // Al abrir o recargar la página se consulta si la sesión sigue activa
  useEffect(() => {
    let activo = true;
    consultarSesion()
      .then((usuarioSesion) => {
        if (activo) setUsuario(usuarioSesion);
      })
      .catch(() => {
        if (activo) setUsuario(null);
      })
      .finally(() => {
        if (activo) setVerificando(false);
      });
    return () => {
      activo = false;
    };
  }, []);

  // Valida las credenciales en el servidor y guarda al usuario si son correctas
  const iniciarSesion = useCallback(async (correo, contrasena) => {
    const usuarioSesion = await ingresar(correo, contrasena);
    setCierreVoluntario(false);
    setUsuario(usuarioSesion);
    return usuarioSesion;
  }, []);

  // Cierra la sesión; aunque el servidor no responda, se olvida al usuario en el navegador
  const cerrarSesion = useCallback(async () => {
    try {
      await salir();
    } finally {
      setCierreVoluntario(true);
      setUsuario(null);
    }
  }, []);

  const valor = useMemo(
    () => ({ usuario, verificando, cierreVoluntario, iniciarSesion, cerrarSesion }),
    [usuario, verificando, cierreVoluntario, iniciarSesion, cerrarSesion]
  );

  return <ContextoSesion.Provider value={valor}>{children}</ContextoSesion.Provider>;
}

export default ProveedorSesion;
