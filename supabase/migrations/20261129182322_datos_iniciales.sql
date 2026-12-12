
-- =====================================================================
-- 08. Datos iniciales del gimnasio (contenido de la web y catálogos)
-- =====================================================================

-- Ficha del gimnasio ---------------------------------------------------
insert into public.gimnasio (id, nombre, descripcion, direccion, ciudad, codigo_postal, telefono, email, web, superficie_m2)
values (
  1,
  'Jimnasio',
  'Gimnasio de alto rendimiento en Madrid con zona de musculación premium, más de 20 clases dirigidas semanales y entrenadores titulados.',
  'Calle del Hierro, 12',
  'Madrid',
  '28045',
  '910 000 000',
  'hola@Jimnasiogym.es',
  'https://carlosvalentinvv.github.io/AppGimnasio/',
  1800
)
on conflict (id) do update set
  nombre = excluded.nombre,
  descripcion = excluded.descripcion,
  direccion = excluded.direccion,
  ciudad = excluded.ciudad,
  codigo_postal = excluded.codigo_postal,
  telefono = excluded.telefono,
  email = excluded.email,
  web = excluded.web,
  superficie_m2 = excluded.superficie_m2;

-- Horario semanal ------------------------------------------------------
insert into public.horarios_gimnasio (dia_semana, apertura, cierre, cerrado)
values
  (1, '06:00', '23:00', false),
  (2, '06:00', '23:00', false),
  (3, '06:00', '23:00', false),
  (4, '06:00', '23:00', false),
  (5, '06:00', '23:00', false),
  (6, '08:00', '20:00', false),
  (7, '08:00', '20:00', false)
on conflict (dia_semana) do update set
  apertura = excluded.apertura,
  cierre = excluded.cierre,
  cerrado = excluded.cerrado;

-- Estadísticas del hero ------------------------------------------------
insert into public.estadisticas_gimnasio (id, etiqueta, valor, orden, activa)
values
  ('00000000-0000-4000-8000-000000000201', 'Superficie de entrenamiento', '1.800 m²', 1, true),
  ('00000000-0000-4000-8000-000000000202', 'Clases semanales dirigidas', '+20', 2, true),
  ('00000000-0000-4000-8000-000000000203', 'Valoración de miembros', '2 / 5', 3, true),
  ('00000000-0000-4000-8000-000000000204', 'Entrenadores certificados', '100%', 4, true)
on conflict (etiqueta) do update set
  valor = excluded.valor,
  orden = excluded.orden,
  activa = excluded.activa;

-- Características ------------------------------------------------------
insert into public.caracteristicas_gimnasio (id, icono, titulo, descripcion, orden, activa)
values
  ('00000000-0000-4000-8000-000000000301', 'dumbbell', 'Zona de Musculación Premium',
   'Equipamiento de máxima precisión Hammer Strength y Eleiko para atletas de todos los niveles.', 1, true),
  ('00000000-0000-4000-8000-000000000302', 'calendar', '+20 Clases a la Semana',
   'Crossfit, Spinning, Yoga, Boxing, Pilates y HIIT guiados por técnicos titulados.', 2, true),
  ('00000000-0000-4000-8000-000000000303', 'user-check', 'Corrección Técnica 1 a 1',
   'Nuestros entrenadores supervisan tu ejecución en sala para prevenir lesiones y maximizar tu progreso.', 3, true),
  ('00000000-0000-4000-8000-000000000304', 'clock', 'Horario Ininterrumpido',
   'Abierto 365 días al año. De Lunes a Viernes de 06:00 a 23:00 h. Sábados y Domingos de 08:00 a 20:00 h.', 4, true)
on conflict (titulo) do update set
  icono = excluded.icono,
  descripcion = excluded.descripcion,
  orden = excluded.orden,
  activa = excluded.activa;

-- Zonas del gimnasio ---------------------------------------------------
insert into public.zonas (id, nombre, descripcion, activa, orden)
values
  ('00000000-0000-4000-8000-000000000401', 'Sala de pesas', 'Zona de musculación y fuerza con equipamiento premium.', true, 1),
  ('00000000-0000-4000-8000-000000000402', 'Zona de cardio', 'Cintas, elípticas, remos y bicicletas de última generación.', true, 2),
  ('00000000-0000-4000-8000-000000000403', 'Sala de clases dirigidas', 'Espacio polivalente para las clases colectivas.', true, 3),
  ('00000000-0000-4000-8000-000000000404', 'Zona de estiramiento', 'Área de movilidad, estiramientos y recuperación.', true, 4),
  ('00000000-0000-4000-8000-000000000405', 'Vestuarios', 'Vestuarios, duchas y taquillas.', true, 5)
