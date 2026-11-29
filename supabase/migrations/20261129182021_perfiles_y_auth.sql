
-- =====================================================================
-- 02. Perfiles de usuario y sincronización con Supabase Auth
-- =====================================================================
create table if not exists public.perfiles (
  id uuid primary key references auth.users(id) on delete cascade,
  nombre text not null check (char_length(trim(nombre)) between 3 and 120),
  email text unique,
  fecha_nacimiento date,
  telefono text,
  ciudad text not null default 'Madrid',
  foto_url text,
  altura_cm smallint check (altura_cm is null or altura_cm between 50 and 260),
  peso_kg numeric(5,2) check (peso_kg is null or peso_kg between 20 and 400),
  objetivo text,
  rol public.rol_usuario not null default 'cliente',
  nivel integer not null default 1 check (nivel >= 1),
  puntos_nivel integer not null default 0 check (puntos_nivel >= 0),
  puntos_siguiente_nivel integer not null default 200 check (puntos_siguiente_nivel > 0),
  miembro_desde date not null default current_date,
  iniciales text generated always as (
    upper(
      left(split_part(trim(nombre), ' ', 1), 1) ||
      coalesce(left(nullif(split_part(trim(nombre), ' ', 2), ''), 1), '')
    )
  ) stored,
  created_at timestamptz not null default now(),
  updated_at timestamptz not null default now()
);

comment on table public.perfiles is
  'Datos públicos y de gamificación de cada usuario; se crea automáticamente al registrarse en auth.users.';
comment on column public.perfiles.rol is
  'Rol de aplicación: cliente, entrenador o admin. Solo un admin puede modificarlo.';
comment on column public.perfiles.iniciales is
  'Iniciales calculadas automáticamente a partir del nombre para el avatar.';

create index if not exists idx_perfiles_rol on public.perfiles (rol);

create trigger trg_perfiles_updated_at
  before update on public.perfiles
  for each row execute function public.actualizar_updated_at();

-- Crea el perfil cuando Supabase Auth registra un usuario nuevo.
create or replace function public.manejar_nuevo_usuario()
returns trigger
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_nombre text;
  v_fecha date;
begin
  v_nombre := coalesce(
    nullif(trim(new.raw_user_meta_data->>'nombre'), ''),
    nullif(split_part(coalesce(new.email, ''), '@', 1), ''),
    'Usuario'
  );

  if char_length(v_nombre) < 3 then
    v_nombre := 'Usuario';
  end if;

  v_fecha := case
    when (new.raw_user_meta_data->>'fecha_nacimiento') ~ '^\d{4}-\d{2}-\d{2}$'
      then (new.raw_user_meta_data->>'fecha_nacimiento')::date
    else null
  end;

  insert into public.perfiles (id, nombre, email, fecha_nacimiento, telefono, ciudad)
  values (
    new.id,
    v_nombre,
    new.email,
    v_fecha,
    nullif(trim(new.raw_user_meta_data->>'telefono'), ''),
    coalesce(nullif(trim(new.raw_user_meta_data->>'ciudad'), ''), 'Madrid')
  )
  on conflict (id) do nothing;

  return new;
end;
$$;

comment on function public.manejar_nuevo_usuario() is
  'Trigger de auth.users: crea el perfil público al registrar una cuenta.';

-- Mantiene sincronizados el correo y los datos editables de auth.users.
create or replace function public.sincronizar_usuario_auth()
returns trigger
language plpgsql
security definer
set search_path = public, auth
as $$
declare
  v_fecha date;
begin
  v_fecha := case
    when (new.raw_user_meta_data->>'fecha_nacimiento') ~ '^\d{4}-\d{2}-\d{2}$'
      then (new.raw_user_meta_data->>'fecha_nacimiento')::date
    else null
  end;

  update public.perfiles
     set email = new.email,
         nombre = coalesce(nullif(trim(new.raw_user_meta_data->>'nombre'), ''), nombre),
         fecha_nacimiento = coalesce(v_fecha, fecha_nacimiento),
         telefono = coalesce(nullif(trim(new.raw_user_meta_data->>'telefono'), ''), telefono),
         ciudad = coalesce(nullif(trim(new.raw_user_meta_data->>'ciudad'), ''), ciudad),
         updated_at = now()
   where id = new.id;

  return new;
end;
$$;

comment on function public.sincronizar_usuario_auth() is
  'Trigger de auth.users: sincroniza correo y metadatos editables con el perfil.';

-- Evita que un cliente se autoasigne rol, nivel o puntos.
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
  'Trigger de perfiles: impide que un usuario no admin modifique rol, nivel, puntos o antigüedad.';

create trigger trg_proteger_campos_perfil
  before update on public.perfiles
  for each row execute function public.proteger_campos_perfil();

drop trigger if exists on_auth_user_created on auth.users;
create trigger on_auth_user_created
  after insert on auth.users
  for each row execute function public.manejar_nuevo_usuario();

drop trigger if exists on_auth_user_updated on auth.users;
create trigger on_auth_user_updated
  after update of email, raw_user_meta_data on auth.users
  for each row execute function public.sincronizar_usuario_auth();
