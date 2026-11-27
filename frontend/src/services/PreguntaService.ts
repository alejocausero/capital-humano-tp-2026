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

/** Datos que se envían para modificar una pregunta (CU022). La competencia y el factor no se modifican. */
export type ModificarPreguntaDTO = Omit<AltaPreguntaDTO, 'idCompetencia' | 'idFactor'>;

/** Servicio de preguntas (consume PreguntaController: /api/preguntas). Singleton. CU020 a CU023 y CU033. */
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

  obtenerPregunta(idPregunta: number): Promise<PreguntaDTO> {
    return this.api.get<PreguntaDTO>(`/preguntas/${idPregunta}`);
  }

  modificarPregunta(idPregunta: number, pregunta: ModificarPreguntaDTO): Promise<MensajeDTO> {
    return this.api.put<MensajeDTO>(`/preguntas/${idPregunta}`, pregunta);
  }

  bajaPregunta(idPregunta: number): Promise<MensajeDTO> {
    return this.api.delete<MensajeDTO>(`/preguntas/${idPregunta}`);
  }

  generarPreguntaConIA(idCompetencia: number, idFactor: number): Promise<PreguntaDTO> {
    return this.api.post<PreguntaDTO>('/preguntas/generar-ia', undefined, { idCompetencia, idFactor });
  }
}