on conflict (nombre) do update set
  descripcion = excluded.descripcion,
  activa = excluded.activa,
  orden = excluded.orden;

-- Entrenadores ---------------------------------------------------------
insert into public.entrenadores (id, nombre, bio, especialidades, activo)
values
  ('00000000-0000-4000-8000-000000000501', 'Carlos Ruiz',
   'Especialista en fuerza y acondicionamiento físico. Dirige los circuitos de Cross Training.', '{fuerza,cross training,halterofilia}', true),
  ('00000000-0000-4000-8000-000000000502', 'Elena Gómez',
   'Entrenadora de ciclismo indoor y resistencia cardiovascular.', '{ciclismo indoor,HIIT,resistencia}', true),
  ('00000000-0000-4000-8000-000000000503', 'Sofía Martínez',
   'Profesora de yoga y movilidad, enfocada en la recuperación y la respiración.', '{yoga,movilidad,respiración}', true),
  ('00000000-0000-4000-8000-000000000504', 'David Navarro',
   'Técnico de boxeo y fuerza explosiva, con experiencia en competición.', '{boxeo,acondicionamiento,fuerza explosiva}', true),
  ('00000000-0000-4000-8000-000000000505', 'Lucía Torres',
   'Especialista en Pilates, control motor y rehabilitación postural.', '{pilates,core,postura}', true),
  ('00000000-0000-4000-8000-000000000506', 'Alex Rodríguez',
   'Entrenador funcional y de alta intensidad. Dirige las sesiones de HIIT y Tabata.', '{HIIT,tabata,entrenamiento funcional}', true)
on conflict (id) do update set
  nombre = excluded.nombre,
  bio = excluded.bio,
  especialidades = excluded.especialidades,
  activo = excluded.activo;

-- Clases dirigidas -----------------------------------------------------
insert into public.clases (id, slug, nombre, categoria, duracion_min, intensidad, entrenador_id, descripcion, etiqueta, activa, orden)
values
  ('00000000-0000-4000-8000-000000000601', 'cross-training-fuerza', 'Cross Training & Fuerza', 'fuerza', 50, 'Alta',
   '00000000-0000-4000-8000-000000000501',
   'Desarrolla fuerza bruta, resistencia muscular y quema de grasa con circuitos metabólicos intensos.',
   'Más Popular', true, 1),
  ('00000000-0000-4000-8000-000000000602', 'power-indoor-cycling', 'Power Indoor Cycling', 'cardio', 45, 'Alta',
   '00000000-0000-4000-8000-000000000502',
   'Sesión de ciclismo indoor con ritmo cardiaco optimizado, iluminación inmersiva y música motivadora.',
   'Alta Quema', true, 2),
  ('00000000-0000-4000-8000-000000000603', 'vinyasa-yoga-mobility', 'Vinyasa Yoga & Mobility', 'mente', 60, 'Media',
   '00000000-0000-4000-8000-000000000503',
   'Mejora tu flexibilidad, movilidad articular, higiene postural y elimina el estrés diario.',
   'Recuperación', true, 3),
  ('00000000-0000-4000-8000-000000000604', 'boxing-conditioning', 'Boxing Conditioning', 'cardio', 55, 'Muy Alta',
   '00000000-0000-4000-8000-000000000504',
   'Aprende golpeo técnico sobre saco combinado con ejercicios de agilidad y fuerza explosiva.',
   'Combate', true, 4),
  ('00000000-0000-4000-8000-000000000605', 'pilates-core-spine', 'Pilates Core & Spine', 'mente', 50, 'Media',
   '00000000-0000-4000-8000-000000000505',
   'Refuerza tu faja abdominal, suelo pélvico y estabilizadores espinales para un cuerpo funcional.',
   'Postura', true, 5),
  ('00000000-0000-4000-8000-000000000606', 'hiit-tabata-surge', 'HIIT Tabata Surge', 'cardio', 40, 'Muy Alta',
   '00000000-0000-4000-8000-000000000506',
   'Intervalos explosivos de alta intensidad para acelerar tu consumo de oxígeno metabólico.',
   'Express', true, 6)
