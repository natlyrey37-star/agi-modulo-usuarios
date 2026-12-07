// Botones para filtrar el catálogo por categoría (HU-10)
import { capitalizar } from "../utilidades/coloresCategoria";

function FiltroCategorias({ categorias, idSeleccionada, onSeleccionar }) {
  // "Todas" se representa con null: muestra el catálogo completo
  const opciones = [{ idCategoria: null, nombreCategoria: "Todas" }, ...categorias];

  return (
    <div className="filtro-categorias" role="group" aria-label="Filtrar guías por categoría">
      {opciones.map((categoria) => {
        const activa = categoria.idCategoria === idSeleccionada;
        return (
          <button
            key={categoria.idCategoria ?? "todas"}
            type="button"
            className={`chip${activa ? " chip-activo" : ""}`}
            aria-pressed={activa}
            onClick={() => onSeleccionar(categoria.idCategoria)}
          >
            {capitalizar(categoria.nombreCategoria)}
          </button>
        );
      })}
    </div>
  );
}

export default FiltroCategorias;
