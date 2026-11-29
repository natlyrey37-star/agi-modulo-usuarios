// Barra superior: marca AGI (o botón Volver dentro de una guía) y botón Salir
import { useSesion } from "../hooks/useSesion";

function EncabezadoApp({ mostrarVolver = false, onVolver, color }) {
  const { usuario, cerrarSesion } = useSesion();
  // Cierra la sesión en el servidor; RutaProtegida lleva entonces al inicio de sesión
  const manejarSalida = () => cerrarSesion();

  return (
    <header className="top-bar">
      {mostrarVolver ? (
        <button
          type="button"
          className="back-link"
          onClick={onVolver}
          aria-label="Volver al panel principal"
          style={color ? { color: color.principal } : undefined}
        >
          <span aria-hidden="true">←</span> Volver
        </button>
      ) : (
        <span className="brand">AGI</span>
      )}
      {usuario && (
        <button type="button" className="link-salir" onClick={manejarSalida}>
          Salir
        </button>
      )}
    </header>
  );
}

export default EncabezadoApp;
