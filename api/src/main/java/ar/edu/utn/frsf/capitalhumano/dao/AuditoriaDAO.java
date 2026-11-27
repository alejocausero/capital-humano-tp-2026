package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.RegistroAuditoria;

import java.util.List;

/**
 * Interfaz DAO para persistir los registros de auditoria de las bajas del sistema.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see RegistroAuditoria
 */
public interface AuditoriaDAO {

    /**
     * Guarda un registro de auditoria.
     *
     * @param registro registro a guardar; recibe el identificador generado
     */
    void registrar(RegistroAuditoria registro);

    /**
     * Recupera los registros de auditoria de una entidad, del mas reciente al mas antiguo.
     *
     * @param entidad nombre de la entidad (por ejemplo "PREGUNTA")
     * @param idEntidad identificador de la entidad
     * @return registros encontrados
     */
    List<RegistroAuditoria> buscarPorEntidad(String entidad, String idEntidad);
}
