// Pantalla para direcciones que no existen dentro de la aplicación
import { useNavigate } from "react-router";
import BotonApp from "../componentes/BotonApp";

function PaginaNoEncontrada() {
  const navigate = useNavigate();

  return (
    <main className="pantalla pantalla-centrada">
      <div className="tarjeta-formulario tarjeta-error">
        <span className="warning-icon" role="img" aria-label="Página no encontrada">
          🔍
        </span>
        <h1 className="error-title">No encontramos esta página</h1>
        <p className="texto-ayuda">La dirección que escribió no existe. Puede volver al inicio para elegir una guía.</p>
        <BotonApp onClick={() => navigate("/", { replace: true })}>Ir al inicio</BotonApp>
      </div>
    </main>
  );
}

export default PaginaNoEncontrada;
