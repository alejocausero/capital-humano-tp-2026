/** Espejo de dto.OrdenMeritoItemDTO (fila del listado de orden de merito, CU028). */
export interface OrdenMeritoItemDTO {
  posicion: number | null;
  nroCandidato: number;
  tipoDocumento: string;
  nroDocumento: string;
  apellido: string;
  nombre: string;
  estado: string;
  puntajeTotal: number | null;
  fechaInicio: string | null;
  fechaFin: string | null;
  ultimoIngreso: string | null;
  cantidadAccesos: number;
}
