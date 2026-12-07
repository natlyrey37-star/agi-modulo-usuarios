// Panel principal: saludo, mensaje de sesión y catálogo de guías con filtro (HU-10)
import { useState } from "react";
import { useNavigate } from "react-router";
import EncabezadoApp from "../componentes/EncabezadoApp";
import FiltroCategorias from "../componentes/FiltroCategorias";
import IndicadorCarga from "../componentes/IndicadorCarga";
import MensajeAlerta from "../componentes/MensajeAlerta";
import TarjetaGuia from "../componentes/TarjetaGuia";
import { useConsultaApi } from "../hooks/useConsultaApi";
import { useSesion } from "../hooks/useSesion";
import { obtenerCategorias, obtenerGuias } from "../servicios/apiAgi";

function PaginaPanel() {
  const { usuario } = useSesion();
  const navigate = useNavigate();
  // null = todas las categorías
  const [idCategoriaSeleccionada, setIdCategoriaSeleccionada] = useState(null);

  // Las categorías se consultan una vez; las guías, cada vez que cambia el filtro
  const consultaCategorias = useConsultaApi(obtenerCategorias, []);
  const consultaGuias = useConsultaApi(() => obtenerGuias(idCategoriaSeleccionada), [idCategoriaSeleccionada]);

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
                <TarjetaGuia key={guia.idGuia} guia={guia} onEmpezar={(idGuia) => navigate(`/guias/${idGuia}`)} />
              ))}
            </div>
          )}
        </section>
      </div>
    </main>
  );
}

export default PaginaPanel;
