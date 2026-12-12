import { Injectable, signal } from '@angular/core';
import type { AuthError, User } from '@supabase/supabase-js';

import { supabase } from '../supabase/supabase.client';
import type { DatosRegistro, ServicioAutenticacion, UsuarioPublico } from './autenticacion.model';
import { ErrorAutenticacion } from './autenticacion.model';

/**
 * Implementación de la autenticación basada en Supabase Auth.
 *
 * Mantiene el mismo contrato que la versión local (`localStorage`), de modo
 * que los componentes no necesitan saber dónde se guardan las cuentas. La
 * sesión se precarga antes de arrancar el router para que el guard síncrono
 * `/perfil` pueda comprobarla sin esperar a la red.
 *
 * @author Carlos Valentin Santamaria
 * @version 1.0
 */
@Injectable({ providedIn: 'root' })
export class AutenticacionSupabase implements ServicioAutenticacion {
  /** Estado de la sesión que consumen la cabecera y las pantallas. */
  private readonly sesionSignal = signal<UsuarioPublico | null>(null);
  /** Sesión expuesta como señal de solo lectura. */
  readonly sesion = this.sesionSignal.asReadonly();
  /** Evita suscribirse dos veces al observador de cambios de sesión. */
  private inicializada = false;

  /**
   * Precarga la sesión persistida y observa cambios futuros (login, logout,
   * renovación de token). La llama `appConfig` antes de activar el router.
   */
  async inicializar(): Promise<void> {
    // La suscripción solo se crea una vez por instancia del servicio.
    if (this.inicializada) return;
    this.inicializada = true;

    // Recupera la sesión guardada por supabase-js en `localStorage`.
    try {
      const { data } = await supabase.auth.getSession();
      // Publica el usuario en la señal sincronizada con la interfaz.
      this.sesionSignal.set(data.session ? aUsuarioPublico(data.session.user) : null);
    } catch {
      // Sin conexión se mantiene la sesión vacía; el guard envía al login.
      this.sesionSignal.set(null);
    }

    // Mantiene la señal alineada con los eventos de Auth.
    supabase.auth.onAuthStateChange((_evento, session) => {
      this.sesionSignal.set(session ? aUsuarioPublico(session.user) : null);
    });
  }

  /**
   * Crea una cuenta en Supabase Auth. El trigger de la base de datos crea el
   * perfil con los metadatos enviados en el registro.
   *
   * @param datos Nombre, correo, fecha de nacimiento y contraseña.
   * @returns Los datos públicos del usuario creado.
   */
  async registrar(datos: DatosRegistro): Promise<UsuarioPublico> {
    // Registra al usuario y guarda los datos del formulario como metadatos.
    const { data, error } = await supabase.auth.signUp({
      email: datos.email,
      password: datos.password,
      options: {
        data: {
          nombre: datos.nombre,
          fecha_nacimiento: datos.fechaNacimiento,
          ciudad: 'Madrid',
        },
      },
    });

    // Traduce los errores de Supabase a los códigos que entiende la interfaz.
    if (error) throw this.mapearError(error);
    // Sin usuario no hay cuenta que devolver a la pantalla de login.
    if (!data.user) {
      throw new ErrorAutenticacion('ERROR_SERVIDOR', 'No se ha podido crear la cuenta.');
    }

    // Convierte el usuario de Auth al contrato de la aplicación.
    const publico = aUsuarioPublico(data.user);
    // El proyecto exige confirmar el correo: sin sesión no se puede usar /perfil.
    if (!data.session) {
      throw new ErrorAutenticacion(
        'CORREO_NO_CONFIRMADO',
        'Hemos enviado un correo de confirmación. Confirma tu cuenta y vuelve a iniciar sesión.',
      );
    }
    // Con sesión activa, la cabecera refleja el acceso inmediatamente.
    this.sesionSignal.set(publico);
    return publico;
  }

