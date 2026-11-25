package ar.edu.utn.frsf.capitalhumano.dao;

import org.springframework.stereotype.Component;

/**
 * Fabrica centralizada de objetos de acceso a datos (Patron Factory Method) que provee
 * las implementaciones concretas de cada interfaz DAO respaldadas por JDBC.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see CandidatoDAO
 * @see PuestoDAO
 * @see CompetenciaDAO
 * @see FactorDAO
 * @see PreguntaDAO
 * @see CuestionarioDAO
 * @see EvaluacionDAO
 */
@Component
public class DAOFactory {

    private final EmpresaDAO empresaDAO;
    private final CandidatoDAO candidatoDAO;
    private final PuestoDAO puestoDAO;
    private final CompetenciaDAO competenciaDAO;
    private final FactorDAO factorDAO;
    private final OpcionRespuestaDAO opcionRespuestaDAO;
    private final PreguntaDAO preguntaDAO;
    private final CuestionarioDAO cuestionarioDAO;
    private final EvaluacionDAO evaluacionDAO;
    private final ResultadoEvaluacionDAO resultadoEvaluacionDAO;
    private final OrdenMeritoDAO ordenMeritoDAO;
    private final AuditoriaDAO auditoriaDAO;

    /**
     * Constructor con inyeccion de todas las implementaciones DAO gestionadas por Spring.
     *
     * @param empresaDAO implementacion de {@link EmpresaDAO}
     * @param candidatoDAO implementacion de {@link CandidatoDAO}
     * @param puestoDAO implementacion de {@link PuestoDAO}
     * @param competenciaDAO implementacion de {@link CompetenciaDAO}
     * @param factorDAO implementacion de {@link FactorDAO}
     * @param opcionRespuestaDAO implementacion de {@link OpcionRespuestaDAO}
     * @param preguntaDAO implementacion de {@link PreguntaDAO}
     * @param cuestionarioDAO implementacion de {@link CuestionarioDAO}
     * @param evaluacionDAO implementacion de {@link EvaluacionDAO}
     * @param resultadoEvaluacionDAO implementacion de {@link ResultadoEvaluacionDAO}
     * @param ordenMeritoDAO implementacion de {@link OrdenMeritoDAO}
     * @param auditoriaDAO implementacion de {@link AuditoriaDAO}
     */
    public DAOFactory(EmpresaDAO empresaDAO,
                      CandidatoDAO candidatoDAO,
                      PuestoDAO puestoDAO,
                      CompetenciaDAO competenciaDAO,
                      FactorDAO factorDAO,
                      OpcionRespuestaDAO opcionRespuestaDAO,
                      PreguntaDAO preguntaDAO,
                      CuestionarioDAO cuestionarioDAO,
                      EvaluacionDAO evaluacionDAO,
                      ResultadoEvaluacionDAO resultadoEvaluacionDAO,
                      OrdenMeritoDAO ordenMeritoDAO,
                      AuditoriaDAO auditoriaDAO) {
        this.empresaDAO = empresaDAO;
        this.candidatoDAO = candidatoDAO;
        this.puestoDAO = puestoDAO;
        this.competenciaDAO = competenciaDAO;
        this.factorDAO = factorDAO;
        this.opcionRespuestaDAO = opcionRespuestaDAO;
        this.preguntaDAO = preguntaDAO;
        this.cuestionarioDAO = cuestionarioDAO;
        this.evaluacionDAO = evaluacionDAO;
        this.resultadoEvaluacionDAO = resultadoEvaluacionDAO;
        this.ordenMeritoDAO = ordenMeritoDAO;
        this.auditoriaDAO = auditoriaDAO;
    }

    /**
     * Obtiene el DAO de empresas.
     *
     * @return implementacion de {@link EmpresaDAO}
     */
    public EmpresaDAO getEmpresaDAO() {
        return empresaDAO;
    }

    /**
     * Obtiene el DAO de candidatos.
     *
     * @return implementacion de {@link CandidatoDAO}
     */
    public CandidatoDAO getCandidatoDAO() {
        return candidatoDAO;
    }

    /**
     * Obtiene el DAO de puestos.
     *
     * @return implementacion de {@link PuestoDAO}
     */
    public PuestoDAO getPuestoDAO() {
        return puestoDAO;
    }

    /**
     * Obtiene el DAO de competencias.
     *
     * @return implementacion de {@link CompetenciaDAO}
     */
    public CompetenciaDAO getCompetenciaDAO() {
        return competenciaDAO;
    }

    /**
     * Obtiene el DAO de factores.
     *
     * @return implementacion de {@link FactorDAO}
     */
    public FactorDAO getFactorDAO() {
        return factorDAO;
    }

    /**
     * Obtiene el DAO de opciones de respuesta.
     *
     * @return implementacion de {@link OpcionRespuestaDAO}
     */
    public OpcionRespuestaDAO getOpcionRespuestaDAO() {
        return opcionRespuestaDAO;
    }

    /**
     * Obtiene el DAO de preguntas.
     *
     * @return implementacion de {@link PreguntaDAO}
     */
    public PreguntaDAO getPreguntaDAO() {
        return preguntaDAO;
    }

    /**
     * Obtiene el DAO de cuestionarios.
     *
     * @return implementacion de {@link CuestionarioDAO}
     */
    public CuestionarioDAO getCuestionarioDAO() {
        return cuestionarioDAO;
    }

    /**
     * Obtiene el DAO de evaluaciones.
     *
     * @return implementacion de {@link EvaluacionDAO}
     */
    public EvaluacionDAO getEvaluacionDAO() {
        return evaluacionDAO;
    }

    /**
     * Obtiene el DAO de resultados de evaluacion.
     *
     * @return implementacion de {@link ResultadoEvaluacionDAO}
     */
    public ResultadoEvaluacionDAO getResultadoEvaluacionDAO() {
        return resultadoEvaluacionDAO;
    }

    /**
     * Obtiene el DAO de ordenes de merito.
     *
     * @return implementacion de {@link OrdenMeritoDAO}
     */
    public OrdenMeritoDAO getOrdenMeritoDAO() {
        return ordenMeritoDAO;
    }

    /**
     * Obtiene el DAO de auditoria.
     *
     * @return implementacion de {@link AuditoriaDAO}
     */
    public AuditoriaDAO getAuditoriaDAO() {
        return auditoriaDAO;
    }
}
