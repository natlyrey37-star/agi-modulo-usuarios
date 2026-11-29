// Campo de formulario: etiqueta, caja de texto y mensaje de error debajo
function CampoTexto({ etiqueta, nombre, tipo = "text", valor, onChange, error, ...otrosAtributos }) {
  const idCampo = `campo-${nombre}`;
  const idError = `${idCampo}-error`;

  return (
    <div className="form-group">
      {/* htmlFor asocia la etiqueta con la caja: al tocar el texto se activa el campo */}
      <label htmlFor={idCampo}>{etiqueta}</label>
      <input
        id={idCampo}
        name={nombre}
        type={tipo}
        className={`form-control${error ? " form-control-error" : ""}`}
        value={valor}
        onChange={onChange}
        aria-invalid={error ? "true" : "false"}
        aria-describedby={error ? idError : undefined}
        {...otrosAtributos}
      />
      {error && (
        <p id={idError} className="field-error">
          {error}
        </p>
      )}
    </div>
  );
}

export default CampoTexto;
