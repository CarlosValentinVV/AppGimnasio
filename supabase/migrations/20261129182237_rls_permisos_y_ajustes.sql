
-- =====================================================================
-- 07. Row Level Security, permisos y ajustes finales
-- =====================================================================

-- Corrección de nombre del trigger de visitas.
alter trigger trg_visitas_updated_at on public.visitas
  rename to trg_visitas_updated_at;

-- ---------------------------------------------------------------------
-- Activar RLS en todas las tablas
-- ---------------------------------------------------------------------
alter table public.gimnasio enable row level security;
alter table public.horarios_gimnasio enable row level security;
alter table public.estadisticas_gimnasio enable row level security;
alter table public.caracteristicas_gimnasio enable row level security;
alter table public.zonas enable row level security;
alter table public.testimonios enable row level security;
alter table public.preguntas_frecuentes enable row level security;
alter table public.perfiles enable row level security;
alter table public.planes enable row level security;
alter table public.plan_caracteristicas enable row level security;
alter table public.suscripciones enable row level security;
alter table public.pagos enable row level security;
alter table public.entrenadores enable row level security;
alter table public.clases enable row level security;
alter table public.horarios_clase enable row level security;
alter table public.sesiones_clase enable row level security;
alter table public.reservas_clase enable row level security;
alter table public.visitas enable row level security;
alter table public.objetivos_mensuales enable row level security;
alter table public.logros enable row level security;
alter table public.logros_usuario enable row level security;
alter table public.movimientos_puntos enable row level security;
alter table public.configuracion enable row level security;

-- ---------------------------------------------------------------------
-- Contenido público: lectura para anónimos y usuarios autenticados
-- ---------------------------------------------------------------------
create policy "lectura_publica_gimnasio"
  on public.gimnasio for select to anon, authenticated using (true);

create policy "lectura_publica_horarios_gimnasio"
  on public.horarios_gimnasio for select to anon, authenticated using (true);

create policy "lectura_publica_estadisticas"
  on public.estadisticas_gimnasio for select to anon, authenticated using (activa);

create policy "lectura_publica_caracteristicas"
  on public.caracteristicas_gimnasio for select to anon, authenticated using (activa);

create policy "lectura_publica_zonas"
  on public.zonas for select to anon, authenticated using (activa);

create policy "lectura_publica_testimonios"
  on public.testimonios for select to anon, authenticated using (aprobado);

create policy "lectura_publica_preguntas"
  on public.preguntas_frecuentes for select to anon, authenticated using (activa);

create policy "lectura_publica_planes"
  on public.planes for select to anon, authenticated using (activo);

create policy "lectura_publica_plan_caracteristicas"
  on public.plan_caracteristicas for select to anon, authenticated using (true);

create policy "lectura_publica_entrenadores"
  on public.entrenadores for select to anon, authenticated using (activo);

create policy "lectura_publica_clases"
  on public.clases for select to anon, authenticated using (activa);

create policy "lectura_publica_horarios_clase"
  on public.horarios_clase for select to anon, authenticated using (activo);

create policy "lectura_publica_sesiones"
  on public.sesiones_clase for select to anon, authenticated using (estado <> 'cancelada');

create policy "lectura_publica_logros"
  on public.logros for select to anon, authenticated using (activo);

create policy "lectura_autenticada_configuracion"
  on public.configuracion for select to authenticated using (true);

-- ---------------------------------------------------------------------
-- Administración del contenido
-- ---------------------------------------------------------------------
create policy "admin_gestiona_gimnasio"
  on public.gimnasio for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_horarios_gimnasio"
  on public.horarios_gimnasio for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_estadisticas"
  on public.estadisticas_gimnasio for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_caracteristicas"
  on public.caracteristicas_gimnasio for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_zonas"
  on public.zonas for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_testimonios"
  on public.testimonios for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_preguntas"
  on public.preguntas_frecuentes for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_planes"
  on public.planes for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_plan_caracteristicas"
  on public.plan_caracteristicas for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_entrenadores"
  on public.entrenadores for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_clases"
  on public.clases for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_horarios_clase"
  on public.horarios_clase for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_sesiones"
  on public.sesiones_clase for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_logros"
  on public.logros for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "admin_gestiona_configuracion"
  on public.configuracion for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

-- ---------------------------------------------------------------------
-- Perfiles
-- ---------------------------------------------------------------------
create policy "perfil_propio_lectura"
  on public.perfiles for select to authenticated
  using (id = auth.uid() or public.es_admin());

create policy "perfil_propio_actualizacion"
  on public.perfiles for update to authenticated
  using (id = auth.uid() or public.es_admin())
  with check (id = auth.uid() or public.es_admin());

