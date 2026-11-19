package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.exception.NegocioException;
import ar.edu.utn.frsf.capitalhumano.model.CaracteristicaPuesto;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador de negocio (Singleton) responsable de administrar la consulta de
 * {@link Competencia}, {@link Factor} y {@link OpcionRespuesta}, asi como de verificar
 * que las competencias asociadas a un {@link Puesto} cumplan las condiciones minimas
 * para ser evaluadas.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Competencia
 * @see Factor
 * @see OpcionRespuesta
 * @see DAOFactory
 */
@Service
public class GestorCompetencia {

    private static GestorCompetencia instancia;
    private final DAOFactory daoFactory;

    /**
     * Constructor con inyeccion de {@link DAOFactory}.
     *
     * @param daoFactory fabrica de objetos de acceso a datos
     */
    public GestorCompetencia(DAOFactory daoFactory) {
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
     * Obtiene la instancia unica de {@link GestorCompetencia} (Patron Singleton).
     *
     * @return instancia unica del gestor
     */
    public static GestorCompetencia getInstancia() {
        return instancia;
    }

    /**
     * Recupera el catalogo completo de competencias disponibles en el sistema.
     *
     * @return lista de {@link Competencia}
     */
    public List<Competencia> obtenerCompetencias() {
        return daoFactory.getCompetenciaDAO().buscarTodos();
    }

    /**
     * Busca una competencia especifica por su identificador unico.
     *
     * @param idCompetencia identificador de la competencia
     * @return instancia de {@link Competencia}
     * @exception NegocioException si la competencia no existe
     */
    public Competencia obtenerCompetenciaPorId(int idCompetencia) {
        Competencia comp = daoFactory.getCompetenciaDAO().buscarPorId(idCompetencia);
        if (comp == null) {
            throw new NegocioException("La competencia seleccionada no existe en el sistema.");
        }
        return comp;
    }

    /**
     * Recupera los factores asociados a una competencia determinada.
     *
     * @param c instancia de {@link Competencia}
     * @return lista de {@link Factor} pertenecientes a la competencia
     */
    public List<Factor> obtenerFactoresPorCompetencia(Competencia c) {
        if (c == null) {
            return List.of();
        }
        return daoFactory.getFactorDAO().buscarPorCompetencia(c);
    }

    /**
     * Busca un factor especifico por su identificador unico.
     *
     * @param idFactor identificador del factor
     * @return instancia de {@link Factor}
     * @exception NegocioException si el factor no existe
     */
    public Factor obtenerFactorPorId(int idFactor) {
        Factor factor = daoFactory.getFactorDAO().buscarPorId(idFactor);
        if (factor == null) {
            throw new NegocioException("El factor seleccionado no existe en el sistema.");
        }
        return factor;
    }

    /**
     * Recupera todas las plantillas de opciones de respuesta con sus items ordenados.
     *
     * @return lista de {@link OpcionRespuesta}
     */
    public List<OpcionRespuesta> obtenerOpcionesRespuesta() {
        return daoFactory.getOpcionRespuestaDAO().buscarTodos();
    }

    /**
     * Busca una opcion de respuesta especifica por su identificador unico.
     *
     * @param idOpcion identificador de la opcion de respuesta
     * @return instancia de {@link OpcionRespuesta}
     * @exception NegocioException si la opcion de respuesta no existe
     */
    public OpcionRespuesta obtenerOpcionRespuestaPorId(int idOpcion) {
        OpcionRespuesta opcion = daoFactory.getOpcionRespuestaDAO().buscarPorId(idOpcion);
        if (opcion == null) {
            throw new NegocioException("La opcion de respuesta seleccionada no existe.");
        }
        return opcion;
    }

    /**
     * Obtiene la lista de competencias requeridas para un puesto a partir de su codigo.
     *
     * @param codigo codigo identificador del puesto
     * @return lista de {@link Competencia} asociadas al puesto
     * @exception NegocioException si el puesto no existe
     */
    public List<Competencia> obtenerCompetenciasPorPuesto(String codigo) {
        Puesto puesto = daoFactory.getPuestoDAO().buscarPorCodigo(codigo);
        if (puesto == null) {
            throw new NegocioException("No se encontro el puesto con codigo: " + codigo);
        }
        return obtenerCompetenciasDeCaracteristicas(puesto);
    }

    /**
     * Verifica que todas las competencias asignadas a un puesto posean al menos un factor
     * y que cada factor disponga de al menos 2 preguntas activas para poder construir el cuestionario
     * (Flujo 9.A del CU025).
     *
     * @param puesto instancia de {@link Puesto} a validar
     * @exception NegocioException si el puesto no tiene competencias o alguna competencia no es evaluable
     */
    public void validarCompetenciasEvaluables(Puesto puesto) {
        List<Competencia> competencias = obtenerCompetenciasDeCaracteristicas(puesto);
        if (competencias.isEmpty()) {
            throw new NegocioException("El puesto seleccionado no posee competencias asociadas para evaluar.");
        }

        List<String> competenciasInvalidas = new ArrayList<>();
        for (Competencia comp : competencias) {
            List<Factor> factores = obtenerFactoresPorCompetencia(comp);
            if (factores.isEmpty()) {
                competenciasInvalidas.add(comp.getNombre() + " (sin factores asociados)");
                continue;
            }
            boolean tieneFactorEvaluable = false;
            for (Factor factor : factores) {
                int cantPreguntas = daoFactory.getPreguntaDAO().contarPorFactor(factor.getIdFactor());
                if (cantPreguntas >= 2) {
                    tieneFactorEvaluable = true;
                    break;
                }
            }
            if (!tieneFactorEvaluable) {
                competenciasInvalidas.add(comp.getNombre() + " (ningun factor alcanza el minimo de 2 preguntas)");
            }
        }

        if (!competenciasInvalidas.isEmpty()) {
            throw new NegocioException(
                    "Las siguientes competencias del puesto no pueden ser evaluadas: "
                            + String.join("; ", competenciasInvalidas));
        }
    }

    private List<Competencia> obtenerCompetenciasDeCaracteristicas(Puesto puesto) {
        if (puesto == null || puesto.getCaracteristicas() == null) {
            return List.of();
        }
        return puesto.getCaracteristicas().stream()
                .map(CaracteristicaPuesto::getCompetencia)
                .collect(Collectors.toList());
    }
}