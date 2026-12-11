// Recorrido de una guía, un paso a la vez (HU-10).
// Una sola pantalla sirve para todas las guías: se llena con los datos de la API.
// Versión 6.0: guarda el avance con el servicio web de progreso (en curso al abrir,
// completada al terminar).
import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router";
import BarraProgreso from "../componentes/BarraProgreso";
import BotonApp from "../componentes/BotonApp";
import EncabezadoApp from "../componentes/EncabezadoApp";
import IndicadorCarga from "../componentes/IndicadorCarga";
import MensajeAlerta from "../componentes/MensajeAlerta";
import MensajeFelicitacion from "../componentes/MensajeFelicitacion";
import NavegacionPasos from "../componentes/NavegacionPasos";
import TarjetaPaso from "../componentes/TarjetaPaso";
import { useConsultaApi } from "../hooks/useConsultaApi";
import { obtenerGuia, obtenerProgresoGuia, registrarAvance } from "../servicios/apiAgi";

/**
 * Marca la guía "en curso" al abrirla. Si la persona ya la había completado y la repasa,
 * se conserva "completada". Los errores no interrumpen la guía: el avance es un extra.
 */
async function marcarGuiaEnCurso(idGuia) {
  try {
    const avance = await obtenerProgresoGuia(idGuia);
    if (avance?.estado !== "completada") {
      await registrarAvance(idGuia, "en curso");
    }
  } catch {
    // Sin conexión con el servicio de progreso: la persona puede seguir la guía igual
  }
}
import { obtenerColoresCategoria } from "../utilidades/coloresCategoria";

function PaginaGuia() {
  const { idGuia } = useParams();
  const navigate = useNavigate();
  const { datos: guia, cargando, error } = useConsultaApi(() => obtenerGuia(idGuia), [idGuia]);
  const [indicePaso, setIndicePaso] = useState(0);
  const [terminada, setTerminada] = useState(false);

  // Cuando la guía tiene pasos, se registra que la persona la empezó
  const idGuiaCargada = guia && guia.pasos.length > 0 ? guia.idGuia : null;
  useEffect(() => {
    if (idGuiaCargada !== null) {
      marcarGuiaEnCurso(idGuiaCargada);
    }
  }, [idGuiaCargada]);

  const volverAlPanel = () => navigate("/");

  // Contenido según el estado de la consulta
  let contenido;
  if (cargando) {
    contenido = <IndicadorCarga texto="Cargando la guía..." />;
  } else if (error) {
    // Por ejemplo, /guias/99 (no existe) o /guias/abc (id inválido)
    contenido = (
      <>
        <MensajeAlerta tipo="error" titulo="No pudimos abrir la guía">
          {error}
        </MensajeAlerta>
        <BotonApp onClick={volverAlPanel}>Volver a mis guías</BotonApp>
      </>
    );
  } else if (guia.pasos.length === 0) {
    contenido = (
      <>
        <MensajeAlerta tipo="info">Esta guía todavía no tiene pasos.</MensajeAlerta>
        <BotonApp onClick={volverAlPanel}>Volver a mis guías</BotonApp>
      </>
    );
  } else {
    const color = obtenerColoresCategoria(guia.categoria);
    const totalPasos = guia.pasos.length;
    const esUltimo = indicePaso === totalPasos - 1;

    const terminarGuia = () => {
      setTerminada(true);
      registrarAvance(guia.idGuia, "completada").catch(() => {
        // Si falla, la felicitación se muestra igual; el avance se guardará la próxima vez
      });
    };
    const avanzar = () => (esUltimo ? terminarGuia() : setIndicePaso(indicePaso + 1));
    const retroceder = () => setIndicePaso(Math.max(indicePaso - 1, 0));

    contenido = terminada ? (
      <MensajeFelicitacion tituloGuia={guia.titulo} onVolver={volverAlPanel} color={color} />
    ) : (
      <>
        <BarraProgreso pasoActual={indicePaso + 1} totalPasos={totalPasos} color={color} />
        <TarjetaPaso paso={guia.pasos[indicePaso]} color={color} />
        <NavegacionPasos
          esPrimero={indicePaso === 0}
          esUltimo={esUltimo}
          onAnterior={retroceder}
          onSiguiente={avanzar}
          color={color}
        />
      </>
    );
  }

  return (
    <main className="pantalla">
      <div className="tarjeta-app">
        <EncabezadoApp mostrarVolver onVolver={volverAlPanel} color={guia ? obtenerColoresCategoria(guia.categoria) : undefined} />
        {guia && <h1 className="guide-title">{guia.titulo}</h1>}
        {contenido}
      </div>
    </main>
  );
}

export default PaginaGuia;
