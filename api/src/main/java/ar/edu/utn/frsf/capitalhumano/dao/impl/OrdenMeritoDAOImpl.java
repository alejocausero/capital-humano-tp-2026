package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.OrdenMeritoDAO;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.OrdenMerito;
import ar.edu.utn.frsf.capitalhumano.model.ResultadoEvaluacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

/**
 * Implementacion JDBC de {@link OrdenMeritoDAO} utilizando {@link JdbcTemplate}.
 * Registra de forma inmutable cada orden de merito emitido con su fecha, hora, emisor
 * y el detalle de los candidatos clasificados.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see OrdenMeritoDAO
 * @see OrdenMerito
 */
@Repository
public class OrdenMeritoDAOImpl implements OrdenMeritoDAO {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public OrdenMeritoDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Persiste un nuevo orden de merito y el detalle de las evaluaciones incluidas.
     *
     * @param o instancia de {@link OrdenMerito} a guardar
     */
    @Override
    public void guardar(OrdenMerito o) {
        String sql = "INSERT INTO orden_merito (fecha_emision, hora_emision, emisor, codigo_puesto, id_empresa) " +
                "VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDate fecha = o.getFechaEmision() != null
                ? new Date(o.getFechaEmision().getTime()).toLocalDate()
                : LocalDate.now();
        LocalTime hora = o.getHoraEmision() != null ? o.getHoraEmision() : LocalTime.now();

        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_orden"});
            ps.setDate(1, Date.valueOf(fecha));
            ps.setTime(2, Time.valueOf(hora));
            ps.setString(3, o.getEmisor());
            ps.setString(4, o.getPuesto().getCodigo());
            ps.setInt(5, o.getEmpresa().getIdEmpresa());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            o.setIdOrden(keyHolder.getKey().intValue());
        }

        Set<Integer> evaluacionesRegistradas = new HashSet<>();
        int posicion = 1;
        for (ResultadoEvaluacion re : o.getCandidatosAprobados()) {
            int idEval = re.getEvaluacion().getIdEvaluacion();
            jdbcTemplate.update(
                    "INSERT INTO orden_merito_detalle (id_orden, id_evaluacion, posicion, categoria, puntaje_total) " +
                            "VALUES (?, ?, ?, 'APROBADO', ?)",
                    o.getIdOrden(), idEval, posicion++, re.getPuntajeTotal());
            evaluacionesRegistradas.add(idEval);
        }

        for (ResultadoEvaluacion re : o.getCandidatosNoAlcanzaron()) {
            int idEval = re.getEvaluacion().getIdEvaluacion();
            jdbcTemplate.update(
                    "INSERT INTO orden_merito_detalle (id_orden, id_evaluacion, posicion, categoria, puntaje_total) " +
                            "VALUES (?, ?, NULL, 'NO ALCANZO', ?)",
                    o.getIdOrden(), idEval, re.getPuntajeTotal());
            evaluacionesRegistradas.add(idEval);
        }

        for (Evaluacion ev : o.getEvaluacionesIncluidas()) {
            if (!evaluacionesRegistradas.contains(ev.getIdEvaluacion())) {
                String estado = ev.getCuestionario() != null ? ev.getCuestionario().getEstado() : ev.getEstado();
                jdbcTemplate.update(
                        "INSERT INTO orden_merito_detalle (id_orden, id_evaluacion, posicion, categoria, puntaje_total) " +
                                "VALUES (?, ?, NULL, ?, NULL)",
                        o.getIdOrden(), ev.getIdEvaluacion(), estado != null ? estado.toUpperCase() : "PENDIENTE");
            }
        }
    }
}