  /**
   * Inicia sesión con correo y contraseña en Supabase Auth.
   *
   * @param email Correo de la cuenta.
   * @param password Contraseña de la cuenta.
   * @returns Los datos públicos del usuario autenticado.
   */
  async iniciarSesion(email: string, password: string): Promise<UsuarioPublico> {
    // Solicita un token de acceso a Supabase Auth.
    const { data, error } = await supabase.auth.signInWithPassword({ email, password });

    // Un credential inválido debe mostrarse con el mensaje habitual del login.
    if (error) throw this.mapearError(error);
    // Supabase siempre devuelve usuario cuando la petición termina bien.
    if (!data.user) {
      throw new ErrorAutenticacion('ERROR_SERVIDOR', 'No se ha podido iniciar sesión.');
    }

    // Actualiza la señal para que la cabecera refleje la sesión al instante.
    const publico = aUsuarioPublico(data.user);
    this.sesionSignal.set(publico);
    return publico;
  }

  /**
   * Cierra la sesión activa. El cambio de señal es inmediato y la petición a
   * Supabase se lanza en segundo plano.
   */
  cerrarSesion(): void {
    // La interfaz es síncrona: publicamos el cierre antes de esperar a la red.
    this.sesionSignal.set(null);
    // Supabase elimina el token persistido y notifica a otros componentes.
    void supabase.auth.signOut();
  }

  /**
   * Devuelve el usuario de la sesión actual sin acceder a la red.
   *
   * @returns El usuario autenticado o `null` si no hay sesión.
   */
  usuarioActual(): UsuarioPublico | null {
    // La señal se precarga en `inicializar()` y la mantiene `onAuthStateChange`.
    return this.sesionSignal();
  }

  /**
   * Convierte un error de Supabase en un `ErrorAutenticacion` con mensaje en
   * español, que es lo que muestra `Login.textoError()`.
   *
   * @param error Error devuelto por Supabase Auth.
   * @returns Error tipado y listo para mostrar.
   */
  private mapearError(error: AuthError): ErrorAutenticacion {
    // Algunos servicios devuelven el código en minúsculas y otros en mayúsculas.
    const codigo = (error.code ?? '').toLowerCase();
    // El mensaje sirve como respaldo cuando no hay código documentado.
    const mensaje = error.message.toLowerCase();

    // Registro duplicado: Supabase usa varios códigos según el proveedor.
    if (
      codigo.includes('email_exists') ||
      codigo.includes('user_already_registered') ||
      mensaje.includes('already registered') ||
      mensaje.includes('already exists')
    ) {
      return new ErrorAutenticacion(
        'EMAIL_YA_REGISTRADO',
        'Ya existe una cuenta con ese correo electrónico.',
      );
    }

    // Credenciales incorrectas: el usuario debe poder corregir email o clave.
    if (
      codigo.includes('invalid_login_credentials') ||
      mensaje.includes('invalid login credentials')
    ) {
      return new ErrorAutenticacion(
        'CREDENCIALES_INVALIDAS',
        'Correo o contraseña incorrectos.',
      );
    }

    // Correo pendiente de verificación: no hay sesión hasta confirmarlo.
    if (
      codigo.includes('email_not_confirmed') ||
      mensaje.includes('email not confirmed')
    ) {
      return new ErrorAutenticacion(
        'CORREO_NO_CONFIRMADO',
        'Confirma tu correo electrónico antes de iniciar sesión.',
      );
    }

    // Cualquier otro fallo de red o de configuración.
    return new ErrorAutenticacion(
      'ERROR_SERVIDOR',
      'No se ha podido completar la operación. Inténtalo de nuevo.',
    );
  }
}

/**
 * Extrae los datos públicos de un usuario de Supabase Auth.
 *
 * @param user Usuario devuelto por `getUser()`, `getSession()` o `signUp()`.
 * @returns Nombre, correo y fecha de nacimiento en el formato de la aplicación.
 */
function aUsuarioPublico(user: User): UsuarioPublico {
  // Los metadatos se envían al registrar; pueden faltar en cuentas antiguas.
  const metadata = user.user_metadata ?? {};
  // Usa el nombre registrado y, si no existe, el primer trozo del correo.
  const nombreMetadata = metadata['nombre'];
  const nombre =
    typeof nombreMetadata === 'string' && nombreMetadata.trim()
      ? nombreMetadata
      : (user.email?.split('@')[0] ?? 'Usuario');
  // La fecha de nacimiento también viaja en los metadatos del registro.
  const fechaMetadata = metadata['fecha_nacimiento'];
  const fechaNacimiento = typeof fechaMetadata === 'string' ? fechaMetadata : '';

  // Devuelve únicamente los campos públicos, nunca tokens ni contraseñas.
  return { nombre, email: user.email ?? '', fechaNacimiento };
}
