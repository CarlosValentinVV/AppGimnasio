
-- =====================================================================
-- 06. Funciones de negocio y vistas de lectura para la aplicación
-- =====================================================================

-- ---------------------------------------------------------------------
-- Utilidades de autorización
-- ---------------------------------------------------------------------
create or replace function public.es_admin()
returns boolean
language sql
stable
security definer
set search_path = public
as $$
  select exists (
    select 1
    from public.perfiles
    where id = auth.uid()
      and rol = 'admin'
  );
$$;

comment on function public.es_admin() is
  'Devuelve true si el usuario autenticado tiene rol admin.';

-- ---------------------------------------------------------------------
-- Estadísticas agregadas del usuario
-- ---------------------------------------------------------------------
create or replace view public.vista_estadisticas_usuario
with (security_invoker = true)
as
with dias as (
  select v.usuario_id,
         (v.entrada_at at time zone 'Europe/Madrid')::date as dia
  from public.visitas v
  group by v.usuario_id, 2
),
rachas as (
  select d.usuario_id,
         d.dia,
         d.dia - (row_number() over (partition by d.usuario_id order by d.dia))::int as grupo
  from dias d
),
resumen_rachas as (
  select r.usuario_id,
         max(r.dias) as mejor_racha,
         max(r.dias) filter (where r.fin >= current_date - 1) as racha_actual
  from (
    select usuario_id,
           grupo,
           count(*)::int as dias,
           min(dia) as inicio,
           max(dia) as fin
    from rachas
    group by usuario_id, grupo
  ) r
  group by r.usuario_id
),
visitas_resumen as (
  select v.usuario_id,
         count(*)::int as visitas_totales,
         count(distinct (v.entrada_at at time zone 'Europe/Madrid')::date)::int as dias_totales,
         (count(*) filter (
           where (v.entrada_at at time zone 'Europe/Madrid')::date >= date_trunc('month', current_date)::date
             and (v.entrada_at at time zone 'Europe/Madrid')::date < (date_trunc('month', current_date) + interval '1 month')::date
         ))::int as visitas_mes,
         (count(distinct (v.entrada_at at time zone 'Europe/Madrid')::date) filter (
           where (v.entrada_at at time zone 'Europe/Madrid')::date >= date_trunc('month', current_date)::date
             and (v.entrada_at at time zone 'Europe/Madrid')::date < (date_trunc('month', current_date) + interval '1 month')::date
         ))::int as dias_mes,
         (count(distinct (v.entrada_at at time zone 'Europe/Madrid')::date) filter (
           where extract(year from (v.entrada_at at time zone 'Europe/Madrid')) = extract(year from current_date)
         ))::int as dias_anio,
         coalesce(sum(coalesce(v.duracion_min, greatest(0, floor(extract(epoch from (v.salida_at - v.entrada_at)) / 60)::int), 0)), 0)::int as minutos_totales,
         (count(*) filter (
           where extract(hour from (v.entrada_at at time zone 'Europe/Madrid')) < 8
         ))::int as visitas_antes_8,
         max(v.entrada_at) as ultima_visita_at
  from public.visitas v
  group by v.usuario_id
),
primer_mes as (
  select v.usuario_id,
         count(distinct (v.entrada_at at time zone 'Europe/Madrid')::date)::int as dias_primer_mes
  from public.visitas v
  join public.perfiles p on p.id = v.usuario_id
  where (v.entrada_at at time zone 'Europe/Madrid')::date >= date_trunc('month', p.miembro_desde)::date
    and (v.entrada_at at time zone 'Europe/Madrid')::date < (date_trunc('month', p.miembro_desde) + interval '1 month')::date
  group by v.usuario_id
)
select p.id as usuario_id,
       p.nombre,
       p.email,
       p.rol,
       p.nivel,
       p.puntos_nivel,
       p.puntos_siguiente_nivel,
       p.miembro_desde,
       coalesce(vr.visitas_totales, 0) as visitas_totales,
       coalesce(vr.dias_totales, 0) as dias_totales,
       coalesce(vr.visitas_mes, 0) as visitas_mes,
       coalesce(vr.dias_mes, 0) as dias_mes,
       coalesce(vr.dias_anio, 0) as dias_anio,
       coalesce(vr.minutos_totales, 0) as minutos_totales,
       round(coalesce(vr.minutos_totales, 0) / 60.0, 1) as horas_totales,
       coalesce(vr.visitas_antes_8, 0) as visitas_antes_8,
       coalesce(rr.racha_actual, 0) as racha_actual,
       coalesce(rr.mejor_racha, 0) as mejor_racha,
       vr.ultima_visita_at,
       coalesce(pm.dias_primer_mes, 0) as dias_primer_mes
