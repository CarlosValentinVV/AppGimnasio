import { Routes } from '@angular/router';

import { adminGuard } from './core/auth/admin.guard';
import { sesionGuard } from './core/auth/sesion.guard';
import { BuscadorClases } from './features/clases/pages/buscador-clases/buscador-clases';
import { HomeComponent } from './features/home/home';
import { Login } from './features/login/login';
import { PantallaUsuario } from './features/pantalla-usuario/pages/pantalla-usuario';
import { ListaUsuarios } from './features/usuarios/components/lista-usuarios/lista-usuarios';
import { DetalleUsuario } from './features/usuarios/components/detalle-usuario/detalle-usuario';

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
  { path: 'home', component: HomeComponent },
  // Buscador de clases dirigidas.
  { path: 'clases', component: BuscadorClases },
  // Perfil del usuario autenticado; sin sesión se redirige al acceso.
  { path: 'perfil', component: PantallaUsuario, canActivate: [sesionGuard] },
  // Gestión de usuarios: solo accesible por administradores.
  {
    path: 'admin/usuarios',
    component: ListaUsuarios,
    canActivate: [adminGuard],
  },
  {
    path: 'admin/usuarios/:id',
    component: DetalleUsuario,
    canActivate: [adminGuard],
  },
  // Acceso y registro de usuarios.
  { path: 'login', component: Login },
  // Ruta comodín: cualquier URL desconocida vuelve al inicio.
  { path: '**', redirectTo: 'home' }
];
