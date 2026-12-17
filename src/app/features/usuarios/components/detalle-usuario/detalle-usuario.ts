import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import {
  AbstractControl,
  FormBuilder,
  ReactiveFormsModule,
  ValidationErrors,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

import { AUTENTICACION } from '../../../../core/auth/autenticacion.token';
import { ThemeService } from '../../../../shared/services/theme.service';
import { UsuariosAdminService } from '../../data/usuarios-admin.service';
import type {
  DatosEdicionUsuario,
  PagoUsuario,
  UsuarioDetalle,
} from '../../models/usuario-admin.models';

/**
 * Detalle y edición de un usuario desde la administración.
 *
 * Permite al administrador consultar el perfil completo de un cliente, su
 * suscripción, sus pagos y las clases en las que está inscrito. También puede
 * editar los datos del perfil y restablecer la contraseña del usuario.
 *
 * Solo accesible por administradores.
 *
 * @author Equipo AppGimnasio
 * @version 1.0
 */
@Component({
  selector: 'app-detalle-usuario',
  standalone: true,
  changeDetection: ChangeDetectionStrategy.OnPush,
  imports: [ReactiveFormsModule],
  templateUrl: './detalle-usuario.html',
  styleUrl: './detalle-usuario.css',
  host: {
    '[class.modo-oscuro]': 'isDarkMode()',
    '[class.modo-claro]': '!isDarkMode()',
  },
})
export class DetalleUsuario {
  private readonly themeService = inject(ThemeService);
  readonly isDarkMode = this.themeService.isDarkMode;

  private readonly auth = inject(AUTENTICACION);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  private readonly fb = inject(FormBuilder);
  private readonly usuariosService = inject(UsuariosAdminService);

  readonly esAdmin = this.auth.esAdmin;

  readonly carga = signal(false);
  readonly error = signal<string | null>(null);
  readonly exito = signal<string | null>(null);
  readonly modoEdicion = signal(false);
  readonly detalle = signal<UsuarioDetalle | null>(null);

  /** Formulario de edición del perfil. */
  readonly formEdicion = this.fb.nonNullable.group({
    nombre: ['', [Validators.required, Validators.minLength(3)]],
    email: ['', [Validators.required, Validators.email]],
    telefono: [''],
    ciudad: [''],
    fechaNacimiento: [''],
    objetivo: [''],
    alturaCm: this.fb.control<number | null>(null),
    pesoKg: this.fb.control<number | null>(null),
    fotoUrl: [''],
    rol: ['cliente', Validators.required],
  });

  /** Pagos del usuario. */
  readonly pagos = signal<PagoUsuario[]>([]);

  /** Indica si el usuario actual es el mismo que se está viendo. */
  readonly esUsuarioPropio = computed(() => {
    const detalle = this.detalle();
    const sesion = this.auth.usuarioActual();
    return Boolean(detalle && sesion && detalle.id === sesion.id);
  });

  async ngOnInit(): Promise<void> {
    const id = this.route.snapshot.paramMap.get('id');
    if (!id) {
      this.error.set('No se ha indicado el usuario.');
      return;
    }
    this.carga.set(true);
    this.error.set(null);
    this.exito.set(null);
    try {
      const detalle = await this.usuariosService.obtenerDetalle(id);
      this.detalle.set(detalle);
      this.pagos.set(detalle.pagos);
      this.rellenarFormulario(detalle);
    } catch (e) {
      this.error.set(
        e instanceof Error ? e.message : 'No se ha podido cargar el detalle del usuario.',
      );
    } finally {
      this.carga.set(false);
    }
  }

  /** Rellena el formulario con los datos del usuario. */
  private rellenarFormulario(detalle: UsuarioDetalle): void {
    const datos = {
      nombre: detalle.nombre,
      email: detalle.email,
      telefono: detalle.telefono ?? '',
      ciudad: detalle.ciudad ?? '',
      fechaNacimiento: detalle.fechaNacimiento ?? '',
      objetivo: detalle.objetivo ?? '',
      alturaCm: detalle.alturaCm,
      pesoKg: detalle.pesoKg,
      fotoUrl: detalle.fotoUrl ?? '',
      rol: detalle.rol,
    };
    this.formEdicion.reset(datos);
  }

  /** Alterna entre vista de lectura y formulario de edición. */
  toggleEdicion(): void {
    this.modoEdicion.update((m) => !m);
    this.error.set(null);
    this.exito.set(null);
  }

  /** Cancela la edición y restaura los datos originales. */
  cancelarEdicion(): void {
    const detalle = this.detalle();
    if (detalle) this.rellenarFormulario(detalle);
    this.modoEdicion.set(false);
    this.error.set(null);
    this.exito.set(null);
  }

  /** Guarda los cambios del perfil del usuario. */
  async guardarEdicion(): Promise<void> {
    if (this.formEdicion.invalid) {
      this.formEdicion.markAllAsTouched();
      return;
    }

    const detalle = this.detalle();
    if (!detalle) return;

    this.carga.set(true);
    this.error.set(null);
    this.exito.set(null);

    const valores = this.formEdicion.getRawValue();
    const datos: DatosEdicionUsuario = {
      nombre: valores.nombre,
      email: valores.email,
      telefono: valores.telefono ?? null,
      ciudad: valores.ciudad ?? null,
            fechaNacimiento: valores.fechaNacimiento ?? null,
      objetivo: valores.objetivo ?? null,
      alturaCm: valores.alturaCm,
      pesoKg: valores.pesoKg,
      fotoUrl: valores.fotoUrl ?? null,
      rol: valores.rol as DatosEdicionUsuario['rol'],
    };
    const resultado = await this.usuariosService.actualizarPerfil(detalle.id, datos);

    this.carga.set(false);
    if (resultado.ok) {
      this.exito.set(resultado.mensaje);
      this.modoEdicion.set(false);
      // Refresca el detalle para mostrar los valores actualizados.
      const actualizado = await this.usuariosService.obtenerDetalle(detalle.id);
      this.detalle.set(actualizado);
      this.pagos.set(actualizado.pagos);
      this.rellenarFormulario(actualizado);
    } else {
      this.error.set(resultado.mensaje);
    }
  }

  /** Envía un correo de restablecimiento de contraseña al usuario. */
  async restablecerContrasena(): Promise<void> {
    const detalle = this.detalle();
    if (!detalle) return;

    if (
      !confirm(
        `¿Enviar un correo de restablecimiento de contraseña a ${detalle.email}?\nEl usuario recibirá un enlace para establecer una nueva contraseña.`,
      )
    ) {
      return;
    }

    this.carga.set(true);
    this.error.set(null);
    this.exito.set(null);

    const resultado = await this.usuariosService.cambiarContrasena(detalle.id, detalle.email);

    this.carga.set(false);
    if (resultado.ok) {
      this.exito.set(resultado.mensaje);
    } else {
      this.error.set(resultado.mensaje);
    }
  }

  /** Vuelve a la lista de usuarios. */
  volverLista(): void {
    void this.router.navigate(['/admin/usuarios']);
  }

  /** Validador de grupo: los campos numéricos no pueden ser negativos. */
  static noNegativo(campo: string, error: string): ValidatorFn {
    return (grupo: AbstractControl): ValidationErrors | null => {
      const valor = Number(grupo.get(campo)?.value);
      return valor < 0 ? { [error]: true } : null;
    };
  }

  /** Devuelve el texto legible de un rol. */
  textoRol(rol: string): string {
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

  /** Devuelve el texto legible del estado de cuota. */
  textoCuota(estado: string | null): string {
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

  /** Devuelve el número de visitas totales si está disponible. */
  diasEntrenadosTexto(): string {
    const detalle = this.detalle();
    return detalle ? `${detalle.diasEntrenados} días` : '—';
  }

  /** Devuelve las horas entrenadas si están disponibles. */
  horasEntrenadasTexto(): string {
    const detalle = this.detalle();
    return detalle ? `${detalle.horasEntrenadas}h` : '—';
  }

  /** Indica si un campo del formulario es inválido y ya fue tocado. */
  invalido(campo: string): boolean {
    const control = this.formEdicion.get(campo);
    return !!control && control.invalid && (control.touched || control.dirty);
  }
}
