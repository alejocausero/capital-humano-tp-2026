import type { CaracteristicaPuestoDTO } from './CaracteristicaPuestoDTO';

/** Espejo de dto.PuestoDTO (CU025, CU028). */
export interface PuestoDTO {
  codigo: string;
  nombre: string;
  descripcion: string;
  idEmpresa: number;
  empresa: string;
  cantidadCandidatos: number;
  evaluacionesCompletas: number;
  competencias: CaracteristicaPuestoDTO[];
}
