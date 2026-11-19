package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.PuestoDAO;
import ar.edu.utn.frsf.capitalhumano.model.CaracteristicaPuesto;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link PuestoDAO} utilizando {@link JdbcTemplate}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see PuestoDAO
 * @see Puesto
 * @see CaracteristicaPuesto
 */
@Repository
public class PuestoDAOImpl implements PuestoDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Puesto> puestoMapper = (rs, rowNum) -> {
        Empresa emp = new Empresa(rs.getInt("id_empresa"), rs.getString("nombre_empresa"));
        return new Puesto(
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("descripcion"),
                emp
        );
    };

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public PuestoDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca un puesto activo por su codigo identificador unico, cargando sus caracteristicas.
     *
     * @param codigo codigo del puesto
     * @return instancia de {@link Puesto} o {@code null} si no existe
     */
    @Override
    public Puesto buscarPorCodigo(String codigo) {
        String sql = "SELECT p.codigo, p.nombre, p.descripcion, e.id_empresa, e.nombre AS nombre_empresa " +
                "FROM puesto p JOIN empresa e ON p.id_empresa = e.id_empresa " +
                "WHERE UPPER(p.codigo) = UPPER(?) AND p.eliminado = FALSE";
        List<Puesto> lista = jdbcTemplate.query(sql, puestoMapper, codigo);
        if (lista.isEmpty()) {
            return null;
        }
        Puesto puesto = lista.get(0);
        cargarCaracteristicas(puesto);
        return puesto;
    }

    /**
     * Busca puestos activos filtrando por nombre y empresa.
     *
     * @param nombre filtro parcial por nombre de puesto
     * @param empresa empresa solicitante (puede ser {@code null})
     * @return lista de {@link Puesto} coincidentes
     */
    @Override
    public List<Puesto> buscar(String nombre, Empresa empresa) {
        return buscar(null, nombre, empresa);
    }

    /**
     * Busca puestos activos filtrando por codigo, nombre y empresa.
     *
     * @param codigo filtro parcial por codigo de puesto
     * @param nombre filtro parcial por nombre de puesto
     * @param empresa empresa solicitante (puede ser {@code null})
     * @return lista de {@link Puesto} coincidentes con sus caracteristicas
     */
    @Override
    public List<Puesto> buscar(String codigo, String nombre, Empresa empresa) {
        StringBuilder sql = new StringBuilder(
                "SELECT p.codigo, p.nombre, p.descripcion, e.id_empresa, e.nombre AS nombre_empresa " +
                        "FROM puesto p JOIN empresa e ON p.id_empresa = e.id_empresa " +
                        "WHERE p.eliminado = FALSE");
        List<Object> params = new ArrayList<>();

        if (codigo != null && !codigo.trim().isEmpty()) {
            sql.append(" AND UPPER(p.codigo) LIKE UPPER(?)");
            params.add("%" + codigo.trim() + "%");
        }
        if (nombre != null && !nombre.trim().isEmpty()) {
            sql.append(" AND UPPER(p.nombre) LIKE UPPER(?)");
            params.add("%" + nombre.trim() + "%");
        }
        if (empresa != null && empresa.getIdEmpresa() > 0) {
            sql.append(" AND p.id_empresa = ?");
            params.add(empresa.getIdEmpresa());
        }

        sql.append(" ORDER BY p.nombre ASC");
        List<Puesto> puestos = jdbcTemplate.query(sql.toString(), puestoMapper, params.toArray());
        for (Puesto p : puestos) {
            cargarCaracteristicas(p);
        }
        return puestos;
    }

    /**
     * Recupera todos los puestos activos registrados en el sistema.
     *
     * @return lista completa de {@link Puesto}
     */
    @Override
    public List<Puesto> buscarTodos() {
        return buscar(null, null, null);
    }

    /**
     * Persiste un nuevo puesto junto con sus caracteristicas de competencia.
     *
     * @param p instancia de {@link Puesto} a guardar
     */
    @Override
    public void guardar(Puesto p) {
        jdbcTemplate.update(
                "INSERT INTO puesto (codigo, nombre, descripcion, id_empresa, eliminado) VALUES (?, ?, ?, ?, FALSE)",
                p.getCodigo(), p.getNombre(), p.getDescripcion(), p.getEmpresa().getIdEmpresa());

        for (CaracteristicaPuesto cp : p.getCaracteristicas()) {
            jdbcTemplate.update(
                    "INSERT INTO caracteristica_puesto (codigo, id_competencia, puntaje_requerido) VALUES (?, ?, ?)",
                    p.getCodigo(), cp.getCompetencia().getIdCompetencia(), cp.getPonderacion());
        }
    }

    /**
     * Actualiza los datos de un puesto existente y reemplaza sus caracteristicas asociadas.
     *
     * @param p instancia de {@link Puesto} a actualizar
     */
    @Override
    public void actualizar(Puesto p) {
        jdbcTemplate.update(
                "UPDATE puesto SET nombre = ?, descripcion = ?, id_empresa = ? WHERE codigo = ?",
                p.getNombre(), p.getDescripcion(), p.getEmpresa().getIdEmpresa(), p.getCodigo());

        jdbcTemplate.update("DELETE FROM caracteristica_puesto WHERE codigo = ?", p.getCodigo());
        for (CaracteristicaPuesto cp : p.getCaracteristicas()) {
            jdbcTemplate.update(
                    "INSERT INTO caracteristica_puesto (codigo, id_competencia, puntaje_requerido) VALUES (?, ?, ?)",
                    p.getCodigo(), cp.getCompetencia().getIdCompetencia(), cp.getPonderacion());
        }
    }

    /**
     * Realiza la baja logica de un puesto en la base de datos.
     *
     * @param p instancia de {@link Puesto} a eliminar
     */
    @Override
    public void eliminar(Puesto p) {
        jdbcTemplate.update("UPDATE puesto SET eliminado = TRUE WHERE codigo = ?", p.getCodigo());
    }

    private void cargarCaracteristicas(Puesto puesto) {
        String sql = "SELECT c.id_competencia, c.nombre, cp.puntaje_requerido " +
                "FROM caracteristica_puesto cp " +
                "JOIN competencia c ON cp.id_competencia = c.id_competencia " +
                "WHERE cp.codigo = ? ORDER BY c.nombre ASC";
        List<CaracteristicaPuesto> caracs = jdbcTemplate.query(sql, (rs, rowNum) -> {
            Competencia comp = new Competencia(rs.getInt("id_competencia"), rs.getString("nombre"));
            return new CaracteristicaPuesto(comp, rs.getDouble("puntaje_requerido"));
        }, puesto.getCodigo());

        for (CaracteristicaPuesto cp : caracs) {
            puesto.agregarCaracteristica(cp);
        }
    }
}