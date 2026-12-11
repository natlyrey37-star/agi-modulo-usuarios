# AGI – Asistente Guía Interactivo

Módulo de **usuarios y guías paso a paso** del proyecto AGI, una aplicación que acompaña a las personas adultas mayores en el uso básico del celular. Desde la versión 3.0 está construido con el framework **Spring Boot** y guarda la información en la base de datos MySQL `agi`. Desde la versión 4.0, la aplicación que usa la persona adulta mayor tiene un **front-end en React**. La versión 5.0 ofrece los **servicios web de registro e inicio de sesión** y la versión 6.0 completa la **API del proyecto**: usuarios y roles, categorías, guías, pasos y el avance de cada persona.

Aprendiz: Andrea Nathaly Rey Castiblanco · SENA · Análisis y Desarrollo de Software · Ficha 3336213

## Versiones

| Versión | Etiqueta | Qué incluye | Evidencia |
|---|---|---|---|
| 1.0 | `v1.0-consola` | CRUD de usuarios en consola con JDBC y patrón DAO | GA7-220501096-AA2-EV01 |
| 2.0 | `v2.0-web` | Aplicación web con servlets, JSP y formularios GET/POST en Tomcat | GA7-220501096-AA2-EV02 |
| 3.0 | `v3.0-spring` | Spring Boot: web con Thymeleaf, Spring Data JPA, API REST y cliente móvil | GA7-220501096-AA3-EV01 |
| 3.1 | `v3.1-pruebas` | 58 pruebas automatizadas (JUnit 5, Mockito, MockMvc) y casos de prueba documentados | GA7-220501096-AA3-EV02 |
| 4.0 | `v4.0-react` | Front-end en React (Vite + React Router) y API REST de sesión | GA7-220501096-AA4-EV03 |
| 5.0 | `v5.0-servicios` | Servicios web de registro e inicio de sesión, y pruebas del front-end | GA7-220501096-AA5-EV01 |
| 6.0 | `v6.0-api` | API del proyecto (30 servicios), roles, progreso y documentación Swagger | GA7-220501096-AA5-EV03 |

Las versiones anteriores se conservan en sus etiquetas: `git checkout v2.0-web`.

## Tecnologías

- Java 17 o superior (el equipo de desarrollo usa JDK 25)
- Spring Boot 4.1 (Spring MVC, Spring Data JPA con Hibernate, Bean Validation)
- Thymeleaf para las vistas web
- Tomcat embebido (no hay que instalar Tomcat aparte)
- MySQL Server 8.0 + MySQL Connector/J (lo descarga Maven)
- Spring Security Crypto (BCrypt) para cifrar contraseñas
- React 19, React Router 8 y Vite para el front-end (versión 4.0)
- Vitest y React Testing Library para probar el front-end (versión 5.0)
- Node.js 22.22 o superior, solo para modificar o probar el front-end
- Maven Wrapper (`mvnw`), Visual Studio Code, Git y GitHub

## Estructura

```
AGI_Modulo_Usuarios/
├── pom.xml                         dependencias y configuración de Maven
├── mvnw, mvnw.cmd, .mvn/           Maven Wrapper (no hace falta instalar Maven)
├── config/db.properties.ejemplo    plantilla de conexión (copiar como db.properties)
├── agi-frontend/                   código fuente del front-end en React (ver su README)
├── db/
│   ├── agi_bd.sql                  crea la base agi con datos iniciales (versión 6.0)
│   ├── actualizar_v6.sql           pasa una base existente a la 6.0 sin borrar datos
│   └── usuario_aplicacion.sql      cuenta de MySQL con permisos mínimos (opcional)
└── src/main/
    ├── java/co/edu/sena/agi/
    │   ├── AgiApplication.java     clase principal (arranca Spring Boot)
    │   ├── config/                 WebConfig, SesionInterceptor
    │   ├── seguridad/              permisos de la API: @RequiereSesion, @RequiereAdministrador
    │   ├── modelo/                 entidades JPA: Usuario, Categoria, Guia, Paso, Progreso
    │   ├── repositorio/            interfaces de Spring Data JPA
    │   ├── servicio/               reglas de negocio y transacciones
    │   ├── dto/                    formularios y objetos de la API
    │   ├── excepcion/              excepciones propias
    │   ├── controlador/            controladores web (Thymeleaf)
    │   └── api/                    controladores REST (JSON)
    └── resources/
        ├── application.properties
        ├── messages.properties
        ├── templates/              vistas Thymeleaf
        └── static/
            ├── css/estilos.css
            └── app/                front-end React ya compilado (lo genera npm run build)
src/test/java/co/edu/sena/agi/      pruebas automatizadas (dto, servicio, controlador, api)
docs/pruebas/casos_de_prueba.md     historias de usuario y casos de prueba ejecutados
docs/frontend/recorrido_navegacion.md  pruebas de navegación del front-end React
docs/servicios-web/diseno_servicios_web.md  diseño de los servicios de registro e inicio de sesión
docs/servicios-web/servicios_proyecto.md    diseño y documentación de la API del proyecto (versión 6.0)
docs/servicios-web/ENDPOINTS.md             lista de los 30 endpoints
src/main/resources/static/documentacion-api/  Swagger UI + openapi.yaml (versión 6.0)
```

## Cómo ejecutarlo

1. Ejecutar `db/agi_bd.sql` en MySQL Workbench (crea la base `agi` desde cero).
2. Copiar `config/db.properties.ejemplo` como `config/db.properties` y escribir el usuario y la clave de MySQL.
3. En la terminal de VS Code, dentro del proyecto: `.\mvnw.cmd spring-boot:run` (en Linux o Mac: `./mvnw spring-boot:run`).
4. Abrir `http://localhost:8080/agi/` e ingresar con `admin@agi.com` / `Agi2026*` (administrador).
   Cuenta con el rol usuario: `luis.moreno@correo.com` / `Luis2026`.
