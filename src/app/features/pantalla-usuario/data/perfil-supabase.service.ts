import { Injectable } from '@angular/core';

import type { UsuarioPublico } from '../../../core/auth/autenticacion.model';
import { supabase } from '../../../core/supabase/supabase.client';
import type {
  AsistenciaDia,
  DatoPersonal,
  EstadisticaUsuario,
  Logro,
  Membresia,
  PantallaUsuarioData,
  VisitaReciente,
} from '../models/usuario.models';
import type { ServicioDatosPerfil } from './perfil-datos.service';
import {
  calcularIniciales,
  construirPerfilDeUsuario,
  formatearFechaLarga,
} from './perfil-sesion';

/**
 * Servicio que alimenta la pantalla de perfil desde las vistas de Supabase.
 *
 * Todas las vistas usan `security_invoker`, por lo que RLS devuelve únicamente
 * los datos del usuario autenticado. Si falta alguna fila o falla una consulta,
 * se conservan los valores de ejemplo ya adaptados a la sesión.
 *
 * @author Carlos Valentin Santamaria
 * @version 1.0
 */

/** Respuesta de PostgREST para una consulta de varias filas. */
interface RespuestaSupabase<T> {
  data: T[] | null;
  error: { message: string } | null;
}

/** Fila de `vista_perfil_completo` con los campos que consume la pantalla. */
interface FilaPerfil {
  nombre: string | null;
  email: string | null;
  fecha_nacimiento: string | null;
  telefono: string | null;
  ciudad: string | null;
  foto_url: string | null;
  altura_cm: number | null;
  peso_kg: number | string | null;
  objetivo: string | null;
  nivel: number | null;
  puntos_nivel: number | null;
  puntos_siguiente_nivel: number | null;
  miembro_desde: string | null;
  iniciales: string | null;
  dias_totales: number | null;
  dias_mes: number | null;
  racha_actual: number | null;
  mejor_racha: number | null;
  horas_totales: number | string | null;
  plan_nombre: string | null;
  proxima_renovacion: string | null;
  estado_cuota: string | null;
}

/** Fila de `vista_asistencia_semanal`. */
interface FilaAsistencia {
  dia: string;
  dia_semana: string;
  visitas: number;
}

/** Fila de `vista_visitas`. */
interface FilaVisita {
  fecha: string;
  hora_entrada: string;
  duracion_min: number | null;
  zona: string | null;
  clase: string | null;
  origen: string;
}

/** Fila de `vista_logros_usuario`. */
interface FilaLogro {
  logro_id: string;
  codigo: string;
  titulo: string;
  descripcion: string;
  icono: string;
  conseguido: boolean;
}

/** Fila de `objetivos_mensuales` para el mes actual. */
interface FilaObjetivo {
  meta_dias: number;
}

/** Nombres de los días en español, indexados por `Date.getUTCDay()`. */
const DIAS_SEMANA = [
  'Domingo',
  'Lunes',
  'Martes',
  'Miércoles',
  'Jueves',
  'Viernes',
  'Sábado',
] as const;

/** Iconos admitidos por el componente `ListaLogros`. */
const ICONOS_LOGRO = ['dumbbell', 'flame', 'clock', 'trophy', 'target', 'star'] as const;

/**
 * Ejecuta una consulta de Supabase y devuelve sus filas.
 *
 * @param consulta Constructor de consulta de supabase-js (encadenable).
 * @returns Lista de filas, vacía si el usuario no tiene datos visibles.
 */
async function consultar<T>(consulta: PromiseLike<RespuestaSupabase<T>>): Promise<T[]> {
  // `await` resuelve el constructor encadenable y devuelve la respuesta real.
  const respuesta = await consulta;
  // Un error de RLS o de red se propaga para conservar los datos de ejemplo.
  if (respuesta.error) throw new Error(respuesta.error.message);
  // PostgREST devuelve `null` en lugar de un array cuando no hay filas.
  return respuesta.data ?? [];
}

/**
 * Devuelve el primer valor no vacío de una lista.
 *
 * @param valor Primera opción.
 * @param respaldo Valor a usar si la primera opción es `null`, vacía o `0`.
 * @returns El valor escogido.
 */
function conRespaldo<T>(valor: T | null | undefined, respaldo: T): T {
  // `null`, `undefined`, cadenas vacías y ceros se consideran ausentes.
  return valor === null || valor === undefined || valor === '' || valor === 0
    ? respaldo
    : valor;
}

/**
 * Convierte una fecha `AAAA-MM-DD` al día de la semana en español.
 *
 * @param fecha Fecha devuelta por PostgreSQL.
 * @returns Nombre del día, o cadena vacía si la fecha no es válida.
 */
