/** Espejo de dto.CandidatoGestionDTO (busqueda de candidatos y claves generadas en CU025). */
export interface CandidatoGestionDTO {
  nroCandidato: number;
  apellido: string;
  nombre: string;
  tipoDocumento: string;
  nroDocumento: string;
  email: string;
  estadoCuestionario: string | null;
  claveIngreso: string | null;
}
