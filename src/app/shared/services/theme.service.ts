import { DOCUMENT } from '@angular/common';
import { effect, inject, Injectable, signal } from '@angular/core';

/**
 * Valores posibles del tema persistido en `localStorage`.
 */
type TemaPersistido = 'claro' | 'oscuro' | 'sistema';

/**
 * Estado compartido del tema de la aplicación.
 *
 * Al vivir en la raíz, el header, el footer y las páginas comparten el mismo
 * modo claro/oscuro sin duplicar señales en cada componente. Además sincroniza
 * la clase del tema con el elemento `<html>` para que el fondo, el color del
 * texto y el `color-scheme` nativo acompañen a toda la interfaz.
 *
 * El tema se resuelve con este orden de prioridad:
 * 1. Elección explícita del usuario guardada en `localStorage` (si existe).
 * 2. Preferencia del sistema (`prefers-color-scheme`).
 * 3. Modo claro por defecto.
 *
 * Cuando el usuario alterna el tema manualmente, su elección se guarda y se
 * respeta aunque el sistema cambie después. Mientras el usuario no elija nada,
 * el tema sigue la preferencia del sistema en tiempo real.
 *
 * @author Izan García
 * @version 2.0
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  /** Clave usada para persistir la elección del usuario en localStorage. */
  private static readonly TEMA_KEY = 'appgimnasio-tema';

  /** Estado interno del tema. `true` indica modo oscuro. */
  private readonly darkMode = signal(false);

  /** Documento del navegador, usado para aplicar el tema al elemento raíz. */
  private readonly document = inject(DOCUMENT);

  /** Señal de solo lectura que expone el estado actual del tema. */
  readonly isDarkMode = this.darkMode.asReadonly();

  /** Media query que detecta el modo oscuro del sistema (si el entorno lo soporta). */
  private readonly prefersDark =
    typeof window !== 'undefined' && typeof window.matchMedia === 'function'
      ? window.matchMedia('(prefers-color-scheme: dark)')
      : null;

  /** Meta etiqueta que controla el color de la barra del navegador (móvil). */
  private readonly themeColorMeta = this.document.querySelector<HTMLMetaElement>(
    'meta[name="theme-color"]',
  );

  constructor() {
    // 1. Resuelve el tema inicial: preferencia del usuario > sistema > claro.
    const temaGuardado = this.leerTemaGuardado();

    if (temaGuardado === 'oscuro') {
      this.darkMode.set(true);
    } else if (temaGuardado === 'claro') {
      this.darkMode.set(false);
    } else {
      // Sin elección del usuario: sigue la preferencia del sistema.
      this.darkMode.set(this.prefersDark?.matches ?? false);
    }

    // 2. Refleja cada cambio de tema en <html>, fuera de la encapsulación Angular.
    effect(() => {
      const dark = this.darkMode();
      const root = this.document.documentElement;

      root.classList.toggle('modo-oscuro', dark);
      root.classList.toggle('modo-claro', !dark);
      root.style.setProperty('color-scheme', dark ? 'dark' : 'light');

      // Actualiza el color de la barra del navegador en móvil.
      this.actualizarTemaColor(dark);
    });

    // 3. Escucha los cambios de preferencia del sistema solo si el usuario no
    //    ha elegido un tema explícito (mantiene su decisión por encima del SO).
    this.prefersDark?.addEventListener('change', (event) => {
      const temaGuardado = this.leerTemaGuardado();
      if (temaGuardado !== 'sistema' && temaGuardado !== null) {
        return; // El usuario ya eligió, no se sobrescribe con el sistema.
      }
      this.darkMode.set(event.matches);
    });
  }

  /**
   * Lee la elección de tema guardada en `localStorage`.
   *
   * @returns `'claro'`, `'oscuro'` o `null` cuando no hay elección previa.
   */
  private leerTemaGuardado(): TemaPersistido | null {
    try {
      const valor = localStorage.getItem(ThemeService.TEMA_KEY);
      if (valor === 'claro' || valor === 'oscuro') {
        return valor;
      }
      return null;
    } catch {
      // localStorage no disponible (modo incógnito, etc.): ignora y usa el sistema.
      return null;
    }
  }

  /**
   * Guarda la elección del usuario en `localStorage`.
   *
   * @param tema `'claro'`, `'oscuro'` o `'sistema'`.
   */
  private guardarTema(tema: TemaPersistido): void {
    try {
      localStorage.setItem(ThemeService.TEMA_KEY, tema);
    } catch {
      // localStorage no disponible: se ignora silenciosamente.
    }
  }

  /**
   * Actualiza el contenido de la meta etiqueta `theme-color` para que la barra
   * del navegador en móvil refleje el tema activo.
   *
   * @param dark `true` si el modo oscuro está activo.
   */
  private actualizarTemaColor(dark: boolean): void {
    if (!this.themeColorMeta) {
      return;
    }
    this.themeColorMeta.content = dark ? '#080c14' : '#f8fafc';
  }

  /**
   * Alterna entre el modo claro y el modo oscuro y guarda la elección del
   * usuario para respeta­rla en futuras sesiones.
   */
  toggle(): void {
    const siguiente = !this.darkMode();
    this.darkMode.set(siguiente);
    this.guardarTema(siguiente ? 'oscuro' : 'claro');
  }

  /**
   * Establece explícitamente el modo oscuro y guarda la elección del usuario.
   *
   * @param dark `true` para activar el modo oscuro, `false` para el claro.
   */
  setDarkMode(dark: boolean): void {
    this.darkMode.set(dark);
    this.guardarTema(dark ? 'oscuro' : 'claro');
  }

  /**
   * Vuelve a seguir la preferencia del sistema y borra la elección guardada.
   */
  usarSistema(): void {
    this.guardarTema('sistema');
    this.darkMode.set(this.prefersDark?.matches ?? false);
  }
}
