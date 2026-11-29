
-- =====================================================================
-- 03. Planes, suscripciones y pagos
-- =====================================================================
create table if not exists public.planes (
  id uuid primary key default gen_random_uuid(),
  slug text not null unique,
  nombre text not null,
  subtitulo text,
  precio_mensual numeric(8,2) not null check (precio_mensual >= 0),
  precio_anual numeric(8,2) not null check (precio_anual >= 0),
  precio_anual_mensual numeric(8,2) generated always as (round(precio_anual / 12.0, 2)) stored,
  popular boolean not null default false,
  orden integer not null default 0,
  activo boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.planes is 'Catálogo de planes de membresía y sus precios.';
comment on column public.planes.precio_anual is 'Importe total del año; el precio mensual equivalente se calcula en precio_anual_mensual.';

create table if not exists public.plan_caracteristicas (
  id uuid primary key default gen_random_uuid(),
  plan_id uuid not null references public.planes(id) on delete cascade,
  texto text not null,
  incluida boolean not null default true,
  orden integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (plan_id, texto)
);

comment on table public.plan_caracteristicas is
  'Ventajas incluidas o no incluidas en cada plan de membresía.';

create table if not exists public.suscripciones (
  id uuid primary key default gen_random_uuid(),
  usuario_id uuid not null references public.perfiles(id) on delete cascade,
  plan_id uuid not null references public.planes(id) on delete restrict,
  estado public.estado_suscripcion not null default 'pendiente',
  ciclo public.ciclo_facturacion not null default 'mensual',
  precio numeric(8,2) not null check (precio >= 0),
  fecha_inicio date not null default current_date,
  fecha_fin date,
  proxima_renovacion date,
  renovacion_automatica boolean not null default true,
  estado_cuota public.estado_cuota not null default 'pendiente',
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint suscripciones_fechas_validas check (fecha_fin is null or fecha_fin >= fecha_inicio)
);

comment on table public.suscripciones is
  'Membresía contratada por cada usuario. Solo puede haber una activa, pausada o pendiente por usuario.';

create unique index if not exists uq_suscripcion_vigente_por_usuario
  on public.suscripciones (usuario_id)
  where estado in ('activa', 'pausada', 'pendiente');

create table if not exists public.pagos (
  id uuid primary key default gen_random_uuid(),
  suscripcion_id uuid not null references public.suscripciones(id) on delete cascade,
  usuario_id uuid not null references public.perfiles(id) on delete cascade,
  importe numeric(8,2) not null check (importe >= 0),
  moneda char(3) not null default 'EUR',
  estado public.estado_pago not null default 'pendiente',
  metodo text,
  referencia text,
  periodo_inicio date,
  periodo_fin date,
  pagado_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint pagos_periodo_valido check (
    periodo_fin is null or periodo_inicio is null or periodo_fin >= periodo_inicio
  )
);

comment on table public.pagos is
  'Historial de cobros de cada suscripción. Al pasar a pagado se actualiza la cuota de la suscripción.';

create index if not exists idx_planes_activos on public.planes (activo, orden);
create index if not exists idx_suscripciones_usuario on public.suscripciones (usuario_id, estado);
create index if not exists idx_pagos_suscripcion on public.pagos (suscripcion_id, created_at desc);
create index if not exists idx_pagos_usuario on public.pagos (usuario_id, created_at desc);

create trigger trg_planes_updated_at
  before update on public.planes
  for each row execute function public.actualizar_updated_at();

create trigger trg_plan_caracteristicas_updated_at
  before update on public.plan_caracteristicas
  for each row execute function public.actualizar_updated_at();

create trigger trg_suscripciones_updated_at
  before update on public.suscripciones
  for each row execute function public.actualizar_updated_at();

create trigger trg_pagos_updated_at
  before update on public.pagos
  for each row execute function public.actualizar_updated_at();

-- Copia el propietario de la suscripción en el pago para simplificar las políticas RLS.
create or replace function public.sincronizar_usuario_pago()
returns trigger
language plpgsql
security definer
set search_path = public
as $$
begin
  new.usuario_id := (
    select s.usuario_id from public.suscripciones s where s.id = new.suscripcion_id
  );

  if new.usuario_id is null then
    raise exception 'La suscripción indicada no existe';
  end if;

  return new;
end;
$$;

comment on function public.sincronizar_usuario_pago() is
  'Trigger de pagos: garantiza que usuario_id coincide con el propietario de la suscripción.';

create trigger trg_sincronizar_usuario_pago
  before insert or update of suscripcion_id on public.pagos
  for each row execute function public.sincronizar_usuario_pago();
