import { ChangeDetectionStrategy, Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

/**
 * Migas de pan: reflejan la jerarquía del sitio y permiten retroceder
 * fácilmente a niveles superiores. Cada nivel es un enlace activo excepto
 * la página actual, ubicada en la parte superior del contenido principal.
 *
 * Norma de usabilidad #11: Migas de pan.
 */
@Component({
  selector: 'app-breadcrumb',
  standalone: true,
  imports: [RouterLink],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <nav aria-label="Migas de pan" class="breadcrumb">
      <ol class="breadcrumb__lista">
        @for (item of items(); track item.label; let last = $last) {
          <li class="breadcrumb__item">
            @if (item.url && !last) {
              <a [routerLink]="item.url" class="breadcrumb__enlace">{{ item.label }}</a>
            } @else {
              <span class="breadcrumb__actual" aria-current="page">{{ item.label }}</span>
            }
            @if (!last) {
              <span class="breadcrumb__separador" aria-hidden="true">/</span>
            }
          </li>
        }
      </ol>
    </nav>
  `,
  styleUrl: './breadcrumb.css',
})
export class Breadcrumb {
  /** Items de la ruta: [{ label, url? }, ...]. El último sin url es la página actual. */
  readonly items = input.required<{ label: string; url?: string }[]>();
}
