
-- =====================================================================
-- 12. Contador de plazas en esquema privado y vista pública invocadora
-- =====================================================================

-- Esquema no expuesto por la API: solo se usa desde funciones y vistas.
create schema if not exists private;
revoke all on schema private from public;
grant usage on schema private to anon, authenticated;

-- Cuenta todas las reservas confirmadas sin exponerlas a los clientes.
create or replace function private.plazas_ocupadas(p_sesion_id uuid)
returns integer
language sql
stable
security definer
set search_path = public
as $$
  select count(*)::int
  from public.reservas_clase
  where sesion_id = p_sesion_id
    and estado in ('confirmada', 'asistida');
$$;

comment on function private.plazas_ocupadas(uuid) is
  'Cuenta las plazas ocupadas de una sesión. Vive en el esquema privado para no exponer un RPC de definer al API público.';

revoke all on function private.plazas_ocupadas(uuid) from public;
grant execute on function private.plazas_ocupadas(uuid) to anon, authenticated;

-- Envoltorio público sin privilegios elevados; conserva la firma anterior.
create or replace function public.plazas_ocupadas(p_sesion_id uuid)
returns integer
language sql
stable
security invoker
set search_path = public, private
as $$
  select private.plazas_ocupadas(p_sesion_id);
$$;

comment on function public.plazas_ocupadas(uuid) is
  'Plazas confirmadas de una sesión. Delega el conteo en el esquema privado.';

revoke all on function public.plazas_ocupadas(uuid) from public;
grant execute on function public.plazas_ocupadas(uuid) to anon, authenticated;

-- La vista vuelve a respetar la RLS del usuario que consulta.
alter view public.vista_sesiones_disponibles set (security_invoker = true);

comment on view public.vista_sesiones_disponibles is
  'Próximas sesiones con plazas ocupadas y libres, lista para el calendario de reservas.';
