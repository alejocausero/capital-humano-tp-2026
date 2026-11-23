import type { EvaluacionDTO, OrdenMeritoDTO, PuestoDTO } from '@/dto';
import { ApiClient } from './ApiClient';

/** Servicio de orden de mérito (consume OrdenMeritoController: /api/orden-merito). Singleton. CU028. */
export class OrdenMeritoService {
  private static instancia: OrdenMeritoService | null = null;

  private constructor(private readonly api: ApiClient) {}

  static getInstancia(): OrdenMeritoService {
    if (!OrdenMeritoService.instancia) OrdenMeritoService.instancia = new OrdenMeritoService(ApiClient.getInstancia());
    return OrdenMeritoService.instancia;
  }

  buscarPuestosConEvaluaciones(codigo?: string, nombre?: string, idEmpresa?: number): Promise<PuestoDTO[]> {
    return this.api.get<PuestoDTO[]>('/orden-merito/puestos', { codigo, nombre, idEmpresa });
  }

  obtenerEvaluacionesDePuesto(codigoPuesto: string): Promise<EvaluacionDTO[]> {
    return this.api.get<EvaluacionDTO[]>(`/orden-merito/puestos/${encodeURIComponent(codigoPuesto)}/evaluaciones`);
  }

  /** idsEvaluaciones vacío equivale a la opción TODAS. */
  emitirOrdenMerito(codigoPuesto: string, idsEvaluaciones: number[], emisor: string): Promise<OrdenMeritoDTO> {
    return this.api.post<OrdenMeritoDTO>('/orden-merito/emitir', { codigoPuesto, idsEvaluaciones, emisor });
  }
}