on conflict (id) do update set
  slug = excluded.slug,
  nombre = excluded.nombre,
  categoria = excluded.categoria,
  duracion_min = excluded.duracion_min,
  intensidad = excluded.intensidad,
  entrenador_id = excluded.entrenador_id,
  descripcion = excluded.descripcion,
  etiqueta = excluded.etiqueta,
  activa = excluded.activa,
  orden = excluded.orden;

-- Planes ---------------------------------------------------------------
insert into public.planes (id, slug, nombre, subtitulo, precio_mensual, precio_anual, popular, orden, activo)
values
  ('00000000-0000-4000-8000-000000000701', 'pase-basico', 'Pase Básico', 'Para entrenar por tu cuenta', 29.00, 288.00, false, 1, true),
  ('00000000-0000-4000-8000-000000000702', 'pase-pro-total', 'Pase PRO Total', 'Acceso total + todas las clases', 45.00, 432.00, true, 2, true),
  ('00000000-0000-4000-8000-000000000703', 'plan-elite-1-a-1', 'Plan Elite 1 a 1', 'Entrenamiento personal + nutrición', 89.00, 900.00, false, 3, true)
on conflict (id) do update set
  slug = excluded.slug,
  nombre = excluded.nombre,
  subtitulo = excluded.subtitulo,
  precio_mensual = excluded.precio_mensual,
  precio_anual = excluded.precio_anual,
  popular = excluded.popular,
  orden = excluded.orden,
  activo = excluded.activo;

-- Características de los planes ---------------------------------------
insert into public.plan_caracteristicas (id, plan_id, texto, incluida, orden)
values
  ('00000000-0000-4000-8000-000000000801', '00000000-0000-4000-8000-000000000701', 'Acceso ilimitado a sala de pesas y cardio', true, 1),
  ('00000000-0000-4000-8000-000000000802', '00000000-0000-4000-8000-000000000701', 'Vestuarios, duchas y taquilla gratuita', true, 2),
  ('00000000-0000-4000-8000-000000000803', '00000000-0000-4000-8000-000000000701', 'App móvil de seguimiento básico', true, 3),
  ('00000000-0000-4000-8000-000000000804', '00000000-0000-4000-8000-000000000701', 'Clases dirigidas semanales', false, 4),
  ('00000000-0000-4000-8000-000000000805', '00000000-0000-4000-8000-000000000701', 'Evaluación nutricional inicial', false, 5),
  ('00000000-0000-4000-8000-000000000811', '00000000-0000-4000-8000-000000000702', 'Primera semana 100% gratis', true, 1),
  ('00000000-0000-4000-8000-000000000812', '00000000-0000-4000-8000-000000000702', 'Acceso ilimitado a sala de musculación', true, 2),
  ('00000000-0000-4000-8000-000000000813', '00000000-0000-4000-8000-000000000702', 'Acceso total a +20 clases dirigidas', true, 3),
  ('00000000-0000-4000-8000-000000000814', '00000000-0000-4000-8000-000000000702', 'Asesoramiento técnico en sala continuo', true, 4),
  ('00000000-0000-4000-8000-000000000815', '00000000-0000-4000-8000-000000000702', 'Evaluación corporal y nutricional inicial', true, 5),
  ('00000000-0000-4000-8000-000000000816', '00000000-0000-4000-8000-000000000702', 'Vestuarios VIP y taquillas electrónicas', true, 6),
  ('00000000-0000-4000-8000-000000000821', '00000000-0000-4000-8000-000000000703', 'Todo lo incluido en el Pase PRO', true, 1),
  ('00000000-0000-4000-8000-000000000822', '00000000-0000-4000-8000-000000000703', '4 Sesiones de Entrenamiento Personal/mes', true, 2),
  ('00000000-0000-4000-8000-000000000823', '00000000-0000-4000-8000-000000000703', 'Plan de nutrición deportiva a medida', true, 3),
  ('00000000-0000-4000-8000-000000000824', '00000000-0000-4000-8000-000000000703', 'Medición mensual por Bioimpedancia', true, 4),
  ('00000000-0000-4000-8000-000000000825', '00000000-0000-4000-8000-000000000703', 'Soporte prioritario por WhatsApp', true, 5)
