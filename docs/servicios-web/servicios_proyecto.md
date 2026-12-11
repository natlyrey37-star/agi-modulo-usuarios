# Servicios web del proyecto AGI (versión 6.0)

Evidencia GA7-220501096-AA5-EV03 · Diseño y desarrollo de servicios web – proyecto

Aprendiz: Andrea Nathaly Rey Castiblanco · SENA · ADSO · Ficha 3336213

Documentación interactiva (con la aplicación encendida): `http://localhost:8080/agi/documentacion-api/`
Especificación OpenAPI 3.1: `src/main/resources/static/documentacion-api/openapi.yaml`

## 1. De las características del software a los servicios

AGI acompaña a la persona adulta mayor en el uso básico del celular con guías paso a paso. En la versión 5.0 la API solo permitía registrarse, iniciar sesión y consultar guías. Para cubrir lo que el software necesita se diseñaron seis grupos de servicios:

| Característica del software | Quién la usa | Servicios |
|---|---|---|
| Crear una cuenta e iniciar sesión | Persona adulta mayor | Autenticación (versión 5.0) |
| Ver el catálogo y filtrarlo por categoría | Persona adulta mayor | Categorías y guías (consulta) |
| Recorrer una guía paso a paso | Persona adulta mayor | Guías y pasos (consulta) |
| Saber qué guías ya aprendió y cuáles le faltan | Persona adulta mayor | **Progreso** (nuevo) |
| Mantener el contenido: categorías, guías y pasos | Administrador | Categorías, guías y pasos (crear, actualizar, eliminar) |
| Gestionar las cuentas y sus roles | Administrador | **Usuarios** (nuevo) |
| Revisar el avance de una persona | Administrador / acompañante | Progreso de un usuario (nuevo) |

La tabla `progreso` existía desde el modelo de datos de la GA6, pero ninguna versión la usaba. En la 6.0 la alimenta el front-end: cuando la persona abre una guía queda **en curso** y cuando llega al último paso queda **completada**.

## 2. Decisiones de diseño

| Decisión | Razón |
|---|---|
| REST con JSON y recursos en plural (`/usuarios`, `/guias`) | Convención de la industria; la misma API sirve al front-end React, a Postman y a una app móvil |
| Verbos HTTP según la acción: GET consulta, POST crea, PUT actualiza, DELETE elimina | Cada método dice qué hace; GET nunca cambia datos |
| Los pasos cuelgan de su guía: `/guias/{idGuia}/pasos/{idPaso}` | Un paso no existe sin su guía; el servicio revisa que pertenezca a ella |
| El progreso usa la sesión, no un id en la URL: `/progreso/guias/{idGuia}` | Nadie puede leer ni cambiar el avance de otra persona cambiando un número |
| PUT para guardar el avance | Es idempotente: repetir la petición deja el mismo resultado (crea la primera vez y luego actualiza) |
| 201 con encabezado `Location` al crear | Quien consume el servicio sabe de inmediato la dirección del recurso nuevo |
| 204 sin cuerpo al eliminar | No hay nada que devolver |
| Errores con ProblemDetail (RFC 9457) | Todos los errores tienen la misma forma; `errores` trae un mensaje por campo |
| Roles `administrador` y `usuario` revisados por un interceptor y anotaciones | La regla de permisos se escribe una sola vez y cada servicio la declara con `@RequiereSesion` o `@RequiereAdministrador` |
| DTO de entrada y de salida (nunca la entidad) | La contraseña y su hash jamás salen en una respuesta |
| Reutilización de la capa de servicios | Las mismas reglas valen para la página web de administración y para la API |

## 3. Arquitectura

```
Cliente (React, Postman, app móvil)
        │  HTTP + JSON, cookie JSESSIONID
        ▼
ApiSeguridadInterceptor ── revisa @RequiereSesion / @RequiereAdministrador (401 / 403)
        ▼
Controladores REST (paquete api)       ← reciben, validan con @Valid y responden
        ▼
Servicios (paquete servicio)           ← reglas de negocio y transacciones
        ▼
Repositorios Spring Data JPA           ← consultas a MySQL
        ▼
Base de datos agi (MySQL 8.0)

ManejadorErroresApi convierte cualquier excepción en una respuesta ProblemDetail.
```

