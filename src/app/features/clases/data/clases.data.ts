import type { ClaseGym } from '../models/clase.models';

/**
 * Catálogo de clases dirigidas del gimnasio.
 *
 * Datos estáticos usados por el buscador de clases para filtrar y mostrar
 * la oferta disponible.
 *
 * @author Todo el equipo
 * @version 1.0
 */
export const CLASES_DATA: ClaseGym[] = [
  {
    id: '1',
    nombre: 'Cross Training & Fuerza',
    categoria: 'fuerza',
    duracion: '50 min',
    intensidad: 'Alta',
    entrenador: 'Carlos Ruiz',
    etiqueta: 'Más Popular',
    horario: 'Lun, Mié, Vie · 18:00',
    plazas: 6,
    descripcion:
      'Desarrolla fuerza bruta, resistencia muscular y quema de grasa con circuitos metabólicos intensos.',
  },
  {
    id: '2',
    nombre: 'Power Indoor Cycling',
    categoria: 'cardio',
    duracion: '45 min',
    intensidad: 'Alta',
    entrenador: 'Elena Gómez',
    etiqueta: 'Alta Quema',
    horario: 'Mar, Jue · 19:00',
    plazas: 12,
    descripcion:
      'Sesión de ciclismo indoor con ritmo cardiaco optimizado, iluminación inmersiva y música motivadora.',
  },
  {
    id: '3',
    nombre: 'Vinyasa Yoga & Mobility',
    categoria: 'mente',
    duracion: '60 min',
    intensidad: 'Media',
    entrenador: 'Sofía Martínez',
    etiqueta: 'Recuperación',
    horario: 'Lun, Mié · 09:00',
    plazas: 8,
    descripcion:
      'Mejora tu flexibilidad, movilidad articular, higiene postural y elimina el estrés diario.',
  },
  {
    id: '4',
    nombre: 'Boxing Conditioning',
    categoria: 'cardio',
    duracion: '55 min',
    intensidad: 'Muy Alta',
    entrenador: 'David Navarro',
    etiqueta: 'Combate',
    horario: 'Mar, Jue · 20:00',
    plazas: 4,
    descripcion:
      'Aprende golpeo técnico sobre saco combinado con ejercicios de agilidad y fuerza explosiva.',
  },
  {
    id: '5',
    nombre: 'Pilates Core & Spine',
    categoria: 'mente',
    duracion: '50 min',
    intensidad: 'Media',
    entrenador: 'Lucía Torres',
    etiqueta: 'Postura',
    horario: 'Mar, Jue · 10:00',
    plazas: 10,
    descripcion:
      'Refuerza tu faja abdominal, suelo pélvico y estabilizadores espinales para un cuerpo funcional.',
  },
  {
    id: '6',
    nombre: 'HIIT Tabata Surge',
    categoria: 'cardio',
    duracion: '40 min',
    intensidad: 'Muy Alta',
    entrenador: 'Alex Rodríguez',
    etiqueta: 'Express',
    horario: 'Lun a Vie · 14:00',
    plazas: 5,
    descripcion:
      'Intervalos explosivos de alta intensidad para acelerar tu consumo de oxígeno metabólico.',
  },
  {
    id: '7',
    nombre: 'Halterofilia Técnica',
    categoria: 'fuerza',
    duracion: '60 min',
    intensidad: 'Alta',
    entrenador: 'Carlos Ruiz',
    etiqueta: 'Técnica',
    horario: 'Sáb · 10:30',
    plazas: 3,
    descripcion:
      'Aprende y perfecciona los movimientos olímpicos con énfasis en técnica, seguridad y progresión.',
  },
  {
    id: '8',
    nombre: 'Stretching & Relax',
    categoria: 'mente',
    duracion: '45 min',
    intensidad: 'Baja',
    entrenador: 'Sofía Martínez',
    etiqueta: 'Relax',
    horario: 'Vie · 20:30',
    plazas: 14,
    descripcion:
      'Sesión suave de estiramientos guiados y respiración para soltar tensiones y mejorar la recuperación.',
  },
  {
    id: '9',
    nombre: 'Funcional Full Body',
    categoria: 'fuerza',
    duracion: '50 min',
    intensidad: 'Media',
    entrenador: 'Marta Díaz',
    etiqueta: 'Full Body',
    horario: 'Lun, Mié · 07:30',
    plazas: 9,
    descripcion:
      'Entrenamiento funcional que trabaja todo el cuerpo con movimientos naturales y material variado.',
  },
];