from public.perfiles p
left join visitas_resumen vr on vr.usuario_id = p.id
left join resumen_rachas rr on rr.usuario_id = p.id
left join primer_mes pm on pm.usuario_id = p.id;

comment on view public.vista_estadisticas_usuario is
  'Resumen de días entrenados, rachas, horas, visitas del mes y progreso del primer mes.';

-- ---------------------------------------------------------------------
-- Membresía vigente y perfil completo
-- ---------------------------------------------------------------------
create or replace view public.vista_membresia_actual
with (security_invoker = true)
as
select distinct on (s.usuario_id)
       s.usuario_id,
       s.id as suscripcion_id,
       p.id as plan_id,
       p.slug as plan_slug,
       p.nombre as plan_nombre,
       s.estado,
       s.ciclo,
       s.precio,
       s.fecha_inicio,
       s.fecha_fin,
       s.proxima_renovacion,
       s.renovacion_automatica,
       s.estado_cuota
from public.suscripciones s
join public.planes p on p.id = s.plan_id
where s.estado in ('activa', 'pausada', 'pendiente')
order by s.usuario_id, s.fecha_inicio desc, s.created_at desc;

comment on view public.vista_membresia_actual is
  'Última suscripción vigente de cada usuario con los datos de su plan.';

create or replace view public.vista_perfil_completo
with (security_invoker = true)
as
select p.id,
       p.nombre,
       p.email,
       p.fecha_nacimiento,
       p.telefono,
       p.ciudad,
       p.foto_url,
       p.altura_cm,
       p.peso_kg,
       p.objetivo,
       p.rol,
       p.nivel,
       p.puntos_nivel,
       p.puntos_siguiente_nivel,
       p.miembro_desde,
       p.iniciales,
       e.dias_totales,
       e.dias_mes,
       e.visitas_mes,
       e.visitas_totales,
       e.racha_actual,
       e.mejor_racha,
       e.minutos_totales,
       e.horas_totales,
       e.ultima_visita_at,
       m.plan_nombre,
       m.plan_slug,
       m.estado as estado_suscripcion,
       m.ciclo,
       m.proxima_renovacion,
       m.estado_cuota
from public.perfiles p
left join public.vista_estadisticas_usuario e on e.usuario_id = p.id
left join public.vista_membresia_actual m on m.usuario_id = p.id;

comment on view public.vista_perfil_completo is
  'Perfil, estadísticas y membresía en una sola fila lista para la pantalla de usuario.';

-- ---------------------------------------------------------------------
-- Asistencia semanal, historial de visitas y logros
-- ---------------------------------------------------------------------
create or replace view public.vista_asistencia_semanal
with (security_invoker = true)
as
with dias as (
  select d::date as dia
  from generate_series(
    date_trunc('week', current_date)::date,
    (date_trunc('week', current_date) + interval '6 days')::date,
    interval '1 day'
  ) d
),
visitas as (
  select v.usuario_id,
         (v.entrada_at at time zone 'Europe/Madrid')::date as dia,
         count(*)::int as visitas
  from public.visitas v
  group by v.usuario_id, 2
)
select p.id as usuario_id,
       d.dia,
       case extract(isodow from d.dia)
         when 1 then 'Lun'
         when 2 then 'Mar'
         when 3 then 'Mié'
         when 4 then 'Jue'
         when 5 then 'Vie'
         when 6 then 'Sáb'
         else 'Dom'
       end as dia_semana,
       coalesce(v.visitas, 0) as visitas