| Paquete | Clases nuevas o cambiadas en la 6.0 |
|---|---|
| `api` | `UsuarioApiController`, `PasoApiController`, `ProgresoApiController` (nuevos); `CategoriaApiController`, `GuiaApiController`, `ManejadorErroresApi` (ampliados) |
| `seguridad` | `RequiereSesion`, `RequiereAdministrador`, `ApiSeguridadInterceptor` |
| `servicio` | `ProgresoService` (nuevo); `UsuarioService`, `CategoriaService`, `GuiaService`, `PasoService` (métodos para la API) |
| `modelo` | `Progreso`, `RolUsuario`, `EstadoProgreso` (nuevos); `Usuario` (columna rol) |
| `dto` | `UsuarioDto`, `CategoriaFormulario`, `ProgresoFormulario`, `ProgresoDto`, `ResumenProgresoDto` |
| `excepcion` | `NoAutenticadoException` (401), `AccesoDenegadoException` (403), `OperacionNoPermitidaException` (409) |

## 4. Permisos

| Permiso | Cómo se declara | Si no se cumple |
|---|---|---|
| Público | Sin anotación | — |
| Sesión (cualquier rol) | `@RequiereSesion` | 401 «Inicie sesión para usar este servicio.» |
| Administrador | `@RequiereAdministrador` | 401 sin sesión; 403 con el rol usuario |

El registro público siempre crea cuentas con el rol `usuario`, aunque el JSON traiga `"rol": "administrador"`. Solo un administrador, con `POST /api/usuarios`, puede crear otro administrador.

La página web de administración (Thymeleaf) también quedó solo para administradores: si una persona con el rol usuario inicia sesión allí, se le lleva a su aplicación (`/agi/app/`).

## 5. Catálogo de servicios (30)

URL base: `http://localhost:8080/agi/api`

### Autenticación (versión 5.0)

| Método | Ruta | Permiso | Respuestas |
|---|---|---|---|
| POST | `/autenticacion/registro` | Público | 201, 400, 409 |
| POST | `/autenticacion/ingresar` | Público | 200, 400, 401 |
| GET | `/autenticacion/sesion` | Público | 200, 401 |
| POST | `/autenticacion/salir` | Público | 204 |

### Usuarios

| Método | Ruta | Permiso | Respuestas |
|---|---|---|---|
| GET | `/usuarios` | Administrador | 200, 401, 403 |
| POST | `/usuarios` | Administrador | 201, 400, 401, 403, 409 |
| GET | `/usuarios/{idUsuario}` | Administrador | 200, 401, 403, 404 |
| PUT | `/usuarios/{idUsuario}` | Administrador | 200, 400, 401, 403, 404, 409 |
| DELETE | `/usuarios/{idUsuario}` | Administrador | 204, 401, 403, 404, 409 |
| GET | `/usuarios/{idUsuario}/progreso` | Administrador | 200, 401, 403, 404 |

### Categorías

| Método | Ruta | Permiso | Respuestas |
|---|---|---|---|
| GET | `/categorias` | Público | 200 |
| POST | `/categorias` | Administrador | 201, 400, 401, 403, 409 |
| GET | `/categorias/{idCategoria}` | Público | 200, 404 |
| PUT | `/categorias/{idCategoria}` | Administrador | 200, 400, 401, 403, 404, 409 |
| DELETE | `/categorias/{idCategoria}` | Administrador | 204, 401, 403, 404, 409 |

### Guías

| Método | Ruta | Permiso | Respuestas |
|---|---|---|---|
| GET | `/guias` (`?categoria=N` opcional) | Público | 200, 400 |
| POST | `/guias` | Administrador | 201, 400, 401, 403, 404 |
| GET | `/guias/{idGuia}` | Público | 200, 400, 404 |
| PUT | `/guias/{idGuia}` | Administrador | 200, 400, 401, 403, 404 |
| DELETE | `/guias/{idGuia}` | Administrador | 204, 401, 403, 404 |

