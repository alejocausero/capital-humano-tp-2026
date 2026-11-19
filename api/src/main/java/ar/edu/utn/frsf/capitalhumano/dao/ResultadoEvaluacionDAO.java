package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.ResultadoEvaluacion;

/**
 * Interfaz de acceso a datos para la persistencia de {@link ResultadoEvaluacion}
 * y su desglose por competencia.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see ResultadoEvaluacion
 * @see DAOFactory
 */
public interface ResultadoEvaluacionDAO {

    /**
     * Guarda o actualiza el resultado consolidado de una evaluacion y sus competencias.
     *
     * @param r instancia de {@link ResultadoEvaluacion} a persistir
     */
    void guardar(ResultadoEvaluacion r);

    /**
     * Busca el resultado persistido correspondiente a una evaluacion.
     *
     * @param idEvaluacion identificador de la evaluacion
     * @return instancia de {@link ResultadoEvaluacion} o {@code null} si aun no fue calculada
     */
    ResultadoEvaluacion buscarPorEvaluacion(int idEvaluacion);
}