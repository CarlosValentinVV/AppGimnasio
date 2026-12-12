
-- =====================================================================
-- 09. Endurecimiento de permisos, protección de campos e índices
-- =====================================================================

-- Permite que los triggers internos (puntos, sincronización de auth)
-- actualicen campos protegidos sin abrir la puerta a los clientes.
create or replace function public.proteger_campos_perfil()
returns trigger
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_email text;
  v_admin boolean;
begin
  select u.email into v_email from auth.users u where u.id = new.id;
  new.email := v_email;
  new.id := old.id;

  -- Las actualizaciones anidadas las hacen funciones internas de confianza.
  if pg_trigger_depth() > 1 then
    return new;
  end if;

  v_admin := exists (
    select 1 from public.perfiles p
    where p.id = auth.uid() and p.rol = 'admin'
  );

  if auth.uid() is not null and not v_admin then
    new.rol := old.rol;
    new.nivel := old.nivel;
    new.puntos_nivel := old.puntos_nivel;
    new.puntos_siguiente_nivel := old.puntos_siguiente_nivel;
    new.miembro_desde := old.miembro_desde;
  end if;

  return new;
end;
$$;

comment on function public.proteger_campos_perfil() is
  'Trigger de perfiles: impide que un cliente modifique rol, nivel, puntos o antigüedad. Las funciones internas pueden hacerlo.';

-- Índices para claves foráneas sin cobertura.
create index if not exists idx_clases_entrenador on public.clases (entrenador_id);
create index if not exists idx_logros_usuario_logro on public.logros_usuario (logro_id);
create index if not exists idx_sesiones_entrenador on public.sesiones_clase (entrenador_id);
create index if not exists idx_suscripciones_plan on public.suscripciones (plan_id);
create index if not exists idx_visitas_sesion on public.visitas (sesion_id);
create index if not exists idx_visitas_zona on public.visitas (zona_id);

-- Políticas con auth.uid() evaluado una sola vez por consulta.
drop policy if exists "perfil_propio_lectura" on public.perfiles;
create policy "perfil_propio_lectura"
  on public.perfiles for select to authenticated
  using (id = (select auth.uid()) or (select public.es_admin()));

drop policy if exists "perfil_propio_actualizacion" on public.perfiles;
create policy "perfil_propio_actualizacion"
  on public.perfiles for update to authenticated
  using (id = (select auth.uid()) or (select public.es_admin()))
  with check (id = (select auth.uid()) or (select public.es_admin()));

drop policy if exists "suscripcion_propia_lectura" on public.suscripciones;
create policy "suscripcion_propia_lectura"
  on public.suscripciones for select to authenticated
  using (usuario_id = (select auth.uid()) or (select public.es_admin()));

drop policy if exists "pago_propio_lectura" on public.pagos;
create policy "pago_propio_lectura"
  on public.pagos for select to authenticated
  using (usuario_id = (select auth.uid()) or (select public.es_admin()));

drop policy if exists "reserva_propia_lectura" on public.reservas_clase;
create policy "reserva_propia_lectura"
  on public.reservas_clase for select to authenticated
  using (usuario_id = (select auth.uid()) or (select public.es_admin()));

drop policy if exists "visita_propia_lectura" on public.visitas;
create policy "visita_propia_lectura"
  on public.visitas for select to authenticated
  using (usuario_id = (select auth.uid()) or (select public.es_admin()));

drop policy if exists "objetivos_propios_todo" on public.objetivos_mensuales;
create policy "objetivos_propios_todo"
  on public.objetivos_mensuales for all to authenticated
  using (usuario_id = (select auth.uid()))
  with check (usuario_id = (select auth.uid()));

drop policy if exists "logro_propio_lectura" on public.logros_usuario;
create policy "logro_propio_lectura"
  on public.logros_usuario for select to authenticated
  using (usuario_id = (select auth.uid()) or (select public.es_admin()));

drop policy if exists "puntos_propios_lectura" on public.movimientos_puntos;
create policy "puntos_propios_lectura"
  on public.movimientos_puntos for select to authenticated
  using (usuario_id = (select auth.uid()) or (select public.es_admin()));

-- Los anónimos no deben poder invocar funciones internas.
revoke execute on function public.es_admin() from anon;
revoke execute on function public.evaluar_logros(uuid) from anon;
revoke execute on function public.registrar_visita(uuid, uuid, public.origen_visita, uuid) from anon;
revoke execute on function public.registrar_salida(uuid) from anon;
revoke execute on function public.reservar_sesion(uuid) from anon;
revoke execute on function public.cancelar_reserva(uuid) from anon;
revoke execute on function public.generar_sesiones(integer) from anon;

-- Funciones que solo se ejecutan como triggers.
revoke execute on function public.actualizar_updated_at() from anon, authenticated;
revoke execute on function public.manejar_nuevo_usuario() from anon, authenticated;
revoke execute on function public.sincronizar_usuario_auth() from anon, authenticated;
revoke execute on function public.proteger_campos_perfil() from anon, authenticated;
revoke execute on function public.otorgar_puntos_visita() from anon, authenticated;
revoke execute on function public.manejar_pago_pagado() from anon, authenticated;
revoke execute on function public.sincronizar_usuario_pago() from anon, authenticated;

-- plazas_ocupadas se mantiene accesible a anónimos porque la vista pública
-- vista_sesiones_disponibles la invoca para mostrar plazas libres.
