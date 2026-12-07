// Validaciones del lado del navegador.
// Son las mismas reglas que valida el servidor (UsuarioFormulario.java, HU-02),
// para avisar a la persona antes de enviar el formulario.

const PATRON_NOMBRE = /^[\p{L} '.-]+$/u;
const PATRON_CEDULA = /^\d{6,15}$/;
const PATRON_CORREO = /^[\w.+-]+@[\w-]+(\.[\w-]+)+$/;
const FECHA_MINIMA = "1900-01-01";

/** Devuelve el mensaje de error del correo, o "" si es válido. */
export function validarCorreo(correo) {
  const valor = correo.trim();
  if (!valor) return "Escriba el correo electrónico.";
  if (valor.length > 100) return "El correo no puede superar 100 caracteres.";
  if (!PATRON_CORREO.test(valor)) return "Escriba un correo válido, por ejemplo nombre@correo.com.";
  return "";
}

/** Devuelve el mensaje de error de la cédula, o "" si es válida. */
export function validarCedula(cedula) {
  const valor = cedula.trim();
  if (!valor) return "Escriba la cédula.";
  if (!PATRON_CEDULA.test(valor)) return "La cédula debe tener solo números, entre 6 y 15 dígitos.";
  return "";
}

/** Valida nombres o apellidos con el texto de la etiqueta en el mensaje. */
function validarNombre(valor, campo) {
  const texto = valor.trim();
  if (!texto) return `Escriba los ${campo}.`;
  if (texto.length > 60) return `Los ${campo} no pueden superar 60 caracteres.`;
  if (!PATRON_NOMBRE.test(texto)) return `Los ${campo} solo pueden tener letras y espacios.`;
  return "";
}

/** La fecha debe existir, ser anterior a hoy y posterior a 1900. */
export function validarFechaNacimiento(fecha) {
  if (!fecha) return "Seleccione la fecha de nacimiento.";
  const hoy = new Date().toISOString().slice(0, 10);
  if (fecha >= hoy) return "La fecha de nacimiento debe ser anterior a hoy.";
  if (fecha < FECHA_MINIMA) return "La fecha de nacimiento no puede ser anterior a 1900.";
  return "";
}

/**
 * Valida todo el formulario de registro.
 *
 * @returns {Object} errores por campo; si está vacío, el formulario es válido
 */
export function validarRegistro(formulario) {
  const errores = {
    nombres: validarNombre(formulario.nombres, "nombres"),
    apellidos: validarNombre(formulario.apellidos, "apellidos"),
    cedula: validarCedula(formulario.cedula),
    correo: validarCorreo(formulario.correo),
    fechaNacimiento: validarFechaNacimiento(formulario.fechaNacimiento),
    contrasena: "",
    confirmarContrasena: "",
  };

  if (!formulario.contrasena) {
    errores.contrasena = "Escriba una contraseña.";
  } else if (!formulario.contrasena.trim()) {
    errores.contrasena = "La contraseña no puede tener solo espacios.";
  } else if (formulario.contrasena.length < 6 || formulario.contrasena.length > 50) {
    errores.contrasena = "La contraseña debe tener entre 6 y 50 caracteres.";
  } else if (formulario.contrasena !== formulario.confirmarContrasena) {
    errores.confirmarContrasena = "Las contraseñas no coinciden.";
  }

  // Solo se dejan los campos que tienen error
  return Object.fromEntries(Object.entries(errores).filter(([, mensaje]) => mensaje));
}

/** Valida el inicio de sesión: solo revisa que no falten datos. */
export function validarLogin(correo, contrasena) {
  const errores = {};
  if (!correo.trim()) errores.correo = "Escriba su correo.";
  if (!contrasena) errores.contrasena = "Escriba su contraseña.";
  return errores;
}
