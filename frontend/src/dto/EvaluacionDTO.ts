/** Espejo de dto.EvaluacionDTO (evaluaciones de un puesto, CU028). */
export interface EvaluacionDTO {
  idEvaluacion: number;
  nroCandidato: number;
  apellidoCandidato: string;
  nombreCandidato: string;
  tipoDocumento: string;
  nroDocumento: string;
  estado: string;
  fechaFinalizacion: string | null;
}
