package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import java.util.List;

/**
 * Interfaz de acceso a datos para la entidad {@link Competencia}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Competencia
 * @see DAOFactory
 */
public interface CompetenciaDAO {

    /**
     * Busca una competencia por su identificador unico.
     *
     * @param id identificador numerico de la competencia
     * @return instancia de {@link Competencia} o {@code null} si no existe
     */
    Competencia buscarPorId(int id);

    /**
     * Recupera todas las competencias registradas en el sistema.
     *
     * @return lista completa de {@link Competencia}
     */
    List<Competencia> buscarTodos();

    /**
     * Persiste una nueva competencia en la base de datos.
     *
     * @param c instancia de {@link Competencia} a guardar
     */
    void guardar(Competencia c);

    /**
     * Actualiza una competencia existente.
     *
     * @param c instancia de {@link Competencia} a actualizar
     */
    void actualizar(Competencia c);

    /**
     * Elimina una competencia de la base de datos.
     *
     * @param c instancia de {@link Competencia} a eliminar
     */
    void eliminar(Competencia c);
}