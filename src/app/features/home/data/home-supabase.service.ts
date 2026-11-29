import { Injectable } from '@angular/core';

import { supabase } from '../../../core/supabase/supabase.client';
import type {
  CategoriaClase,
  FaqItem,
  GymClass,
  HomeData,
  HomeFeature,
  HomeStat,
  IntensidadClase,
  Plan,
} from '../models/home.models';
import type { opinions as Opinion } from '../models/home.models';
import { HOME_DATA } from './home.data';
import type { ServicioDatosHome } from './home-datos.service';

/**
 * Servicio que sustituye el catálogo estático de la home por los datos del
 * proyecto de Supabase. Las secciones sin filas conservan los datos de ejemplo
 * para que la página siga siendo siempre usable.
 *
 * @author Carlos Valentin Santamaria
 * @version 1.0
 */

/** Respuesta de PostgREST para una consulta de varias filas. */
interface RespuestaSupabase<T> {
  data: T[] | null;
  error: { message: string } | null;
}

/** Fila de la tabla `estadisticas_gimnasio`. */
interface FilaEstadistica {
  etiqueta: string;
  valor: string;
}

/** Fila de la tabla `caracteristicas_gimnasio`. */
interface FilaCaracteristica {
  icono: string;
  titulo: string;
  descripcion: string;
}

/** Fila de la tabla `clases`. */
interface FilaClase {
  id: string;
  nombre: string;
  categoria: CategoriaClase;
  duracion_min: number;
  intensidad: IntensidadClase;
  descripcion: string | null;
  etiqueta: string | null;
  entrenador_id: string | null;
}

/** Fila de la tabla `entrenadores` usada para resolver cada clase. */
interface FilaEntrenador {
  id: string;
  nombre: string;
}

/** Fila de la tabla `planes`. */
interface FilaPlan {
  id: string;
  nombre: string;
  subtitulo: string | null;
  precio_mensual: number | string;
  precio_anual: number | string;
  precio_anual_mensual: number | string | null;
  popular: boolean;
}

/** Fila de la tabla `plan_caracteristicas`. */
interface FilaCaracteristicaPlan {
  plan_id: string;
  texto: string;
  incluida: boolean;
}

/** Fila de la tabla `testimonios`. */
interface FilaTestimonio {
  nombre: string;
  rol: string | null;
  avatar: string | null;
  texto: string;
  logro: string | null;
  rating: number;
}

/** Fila de la tabla `preguntas_frecuentes`. */
interface FilaFaq {
  pregunta: string;
  respuesta: string;
}

/**
 * Ejecuta una consulta de Supabase y devuelve sus filas.
 *
 * @param consulta Constructor de consulta de supabase-js (encadenable).
 * @returns Lista de filas, vacía si la tabla no tiene datos visibles.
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
 * Calcula las iniciales de un nombre para el avatar de un testimonio.
 *
 * @param nombre Nombre completo del socio.
 * @returns Hasta dos letras en mayúsculas.
 */
function iniciales(nombre: string): string {
  // Toma la primera letra de las dos primeras palabras.
  return nombre
    .trim()
    .split(/\s+/)
    .slice(0, 2)
    .map((palabra) => palabra.charAt(0).toUpperCase())
    .join('');
}

/**
 * Convierte un importe de `numeric` a texto sin símbolo de moneda.
 *
 * @param precio Importe principal.
 * @param alternativa Importe a usar si el principal es `null`.
 * @returns Texto con el número resultante.
 */
function precioComoTexto(
  precio: number | string | null,
  alternativa: number | string | null,
): string {
  // PostgREST puede devolver `numeric` como número o como cadena.
  const valor = precio ?? alternativa ?? 0;
  return String(Number(valor));
}

