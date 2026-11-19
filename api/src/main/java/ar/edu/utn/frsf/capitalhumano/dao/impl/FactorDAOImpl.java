package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.FactorDAO;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

/**
 * Implementacion JDBC de {@link FactorDAO} utilizando {@link JdbcTemplate}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see FactorDAO
 * @see Factor
 */
@Repository
public class FactorDAOImpl implements FactorDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Factor> factorMapper = (rs, rowNum) -> {
        Competencia comp = new Competencia(rs.getInt("id_competencia"), rs.getString("nombre_competencia"));
        return new Factor(rs.getInt("id_factor"), rs.getString("nombre"), comp);
    };

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public FactorDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca un factor por su identificador unico, cargando su competencia padre.
     *
     * @param id identificador numerico del factor
     * @return instancia de {@link Factor} o {@code null} si no existe
     */
    @Override
    public Factor buscarPorId(int id) {
        String sql = "SELECT f.id_factor, f.nombre, c.id_competencia, c.nombre AS nombre_competencia " +
                "FROM factor f JOIN competencia c ON f.id_competencia = c.id_competencia " +
                "WHERE f.id_factor = ?";
        List<Factor> lista = jdbcTemplate.query(sql, factorMapper, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Recupera todos los factores asociados a una competencia determinada.
     *
     * @param c competencia padre
     * @return lista de {@link Factor} pertenecientes a la competencia
     */
    @Override
    public List<Factor> buscarPorCompetencia(Competencia c) {
        if (c == null) {
            return List.of();
        }
        String sql = "SELECT f.id_factor, f.nombre, c.id_competencia, c.nombre AS nombre_competencia " +
                "FROM factor f JOIN competencia c ON f.id_competencia = c.id_competencia " +
                "WHERE f.id_competencia = ? ORDER BY f.nombre ASC";
        return jdbcTemplate.query(sql, factorMapper, c.getIdCompetencia());
    }

    /**
     * Persiste un nuevo factor en la base de datos.
     *
     * @param f instancia de {@link Factor} a guardar
     */
    @Override
    public void guardar(Factor f) {
        String sql = "INSERT INTO factor (nombre, id_competencia) VALUES (?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_factor"});
            ps.setString(1, f.getNombre());
            ps.setInt(2, f.getCompetencia().getIdCompetencia());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            f.setIdFactor(keyHolder.getKey().intValue());
        }
    }

    /**
     * Actualiza los datos de un factor existente.
     *
     * @param f instancia de {@link Factor} a actualizar
     */
    @Override
    public void actualizar(Factor f) {
        jdbcTemplate.update(
                "UPDATE factor SET nombre = ?, id_competencia = ? WHERE id_factor = ?",
                f.getNombre(), f.getCompetencia().getIdCompetencia(), f.getIdFactor());
    }

    /**
     * Elimina un factor de la base de datos.
     *
     * @param f instancia de {@link Factor} a eliminar
     */
    @Override
    public void eliminar(Factor f) {
        jdbcTemplate.update("DELETE FROM factor WHERE id_factor = ?", f.getIdFactor());
    }
}