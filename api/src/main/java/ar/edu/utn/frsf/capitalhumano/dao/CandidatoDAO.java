package ar.edu.utn.frsf.capitalhumano.dao;

import ar.edu.utn.frsf.capitalhumano.model.Candidato;
import java.util.List;

/**
 * Interfaz de acceso a datos para la entidad {@link Candidato}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Candidato
 * @see DAOFactory
 */
public interface CandidatoDAO {

    /**
     * Busca un candidato por su numero identificador unico.
     *
     * @param nroCandidato numero de candidato
     * @return instancia de {@link Candidato} o {@code null} si no existe
     */
    Candidato buscarPorNumero(int nroCandidato);

    /**
     * Busca un candidato por su tipo y numero de documento.
     *
     * @param tipo tipo de documento (DNI, LE, LC, PP)
     * @param nro numero de documento
     * @return instancia de {@link Candidato} o {@code null} si no existe
     */
    Candidato buscarPorDocumento(String tipo, String nro);

    /**
     * Busca candidatos que coincidan con los criterios de filtrado ingresados.
     *
     * @param apellido filtro parcial por apellido (puede ser nulo o vacio)
     * @param nombre filtro parcial por nombre (puede ser nulo o vacio)
     * @param nro numero de candidato exacto (0 o negativo para ignorar filtro)
     * @return lista de {@link Candidato} coincidentes
     */
    List<Candidato> buscarPorCriterios(String apellido, String nombre, int nro);

    /**
     * Busca un candidato a partir de su clave de ingreso activa.
     *
     * @param clave clave alfanumerica de ingreso
     * @return instancia de {@link Candidato} o {@code null} si no coincide
     */
    Candidato buscarPorClaveIngreso(String clave);

    /**
     * Recupera todos los candidatos registrados en el sistema.
     *
     * @return lista completa de {@link Candidato}
     */
    List<Candidato> buscarTodos();

    /**
     * Persiste un nuevo candidato en la base de datos.
     *
     * @param c instancia de {@link Candidato} a guardar
     */
    void guardar(Candidato c);

    /**
     * Actualiza los datos de un candidato existente.
     *
     * @param c instancia de {@link Candidato} con los datos actualizados
     */
    void actualizar(Candidato c);

    /**
     * Elimina un candidato de la base de datos.
     *
     * @param c instancia de {@link Candidato} a eliminar
     */
    void eliminar(Candidato c);
}