function diaSemana(fecha: string): string {
  // Se usa UTC para que el día no dependa de la zona horaria del navegador.
  const date = new Date(`${fecha}T12:00:00Z`);
  // Las fechas inválidas no deben romper la tarjeta de visitas.
  if (Number.isNaN(date.getTime())) return '';
  return DIAS_SEMANA[date.getUTCDay()] ?? '';
}

/**
 * Formatea la duración de una visita para la tarjeta del historial.
 *
 * @param minutos Duración devuelta por la vista, o `null`.
 * @returns Texto como `1h 25m`, `55m` o `—`.
 */
function duracionLegible(minutos: number | null): string {
  // Una visita abierta todavía no tiene duración calculada.
  if (!minutos) return '—';
  // Las sesiones de menos de una hora se muestran solo en minutos.
  if (minutos < 60) return `${minutos}m`;
  // El resto se reparte entre horas y minutos.
  const horas = Math.floor(minutos / 60);
  const resto = minutos % 60;
  return resto ? `${horas}h ${resto}m` : `${horas}h`;
}

/**
 * Adapta el icono de un logro a los valores permitidos por la interfaz.
 *
 * @param icono Icono almacenado en la tabla `logros`.
 * @returns Icono compatible con el componente de logros.
 */
function iconoLogro(icono: string): Logro['icono'] {
  // Solo se aceptan los seis iconos que sabe dibujar la plantilla.
  return ICONOS_LOGRO.includes(icono as (typeof ICONOS_LOGRO)[number])
    ? (icono as Logro['icono'])
    : 'star';
}

/**
 * Traduce el enum `estado_cuota` a las etiquetas de la interfaz.
 *
 * @param estado Estado devuelto por la vista de membresía.
 * @returns Etiqueta mostrada en la tarjeta de membresía.
 */
function estadoCuota(estado: string | null): Membresia['estadoCuota'] {
  // `al_dia` es el único estado que se muestra como pagado.
  return estado === 'al_dia' ? 'Al día' : 'Pendiente';
}

