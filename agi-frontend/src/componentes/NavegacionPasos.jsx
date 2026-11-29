// Botones Anterior y Siguiente; en el último paso, Siguiente cambia a Terminar (HU-10)
import BotonApp from "./BotonApp";

function NavegacionPasos({ esPrimero, esUltimo, onAnterior, onSiguiente, color }) {
  return (
    <nav className="nav-buttons" aria-label="Navegación entre pasos">
      <BotonApp variante="secundario" onClick={onAnterior} deshabilitado={esPrimero}>
        Anterior
      </BotonApp>
      <BotonApp variante="primario" onClick={onSiguiente} color={color}>
        {esUltimo ? "Terminar" : "Siguiente"}
      </BotonApp>
    </nav>
  );
}

export default NavegacionPasos;
