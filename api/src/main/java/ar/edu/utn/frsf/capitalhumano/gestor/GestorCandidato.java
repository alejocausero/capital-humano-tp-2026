package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.dto.CandidatoGestionDTO;
import ar.edu.utn.frsf.capitalhumano.exception.NegocioException;
import ar.edu.utn.frsf.capitalhumano.model.Candidato;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador de negocio (Singleton) responsable de gestionar la busqueda de
 * {@link Candidato} y validar si poseen cuestionarios activos o en proceso
 * antes de iniciar una nueva evaluacion (CU025).
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Candidato
 * @see CandidatoGestionDTO
 * @see DAOFactory
 */
@Service
public class GestorCandidato {

    private static GestorCandidato instancia;
    private final DAOFactory daoFactory;

    /**
     * Constructor con inyeccion de {@link DAOFactory}.
     *
     * @param daoFactory fabrica de objetos de acceso a datos
     */
    public GestorCandidato(DAOFactory daoFactory) {
        this.daoFactory = daoFactory;
    }

    /**
     * Registra la instancia unica administrada por Spring para compatibilidad con {@link #getInstancia()}.
     */
    @PostConstruct
    private void initSingleton() {
        instancia = this;
    }

    /**
     * Obtiene la instancia unica de {@link GestorCandidato} (Patron Singleton).
     *
     * @return instancia unica del gestor
     */
    public static GestorCandidato getInstancia() {
        return instancia;
    }

    /**
     * Busca candidatos filtrando por apellido, nombre y/o numero de candidato,
     * informando ademas el estado de su cuestionario mas reciente.
     *
     * @param apellido filtro parcial por apellido (opcional)
     * @param nombre filtro parcial por nombre (opcional)
     * @param nro numero de candidato exacto (0 o negativo para no filtrar por numero)
     * @return lista de {@link CandidatoGestionDTO} coincidentes
     */
    public List<CandidatoGestionDTO> buscarCandidatos(String apellido, String nombre, int nro) {
        List<Candidato> candidatos = daoFactory.getCandidatoDAO().buscarPorCriterios(apellido, nombre, nro);
        return candidatos.stream().map(this::convertirAGestionDTO).collect(Collectors.toList());
    }

    /**
     * Obtiene una entidad {@link Candidato} por su numero identificador unico.
     *
     * @param nroCandidato numero identificador del candidato
     * @return instancia de {@link Candidato}
     * @exception NegocioException si el candidato no existe
     */
    public Candidato obtenerCandidato(int nroCandidato) {
        Candidato c = daoFactory.getCandidatoDAO().buscarPorNumero(nroCandidato);
        if (c == null) {
            throw new NegocioException("No se encontro el candidato numero: " + nroCandidato);
        }
        return c;
    }

    /**
     * Verifica si un candidato posee actualmente alguna evaluacion con cuestionario
     * en estado "Activo" o "En Proceso" (Flujo 6.A del CU025).
     *
     * @param c instancia de {@link Candidato} a verificar
     * @return {@code true} si tiene un cuestionario activo o en proceso; {@code false} en caso contrario
     */
    public boolean tieneCuestionarioActivo(Candidato c) {
        if (c == null) {
            return false;
        }
        List<Evaluacion> evaluaciones = daoFactory.getEvaluacionDAO().buscarPorCandidato(c);
        for (Evaluacion ev : evaluaciones) {
            String estado = ev.getCuestionario() != null ? ev.getCuestionario().getEstado() : ev.getEstado();
            if ("Activo".equalsIgnoreCase(estado) || "En Proceso".equalsIgnoreCase(estado)) {
                return true;
            }
        }
        return false;
    }

    private CandidatoGestionDTO convertirAGestionDTO(Candidato c) {
        CandidatoGestionDTO dto = new CandidatoGestionDTO();
        dto.setNroCandidato(c.getNroCandidato());
        dto.setApellido(c.getApellido());
        dto.setNombre(c.getNombre());
        dto.setTipoDocumento(c.getTipoDocumento());
        dto.setNroDocumento(c.getNroDocumento());
        dto.setEmail(c.getEmail());
        dto.setClaveIngreso(c.getClaveIngreso());

        List<Evaluacion> evals = daoFactory.getEvaluacionDAO().buscarPorCandidato(c);
        if (evals.isEmpty()) {
            dto.setEstadoCuestionario("Disponible");
        } else {
            Evaluacion ultima = evals.get(0);
            String estado = ultima.getCuestionario() != null
                    ? ultima.getCuestionario().getEstado() : ultima.getEstado();
            dto.setEstadoCuestionario(estado);
        }
        return dto;
    }
}