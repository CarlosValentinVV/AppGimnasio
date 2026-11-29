import {
  ApplicationConfig,
  inject,
  provideAppInitializer,
  provideBrowserGlobalErrorListeners,
} from '@angular/core';
import { provideRouter, withInMemoryScrolling } from '@angular/router';

import { AutenticacionSupabase } from './core/auth/autenticacion-supabase';
import { routes } from './app.routes';
import { DATOS_HOME } from './features/home/data/home-datos.service';
import { HomeSupabaseService } from './features/home/data/home-supabase.service';
import { DATOS_PERFIL } from './features/pantalla-usuario/data/perfil-datos.service';
import { PerfilSupabaseService } from './features/pantalla-usuario/data/perfil-supabase.service';

/**
 * Configuración global de la aplicación Angular.
 *
 * Registra el router, la restauración de la posición de scroll y los
 * escuchadores globales de errores del navegador.
 *
 * @author Todo el equipo
 * @version 1.0
 */
export const appConfig: ApplicationConfig = {
  // Servicios y utilidades disponibles en toda la aplicación.
  providers: [
    /** Captura y notifica los errores globales no controlados del navegador. */
    provideBrowserGlobalErrorListeners(),

    /** Carga la sesión de Supabase antes de que el router evalúe los guards. */
    provideAppInitializer(() => inject(AutenticacionSupabase).inicializar()),

    /** Conecta la home y el perfil con las tablas y vistas de Supabase. */
    { provide: DATOS_HOME, useClass: HomeSupabaseService },
    { provide: DATOS_PERFIL, useClass: PerfilSupabaseService },

    /** Habilita la navegación por rutas con scroll a anclas y restauración de posición. */
    provideRouter(
      // Rutas que puede resolver el router.
      routes,
      // Comportamiento del scroll durante la navegación.
      withInMemoryScrolling({
        // Permite desplazarse a los fragmentos (`#seccion`) de la URL.
        anchorScrolling: 'enabled',
        // Restaura la posición de scroll al volver a una ruta.
        scrollPositionRestoration: 'enabled',
      }),
    ),
  ],
};