@Injectable({ providedIn: 'root' })
export class HomeSupabaseService implements ServicioDatosHome {
  /**
   * Obtiene todo el contenido de la home y lo adapta a los modelos de la app.
   *
   * @returns Catálogo completo listo para la señal `data` de `HomeComponent`.
   */
  async cargar(): Promise<HomeData> {
    // Lanza todas las consultas en paralelo para no encadenar esperas de red.
    const [
      estadisticas,
      caracteristicas,
      clases,
      entrenadores,
      planes,
      caracteristicasPlan,
      testimonios,
      preguntas,
    ] = await Promise.all([
      consultar(
        supabase
          .from('estadisticas_gimnasio')
          .select('etiqueta,valor')
          .eq('activa', true)
          .order('orden'),
      ),
      consultar(
        supabase
          .from('caracteristicas_gimnasio')
          .select('icono,titulo,descripcion')
          .eq('activa', true)
          .order('orden'),
      ),
      consultar(
        supabase
          .from('clases')
          .select(
            'id,nombre,categoria,duracion_min,intensidad,descripcion,etiqueta,entrenador_id',
          )
          .eq('activa', true)
          .order('orden'),
      ),
      consultar(supabase.from('entrenadores').select('id,nombre').eq('activo', true)),
      consultar(
        supabase
          .from('planes')
          .select(
            'id,nombre,subtitulo,precio_mensual,precio_anual,precio_anual_mensual,popular',
          )
          .eq('activo', true)
          .order('orden'),
      ),
      consultar(
        supabase.from('plan_caracteristicas').select('plan_id,texto,incluida').order('orden'),
      ),
      consultar(
        supabase
          .from('testimonios')
          .select('nombre,rol,avatar,texto,logro,rating')
          .eq('aprobado', true)
          .order('orden'),
      ),
      consultar(
        supabase
          .from('preguntas_frecuentes')
          .select('pregunta,respuesta')
          .eq('activa', true)
          .order('orden'),
      ),
    ]);

    // Parte de los datos de ejemplo para no dejar secciones vacías.
    const datos: HomeData = { ...HOME_DATA };

    // Las consultas ya resolvieron errores: ahora solo se mapean las filas.
    if (estadisticas.length) {
      const stats: HomeStat[] = estadisticas.map((fila) => ({
        label: fila.etiqueta,
        value: fila.valor,
      }));
      datos.stats = stats;
    }
    if (caracteristicas.length) {
      const features: HomeFeature[] = caracteristicas.map((fila) => ({
        icon: fila.icono,
        title: fila.titulo,
        description: fila.descripcion,
      }));
      datos.features = features;
    }

    // Índice de entrenadores para no hacer una consulta por cada clase.
    const nombresEntrenadores = new Map(
      entrenadores.map((entrenador) => [entrenador.id, entrenador.nombre]),
    );
    if (clases.length) {
      const classes: GymClass[] = clases.map((fila) => ({
        id: fila.id,
        name: fila.nombre,
        category: fila.categoria,
        duration: `${fila.duracion_min} min`,
        intensity: fila.intensidad,
        trainer: fila.entrenador_id ? (nombresEntrenadores.get(fila.entrenador_id) ?? '') : '',
        description: fila.descripcion ?? '',
        tag: fila.etiqueta ?? '',
      }));
      datos.classes = classes;
    }

    // Agrupa las ventajas por plan para separar incluidas y no incluidas.
    const ventajasPorPlan = new Map<string, FilaCaracteristicaPlan[]>();
    for (const ventaja of caracteristicasPlan) {
      const grupo = ventajasPorPlan.get(ventaja.plan_id) ?? [];
      grupo.push(ventaja);
      ventajasPorPlan.set(ventaja.plan_id, grupo);
    }
    if (planes.length) {
      const plans: Plan[] = planes.map((fila) => {
        const ventajas = ventajasPorPlan.get(fila.id) ?? [];
        return {
          name: fila.nombre,
          sub: fila.subtitulo ?? '',
          mensual: precioComoTexto(fila.precio_mensual, null),
          anual: precioComoTexto(
            fila.precio_anual_mensual,
            Number(fila.precio_anual) / 12,
          ),
          features: ventajas.filter((ventaja) => ventaja.incluida).map((ventaja) => ventaja.texto),
          inactives: ventajas
            .filter((ventaja) => !ventaja.incluida)
            .map((ventaja) => ventaja.texto),
          popular: fila.popular,
        };
      });
      datos.plans = plans;
    }

    if (testimonios.length) {
      const opinions: Opinion[] = testimonios.map((fila) => ({
        name: fila.nombre,
        role: fila.rol ?? '',
        avatar: fila.avatar || iniciales(fila.nombre),
        text: fila.texto,
        achievement: fila.logro ?? '',
        rating: Number(fila.rating),
      }));
      datos.opinions = opinions;
    }

    if (preguntas.length) {
      const faqs: FaqItem[] = preguntas.map((fila) => ({
        question: fila.pregunta,
        answer: fila.respuesta,
      }));
      datos.faqs = faqs;
    }

    // Devuelve el mismo contrato que el archivo `home.data.ts`.
    return datos;
  }
}
