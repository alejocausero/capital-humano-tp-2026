import type { ChangeEvent } from 'react';
import { NegocioError } from '@/services/NegocioError';
import type { Mensaje } from './Feedback';

/** Convierte cualquier error en un mensaje para mostrar. */
export const aMensaje = (e: unknown): Mensaje => ({
  t: 'err',
  m: e instanceof NegocioError || e instanceof Error ? e.message : 'Ocurrió un error inesperado.',
});

/** Handler de input que guarda el texto siempre en mayúsculas (requerimiento especial del enunciado). */
export const enMayusculas = (set: (v: string) => void) => (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) =>
  set(e.target.value.toUpperCase());

export const porNombre = <T extends { nombre: string }>(a: T, b: T) => a.nombre.localeCompare(b.nombre);

export const mmss = (ms: number) => {
  const t = Math.max(0, Math.ceil(ms / 1000));
  return `${String(Math.floor(t / 60)).padStart(2, '0')}:${String(t % 60).padStart(2, '0')}`;
};

/** Mensajes de validación de campos tomados de los wireframes. */
export const VALIDACION = {
  sinSeleccion: 'No se ha seleccionado nada en este campo',
  vacio: 'No se ha completado este campo',
  largo: 'Este campo excede su longitud máxima',
};
