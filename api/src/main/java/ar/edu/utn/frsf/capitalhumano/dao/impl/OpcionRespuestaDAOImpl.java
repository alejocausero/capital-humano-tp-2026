package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.OpcionRespuestaDAO;
import ar.edu.utn.frsf.capitalhumano.model.ItemRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Implementacion JDBC de {@link OpcionRespuestaDAO} utilizando {@link JdbcTemplate}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see OpcionRespuestaDAO
 * @see OpcionRespuesta
 * @see ItemRespuesta
 */
@Repository
public class OpcionRespuestaDAOImpl implements OpcionRespuestaDAO {

    private final JdbcTemplate jdbcTemplate;

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public OpcionRespuestaDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca una opcion de respuesta por su identificador unico junto con sus items ordenados.
     *
     * @param id identificador numerico de la opcion de respuesta
     * @return instancia de {@link OpcionRespuesta} o {@code null} si no existe
     */
    @Override
    public OpcionRespuesta buscarPorId(int id) {
        List<OpcionRespuesta> lista = jdbcTemplate.query(
                "SELECT id_opcion, nombre, descripcion FROM opcion_respuesta WHERE id_opcion = ?",
                (rs, rowNum) -> {
                    OpcionRespuesta op = new OpcionRespuesta();
                    op.setIdOpcion(rs.getInt("id_opcion"));
                    op.setNombre(rs.getString("nombre"));
                    op.setDescripcion(rs.getString("descripcion"));
                    return op;
                }, id);

        if (lista.isEmpty()) {
            return null;
        }
        OpcionRespuesta opcion = lista.get(0);
        opcion.setItems(cargarItems(opcion.getIdOpcion()));
        return opcion;
    }

    /**
     * Recupera todas las opciones de respuesta disponibles con sus respectivos items.
     *
     * @return lista completa de {@link OpcionRespuesta}
     */
    @Override
    public List<OpcionRespuesta> buscarTodos() {
        List<OpcionRespuesta> opciones = jdbcTemplate.query(
                "SELECT id_opcion, nombre, descripcion FROM opcion_respuesta ORDER BY nombre ASC",
                (rs, rowNum) -> {
                    OpcionRespuesta op = new OpcionRespuesta();
                    op.setIdOpcion(rs.getInt("id_opcion"));
                    op.setNombre(rs.getString("nombre"));
                    op.setDescripcion(rs.getString("descripcion"));
                    return op;
                });

        for (OpcionRespuesta op : opciones) {
            op.setItems(cargarItems(op.getIdOpcion()));
        }
        return opciones;
    }

    private List<ItemRespuesta> cargarItems(int idOpcion) {
        return jdbcTemplate.query(
                "SELECT orden, descripcion, ponderacion FROM item_respuesta WHERE id_opcion = ? ORDER BY orden ASC",
                (rs, rowNum) -> new ItemRespuesta(
                        rs.getInt("orden"),
                        rs.getString("descripcion"),
                        rs.getDouble("ponderacion")),
                idOpcion);
    }
}