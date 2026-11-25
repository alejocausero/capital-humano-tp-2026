package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.dto.CaracteristicaPuestoDTO;
import ar.edu.utn.frsf.capitalhumano.dto.PuestoDTO;
import ar.edu.utn.frsf.capitalhumano.exception.NegocioException;
import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador de negocio (Singleton) responsable de administrar la consulta y gestion
 * de {@link Puesto} y {@link Empresa} requeridos durante los casos de uso CU025 y CU028.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Puesto
 * @see PuestoDTO
 * @see Empresa
 * @see DAOFactory
 */
@Service
public class GestorPuesto {

    private static GestorPuesto instancia;
    private final DAOFactory daoFactory;

    /**
     * Constructor con inyeccion de {@link DAOFactory}.
     *
     * @param daoFactory fabrica de objetos de acceso a datos
     */
    public GestorPuesto(DAOFactory daoFactory) {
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
     * Obtiene la instancia unica de {@link GestorPuesto} (Patron Singleton).
     *
     * @return instancia unica del gestor
     */
    public static GestorPuesto getInstancia() {
        return instancia;
    }

    /**
     * Recupera todas las empresas registradas en el sistema.
     *
     * @return lista completa de {@link Empresa}
     */
    public List<Empresa> obtenerEmpresas() {
        return daoFactory.getEmpresaDAO().buscarTodos();
    }

    /**
     * Recupera todos los puestos activos con sus empresas y competencias asociadas
     * para poblar la pantalla de seleccion del CU025.
     *
     * @return lista de {@link PuestoDTO}
     */
    public List<PuestoDTO> obtenerPuestos() {
        return daoFactory.getPuestoDAO().buscarTodos().stream()
                .map(this::convertirAPuestoDTO)
                .collect(Collectors.toList());
    }

    /**
     * Busca puestos filtrando por codigo, nombre y empresa.
     *
     * @param codigo filtro parcial por codigo de puesto
     * @param nombre filtro parcial por nombre de puesto
     * @param empresa empresa solicitante (puede ser {@code null})
     * @return lista de entidades {@link Puesto} coincidentes
     */
    public List<Puesto> buscarPuestos(String codigo, String nombre, Empresa empresa) {
        return daoFactory.getPuestoDAO().buscar(codigo, nombre, empresa);
    }

    /**
     * Obtiene una entidad {@link Puesto} por su codigo identificador unico.
     *
     * @param codigo codigo del puesto
     * @return instancia de {@link Puesto}
     * @exception NegocioException si el puesto no existe
     */
    public Puesto obtenerPuesto(String codigo) {
        if (codigo == null || codigo.trim().isEmpty()) {
            throw new NegocioException("Debe seleccionar una funcion o puesto.");
        }
        Puesto puesto = daoFactory.getPuestoDAO().buscarPorCodigo(codigo.trim());
        if (puesto == null) {
            throw new NegocioException("No se encontro el puesto con codigo: " + codigo);
        }
        return puesto;
    }

    /**
     * Obtiene un puesto en formato {@link PuestoDTO} incluyendo el detalle de sus
     * competencias y ponderaciones minimas requeridas.
     *
     * @param codigo codigo del puesto
     * @return instancia de {@link PuestoDTO}
     * @exception NegocioException si el puesto no existe
     */
    public PuestoDTO obtenerPuestoDTO(String codigo) {
        return convertirAPuestoDTO(obtenerPuesto(codigo));
    }

    /**
     * Da de alta un nuevo puesto en el sistema.
     *
     * @param p entidad {@link Puesto} a registrar
     */
    @Transactional
    public void altaPuesto(Puesto p) {
        daoFactory.getPuestoDAO().guardar(p);
    }

    /**
     * Da de baja logicamente un puesto existente.
     *
     * @param p entidad {@link Puesto} a eliminar
     */
    @Transactional
    public void bajaPuesto(Puesto p) {
        daoFactory.getPuestoDAO().eliminar(p);
    }

    /**
     * Modifica los datos de un puesto existente.
     *
     * @param p entidad {@link Puesto} a actualizar
     */
    @Transactional
    public void modificarPuesto(Puesto p) {
        daoFactory.getPuestoDAO().actualizar(p);
    }

    /**
     * Verifica si ya existe un puesto registrado con el mismo codigo.
     *
     * @param p entidad {@link Puesto} a verificar
     * @return {@code true} si existe un duplicado; {@code false} en caso contrario
     */
    public boolean existePuestoDuplicado(Puesto p) {
        return p != null && daoFactory.getPuestoDAO().buscarPorCodigo(p.getCodigo()) != null;
    }

    /**
     * Indica si el puesto posee evaluaciones/cuestionarios generados.
     *
     * @param p entidad {@link Puesto} a consultar
     * @return {@code true} si tiene evaluaciones asociadas
     */
    public boolean tieneCuestionariosGenerados(Puesto p) {
        return estaEnUso(p);
    }

    /**
     * Indica si el puesto esta referenciado por alguna evaluacion en la base de datos.
     *
     * @param p entidad {@link Puesto} a consultar
     * @return {@code true} si posee evaluaciones registradas
     */
    public boolean estaEnUso(Puesto p) {
        if (p == null) {
            return false;
        }
        List<Evaluacion> evals = daoFactory.getEvaluacionDAO().buscarPorPuesto(p);
        return !evals.isEmpty();
    }

    private PuestoDTO convertirAPuestoDTO(Puesto p) {
        PuestoDTO dto = new PuestoDTO();
        dto.setCodigo(p.getCodigo());
        dto.setNombre(p.getNombre());
        dto.setDescripcion(p.getDescripcion());
        if (p.getEmpresa() != null) {
            dto.setIdEmpresa(p.getEmpresa().getIdEmpresa());
            dto.setEmpresa(p.getEmpresa().getNombre());
        }
        List<CaracteristicaPuestoDTO> comps = p.getCaracteristicas().stream()
                .map(cp -> new CaracteristicaPuestoDTO(
                        cp.getCompetencia().getIdCompetencia(),
                        cp.getCompetencia().getNombre(),
                        cp.getPonderacion()))
                .collect(Collectors.toList());
        dto.setCompetencias(comps);
        return dto;
    }
}