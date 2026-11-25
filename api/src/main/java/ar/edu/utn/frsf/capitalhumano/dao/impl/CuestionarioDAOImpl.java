package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.CuestionarioDAO;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Cuestionario;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.ItemRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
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
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Implementacion JDBC de {@link CuestionarioDAO} utilizando {@link JdbcTemplate}.
 * Gestiona la persistencia del cuestionario, la asignacion aleatoria de preguntas por bloque
 * y las respuestas registradas por el candidato.
 * <p>
 * Al armar el cuestionario se guarda una copia del texto de cada pregunta y de sus opciones con
 * sus ponderaciones ({@code cuestionario_pregunta} y {@code cuestionario_pregunta_item}). El cuestionario
 * se reconstruye siempre desde esa copia, de modo que la baja o la modificacion posterior de una
 * pregunta no altera los cuestionarios ya armados (requerimiento especial del CU025: todos los
 * cuestionarios se basan en el mismo modelo).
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
        c.setHashTokenSesion(rs.getString("token_sesion"));
        Timestamp tsCambio = rs.getTimestamp("fecha_cambio_estado");
        if (tsCambio != null) {
            c.setFechaCambioEstado(tsCambio.toLocalDateTime());
        }
        return c;
    };

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public CuestionarioDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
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
                        "fecha_creacion, fecha_inicio, fecha_fin, ultimo_ingreso, cantidad_accesos, fecha_cambio_estado, " +
                        "token_sesion " +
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
                        "fecha_creacion, fecha_inicio, fecha_fin, ultimo_ingreso, cantidad_accesos, fecha_cambio_estado, " +
                        "token_sesion " +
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

    /**
     * Registra el hash del token de sesion emitido al autenticar al candidato.
     *
     * @param idCuestionario identificador del cuestionario
     * @param hashTokenSesion hash SHA-256 (hexadecimal) del token de sesion
     */
    @Override
    public void actualizarTokenSesion(int idCuestionario, String hashTokenSesion) {
        jdbcTemplate.update("UPDATE cuestionario SET token_sesion = ? WHERE id_cuestionario = ?",
                hashTokenSesion, idCuestionario);
    }

    /**
     * Reconstruye las preguntas, bloques y respuestas del cuestionario a partir de la copia guardada
     * al armarlo. Las preguntas se leen aunque hoy esten dadas de baja: forman parte del cuestionario.
     *
     * @param cuestionario cuestionario a completar con sus preguntas y respuestas
     */
    private void cargarPreguntasYRespuestas(Cuestionario cuestionario) {
        int idCuestionario = cuestionario.getIdCuestionario();

        Map<Integer, List<ItemRespuesta>> itemsPorPregunta = new HashMap<>();
        jdbcTemplate.query(
                "SELECT id_pregunta, orden, descripcion, ponderacion FROM cuestionario_pregunta_item " +
                        "WHERE id_cuestionario = ? ORDER BY id_pregunta, orden",
                rs -> {
                    itemsPorPregunta.computeIfAbsent(rs.getInt("id_pregunta"), k -> new ArrayList<>())
                            .add(new ItemRespuesta(rs.getInt("orden"), rs.getString("descripcion"), rs.getDouble("ponderacion")));
                },
                idCuestionario);

        Map<Integer, Pregunta> mapaPreguntas = new HashMap<>();
        Map<Integer, Integer> bloques = new HashMap<>();
        jdbcTemplate.query(
                "SELECT cp.id_pregunta, cp.bloque, cp.texto_pregunta, p.nombre, p.descripcion, " +
                        "f.id_factor, f.nombre AS nombre_factor, c.id_competencia, c.nombre AS nombre_competencia, " +
                        "o.id_opcion, o.nombre AS nombre_opcion, o.descripcion AS desc_opcion " +
                        "FROM cuestionario_pregunta cp " +
                        "JOIN pregunta p ON p.id_pregunta = cp.id_pregunta " +
                        "JOIN factor f ON f.id_factor = p.id_factor " +
                        "JOIN competencia c ON c.id_competencia = f.id_competencia " +
                        "JOIN opcion_respuesta o ON o.id_opcion = cp.id_opcion " +
                        "WHERE cp.id_cuestionario = ? ORDER BY cp.orden_pregunta ASC",
                rs -> {
                    int idPregunta = rs.getInt("id_pregunta");
                    Competencia comp = new Competencia(rs.getInt("id_competencia"), rs.getString("nombre_competencia"));
                    Factor factor = new Factor(rs.getInt("id_factor"), rs.getString("nombre_factor"), comp);
                    OpcionRespuesta opcion = new OpcionRespuesta();
                    opcion.setIdOpcion(rs.getInt("id_opcion"));
                    opcion.setNombre(rs.getString("nombre_opcion"));
                    opcion.setDescripcion(rs.getString("desc_opcion"));
                    opcion.setItems(itemsPorPregunta.getOrDefault(idPregunta, new ArrayList<>()));
                    Pregunta p = new Pregunta(idPregunta, rs.getString("nombre"), rs.getString("texto_pregunta"),
                            rs.getString("descripcion"), factor, opcion);
                    cuestionario.getPreguntas().add(p);
                    bloques.put(idPregunta, rs.getInt("bloque"));
                    mapaPreguntas.put(idPregunta, p);
                },
                idCuestionario);

        cuestionario.setBloquePorPregunta(bloques);

        jdbcTemplate.query(
                "SELECT id_pregunta, orden_item FROM respuesta_completada WHERE id_cuestionario = ?",
                rs -> {
                    int idPregunta = rs.getInt("id_pregunta");
                    int ordenItem = rs.getInt("orden_item");
                    Pregunta p = mapaPreguntas.get(idPregunta);
                    if (p != null) {
                        p.getOpcionDeRespuesta().getItems().stream()
                                .filter(it -> it.getOrden() == ordenItem)
                                .findFirst()
                                .ifPresent(item -> cuestionario.agregarRespuesta(new RespuestaCompletada(p, item)));
                    }
                },
                idCuestionario);
    }

    /**
     * Persiste las preguntas asignadas (una sola vez, al armar el cuestionario, junto con la copia de
     * su texto y sus opciones ponderadas) y agrega las respuestas nuevas. Nunca borra ni reescribe
     * respuestas ya guardadas: un bloque confirmado no se modifica.
     *
     * @param c cuestionario con sus preguntas y respuestas en memoria
     */
    private void sincronizarPreguntasYRespuestas(Cuestionario c) {
        int idCuestionario = c.getIdCuestionario();

        if (c.getPreguntas() != null && !c.getPreguntas().isEmpty()) {
            Integer asignadas = jdbcTemplate.queryForObject(
                    "SELECT COUNT(*) FROM cuestionario_pregunta WHERE id_cuestionario = ?", Integer.class, idCuestionario);
            if (asignadas == null || asignadas == 0) {
                int orden = 1;
                for (Pregunta p : c.getPreguntas()) {
                    int bloque = c.getBloquePorPregunta().getOrDefault(p.getIdPregunta(), 1);
                    jdbcTemplate.update(
                            "INSERT INTO cuestionario_pregunta (id_cuestionario, id_pregunta, orden_pregunta, bloque, " +
                                    "texto_pregunta, id_opcion) VALUES (?, ?, ?, ?, ?, ?)",
                            idCuestionario, p.getIdPregunta(), orden++, bloque,
                            p.getTextoPregunta(), p.getOpcionDeRespuesta().getIdOpcion());
                    for (ItemRespuesta item : p.getOpcionDeRespuesta().getItems()) {
                        jdbcTemplate.update(
                                "INSERT INTO cuestionario_pregunta_item (id_cuestionario, id_pregunta, orden, descripcion, " +
                                        "ponderacion) VALUES (?, ?, ?, ?, ?)",
                                idCuestionario, p.getIdPregunta(), item.getOrden(), item.getDescripcion(), item.getPonderacion());
                    }
                }
            }
        }

        if (c.getRespuestas() != null) {
            for (RespuestaCompletada rc : c.getRespuestas()) {
                if (rc.getPregunta() != null && rc.getItemSeleccionado() != null
                        && rc.getPregunta().getOpcionDeRespuesta() != null) {
                    jdbcTemplate.update(
                            "INSERT INTO respuesta_completada (id_cuestionario, id_pregunta, id_opcion, orden_item) " +
                                    "VALUES (?, ?, ?, ?) ON CONFLICT (id_cuestionario, id_pregunta) DO NOTHING",
                            idCuestionario,
                            rc.getPregunta().getIdPregunta(),
                            rc.getPregunta().getOpcionDeRespuesta().getIdOpcion(),
                            rc.getItemSeleccionado().getOrden());
                }
            }
        }
    }
}