from public.perfiles p
cross join dias d
left join visitas v on v.usuario_id = p.id and v.dia = d.dia
order by p.id, d.dia;

comment on view public.vista_asistencia_semanal is
  'Visitas de cada usuario por día de la semana actual, incluyendo días sin visitas.';

create or replace view public.vista_visitas
with (security_invoker = true)
as
select v.id,
       v.usuario_id,
       v.entrada_at,
       v.salida_at,
       v.duracion_min,
       v.origen,
       v.notas,
       z.nombre as zona,
       c.nombre as clase,
       (v.entrada_at at time zone 'Europe/Madrid')::date as fecha,
       to_char(v.entrada_at at time zone 'Europe/Madrid', 'HH24:MI') as hora_entrada,
       case
         when v.salida_at is null then null
         else to_char(v.salida_at at time zone 'Europe/Madrid', 'HH24:MI')
       end as hora_salida
from public.visitas v
left join public.zonas z on z.id = v.zona_id
left join public.sesiones_clase s on s.id = v.sesion_id
left join public.clases c on c.id = s.clase_id;

comment on view public.vista_visitas is
  'Historial de visitas con el nombre de la zona y de la clase asociada.';

create or replace view public.vista_logros_usuario
with (security_invoker = true)
as
select p.id as usuario_id,
       l.id as logro_id,
       l.codigo,
       l.titulo,
       l.descripcion,
       l.icono,
       l.tipo,
       l.umbral,
       l.orden,
       coalesce(lu.progreso, 0) as progreso,
       (lu.conseguido_at is not null) as conseguido,
       lu.conseguido_at
from public.perfiles p
cross join public.logros l
left join public.logros_usuario lu
  on lu.usuario_id = p.id and lu.logro_id = l.id
where l.activo
order by p.id, l.orden;

comment on view public.vista_logros_usuario is
  'Catálogo de logros con el progreso y el estado de consecución de cada usuario.';

-- ---------------------------------------------------------------------
-- Ocupación de sesiones y sesiones disponibles
-- ---------------------------------------------------------------------
create or replace function public.plazas_ocupadas(p_sesion_id uuid)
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

comment on function public.plazas_ocupadas(uuid) is
  'Número de plazas confirmadas de una sesión. Se ejecuta como definer para poder contar todas las reservas.';

create or replace view public.vista_sesiones_disponibles
with (security_invoker = true)
as
select s.id,
       s.clase_id,
       c.nombre as clase,
       c.categoria,
       c.intensidad,
       c.duracion_min,
       e.nombre as entrenador,
       s.inicio,
       s.fin,
       s.sala,
       s.aforo,
       public.plazas_ocupadas(s.id) as plazas_ocupadas,
       greatest(0, s.aforo - public.plazas_ocupadas(s.id)) as plazas_libres,
       s.estado
from public.sesiones_clase s
join public.clases c on c.id = s.clase_id
left join public.entrenadores e on e.id = s.entrenador_id
where s.estado = 'programada'
  and s.inicio > now();

comment on view public.vista_sesiones_disponibles is
  'Próximas sesiones con plazas ocupadas y libres, lista para el calendario de reservas.';

-- ---------------------------------------------------------------------
-- Evaluación de logros
-- ---------------------------------------------------------------------
create or replace function public.evaluar_logros(p_usuario_id uuid default auth.uid())
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_stats record;
  r record;
  v_progreso integer;
