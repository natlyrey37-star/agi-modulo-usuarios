// Mensaje de éxito, error o información con los colores del diseño
const ICONOS = { exito: "✓", error: "⚠", info: "ℹ" };

function MensajeAlerta({ tipo = "info", titulo, children }) {
  // role="alert" hace que los lectores de pantalla anuncien el error de inmediato
  const rol = tipo === "error" ? "alert" : "status";

  return (
    <div className={`alerta alerta-${tipo}`} role={rol}>
      {titulo && (
        <p className="alerta-titulo">
          <span aria-hidden="true">{ICONOS[tipo]}</span> {titulo}
        </p>
      )}
      <div className="alerta-texto">{children}</div>
    </div>
  );
}

export default MensajeAlerta;
