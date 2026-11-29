// Protege las pantallas internas: sin sesión, lleva al inicio de sesión (HU-11)
import { Navigate, useLocation } from "react-router";
import { useSesion } from "../hooks/useSesion";
import IndicadorCarga from "./IndicadorCarga";

function RutaProtegida({ children }) {
  const { usuario, verificando, cierreVoluntario } = useSesion();
  const ubicacion = useLocation();

  // Mientras el servidor confirma la sesión no se muestra nada protegido
  if (verificando) {
    return (
      <main className="pantalla pantalla-centrada">
        <IndicadorCarga texto="Verificando su sesión..." />
      </main>
    );
  }

  if (!usuario) {
    // Si la persona tocó Salir, se le confirma; si no, se recuerda la pantalla que pidió
    // para volver a ella después de iniciar sesión
    const estado = cierreVoluntario
      ? { mensaje: "Cerró la sesión correctamente." }
      : { desde: ubicacion.pathname };
    return <Navigate to="/login" replace state={estado} />;
  }

  return children;
}

export default RutaProtegida;
