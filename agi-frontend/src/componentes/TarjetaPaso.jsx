// Un paso de la guía: ícono grande, título e instrucción sencilla
function TarjetaPaso({ paso, color }) {
  return (
    <section className="step-card" aria-live="polite">
      <div className="step-icon" style={{ backgroundColor: color.suave }} aria-hidden="true">
        {color.icono}
      </div>
      <h2 className="step-title">{paso.tituloPaso}</h2>
      <p className="step-instruction">{paso.instruccion}</p>
    </section>
  );
}

export default TarjetaPaso;
