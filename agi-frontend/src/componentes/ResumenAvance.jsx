// Resumen del avance de la persona en todo el catálogo (versión 6.0).
// Usa el servicio web GET /api/progreso/resumen.
function ResumenAvance({ resumen }) {
  const { totalGuias, completadas, enCurso, porcentajeAvance } = resumen;
  const textoGuias = totalGuias === 1 ? "guía" : "guías";

  return (
    <section className="resumen-avance" aria-labelledby="titulo-avance">
      <h2 id="titulo-avance" className="resumen-avance-titulo">
        Mi avance
      </h2>
      <p className="resumen-avance-texto">
        Ha completado <strong>{completadas}</strong> de <strong>{totalGuias}</strong> {textoGuias}
        {enCurso > 0 && ` · ${enCurso} en curso`}
      </p>
      <div
        className="progress-track"
        role="progressbar"
        aria-valuemin={0}
        aria-valuemax={100}
        aria-valuenow={porcentajeAvance}
        aria-label={`Avance total: ${porcentajeAvance} %`}
      >
        <div className="progress-fill resumen-avance-relleno" style={{ width: `${porcentajeAvance}%` }} />
      </div>
    </section>
  );
}

export default ResumenAvance;
