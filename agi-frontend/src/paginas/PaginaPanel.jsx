// Panel principal: saludo, mensaje de sesión, avance (versión 6.0) y catálogo de guías con filtro (HU-10)
import { useState } from "react";
import { useNavigate } from "react-router";
import EncabezadoApp from "../componentes/EncabezadoApp";
import FiltroCategorias from "../componentes/FiltroCategorias";
import IndicadorCarga from "../componentes/IndicadorCarga";
import MensajeAlerta from "../componentes/MensajeAlerta";
import ResumenAvance from "../componentes/ResumenAvance";
import TarjetaGuia from "../componentes/TarjetaGuia";
import { useConsultaApi } from "../hooks/useConsultaApi";
import { useSesion } from "../hooks/useSesion";
import { obtenerCategorias, obtenerGuias, obtenerProgreso, obtenerResumenProgreso } from "../servicios/apiAgi";

/** Consulta el resumen y el detalle del avance en una sola espera. */
async function consultarAvance() {
  const [resumen, guias] = await Promise.all([obtenerResumenProgreso(), obtenerProgreso()]);
  // Estado de cada guía por su id: { 1: "completada", 2: "en curso" }
  const estados = Object.fromEntries(guias.map((avance) => [avance.idGuia, avance.estado]));
  return { resumen, estados };
}

function PaginaPanel() {
  const { usuario } = useSesion();
  const navigate = useNavigate();
  // null = todas las categorías
  const [idCategoriaSeleccionada, setIdCategoriaSeleccionada] = useState(null);

  // Las categorías se consultan una vez; las guías, cada vez que cambia el filtro
  const consultaCategorias = useConsultaApi(obtenerCategorias, []);
  const consultaGuias = useConsultaApi(() => obtenerGuias(idCategoriaSeleccionada), [idCategoriaSeleccionada]);
  // El avance es un dato adicional: si el servicio falla, el catálogo se sigue mostrando
  const consultaAvance = useConsultaApi(consultarAvance, []);
  const estados = consultaAvance.datos?.estados ?? {};

  // Solo el primer nombre en el saludo: "Hola, María"
  const primerNombre = usuario.nombres.split(" ")[0];
  const guias = consultaGuias.datos ?? [];

  return (
    <main className="pantalla">
      <div className="tarjeta-app">
        <EncabezadoApp />
        <h1 className="welcome-title">Hola, {primerNombre}</h1>

        <MensajeAlerta tipo="exito" titulo="Sesión iniciada">
          Bienvenido(a) a AGI. Elija una guía para comenzar.
        </MensajeAlerta>

        {consultaAvance.datos && <ResumenAvance resumen={consultaAvance.datos.resumen} />}

        <section aria-labelledby="titulo-guias">
          <h2 id="titulo-guias" className="section-title">
            Mis guías disponibles
          </h2>

          {consultaCategorias.datos && (
            <FiltroCategorias
              categorias={consultaCategorias.datos}
              idSeleccionada={idCategoriaSeleccionada}
              onSeleccionar={setIdCategoriaSeleccionada}
            />
          )}

          {consultaGuias.cargando && <IndicadorCarga texto="Cargando las guías..." />}
          {consultaGuias.error && <MensajeAlerta tipo="error">{consultaGuias.error}</MensajeAlerta>}
          {!consultaGuias.cargando && !consultaGuias.error && guias.length === 0 && (
            <MensajeAlerta tipo="info">Todavía no hay guías en esta categoría.</MensajeAlerta>
          )}

          {!consultaGuias.cargando && (
            <div className="guide-list">
              {guias.map((guia) => (
                <TarjetaGuia
                  key={guia.idGuia}
                  guia={guia}
                  estado={estados[guia.idGuia]}
                  onEmpezar={(idGuia) => navigate(`/guias/${idGuia}`)}
                />
              ))}
            </div>
          )}
        </section>
      </div>
    </main>
  );
}

export default PaginaPanel;
