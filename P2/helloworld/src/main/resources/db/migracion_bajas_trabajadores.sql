-- =====================================================================
-- Práctica 2 - API REST de trabajadores
-- Migración para el borrado lógico de veterinarios y monitores.
--
-- Ejecutar UNA SOLA VEZ sobre la base de datos ya existente.
-- No borra ni modifica datos: solo añade una columna vacía (NULL).
-- Un trabajador con fecha_baja = NULL está en activo.
-- =====================================================================

ALTER TABLE veterinarios ADD COLUMN fecha_baja DATE DEFAULT NULL;
ALTER TABLE monitores ADD COLUMN fecha_baja DATE DEFAULT NULL;