on conflict (plan_id, texto) do update set
  incluida = excluded.incluida,
  orden = excluded.orden;

-- Logros ---------------------------------------------------------------
insert into public.logros (id, codigo, titulo, descripcion, icono, tipo, umbral, parametros, activo, orden)
values
  ('00000000-0000-4000-8000-000000000901', 'primer-mes', 'Primer mes', 'Entrenaste 12 días en tu primer mes', 'star', 'visitas_primer_mes', 12, '{}'::jsonb, true, 1),
  ('00000000-0000-4000-8000-000000000902', 'racha-10', 'Racha de fuego', '10 días seguidos entrenando', 'flame', 'racha_dias', 10, '{}'::jsonb, true, 2),
  ('00000000-0000-4000-8000-000000000903', 'madrugador', 'Madrugador', '20 entrenamientos antes de las 8:00', 'clock', 'visitas_antes_hora', 20, '{"hora":8}'::jsonb, true, 3),
  ('00000000-0000-4000-8000-000000000904', 'cien-dias', 'Centenario', '100 días entrenados en el gym', 'trophy', 'visitas_totales', 100, '{}'::jsonb, true, 4),
  ('00000000-0000-4000-8000-000000000905', 'racha-30', 'Imparable', '30 días seguidos entrenando', 'dumbbell', 'racha_dias', 30, '{}'::jsonb, true, 5),
  ('00000000-0000-4000-8000-000000000906', 'maraton', 'Maratón anual', '250 días entrenados en un año', 'target', 'visitas_anio', 250, '{}'::jsonb, true, 6)
on conflict (codigo) do update set
  titulo = excluded.titulo,
  descripcion = excluded.descripcion,
  icono = excluded.icono,
  tipo = excluded.tipo,
  umbral = excluded.umbral,
  parametros = excluded.parametros,
  activo = excluded.activo,
  orden = excluded.orden;

-- Testimonios ----------------------------------------------------------
insert into public.testimonios (id, nombre, rol, avatar, texto, logro, rating, destacado, aprobado, orden)
values
  ('00000000-0000-4000-8000-000000000A01', 'Marcos Alonso', 'Socio desde 2023', 'MA',
   'El ambiente es brutal y los entrenadores realmente están encima tuyo corrigiendo cada sentadilla o peso muerto. He mejorado más en 6 meses aquí que en años en otros gimnasios.',
   '-12kg y +8kg de masa magra', 5, true, true, 1),
  ('00000000-0000-4000-8000-000000000A02', 'Laura Fernández', 'Socia desde 2024', 'LF',
   'Empecé con la semana gratis y me quedé por la variedad de clases. El área de Spinning y Cross Training son una pasada. Instalaciones impolutas.',
   'Asistencia 4 días/semana', 5, true, true, 2),
  ('00000000-0000-4000-8000-000000000A03', 'Javier Gutiérrez', 'Socio desde 2022', 'JG',
   'La maquinaria es top y el ambiente muy respetuoso. Además, la flexibilidad de horarios me permite entrenar a las 6:00 am antes de trabajar.',
   'Objetivo de fuerza alcanzado', 5, true, true, 3)
on conflict (id) do update set
  nombre = excluded.nombre,
  rol = excluded.rol,
  avatar = excluded.avatar,
  texto = excluded.texto,
  logro = excluded.logro,
  rating = excluded.rating,
  destacado = excluded.destacado,
  aprobado = excluded.aprobado,
  orden = excluded.orden;

