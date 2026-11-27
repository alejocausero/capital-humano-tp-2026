import type { PuestoDTO } from '@/dto';
import type { Competencia, Empresa, Factor, OpcionRespuesta } from '@/model';
import { ApiClient } from './ApiClient';

/** Servicio de catálogos (consume CatalogoController: /api/catalogos). Singleton. */
export class CatalogoService {
  private static instancia: CatalogoService | null = null;
  private readonly factoresPorCompetencia = new Map<number, Factor[]>();

  private constructor(private readonly api: ApiClient) {}

  static getInstancia(): CatalogoService {
    if (!CatalogoService.instancia) CatalogoService.instancia = new CatalogoService(ApiClient.getInstancia());
    return CatalogoService.instancia;
  }

  obtenerEmpresas(): Promise<Empresa[]> {
    return this.api.get<Empresa[]>('/catalogos/empresas');
  }

  obtenerPuestos(): Promise<PuestoDTO[]> {
    return this.api.get<PuestoDTO[]>('/catalogos/puestos');
  }

  obtenerCompetencias(): Promise<Competencia[]> {
    return this.api.get<Competencia[]>('/catalogos/competencias');
  }

  /** Factores de una competencia; se guardan en memoria para no repetir la consulta. */
  async obtenerFactoresPorCompetencia(idCompetencia: number): Promise<Factor[]> {
    const guardados = this.factoresPorCompetencia.get(idCompetencia);
    if (guardados) return guardados;
    const factores = await this.api.get<Factor[]>(`/catalogos/competencias/${idCompetencia}/factores`);
    this.factoresPorCompetencia.set(idCompetencia, factores);
    return factores;
  }

  obtenerOpcionesRespuesta(): Promise<OpcionRespuesta[]> {
    return this.api.get<OpcionRespuesta[]>('/catalogos/opciones-respuesta');
  }
}