@Injectable({ providedIn: 'root' })
export class PerfilSupabaseService implements ServicioDatosPerfil {
  /**
   * Obtiene el perfil completo del usuario autenticado.
   *
   * @param sesion Usuario actual de Supabase Auth.
   * @returns Datos de la pantalla listos para las señales del componente.
   */
  async cargar(sesion: UsuarioPublico | null): Promise<PantallaUsuarioData> {
    // Sin sesión no hay datos privados que consultar.
    const datos = construirPerfilDeUsuario(sesion);
    if (!sesion) return datos;

    // El `id` de Auth es la clave primaria de `perfiles`.
    const { data, error } = await supabase.auth.getUser();
    if (error || !data.user) return datos;
    const usuarioId = data.user.id;

    // Fecha actual para buscar el objetivo del mes en curso.
    const ahora = new Date();
    const anio = ahora.getFullYear();
    const mes = ahora.getMonth() + 1;

    // Consulta todas las vistas en paralelo; RLS limita cada fila al usuario.
    const [perfiles, asistencias, visitas, logros, objetivos] = await Promise.all([
      consultar<FilaPerfil>(
        supabase.from('vista_perfil_completo').select('*').eq('id', usuarioId).limit(1),
      ),
      consultar<FilaAsistencia>(
        supabase
          .from('vista_asistencia_semanal')
          .select('dia,dia_semana,visitas')
          .eq('usuario_id', usuarioId)
          .order('dia'),
      ),
      consultar<FilaVisita>(
        supabase
          .from('vista_visitas')
          .select('fecha,hora_entrada,duracion_min,zona,clase,origen')
          .eq('usuario_id', usuarioId)
          .order('entrada_at', { ascending: false })
          .limit(4),
      ),
      consultar<FilaLogro>(
        supabase
          .from('vista_logros_usuario')
          .select('logro_id,codigo,titulo,descripcion,icono,conseguido')
          .eq('usuario_id', usuarioId)
          .order('orden'),
      ),
      consultar<FilaObjetivo>(
        supabase
          .from('objetivos_mensuales')
          .select('meta_dias')
          .eq('usuario_id', usuarioId)
          .eq('anio', anio)
          .eq('mes', mes)
          .limit(1),
      ),
    ]);

    // La vista de perfil concentra casi toda la información de la cabecera.
    const perfil = perfiles[0];
    if (perfil) {
      const nombre = conRespaldo(perfil.nombre, datos.usuario.nombre);
      datos.usuario = {
        ...datos.usuario,
        nombre,
        fotoUrl: perfil.foto_url ?? '',
        iniciales: conRespaldo(perfil.iniciales, calcularIniciales(nombre)),
        plan: conRespaldo(perfil.plan_nombre, datos.usuario.plan),
        miembroDesde: perfil.miembro_desde
          ? formatearFechaLarga(perfil.miembro_desde)
          : datos.usuario.miembroDesde,
        nivel: perfil.nivel ? `Atleta Nivel ${perfil.nivel}` : datos.usuario.nivel,
        puntosNivel: conRespaldo(perfil.puntos_nivel, datos.usuario.puntosNivel),
        puntosSiguienteNivel: conRespaldo(
          perfil.puntos_siguiente_nivel,
          datos.usuario.puntosSiguienteNivel,
        ),
        ciudad: conRespaldo(perfil.ciudad, datos.usuario.ciudad),
      };

      const diasTotales = conRespaldo(perfil.dias_totales, 0);
      const diasMes = conRespaldo(perfil.dias_mes, 0);
      const racha = conRespaldo(perfil.racha_actual, 0);
      const mejorRacha = conRespaldo(perfil.mejor_racha, 0);
      const horas = Number(perfil.horas_totales ?? 0);
      const meta = conRespaldo(objetivos[0]?.meta_dias, datos.objetivoMensual.meta);

      const estadisticas: EstadisticaUsuario[] = [
        {
          id: 'dias-totales',
          icono: 'calendar',
          valor: String(diasTotales),
          etiqueta: 'Días entrenados',
          detalle: 'Desde que eres miembro',
        },
        {
          id: 'dias-mes',
          icono: 'target',
          valor: String(diasMes),
          etiqueta: 'Días este mes',
          detalle: `Objetivo mensual: ${meta} días`,
        },
        {
          id: 'racha',
          icono: 'flame',
          valor: String(racha),
          etiqueta: 'Racha actual',
          detalle: `Tu mejor racha: ${mejorRacha} días`,
        },
        {
          id: 'horas',
          icono: 'clock',
          valor: `${horas}h`,
          etiqueta: 'Horas entrenadas',
          detalle: 'Tiempo total registrado en el gimnasio',
        },
      ];
      datos.estadisticas = estadisticas;
      datos.objetivoMensual = { diasMes, meta };

      const datosPersonales: DatoPersonal[] = [
        { icono: 'user', etiqueta: 'Nombre completo', valor: nombre },
        { icono: 'mail', etiqueta: 'Email', valor: conRespaldo(perfil.email, sesion.email) },
        { icono: 'phone', etiqueta: 'Teléfono', valor: conRespaldo(perfil.telefono, '—') },
        {
          icono: 'cake',
          etiqueta: 'Fecha de nacimiento',
          valor: perfil.fecha_nacimiento
            ? formatearFechaLarga(perfil.fecha_nacimiento)
            : conRespaldo(sesion.fechaNacimiento, '—'),
        },
        {
          icono: 'ruler',
          etiqueta: 'Altura',
          valor: perfil.altura_cm ? `${perfil.altura_cm} cm` : '—',
        },
        {
          icono: 'weight',
          etiqueta: 'Peso',
          valor: perfil.peso_kg ? `${Number(perfil.peso_kg)} kg` : '—',
        },
        {
          icono: 'target',
          etiqueta: 'Objetivo',
          valor: conRespaldo(perfil.objetivo, '—'),
        },
      ];
      datos.datosPersonales = datosPersonales;

      if (perfil.proxima_renovacion || perfil.estado_cuota || perfil.plan_nombre) {
        const membresia: Membresia = {
          proximaRenovacion: perfil.proxima_renovacion
            ? formatearFechaLarga(perfil.proxima_renovacion)
            : datos.membresia.proximaRenovacion,
          estadoCuota: estadoCuota(perfil.estado_cuota),
        };
        datos.membresia = membresia;
      }
    }

    // Solo se sustituye una sección si la consulta devolvió filas.
    if (asistencias.length) {
      const asistenciasSemana: AsistenciaDia[] = asistencias.map((fila) => ({
        dia: fila.dia_semana,
        visitas: Number(fila.visitas),
      }));
      datos.asistenciasSemana = asistenciasSemana;
    }

    if (visitas.length) {
      const visitasRecientes: VisitaReciente[] = visitas.map((fila) => ({
        fecha: new Date(`${fila.fecha}T12:00:00Z`).toLocaleDateString('es-ES', {
          day: 'numeric',
          month: 'short',
          timeZone: 'UTC',
        }),
        diaSemana: diaSemana(fila.fecha),
        horaEntrada: fila.hora_entrada,
        duracion: duracionLegible(fila.duracion_min),
        zona: conRespaldo(fila.zona, conRespaldo(fila.clase, fila.origen)),
      }));
      datos.visitasRecientes = visitasRecientes;
    }

    if (logros.length) {
      const logrosMapeados: Logro[] = logros.map((fila) => ({
        id: fila.logro_id || fila.codigo,
        titulo: fila.titulo,
        descripcion: fila.descripcion,
        icono: iconoLogro(fila.icono),
        conseguido: Boolean(fila.conseguido),
      }));
      datos.logros = logrosMapeados;
    }

    // Devuelve el mismo contrato que `DATOS_PANTALLA_USUARIO`.
    return datos;
  }
}
