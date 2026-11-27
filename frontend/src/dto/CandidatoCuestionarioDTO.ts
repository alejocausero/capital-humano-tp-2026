import type { PreguntaCuestionarioDTO } from './PreguntaCuestionarioDTO';

/** Espejo de dto.CandidatoCuestionarioDTO (estado del cuestionario del candidato, CU026). */
export interface CandidatoCuestionarioDTO {
  idEvaluacion: number;
  idCuestionario: number;
  nroCandidato: number;
  nombre: string;
  apellido: string;
  puesto: string;
  empresa: string;
  instrucciones: string;
  tiempoLimite: number;
  tiempoRestanteSegundos: number;
  bloqueActual: number;
  totalBloques: number;
  preguntas: PreguntaCuestionarioDTO[];
  estadoCuestionario: string;
  /** Solo viene en la respuesta de la autenticación; se envía en el encabezado X-Token-Cuestionario. */
  tokenSesion?: string;
}
