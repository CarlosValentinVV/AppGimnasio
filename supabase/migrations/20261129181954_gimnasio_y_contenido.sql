
-- =====================================================================
-- 01. Información del gimnasio y contenido público de la web
-- =====================================================================
create table if not exists public.gimnasio (
  id smallint primary key default 1 check (id = 1),
  nombre text not null,
  descripcion text,
  direccion text,
  ciudad text,
  codigo_postal text,
  telefono text,
  email text,
  web text,
  superficie_m2 integer check (superficie_m2 is null or superficie_m2 > 0),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.gimnasio is 'Ficha única del gimnasio (datos de contacto y presentación).';

create table if not exists public.horarios_gimnasio (
  dia_semana smallint primary key check (dia_semana between 1 and 7),
  apertura time not null,
  cierre time not null,
  cerrado boolean not null default false,
  updated_at timestamptz not null default now(),
  constraint horarios_gimnasio_horas_validas check (cierre > apertura)
);

comment on table public.horarios_gimnasio is 'Horario de apertura por día de la semana (1 = lunes, 7 = domingo).';

create table if not exists public.estadisticas_gimnasio (
  id uuid primary key default gen_random_uuid(),
  etiqueta text not null unique,
  valor text not null,
  orden integer not null default 0,
  activa boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.estadisticas_gimnasio is 'Métricas destacadas que se muestran en la franja del hero.';

create table if not exists public.caracteristicas_gimnasio (
  id uuid primary key default gen_random_uuid(),
  icono text not null,
  titulo text not null unique,
  descripcion text not null,
  orden integer not null default 0,
  activa boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.caracteristicas_gimnasio is 'Ventajas competitivas del gimnasio (sección "Por qué elegirnos").';

create table if not exists public.zonas (
  id uuid primary key default gen_random_uuid(),
  nombre text not null unique,
  descripcion text,
  activa boolean not null default true,
  orden integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.zonas is 'Zonas del gimnasio donde se pueden registrar visitas o entrenamientos.';

create table if not exists public.testimonios (
  id uuid primary key default gen_random_uuid(),
  nombre text not null,
  rol text,
  avatar text,
  texto text not null,
  logro text,
  rating smallint not null default 5 check (rating between 1 and 5),
  destacado boolean not null default false,
  aprobado boolean not null default true,
  orden integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.testimonios is 'Opiniones de socios mostradas en la página de inicio.';

create table if not exists public.preguntas_frecuentes (
  id uuid primary key default gen_random_uuid(),
  pregunta text not null unique,
  respuesta text not null,
  orden integer not null default 0,
  activa boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.preguntas_frecuentes is 'Preguntas frecuentes de la página de inicio.';

create index if not exists idx_testimonios_visibles
  on public.testimonios (aprobado, orden);
create index if not exists idx_preguntas_visibles
  on public.preguntas_frecuentes (activa, orden);
create index if not exists idx_zonas_visibles
  on public.zonas (activa, orden);
create index if not exists idx_estadisticas_visibles
  on public.estadisticas_gimnasio (activa, orden);
create index if not exists idx_caracteristicas_visibles
  on public.caracteristicas_gimnasio (activa, orden);

create trigger trg_gimnasio_updated_at
  before update on public.gimnasio
  for each row execute function public.actualizar_updated_at();

create trigger trg_horarios_gimnasio_updated_at
  before update on public.horarios_gimnasio
  for each row execute function public.actualizar_updated_at();

create trigger trg_estadisticas_gimnasio_updated_at
  before update on public.estadisticas_gimnasio
  for each row execute function public.actualizar_updated_at();

create trigger trg_caracteristicas_gimnasio_updated_at
  before update on public.caracteristicas_gimnasio
  for each row execute function public.actualizar_updated_at();

create trigger trg_zonas_updated_at
  before update on public.zonas
  for each row execute function public.actualizar_updated_at();

create trigger trg_testimonios_updated_at
  before update on public.testimonios
  for each row execute function public.actualizar_updated_at();

create trigger trg_preguntas_frecuentes_updated_at
  before update on public.preguntas_frecuentes
  for each row execute function public.actualizar_updated_at();
