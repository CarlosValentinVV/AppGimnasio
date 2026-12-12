import { InjectionToken } from '@angular/core';

import type { UsuarioPublico } from '../../../core/auth/autenticacion.model';
import type { PantallaUsuarioData } from '../models/usuario.models';
import { construirPerfilDeUsuario } from './perfil-sesion';

/**
 * Contrato de la fuente de datos de la pantalla de perfil.
 *
 * La implementación por defecto usa los datos de ejemplo adaptados a la
 * sesión, por lo que las pruebas no necesitan red. `app.config.ts` sustituye el
 * proveedor por la versión que consulta Supabase.
 *
 * @author Carlos Valentin Santamaria
 * @version 1.0
 */
export interface ServicioDatosPerfil {
  /**
   * Obtiene los datos del perfil del usuario autenticado.
   *
   * @param sesion Usuario devuelto por el servicio de autenticación.
   * @returns Conjunto completo de datos para la pantalla.
   */
  cargar(sesion: UsuarioPublico | null): Promise<PantallaUsuarioData>;
}

/** Implementación local usada como salvaguarda y en las pruebas unitarias. */
class DatosPerfilLocal implements ServicioDatosPerfil {
  /** Devuelve los datos de ejemplo con la identidad de la sesión. */
  async cargar(sesion: UsuarioPublico | null): Promise<PantallaUsuarioData> {
    return construirPerfilDeUsuario(sesion);
  }
}

/** Punto de inyección que elige la fuente de datos del perfil. */
export const DATOS_PERFIL = new InjectionToken<ServicioDatosPerfil>('DATOS_PERFIL', {
  providedIn: 'root',
  factory: () => new DatosPerfilLocal(),
});
