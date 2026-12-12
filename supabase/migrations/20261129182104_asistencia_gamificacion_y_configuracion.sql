
-- =====================================================================
-- 05. Asistencia, objetivos, logros, puntos y configuración
-- =====================================================================
create table if not exists public.visitas (
  id uuid primary key default gen_random_uuid(),
  usuario_id uuid not null references public.perfiles(id) on delete cascade,
  zona_id uuid references public.zonas(id) on delete set null,
  sesion_id uuid references public.sesiones_clase(id) on delete set null,
  entrada_at timestamptz not null default now(),
  salida_at timestamptz,
  duracion_min integer check (duracion_min is null or duracion_min >= 0),
  origen public.origen_visita not null default 'app',
  notas text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  constraint visitas_horas_validas check (salida_at is null or salida_at > entrada_at)
);

comment on table public.visitas is
  'Registro de entradas y salidas del gimnasio. Cada usuario solo puede tener una visita abierta a la vez.';

create unique index if not exists uq_visita_abierta_por_usuario
  on public.visitas (usuario_id)
  where salida_at is null;

create index if not exists idx_visitas_usuario_fecha
  on public.visitas (usuario_id, entrada_at desc);
create index if not exists idx_visitas_entrada
  on public.visitas (entrada_at desc);

create table if not exists public.objetivos_mensuales (
  id uuid primary key default gen_random_uuid(),
  usuario_id uuid not null references public.perfiles(id) on delete cascade,
  anio smallint not null check (anio between 2020 and 2100),
  mes smallint not null check (mes between 1 and 12),
  meta_dias smallint not null check (meta_dias between 1 and 31),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (usuario_id, anio, mes)
);

comment on table public.objetivos_mensuales is
  'Objetivo de días de entrenamiento que se marca cada usuario para un mes concreto.';

create table if not exists public.logros (
  id uuid primary key default gen_random_uuid(),
  codigo text not null unique,
  titulo text not null,
  descripcion text not null,
  icono text not null,
  tipo public.tipo_logro not null,
  umbral integer not null check (umbral > 0),
  parametros jsonb not null default '{}'::jsonb,
  activo boolean not null default true,
  orden integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.logros is
  'Catálogo de logros de gamificación y la condición necesaria para conseguirlos.';

create table if not exists public.logros_usuario (
  id uuid primary key default gen_random_uuid(),
  usuario_id uuid not null references public.perfiles(id) on delete cascade,
  logro_id uuid not null references public.logros(id) on delete cascade,
  progreso integer not null default 0 check (progreso >= 0),
  conseguido_at timestamptz,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (usuario_id, logro_id)
);

comment on table public.logros_usuario is
  'Progreso de cada usuario en cada logro. conseguido_at solo se rellena al alcanzar el umbral.';

create index if not exists idx_logros_usuario_usuario
  on public.logros_usuario (usuario_id, conseguido_at desc);

create table if not exists public.movimientos_puntos (
  id uuid primary key default gen_random_uuid(),
  usuario_id uuid not null references public.perfiles(id) on delete cascade,
  puntos integer not null check (puntos <> 0),
  motivo text not null,
  referencia uuid,
  created_at timestamptz not null default now()
);

comment on table public.movimientos_puntos is
  'Historial auditable de puntos otorgados o retirados a cada usuario.';

create index if not exists idx_movimientos_puntos_usuario
  on public.movimientos_puntos (usuario_id, created_at desc);

create table if not exists public.configuracion (
  clave text primary key,
  valor jsonb not null,
  descripcion text,
  updated_at timestamptz not null default now()
);

comment on table public.configuracion is
  'Parámetros de funcionamiento de la aplicación (puntos por visita, meta por defecto, moneda, etc.).';

create trigger trg_visitas_updated_at
  before update on public.visitas
  for each row execute function public.actualizar_updated_at();

create trigger trg_objetivos_mensuales_updated_at
  before update on public.objetivos_mensuales
  for each row execute function public.actualizar_updated_at();

create trigger trg_logros_updated_at
  before update on public.logros
  for each row execute function public.actualizar_updated_at();

create trigger trg_logros_usuario_updated_at
  before update on public.logros_usuario
  for each row execute function public.actualizar_updated_at();

create trigger trg_configuracion_updated_at
  before update on public.configuracion
  for each row execute function public.actualizar_updated_at();
