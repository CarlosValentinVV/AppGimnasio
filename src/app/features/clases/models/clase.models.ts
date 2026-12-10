/**
 * Modelos del buscador de clases.
 *
 * Define la estructura de las clases dirigidas y los filtros disponibles
 * en la página de búsqueda de clases.
 *
 * @author Todo el equipo
 * @version 1.0
 */

/** Categoría a la que pertenece una clase dirigida. */
export type CategoriaClase = 'fuerza' | 'cardio' | 'mente';

/** Nivel de intensidad de una clase dirigida. */
export type IntensidadClase = 'Baja' | 'Media' | 'Alta' | 'Muy Alta';

/** Clase dirigida disponible en el gimnasio. */
export interface ClaseGym {
  /** Identificador único de la clase. */
  id: string;
  /** Nombre comercial de la clase. */
  nombre: string;
  /** Categoría usada por los filtros. */
  categoria: CategoriaClase;
  /** Duración aproximada de la sesión. */
  duracion: string;
  /** Intensidad física de la sesión. */
  intensidad: IntensidadClase;
  /** Nombre del entrenador que imparte la clase. */
  entrenador: string;
  /** Descripción breve de la clase. */
  descripcion: string;
  /** Etiqueta destacada de la clase. */
  etiqueta: string;
  /** Días u horario orientativo en que se imparte. */
  horario: string;
  /** Plazas disponibles orientativas. */
  plazas: number;
}
