
-- =====================================================================
-- 04. Entrenadores, clases dirigidas, horarios y reservas
-- =====================================================================
create table if not exists public.entrenadores (
  id uuid primary key default gen_random_uuid(),
  perfil_id uuid unique references public.perfiles(id) on delete set null,
  nombre text not null,
  bio text,
  foto_url text,
  especialidades text[] not null default '{}',
  email text,
  activo boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.entrenadores is
  'Entrenadores que imparten las clases dirigidas. Pueden estar vinculados a un perfil de usuario.';

create table if not exists public.clases (
  id uuid primary key default gen_random_uuid(),
  slug text not null unique,
  nombre text not null,
  categoria public.categoria_clase not null,
  duracion_min smallint not null check (duracion_min between 10 and 180),
  intensidad public.intensidad_clase not null,
  entrenador_id uuid references public.entrenadores(id) on delete set null,
  descripcion text,
  etiqueta text,
  imagen_url text,
  activa boolean not null default true,
  orden integer not null default 0,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.clases is 'Catálogo de clases dirigidas que se muestran en la web.';

create table if not exists public.horarios_clase (
  id uuid primary key default gen_random_uuid(),
  clase_id uuid not null references public.clases(id) on delete cascade,
  dia_semana smallint not null check (dia_semana between 1 and 7),
  hora_inicio time not null,
  sala text,
  aforo smallint not null default 20 check (aforo between 1 and 200),
  activo boolean not null default true,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (clase_id, dia_semana, hora_inicio)
);

comment on table public.horarios_clase is
  'Plantilla semanal de clases. La función generar_sesiones crea las sesiones concretas.';

create table if not exists public.sesiones_clase (
  id uuid primary key default gen_random_uuid(),
  clase_id uuid not null references public.clases(id) on delete cascade,
  entrenador_id uuid references public.entrenadores(id) on delete set null,
  inicio timestamptz not null,
  fin timestamptz not null,
  sala text,
  aforo smallint not null default 20 check (aforo between 1 and 200),
  estado public.estado_sesion not null default 'programada',
  notas text,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (clase_id, inicio),
  constraint sesiones_clase_horas_validas check (fin > inicio)
);

comment on table public.sesiones_clase is
  'Sesiones concretas con fecha y hora que los usuarios pueden reservar.';

create table if not exists public.reservas_clase (
  id uuid primary key default gen_random_uuid(),
  usuario_id uuid not null references public.perfiles(id) on delete cascade,
  sesion_id uuid not null references public.sesiones_clase(id) on delete cascade,
  estado public.estado_reserva not null default 'confirmada',
  posicion_espera integer check (posicion_espera is null or posicion_espera > 0),
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now(),
  unique (usuario_id, sesion_id)
);

comment on table public.reservas_clase is
  'Reservas de sesiones. Si la sesión está llena, la reserva queda en lista de espera.';

create index if not exists idx_clases_categoria on public.clases (categoria, activa, orden);
create index if not exists idx_horarios_clase on public.horarios_clase (clase_id, dia_semana, hora_inicio);
create index if not exists idx_sesiones_proximas on public.sesiones_clase (inicio) where estado = 'programada';
create index if not exists idx_reservas_sesion on public.reservas_clase (sesion_id, estado);
create index if not exists idx_reservas_usuario on public.reservas_clase (usuario_id, created_at desc);

create trigger trg_entrenadores_updated_at
  before update on public.entrenadores
  for each row execute function public.actualizar_updated_at();

create trigger trg_clases_updated_at
  before update on public.clases
  for each row execute function public.actualizar_updated_at();

create trigger trg_horarios_clase_updated_at
  before update on public.horarios_clase
  for each row execute function public.actualizar_updated_at();

create trigger trg_sesiones_clase_updated_at
  before update on public.sesiones_clase
  for each row execute function public.actualizar_updated_at();

create trigger trg_reservas_clase_updated_at
  before update on public.reservas_clase
  for each row execute function public.actualizar_updated_at();
