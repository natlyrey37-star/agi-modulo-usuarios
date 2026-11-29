// Color e ícono de cada categoría: se mantienen iguales en el panel y en la guía
// (regla de usabilidad del prototipo: azul llamadas, verde cámara, naranja internet)

export const COLORES_CATEGORIA = {
  comunicación: { principal: "#3274f6", suave: "#e9f0ff", oscuro: "#1f61e5", icono: "📞" },
  multimedia: { principal: "#1fb88e", suave: "#e8f8f3", oscuro: "#17946f", icono: "📷" },
  conectividad: { principal: "#ee7d22", suave: "#fef1e6", oscuro: "#d0691a", icono: "🌐" },
  predeterminado: { principal: "#6b7280", suave: "#f3f4f6", oscuro: "#4b5462", icono: "📘" },
};

/**
 * Devuelve los colores de una categoría; si no está en la tabla, usa los predeterminados.
 * Así una categoría nueva creada en la administración también se ve bien.
 */
export function obtenerColoresCategoria(nombreCategoria) {
  const clave = (nombreCategoria ?? "").trim().toLowerCase();
  return COLORES_CATEGORIA[clave] ?? COLORES_CATEGORIA.predeterminado;
}

/** Pone en mayúscula la primera letra: "comunicación" -> "Comunicación". */
export function capitalizar(texto) {
  if (!texto) return "";
  return texto.charAt(0).toUpperCase() + texto.slice(1);
}
