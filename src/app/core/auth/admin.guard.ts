import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';

import { AUTENTICACION } from './autenticacion.token';

/**
 * Guard de las rutas que requieren rol de administrador.
 *
 * Si el usuario no está autenticado o no es administrador, cancela la
 * navegación y redirige a la pantalla de acceso o al perfil del usuario.
 *
 * @author Equipo AppGimnasio
 * @version 1.0
 */
export const adminGuard: CanActivateFn = () => {
  const auth = inject(AUTENTICACION);
  const router = inject(Router);

  if (!auth.usuarioActual()) {
    return router.createUrlTree(['/login']);
  }

  if (auth.esAdmin()) {
    return true;
  }

  return router.createUrlTree(['/perfil']);
};
