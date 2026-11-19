package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.EmpresaDAO;
import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Implementacion JDBC de {@link EmpresaDAO} utilizando {@link JdbcTemplate}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see EmpresaDAO
 * @see Empresa
 */
@Repository
public class EmpresaDAOImpl implements EmpresaDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Empresa> empresaMapper = (rs, rowNum) ->
            new Empresa(rs.getInt("id_empresa"), rs.getString("nombre"));

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public EmpresaDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca una empresa por su identificador unico.
     *
     * @param id identificador numerico de la empresa
     * @return instancia de {@link Empresa} encontrada o {@code null} si no existe
     */
    @Override
    public Empresa buscarPorId(int id) {
        List<Empresa> lista = jdbcTemplate.query(
                "SELECT id_empresa, nombre FROM empresa WHERE id_empresa = ?",
                empresaMapper, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Recupera todas las empresas ordenadas alfabeticamente por nombre.
     *
     * @return lista completa de {@link Empresa}
     */
    @Override
    public List<Empresa> buscarTodos() {
        return jdbcTemplate.query(
                "SELECT id_empresa, nombre FROM empresa ORDER BY nombre ASC",
                empresaMapper);
    }
}