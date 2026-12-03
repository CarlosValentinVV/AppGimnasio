import { DOCUMENT } from '@angular/common';
import { effect, inject, Injectable, signal } from '@angular/core';

/**
 * Estado compartido del tema de la aplicación.
 *
 * Al vivir en la raíz, el header, el footer y las páginas comparten el mismo
 * modo claro/oscuro sin duplicar señales en cada componente. Además sincroniza
 * la clase del tema con el elemento `<html>` para que el fondo, el color del
 * texto y el `color-scheme` nativo acompañen a toda la interfaz.
 *
 * @author Izan García
 * @version 1.1
 */
@Injectable({ providedIn: 'root' })
export class ThemeService {
  /** Estado interno del tema. `true` indica modo oscuro. */
  private readonly darkMode = signal(false);

  /** Documento del navegador, usado para aplicar el tema al elemento raíz. */
  private readonly document = inject(DOCUMENT);

  /** Señal de solo lectura que expone el estado actual del tema. */
  readonly isDarkMode = this.darkMode.asReadonly();

  constructor() {
    // Refleja cada cambio de tema en <html>, fuera de la encapsulación Angular.
    effect(() => {
      const dark = this.darkMode();
      const root = this.document.documentElement;

      root.classList.toggle('modo-oscuro', dark);
      root.classList.toggle('modo-claro', !dark);
      root.style.setProperty('color-scheme', dark ? 'dark' : 'light');
    });
  }

  /**
   * Alterna entre el modo claro y el modo oscuro.
   */
  toggle(): void {
    // Invierte el valor actual del estado del tema.
    this.darkMode.update((dark) => !dark);
  }

  /**
   * Establece explícitamente el modo oscuro.
   *
   * @param dark `true` para activar el modo oscuro, `false` para el claro.
   */
  setDarkMode(dark: boolean): void {
    // Fija el estado del tema al valor indicado.
    this.darkMode.set(dark);
  }
}
