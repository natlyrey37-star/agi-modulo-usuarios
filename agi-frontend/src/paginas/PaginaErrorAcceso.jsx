// Pantalla de error al iniciar sesión, con opción de reintentar (diseño GA5-EV07)
import { useNavigate } from "react-router";
import BotonApp from "../componentes/BotonApp";
import MensajeAlerta from "../componentes/MensajeAlerta";

function PaginaErrorAcceso() {
  const navigate = useNavigate();

  return (
    <main className="pantalla pantalla-centrada">
      <div className="tarjeta-formulario tarjeta-error">
        <span className="warning-icon" role="img" aria-label="Advertencia">
          ⚠
        </span>
        <h1 className="error-title">Error al iniciar sesión</h1>
        <MensajeAlerta tipo="error">
          El correo o la contraseña no son correctos. Verifique sus datos e inténtelo de nuevo.
        </MensajeAlerta>
        <BotonApp onClick={() => navigate("/login")}>Reintentar</BotonApp>
      </div>
    </main>
  );
}

export default PaginaErrorAcceso;
