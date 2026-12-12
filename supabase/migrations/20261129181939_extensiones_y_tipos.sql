
-- =====================================================================
-- 00. Extensiones, tipos enumerados y utilidades comunes
-- =====================================================================
create extension if not exists pgcrypto with schema extensions;

do $$ begin
  create type public.rol_usuario as enum ('cliente', 'entrenador', 'admin');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.estado_suscripcion as enum ('activa', 'pausada', 'cancelada', 'vencida', 'pendiente');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.ciclo_facturacion as enum ('mensual', 'anual');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.estado_pago as enum ('pendiente', 'pagado', 'fallido', 'reembolsado');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.estado_cuota as enum ('al_dia', 'pendiente', 'vencida');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.categoria_clase as enum ('fuerza', 'cardio', 'mente');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.intensidad_clase as enum ('Baja', 'Media', 'Alta', 'Muy Alta');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.estado_reserva as enum ('confirmada', 'lista_espera', 'cancelada', 'asistida', 'no_asistida');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.origen_visita as enum ('app', 'qr', 'recepcion', 'manual');
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.tipo_logro as enum (
    'visitas_totales',
    'visitas_primer_mes',
    'visitas_mes',
    'visitas_anio',
    'racha_dias',
    'horas_entrenadas',
    'visitas_antes_hora'
  );
exception when duplicate_object then null; end $$;

do $$ begin
  create type public.estado_sesion as enum ('programada', 'cancelada', 'finalizada');
exception when duplicate_object then null; end $$;

-- Función genérica para mantener la columna updated_at al día.
create or replace function public.actualizar_updated_at()
returns trigger
language plpgsql
set search_path = public
as $$
begin
  new.updated_at := now();
  return new;
end;
$$;

comment on function public.actualizar_updated_at() is
  'Trigger genérico que actualiza la columna updated_at en cada UPDATE.';
