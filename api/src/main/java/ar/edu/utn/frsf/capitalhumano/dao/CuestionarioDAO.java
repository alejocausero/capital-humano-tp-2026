package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.Cuestionario;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;

/**
 * Interfaz de acceso a datos para la entidad {@link Cuestionario}, sus preguntas asignadas
 * y las respuestas completadas por el candidato.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Cuestionario
 * @see Evaluacion
 * @see DAOFactory
 */
public interface CuestionarioDAO {

    /**
     * Busca un cuestionario por su identificador unico.
     *
     * @param id identificador numerico del cuestionario
     * @return instancia de {@link Cuestionario} o {@code null} si no existe
     */
    Cuestionario buscarPorId(int id);

    /**
     * Busca el cuestionario asociado a una evaluacion especifica.
     *
     * @param e instancia de {@link Evaluacion}
     * @return instancia de {@link Cuestionario} o {@code null} si no existe
     */
    Cuestionario buscarPorEvaluacion(Evaluacion e);

    /**
     * Persiste un nuevo cuestionario vinculado a una evaluacion.
     *
     * @param c instancia de {@link Cuestionario} a guardar
     * @param idEvaluacion identificador de la evaluacion padre
     */
    void guardar(Cuestionario c, int idEvaluacion);

    /**
     * Actualiza el estado, marcas temporales, preguntas asignadas y respuestas de un cuestionario.
     *
     * @param c instancia de {@link Cuestionario} a actualizar
     */
    void actualizar(Cuestionario c);

    /**
     * Registra el hash del token de sesion emitido al autenticar al candidato (CU026).
     * Reemplaza al anterior, de modo que solo la ultima sesion abierta puede responder.
     *
     * @param idCuestionario identificador del cuestionario
     * @param hashTokenSesion hash SHA-256 (hexadecimal) del token de sesion
     */
    void actualizarTokenSesion(int idCuestionario, String hashTokenSesion);
}