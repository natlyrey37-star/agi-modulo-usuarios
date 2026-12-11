-- =============================================================
-- Proyecto AGI - Asistente Guía Interactivo
-- Actualización de la base "agi" a la versión 6.0 SIN borrar los datos
-- Evidencia GA7-220501096-AA5-EV03 - Diseño y desarrollo de servicios web
--
-- Úselo si ya tiene la base de la versión 3.0 a 5.0 con usuarios o guías
-- que quiere conservar. Si prefiere empezar de cero, ejecute agi_bd.sql.
-- Ejecútelo una sola vez (la segunda vez MySQL avisa que las columnas ya existen).
-- =============================================================

USE agi;

-- 1. Rol de cada cuenta: las existentes quedan como usuario
ALTER TABLE usuario
  ADD COLUMN rol VARCHAR(20) NOT NULL DEFAULT 'usuario' AFTER fecha_nacimiento,
  ADD CONSTRAINT chk_usuario_rol CHECK (rol IN ('administrador', 'usuario'));

-- 2. La cuenta de administración inicial recupera sus permisos
UPDATE usuario SET rol = 'administrador' WHERE correo = 'admin@agi.com';

-- 3. El nombre de una categoría no se repite
ALTER TABLE categoria
  ADD CONSTRAINT uq_categoria_nombre UNIQUE (nombre_categoria);

-- 4. Un solo registro de avance por persona y guía
ALTER TABLE progreso
  ADD CONSTRAINT uq_progreso_usuario_guia UNIQUE (id_usuario, id_guia);

-- Revisión: debe aparecer admin@agi.com con el rol administrador
SELECT id_usuario, correo, rol FROM usuario ORDER BY id_usuario;
