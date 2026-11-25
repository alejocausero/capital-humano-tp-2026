package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.AuditoriaDAO;
import ar.edu.utn.frsf.capitalhumano.model.RegistroAuditoria;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Implementacion JDBC de {@link AuditoriaDAO} sobre la tabla {@code auditoria}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see AuditoriaDAO
 */
@Repository
public class AuditoriaDAOImpl implements AuditoriaDAO {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public AuditoriaDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public void registrar(RegistroAuditoria registro) {
        String sql = "INSERT INTO auditoria (fecha_hora, usuario, accion, entidad, id_entidad, detalle) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        LocalDateTime fechaHora = registro.getFechaHora() != null ? registro.getFechaHora() : LocalDateTime.now();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_auditoria"});
            ps.setTimestamp(1, Timestamp.valueOf(fechaHora));
            ps.setString(2, registro.getUsuario());
            ps.setString(3, registro.getAccion());
            ps.setString(4, registro.getEntidad());
            ps.setString(5, registro.getIdEntidad());
            ps.setString(6, registro.getDetalle());
            return ps;
        }, keyHolder);
        if (keyHolder.getKey() != null) {
            registro.setIdAuditoria(keyHolder.getKey().intValue());
        }
    }

    @Override
    public List<RegistroAuditoria> buscarPorEntidad(String entidad, String idEntidad) {
        return jdbcTemplate.query(
                "SELECT id_auditoria, fecha_hora, usuario, accion, entidad, id_entidad, detalle FROM auditoria " +
                        "WHERE entidad = ? AND id_entidad = ? ORDER BY fecha_hora DESC, id_auditoria DESC",
                (rs, rowNum) -> {
                    RegistroAuditoria r = new RegistroAuditoria();
                    r.setIdAuditoria(rs.getInt("id_auditoria"));
                    r.setFechaHora(rs.getTimestamp("fecha_hora").toLocalDateTime());
                    r.setUsuario(rs.getString("usuario"));
                    r.setAccion(rs.getString("accion"));
                    r.setEntidad(rs.getString("entidad"));
                    r.setIdEntidad(rs.getString("id_entidad"));
                    r.setDetalle(rs.getString("detalle"));
                    return r;
                },
                entidad, idEntidad);
    }
}
