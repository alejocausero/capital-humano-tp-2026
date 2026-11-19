package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.CandidatoDAO;
import ar.edu.utn.frsf.capitalhumano.dao.CuestionarioDAO;
import ar.edu.utn.frsf.capitalhumano.dao.EmpresaDAO;
import ar.edu.utn.frsf.capitalhumano.dao.EvaluacionDAO;
import ar.edu.utn.frsf.capitalhumano.dao.PuestoDAO;
import ar.edu.utn.frsf.capitalhumano.model.Candidato;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;
import java.util.List;

/**
 * Implementacion JDBC de {@link EvaluacionDAO} utilizando {@link JdbcTemplate}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see EvaluacionDAO
 * @see Evaluacion
 */
@Repository
public class EvaluacionDAOImpl implements EvaluacionDAO {

    private final JdbcTemplate jdbcTemplate;
    private final CandidatoDAO candidatoDAO;
    private final PuestoDAO puestoDAO;
    private final EmpresaDAO empresaDAO;
    private final CuestionarioDAO cuestionarioDAO;

    /**
     * Constructor con inyeccion de {@link JdbcTemplate} y los DAOs relacionados.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     * @param candidatoDAO DAO de candidatos
     * @param puestoDAO DAO de puestos
     * @param empresaDAO DAO de empresas
     * @param cuestionarioDAO DAO de cuestionarios
     */
    public EvaluacionDAOImpl(JdbcTemplate jdbcTemplate,
                             CandidatoDAO candidatoDAO,
                             PuestoDAO puestoDAO,
                             EmpresaDAO empresaDAO,
                             CuestionarioDAO cuestionarioDAO) {
        this.jdbcTemplate = jdbcTemplate;
        this.candidatoDAO = candidatoDAO;
        this.puestoDAO = puestoDAO;
        this.empresaDAO = empresaDAO;
        this.cuestionarioDAO = cuestionarioDAO;
    }

    /**
     * Busca una evaluacion por su identificador unico.
     *
     * @param id identificador numerico de la evaluacion
     * @return instancia de {@link Evaluacion} o {@code null} si no existe
     */
    @Override
    public Evaluacion buscarPorId(int id) {
        List<Evaluacion> lista = jdbcTemplate.query(
                "SELECT id_evaluacion, fecha_finalizacion, estado, id_candidato, codigo_puesto, id_empresa " +
                        "FROM evaluacion WHERE id_evaluacion = ?",
                this::mapRowEvaluacion, id);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Busca todas las evaluaciones asociadas a un candidato ordenadas de mas reciente a mas antigua.
     *
     * @param c instancia de {@link Candidato}
     * @return lista de {@link Evaluacion} del candidato
     */
    @Override
    public List<Evaluacion> buscarPorCandidato(Candidato c) {
        if (c == null) {
            return List.of();
        }
        return jdbcTemplate.query(
                "SELECT id_evaluacion, fecha_finalizacion, estado, id_candidato, codigo_puesto, id_empresa " +
                        "FROM evaluacion WHERE id_candidato = ? ORDER BY id_evaluacion DESC",
                this::mapRowEvaluacion, c.getNroCandidato());
    }

    /**
     * Busca todas las evaluaciones registradas para un puesto determinado.
     *
     * @param p instancia de {@link Puesto}
     * @return lista de {@link Evaluacion} del puesto
     */
    @Override
    public List<Evaluacion> buscarPorPuesto(Puesto p) {
        if (p == null) {
            return List.of();
        }
        return jdbcTemplate.query(
                "SELECT id_evaluacion, fecha_finalizacion, estado, id_candidato, codigo_puesto, id_empresa " +
                        "FROM evaluacion WHERE UPPER(codigo_puesto) = UPPER(?) ORDER BY id_evaluacion ASC",
                this::mapRowEvaluacion, p.getCodigo());
    }

    /**
     * Busca las evaluaciones en estado Completo registradas para un puesto determinado.
     *
     * @param p instancia de {@link Puesto}
     * @return lista de {@link Evaluacion} completas del puesto
     */
    @Override
    public List<Evaluacion> buscarCompletasPorPuesto(Puesto p) {
        if (p == null) {
            return List.of();
        }
        return jdbcTemplate.query(
                "SELECT id_evaluacion, fecha_finalizacion, estado, id_candidato, codigo_puesto, id_empresa " +
                        "FROM evaluacion WHERE UPPER(codigo_puesto) = UPPER(?) AND estado = 'Completo' " +
                        "ORDER BY id_evaluacion ASC",
                this::mapRowEvaluacion, p.getCodigo());
    }

    /**
     * Persiste una nueva evaluacion en la base de datos y asigna su identificador generado.
     *
     * @param e instancia de {@link Evaluacion} a guardar
     */
    @Override
    public void guardar(Evaluacion e) {
        String sql = "INSERT INTO evaluacion (fecha_finalizacion, estado, id_candidato, codigo_puesto, id_empresa) " +
                "VALUES (?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_evaluacion"});
            ps.setTimestamp(1, e.getFechaFinalizacion() != null
                    ? new Timestamp(e.getFechaFinalizacion().getTime()) : null);
            ps.setString(2, e.getEstado());
            ps.setInt(3, e.getCandidato().getNroCandidato());
            ps.setString(4, e.getPuesto().getCodigo());
            ps.setInt(5, e.getEmpresa().getIdEmpresa());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            e.setIdEvaluacion(keyHolder.getKey().intValue());
        }
    }

    /**
     * Actualiza el estado y la fecha de finalizacion de una evaluacion existente.
     *
     * @param e instancia de {@link Evaluacion} a actualizar
     */
    @Override
    public void actualizar(Evaluacion e) {
        jdbcTemplate.update(
                "UPDATE evaluacion SET fecha_finalizacion = ?, estado = ? WHERE id_evaluacion = ?",
                e.getFechaFinalizacion() != null ? new Timestamp(e.getFechaFinalizacion().getTime()) : null,
                e.getEstado(),
                e.getIdEvaluacion());
    }

    private Evaluacion mapRowEvaluacion(ResultSet rs, int rowNum) throws SQLException {
        Evaluacion ev = new Evaluacion();
        ev.setIdEvaluacion(rs.getInt("id_evaluacion"));
        Timestamp tsFin = rs.getTimestamp("fecha_finalizacion");
        if (tsFin != null) {
            ev.setFechaFinalizacion(new Date(tsFin.getTime()));
        }
        ev.setEstado(rs.getString("estado"));
        ev.setCandidato(candidatoDAO.buscarPorNumero(rs.getInt("id_candidato")));
        ev.setPuesto(puestoDAO.buscarPorCodigo(rs.getString("codigo_puesto")));
        ev.setEmpresa(empresaDAO.buscarPorId(rs.getInt("id_empresa")));
        ev.setCuestionario(cuestionarioDAO.buscarPorEvaluacion(ev));
        return ev;
    }
}