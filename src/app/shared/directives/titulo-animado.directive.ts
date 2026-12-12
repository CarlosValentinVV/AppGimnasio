import { Directive, ElementRef, inject, Input, OnInit } from '@angular/core';

/**
 * Modo de animación de un título.
 *
 * - `palabras`: cada palabra aparece desenfocada, girada y desplazada.
 * - `pluma`: cada letra se revela como si se escribiera con una pluma.
 */
export type ModoTituloAnimado = 'palabras' | 'pluma';

/** Retraso inicial antes de animar la primera palabra, en milisegundos. */
const RETRASO_PALABRA_INICIAL = 120;

/** Retraso entre palabras consecutivas en modo `palabras`, en milisegundos. */
const RETRASO_PALABRA = 80;

/** Retraso entre letras consecutivas en modo `pluma`, en milisegundos. */
const RETRASO_LETRA = 55;

/** Pausa extra al comenzar una nueva línea en modo `pluma`, en milisegundos. */
const PAUSA_LINEA = 260;

/** Giros alternos que aportan un toque orgánico a las palabras animadas. */
const GIROS_PALABRA = ['-2.5deg', '2deg', '-1.5deg', '2.5deg'] as const;

/**
 * Divide el texto de un título en palabras o letras animadas.
 *
 * La directiva conserva los saltos de línea (`<br>`) del contenido original,
 * añade un `aria-label` con el texto completo y oculta a los lectores de
 * pantalla los fragmentos generados. El retraso de cada fragmento se expone en
 * la variable CSS `--retraso` para que las animaciones se encadenen.
 *
 * @author Carlos Valentin Santamaria
 * @version 1.0
 */
@Directive({
  // Se aplica a cualquier título mediante el atributo `appTituloAnimado`.
  selector: '[appTituloAnimado]',
  // Directiva independiente, sin necesidad de declararla en un módulo.
  standalone: true,
})
export class TituloAnimadoDirective implements OnInit {
  /** Modo de animación del título. Por defecto anima palabra a palabra. */
  @Input() modoTitulo: ModoTituloAnimado = 'palabras';

  /** Índices de las líneas que se pintan con la clase de acento. */
  @Input() lineasDestacadas: readonly number[] = [];

  /** Clase CSS aplicada a las palabras o letras de las líneas destacadas. */
  @Input() claseDestacada = 'texto-gradiente';

  /** Elemento del título sobre el que se genera el contenido animado. */
  private readonly host = inject<ElementRef<HTMLElement>>(ElementRef);

  /**
   * Sustituye el texto del título por los fragmentos animados.
   */
  ngOnInit(): void {
    // Recupera las líneas de texto del contenido original.
    const lineas = this.extraerLineas();
    // Si no hay texto, no hay nada que animar.
    if (lineas.length === 0) return;

    // Guarda la referencia al elemento del título.
    const host = this.host.nativeElement;
    // Expone el texto completo a los lectores de pantalla.
    host.setAttribute('aria-label', lineas.join(' '));
    // Marca el título para que los estilos globales lo reconozcan.
    host.classList.add('titulo-animado', `titulo-animado--${this.modoTitulo}`);
    // Elimina el contenido estático antes de insertar los fragmentos.
    host.textContent = '';

    // Inicia el contador de retrasos según el modo de animación.
    let retraso = this.modoTitulo === 'pluma' ? 0 : RETRASO_PALABRA_INICIAL;
    // Cuenta las palabras para alternar su inclinación en modo palabras.
    let indicePalabra = 0;

    // Recorre cada línea del título.
    lineas.forEach((linea, indiceLinea) => {
      // Añade un salto de línea entre las líneas originales.
      if (indiceLinea > 0) {
        host.appendChild(document.createElement('br'));
        // En modo pluma, deja una pausa antes de empezar la nueva línea.
        retraso += PAUSA_LINEA;
      }

      // Indica si la línea debe usar la clase de acento.
      const destacada = this.lineasDestacadas.includes(indiceLinea);

      // Recorre cada palabra de la línea.
      linea
        .split(/\s+/)
        .filter(Boolean)
        .forEach((texto) => {
          // Crea el contenedor de la palabra.
          const palabra = document.createElement('span');
          // Oculta la palabra generada a los lectores de pantalla.
          palabra.setAttribute('aria-hidden', 'true');

          // En modo pluma, divide la palabra en letras animadas.
          if (this.modoTitulo === 'pluma') {
            // Aplica el estilo del contenedor de palabras de pluma.
            palabra.className = 'palabra-pluma';

            // Recorre cada letra de la palabra.
            Array.from(texto).forEach((caracter) => {
              // Crea el elemento de la letra.
              const letra = document.createElement('span');
              // Aplica el estilo de letra de pluma.
              letra.className = 'letra-pluma';
              // Pinta la letra con el acento si la línea lo requiere.
              if (destacada && this.claseDestacada) letra.classList.add(this.claseDestacada);
              // Escribe la letra y su retraso de animación.
              letra.textContent = caracter;
              letra.style.setProperty('--retraso', `${retraso}ms`);
              // Añade la letra a la palabra.
              palabra.appendChild(letra);
              // Avanza el contador para la siguiente letra.
              retraso += RETRASO_LETRA;
            });

            // Añade una pequeña pausa adicional entre palabras.
            retraso += RETRASO_LETRA * 2;
          } else {
            // En modo palabras, el contenedor ya es la unidad animada.
            palabra.className = 'titulo-palabra';
            // Aplica el acento a la palabra completa si corresponde.
            if (destacada && this.claseDestacada) palabra.classList.add(this.claseDestacada);
            // Escribe la palabra y su retraso de animación.
            palabra.textContent = texto;
            palabra.style.setProperty('--retraso', `${retraso}ms`);
            // Alterna la inclinación inicial para que cada palabra gire distinto.
            palabra.style.setProperty('--giro', GIROS_PALABRA[indicePalabra % GIROS_PALABRA.length]);
            // Avanza el contador para la siguiente palabra.
            retraso += RETRASO_PALABRA;
            indicePalabra++;
          }

          // Añade la palabra al título.
          host.appendChild(palabra);
        });
    });
  }

  /**
   * Extrae las líneas de texto del contenido original del título.
   *
   * Los elementos `<br>` separan líneas y el resto de nodos se concatena
   * normalizando los espacios en blanco.
   */
  private extraerLineas(): string[] {
    // Recupera el elemento del título.
    const host = this.host.nativeElement;
    // Inicializa la lista de líneas extraídas.
    const lineas: string[] = [];
    // Acumula el texto de la línea que se está leyendo.
    let actual = '';

    // Recorre los nodos hijos del título.
    host.childNodes.forEach((nodo) => {
      // Detecta los saltos de línea explícitos.
      if (nodo.nodeType === Node.ELEMENT_NODE && (nodo as HTMLElement).tagName === 'BR') {
        lineas.push(actual);
        actual = '';
      } else {
        actual += nodo.textContent ?? '';
      }
    });

    // Añade la última línea acumulada.
    lineas.push(actual);

    // Normaliza los espacios y descarta las líneas vacías.
    return lineas.map((linea) => linea.replace(/\s+/g, ' ').trim()).filter(Boolean);
  }
}
