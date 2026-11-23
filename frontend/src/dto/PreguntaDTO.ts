import type { ItemRespuestaDTO } from './ItemRespuestaDTO';

/** Espejo de dto.PreguntaDTO (CU020, CU021, CU033). */
export interface PreguntaDTO {
  idPregunta: number;
  nombre: string;
  textoPregunta: string;
  descripcion?: string | null;
  idCompetencia: number;
  competencia?: string;
  idFactor: number;
  factor?: string;
  idOpcionRespuesta: number;
  opcionRespuesta?: string;
  items: ItemRespuestaDTO[];
}
