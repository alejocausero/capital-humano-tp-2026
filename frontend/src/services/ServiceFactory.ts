import { CatalogoService } from './CatalogoService';
import { EvaluacionService } from './EvaluacionService';
import { OrdenMeritoService } from './OrdenMeritoService';
import { PreguntaService } from './PreguntaService';

/**
 * Fábrica de servicios del frontend (patrón Factory, equivalente a dao.DAOFactory del backend).
 * Las pantallas piden los servicios acá y no conocen cómo se construyen ni a qué URL llaman.
 */
export const ServiceFactory = {
  getCatalogoService: (): CatalogoService => CatalogoService.getInstancia(),
  getPreguntaService: (): PreguntaService => PreguntaService.getInstancia(),
  getEvaluacionService: (): EvaluacionService => EvaluacionService.getInstancia(),
  getOrdenMeritoService: (): OrdenMeritoService => OrdenMeritoService.getInstancia(),
};