begin
  if p_usuario_id is null then
    return;
  end if;

  if auth.uid() is not null
     and p_usuario_id <> auth.uid()
     and not public.es_admin() then
    raise exception 'No autorizado para evaluar los logros de otro usuario';
  end if;

  select * into v_stats
  from public.vista_estadisticas_usuario
  where usuario_id = p_usuario_id;

  if not found then
    return;
  end if;

  for r in select * from public.logros where activo order by orden loop
    v_progreso := case r.tipo
      when 'visitas_totales' then v_stats.dias_totales
      when 'visitas_primer_mes' then v_stats.dias_primer_mes
      when 'visitas_mes' then v_stats.dias_mes
      when 'visitas_anio' then v_stats.dias_anio
      when 'racha_dias' then v_stats.mejor_racha
      when 'horas_entrenadas' then floor(v_stats.minutos_totales / 60.0)::int
      when 'visitas_antes_hora' then (
        select count(*)::int
        from public.visitas v
        where v.usuario_id = p_usuario_id
          and extract(hour from (v.entrada_at at time zone 'Europe/Madrid')) <
              coalesce((r.parametros->>'hora')::int, 8)
      )
      else 0
    end;

    insert into public.logros_usuario (usuario_id, logro_id, progreso, conseguido_at)
    values (
      p_usuario_id,
      r.id,
      v_progreso,
      case when v_progreso >= r.umbral then now() else null end
    )
    on conflict (usuario_id, logro_id) do update
      set progreso = greatest(logros_usuario.progreso, excluded.progreso),
          conseguido_at = coalesce(logros_usuario.conseguido_at, excluded.conseguido_at);
  end loop;
end;
$$;

comment on function public.evaluar_logros(uuid) is
  'Calcula y guarda el progreso de todos los logros activos para un usuario.';

-- ---------------------------------------------------------------------
-- Puntos por visita
-- ---------------------------------------------------------------------
create or replace function public.otorgar_puntos_visita()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
declare
  v_puntos integer;
  v_perfil record;