### Pasos

| Método | Ruta | Permiso | Respuestas |
|---|---|---|---|
| GET | `/guias/{idGuia}/pasos` | Público | 200, 404 |
| POST | `/guias/{idGuia}/pasos` | Administrador | 201, 400, 401, 403, 404, 409 |
| GET | `/guias/{idGuia}/pasos/{idPaso}` | Público | 200, 404 |
| PUT | `/guias/{idGuia}/pasos/{idPaso}` | Administrador | 200, 400, 401, 403, 404, 409 |
| DELETE | `/guias/{idGuia}/pasos/{idPaso}` | Administrador | 204, 401, 403, 404 |

### Progreso

| Método | Ruta | Permiso | Respuestas |
|---|---|---|---|
| GET | `/progreso` | Sesión | 200, 401 |
| GET | `/progreso/resumen` | Sesión | 200, 401 |
| GET | `/progreso/guias/{idGuia}` | Sesión | 200, 401, 404 |
| PUT | `/progreso/guias/{idGuia}` | Sesión | 200, 400, 401, 404, 415 |
| DELETE | `/progreso/guias/{idGuia}` | Sesión | 204, 401, 404 |

## 6. Detalle de los servicios nuevos

### 6.1 Usuarios

Cuerpo de `POST /usuarios` y `PUT /usuarios/{id}`:

```json
{
  "nombres": "Carmen",
  "apellidos": "Ruiz Peña",
  "cedula": "41234567",
  "correo": "carmen.ruiz@correo.com",
  "fechaNacimiento": "1955-03-09",
  "contrasena": "Carmen2026",
  "confirmarContrasena": "Carmen2026",
  "rol": "usuario"
}
```

Respuesta (nunca trae la contraseña):

```json
{
  "idUsuario": 3, "nombres": "Carmen", "apellidos": "Ruiz Peña", "cedula": "41234567",
  "correo": "carmen.ruiz@correo.com", "fechaNacimiento": "1955-03-09", "rol": "usuario"
}
```

Reglas: las mismas validaciones del registro (nombres solo con letras, cédula de 6 a 15 dígitos, correo válido y sin repetir, fecha desde 1900 y anterior a hoy, contraseña de 6 a 50 caracteres que coincida con la confirmación). En `PUT`, si no se envía contraseña se conserva la actual. Nadie puede quitarse a sí mismo el rol de administrador ni eliminar la cuenta con la que inició sesión, y AGI no puede quedarse sin administradores (409).

`GET /usuarios/{id}/progreso` responde `usuario`, `resumen` y `guias` en un solo JSON, para que quien acompaña a la persona vea qué ha aprendido.

### 6.2 Categorías

Cuerpo: `{"nombreCategoria": "seguridad"}`. Solo letras y espacios, máximo 60 caracteres. Se guarda en minúsculas y sin espacios repetidos, igual que las categorías iniciales. No se repite el nombre (409) y no se elimina una categoría que tiene guías (409 «No se puede eliminar la categoría porque tiene guías…»).

### 6.3 Guías

Cuerpo de `POST` y `PUT`:

```json
{ "titulo": "Enviar un mensaje por WhatsApp", "descripcion": "Aprende a escribirle a un familiar.", "idCategoria": 1 }
```

La respuesta es la guía completa con `idCategoria`, `categoria` y `pasos`. Si la categoría no existe responde 404. Al eliminar una guía, MySQL borra en cascada sus pasos y el avance de las personas en ella.

### 6.4 Pasos

Cuerpo: `{"numeroPaso": 1, "tituloPaso": "Abra WhatsApp", "instruccion": "Busque el ícono verde…"}`. El número va de 1 a 50 y no se repite dentro de la misma guía (409). Cada paso de la respuesta trae ahora su `idPaso`, necesario para editarlo o eliminarlo.

### 6.5 Progreso

Cuerpo de `PUT /progreso/guias/{idGuia}`: `{"estado": "completada"}`. Estados válidos: `pendiente`, `en curso`, `completada` (los mismos de la restricción CHECK de la tabla). La fecha la pone el servidor.

