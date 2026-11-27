import type { CandidatoCuestionarioDTO, CandidatoGestionDTO, ItemRespuestaDTO, MensajeDTO } from '@/dto';
import { ApiClient } from './ApiClient';

/** Servicio de evaluaciones y cuestionarios (consume EvaluacionController: /api/evaluaciones). Singleton. CU025 y CU026. */
export class EvaluacionService {
  private static instancia: EvaluacionService | null = null;
  /** Token de sesión del candidato autenticado (CU026). Se envía en cada pedido sobre su cuestionario. */
  private tokenSesion: string | null = null;

  private constructor(private readonly api: ApiClient) {}

  static getInstancia(): EvaluacionService {
    if (!EvaluacionService.instancia) EvaluacionService.instancia = new EvaluacionService(ApiClient.getInstancia());
    return EvaluacionService.instancia;
  }

  /* ---------- CU025: Evaluar a candidatos ---------- */

  buscarCandidatos(apellido?: string, nombre?: string, nroCandidato?: number): Promise<CandidatoGestionDTO[]> {
    return this.api.get<CandidatoGestionDTO[]>('/evaluaciones/candidatos', { apellido, nombre, nroCandidato });
  }

  validarCompetenciasEvaluables(codigoPuesto: string): Promise<MensajeDTO> {
    return this.api.get<MensajeDTO>(`/evaluaciones/validar-puesto/${encodeURIComponent(codigoPuesto)}`);
  }

  iniciarEvaluacion(nrosCandidatos: number[], codigoPuesto: string, idEmpresa: number): Promise<CandidatoGestionDTO[]> {
    return this.api.post<CandidatoGestionDTO[]>('/evaluaciones/iniciar', { nrosCandidatos, codigoPuesto, idEmpresa });
  }

  exportarCandidatosExcel(candidatos: CandidatoGestionDTO[], nombreFuncion: string): Promise<{ archivo: Blob; nombre: string }> {
    return this.api.postArchivo('/evaluaciones/exportar-excel', { candidatos, nombreFuncion });
  }

  /* ---------- CU026: Completar cuestionario ---------- */

  async autenticarCandidato(tipoDocumento: string, nroDocumento: string, clave: string): Promise<CandidatoCuestionarioDTO> {
    const dto = await this.api.post<CandidatoCuestionarioDTO>('/evaluaciones/cuestionario/autenticar', { tipoDocumento, nroDocumento, clave });
    this.tokenSesion = dto.tokenSesion ?? null;
    return dto;
  }

  aceptarInstrucciones(idEvaluacion: number): Promise<CandidatoCuestionarioDTO> {
    return this.api.post<CandidatoCuestionarioDTO>(`/evaluaciones/${idEvaluacion}/cuestionario/aceptar-instrucciones`,
      undefined, undefined, this.encabezadoSesion());
  }

  responderBloque(idEvaluacion: number, bloque: number, respuestas: ItemRespuestaDTO[]): Promise<CandidatoCuestionarioDTO> {
    return this.api.post<CandidatoCuestionarioDTO>(`/evaluaciones/${idEvaluacion}/cuestionario/responder-bloque`,
      { bloque, respuestas }, undefined, this.encabezadoSesion());
  }

  /** Olvida la sesión del candidato (al salir del cuestionario). */
  cerrarSesionCandidato(): void {
    this.tokenSesion = null;
  }

  private encabezadoSesion(): Record<string, string> {
    return this.tokenSesion ? { 'X-Token-Cuestionario': this.tokenSesion } : {};
  }
}
