import type { MensajeDTO, PreguntaDTO } from '@/dto';
import { ApiClient } from './ApiClient';

/** Datos que se envían para dar de alta una pregunta (CU021). */
export interface AltaPreguntaDTO {
  idCompetencia: number;
  idFactor: number;
  nombre: string;
  textoPregunta: string;
  descripcion: string;
  idOpcionRespuesta: number;
  items: { orden: number; descripcion: string; ponderacion: number }[];
}

/** Servicio de preguntas (consume PreguntaController: /api/preguntas). Singleton. CU020, CU021, CU023 y CU033. */
export class PreguntaService {
  private static instancia: PreguntaService | null = null;

  private constructor(private readonly api: ApiClient) {}

  static getInstancia(): PreguntaService {
    if (!PreguntaService.instancia) PreguntaService.instancia = new PreguntaService(ApiClient.getInstancia());
    return PreguntaService.instancia;
  }

  buscarPreguntas(idCompetencia?: number, idFactor?: number, nombre?: string): Promise<PreguntaDTO[]> {
    return this.api.get<PreguntaDTO[]>('/preguntas', { idCompetencia, idFactor, nombre });
  }

  altaPregunta(pregunta: AltaPreguntaDTO): Promise<PreguntaDTO> {
    return this.api.post<PreguntaDTO>('/preguntas', pregunta);
  }

  bajaPregunta(idPregunta: number): Promise<MensajeDTO> {
    return this.api.delete<MensajeDTO>(`/preguntas/${idPregunta}`);
  }

  generarPreguntaConIA(idCompetencia: number, idFactor: number): Promise<PreguntaDTO> {
    return this.api.post<PreguntaDTO>('/preguntas/generar-ia', undefined, { idCompetencia, idFactor });
  }
}
