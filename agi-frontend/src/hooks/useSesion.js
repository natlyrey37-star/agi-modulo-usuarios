// Hook para leer la sesión desde cualquier componente
import { useContext } from "react";
import { ContextoSesion } from "../contexto/ContextoSesion";

/**
 * Devuelve { usuario, verificando, cierreVoluntario, iniciarSesion, cerrarSesion }.
 * Solo funciona dentro de <ProveedorSesion>.
 */
export function useSesion() {
  const contexto = useContext(ContextoSesion);
  if (contexto === null) {
    throw new Error("useSesion() debe usarse dentro de <ProveedorSesion>.");
  }
  return contexto;
}
