// Botón base de AGI: alto de 52 px para que sea fácil de tocar con el dedo
function BotonApp({ variante = "primario", tipo = "button", onClick, deshabilitado = false, color, children }) {
  // El color de la categoría se pasa como variable CSS para pintar el botón de la guía
  const estilo = color ? { "--color-boton": color.principal, "--color-boton-hover": color.oscuro } : undefined;

  return (
    <button
      type={tipo}
      className={`btn btn-${variante}`}
      onClick={onClick}
      disabled={deshabilitado}
      style={estilo}
    >
      {children}
    </button>
  );
}

export default BotonApp;
