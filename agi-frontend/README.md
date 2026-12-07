# AGI – Front-end en React (versión 5.0)

Aplicación que usa la persona adulta mayor: iniciar sesión, crear cuenta y seguir las guías paso a paso. Consume la API REST del back-end en Spring Boot (`/agi/api`).

Evidencia GA7-220501096-AA4-EV03 · Andrea Nathaly Rey Castiblanco · Ficha 3336213

## Tecnologías

- React 19 y React Router 8 (modo declarativo, todo se importa desde `react-router`)
- Vite como herramienta de desarrollo y compilación
- CSS propio con las clases y colores del prototipo (evidencia GA5-220501095-AA1-EV07)
- `fetch` del navegador para consumir la API
- oxlint (incluido en la plantilla actual de Vite) para revisar el código: `npm run lint`

## Rutas

| Ruta | Página | Acceso |
|---|---|---|
| `/agi/app/login` | PaginaLogin | Pública |
| `/agi/app/registro` | PaginaRegistro | Pública |
| `/agi/app/error-acceso` | PaginaErrorAcceso | Pública |
| `/agi/app/` | PaginaPanel | Requiere sesión |
| `/agi/app/guias/:idGuia` | PaginaGuia | Requiere sesión |
| cualquier otra | PaginaNoEncontrada | Pública |

## Estructura

```
src/
├── main.jsx                 punto de entrada
├── App.jsx                  rutas de la aplicación (mapa de navegación)
├── estilos/app.css          estilos del prototipo
├── contexto/                ContextoSesion.js y ProveedorSesion.jsx (usuario en sesión)
├── hooks/                   useSesion.js y useConsultaApi.js
├── servicios/apiAgi.js      todas las peticiones a la API
├── utilidades/              validaciones.js y coloresCategoria.js
├── componentes/             12 componentes de estructura y reutilizables
└── paginas/                 6 páginas, una por pantalla
```

## Comandos

```
npm install      instala las dependencias (una sola vez)
npm run dev      servidor de desarrollo en http://localhost:5173/agi/app/
npm run build    compila la app dentro de ../src/main/resources/static/app
npm run lint     revisa el código
npm test         ejecuta las 53 pruebas con Vitest y React Testing Library
```

En desarrollo, Vite reenvía las peticiones de `/agi/api` al back-end en `http://localhost:8080`, por lo que Spring Boot debe estar encendido.

## Pruebas

Cada archivo `*.test.js` o `*.test.jsx` está junto al código que prueba. `src/pruebas/` tiene la configuración y las funciones de apoyo.

| Archivo | Qué prueba |
|---|---|
| `utilidades/validaciones.test.js` | Reglas de los formularios |
| `servicios/apiAgi.test.js` | Peticiones al servicio web y manejo de errores |
| `componentes/*.test.jsx` | CampoTexto, TarjetaGuia y RutaProtegida |
| `paginas/PaginaRegistro.test.jsx` | Formulario de registro completo |
| `App.test.jsx` | Integración: ingresar, seguir una guía, filtrar y salir |

## Estándar de codificación

- Componentes en PascalCase, un archivo `.jsx` por componente (`TarjetaGuia.jsx`).
- Hooks personalizados con el prefijo `use` (`useConsultaApi`).
- Variables y funciones en camelCase y en español, con verbo al inicio (`obtenerGuia`, `validarCorreo`).
- Props de eventos con el prefijo `on` (`onEmpezar`, `onSiguiente`).
- Constantes globales en UPPER_SNAKE_CASE (`COLORES_CATEGORIA`, `URL_API`).
- Clases de CSS en kebab-case, reutilizando las del prototipo (`login-container`, `guide-card`).
- Comentarios en español al inicio de cada archivo y en la lógica que no es evidente.
