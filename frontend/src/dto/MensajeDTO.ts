/** Espejo de dto.MensajeDTO (respuesta de confirmacion o de error de negocio). */
export interface MensajeDTO {
  timestamp: string;
  estado: number;
  valido: boolean;
  mensaje: string;
}
