import { Injectable } from '@angular/core';

import { supabase } from '../../../core/supabase/supabase.client';
import type {
  ClaseInscrita,
  DatosEdicionUsuario,
  PagoUsuario,
  ResultadoGestionUsuario,
  SuscripcionUsuario,
  UsuarioDetalle,
  UsuarioResumen,
} from '../models/usuario-admin.models';

/**
 * Servicio de gestión de usuarios para el administrador.
 *
 * Permite listar todos los usuarios, consultar el detalle de cada uno (sus
 * datos de perfil, su suscripción, sus pagos y sus clases inscritas) y
 * modificar sus datos o su contraseña.
 *
 * Todas las operaciones requieren rol de administrador: la base de datos
 * aplica RLS y las funciones de PostgreSQL rechazan las peticiones de
 * usuarios que no son admin.
 *
 * @author Equipo AppGimnasio
 * @version 1.0
 */

interface FilaPerfil {
  id: string;
  nombre: string;
  email: string;
  rol: string;
  telefono: string | null;
  ciudad: string | null;
  fecha_nacimiento: string | null;
  objetivo: string | null;
  altura_cm: number | null;
  peso_kg: number | string | null;
  foto_url: string | null;
  miembro_desde: string | null;
  estado_cuota: string | null;
  plan_nombre: string | null;
  dias_totales: number | null;
  horas_totales: number | string | null;
  ultima_visita_at: string | null;
}

interface FilaReserva {
  id: string;
  estado: string;
  sesion_id: string;
  inicio: string;
  clase_nombre: string;
  clase_categoria: string;
}

@Injectable({ providedIn: 'root' })
export class UsuariosAdminService {
  /**
   * Lista todos los usuarios con un resumen de su suscripción y clases.
   *
   * Solo un administrador puede leer los perfiles de otros usuarios; RLS lo
   * impide para cualquier otro rol.
   *
   * @returns Resumen de cada usuario registrado.
   */
  async listarUsuarios(): Promise<UsuarioResumen[]> {
    const { data, error } = await supabase
      .from('vista_perfil_completo')
      .select(
        'id, nombre, email, rol, miembro_desde, estado_cuota, plan_nombre',
      )
      .order('nombre', { ascending: true });

    if (error) throw new Error(error.message);

    const perfiles = (data ?? []) as FilaPerfil[];
    const ids = perfiles.map((p) => p.id);

    // Carga las reservas de todos los usuarios para contar clases inscritas.
    const [reservas] = await Promise.all([
      this.obtenerReservasDeUsuarios(ids),
    ]);

    return perfiles.map((perfil) => {
      const reservasUsuario = reservas.filter((r) => r.usuario_id === perfil.id);
      return {
        id: perfil.id,
        nombre: perfil.nombre,
        email: perfil.email,
        rol: (perfil.rol ?? 'cliente') as UsuarioResumen['rol'],
        miembroDesde: perfil.miembro_desde,
        estadoCuota: perfil.estado_cuota,
        plan: perfil.plan_nombre,
        clasesInscritas: reservasUsuario.length,
      };
    });
  }

  /**
   * Devuelve el detalle completo de un usuario: perfil, suscripción, pagos
   * y clases inscritas.
   *
   * @param usuarioId Identificador del usuario a consultar.
   * @returns Detalle del usuario.
   */
  async obtenerDetalle(usuarioId: string): Promise<UsuarioDetalle> {
    const { data, error } = await supabase
      .from('vista_perfil_completo')
      .select('*')
      .eq('id', usuarioId)
      .single();

    if (error || !data) throw new Error(error?.message ?? 'Usuario no encontrado');

    const perfil = data as FilaPerfil;

    const [pagos, reservas] = await Promise.all([
      this.obtenerPagos(usuarioId),
      this.obtenerReservasDeUsuario(usuarioId),
    ]);

    return {
      id: perfil.id,
      nombre: perfil.nombre,
      email: perfil.email,
      rol: (perfil.rol ?? 'cliente') as UsuarioDetalle['rol'],
      miembroDesde: perfil.miembro_desde,
      estadoCuota: perfil.estado_cuota,
      plan: perfil.plan_nombre,
      clasesInscritas: reservas.length,
      telefono: perfil.telefono,
      ciudad: perfil.ciudad,
      fechaNacimiento: perfil.fecha_nacimiento,
      objetivo: perfil.objetivo,
      alturaCm: perfil.altura_cm ?? null,
      pesoKg: perfil.peso_kg ? Number(perfil.peso_kg) : null,
      fotoUrl: perfil.foto_url ?? null,
      ultimaVisita: perfil.ultima_visita_at ?? null,
      diasEntrenados: perfil.dias_totales ?? 0,
      horasEntrenadas: perfil.horas_totales ? Number(perfil.horas_totales) : 0,
      pagos,
      suscripcion: this.aSuscripcion(perfil),
      clasesInscritasDetalle: reservas,
    };
  }

