
-- =====================================================================
-- 11. Cierre de permisos heredados de PUBLIC en funciones internas
-- =====================================================================

-- Las funciones de trigger se invocan desde los triggers, no por RPC.
-- El privilegio por defecto de PUBLIC seguía permitiendo ejecutarlas.
revoke execute on function public.manejar_nuevo_usuario() from public, anon, authenticated;
revoke execute on function public.sincronizar_usuario_auth() from public, anon, authenticated;
revoke execute on function public.proteger_campos_perfil() from public, anon, authenticated;
revoke execute on function public.otorgar_puntos_visita() from public, anon, authenticated;
revoke execute on function public.manejar_pago_pagado() from public, anon, authenticated;
revoke execute on function public.sincronizar_usuario_pago() from public, anon, authenticated;
revoke execute on function public.actualizar_updated_at() from public, anon, authenticated;

-- La vista pública de sesiones necesita contar todas las reservas, incluidas
-- las de otros usuarios. Al ejecutarse con los privilegios de su propietario
-- puede hacerlo sin exponer la función de conteo a los anónimos.
alter view public.vista_sesiones_disponibles reset (security_invoker);

revoke execute on function public.plazas_ocupadas(uuid) from public, anon;
grant execute on function public.plazas_ocupadas(uuid) to authenticated;

comment on view public.vista_sesiones_disponibles is
  'Próximas sesiones con plazas ocupadas y libres. Se ejecuta como definer para poder contar reservas de todos los usuarios.';