5. Front-end en React (versión 4.0): abrir `http://localhost:8080/agi/app/`. Ya viene compilado dentro del proyecto, así que no hace falta instalar Node.js para usarlo.
6. Documentación de la API (versión 6.0): abrir `http://localhost:8080/agi/documentacion-api/`.

Si ya tenía la base de una versión anterior con datos que quiere conservar, ejecute `db/actualizar_v6.sql` en lugar de `db/agi_bd.sql`.

Para generar el ejecutable independiente: `.\mvnw.cmd package` y luego `java -jar target\agi.jar`.

## Pruebas

- Back-end: `.\mvnw.cmd test` ejecuta 147 pruebas con JUnit, Mockito y MockMvc. No necesitan MySQL: los repositorios se reemplazan por objetos simulados.
- Front-end: `cd agi-frontend`, `npm install` (una sola vez) y `npm test` ejecutan 59 pruebas con Vitest y React Testing Library. No necesitan el back-end: el servicio web se simula.
- Funcionales y de validación: 47 casos documentados en `docs/pruebas/casos_de_prueba.md`, con las historias de usuario y sus criterios de aceptación.

## Rutas de la aplicación web

| URL | Método | Acción |
|---|---|---|
| `/login` | GET / POST | Formulario e inicio de sesión |
| `/salir` | POST | Cerrar sesión |
| `/registro` | GET / POST | Crear cuenta (público) |
| `/panel` | GET | Resumen de la base de datos |
| `/usuarios` | GET | Listar usuarios (`?id=N` para buscar) |
| `/usuarios/nuevo` | GET | Formulario de registro |
| `/usuarios` | POST | Registrar usuario |
| `/usuarios/{id}/editar` | GET | Formulario de edición |
| `/usuarios/{id}` | POST | Actualizar usuario |
| `/usuarios/{id}/eliminar` | POST | Eliminar usuario |
| `/guias` | GET | Listar guías (`?categoria=N` para filtrar) |
| `/guias/nueva` | GET | Formulario de guía |
| `/guias` | POST | Registrar guía |
| `/guias/{id}` | GET | Detalle con sus pasos |
| `/guias/{id}/editar` | GET | Formulario de edición |
| `/guias/{id}` | POST | Actualizar guía |
| `/guias/{id}/eliminar` | POST | Eliminar guía y sus pasos |
| `/guias/{id}/pasos` | POST | Agregar paso |
| `/guias/{id}/pasos/{idPaso}/editar` | GET | Formulario de edición del paso |
| `/guias/{id}/pasos/{idPaso}` | POST | Actualizar paso |
| `/guias/{id}/pasos/{idPaso}/eliminar` | POST | Eliminar paso |

## Servicios web (API REST)

- Diseño y documentación de cada servicio: `docs/servicios-web/servicios_proyecto.md`.
- Lista de endpoints: `docs/servicios-web/ENDPOINTS.md`.
- Documentación interactiva (Swagger UI), con la aplicación encendida: `http://localhost:8080/agi/documentacion-api/`.
- Registro e inicio de sesión (versión 5.0): `docs/servicios-web/diseno_servicios_web.md`.

URL base: `http://localhost:8080/agi/api`

| Grupo | Rutas | Permiso |
|---|---|---|
| Autenticación | `/autenticacion/registro`, `/ingresar`, `/sesion`, `/salir` | Público |
| Usuarios | `/usuarios`, `/usuarios/{id}`, `/usuarios/{id}/progreso` | Administrador |
| Categorías | `/categorias`, `/categorias/{id}` | Consultar: público · Cambiar: administrador |
| Guías | `/guias`, `/guias/{id}` | Consultar: público · Cambiar: administrador |
| Pasos | `/guias/{id}/pasos`, `/guias/{id}/pasos/{idPaso}` | Consultar: público · Cambiar: administrador |
| Progreso | `/progreso`, `/progreso/resumen`, `/progreso/guias/{id}` | Sesión |

Los errores se responden con el formato estándar ProblemDetail (RFC 9457): 400 datos inválidos, 401 sin sesión, 403 sin permiso, 404 no existe, 409 dato repetido o regla del negocio, 415 cuerpo que no es JSON.

Ejemplo desde PowerShell, con la aplicación encendida:

```powershell
$sesion = New-Object Microsoft.PowerShell.Commands.WebRequestSession
$datos = '{"usuario": "admin@agi.com", "contrasena": "Agi2026*"}'
Invoke-RestMethod -Method Post -ContentType "application/json" -Body $datos -WebSession $sesion -Uri http://localhost:8080/agi/api/autenticacion/ingresar
Invoke-RestMethod -WebSession $sesion -Uri http://localhost:8080/agi/api/usuarios
```

## Front-end en React (versión 4.0)

Pantallas en `http://localhost:8080/agi/app/`: inicio de sesión, crear cuenta, error de acceso, panel principal con filtro por categoría, guía paso a paso con barra de progreso y felicitación final. Las rutas internas (panel y guías) exigen haber iniciado sesión.

El código fuente está en `agi-frontend/` (20 componentes y 5 módulos de lógica). Para modificarlo:

1. `cd agi-frontend` y `npm install` (una sola vez).
2. Con el back-end encendido, `npm run dev` y abrir `http://localhost:5173/agi/app/`.
3. `npm run build` compila la versión final dentro de `src/main/resources/static/app`.
