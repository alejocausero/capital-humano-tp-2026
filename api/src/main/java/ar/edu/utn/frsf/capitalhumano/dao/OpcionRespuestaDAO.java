package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
import java.util.List;

/**
 * Interfaz de acceso a datos para la entidad {@link OpcionRespuesta} y sus items asociados.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see OpcionRespuesta
 * @see DAOFactory
 */
public interface OpcionRespuestaDAO {

    /**
     * Busca una opcion de respuesta por su identificador unico, incluyendo sus items ordenados.
     *
     * @param id identificador numerico de la opcion de respuesta
     * @return instancia de {@link OpcionRespuesta} o {@code null} si no existe
     */
    OpcionRespuesta buscarPorId(int id);

    /**
     * Recupera todas las opciones de respuesta disponibles con sus respectivos items.
     *
     * @return lista completa de {@link OpcionRespuesta}
     */
    List<OpcionRespuesta> buscarTodos();
}