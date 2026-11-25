package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.PreguntaDAO;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.ItemRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.Pregunta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link PreguntaDAO} utilizando {@link JdbcTemplate}.
 * Administra la persistencia de preguntas junto con las ponderaciones especificas
 * asignadas a cada item de respuesta.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see PreguntaDAO
 * @see Pregunta
 */
@Repository
public class PreguntaDAOImpl implements PreguntaDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Pregunta> preguntaMapper = (rs, rowNum) -> {
        Competencia comp = new Competencia(rs.getInt("id_competencia"), rs.getString("nombre_competencia"));
        Factor factor = new Factor(rs.getInt("id_factor"), rs.getString("nombre_factor"), comp);
        OpcionRespuesta opcion = new OpcionRespuesta();
        opcion.setIdOpcion(rs.getInt("id_opcion"));
        opcion.setNombre(rs.getString("nombre_opcion"));
        opcion.setDescripcion(rs.getString("desc_opcion"));

        return new Pregunta(
                rs.getInt("id_pregunta"),
                rs.getString("nombre"),
                rs.getString("texto_pregunta"),
                rs.getString("descripcion"),
                factor,
                opcion
        );
    };

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public PreguntaDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca una pregunta activa por su identificador unico, incluyendo sus items y ponderaciones.
     *
     * @param id identificador numerico de la pregunta
     * @return instancia de {@link Pregunta} o {@code null} si no existe
     */
    @Override
    public Pregunta buscarPorId(int id) {
        String sql = "SELECT p.id_pregunta, p.nombre, p.texto_pregunta, p.descripcion, " +
                "f.id_factor, f.nombre AS nombre_factor, " +
                "c.id_competencia, c.nombre AS nombre_competencia, " +
                "o.id_opcion, o.nombre AS nombre_opcion, o.descripcion AS desc_opcion " +
                "FROM pregunta p " +
                "JOIN factor f ON p.id_factor = f.id_factor " +
                "JOIN competencia c ON f.id_competencia = c.id_competencia " +
                "JOIN opcion_respuesta o ON p.id_opcion = o.id_opcion " +
                "WHERE p.id_pregunta = ? AND p.eliminado = FALSE";
        List<Pregunta> lista = jdbcTemplate.query(sql, preguntaMapper, id);
        if (lista.isEmpty()) {
            return null;
        }
        Pregunta pregunta = lista.get(0);
        cargarItemsConPonderacion(pregunta);
        return pregunta;
    }

    /**
     * Busca preguntas activas filtrando por competencia, factor y coincidencia parcial en el nombre.
     *
     * @param competencia competencia a filtrar (puede ser {@code null})
     * @param factor factor a filtrar (puede ser {@code null})
     * @param nombre texto parcial contenido en el nombre de la pregunta (puede ser {@code null})
     * @return lista de {@link Pregunta} coincidentes
     */
    @Override
    public List<Pregunta> buscarPorCriterios(Competencia competencia, Factor factor, String nombre) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.id_pregunta, p.nombre, p.texto_pregunta, p.descripcion, " +
                        "f.id_factor, f.nombre AS nombre_factor, " +
                        "c.id_competencia, c.nombre AS nombre_competencia, " +
                        "o.id_opcion, o.nombre AS nombre_opcion, o.descripcion AS desc_opcion " +
                        "FROM pregunta p " +
                        "JOIN factor f ON p.id_factor = f.id_factor " +
                        "JOIN competencia c ON f.id_competencia = c.id_competencia " +
                        "JOIN opcion_respuesta o ON p.id_opcion = o.id_opcion " +
                        "WHERE p.eliminado = FALSE");
        List<Object> params = new ArrayList<>();

        if (competencia != null && competencia.getIdCompetencia() > 0) {
            sql.append(" AND c.id_competencia = ?");
            params.add(competencia.getIdCompetencia());
        }
        if (factor != null && factor.getIdFactor() > 0) {
            sql.append(" AND f.id_factor = ?");
            params.add(factor.getIdFactor());
        }
        if (nombre != null && !nombre.trim().isEmpty()) {
            sql.append(" AND UPPER(p.nombre) LIKE UPPER(?)");
            params.add("%" + nombre.trim() + "%");
        }

        sql.append(" ORDER BY c.nombre ASC, f.nombre ASC, p.nombre ASC");
        List<Pregunta> preguntas = jdbcTemplate.query(sql.toString(), preguntaMapper, params.toArray());
        for (Pregunta p : preguntas) {
            cargarItemsConPonderacion(p);
        }
        return preguntas;
    }

    /**
     * Verifica si ya existe una pregunta activa con el mismo nombre o el mismo enunciado
     * dentro de la combinacion de competencia y factor indicada.
     *
     * @param competencia competencia evaluada
     * @param factor factor evaluado
     * @param nombre nombre propuesto para la pregunta
     * @param textoPregunta enunciado propuesto para la pregunta
     * @return {@code true} si existe duplicado por nombre o texto; {@code false} en caso contrario
     */
    @Override
    public boolean existeDuplicada(Competencia competencia, Factor factor, String nombre, String textoPregunta) {
        String sql = "SELECT COUNT(*) FROM pregunta p " +
                "JOIN factor f ON p.id_factor = f.id_factor " +
                "WHERE p.eliminado = FALSE " +
                "AND f.id_competencia = ? " +
                "AND f.id_factor = ? " +
                "AND (UPPER(TRIM(p.nombre)) = UPPER(TRIM(?)) OR UPPER(TRIM(p.texto_pregunta)) = UPPER(TRIM(?)))";
        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class,
                competencia.getIdCompetencia(),
                factor.getIdFactor(),
                nombre != null ? nombre : "",
                textoPregunta != null ? textoPregunta : "");
        return count != null && count > 0;
    }

    /**
     * Verifica si otra pregunta activa del mismo factor ya usa el nombre indicado (CU022).
     *
     * @param factor factor de la pregunta
     * @param nombre nombre propuesto
     * @param idExcluida pregunta que se modifica, que no cuenta como duplicado
     * @return {@code true} si otra pregunta del factor tiene ese nombre
     */
    @Override
    public boolean existeNombreEnFactor(Factor factor, String nombre, int idExcluida) {
        return existeEnFactor("nombre", factor, nombre, idExcluida);
    }

    /**
     * Verifica si otra pregunta activa del mismo factor ya usa el texto indicado (CU022).
     *
     * @param factor factor de la pregunta
     * @param textoPregunta texto propuesto
     * @param idExcluida pregunta que se modifica, que no cuenta como duplicado
     * @return {@code true} si otra pregunta del factor tiene ese texto
     */
    @Override
    public boolean existeTextoEnFactor(Factor factor, String textoPregunta, int idExcluida) {
        return existeEnFactor("texto_pregunta", factor, textoPregunta, idExcluida);
    }

    /** La columna sale de los dos metodos de arriba, nunca del usuario. */
    private boolean existeEnFactor(String columna, Factor factor, String valor, int idExcluida) {
        String sql = "SELECT COUNT(*) FROM pregunta WHERE eliminado = FALSE AND id_factor = ? AND id_pregunta <> ? "
                + "AND UPPER(TRIM(" + columna + ")) = UPPER(TRIM(?))";
        Integer count = jdbcTemplate.queryForObject(
                sql, Integer.class, factor.getIdFactor(), idExcluida, valor != null ? valor : "");
        return count != null && count > 0;
    }

    /**
     * Cuenta la cantidad de preguntas activas asociadas a un factor especifico.
     *
     * @param idFactor identificador del factor
     * @return cantidad de preguntas activas del factor
     */
    @Override
    public int contarPorFactor(int idFactor) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM pregunta WHERE id_factor = ? AND eliminado = FALSE",
                Integer.class, idFactor);
        return count != null ? count : 0;
    }

    /**
     * Persiste una nueva pregunta junto con las ponderaciones de sus items de respuesta.
     *
     * @param p instancia de {@link Pregunta} a guardar
     */
    @Override
    public void guardar(Pregunta p) {
        String sql = "INSERT INTO pregunta (nombre, texto_pregunta, descripcion, id_factor, id_opcion, eliminado) " +
                "VALUES (?, ?, ?, ?, ?, FALSE)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_pregunta"});
            ps.setString(1, p.getNombre());
            ps.setString(2, p.getTextoPregunta());
            ps.setString(3, p.getDescripcion());
            ps.setInt(4, p.getFactor().getIdFactor());
            ps.setInt(5, p.getOpcionDeRespuesta().getIdOpcion());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            p.setIdPregunta(keyHolder.getKey().intValue());
        }

        guardarPonderaciones(p);
    }

    /**
     * Actualiza los datos de una pregunta existente y sus ponderaciones por item.
     *
     * @param p instancia de {@link Pregunta} a actualizar
     */
    @Override
    public void actualizar(Pregunta p) {
        jdbcTemplate.update(
                "UPDATE pregunta SET nombre = ?, texto_pregunta = ?, descripcion = ?, id_factor = ?, id_opcion = ? " +
                        "WHERE id_pregunta = ?",
                p.getNombre(), p.getTextoPregunta(), p.getDescripcion(),
                p.getFactor().getIdFactor(), p.getOpcionDeRespuesta().getIdOpcion(), p.getIdPregunta());

        jdbcTemplate.update("DELETE FROM pregunta_item_ponderacion WHERE id_pregunta = ?", p.getIdPregunta());
        guardarPonderaciones(p);
    }

    /**
     * Realiza la baja logica de una pregunta en el sistema.
     *
     * @param p instancia de {@link Pregunta} a eliminar
     */
    @Override
    public void eliminar(Pregunta p) {
        jdbcTemplate.update("UPDATE pregunta SET eliminado = TRUE WHERE id_pregunta = ?", p.getIdPregunta());
    }

    private void guardarPonderaciones(Pregunta p) {
        if (p.getOpcionDeRespuesta() == null || p.getOpcionDeRespuesta().getItems() == null) {
            return;
        }
        int idOpcion = p.getOpcionDeRespuesta().getIdOpcion();
        for (ItemRespuesta item : p.getOpcionDeRespuesta().getItems()) {
            jdbcTemplate.update(
                    "INSERT INTO pregunta_item_ponderacion (id_pregunta, id_opcion, orden, ponderacion) VALUES (?, ?, ?, ?)",
                    p.getIdPregunta(), idOpcion, item.getOrden(), item.getPonderacion());
        }
    }

    private void cargarItemsConPonderacion(Pregunta pregunta) {
        String sql = "SELECT ir.orden, ir.descripcion, COALESCE(pip.ponderacion, ir.ponderacion) AS ponderacion " +
                "FROM item_respuesta ir " +
                "LEFT JOIN pregunta_item_ponderacion pip " +
                "  ON pip.id_opcion = ir.id_opcion AND pip.orden = ir.orden AND pip.id_pregunta = ? " +
                "WHERE ir.id_opcion = ? ORDER BY ir.orden ASC";
        List<ItemRespuesta> items = jdbcTemplate.query(sql, (rs, rowNum) -> new ItemRespuesta(
                        rs.getInt("orden"),
                        rs.getString("descripcion"),
                        rs.getDouble("ponderacion")),
                pregunta.getIdPregunta(), pregunta.getOpcionDeRespuesta().getIdOpcion());
        pregunta.getOpcionDeRespuesta().setItems(items);
    }
}