package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.Candidato;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import java.util.List;

/**
 * Interfaz de acceso a datos para la entidad {@link Evaluacion}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Evaluacion
 * @see DAOFactory
 */
public interface EvaluacionDAO {

    /**
     * Busca una evaluacion por su identificador unico, cargando candidato, puesto,
     * empresa y cuestionario asociado.
     *
     * @param id identificador numerico de la evaluacion
     * @return instancia de {@link Evaluacion} o {@code null} si no existe
     */
    Evaluacion buscarPorId(int id);

    /**
     * Busca todas las evaluaciones asociadas a un candidato.
     *
     * @param c instancia de {@link Candidato}
     * @return lista de {@link Evaluacion} del candidato
     */
    List<Evaluacion> buscarPorCandidato(Candidato c);

    /**
     * Busca todas las evaluaciones registradas para un puesto determinado.
     *
     * @param p instancia de {@link Puesto}
     * @return lista de {@link Evaluacion} del puesto
     */
    List<Evaluacion> buscarPorPuesto(Puesto p);

    /**
     * Busca las evaluaciones en estado Completo registradas para un puesto determinado.
     *
     * @param p instancia de {@link Puesto}
     * @return lista de {@link Evaluacion} completas del puesto
     */
    List<Evaluacion> buscarCompletasPorPuesto(Puesto p);

    /**
     * Persiste una nueva evaluacion en la base de datos.
     *
     * @param e instancia de {@link Evaluacion} a guardar
     */
    void guardar(Evaluacion e);

    /**
     * Actualiza el estado y fecha de finalizacion de una evaluacion existente.
     *
     * @param e instancia de {@link Evaluacion} a actualizar
     */
    void actualizar(Evaluacion e);
}