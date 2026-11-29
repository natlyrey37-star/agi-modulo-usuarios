// Tarjeta de una guía del catálogo; el color depende de su categoría
import { capitalizar, obtenerColoresCategoria } from "../utilidades/coloresCategoria";

function TarjetaGuia({ guia, onEmpezar }) {
  const color = obtenerColoresCategoria(guia.categoria);
  const sinPasos = guia.totalPasos === 0;
  const textoPasos = guia.totalPasos === 1 ? "1 paso" : `${guia.totalPasos} pasos`;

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
      </span>
      <span className="guide-arrow" style={{ color: color.principal }} aria-hidden="true">
        ›
      </span>
    </button>
  );
}

export default TarjetaGuia;
