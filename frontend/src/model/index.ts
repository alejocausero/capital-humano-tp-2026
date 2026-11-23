/**
 * Entidades de catalogo tal como las devuelve /api/catalogos
 * (espejo de model.Competencia, model.Factor, model.OpcionRespuesta, model.ItemRespuesta y model.Empresa).
 */
export interface Competencia {
  idCompetencia: number;
  nombre: string;
}

export interface Factor {
  idFactor: number;
  nombre: string;
  competencia: Competencia;
}

export interface ItemRespuesta {
  orden: number;
  descripcion: string;
  ponderacion: number;
}

export interface OpcionRespuesta {
  idOpcion: number;
  nombre: string;
  descripcion: string;
  items: ItemRespuesta[];
}

export interface Empresa {
  idEmpresa: number;
  nombre: string;
}
