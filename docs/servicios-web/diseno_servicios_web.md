# Diseño de los servicios web de registro e inicio de sesión (versión 5.0)

Evidencia GA7-220501096-AA5-EV01 · Proyecto AGI

## Caso

Se requiere un servicio web para un registro y un inicio de sesión. El servicio recibe un usuario y una contraseña: si la autenticación es correcta responde un mensaje de autenticación satisfactoria; en caso contrario, devuelve error en la autenticación.

En AGI el **usuario** es el correo con el que la persona se registró.

## Decisiones de diseño

| Decisión | Razón |
|---|---|
| API REST con JSON | La consumen por igual el front-end en React, Postman o una aplicación móvil |
| Método POST en registro e ingreso | La contraseña viaja en el cuerpo de la petición, nunca en la URL |
| Contraseñas con BCrypt | En la base de datos solo queda el hash |
| Mismo mensaje para usuario o contraseña errados | No se revela qué correos están registrados |
| Errores con ProblemDetail (RFC 9457) | Todos los errores de la API tienen el mismo formato |
| Validaciones en `ValidadorUsuario` y `UsuarioService` | Las reutilizan el servicio web y los formularios Thymeleaf |

## Servicios

URL base: `http://localhost:8080/agi/api/autenticacion`

| Servicio | Método y ruta | Recibe | Responde |
|---|---|---|---|
| Registro | `POST /registro` | Datos de la cuenta | 201, 400 o 409 |
| Inicio de sesión | `POST /ingresar` | `usuario` y `contrasena` | 200, 400 o 401 |
| Consultar sesión | `GET /sesion` | Cookie de sesión | 200 o 401 |
| Cerrar sesión | `POST /salir` | Cookie de sesión | 204 |

### Registro: `POST /registro`

```json
{
  "nombres": "Rosa Elena",
  "apellidos": "Pardo",
  "cedula": "52123456",
  "correo": "rosa.pardo@correo.com",
  "fechaNacimiento": "1958-04-12",
  "contrasena": "Rosa2026",
  "confirmarContrasena": "Rosa2026"
}
```

| Campo | Validación |
|---|---|
| `nombres`, `apellidos` | Obligatorios, solo letras y espacios, máximo 60 caracteres |
| `cedula` | Obligatoria, solo números, de 6 a 15 dígitos, sin repetir |
| `correo` | Obligatorio, formato nombre@dominio.com, máximo 100 caracteres, sin repetir |
| `fechaNacimiento` | Obligatoria, formato AAAA-MM-DD, desde 1900 y anterior a hoy |
| `contrasena` | Obligatoria, de 6 a 50 caracteres, no puede tener solo espacios |
| `confirmarContrasena` | Igual a `contrasena` |

Respuesta `201 Created`:

```json
{
  "mensaje": "Registro satisfactorio. Ya puede iniciar sesión.",
  "usuario": { "idUsuario": 2, "nombres": "Rosa Elena", "correo": "rosa.pardo@correo.com" }
}
```

### Inicio de sesión: `POST /ingresar`

```json
{ "usuario": "rosa.pardo@correo.com", "contrasena": "Rosa2026" }
```

Respuesta `200 OK`:

```json
{
  "mensaje": "Autenticación satisfactoria.",
  "usuario": { "idUsuario": 2, "nombres": "Rosa Elena", "correo": "rosa.pardo@correo.com" }
}
```

Respuesta `401 Unauthorized`:

```json
{
  "title": "Error en la autenticación",
  "status": 401,
  "detail": "Error en la autenticación: el usuario o la contraseña no son correctos.",
  "instance": "/agi/api/autenticacion/ingresar"
}
```

## Códigos de respuesta

| Código | Cuándo |
|---|---|
| 200 | Autenticación satisfactoria |
| 201 | Cuenta creada |
| 204 | Sesión cerrada |
| 400 | Faltan datos, no cumplen las reglas (detalle en `errores`) o el JSON está mal escrito |
| 401 | Error en la autenticación o no hay sesión |
| 409 | La cédula o el correo ya están registrados |

## Secuencia del inicio de sesión

```mermaid
sequenceDiagram
    participant C as Cliente (React o Postman)
    participant A as AutenticacionApiController
    participant S as UsuarioService
    participant B as MySQL (tabla usuario)
    C->>A: POST /ingresar {usuario, contrasena}
    alt faltan datos
        A-->>C: 400 Datos inválidos
    else datos completos
        A->>S: autenticarUsuario(usuario, contrasena)
        S->>B: SELECT por correo
        B-->>S: hash BCrypt guardado
        S->>S: compara la contraseña con el hash
        alt coincide
            S-->>A: usuario
            A-->>C: 200 Autenticación satisfactoria
        else no coincide o no existe
            S-->>A: vacío
            A-->>C: 401 Error en la autenticación
        end
    end
```

## Clases

| Clase | Responsabilidad |
|---|---|
| `api/AutenticacionApiController` | Recibe las peticiones y arma las respuestas |
| `api/ManejadorErroresApi` | Convierte las excepciones en respuestas JSON |
| `dto/CredencialesDto` | Usuario y contraseña que recibe el inicio de sesión |
| `dto/UsuarioFormulario` | Datos que recibe el registro, con sus validaciones |
| `dto/RespuestaAutenticacion` | Mensaje y usuario que se devuelven |
| `servicio/ValidadorUsuario` | Reglas que dependen de varios campos |
| `servicio/UsuarioService` | Registra y autentica usuarios |
| `servicio/ContrasenaService` | Cifra y verifica con BCrypt |
| `repositorio/UsuarioRepository` | Consulta la tabla `usuario` |
