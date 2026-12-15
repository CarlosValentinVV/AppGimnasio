import { ChangeDetectionStrategy, Component, computed, input, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { CLASES_DATA } from '../../data/clases.data';
import { Breadcrumb } from '../../../../shared/components/breadcrumb/breadcrumb';
import type { CategoriaClase, ClaseGym, IntensidadClase } from '../../models/clase.models';

/** Filtro de categoría. `todas` desactiva el filtro. */
type FiltroCategoria = 'todas' | CategoriaClase;
/** Filtro de intensidad. `todas` desactiva el filtro. */
type FiltroIntensidad = 'todas' | IntensidadClase;
/** Opciones de ordenación del listado. */
type OrdenClases = 'relevancia' | 'nombre' | 'plazas';

/**
 * Página de búsqueda y filtrado de clases dirigidas.
 *
 * Permite localizar clases por nombre/entrenador y combinarlas con filtros
 * de categoría, intensidad y ordenación.
 *
 * @author Todo el equipo
 * @version 1.0
 */
@Component({
  // Selector usado en las plantillas para insertar el buscador.
  selector: 'app-buscador-clases',
  // Componente independiente, sin necesidad de declararlo en un módulo.
  standalone: true,
  // Optimiza el renderizado comprobando cambios solo cuando se notifican.
  changeDetection: ChangeDetectionStrategy.OnPush,
  // Dependencias usadas en la plantilla.
  imports: [RouterLink, Breadcrumb],
  // Plantilla HTML del buscador.
  templateUrl: './buscador-clases.html',
  // Hoja de estilos del buscador.
  styleUrl: './buscador-clases.css',
})
export class BuscadorClases {
  /** Catálogo completo de clases. */
  readonly clases = signal<ClaseGym[]>(CLASES_DATA);
  /** Texto de búsqueda introducido por el usuario. */
  readonly consulta = signal('');
  /** Categoría seleccionada en el filtro. */
  readonly categoriaSeleccionada = signal<FiltroCategoria>('todas');
  /** Intensidad seleccionada en el filtro. */
  readonly intensidadSeleccionada = signal<FiltroIntensidad>('todas');
  /** Criterio de ordenación seleccionado. */
  readonly ordenSeleccionado = signal<OrdenClases>('relevancia');

  /** Ruta de migas de pan para esta página. */
  readonly breadcrumbItems = [
    { label: 'Inicio', url: '/' },
    { label: 'Clases' },
  ];

  /** Clases visibles tras aplicar búsqueda, filtros y ordenación. */
  readonly clasesFiltradas = computed(() => {
    // Normaliza la búsqueda para comparar sin mayúsculas ni espacios extra.
    const termino = this.normalizar(this.consulta());
    // Lee los filtros activos.
    const categoria = this.categoriaSeleccionada();
    const intensidad = this.intensidadSeleccionada();
    const orden = this.ordenSeleccionado();

    // Aplica búsqueda y filtros sobre el catálogo completo.
    const resultado = this.clases().filter((clase) => {
      // Comprueba si coincide con la categoría seleccionada.
      const coincideCategoria = categoria === 'todas' || clase.categoria === categoria;
      // Comprueba si coincide con la intensidad seleccionada.
      const coincideIntensidad = intensidad === 'todas' || clase.intensidad === intensidad;
      // Busca por nombre, entrenador, descripción y etiqueta.
      const texto = this.normalizar(
        `${clase.nombre} ${clase.entrenador} ${clase.descripcion} ${clase.etiqueta}`,
      );
      const coincideBusqueda = !termino || texto.includes(termino);

      return coincideCategoria && coincideIntensidad && coincideBusqueda;
    });

    // Ordena una copia para no mutar el array original.
    return [...resultado].sort((a, b) => {
      if (orden === 'nombre') return a.nombre.localeCompare(b.nombre, 'es');
      if (orden === 'plazas') return b.plazas - a.plazas;
      return a.id.localeCompare(b.id, 'es', { numeric: true });
    });
  });

  /** Número de resultados actuales, útil para el resumen de la búsqueda. */
  readonly totalResultados = computed(() => this.clasesFiltradas().length);

  /** Sugerencias de autocompletado que coinciden con la consulta actual. */
  readonly sugerencias = computed(() => {
    const termino = this.normalizar(this.consulta());
    if (!termino) return [];
    const nombres = this.clases().map((c) => c.nombre);
    return [...new Set(nombres.filter((n) => this.normalizar(n).includes(termino)))].slice(0, 5);
  });

  /** Indica si hay algún filtro activo distinto del estado inicial. */
  readonly hayFiltrosActivos = computed(
    () =>
      this.consulta().trim().length > 0 ||
      this.categoriaSeleccionada() !== 'todas' ||
      this.intensidadSeleccionada() !== 'todas' ||
      this.ordenSeleccionado() !== 'relevancia',
  );

  /**
   * Actualiza el texto de búsqueda.
   * @param valor Texto introducido en la barra de búsqueda.
   */
  setConsulta(valor: string): void {
    this.consulta.set(valor);
  }

  /** Rellena la búsqueda con una sugerencia y cierra el autocompletado. */
  seleccionarSugerencia(nombre: string): void {
    this.consulta.set(nombre);
  }

  /**
   * Cambia el filtro de categoría.
   * @param categoria Categoría seleccionada.
   */
  setCategoria(categoria: FiltroCategoria): void {
    this.categoriaSeleccionada.set(categoria);
  }

  /**
   * Cambia el filtro de intensidad.
   * @param intensidad Intensidad seleccionada.
   */
  setIntensidad(intensidad: FiltroIntensidad): void {
    this.intensidadSeleccionada.set(intensidad);
  }

  /**
   * Cambia el criterio de ordenación.
   * @param orden Criterio seleccionado.
   */
  setOrden(orden: OrdenClases): void {
    this.ordenSeleccionado.set(orden);
  }

  /** Restablece búsqueda y filtros a su estado inicial. */
  limpiarFiltros(): void {
    this.consulta.set('');
    this.categoriaSeleccionada.set('todas');
    this.intensidadSeleccionada.set('todas');
    this.ordenSeleccionado.set('relevancia');
  }

  /**
   * Devuelve la etiqueta legible de una categoría.
   * @param categoria Categoría interna.
   */
  etiquetaCategoria(categoria: CategoriaClase): string {
    const etiquetas: Record<CategoriaClase, string> = {
      fuerza: 'Fuerza',
      cardio: 'Cardio & HIIT',
      mente: 'Mente & Cuerpo',
    };
    return etiquetas[categoria];
  }

  /**
   * Normaliza texto para comparaciones de búsqueda.
   * @param valor Texto a normalizar.
   */
  private normalizar(valor: string): string {
    return valor
      .toLowerCase()
      .normalize('NFD')
      .replace(/\p{Diacritic}/gu, '')
      .trim();
  }
}
