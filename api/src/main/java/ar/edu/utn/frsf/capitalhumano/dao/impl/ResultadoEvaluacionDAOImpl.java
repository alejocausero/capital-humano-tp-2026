package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.CompetenciaDAO;
import ar.edu.utn.frsf.capitalhumano.dao.EvaluacionDAO;
import ar.edu.utn.frsf.capitalhumano.dao.ResultadoEvaluacionDAO;
import ar.edu.utn.frsf.capitalhumano.model.ResultadoCompetencia;
import ar.edu.utn.frsf.capitalhumano.model.ResultadoEvaluacion;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;

/**
 * Implementacion JDBC de {@link ResultadoEvaluacionDAO} utilizando {@link JdbcTemplate}.
 * Persiste el resultado consolidado de una evaluacion y su desglose por competencia.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see ResultadoEvaluacionDAO
 * @see ResultadoEvaluacion
 * @see ResultadoCompetencia
 */
@Repository
public class ResultadoEvaluacionDAOImpl implements ResultadoEvaluacionDAO {

    private final JdbcTemplate jdbcTemplate;
    private final CompetenciaDAO competenciaDAO;
    private final EvaluacionDAO evaluacionDAO;

    /**
     * Constructor con inyeccion de {@link JdbcTemplate} y los DAOs de competencia y evaluacion.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     * @param competenciaDAO DAO de competencias
     * @param evaluacionDAO DAO de evaluaciones
     */
    public ResultadoEvaluacionDAOImpl(JdbcTemplate jdbcTemplate,
                                      CompetenciaDAO competenciaDAO,
                                      EvaluacionDAO evaluacionDAO) {
        this.jdbcTemplate = jdbcTemplate;
        this.competenciaDAO = competenciaDAO;
        this.evaluacionDAO = evaluacionDAO;
    }

    /**
     * Guarda o actualiza el resultado consolidado de una evaluacion y su desglose por competencia.
     *
     * @param r instancia de {@link ResultadoEvaluacion} a persistir
     */
    @Override
    public void guardar(ResultadoEvaluacion r) {
        int idEvaluacion = r.getEvaluacion().getIdEvaluacion();
        List<Integer> existentes = jdbcTemplate.query(
                "SELECT id_resultado FROM resultado_evaluacion WHERE id_evaluacion = ?",
                (rs, rowNum) -> rs.getInt("id_resultado"), idEvaluacion);

        int idResultado;
        if (existentes.isEmpty()) {
            String sql = "INSERT INTO resultado_evaluacion (id_evaluacion, puntaje_total, aprobado) VALUES (?, ?, ?)";
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(con -> {
                PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_resultado"});
                ps.setInt(1, idEvaluacion);
                ps.setDouble(2, r.getPuntajeTotal());
                ps.setBoolean(3, r.isAprobado());
                return ps;
            }, keyHolder);
            idResultado = keyHolder.getKey() != null ? keyHolder.getKey().intValue() : 0;
        } else {
            idResultado = existentes.get(0);
            jdbcTemplate.update(
                    "UPDATE resultado_evaluacion SET puntaje_total = ?, aprobado = ? WHERE id_resultado = ?",
                    r.getPuntajeTotal(), r.isAprobado(), idResultado);
            jdbcTemplate.update("DELETE FROM resultado_competencia WHERE id_resultado = ?", idResultado);
        }

        r.setIdResultado(idResultado);
        for (ResultadoCompetencia rc : r.getResultadosPorCompetencia()) {
            jdbcTemplate.update(
                    "INSERT INTO resultado_competencia (id_resultado, id_competencia, puntaje_requerido, " +
                            "puntaje_obtenido, diferencia, estado) VALUES (?, ?, ?, ?, ?, ?)",
                    idResultado,
                    rc.getCompetencia().getIdCompetencia(),
                    rc.getPuntajeRequerido(),
                    rc.getPuntajeObtenido(),
                    rc.getDiferencia(),
                    rc.isAprobado() ? "APROBADO" : "NO ALCANZO");
        }
    }

    /**
     * Busca el resultado persistido correspondiente a una evaluacion especifica.
     *
     * @param idEvaluacion identificador numerico de la evaluacion
     * @return instancia de {@link ResultadoEvaluacion} o {@code null} si aun no fue calculada
     */
    @Override
    public ResultadoEvaluacion buscarPorEvaluacion(int idEvaluacion) {
        List<ResultadoEvaluacion> lista = jdbcTemplate.query(
                "SELECT id_resultado, id_evaluacion, puntaje_total, aprobado " +
                        "FROM resultado_evaluacion WHERE id_evaluacion = ?",
                (rs, rowNum) -> {
                    ResultadoEvaluacion res = new ResultadoEvaluacion();
                    res.setIdResultado(rs.getInt("id_resultado"));
                    res.setEvaluacion(evaluacionDAO.buscarPorId(rs.getInt("id_evaluacion")));
                    res.setPuntajeTotal(rs.getDouble("puntaje_total"));
                    res.setAprobado(rs.getBoolean("aprobado"));
                    return res;
                }, idEvaluacion);

        if (lista.isEmpty()) {
            return null;
        }

        ResultadoEvaluacion resultado = lista.get(0);
        List<ResultadoCompetencia> detalles = jdbcTemplate.query(
                "SELECT id_competencia, puntaje_requerido, puntaje_obtenido, diferencia, estado " +
                        "FROM resultado_competencia WHERE id_resultado = ?",
                (rs, rowNum) -> {
                    ResultadoCompetencia rc = new ResultadoCompetencia();
                    rc.setCompetencia(competenciaDAO.buscarPorId(rs.getInt("id_competencia")));
                    rc.setPuntajeRequerido(rs.getDouble("puntaje_requerido"));
                    rc.setPuntajeObtenido(rs.getDouble("puntaje_obtenido"));
                    rc.setDiferencia(rs.getDouble("diferencia"));
                    rc.setAprobado("APROBADO".equalsIgnoreCase(rs.getString("estado")));
                    return rc;
                }, resultado.getIdResultado());

        resultado.setResultadosPorCompetencia(detalles);
        return resultado;
    }
}