create policy "admin_inserta_perfiles"
  on public.perfiles for insert to authenticated
  with check (public.es_admin());

create policy "admin_borra_perfiles"
  on public.perfiles for delete to authenticated
  using (public.es_admin());

-- ---------------------------------------------------------------------
-- Suscripciones y pagos
-- ---------------------------------------------------------------------
create policy "suscripcion_propia_lectura"
  on public.suscripciones for select to authenticated
  using (usuario_id = auth.uid() or public.es_admin());

create policy "admin_gestiona_suscripciones"
  on public.suscripciones for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "pago_propio_lectura"
  on public.pagos for select to authenticated
  using (usuario_id = auth.uid() or public.es_admin());

create policy "admin_gestiona_pagos"
  on public.pagos for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

-- ---------------------------------------------------------------------
-- Reservas de clases
-- ---------------------------------------------------------------------
create policy "reserva_propia_lectura"
  on public.reservas_clase for select to authenticated
  using (usuario_id = auth.uid() or public.es_admin());

create policy "admin_gestiona_reservas"
  on public.reservas_clase for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

-- ---------------------------------------------------------------------
-- Visitas
-- ---------------------------------------------------------------------
create policy "visita_propia_lectura"
  on public.visitas for select to authenticated
  using (usuario_id = auth.uid() or public.es_admin());

create policy "admin_gestiona_visitas"
  on public.visitas for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

-- ---------------------------------------------------------------------
-- Objetivos mensuales
-- ---------------------------------------------------------------------
create policy "objetivos_propios_todo"
  on public.objetivos_mensuales for all to authenticated
  using (usuario_id = auth.uid())
  with check (usuario_id = auth.uid());

create policy "admin_gestiona_objetivos"
  on public.objetivos_mensuales for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

-- ---------------------------------------------------------------------
-- Logros y puntos
-- ---------------------------------------------------------------------
create policy "logro_propio_lectura"
  on public.logros_usuario for select to authenticated
  using (usuario_id = auth.uid() or public.es_admin());

create policy "admin_gestiona_logros_usuario"
  on public.logros_usuario for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

create policy "puntos_propios_lectura"
  on public.movimientos_puntos for select to authenticated
  using (usuario_id = auth.uid() or public.es_admin());

create policy "admin_gestiona_puntos"
  on public.movimientos_puntos for all to authenticated
  using (public.es_admin()) with check (public.es_admin());

-- ---------------------------------------------------------------------
-- Permisos de tablas
-- ---------------------------------------------------------------------
grant usage on schema public to anon, authenticated;

grant select on
  public.gimnasio,
  public.horarios_gimnasio,
  public.estadisticas_gimnasio,
  public.caracteristicas_gimnasio,
  public.zonas,
  public.testimonios,
  public.preguntas_frecuentes,
  public.planes,
  public.plan_caracteristicas,
  public.entrenadores,
  public.clases,
  public.horarios_clase,
  public.sesiones_clase,
  public.logros
to anon, authenticated;

grant select, insert, update, delete on all tables in schema public to authenticated;

-- ---------------------------------------------------------------------
-- Permisos de funciones RPC y vistas
-- ---------------------------------------------------------------------
revoke execute on function public.es_admin() from public;
grant execute on function public.es_admin() to authenticated;

revoke execute on function public.evaluar_logros(uuid) from public;
grant execute on function public.evaluar_logros(uuid) to authenticated;

revoke execute on function public.registrar_visita(uuid, uuid, public.origen_visita, uuid) from public;
grant execute on function public.registrar_visita(uuid, uuid, public.origen_visita, uuid) to authenticated;

revoke execute on function public.registrar_salida(uuid) from public;
grant execute on function public.registrar_salida(uuid) to authenticated;

revoke execute on function public.reservar_sesion(uuid) from public;
grant execute on function public.reservar_sesion(uuid) to authenticated;

revoke execute on function public.cancelar_reserva(uuid) from public;
grant execute on function public.cancelar_reserva(uuid) to authenticated;

revoke execute on function public.generar_sesiones(integer) from public;
grant execute on function public.generar_sesiones(integer) to authenticated;

revoke execute on function public.plazas_ocupadas(uuid) from public;
grant execute on function public.plazas_ocupadas(uuid) to anon, authenticated;

grant select on public.vista_sesiones_disponibles to anon, authenticated;
grant select on
  public.vista_estadisticas_usuario,
  public.vista_membresia_actual,
  public.vista_perfil_completo,
  public.vista_asistencia_semanal,
  public.vista_visitas,
  public.vista_logros_usuario
to authenticated;
