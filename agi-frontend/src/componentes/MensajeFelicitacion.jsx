// Mensaje final al terminar todos los pasos de una guía
import BotonApp from "./BotonApp";

function MensajeFelicitacion({ tituloGuia, onVolver, color }) {
  return (
    <section className="felicitacion" role="status">
      <div className="felicitacion-icono" style={{ backgroundColor: color.suave, color: color.principal }} aria-hidden="true">
        ★
      </div>
      <h2 className="felicitacion-titulo">¡Lo logró!</h2>
      <p className="felicitacion-texto">
        Terminó la guía <strong>«{tituloGuia}»</strong>. Puede repetirla cuando quiera.
      </p>
      <BotonApp onClick={onVolver} color={color}>
        Volver a mis guías
      </BotonApp>
    </section>
  );
}

export default MensajeFelicitacion;
