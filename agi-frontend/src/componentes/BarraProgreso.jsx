// "Paso X de N" y barra de avance de la guía (HU-10)
function BarraProgreso({ pasoActual, totalPasos, color }) {
  const porcentaje = Math.round((pasoActual / totalPasos) * 100);

  return (
    <div className="progreso">
      <span className="step-label">
        Paso {pasoActual} de {totalPasos}
      </span>
      <div
        className="progress-track"
        role="progressbar"
        aria-valuemin={1}
        aria-valuemax={totalPasos}
        aria-valuenow={pasoActual}
        aria-label={`Paso ${pasoActual} de ${totalPasos}`}
      >
        <div className="progress-fill" style={{ width: `${porcentaje}%`, backgroundColor: color.principal }} />
      </div>
    </div>
  );
}

export default BarraProgreso;
