import { Routes } from '@angular/router';

import { sesionGuard } from './core/auth/sesion.guard';
import { BuscadorClases } from './features/clases/pages/buscador-clases/buscador-clases';
import { HomeComponent } from './features/home/home';
import { Login } from './features/login/login';
import { PantallaUsuario } from './features/pantalla-usuario/pages/pantalla-usuario';

/**
 * Definición de las rutas de la aplicación.
 *
 * - `/` redirige a `/home`.
 * - `/home` muestra la página de inicio.
 * - `/perfil` muestra el perfil del usuario y requiere sesión iniciada.
 * - `/login` muestra el acceso y el registro.
 * - Cualquier ruta desconocida redirige a la página de inicio.
 *
 * @author Todo el equipo
 * @version 1.2
 */
export const routes: Routes = [
  // Ruta raíz: redirige a la página de inicio.
  { path: '', redirectTo: 'home', pathMatch: 'full' },
  // Página de inicio.
  { path: 'home', component: HomeComponent, title: 'Jimnasio — Gimnasio de alto rendimiento en Madrid' },
  // Buscador de clases dirigidas.
  { path: 'clases', component: BuscadorClases, title: 'Clases dirigidas — Jimnasio' },
  // Perfil del usuario autenticado; sin sesión se redirige al acceso.
  { path: 'perfil', component: PantallaUsuario, canActivate: [sesionGuard], title: 'Mi perfil — Jimnasio' },
  // Acceso y registro de usuarios.
  { path: 'login', component: Login, title: 'Acceso y registro — Jimnasio' },
  // Ruta comodín: cualquier URL desconocida vuelve al inicio.
  { path: '**', redirectTo: 'home' }
];
