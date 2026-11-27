import type { ItemRespuestaDTO } from './ItemRespuestaDTO';

/** Espejo de dto.PreguntaCuestionarioDTO (pregunta de un bloque del cuestionario, CU026). */
export interface PreguntaCuestionarioDTO {
  idPregunta: number;
  ordenPregunta: number;
  bloque: number;
  textoPregunta: string;
  opciones: ItemRespuestaDTO[];
}
