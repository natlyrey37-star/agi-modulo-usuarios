// Servicio de acceso a la API REST de AGI (Spring Boot).
// Todas las peticiones del front-end pasan por este archivo: la dirección de la API
// se escribe en un solo lugar y los errores se convierten en mensajes para la persona.

const URL_API = "/agi/api";
const MENSAJE_SIN_CONEXION =
  "No fue posible conectarse con el servidor. Revise su conexión e intente de nuevo.";

/**
 * Error de la API con el código HTTP y, si existen, los errores de cada campo.
 */
export class ErrorApi extends Error {
  constructor(mensaje, estado, errores = {}) {
    super(mensaje);
    this.name = "ErrorApi";
    this.estado = estado;
    this.errores = errores;
  }
}

/**
 * Hace una petición a la API y devuelve el JSON de la respuesta.
 * La cookie de sesión viaja automáticamente porque la app y la API comparten el dominio.
 */
export async function consultarApi(ruta, opciones = {}) {
  let respuesta;
  try {
    respuesta = await fetch(URL_API + ruta, {
      ...opciones,
      credentials: "same-origin",
      headers: { Accept: "application/json", ...opciones.headers },
    });
  } catch {
    throw new ErrorApi(MENSAJE_SIN_CONEXION, 0);
  }

  // 204 (sin contenido): por ejemplo, al cerrar sesión
  if (respuesta.status === 204) {
    return null;
  }

  const datos = await respuesta.json().catch(() => null);
  if (!respuesta.ok) {
    // La API responde los errores con el formato ProblemDetail: { title, detail, errores }
    const mensaje = datos?.detail ?? `Ocurrió un error (código ${respuesta.status}).`;
    throw new ErrorApi(mensaje, respuesta.status, datos?.errores ?? {});
  }
  return datos;
}

/** Envía un objeto como JSON; por defecto con el método POST. */
function enviarJson(ruta, cuerpo, metodo = "POST") {
  return consultarApi(ruta, {
    method: metodo,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(cuerpo ?? {}),
  });
}

// ---------- Guías y categorías ----------

/** GET /api/categorias: categorías para el filtro del panel. */
export function obtenerCategorias() {
  return consultarApi("/categorias");
}

/** GET /api/guias?categoria=N: catálogo de guías (todas si no hay categoría). */
export function obtenerGuias(idCategoria) {
  const filtro = idCategoria ? `?categoria=${idCategoria}` : "";
  return consultarApi(`/guias${filtro}`);
}

/** GET /api/guias/{id}: una guía con todos sus pasos en orden. */
export function obtenerGuia(idGuia) {
  return consultarApi(`/guias/${encodeURIComponent(idGuia)}`);
}

// ---------- Sesión ----------

/**
 * POST /api/autenticacion/ingresar: inicia sesión. En AGI el usuario es el correo.
 * El servicio responde { mensaje, usuario }; aquí solo se necesita el usuario.
 */
export async function ingresar(correo, contrasena) {
  const respuesta = await enviarJson("/autenticacion/ingresar", { usuario: correo, contrasena });
  return respuesta.usuario;
}

/** POST /api/autenticacion/registro: crea una cuenta nueva. */
export function registrarUsuario(formulario) {
  return enviarJson("/autenticacion/registro", formulario);
}

/** GET /api/autenticacion/sesion: usuario conectado, o null si no hay sesión. */
export async function consultarSesion() {
  try {
    return await consultarApi("/autenticacion/sesion");
  } catch (error) {
    if (error.estado === 401) {
      return null;
    }
    throw error;
  }
}

/** POST /api/autenticacion/salir: cierra la sesión en el servidor. */
export function salir() {
  return enviarJson("/autenticacion/salir");
}

// ---------- Progreso (versión 6.0) ----------

/** GET /api/progreso: avance de la persona conectada en cada guía que ha abierto. */
export function obtenerProgreso() {
  return consultarApi("/progreso");
}

/** GET /api/progreso/resumen: guías completadas, en curso y sin empezar. */
export function obtenerResumenProgreso() {
  return consultarApi("/progreso/resumen");
}

/** GET /api/progreso/guias/{id}: avance en una guía, o null si todavía no la ha abierto (404). */
export async function obtenerProgresoGuia(idGuia) {
  try {
    return await consultarApi(`/progreso/guias/${encodeURIComponent(idGuia)}`);
  } catch (error) {
    if (error.estado === 404) {
      return null;
    }
    throw error;
  }
}

/**
 * PUT /api/progreso/guias/{id}: guarda el estado de la guía ("en curso" o "completada").
 * Se usa PUT porque repetir la petición deja el mismo resultado.
 */
export function registrarAvance(idGuia, estado) {
  return enviarJson(`/progreso/guias/${encodeURIComponent(idGuia)}`, { estado }, "PUT");
}
