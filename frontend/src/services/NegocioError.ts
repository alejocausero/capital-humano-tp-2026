/**
 * Error de negocio informado por la API (equivalente en el frontend a exception.NegocioException).
 * El mensaje es el que devuelve GlobalExceptionHandler en MensajeDTO.mensaje.
 */
export class NegocioError extends Error {
  readonly estado: number;

  constructor(mensaje: string, estado: number) {
    super(mensaje);
    this.name = 'NegocioError';
    this.estado = estado;
  }
}
