package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.CompetenciaDAO;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

/**
 * Implementacion JDBC de {@link CompetenciaDAO} utilizando {@link JdbcTemplate}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see CompetenciaDAO
 * @see Competencia
 */
@Repository
public class CompetenciaDAOImpl implements CompetenciaDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Competencia> competenciaMapper = (rs, rowNum) ->
            new Competencia(rs.getInt("id_competencia"), rs.getString("nombre"));

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public CompetenciaDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca una competencia por su identificador unico.
     *
     * @param id identificador numerico de la competencia
     * @return instancia de {@link Competencia} o {@code null} si no existe
     */
    @Override
    public Competencia buscarPorId(int id) {
        List<Competencia> lista = jdbcTemplate.query(
                "SELECT id_competencia, nombre FROM competencia WHERE id_competencia = ?",
                competenciaMapper, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Recupera todas las competencias registradas ordenadas por nombre.
     *
     * @return lista completa de {@link Competencia}
     */
    @Override
    public List<Competencia> buscarTodos() {
        return jdbcTemplate.query(
                "SELECT id_competencia, nombre FROM competencia ORDER BY nombre ASC",
                competenciaMapper);
    }

    /**
     * Persiste una nueva competencia en la base de datos.
     *
     * @param c instancia de {@link Competencia} a guardar
     */
    @Override
    public void guardar(Competencia c) {
        String sql = "INSERT INTO competencia (nombre) VALUES (?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_competencia"});
            ps.setString(1, c.getNombre());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            c.setIdCompetencia(keyHolder.getKey().intValue());
        }
    }

    /**
     * Actualiza una competencia existente.
     *
     * @param c instancia de {@link Competencia} a actualizar
     */
    @Override
    public void actualizar(Competencia c) {
        jdbcTemplate.update(
                "UPDATE competencia SET nombre = ? WHERE id_competencia = ?",
                c.getNombre(), c.getIdCompetencia());
    }

    /**
     * Elimina una competencia de la base de datos.
     *
     * @param c instancia de {@link Competencia} a eliminar
     */
    @Override
    public void eliminar(Competencia c) {
        jdbcTemplate.update("DELETE FROM competencia WHERE id_competencia = ?", c.getIdCompetencia());
    }
}