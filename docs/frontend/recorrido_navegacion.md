# Pruebas de navegación del front-end React (versión 4.0)

Evidencia GA7-220501096-AA4-EV03 · Proyecto AGI

Recorrido ejecutado en Google Chrome con pantalla de celular (430 px) y de escritorio (1280 px). Datos iniciales del script `db/agi_bd.sql`.

| # | Acción | Resultado esperado | Historia |
|---|---|---|---|
| 1 | Abrir `/agi/app/guias/1` sin haber iniciado sesión | Redirige a `/agi/app/login` | HU-11 |
| 2 | Tocar **Ingresar** con los campos vacíos | Muestra «Escriba su correo.» y «Escriba su contraseña.» debajo de cada campo | HU-01 |
| 3 | Ingresar `admin@agi.com` con una contraseña errada | Abre la pantalla **Error al iniciar sesión** con el botón **Reintentar** | HU-01 |
| 4 | Tocar **Reintentar** y luego **¿No tiene cuenta? Regístrese** | Vuelve al inicio de sesión y después abre **Crear cuenta** | HU-02 |
| 5 | Registrar con apellido «Pardo3», cédula «52A23», correo sin dominio, sin fecha y contraseñas distintas | Muestra el mensaje de cada campo y no envía el formulario | HU-02 |
| 6 | Registrar con la cédula `1000000001` (ya existe) | El servidor responde «Ya existe un usuario registrado con esa cédula.» debajo del campo | HU-02 |
| 7 | Registrar con datos válidos | Vuelve al inicio de sesión con «Su cuenta quedó registrada. Ya puede iniciar sesión.» | HU-02 |
| 8 | Iniciar sesión con la cuenta nueva | Abre el panel con «Hola, Rosa», el mensaje **Sesión iniciada** y las 3 guías | HU-01 |
| 9 | Tocar el filtro **Multimedia** y luego **Todas** | Muestra solo «Tomar una foto» y después las 3 guías | HU-10 |
| 10 | Abrir **Hacer una llamada** | Muestra «Paso 1 de 4», la barra al 25 % y **Anterior** deshabilitado | HU-10 |
| 11 | **Siguiente**, **Anterior** y tres veces **Siguiente** | Avanza y retrocede; en el paso 4 el botón cambia a **Terminar** | HU-10 |
| 12 | Tocar **Terminar** y luego **Volver a mis guías** | Muestra «¡Lo logró!» y regresa al panel | HU-10 |
| 13 | Abrir **Tomar una foto** y recargar la página (F5) | La guía sigue abierta en verde y la sesión se conserva | HU-10, HU-11 |
| 14 | Abrir `/agi/app/guias/99` | Muestra «No existe una guía con el id 99.» y el botón para volver | HU-10 |
| 15 | Ir a una dirección que no existe dentro de la app | Muestra **No encontramos esta página** con el botón **Ir al inicio** | — |
| 16 | Tocar **Salir** y luego abrir `/agi/app/` | Vuelve al inicio de sesión con «Cerró la sesión correctamente.» y el panel ya no se abre | HU-11 |
