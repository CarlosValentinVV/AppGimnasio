
-- =====================================================================
-- 10. Corrección del cierre de visitas en el mismo instante
-- =====================================================================
create or replace function public.registrar_salida(p_visita_id uuid)
returns public.visitas
language plpgsql
security definer
set search_path = public
as $$
declare
  v_visita public.visitas;
  v_salida timestamptz;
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

  -- clock_timestamp() avanza dentro de la misma transacción; el mínimo de
  -- un segundo garantiza que se cumpla la restricción salida > entrada.
  v_salida := greatest(clock_timestamp(), v_visita.entrada_at + interval '1 second');

  update public.visitas
     set salida_at = v_salida,
         duracion_min = greatest(
           1,
           floor(extract(epoch from (v_salida - v_visita.entrada_at)) / 60)::int
         )
   where id = p_visita_id
   returning * into v_visita;

  return v_visita;
end;
$$;

comment on function public.registrar_salida(uuid) is
  'Cierra una visita abierta y calcula su duración en minutos, incluso si entrada y salida ocurren en la misma transacción.';
