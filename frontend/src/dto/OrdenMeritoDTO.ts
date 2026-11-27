import type { OrdenMeritoItemDTO } from './OrdenMeritoItemDTO';

/** Espejo de dto.OrdenMeritoDTO (resultado de emitir el orden de merito, CU028). */
export interface OrdenMeritoDTO {
  idOrden: number;
  fechaEmision: string;
  horaEmision: string;
  emisor: string;
  codigoPuesto: string;
  puesto: string;
  empresa: string;
  aprobados: OrdenMeritoItemDTO[];
  noAlcanzaron: OrdenMeritoItemDTO[];
  restoPorEstado: OrdenMeritoItemDTO[];
}
