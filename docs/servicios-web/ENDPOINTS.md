# Endpoints de la API de AGI (versión 6.0)

Evidencia GA7-220501096-AA5-EV03 · Aprendiz: Andrea Nathaly Rey Castiblanco

URL base: `http://localhost:8080/agi/api`

Documentación interactiva: `http://localhost:8080/agi/documentacion-api/`

Cuentas de prueba: `admin@agi.com` / `Agi2026*` (administrador) · `luis.moreno@correo.com` / `Luis2026` (usuario)

| # | Método | Endpoint | Permiso | Qué hace |
|---|---|---|---|---|
| 1 | POST | `http://localhost:8080/agi/api/autenticacion/registro` | Público | Crear una cuenta |
| 2 | POST | `http://localhost:8080/agi/api/autenticacion/ingresar` | Público | Iniciar sesión |
| 3 | GET | `http://localhost:8080/agi/api/autenticacion/sesion` | Público | Usuario conectado |
| 4 | POST | `http://localhost:8080/agi/api/autenticacion/salir` | Público | Cerrar sesión |
| 5 | GET | `http://localhost:8080/agi/api/usuarios` | Administrador | Listar usuarios |
| 6 | POST | `http://localhost:8080/agi/api/usuarios` | Administrador | Crear un usuario con su rol |
| 7 | GET | `http://localhost:8080/agi/api/usuarios/{idUsuario}` | Administrador | Consultar un usuario |
| 8 | PUT | `http://localhost:8080/agi/api/usuarios/{idUsuario}` | Administrador | Actualizar datos y rol |
| 9 | DELETE | `http://localhost:8080/agi/api/usuarios/{idUsuario}` | Administrador | Eliminar un usuario |
| 10 | GET | `http://localhost:8080/agi/api/usuarios/{idUsuario}/progreso` | Administrador | Avance de un usuario |
| 11 | GET | `http://localhost:8080/agi/api/categorias` | Público | Listar categorías |
| 12 | POST | `http://localhost:8080/agi/api/categorias` | Administrador | Crear una categoría |
| 13 | GET | `http://localhost:8080/agi/api/categorias/{idCategoria}` | Público | Consultar una categoría |
| 14 | PUT | `http://localhost:8080/agi/api/categorias/{idCategoria}` | Administrador | Cambiar el nombre |
| 15 | DELETE | `http://localhost:8080/agi/api/categorias/{idCategoria}` | Administrador | Eliminar una categoría sin guías |
| 16 | GET | `http://localhost:8080/agi/api/guias` | Público | Catálogo de guías |
| 17 | POST | `http://localhost:8080/agi/api/guias` | Administrador | Crear una guía |
| 18 | GET | `http://localhost:8080/agi/api/guias/{idGuia}` | Público | Guía con sus pasos en orden |
| 19 | PUT | `http://localhost:8080/agi/api/guias/{idGuia}` | Administrador | Actualizar una guía |
| 20 | DELETE | `http://localhost:8080/agi/api/guias/{idGuia}` | Administrador | Eliminar una guía |
| 21 | GET | `http://localhost:8080/agi/api/guias/{idGuia}/pasos` | Público | Pasos de una guía |
| 22 | POST | `http://localhost:8080/agi/api/guias/{idGuia}/pasos` | Administrador | Agregar un paso |
| 23 | GET | `http://localhost:8080/agi/api/guias/{idGuia}/pasos/{idPaso}` | Público | Consultar un paso |
| 24 | PUT | `http://localhost:8080/agi/api/guias/{idGuia}/pasos/{idPaso}` | Administrador | Actualizar un paso |
| 25 | DELETE | `http://localhost:8080/agi/api/guias/{idGuia}/pasos/{idPaso}` | Administrador | Eliminar un paso |
| 26 | GET | `http://localhost:8080/agi/api/progreso` | Sesión | Mi avance en cada guía |
| 27 | GET | `http://localhost:8080/agi/api/progreso/resumen` | Sesión | Resumen de mi avance |
| 28 | GET | `http://localhost:8080/agi/api/progreso/guias/{idGuia}` | Sesión | Mi avance en una guía |
| 29 | PUT | `http://localhost:8080/agi/api/progreso/guias/{idGuia}` | Sesión | Guardar el estado de una guía |
| 30 | DELETE | `http://localhost:8080/agi/api/progreso/guias/{idGuia}` | Sesión | Borrar mi avance para empezar de nuevo |
