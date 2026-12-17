import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { RouterLink } from '@angular/router';

import { AUTENTICACION } from '../../../../core/auth/autenticacion.token';
import { ThemeService } from '../../../../shared/services/theme.service';
import { UsuariosAdminService } from '../../data/usuarios-admin.service';
import type { UsuarioResumen } from '../../models/usuario-admin.models';

/**
 * Listado de usuarios para la gestión de administrador.
 *
 * Muestra a todos los usuarios registrados con su rol, plan, estado de
 * cuota y número de clases inscritas. Permite buscar por nombre o correo
 * y filtrar por rol. Desde aquí se accede al detalle de cada usuario.
 *
 * Solo accesible por administradores.
 *
 * @author Equipo AppGimnasio
 * @version 1.0
 */
@Component({
  selector: 'app-lista-usuarios',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [RouterLink],
  templateUrl: './lista-usuarios.html',
  styleUrl: './lista-usuarios.css',
  host: {
    '[class.modo-oscuro]': 'isDarkMode()',
    '[class.modo-claro]': '!isDarkMode()',
  },
})
export class ListaUsuarios {
  private readonly themeService = inject(ThemeService);
  readonly isDarkMode = this.themeService.isDarkMode;

  private readonly auth = inject(AUTENTICACION);
  private readonly router = inject(Router);
  private readonly usuariosService = inject(UsuariosAdminService);

  readonly usuario = this.auth.usuarioActual();
  readonly esAdmin = this.auth.esAdmin;

  readonly carga = signal(false);
  readonly error = signal<string | null>(null);
  readonly usuarios = signal<UsuarioResumen[]>([]);
  readonly busqueda = signal('');
  readonly filtroRol = signal<'todos' | 'cliente' | 'entrenador' | 'admin'>('todos');

  /** Usuarios que coinciden con la búsqueda y el filtro de rol. */
  readonly usuariosFiltrados = computed(() => {
    const texto = this.busqueda().toLowerCase().trim();
    const rol = this.filtroRol();
    return this.usuarios().filter((u) => {
      const coincideTexto =
        !texto ||
        u.nombre.toLowerCase().includes(texto) ||
        u.email.toLowerCase().includes(texto);
      const coincideRol = rol === 'todos' || u.rol === rol;
      return coincideTexto && coincideRol;
    });
  });

  async ngOnInit(): Promise<void> {
    this.carga.set(true);
    this.error.set(null);
    try {
      const lista = await this.usuariosService.listarUsuarios();
      this.usuarios.set(lista);
    } catch (e) {
      this.error.set(
        e instanceof Error ? e.message : 'No se ha podido cargar la lista de usuarios.',
      );
    } finally {
      this.carga.set(false);
    }
  }

  /** Cambia el texto de búsqueda. */
  setBusqueda(texto: string): void {
    this.busqueda.set(texto);
  }

  /** Cambia el filtro de rol. */
  setFiltroRol(rol: 'todos' | 'cliente' | 'entrenador' | 'admin'): void {
    this.filtroRol.set(rol);
  }

  /** Cierra la sesión y vuelve al inicio. */
  async cerrarSesion(): Promise<void> {
    this.auth.cerrarSesion();
    await this.router.navigateByUrl('/home');
  }

  /** Devuelve la clase CSS para el chip de rol. */
  etiquetaRol(rol: string): string {
    switch (rol) {
      case 'cliente':
        return 'etiqueta-rol cliente';
      case 'entrenador':
        return 'etiqueta-rol entrenador';
      case 'admin':
        return 'etiqueta-rol admin';
      default:
        return 'etiqueta-rol';
    }
  }

  /** Devuelve el texto legible de un rol. */
  etiquetaRolTexto(rol: string): string {
    switch (rol) {
      case 'cliente':
        return 'Cliente';
      case 'entrenador':
        return 'Entrenador';
      case 'admin':
        return 'Administrador';
      default:
        return rol;
    }
  }

  /** Devuelve la clase CSS para el chip de cuota. */
  etiquetaCuota(estado: string | null): string {
    switch (estado) {
      case 'al_dia':
        return 'etiqueta-cuota al-dia';
      case 'pendiente':
        return 'etiqueta-cuota pendiente';
      case 'vencida':
        return 'etiqueta-cuota vencida';
      default:
        return 'etiqueta-cuota';
    }
  }

  /** Devuelve el texto legible del estado de cuota. */
  etiquetaCuotaTexto(estado: string | null): string {
    switch (estado) {
      case 'al_dia':
        return 'Al día';
      case 'pendiente':
        return 'Pendiente';
      case 'vencida':
        return 'Vencida';
      default:
        return '—';
    }
  }
}
