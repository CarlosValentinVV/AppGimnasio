# Base de datos (Supabase)

Documentación del modelo de datos, la seguridad y las funciones que dan soporte a Jimnasio. Todo el esquema vive en el esquema `public` de PostgreSQL 17 y se gestiona con migraciones versionadas.

- **Proyecto remoto:** `gjdcnqvybuwhiwulrevv` (`https://gjdcnqvybuwhiwulrevv.supabase.co`).
- **Migraciones locales:** [`supabase/migrations`](../supabase/migrations).
- **Configuración local:** [`supabase/config.toml`](../supabase/config.toml).
- **Datos iniciales:** migración `20261129182322_datos_iniciales.sql` y [`supabase/seed.sql`](../supabase/seed.sql).

---

## Índice

- [Puesta en marcha](#puesta-en-marcha)
- [Migraciones](#migraciones)
- [Modelo de datos](#modelo-de-datos)
- [Tipos enumerados](#tipos-enumerados)
- [Vistas](#vistas)
- [Funciones RPC](#funciones-rpc)
- [Triggers](#triggers)
- [Seguridad y RLS](#seguridad-y-rls)
- [Conexión desde Angular](#conexión-desde-angular)
- [Mantenimiento](#mantenimiento)

---

## Puesta en marcha

### Proyecto remoto

El proyecto ya está creado y las migraciones se aplican de dos formas:

1. **Integración de GitHub con Supabase** (recomendada): al hacer `push` a la rama conectada, Supabase aplica las migraciones nuevas de `supabase/migrations` en orden.
2. **Supabase CLI** desde un equipo con acceso:

   ```bash
   supabase link --project-ref gjdcnqvybuwhiwulrevv
   supabase db push
   ```

> **Importante:** el nombre del archivo local debe coincidir con la versión registrada en el proyecto remoto (`<version>_<nombre>.sql`). Si se renombra una migración ya aplicada, la integración detecta *drift* y falla. Para cambios nuevos, crear siempre un archivo con una versión posterior.

### Entorno local

Requiere Docker y Supabase CLI:

```bash
supabase start          # arranca Postgres, Auth, API y Studio
supabase db reset       # aplica migraciones + seed.sql
supabase stop           # detiene el stack (conserva los datos)
```

- API local: `http://127.0.0.1:54321`
- Studio: `http://127.0.0.1:54323`
- Correo de pruebas (Inbucket): `http://127.0.0.1:54324`
- Postgres: `postgresql://postgres:postgres@127.0.0.1:54322/postgres`

### Variables de entorno del frontend

```bash
# .env (no se versiona)
NG_APP_SUPABASE_URL=https://gjdcnqvybuwhiwulrevv.supabase.co
NG_APP_SUPABASE_ANON_KEY=sb_publishable_...
```

La clave publicable (`anon` / `publishable`) puede viajar al navegador: los permisos reales los decide RLS. La clave `service_role` **nunca** debe usarse en el cliente ni subirse al repositorio.

---

## Migraciones

| Versión | Nombre | Contenido |
|---------|--------|-----------|
| `20261129181939` | `extensiones_y_tipos` | `pgcrypto`, enums y trigger genérico `updated_at`. |
| `20261129181954` | `gimnasio_y_contenido` | Ficha, horarios, estadísticas, características, zonas, testimonios y FAQ. |
| `20261129182021` | `perfiles_y_auth` | `perfiles`, sincronización con `auth.users` y protección de campos. |
| `20261129182038` | `planes_suscripciones_y_pagos` | Planes, características, suscripciones y pagos. |
| `20261129182052` | `clases_y_reservas` | Entrenadores, clases, plantilla semanal, sesiones y reservas. |
| `20261129182104` | `asistencia_gamificacion_y_configuracion` | Visitas, objetivos, logros, puntos y configuración. |
| `20261129182205` | `funciones_y_vistas` | Vistas de lectura, RPC de negocio y triggers de gamificación. |
| `20261129182237` | `rls_permisos_y_ajustes` | RLS, políticas, grants y permisos de ejecución. |
| `20261129182322` | `datos_iniciales` | Contenido real de la web, catálogos y generación de sesiones. |
| `20261129182417` | `endurecer_permisos_e_indices` | Revocaciones, índices de claves foráneas y políticas optimizadas. |
| `20261129182442` | `corregir_cierre_visitas` | Cierre de visitas en la misma transacción. |
| `20261129182613` | `cerrar_permisos_public` | Elimina el `EXECUTE` heredado de `PUBLIC` en funciones internas. |
| `20261129182633` | `contador_plazas_privado` | Mueve el conteo de plazas a `private` y deja la vista como invocadora. |

---

## Modelo de datos

### Contenido público

| Tabla | Filas iniciales | Descripción |
|-------|----------------:|-------------|
| `gimnasio` | 1 | Ficha única (`id = 1`): nombre, descripción, dirección, contacto, superficie. |
| `horarios_gimnasio` | 7 | Apertura y cierre por día (`1` = lunes … `7` = domingo). |
| `estadisticas_gimnasio` | 4 | Métricas del hero (`etiqueta`, `valor`, `orden`, `activa`). |
| `caracteristicas_gimnasio` | 4 | Ventajas de la sección «Por qué elegirnos». |
| `zonas` | 5 | Zonas del gimnasio para asociar visitas. |
| `testimonios` | 3 | Opiniones; solo se muestran las `aprobado = true`. |
| `preguntas_frecuentes` | 5 | FAQ de la home; solo las `activa = true`. |

### Usuarios

| Tabla | Descripción |
|-------|-------------|
| `perfiles` | Datos públicos y de gamificación. `id` referencia `auth.users(id)` con `on delete cascade`. Se crea automáticamente al registrarse. Incluye `nombre`, `email`, `fecha_nacimiento`, `telefono`, `ciudad`, `foto_url`, `altura_cm`, `peso_kg`, `objetivo`, `rol`, `nivel`, `puntos_nivel`, `puntos_siguiente_nivel`, `miembro_desde` e `iniciales` (columna generada). |

### Membresías y pagos

| Tabla | Descripción |
|-------|-------------|
| `planes` | Catálogo (`slug`, precios mensual/anual, `popular`, `orden`, `activo`). `precio_anual_mensual` es una columna generada. |
| `plan_caracteristicas` | Ventajas de cada plan; `incluida` distingue lo que entra de lo que no. |
| `suscripciones` | Membresía del usuario. Un índice único parcial impide más de una suscripción `activa`, `pausada` o `pendiente` por usuario. |
| `pagos` | Cobros de una suscripción. `usuario_id` se copia desde la suscripción mediante trigger. |

### Clases y reservas

| Tabla | Descripción |
|-------|-------------|
| `entrenadores` | Nombre, biografía, especialidades (`text[]`) y vínculo opcional a `perfiles`. |
| `clases` | Catálogo con `categoria`, `duracion_min`, `intensidad`, entrenador, etiqueta y orden. |
| `horarios_clase` | Plantilla semanal (`dia_semana`, `hora_inicio`, `sala`, `aforo`). |
| `sesiones_clase` | Sesiones con fecha concreta. Se generan desde la plantilla con `generar_sesiones()`. |
| `reservas_clase` | Reserva de un usuario en una sesión. Estados: confirmada, lista de espera, cancelada, asistida o no asistida. |

### Asistencia y gamificación

| Tabla | Descripción |
|-------|-------------|
| `visitas` | Entrada y salida del gimnasio. Un índice único parcial permite **una sola visita abierta** por usuario. |
| `objetivos_mensuales` | Meta de días para un mes (`usuario_id`, `anio`, `mes`, `meta_dias`). |
| `logros` | Catálogo de logros con `tipo`, `umbral` y `parametros` JSON. |
| `logros_usuario` | Progreso por usuario y logro; `conseguido_at` se rellena al alcanzar el umbral. |
| `movimientos_puntos` | Historial auditable de puntos (`puntos` distinto de cero). |
| `configuracion` | Parámetros clave/valor en JSON: `puntos_por_visita`, `meta_mensual_defecto`, `moneda`, `zona_horaria`. |

### Relaciones principales

```text
auth.users 1──1 perfiles
perfiles   1──N suscripciones N──1 planes
perfiles   1──N pagos
perfiles   1──N visitas N──1 zonas
perfiles   1──N reservas_clase N──1 sesiones_clase N──1 clases N──1 entrenadores
clases     1──N horarios_clase
perfiles   1──N objetivos_mensuales
perfiles   1──N logros_usuario N──1 logros
perfiles   1──N movimientos_puntos
```

---

## Tipos enumerados

| Tipo | Valores |
|------|---------|
| `rol_usuario` | `cliente`, `entrenador`, `admin` |
| `estado_suscripcion` | `activa`, `pausada`, `cancelada`, `vencida`, `pendiente` |
| `ciclo_facturacion` | `mensual`, `anual` |
| `estado_pago` | `pendiente`, `pagado`, `fallido`, `reembolsado` |
| `estado_cuota` | `al_dia`, `pendiente`, `vencida` |
| `categoria_clase` | `fuerza`, `cardio`, `mente` |
| `intensidad_clase` | `Baja`, `Media`, `Alta`, `Muy Alta` |
| `estado_reserva` | `confirmada`, `lista_espera`, `cancelada`, `asistida`, `no_asistida` |
| `origen_visita` | `app`, `qr`, `recepcion`, `manual` |
| `tipo_logro` | `visitas_totales`, `visitas_primer_mes`, `visitas_mes`, `visitas_anio`, `racha_dias`, `horas_entrenadas`, `visitas_antes_hora` |
| `estado_sesion` | `programada`, `cancelada`, `finalizada` |

---

## Vistas

Todas las vistas usan `security_invoker = true`, salvo la excepción indicada, de modo que respetan la RLS de quien consulta.

| Vista | Devuelve |
|-------|----------|
| `vista_estadisticas_usuario` | Días totales, del mes y del año, visitas, minutos/horas, rachas actual y mejor, visitas antes de las 8:00 y progreso del primer mes. |
| `vista_membresia_actual` | Última suscripción vigente de cada usuario con los datos del plan. |
| `vista_perfil_completo` | Perfil + estadísticas + membresía en una fila, lista para la pantalla de usuario. |
| `vista_asistencia_semanal` | Visitas de la semana actual por día, incluidos los días sin visitas. |
| `vista_visitas` | Historial de visitas con nombre de zona, clase y horas formateadas en `Europe/Madrid`. |
| `vista_logros_usuario` | Catálogo de logros con el progreso y el estado de consecución de cada usuario. |
| `vista_sesiones_disponibles` | Próximas sesiones programadas con plazas ocupadas y libres. |

---

## Funciones RPC

Las funciones expuestas a los clientes autenticados son:

| Función | Devuelve | Comportamiento |
|---------|----------|----------------|
| `registrar_visita(p_zona_id, p_sesion_id, p_origen, p_usuario_id)` | `visitas` | Registra la entrada. Si ya hay una visita abierta, la devuelve en lugar de duplicarla. Un cliente solo puede registrar las suyas; un admin, las de cualquiera. |
| `registrar_salida(p_visita_id)` | `visitas` | Cierra la visita y calcula `duracion_min` (mínimo 1). Funciona aunque entrada y salida ocurran en la misma transacción. |
| `reservar_sesion(p_sesion_id)` | `reservas_clase` | Reserva una plaza. Si la sesión está llena, crea una entrada en lista de espera con posición. Es idempotente. |
| `cancelar_reserva(p_reserva_id)` | `void` | Cancela la reserva, promueve al primero de la lista de espera y renumera las posiciones. |
| `evaluar_logros(p_usuario_id)` | `void` | Recalcula el progreso de todos los logros activos del usuario. |
| `generar_sesiones(p_semanas)` | `integer` | Crea las sesiones futuras (1–52 semanas) desde `horarios_clase`. Solo admins. Es idempotente. |
| `plazas_ocupadas(p_sesion_id)` | `integer` | Envoltorio público sin privilegios elevados; delega en `private.plazas_ocupadas`. |
| `es_admin()` | `boolean` | `true` si el usuario autenticado tiene rol `admin`. Se usa en las políticas RLS. |

Las funciones de trigger (`manejar_nuevo_usuario`, `sincronizar_usuario_auth`, `proteger_campos_perfil`, `otorgar_puntos_visita`, `manejar_pago_pagado`, `sincronizar_usuario_pago`, `actualizar_updated_at`) **no** son invocables por los clientes: se revocó su `EXECUTE` a `PUBLIC`, `anon` y `authenticated`.

---

## Triggers

| Trigger | Tabla | Efecto |
|---------|-------|--------|
| `on_auth_user_created` | `auth.users` | Crea el perfil con nombre, correo, fecha de nacimiento, teléfono y ciudad de los metadatos. |
| `on_auth_user_updated` | `auth.users` | Sincroniza correo y metadatos editables con `perfiles`. |
| `trg_proteger_campos_perfil` | `perfiles` | Impide que un cliente cambie `rol`, `nivel`, `puntos_nivel`, `puntos_siguiente_nivel` o `miembro_desde`. |
| `trg_sincronizar_usuario_pago` | `pagos` | Copia `usuario_id` desde la suscripción. |
| `trg_manejar_pago_pagado` | `pagos` | Al pasar a `pagado`, marca la suscripción `al_dia` y actualiza la próxima renovación. |
| `trg_otorgar_puntos_visita` | `visitas` | Suma puntos, sube de nivel y evalúa logros al registrar una entrada. |
| `trg_*_updated_at` | Todas las tablas con `updated_at` | Mantiene la marca de modificación. |

---

## Seguridad y RLS

RLS está activado en **todas** las tablas de `public`.

### Lectura pública

`anon` y `authenticated` pueden leer el contenido de la web:

- `gimnasio`, `horarios_gimnasio`, `plan_caracteristicas` (siempre).
- `estadisticas_gimnasio`, `caracteristicas_gimnasio`, `zonas`, `preguntas_frecuentes`, `planes`, `entrenadores`, `clases`, `horarios_clase` y `logros` (solo filas activas/aprobadas).
- `sesiones_clase` no canceladas.
- `vista_sesiones_disponibles`.

### Datos de usuario

| Tabla | Política |
|-------|----------|
| `perfiles` | El usuario lee y actualiza su fila; el admin lee y actualiza todas. El alta la hace el trigger de Auth; el borrado, un admin. |
| `suscripciones`, `pagos`, `reservas_clase`, `visitas`, `logros_usuario`, `movimientos_puntos` | El usuario solo lee sus filas; el admin lee y gestiona todas. |
| `objetivos_mensuales` | El usuario puede crear, leer, actualizar y borrar los suyos; el admin, todos. |
| `configuracion` | Lectura para autenticados; escritura solo admin. |

### Escrituras sensibles

Las altas y bajas de visitas y reservas se hacen mediante RPC `security definer`, no con `INSERT` directo. Así se aplican reglas de negocio (una visita abierta, aforo, lista de espera, puntos y logros) que RLS por sí sola no puede garantizar.

### Funciones internas

- `private` es un esquema **no expuesto** por la API. Contiene el contador real de plazas.
- La vista `vista_sesiones_disponibles` es `security_invoker`, pero llama a `private.plazas_ocupadas`, que cuenta todas las reservas sin revelar sus filas.
- `plazas_ocupadas` en `public` es un envoltorio `security invoker` sin privilegios elevados.

---

## Conexión desde Angular

El proyecto todavía usa autenticación local en `localStorage`. Para conectar la base de datos:

```bash
npm install @supabase/supabase-js
```

```ts
// src/app/core/supabase/supabase.client.ts
import { createClient } from '@supabase/supabase-js';

export const supabase = createClient(
  import.meta.env['NG_APP_SUPABASE_URL'],
  import.meta.env['NG_APP_SUPABASE_ANON_KEY'],
);
```

### Registro e inicio de sesión

```ts
await supabase.auth.signUp({
  email,
  password,
  options: {
    data: {
      nombre,
      fecha_nacimiento,
      telefono,
      ciudad,
    },
  },
});

await supabase.auth.signInWithPassword({ email, password });
await supabase.auth.signOut();
```

El trigger `on_auth_user_created` crea el perfil automáticamente con esos metadatos.

### Contenido de la home

```ts
const [{ data: clases }, { data: planes }, { data: testimonios }] = await Promise.all([
  supabase.from('clases').select('*').eq('activa', true).order('orden'),
  supabase.from('planes').select('*, plan_caracteristicas(*)').eq('activo', true).order('orden'),
  supabase.from('testimonios').select('*').eq('aprobado', true).order('orden'),
]);
```

### Perfil y estadísticas

```ts
const { data: perfil } = await supabase
  .from('vista_perfil_completo')
  .select('*')
  .eq('id', (await supabase.auth.getUser()).data.user!.id)
  .single();

const { data: semana } = await supabase
  .from('vista_asistencia_semanal')
  .select('*')
  .order('dia');

const { data: logros } = await supabase
  .from('vista_logros_usuario')
  .select('*')
  .order('orden');
```

### Visitas y reservas

```ts
const { data: visita } = await supabase.rpc('registrar_visita', {
  p_origen: 'app',
});

await supabase.rpc('registrar_salida', { p_visita_id: visita.id });

const { data: reserva } = await supabase.rpc('reservar_sesion', {
  p_sesion_id: sesionId,
});

await supabase.rpc('cancelar_reserva', { p_reserva_id: reserva.id });
```

### Sesiones disponibles

```ts
const { data: sesiones } = await supabase
  .from('vista_sesiones_disponibles')
  .select('*')
  .order('inicio');
```

---

## Mantenimiento

### Generar sesiones periódicamente

`generar_sesiones(4)` crea las sesiones de las próximas 4 semanas. Puede programarse con `pg_cron`:

```sql
select cron.schedule(
  'generar-sesiones-semanales',
  '0 3 * * 1',
  $$select public.generar_sesiones(8);$$
);
```

### Comprobar seguridad y rendimiento

```bash
supabase inspect db outliers
```

En el panel de Supabase: **Database → Advisors** (Security y Performance). Los avisos `authenticated_security_definer_function_executable` son esperados para los RPC de negocio: están pensados para que los usuarios autenticados los invoquen y validan permisos dentro de la función.

### Copias de seguridad

Supabase realiza copias automáticas diarias en los planes de pago. Para exportar manualmente:

```bash
supabase db dump --data-only -f respaldo.sql
```

### Restablecer datos de catálogo

La migración `datos_iniciales` usa `insert ... on conflict ... do update`, por lo que volver a aplicarla actualiza los catálogos sin duplicarlos. No se debe reaplicar sobre producción si se han editado los textos desde el panel.
