import { Component } from '@angular/core';
import { ComponentFixture, TestBed } from '@angular/core/testing';

import { TituloAnimadoDirective } from './titulo-animado.directive';

/** Componente de prueba que aloja los títulos animados. */
@Component({
  standalone: true,
  imports: [TituloAnimadoDirective],
  template: `
    <h2 appTituloAnimado id="palabras">Hola mundo</h2>
    <h1 [lineasDestacadas]="[1]" appTituloAnimado id="pluma" modoTitulo="pluma">Entrena fuerte.<br />Vuelve mañana.</h1>
  `,
})
class AnfitrionTitulos {}

/** Pruebas de la directiva que divide los títulos en fragmentos animados. */
describe('TituloAnimadoDirective', () => {
  let fixture: ComponentFixture<AnfitrionTitulos>;
  let host: HTMLElement;

  beforeEach(async () => {
    // Configura el entorno de pruebas con el componente anfitrión.
    await TestBed.configureTestingModule({
      imports: [AnfitrionTitulos],
    }).compileComponents();

    // Crea el componente y renderiza la vista.
    fixture = TestBed.createComponent(AnfitrionTitulos);
    fixture.detectChanges();
    // Recupera el elemento raíz del componente.
    host = fixture.nativeElement as HTMLElement;
  });

  it('debe dividir el título en palabras con retrasos encadenados', () => {
    // Recupera el título animado por palabras.
    const titulo = host.querySelector<HTMLElement>('#palabras')!;
    // Recupera las palabras generadas.
    const palabras = titulo.querySelectorAll<HTMLElement>('.titulo-palabra');

    // Deben existir tantas palabras como en el texto original.
    expect(palabras).toHaveLength(2);
    // El texto completo queda expuesto a los lectores de pantalla.
    expect(titulo.getAttribute('aria-label')).toBe('Hola mundo');
    // Cada palabra respeta el retraso acumulado configurado.
    expect(palabras[0].style.getPropertyValue('--retraso')).toBe('120ms');
    expect(palabras[1].style.getPropertyValue('--retraso')).toBe('200ms');
    // Las palabras alternan su inclinación inicial.
    expect(palabras[0].style.getPropertyValue('--giro')).toBe('-2.5deg');
    expect(palabras[1].style.getPropertyValue('--giro')).toBe('2deg');
  });

  it('debe dividir el título de pluma en letras y conservar los saltos de línea', () => {
    // Recupera el título animado como lettering.
    const titulo = host.querySelector<HTMLElement>('#pluma')!;
    // Recupera las letras generadas.
    const letras = titulo.querySelectorAll<HTMLElement>('.letra-pluma');

    // Debe existir una letra por cada carácter de ambos versos, sin contar espacios.
    expect(letras).toHaveLength(('Entrena' + 'fuerte.' + 'Vuelve' + 'mañana.').length);
    // El salto de línea original se conserva dentro del título.
    expect(titulo.querySelectorAll('br')).toHaveLength(1);
    // El texto completo queda expuesto a los lectores de pantalla.
    expect(titulo.getAttribute('aria-label')).toBe('Entrena fuerte. Vuelve mañana.');
    // La primera letra empieza sin retraso.
    expect(letras[0].style.getPropertyValue('--retraso')).toBe('0ms');
  });

  it('debe aplicar el degradado solo a las letras de la línea indicada', () => {
    // Recupera el título animado como lettering.
    const titulo = host.querySelector<HTMLElement>('#pluma')!;
    // Recupera las letras con y sin degradado.
    const letrasGradiente = titulo.querySelectorAll('.letra-pluma.texto-gradiente');
    const letrasSolidas = titulo.querySelectorAll('.letra-pluma:not(.texto-gradiente)');

    // La primera línea se mantiene con el color de tinta.
    expect(letrasSolidas).toHaveLength('Entrenafuerte.'.length);
    // La segunda línea usa el degradado del acento.
    expect(letrasGradiente).toHaveLength('Vuelvemañana.'.length);
  });
});