begin
  select coalesce((valor #>> '{}')::int, 10)
    into v_puntos
  from public.configuracion
  where clave = 'puntos_por_visita';

  v_puntos := coalesce(v_puntos, 10);

  if v_puntos <= 0 then
    return new;
  end if;

  insert into public.movimientos_puntos (usuario_id, puntos, motivo, referencia)
  values (new.usuario_id, v_puntos, 'visita', new.id);

  update public.perfiles
     set puntos_nivel = puntos_nivel + v_puntos
   where id = new.usuario_id
   returning * into v_perfil;

  while v_perfil.puntos_nivel >= v_perfil.puntos_siguiente_nivel loop
    update public.perfiles
       set nivel = nivel + 1,
           puntos_nivel = puntos_nivel - puntos_siguiente_nivel,
           puntos_siguiente_nivel = (nivel + 2) * 100
     where id = new.usuario_id
     returning * into v_perfil;
  end loop;

  perform public.evaluar_logros(new.usuario_id);

  return new;
end;
$$;

comment on function public.otorgar_puntos_visita() is
  'Trigger de visitas: suma puntos, sube de nivel y evalúa logros al registrar una entrada.';

create trigger trg_otorgar_puntos_visita
  after insert on public.visitas
  for each row execute function public.otorgar_puntos_visita();

-- ---------------------------------------------------------------------
-- Registro de entradas y salidas
-- ---------------------------------------------------------------------
create or replace function public.registrar_visita(
  p_zona_id uuid default null,
  p_sesion_id uuid default null,
  p_origen public.origen_visita default 'app',
  p_usuario_id uuid default null
)
returns public.visitas
language plpgsql
security definer
set search_path = public
as $$
declare
  v_usuario uuid := coalesce(p_usuario_id, auth.uid());
  v_visita public.visitas;
begin
  if v_usuario is null then
    raise exception 'Debes iniciar sesión para registrar una visita';
  end if;

  if auth.uid() is not null
     and v_usuario <> auth.uid()
     and not public.es_admin() then
    raise exception 'No autorizado para registrar visitas de otro usuario';
  end if;

  select * into v_visita
  from public.visitas
  where usuario_id = v_usuario
    and salida_at is null
  order by entrada_at desc
  limit 1;

  if found then
    return v_visita;
  end if;

  insert into public.visitas (usuario_id, zona_id, sesion_id, origen)
  values (v_usuario, p_zona_id, p_sesion_id, p_origen)
  returning * into v_visita;

  return v_visita;
end;
$$;

comment on function public.registrar_visita(uuid, uuid, public.origen_visita, uuid) is
  'Registra la entrada de un usuario. Si ya tenía una visita abierta, la devuelve en lugar de duplicarla.';

create or replace function public.registrar_salida(p_visita_id uuid)
returns public.visitas
language plpgsql
security definer
set search_path = public
as $$
declare
  v_visita public.visitas;
begin
  select * into v_visita
  from public.visitas
  where id = p_visita_id
  for update;

  if not found then
    raise exception 'La visita no existe';
  end if;

  if auth.uid() is not null
     and v_visita.usuario_id <> auth.uid()
     and not public.es_admin() then
    raise exception 'No autorizado para cerrar la visita de otro usuario';
  end if;

  if v_visita.salida_at is not null then
    return v_visita;
  end if;

  update public.visitas
     set salida_at = now(),
         duracion_min = greatest(1, floor(extract(epoch from (now() - entrada_at)) / 60)::int)
   where id = p_visita_id
   returning * into v_visita;

  return v_visita;
end;
$$;

comment on function public.registrar_salida(uuid) is
  'Cierra una visita abierta y calcula su duración en minutos.';

-- ---------------------------------------------------------------------
-- Reservas de clases
-- ---------------------------------------------------------------------
create or replace function public.reservar_sesion(p_sesion_id uuid)
returns public.reservas_clase
language plpgsql
security definer
set search_path = public
as $$
declare
  v_usuario uuid := auth.uid();
  v_sesion public.sesiones_clase;
  v_reserva public.reservas_clase;
  v_confirmadas integer;
  v_posicion integer;
begin
  if v_usuario is null then
    raise exception 'Debes iniciar sesión para reservar una clase';
  end if;

  select * into v_sesion
  from public.sesiones_clase
  where id = p_sesion_id
  for update;

  if not found then
    raise exception 'La sesión no existe';
  end if;

  if v_sesion.estado <> 'programada' then
    raise exception 'La sesión no admite reservas';
  end if;

  if v_sesion.inicio <= now() then
    raise exception 'La sesión ya ha comenzado';
  end if;

  select * into v_reserva
  from public.reservas_clase
  where usuario_id = v_usuario
    and sesion_id = p_sesion_id
  for update;

  if found and v_reserva.estado in ('confirmada', 'lista_espera') then
    return v_reserva;
  end if;

  select count(*)::int into v_confirmadas
  from public.reservas_clase
  where sesion_id = p_sesion_id
    and estado in ('confirmada', 'asistida');

  if v_confirmadas < v_sesion.aforo then
    insert into public.reservas_clase (usuario_id, sesion_id, estado)
    values (v_usuario, p_sesion_id, 'confirmada')
    on conflict (usuario_id, sesion_id) do update
      set estado = 'confirmada',
          posicion_espera = null,
          updated_at = now()
    returning * into v_reserva;
  else
    select coalesce(max(posicion_espera), 0) + 1
      into v_posicion
    from public.reservas_clase
    where sesion_id = p_sesion_id
      and estado = 'lista_espera';

    insert into public.reservas_clase (usuario_id, sesion_id, estado, posicion_espera)
    values (v_usuario, p_sesion_id, 'lista_espera', v_posicion)
    on conflict (usuario_id, sesion_id) do update
      set estado = 'lista_espera',
          posicion_espera = v_posicion,
          updated_at = now()
    returning * into v_reserva;
  end if;

  return v_reserva;
end;
$$;

comment on function public.reservar_sesion(uuid) is
  'Reserva una sesión para el usuario autenticado; si está llena, lo añade a la lista de espera.';

create or replace function public.cancelar_reserva(p_reserva_id uuid)
returns void
language plpgsql
security definer
set search_path = public
as $$
declare
  v_reserva public.reservas_clase;
  v_siguiente uuid;
begin
  select * into v_reserva
  from public.reservas_clase
  where id = p_reserva_id
  for update;

  if not found then
    raise exception 'La reserva no existe';
  end if;

  if auth.uid() is not null
     and v_reserva.usuario_id <> auth.uid()
     and not public.es_admin() then
    raise exception 'No autorizado para cancelar la reserva de otro usuario';
  end if;

  if v_reserva.estado = 'cancelada' then
    return;
  end if;

  update public.reservas_clase
     set estado = 'cancelada',
         posicion_espera = null
   where id = p_reserva_id;

  if v_reserva.estado = 'confirmada' then
    select id into v_siguiente
    from public.reservas_clase
    where sesion_id = v_reserva.sesion_id
      and estado = 'lista_espera'
    order by posicion_espera nulls last, created_at
    limit 1
    for update;

    if v_siguiente is not null then
      update public.reservas_clase
         set estado = 'confirmada',
             posicion_espera = null
       where id = v_siguiente;
    end if;
  end if;

  with ranked as (
    select id,
           row_number() over (order by posicion_espera nulls last, created_at) as nueva
    from public.reservas_clase
    where sesion_id = v_reserva.sesion_id
      and estado = 'lista_espera'
  )
  update public.reservas_clase r
     set posicion_espera = ranked.nueva
    from ranked
   where r.id = ranked.id;
end;
$$;

comment on function public.cancelar_reserva(uuid) is
  'Cancela una reserva y promueve al primero de la lista de espera si se libera una plaza.';

-- ---------------------------------------------------------------------
-- Generación de sesiones a partir de la plantilla semanal
-- ---------------------------------------------------------------------
create or replace function public.generar_sesiones(p_semanas integer default 4)
returns integer
language plpgsql
security definer
set search_path = public
as $$
declare
  v_creadas integer := 0;
  r record;
  v_fecha date;
  v_inicio timestamptz;
  i integer;
begin
  if auth.uid() is not null and not public.es_admin() then
    raise exception 'Solo los administradores pueden generar sesiones';
  end if;

  if p_semanas < 1 or p_semanas > 52 then
    raise exception 'El número de semanas debe estar entre 1 y 52';
  end if;

  for r in
    select h.*,
           c.duracion_min,
           c.entrenador_id
    from public.horarios_clase h
    join public.clases c on c.id = h.clase_id
    where h.activo and c.activa
  loop
    for i in 0..(p_semanas * 7) loop
      v_fecha := current_date + i;

      if extract(isodow from v_fecha) = r.dia_semana then
        v_inicio := (v_fecha + r.hora_inicio) at time zone 'Europe/Madrid';

        if v_inicio > now() then
          insert into public.sesiones_clase (clase_id, entrenador_id, inicio, fin, sala, aforo)
          values (
            r.clase_id,
            r.entrenador_id,
            v_inicio,
            v_inicio + make_interval(mins => r.duracion_min),
            r.sala,
            r.aforo
          )
          on conflict (clase_id, inicio) do nothing;

          if found then
            v_creadas := v_creadas + 1;
          end if;
        end if;
      end if;
    end loop;
  end loop;

  return v_creadas;
end;
$$;

comment on function public.generar_sesiones(integer) is
  'Crea las sesiones futuras de las próximas semanas a partir de horarios_clase. Es idempotente.';

-- ---------------------------------------------------------------------
-- Actualización de la cuota al registrar un pago
-- ---------------------------------------------------------------------
create or replace function public.manejar_pago_pagado()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  if new.estado = 'pagado' then
    update public.suscripciones
       set estado_cuota = 'al_dia',
           proxima_renovacion = coalesce(new.periodo_fin, proxima_renovacion),
           updated_at = now()
     where id = new.suscripcion_id;
  end if;

  return new;
end;
$$;

comment on function public.manejar_pago_pagado() is
  'Trigger de pagos: marca la suscripción al día y actualiza la próxima renovación.';

create trigger trg_manejar_pago_pagado
  after insert or update of estado on public.pagos
  for each row execute function public.manejar_pago_pagado();
