// Indicador que se muestra mientras responde la API
function IndicadorCarga({ texto = "Cargando..." }) {
  return (
    <div className="indicador-carga" role="status" aria-live="polite">
      <span className="indicador-giro" aria-hidden="true"></span>
      <span>{texto}</span>
    </div>
  );
}

export default IndicadorCarga;
