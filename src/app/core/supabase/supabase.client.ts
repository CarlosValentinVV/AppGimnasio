import { createClient } from '@supabase/supabase-js';

/**
 * Cliente único de Supabase compartido por toda la aplicación.
 *
 * La URL y la clave publicable son datos públicos: pueden viajar al navegador
 * porque las restricciones reales se aplican con RLS en la base de datos. La
 * clave `service_role` nunca se usa aquí.
 *
 * @author Carlos Valentin Santamaria
 * @version 1.0
 */

/** URL del proyecto remoto de Supabase. */
const URL_SUPABASE = 'https://gjdcnqvybuwhiwulrevv.supabase.co';

/** Clave publicable (`anon`) del proyecto; solo autoriza a evaluar las políticas RLS. */
const CLAVE_PUBLICABLE = 'sb_publishable_NODmtBbgIZ1R_aIlLp5LrA_BespOBPZ';

/** Cliente configurado con persistencia de sesión y renovación automática del token. */
export const supabase = createClient(URL_SUPABASE, CLAVE_PUBLICABLE, {
  auth: {
    persistSession: true,
    autoRefreshToken: true,
    detectSessionInUrl: true,
  },
});
