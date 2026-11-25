package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.Pregunta;
import java.util.List;

/**
 * Interfaz de acceso a datos para la entidad {@link Pregunta} y sus ponderaciones por item.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Pregunta
 * @see DAOFactory
 */
public interface PreguntaDAO {

    /**
     * Busca una pregunta activa por su identificador unico, cargando su factor,
     * competencia y opciones con sus ponderaciones especificas.
     *
     * @param id identificador numerico de la pregunta
     * @return instancia de {@link Pregunta} o {@code null} si no existe
     */
    Pregunta buscarPorId(int id);

    /**
     * Busca preguntas activas filtrando por competencia, factor y coincidencia parcial en el nombre.
     *
     * @param competencia competencia a filtrar (puede ser {@code null})
     * @param factor factor a filtrar (puede ser {@code null})
     * @param nombre texto parcial contenido en el nombre de la pregunta (puede ser {@code null})
     * @return lista de {@link Pregunta} coincidentes
     */
    List<Pregunta> buscarPorCriterios(Competencia competencia, Factor factor, String nombre);

    /**
     * Verifica si ya existe una pregunta activa con el mismo nombre o el mismo texto
     * dentro de la combinacion de competencia y factor indicada.
     *
     * @param competencia competencia evaluada
     * @param factor factor evaluado
     * @param nombre nombre propuesto para la pregunta
     * @param textoPregunta enunciado propuesto para la pregunta
     * @return {@code true} si existe duplicado por nombre o texto; {@code false} en caso contrario
     */
    boolean existeDuplicada(Competencia competencia, Factor factor, String nombre, String textoPregunta);

    /**
     * Verifica si otra pregunta activa del mismo factor ya usa el nombre indicado (CU022).
     *
     * @param factor factor de la pregunta (determina tambien la competencia)
     * @param nombre nombre propuesto
     * @param idExcluida identificador de la pregunta que se modifica, que no cuenta como duplicado
     * @return {@code true} si otra pregunta del factor tiene ese nombre
     */
    boolean existeNombreEnFactor(Factor factor, String nombre, int idExcluida);

    /**
     * Verifica si otra pregunta activa del mismo factor ya usa el texto indicado (CU022).
     *
     * @param factor factor de la pregunta (determina tambien la competencia)
     * @param textoPregunta texto propuesto
     * @param idExcluida identificador de la pregunta que se modifica, que no cuenta como duplicado
     * @return {@code true} si otra pregunta del factor tiene ese texto
     */
    boolean existeTextoEnFactor(Factor factor, String textoPregunta, int idExcluida);

    /**
     * Cuenta la cantidad de preguntas activas asociadas a un factor especifico.
     *
     * @param idFactor identificador del factor
     * @return cantidad de preguntas activas del factor
     */
    int contarPorFactor(int idFactor);

    /**
     * Persiste una nueva pregunta junto con las ponderaciones de sus items de respuesta.
     *
     * @param p instancia de {@link Pregunta} a guardar
     */
    void guardar(Pregunta p);

    /**
     * Actualiza los datos de una pregunta existente y sus ponderaciones.
     *
     * @param p instancia de {@link Pregunta} a actualizar
     */
    void actualizar(Pregunta p);

    /**
     * Realiza la baja logica de una pregunta en el sistema.
     *
     * @param p instancia de {@link Pregunta} a eliminar
     */
    void eliminar(Pregunta p);
}