  /**
   * Actualiza los datos editables del perfil de un usuario.
   *
   * El administrador puede modificar nombre, correo, teléfono, ciudad, fecha
   * de nacimiento, objetivo, altura, peso, foto y rol. La contraseña se
   * gestiona por separado con `cambiarContrasena`.
   *
   * @param usuarioId Identificador del usuario a editar.
   * @param datos Nuevos valores de los campos editables.
   * @returns Resultado de la operación.
   */
  async actualizarPerfil(
    usuarioId: string,
    datos: DatosEdicionUsuario,
  ): Promise<ResultadoGestionUsuario> {
    const { error } = await supabase
      .from('perfiles')
      .update({
        nombre: datos.nombre.trim(),
        email: datos.email.trim().toLowerCase(),
        telefono: datos.telefono ?? null,
        ciudad: datos.ciudad ?? null,
        fecha_nacimiento: datos.fechaNacimiento ?? null,
        objetivo: datos.objetivo ?? null,
        altura_cm: datos.alturaCm ?? null,
        peso_kg: datos.pesoKg ?? null,
        foto_url: datos.fotoUrl ?? null,
        rol: datos.rol,
      })
      .eq('id', usuarioId);

    if (error) return { ok: false, mensaje: error.message };
    return { ok: true, mensaje: 'Perfil actualizado correctamente.' };
  }

  /**
   * Cambia la contraseña de un usuario.
   *
   * El administrador no conoce la contraseña; Supabase genera un enlace de
   * restablecimiento que el usuario recibe por correo.
   *
   * @param usuarioId Identificador del usuario.
   * @param email Correo al que enviar el enlace de restablecimiento.
   * @returns Resultado de la operación.
   */
  async cambiarContrasena(usuarioId: string, email: string): Promise<ResultadoGestionUsuario> {
    const { error } = await supabase.auth.resetPasswordForEmail(email);
    if (error) return { ok: false, mensaje: error.message };
    return {
      ok: true,
      mensaje: 'Se ha enviado un correo de restablecimiento de contraseña.',
    };
  }

  // ------------------------------------------------------------------
  // Consultas auxiliares
  // ------------------------------------------------------------------

  private async obtenerReservasDeUsuarios(ids: string[]): Promise<any[]> {
    if (ids.length === 0) return [];
    const { data, error } = await supabase
      .from('reservas_clase')
      .select('id, usuario_id, estado, sesion_id')
      .in('usuario_id', ids);

    if (error) return [];
    const reservas = (data ?? []) as Array<{ id: string; usuario_id: string; estado: string; sesion_id: string }>;

    const sesionIds = [...new Set(reservas.map((r) => r.sesion_id))];
    const sesiones = await this.obtenerSesiones(sesionIds);

    return reservas.map((r) => {
      const sesion = sesiones.find((s) => s.id === r.sesion_id);
      return {
        ...r,
        usuario_id: r.usuario_id,
        clase_nombre: sesion?.clase_nombre ?? '',
        clase_categoria: sesion?.clase_categoria ?? '',
        inicio: sesion?.inicio ?? null,
      };
    });
  }

  private async obtenerReservasDeUsuario(usuarioId: string): Promise<ClaseInscrita[]> {
    const { data, error } = await supabase
      .from('reservas_clase')
      .select('id, estado, sesion_id')
      .eq('usuario_id', usuarioId)
      .order('created_at', { ascending: false });

    if (error) return [];
    const reservas = (data ?? []) as Array<{ id: string; estado: string; sesion_id: string }>;
    const sesionIds = reservas.map((r) => r.sesion_id);
    const sesiones = await this.obtenerSesiones(sesionIds);

    return reservas.map((r) => {
      const sesion = sesiones.find((s) => s.id === r.sesion_id);
      return {
        id: r.id,
        nombre: sesion?.clase_nombre ?? '',
        categoria: sesion?.clase_categoria ?? '',
        inicio: sesion?.inicio ?? null,
        estado: r.estado,
      };
    });
  }

  private async obtenerSesiones(sesionIds: string[]): Promise<any[]> {
    if (sesionIds.length === 0) return [];
    const { data, error } = await supabase
      .from('sesiones_clase')
      .select('id, inicio, clase_id')
      .in('id', sesionIds);

    if (error) return [];
    const sesiones = (data ?? []) as Array<{ id: string; inicio: string; clase_id: string }>;
    const claseIds = [...new Set(sesiones.map((s) => s.clase_id))];
    const clases = await this.obtenerClases(claseIds);

    return sesiones.map((s) => {
      const clase = clases.find((c) => c.id === s.clase_id);
      return {
        id: s.id,
        inicio: s.inicio,
        clase_nombre: clase?.nombre ?? '',
        clase_categoria: clase?.categoria ?? '',
      };
    });
  }

  private async obtenerClases(claseIds: string[]): Promise<any[]> {
    if (claseIds.length === 0) return [];
    const { data, error } = await supabase
      .from('clases')
      .select('id, nombre, categoria')
      .in('id', claseIds);

    if (error) return [];
    return data ?? [];
  }

  private async obtenerPagos(usuarioId: string): Promise<PagoUsuario[]> {
    const { data, error } = await supabase
      .from('pagos')
      .select('id, importe, moneda, estado, metodo, created_at')
      .eq('usuario_id', usuarioId)
      .order('created_at', { ascending: false });

    if (error) return [];
    return (data ?? []).map((p) => ({
      id: p.id,
      importe: Number(p.importe),
      moneda: p.moneda,
      estado: p.estado,
      metodo: p.metodo,
      createdAt: p.created_at,
    }));
  }

  private aSuscripcion(perfil: FilaPerfil): SuscripcionUsuario | null {
    if (!perfil.plan_nombre && !perfil.estado_cuota) return null;
    return {
      id: '',
      plan: perfil.plan_nombre ?? '',
      estado: perfil.estado_cuota ?? 'pendiente',
      ciclo: '',
      precio: 0,
      fechaInicio: null,
      fechaFin: null,
      proximaRenovacion: null,
      estadoCuota: perfil.estado_cuota,
    };
  }
}
