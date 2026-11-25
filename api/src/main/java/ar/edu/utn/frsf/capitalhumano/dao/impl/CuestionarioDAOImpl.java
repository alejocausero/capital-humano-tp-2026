package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.CuestionarioDAO;
import ar.edu.utn.frsf.capitalhumano.dao.PreguntaDAO;
import ar.edu.utn.frsf.capitalhumano.model.Cuestionario;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.ItemRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.Pregunta;
import ar.edu.utn.frsf.capitalhumano.model.RespuestaCompletada;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementacion JDBC de {@link CuestionarioDAO} utilizando {@link JdbcTemplate}.
 * Gestiona la persistencia del cuestionario, la asignacion aleatoria de preguntas por bloque
 * y las respuestas registradas por el candidato.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see CuestionarioDAO
 * @see Cuestionario
 */
@Repository
public class CuestionarioDAOImpl implements CuestionarioDAO {

    private final JdbcTemplate jdbcTemplate;
    private final PreguntaDAO preguntaDAO;

    private final RowMapper<Cuestionario> cuestionarioMapper = (rs, rowNum) -> {
        Cuestionario c = new Cuestionario();
        c.setIdCuestionario(rs.getInt("id_cuestionario"));
        c.setInstrucciones(rs.getString("instrucciones"));
        c.setTiempoLimite(rs.getInt("tiempo_limite"));
        c.setEstado(rs.getString("estado"));
        c.setClaveIngreso(rs.getString("clave_ingreso"));

        Timestamp tsCreacion = rs.getTimestamp("fecha_creacion");
        if (tsCreacion != null) {
            c.setFechaCreacion(tsCreacion.toLocalDateTime());
        }
        Timestamp tsInicio = rs.getTimestamp("fecha_inicio");
        if (tsInicio != null) {
            c.setFechaInicio(tsInicio.toLocalDateTime());
        }
        Timestamp tsFin = rs.getTimestamp("fecha_fin");
        if (tsFin != null) {
            c.setFechaFin(tsFin.toLocalDateTime());
        }
        Timestamp tsUltimo = rs.getTimestamp("ultimo_ingreso");
        if (tsUltimo != null) {
            c.setUltimoIngreso(tsUltimo.toLocalDateTime());
        }
        c.setCantidadAccesos(rs.getInt("cantidad_accesos"));
        Timestamp tsCambio = rs.getTimestamp("fecha_cambio_estado");
        if (tsCambio != null) {
            c.setFechaCambioEstado(tsCambio.toLocalDateTime());
        }
        return c;
    };

    /**
     * Constructor con inyeccion de {@link JdbcTemplate} y {@link PreguntaDAO}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     * @param preguntaDAO DAO de preguntas utilizado para reconstruir las preguntas asignadas
     */
    public CuestionarioDAOImpl(JdbcTemplate jdbcTemplate, PreguntaDAO preguntaDAO) {
        this.jdbcTemplate = jdbcTemplate;
        this.preguntaDAO = preguntaDAO;
    }

    /**
     * Busca un cuestionario por su identificador unico, cargando sus preguntas, bloques y respuestas.
     *
     * @param id identificador numerico del cuestionario
     * @return instancia de {@link Cuestionario} o {@code null} si no existe
     */
    @Override
    public Cuestionario buscarPorId(int id) {
        List<Cuestionario> lista = jdbcTemplate.query(
                "SELECT id_cuestionario, instrucciones, tiempo_limite, estado, clave_ingreso, " +
                        "fecha_creacion, fecha_inicio, fecha_fin, ultimo_ingreso, cantidad_accesos, fecha_cambio_estado " +
                        "FROM cuestionario WHERE id_cuestionario = ?",
                cuestionarioMapper, id);
        if (lista.isEmpty()) {
            return null;
        }
        Cuestionario cuestionario = lista.get(0);
        cargarPreguntasYRespuestas(cuestionario);
        return cuestionario;
    }

    /**
     * Busca el cuestionario asociado a una evaluacion especifica.
     *
     * @param e instancia de {@link Evaluacion}
     * @return instancia de {@link Cuestionario} o {@code null} si no existe
     */
    @Override
    public Cuestionario buscarPorEvaluacion(Evaluacion e) {
        if (e == null) {
            return null;
        }
        List<Cuestionario> lista = jdbcTemplate.query(
                "SELECT id_cuestionario, instrucciones, tiempo_limite, estado, clave_ingreso, " +
                        "fecha_creacion, fecha_inicio, fecha_fin, ultimo_ingreso, cantidad_accesos, fecha_cambio_estado " +
                        "FROM cuestionario WHERE id_evaluacion = ?",
                cuestionarioMapper, e.getIdEvaluacion());
        if (lista.isEmpty()) {
            return null;
        }
        Cuestionario cuestionario = lista.get(0);
        cargarPreguntasYRespuestas(cuestionario);
        return cuestionario;
    }

