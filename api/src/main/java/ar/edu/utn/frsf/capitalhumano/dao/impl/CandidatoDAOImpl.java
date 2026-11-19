package ar.edu.utn.frsf.capitalhumano.dao.impl;

import ar.edu.utn.frsf.capitalhumano.dao.CandidatoDAO;
import ar.edu.utn.frsf.capitalhumano.model.Candidato;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;

/**
 * Implementacion JDBC de {@link CandidatoDAO} utilizando {@link JdbcTemplate}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see CandidatoDAO
 * @see Candidato
 */
@Repository
public class CandidatoDAOImpl implements CandidatoDAO {

    private final JdbcTemplate jdbcTemplate;

    private final RowMapper<Candidato> candidatoMapper = (rs, rowNum) -> new Candidato(
            rs.getInt("id_candidato"),
            rs.getString("nombre"),
            rs.getString("apellido"),
            rs.getString("tipo_documento"),
            rs.getString("nro_documento"),
            rs.getString("clave_ingreso"),
            rs.getString("email")
    );

    /**
     * Constructor con inyeccion de {@link JdbcTemplate}.
     *
     * @param jdbcTemplate plantilla JDBC configurada para PostgreSQL
     */
    public CandidatoDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    /**
     * Busca un candidato por su numero identificador unico.
     *
     * @param nroCandidato numero de candidato
     * @return instancia de {@link Candidato} o {@code null} si no existe
     */
    @Override
    public Candidato buscarPorNumero(int nroCandidato) {
        List<Candidato> lista = jdbcTemplate.query(
                "SELECT id_candidato, nombre, apellido, tipo_documento, nro_documento, clave_ingreso, email " +
                        "FROM candidato WHERE id_candidato = ?",
                candidatoMapper, nroCandidato);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Busca un candidato por su tipo y numero de documento.
     *
     * @param tipo tipo de documento (DNI, LE, LC, PP)
     * @param nro numero de documento
     * @return instancia de {@link Candidato} o {@code null} si no existe
     */
    @Override
    public Candidato buscarPorDocumento(String tipo, String nro) {
        List<Candidato> lista = jdbcTemplate.query(
                "SELECT id_candidato, nombre, apellido, tipo_documento, nro_documento, clave_ingreso, email " +
                        "FROM candidato WHERE UPPER(tipo_documento) = UPPER(?) AND nro_documento = ?",
                candidatoMapper, tipo, nro);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Busca candidatos filtrando por apellido, nombre y/o numero de candidato.
     *
     * @param apellido filtro parcial por apellido (criterio contiene)
     * @param nombre filtro parcial por nombre (criterio contiene)
     * @param nro numero exacto de candidato (ignorado si es menor o igual a 0)
     * @return lista de {@link Candidato} coincidentes
     */
    @Override
    public List<Candidato> buscarPorCriterios(String apellido, String nombre, int nro) {
        StringBuilder sql = new StringBuilder(
                "SELECT id_candidato, nombre, apellido, tipo_documento, nro_documento, clave_ingreso, email " +
                        "FROM candidato WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (apellido != null && !apellido.trim().isEmpty()) {
            sql.append(" AND UPPER(apellido) LIKE UPPER(?)");
            params.add("%" + apellido.trim() + "%");
        }
        if (nombre != null && !nombre.trim().isEmpty()) {
            sql.append(" AND UPPER(nombre) LIKE UPPER(?)");
            params.add("%" + nombre.trim() + "%");
        }
        if (nro > 0) {
            sql.append(" AND id_candidato = ?");
            params.add(nro);
        }

        sql.append(" ORDER BY apellido ASC, nombre ASC");
        return jdbcTemplate.query(sql.toString(), candidatoMapper, params.toArray());
    }

    /**
     * Busca un candidato por su clave de ingreso activa.
     *
     * @param clave clave alfanumerica de ingreso
     * @return instancia de {@link Candidato} o {@code null} si no coincide
     */
    @Override
    public Candidato buscarPorClaveIngreso(String clave) {
        List<Candidato> lista = jdbcTemplate.query(
                "SELECT id_candidato, nombre, apellido, tipo_documento, nro_documento, clave_ingreso, email " +
                        "FROM candidato WHERE clave_ingreso = ?",
                candidatoMapper, clave);
        return lista.isEmpty() ? null : lista.get(0);
    }

    /**
     * Recupera todos los candidatos registrados ordenados por apellido y nombre.
     *
     * @return lista completa de {@link Candidato}
     */
    @Override
    public List<Candidato> buscarTodos() {
        return jdbcTemplate.query(
                "SELECT id_candidato, nombre, apellido, tipo_documento, nro_documento, clave_ingreso, email " +
                        "FROM candidato ORDER BY apellido ASC, nombre ASC",
                candidatoMapper);
    }

    /**
     * Persiste un nuevo candidato en la base de datos y asigna su numero generado.
     *
     * @param c instancia de {@link Candidato} a guardar
     */
    @Override
    public void guardar(Candidato c) {
        String sql = "INSERT INTO candidato (nombre, apellido, tipo_documento, nro_documento, clave_ingreso, email) " +
                "VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, new String[]{"id_candidato"});
            ps.setString(1, c.getNombre());
            ps.setString(2, c.getApellido());
            ps.setString(3, c.getTipoDocumento());
            ps.setString(4, c.getNroDocumento());
            ps.setString(5, c.getClaveIngreso());
            ps.setString(6, c.getEmail());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            c.setNroCandidato(keyHolder.getKey().intValue());
        }
    }

    /**
     * Actualiza los datos personales y clave de ingreso de un candidato existente.
     *
     * @param c instancia de {@link Candidato} con los datos modificados
     */
    @Override
    public void actualizar(Candidato c) {
        jdbcTemplate.update(
                "UPDATE candidato SET nombre = ?, apellido = ?, clave_ingreso = ?, email = ? WHERE id_candidato = ?",
                c.getNombre(), c.getApellido(), c.getClaveIngreso(), c.getEmail(), c.getNroCandidato());
    }

    /**
     * Elimina un candidato de la base de datos.
     *
     * @param c instancia de {@link Candidato} a eliminar
     */
    @Override
    public void eliminar(Candidato c) {
        jdbcTemplate.update("DELETE FROM candidato WHERE id_candidato = ?", c.getNroCandidato());
    }
}