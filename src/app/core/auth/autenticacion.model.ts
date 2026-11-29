import type { Signal } from '@angular/core';

/**
 * Modelos y contrato del sistema de autenticación.
 *
 * Define los datos que intercambian los formularios y el servicio, además del
 * error tipado que se muestra al usuario.
 *
 * @author Raúl Morón Chantal
 * @version 1.2
 */

/** Datos que introduce la persona en el formulario de registro (sin los campos de confirmación). */
export interface DatosRegistro {
  /** Nombre completo del usuario. */
  nombre: string;
  /** Correo electrónico usado como identificador de la cuenta. */
  email: string;
  /** Fecha de nacimiento en formato `AAAA-MM-DD`. */
  fechaNacimiento: string;
  /** Contraseña en texto plano; el servicio se encarga de derivar su hash. */
  password: string;
}

/** Datos del usuario que la aplicación puede mostrar. Nunca incluye la contraseña ni su hash. */
export interface UsuarioPublico {
  /** Nombre completo del usuario. */
  nombre: string;
  /** Correo electrónico de la cuenta. */
  email: string;
  /** Fecha de nacimiento en formato `AAAA-MM-DD`. */
  fechaNacimiento: string;
}

/**
 * Contrato que debe cumplir cualquier sistema de autenticación de la aplicación.
 *
 * Es asíncrono (`Promise`) para que valga igual con `localStorage`, una API REST
 * o Firebase. Los componentes dependen de este contrato, nunca de una
 * implementación concreta.
 */
export interface ServicioAutenticacion {
  /** Crea una cuenta nueva, abre su sesión y devuelve sus datos públicos. */
  registrar(datos: DatosRegistro): Promise<UsuarioPublico>;

  /** Comprueba las credenciales, abre la sesión y devuelve el usuario. */
  iniciarSesion(email: string, password: string): Promise<UsuarioPublico>;

  /** Cierra la sesión activa, si existe. */
  cerrarSesion(): void;

  /** Devuelve el usuario de la sesión activa o `null` si no hay sesión. */
  usuarioActual(): UsuarioPublico | null;

  /**
   * Sesión activa como señal reactiva.
   *
   * Cambia al iniciar sesión, al registrar una cuenta y al cerrarla, de modo
   * que componentes como la cabecera se actualicen sin depender de la
   * navegación.
   */
  readonly sesion: Signal<UsuarioPublico | null>;
}

/** Códigos internos de error que puede emitir el servicio de autenticación. */
export type CodigoErrorAutenticacion =
  // El correo ya pertenece a una cuenta registrada.
  | 'EMAIL_YA_REGISTRADO'
  // El correo o la contraseña no coinciden con ningún usuario.
  | 'CREDENCIALES_INVALIDAS'
  // El navegador no expone Web Crypto (contexto no seguro).
  | 'ENTORNO_NO_SEGURO'
  // La cuenta existe pero aún no se ha verificado su correo.
  | 'CORREO_NO_CONFIRMADO'
  // Fallo de red o del servicio de autenticación remoto.
  | 'ERROR_SERVIDOR';

/**
 * Error de autenticación con un mensaje pensado para mostrarse en pantalla.
 *
 * @author Raúl Morón Chantal
 * @version 1.0
 */
export class ErrorAutenticacion extends Error {
  /**
   * @param codigo Código interno que identifica la causa del error.
   * @param mensaje Mensaje legible para el usuario.
   */
  constructor(
    // Código que permite distinguir el tipo de fallo sin analizar el texto.
    readonly codigo: CodigoErrorAutenticacion,
    // Mensaje que se muestra directamente en la interfaz.
    mensaje: string,
  ) {
    // Inicializa la clase base `Error` con el mensaje recibido.
    super(mensaje);
    // Fija el nombre para que el error sea identificable en la consola.
    this.name = 'ErrorAutenticacion';
  }
}
