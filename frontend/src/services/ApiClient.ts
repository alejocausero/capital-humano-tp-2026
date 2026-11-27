import type { MensajeDTO } from '@/dto';
import { NegocioError } from './NegocioError';

type Params = Record<string, string | number | undefined | null>;
type Encabezados = Record<string, string>;

/**
 * Cliente HTTP unico de la aplicacion (patron Singleton, como los gestores del backend con getInstancia()).
 * Centraliza la URL base, la serializacion JSON y la traduccion de errores a NegocioError.
 */
export class ApiClient {
  private static instancia: ApiClient | null = null;
  private readonly baseUrl: string;

  private constructor(baseUrl: string) {
    this.baseUrl = baseUrl.replace(/\/$/, '');
  }

  /** Obtiene la instancia unica del cliente. */
  static getInstancia(): ApiClient {
    if (!ApiClient.instancia) {
      ApiClient.instancia = new ApiClient(process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api');
    }
    return ApiClient.instancia;
  }

  get<T>(ruta: string, params?: Params, encabezados?: Encabezados): Promise<T> {
    return this.enviar<T>('GET', ruta + this.query(params), undefined, encabezados);
  }

  post<T>(ruta: string, cuerpo?: unknown, params?: Params, encabezados?: Encabezados): Promise<T> {
    return this.enviar<T>('POST', ruta + this.query(params), cuerpo, encabezados);
  }

  put<T>(ruta: string, cuerpo?: unknown): Promise<T> {
    return this.enviar<T>('PUT', ruta, cuerpo);
  }

  delete<T>(ruta: string): Promise<T> {
    return this.enviar<T>('DELETE', ruta);
  }

  /** POST que devuelve un archivo binario (por ejemplo, el .xls de claves) junto con su nombre. */
  async postArchivo(ruta: string, cuerpo: unknown): Promise<{ archivo: Blob; nombre: string }> {
    const r = await this.fetchSeguro('POST', ruta, cuerpo);
    const m = /filename="?([^";]+)"?/.exec(r.headers.get('Content-Disposition') || '');
    return { archivo: await r.blob(), nombre: m ? m[1] : 'archivo' };
  }

  private async enviar<T>(metodo: string, ruta: string, cuerpo?: unknown, encabezados?: Encabezados): Promise<T> {
    const r = await this.fetchSeguro(metodo, ruta, cuerpo, encabezados);
    const tipo = r.headers.get('Content-Type') || '';
    return (tipo.includes('application/json') ? r.json() : undefined) as Promise<T>;
  }

  private async fetchSeguro(metodo: string, ruta: string, cuerpo?: unknown, encabezados?: Encabezados): Promise<Response> {
    let r: Response;
    try {
      r = await fetch(this.baseUrl + ruta, {
        method: metodo,
        headers: { 'Content-Type': 'application/json', ...encabezados },
        body: cuerpo === undefined ? undefined : JSON.stringify(cuerpo),
      });
    } catch {
      throw new NegocioError('No se pudo conectar con el servidor. Verifique que la API esté en ejecución.', 0);
    }
    if (!r.ok) {
      let mensaje = `Ocurrió un error inesperado (${r.status}).`;
      try {
        const error = (await r.json()) as MensajeDTO;
        if (error.mensaje) mensaje = error.mensaje;
      } catch {
        /* respuesta sin cuerpo JSON */
      }
      throw new NegocioError(mensaje, r.status);
    }
    return r;
  }

  private query(params?: Params): string {
    if (!params) return '';
    const q = new URLSearchParams();
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && v !== '') q.set(k, String(v));
    });
    const s = q.toString();
    return s ? `?${s}` : '';
  }
}
