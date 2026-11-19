package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import java.util.List;

/**
 * Interfaz de acceso a datos para la entidad {@link Puesto} y sus caracteristicas asociadas.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Puesto
 * @see DAOFactory
 */
public interface PuestoDAO {

    /**
     * Busca un puesto por su codigo identificador unico, cargando su empresa y competencias.
     *
     * @param codigo codigo del puesto
     * @return instancia de {@link Puesto} o {@code null} si no existe
     */
    Puesto buscarPorCodigo(String codigo);

    /**
     * Busca puestos filtrando por nombre y empresa.
     *
     * @param nombre filtro parcial por nombre del puesto
     * @param empresa empresa solicitante (puede ser {@code null})
     * @return lista de {@link Puesto} coincidentes
     */
    List<Puesto> buscar(String nombre, Empresa empresa);

    /**
     * Busca puestos filtrando por codigo, nombre y empresa (utilizado en CU028).
     *
     * @param codigo filtro parcial por codigo de puesto
     * @param nombre filtro parcial por nombre de puesto
     * @param empresa empresa solicitante (puede ser {@code null})
     * @return lista de {@link Puesto} coincidentes
     */
    List<Puesto> buscar(String codigo, String nombre, Empresa empresa);

    /**
     * Recupera todos los puestos activos registrados en el sistema.
     *
     * @return lista completa de {@link Puesto}
     */
    List<Puesto> buscarTodos();

    /**
     * Persiste un nuevo puesto junto con sus caracteristicas de competencia.
     *
     * @param p instancia de {@link Puesto} a guardar
     */
    void guardar(Puesto p);

    /**
     * Actualiza los datos de un puesto existente.
     *
     * @param p instancia de {@link Puesto} a actualizar
     */
    void actualizar(Puesto p);

    /**
     * Elimina logicamente un puesto del sistema.
     *
     * @param p instancia de {@link Puesto} a eliminar
     */
    void eliminar(Puesto p);
}