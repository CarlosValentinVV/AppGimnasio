-- =====================================================================
-- Datos iniciales para el entorno local
-- =====================================================================
--
-- Los catálogos del gimnasio (contenido de la web, planes, clases,
-- entrenadores, logros y configuración) se cargan en la migración
-- `20261129182322_datos_iniciales.sql`. Se dejan ahí, y no en este archivo,
-- para que la integración de GitHub con Supabase los aplique también en el
-- proyecto remoto.
--
-- `supabase db reset` ejecuta las migraciones y después este seed. Aquí solo
-- se generan las sesiones reservables de las próximas semanas, de forma
-- idempotente (la función omite las que ya existen).

select public.generar_sesiones(4);
