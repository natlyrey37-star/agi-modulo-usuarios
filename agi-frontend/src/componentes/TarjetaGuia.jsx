// Tarjeta de una guía del catálogo; el color depende de su categoría.
// Desde la versión 6.0 muestra si la persona ya terminó la guía o si la tiene en curso.
import { capitalizar, obtenerColoresCategoria } from "../utilidades/coloresCategoria";

const ETIQUETAS_ESTADO = {
  completada: { texto: "✓ Completada", clase: "guide-estado-completada" },
  "en curso": { texto: "En curso", clase: "guide-estado-en-curso" },
};

function TarjetaGuia({ guia, estado, onEmpezar }) {
  const color = obtenerColoresCategoria(guia.categoria);
  const sinPasos = guia.totalPasos === 0;
  const textoPasos = guia.totalPasos === 1 ? "1 paso" : `${guia.totalPasos} pasos`;
  const etiquetaEstado = ETIQUETAS_ESTADO[estado];

  return (
    <button
      type="button"
      className="guide-card"
      style={{ borderLeftColor: color.principal }}
      onClick={() => onEmpezar(guia.idGuia)}
      disabled={sinPasos}
    >
      <span className="guide-icon" style={{ backgroundColor: color.suave }} aria-hidden="true">
        {color.icono}
      </span>
      <span className="guide-text">
        <span className="guide-name">{guia.titulo}</span>
        <span className="guide-info">
          {capitalizar(guia.categoria)} · {sinPasos ? "Próximamente" : textoPasos}
        </span>
        {etiquetaEstado && (
          <span className={`guide-estado ${etiquetaEstado.clase}`}>{etiquetaEstado.texto}</span>
        )}
      </span>
      <span className="guide-arrow" style={{ color: color.principal }} aria-hidden="true">
        ›
      </span>
    </button>
  );
}

export default TarjetaGuia;
