package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.OrdenMerito;

/**
 * Interfaz de acceso a datos para la persistencia inmutable de {@link OrdenMerito}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see OrdenMerito
 * @see DAOFactory
 */
public interface OrdenMeritoDAO {

    /**
     * Persiste un nuevo orden de merito junto con el detalle de las evaluaciones incluidas.
     *
     * @param o instancia de {@link OrdenMerito} a guardar
     */
    void guardar(OrdenMerito o);
}