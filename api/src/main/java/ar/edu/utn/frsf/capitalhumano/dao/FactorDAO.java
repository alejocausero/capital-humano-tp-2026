package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import java.util.List;

/**
 * Interfaz de acceso a datos para la entidad {@link Factor}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Factor
 * @see Competencia
 * @see DAOFactory
 */
public interface FactorDAO {

    /**
     * Busca un factor por su identificador unico.
     *
     * @param id identificador numerico del factor
     * @return instancia de {@link Factor} o {@code null} si no existe
     */
    Factor buscarPorId(int id);

    /**
     * Recupera todos los factores pertenecientes a una competencia determinada.
     *
     * @param c competencia padre
     * @return lista de {@link Factor} asociados a la competencia
     */
    List<Factor> buscarPorCompetencia(Competencia c);

    /**
     * Persiste un nuevo factor en la base de datos.
     *
     * @param f instancia de {@link Factor} a guardar
     */
    void guardar(Factor f);

    /**
     * Actualiza un factor existente.
     *
     * @param f instancia de {@link Factor} a actualizar
     */
    void actualizar(Factor f);

    /**
     * Elimina un factor de la base de datos.
     *
     * @param f instancia de {@link Factor} a eliminar
     */
    void eliminar(Factor f);
}