-- Preguntas frecuentes -------------------------------------------------
insert into public.preguntas_frecuentes (id, pregunta, respuesta, orden, activa)
values
  ('00000000-0000-4000-8000-000000000B01', '¿En qué consiste la primera semana gratis?',
   'Tendrás acceso 100% ilimitado durante 7 días consecutivos tanto a la sala de musculación como a las más de 20 clases dirigidas semanales. Sin compromiso y sin introducir tarjeta bancaria para probar.', 1, true),
  ('00000000-0000-4000-8000-000000000B02', '¿Tengo que reservar plaza para las clases dirigidas?',
   'Recomendamos reservar con 24h de antelación desde nuestra aplicación o en recepción para asegurar tu sitio, aunque también puedes entrar directamente si hay plazas libres.', 2, true),
  ('00000000-0000-4000-8000-000000000B03', '¿Los planes tienen permanencia o permanencia mínima?',
   'Ninguno de nuestros pases mensuales tiene permanencia. Puedes darte de baja o pausar tu suscripción en cualquier momento sin penalizaciones.', 3, true),
  ('00000000-0000-4000-8000-000000000B04', '¿Disponéis de vestuarios, duchas y taquillas?',
   'Sí, disponemos de amplios vestuarios climatizados con duchas individuales de agua caliente, secadores de pelo y taquillas de uso gratuito con candado o pulsera sin contacto.', 4, true),
  ('00000000-0000-4000-8000-000000000B05', '¿Dónde está ubicado el gimnasio y cómo contactar?',
   'Estamos en Calle del Hierro, 12, Madrid. Puedes llamarnos al 910 000 000 o escribirnos a hola@Jimnasiogym.es.', 5, true)
on conflict (pregunta) do update set
  respuesta = excluded.respuesta,
  orden = excluded.orden,
  activa = excluded.activa;

-- Plantilla semanal de clases -----------------------------------------
insert into public.horarios_clase (clase_id, dia_semana, hora_inicio, sala, aforo, activo)
values
  ('00000000-0000-4000-8000-000000000601', 1, '18:00', 'Sala Cross', 18, true),
  ('00000000-0000-4000-8000-000000000601', 3, '18:00', 'Sala Cross', 18, true),
  ('00000000-0000-4000-8000-000000000601', 5, '18:00', 'Sala Cross', 18, true),
  ('00000000-0000-4000-8000-000000000601', 6, '10:00', 'Sala Cross', 18, true),
  ('00000000-0000-4000-8000-000000000602', 2, '19:00', 'Sala Cycling', 24, true),
  ('00000000-0000-4000-8000-000000000602', 4, '19:00', 'Sala Cycling', 24, true),
  ('00000000-0000-4000-8000-000000000602', 6, '09:00', 'Sala Cycling', 24, true),
  ('00000000-0000-4000-8000-000000000603', 2, '08:00', 'Sala Mente', 20, true),
  ('00000000-0000-4000-8000-000000000603', 4, '08:00', 'Sala Mente', 20, true),
  ('00000000-0000-4000-8000-000000000603', 7, '10:00', 'Sala Mente', 20, true),
  ('00000000-0000-4000-8000-000000000604', 1, '20:00', 'Sala Boxeo', 16, true),
  ('00000000-0000-4000-8000-000000000604', 3, '20:00', 'Sala Boxeo', 16, true),
  ('00000000-0000-4000-8000-000000000604', 5, '20:00', 'Sala Boxeo', 16, true),
  ('00000000-0000-4000-8000-000000000605', 2, '10:00', 'Sala Mente', 16, true),
  ('00000000-0000-4000-8000-000000000605', 4, '10:00', 'Sala Mente', 16, true),
  ('00000000-0000-4000-8000-000000000606', 6, '11:00', 'Sala Cross', 20, true),
  ('00000000-0000-4000-8000-000000000606', 7, '11:00', 'Sala Cross', 20, true)
on conflict (clase_id, dia_semana, hora_inicio) do update set
  sala = excluded.sala,
  aforo = excluded.aforo,
  activo = excluded.activo;

-- Parámetros de la aplicación -----------------------------------------
insert into public.configuracion (clave, valor, descripcion)
values
  ('puntos_por_visita', '10'::jsonb, 'Puntos que se suman al registrar una visita.'),
  ('meta_mensual_defecto', '20'::jsonb, 'Días de entrenamiento propuestos por defecto cada mes.'),
  ('moneda', '"EUR"'::jsonb, 'Moneda usada en planes, suscripciones y pagos.'),
  ('zona_horaria', '"Europe/Madrid"'::jsonb, 'Zona horaria usada para calcular días, rachas y horarios.')
on conflict (clave) do update set
  valor = excluded.valor,
  descripcion = excluded.descripcion;

-- Genera las sesiones de las próximas 4 semanas -----------------------
select public.generar_sesiones(4);
