import { inject, InjectionToken } from '@angular/core';

import { AutenticacionSupabase } from './autenticacion-supabase';
import type { ServicioAutenticacion } from './autenticacion.model';

/**
 * Punto de enlace de la autenticación.
 *
 * Decide qué implementación de {@link ServicioAutenticacion} recibe la
 * aplicación cuando un componente inyecta `AUTENTICACION`. Para cambiar el
 * sistema de almacenamiento basta con modificar la `factory` de este token,
 * sin tocar los componentes que lo consumen.
 *
 * @author Raúl Morón Chantal
 * @version 1.1
 */
export const AUTENTICACION = new InjectionToken<ServicioAutenticacion>('AUTENTICACION', {
  // El servicio se crea una sola vez y se comparte en toda la aplicación.
  providedIn: 'root',
  // La fábrica devuelve la implementación conectada a Supabase Auth.
  factory: () => inject(AutenticacionSupabase),
});
