package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import java.util.List;

/**
 * Interfaz de acceso a datos para la entidad {@link Empresa}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Empresa
 * @see DAOFactory
 */
public interface EmpresaDAO {

    /**
     * Busca una empresa por su identificador unico.
     *
     * @param id identificador numerico de la empresa
     * @return instancia de {@link Empresa} encontrada o {@code null} si no existe
     */
    Empresa buscarPorId(int id);

    /**
     * Recupera todas las empresas registradas en el sistema.
     *
     * @return lista completa de {@link Empresa}
     */
    List<Empresa> buscarTodos();
}