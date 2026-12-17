/**
 * Modelos para la gestión de usuarios por parte del administrador.
 *
 * Permiten listar perfiles, consultar la suscripción, los pagos y las clases
 * inscritas de cada usuario, y modificar sus datos de perfil y contraseña.
 *
 * @author Equipo AppGimnasio
 * @version 1.0
 */

import type { UsuarioPublico } from '../../../core/auth/autenticacion.model';

/** Resumen de un usuario para la lista de gestión de administrador. */
export interface UsuarioResumen {
  /** Identificador del usuario (clave de auth.users y perfiles). */
  id: string;
  /** Nombre completo del usuario. */
  nombre: string;
  /** Correo electrónico de la cuenta. */
  email: string;
  /** Rol de la cuenta: `cliente`, `entrenador` o `admin`. */
  rol: UsuarioPublico['rol'];
  /** Fecha en la que se hizo miembro. */
  miembroDesde: string | null;
  /** Estado actual de la cuota: `al_dia`, `pendiente` o `vencida`. */
  estadoCuota: string | null;
  /** Plan de membresía contratado. */
  plan: string | null;
  /** Número de clases inscritas (reservas). */
  clasesInscritas: number;
}

/** Detalle completo de un usuario para editarlo desde la administración. */
export interface UsuarioDetalle extends UsuarioResumen {
  /** Teléfono del usuario. */
  telefono: string | null;
  /** Ciudad del usuario. */
  ciudad: string | null;
  /** Fecha de nacimiento. */
  fechaNacimiento: string | null;
  /** Objetivo de entrenamiento. */
  objetivo: string | null;
  /** Altura en centímetros. */
  alturaCm: number | null;
  /** Peso en kilogramos. */
  pesoKg: number | null;
  /** URL de la foto de perfil. */
  fotoUrl: string | null;
  /** Última visita registrada. */
  ultimaVisita: string | null;
  /** Días entrenados en total. */
  diasEntrenados: number;
  /** Horas entrenadas en total. */
  horasEntrenadas: number;
  /** Suscripción vigente del usuario. */
  suscripcion: SuscripcionUsuario | null;
  /** Historial de pagos del usuario. */
  pagos: PagoUsuario[];
  /** Clases en las que el usuario tiene reservas. */
  clasesInscritasDetalle: ClaseInscrita[];
}

/** Datos editables del perfil de un usuario por el administrador. */
export interface DatosEdicionUsuario {
  /** Nombre completo. */
  nombre: string;
  /** Correo electrónico. */
  email: string;
  /** Teléfono. */
  telefono: string | null;
  /** Ciudad. */
  ciudad: string | null;
  /** Fecha de nacimiento en formato `AAAA-MM-DD`. */
  fechaNacimiento: string | null;
  /** Objetivo de entrenamiento. */
  objetivo: string | null;
  /** Altura en centímetros. */
  alturaCm: number | null;
  /** Peso en kilogramos. */
  pesoKg: number | null;
  /** URL de la foto de perfil. */
  fotoUrl: string | null;
  /** Rol de la cuenta. */
  rol: UsuarioPublico['rol'];
}

/** Pago de una suscripción. */
export interface PagoUsuario {
  /** Identificador del pago. */
  id: string;
  /** Importe cobrado. */
  importe: number;
  /** Moneda del pago. */
  moneda: string;
  /** Estado del pago: `pendiente`, `pagado`, `fallido` o `reembolsado`. */
  estado: string;
  /** Método de pago. */
  metodo: string | null;
  /** Fecha de creación del pago. */
  createdAt: string;
}

/** Suscripción activa del usuario. */
export interface SuscripcionUsuario {
  /** Identificador de la suscripción. */
  id: string;
  /** Nombre del plan. */
  plan: string;
  /** Estado: `activa`, `pausada`, `pendiente`, `cancelada` o `vencida`. */
  estado: string;
  /** Ciclo de facturación: `mensual` o `anual`. */
  ciclo: string;
  /** Precio de la suscripción. */
  precio: number;
  /** Fecha de inicio. */
  fechaInicio: string | null;
  /** Fecha de fin, si la tiene. */
  fechaFin: string | null;
  /** Próxima renovación. */
  proximaRenovacion: string | null;
  /** Estado de la cuota: `al_dia`, `pendiente` o `vencida`. */
  estadoCuota: string | null;
}

/** Clase en la que el usuario tiene una reserva. */
export interface ClaseInscrita {
  /** Identificador de la reserva. */
  id: string;
  /** Nombre de la clase. */
  nombre: string;
  /** Categoría de la clase. */
  categoria: string;
  /** Fecha y hora de la sesión. */
  inicio: string;
  /** Estado de la reserva: `confirmada`, `lista_espera`, etc. */
  estado: string;
}

/** Resultado de una operación de gestión de usuarios. */
export interface ResultadoGestionUsuario {
  /** Indica si la operación se completó correctamente. */
  ok: boolean;
  /** Mensaje descriptivo del resultado. */
  mensaje: string;
}