Respuesta:

```json
{ "idProgreso": 3, "idGuia": 2, "tituloGuia": "Tomar una foto", "categoria": "multimedia",
  "estado": "completada", "fecha": "2026-12-11" }
```

`GET /progreso/resumen`:

```json
{ "totalGuias": 3, "completadas": 2, "enCurso": 0, "sinEmpezar": 1, "porcentajeAvance": 67 }
```

## 7. Formato de los errores

```json
{
  "type": "about:blank",
  "title": "Datos inválidos",
  "status": 400,
  "detail": "Revise los datos marcados.",
  "instance": "/agi/api/guias",
  "errores": { "titulo": "Escriba el título de la guía.", "idCategoria": "Seleccione una categoría." }
}
```

| Código | Título | Cuándo |
|---|---|---|
| 400 | Datos inválidos / JSON inválido / Parámetro inválido | Validación, JSON mal escrito o id que no es número |
| 401 | Sin sesión | El servicio exige sesión |
| 403 | Acceso denegado | La cuenta no es administradora |
| 404 | Recurso no encontrado | El id no existe |
| 409 | Dato repetido / Operación no permitida | Dato único repetido o regla del negocio |
| 415 | Formato no soportado | El cuerpo no es `application/json` |

## 8. Cambios en la base de datos

`db/agi_bd.sql` (crea la base desde cero) y `db/actualizar_v6.sql` (actualiza sin borrar datos):

- `usuario.rol VARCHAR(20) NOT NULL DEFAULT 'usuario'` con `CHECK (rol IN ('administrador', 'usuario'))`.
- `categoria`: `UNIQUE (nombre_categoria)`.
- `progreso`: `UNIQUE (id_usuario, id_guia)`, un solo registro por persona y guía.
- Datos de ejemplo: `admin@agi.com` queda como administrador y se agrega `luis.moreno@correo.com` / `Luis2026` con una guía completada y otra en curso.

## 9. Front-end

- `apiAgi.js`: `obtenerProgreso`, `obtenerResumenProgreso`, `obtenerProgresoGuia` y `registrarAvance`.
- `PaginaGuia`: al abrir la guía la marca en curso (si no estaba completada) y al tocar «Terminar» la marca completada.
- `PaginaPanel`: nuevo componente `ResumenAvance` («Ha completado 1 de 3 guías» con barra) y cada `TarjetaGuia` muestra «✓ Completada» o «En curso».
- Si el servicio de progreso falla, la guía y el catálogo se siguen mostrando: el avance es un dato adicional.

## 10. Pruebas automatizadas

| Clase | Qué prueba |
|---|---|
| `UsuarioApiControllerTest` | 401, 403, listado sin contraseñas, 201 con Location, 400 por campo, 409 por dato repetido y por reglas de rol, 204 |
| `CategoriaApiControllerTest` | Consulta pública, 401/403 al crear, 201, 400, 409 por nombre repetido y por categoría con guías |
| `GuiaApiAdministracionTest` | Crear, actualizar y eliminar guías; 403 con el rol usuario; 400; 404 por categoría inexistente |
| `PasoApiControllerTest` | Listar, crear con Location, 409 por número repetido, 400, 204, 401 |
| `ProgresoApiControllerTest` | 401, avance solo de la sesión, resumen, PUT válido e inválido, 404, 415, DELETE |
| `ApiSeguridadInterceptorTest` | Servicio público, con sesión y solo administrador |
| `ProgresoServiceTest` | Crear el primer avance con la fecha de hoy, actualizar sin duplicar, porcentaje, reiniciar |
| `CategoriaServiceTest` | Nombre en minúsculas, nombre repetido, eliminar con y sin guías |
| `UsuarioAdministracionServiceTest` | El registro público ignora el rol, reglas para no quedarse sin administradores |

Front-end: `App.test.jsx` verifica que al recorrer una guía se envían «en curso» y luego «completada», que el panel muestra el avance y que el catálogo sigue visible si el servicio de progreso falla.
