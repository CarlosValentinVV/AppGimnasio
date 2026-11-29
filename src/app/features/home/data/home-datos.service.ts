import { InjectionToken } from '@angular/core';

import { HOME_DATA } from './home.data';
import type { HomeData } from '../models/home.models';

/**
 * Contrato de la fuente de datos de la página de inicio.
 *
 * La implementación por defecto devuelve el catálogo estático, por lo que las
 * pruebas no necesitan red. En la aplicación real, `app.config.ts` sustituye
 * el proveedor por la versión que consulta Supabase.
 *
 * @author Carlos Valentin Santamaria
 * @version 1.0
 */
export interface ServicioDatosHome {
  /** Obtiene el catálogo completo que consume `HomeComponent`. */
  cargar(): Promise<HomeData>;
}

/** Implementación local usada como salvaguarda y en las pruebas unitarias. */
class DatosHomeLocal implements ServicioDatosHome {
  /** Devuelve los datos de ejemplo sin acceder a la red. */
  async cargar(): Promise<HomeData> {
    return HOME_DATA;
  }
}

/** Punto de inyección que elige la fuente de datos de la home. */
export const DATOS_HOME = new InjectionToken<ServicioDatosHome>('DATOS_HOME', {
  providedIn: 'root',
  factory: () => new DatosHomeLocal(),
});