    /**
     * Persiste un nuevo cuestionario asociado a una evaluacion en la base de datos.
     *
     * @param c instancia de {@link Cuestionario} a guardar
     * @param idEvaluacion identificador de la evaluacion padre
     */
    @Override
    public void guardar(Cuestionario c, int idEvaluacion) {
        String sql = "INSERT INTO cuestionario (id_evaluacion, instrucciones, tiempo_limite, estado, " +
                "clave_ingreso, fecha_creacion, fecha_inicio, fecha_fin, ultimo_ingreso, cantidad_accesos, " +
                "fecha_cambio_estado) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        LocalDateTime creacion = c.getFechaCreacion() != null ? c.getFechaCreacion() : LocalDateTime.now();

        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_cuestionario"});
            ps.setInt(1, idEvaluacion);
            ps.setString(2, c.getInstrucciones());
            ps.setInt(3, c.getTiempoLimite());
            ps.setString(4, c.getEstado());
            ps.setString(5, c.getClaveIngreso());
            ps.setTimestamp(6, Timestamp.valueOf(creacion));
            ps.setTimestamp(7, c.getFechaInicio() != null ? Timestamp.valueOf(c.getFechaInicio()) : null);
            ps.setTimestamp(8, c.getFechaFin() != null ? Timestamp.valueOf(c.getFechaFin()) : null);
            ps.setTimestamp(9, c.getUltimoIngreso() != null ? Timestamp.valueOf(c.getUltimoIngreso()) : null);
            ps.setInt(10, c.getCantidadAccesos());
            ps.setTimestamp(11, Timestamp.valueOf(
                    c.getFechaCambioEstado() != null ? c.getFechaCambioEstado() : creacion));
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            c.setIdCuestionario(keyHolder.getKey().intValue());
        }
        sincronizarPreguntasYRespuestas(c);
    }

    /**
     * Actualiza el estado, marcas temporales, preguntas asignadas y respuestas de un cuestionario.
     *
     * @param c instancia de {@link Cuestionario} a actualizar
     */
    @Override
    public void actualizar(Cuestionario c) {
        jdbcTemplate.update(
                "UPDATE cuestionario SET instrucciones = ?, tiempo_limite = ?, estado = ?, " +
                        "clave_ingreso = ?, fecha_inicio = ?, fecha_fin = ?, ultimo_ingreso = ?, " +
                        "cantidad_accesos = ?, fecha_cambio_estado = COALESCE(CAST(? AS TIMESTAMP), fecha_cambio_estado) " +
                        "WHERE id_cuestionario = ?",
                c.getInstrucciones(),
                c.getTiempoLimite(),
                c.getEstado(),
                c.getClaveIngreso(),
                c.getFechaInicio() != null ? Timestamp.valueOf(c.getFechaInicio()) : null,
                c.getFechaFin() != null ? Timestamp.valueOf(c.getFechaFin()) : null,
                c.getUltimoIngreso() != null ? Timestamp.valueOf(c.getUltimoIngreso()) : null,
                c.getCantidadAccesos(),
                c.getFechaCambioEstado() != null ? Timestamp.valueOf(c.getFechaCambioEstado()) : null,
                c.getIdCuestionario());

        sincronizarPreguntasYRespuestas(c);
    }

    private void cargarPreguntasYRespuestas(Cuestionario cuestionario) {
        Map<Integer, Pregunta> mapaPreguntas = new HashMap<>();
        Map<Integer, Integer> bloques = new HashMap<>();

        jdbcTemplate.query(
                "SELECT id_pregunta, bloque FROM cuestionario_pregunta WHERE id_cuestionario = ? ORDER BY orden_pregunta ASC",
                rs -> {
                    int idPregunta = rs.getInt("id_pregunta");
                    int bloque = rs.getInt("bloque");
                    Pregunta p = preguntaDAO.buscarPorId(idPregunta);
                    if (p != null) {
                        cuestionario.getPreguntas().add(p);
                        bloques.put(idPregunta, bloque);
                        mapaPreguntas.put(idPregunta, p);
                    }
                },
                cuestionario.getIdCuestionario());

        cuestionario.setBloquePorPregunta(bloques);

        jdbcTemplate.query(
                "SELECT id_pregunta, orden_item FROM respuesta_completada WHERE id_cuestionario = ?",
                rs -> {
                    int idPregunta = rs.getInt("id_pregunta");
                    int ordenItem = rs.getInt("orden_item");
                    Pregunta p = mapaPreguntas.get(idPregunta);
                    if (p != null && p.getOpcionDeRespuesta() != null) {
                        ItemRespuesta itemElegido = p.getOpcionDeRespuesta().getItems().stream()
                                .filter(it -> it.getOrden() == ordenItem)
                                .findFirst()
                                .orElse(null);
                        if (itemElegido != null) {
                            cuestionario.agregarRespuesta(new RespuestaCompletada(p, itemElegido));
                        }
                    }
                },
                cuestionario.getIdCuestionario());
    }

    private void sincronizarPreguntasYRespuestas(Cuestionario c) {
        if (c.getPreguntas() != null && !c.getPreguntas().isEmpty()) {
            jdbcTemplate.update("DELETE FROM cuestionario_pregunta WHERE id_cuestionario = ?", c.getIdCuestionario());
            int orden = 1;
            for (Pregunta p : c.getPreguntas()) {
                int bloque = c.getBloquePorPregunta().getOrDefault(p.getIdPregunta(), 1);
                jdbcTemplate.update(
                        "INSERT INTO cuestionario_pregunta (id_cuestionario, id_pregunta, orden_pregunta, bloque) VALUES (?, ?, ?, ?)",
                        c.getIdCuestionario(), p.getIdPregunta(), orden++, bloque);
            }
        }

        if (c.getRespuestas() != null) {
            jdbcTemplate.update("DELETE FROM respuesta_completada WHERE id_cuestionario = ?", c.getIdCuestionario());
            for (RespuestaCompletada rc : c.getRespuestas()) {
                if (rc.getPregunta() != null && rc.getItemSeleccionado() != null
                        && rc.getPregunta().getOpcionDeRespuesta() != null) {
                    jdbcTemplate.update(
                            "INSERT INTO respuesta_completada (id_cuestionario, id_pregunta, id_opcion, orden_item) VALUES (?, ?, ?, ?)",
                            c.getIdCuestionario(),
                            rc.getPregunta().getIdPregunta(),
                            rc.getPregunta().getOpcionDeRespuesta().getIdOpcion(),
                            rc.getItemSeleccionado().getOrden());
                }
            }
        }
    }
}