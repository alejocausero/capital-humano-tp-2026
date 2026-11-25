package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.dto.EvaluacionDTO;
import ar.edu.utn.frsf.capitalhumano.dto.OrdenMeritoDTO;
import ar.edu.utn.frsf.capitalhumano.dto.OrdenMeritoItemDTO;
import ar.edu.utn.frsf.capitalhumano.dto.PuestoDTO;
import ar.edu.utn.frsf.capitalhumano.exception.NegocioException;
import ar.edu.utn.frsf.capitalhumano.model.Candidato;
import ar.edu.utn.frsf.capitalhumano.model.Cuestionario;
import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.OrdenMerito;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import ar.edu.utn.frsf.capitalhumano.model.ResultadoEvaluacion;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador de negocio (Singleton) encargado de buscar puestos evaluados, recuperar
 * sus evaluaciones y generar de forma inmutable el reporte de Orden de Merito (CU028),
 * clasificando a los candidatos en aprobados ordenados por puntaje, no aprobados
 * y resto agrupado por estado del cuestionario.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see OrdenMerito
 * @see OrdenMeritoDTO
 * @see ResultadoEvaluacion
 * @see DAOFactory
 */
@Service
public class GestorOrdenMerito {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter FORMATO_FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static GestorOrdenMerito instancia;
    private final DAOFactory daoFactory;

    /**
     * Constructor con inyeccion de {@link DAOFactory}.
     *
     * @param daoFactory fabrica de objetos de acceso a datos
     */
    public GestorOrdenMerito(DAOFactory daoFactory) {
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
     * Obtiene la instancia unica de {@link GestorOrdenMerito} (Patron Singleton).
     *
     * @return instancia unica del gestor
     */
    public static GestorOrdenMerito getInstancia() {
        return instancia;
    }

    /**
     * Busca puestos que coincidan con al menos un criterio de filtrado (codigo, nombre o empresa)
     * e informa para cada uno la cantidad total de candidatos y evaluaciones completas (Paso 4 del CU028).
     *
     * @param codigo filtro parcial por codigo de puesto (opcional)
     * @param nombre filtro parcial por nombre de puesto (opcional)
     * @param idEmpresa identificador de empresa (opcional)
     * @return lista de {@link PuestoDTO} coincidentes
     * @exception NegocioException si no se ingreso ningun criterio de busqueda
     */
    public List<PuestoDTO> buscarPuestosConEvaluaciones(String codigo, String nombre, Integer idEmpresa) {
        boolean tieneCodigo = codigo != null && !codigo.trim().isEmpty();
        boolean tieneNombre = nombre != null && !nombre.trim().isEmpty();
        boolean tieneEmpresa = idEmpresa != null && idEmpresa > 0;

        if (!tieneCodigo && !tieneNombre && !tieneEmpresa) {
            throw new NegocioException("Debe completar al menos un criterio de busqueda (Codigo, Nombre del Puesto o Empresa).");
        }

        Empresa empresa = tieneEmpresa ? daoFactory.getEmpresaDAO().buscarPorId(idEmpresa) : null;
        List<Puesto> puestos = daoFactory.getPuestoDAO().buscar(codigo, nombre, empresa);

        List<PuestoDTO> resultado = new ArrayList<>();
        for (Puesto p : puestos) {
            List<Evaluacion> todas = daoFactory.getEvaluacionDAO().buscarPorPuesto(p);
            List<Evaluacion> completas = daoFactory.getEvaluacionDAO().buscarCompletasPorPuesto(p);

            PuestoDTO dto = new PuestoDTO();
            dto.setCodigo(p.getCodigo());
            dto.setNombre(p.getNombre());
            dto.setDescripcion(p.getDescripcion());
            if (p.getEmpresa() != null) {
                dto.setIdEmpresa(p.getEmpresa().getIdEmpresa());
                dto.setEmpresa(p.getEmpresa().getNombre());
            }
            dto.setCantidadCandidatos(todas.size());
            dto.setEvaluacionesCompletas(completas.size());
            resultado.add(dto);
        }
        return resultado;
    }

    /**
     * Busca puestos filtrando por entidades de dominio.
     *
     * @param codigo filtro parcial por codigo
     * @param nombre filtro parcial por nombre
     * @param empresa entidad {@link Empresa}
     * @return lista de {@link Puesto} coincidentes
     */
    public List<Puesto> buscarPuestosConEvaluaciones(String codigo, String nombre, Empresa empresa) {
        return daoFactory.getPuestoDAO().buscar(codigo, nombre, empresa);
    }

    /**
     * Verifica si un puesto posee al menos una evaluacion registrada en el sistema (Paso 5 / Flujo 6.A del CU028).
     *
     * @param codigoPuesto codigo identificador del puesto
     * @return {@code true} si posee evaluaciones; {@code false} en caso contrario
     * @exception NegocioException si el puesto no existe
     */
    public boolean puestoTieneEvaluaciones(String codigoPuesto) {
        Puesto puesto = obtenerPuestoValido(codigoPuesto);
        return puestoTieneEvaluaciones(puesto);
    }

    /**
     * Verifica si una entidad {@link Puesto} posee evaluaciones registradas.
     *
     * @param p instancia de {@link Puesto}
     * @return {@code true} si existen evaluaciones para el puesto
     */
    public boolean puestoTieneEvaluaciones(Puesto p) {
        if (p == null) {
            return false;
        }
        return !daoFactory.getEvaluacionDAO().buscarPorPuesto(p).isEmpty();
    }

    /**
     * Recupera todas las evaluaciones asociadas a un puesto en formato {@link EvaluacionDTO}
     * para que el consultor seleccione cuales incluir o elija TODAS (Paso 6 del CU028).
     *
     * @param codigoPuesto codigo identificador del puesto
     * @return lista de {@link EvaluacionDTO} del puesto
     * @exception NegocioException si el puesto no existe o no posee evaluaciones
     */
    public List<EvaluacionDTO> obtenerEvaluacionesDePuestoDTO(String codigoPuesto) {
        Puesto puesto = obtenerPuestoValido(codigoPuesto);
        List<Evaluacion> evaluaciones = obtenerEvaluacionesDePuesto(puesto);
        if (evaluaciones.isEmpty()) {
            throw new NegocioException("El puesto seleccionado no posee evaluaciones registradas.");
        }
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        return evaluaciones.stream().map(ev -> {
            EvaluacionDTO dto = new EvaluacionDTO();
            dto.setIdEvaluacion(ev.getIdEvaluacion());
            if (ev.getCandidato() != null) {
                dto.setNroCandidato(ev.getCandidato().getNroCandidato());
                dto.setApellidoCandidato(ev.getCandidato().getApellido());
                dto.setNombreCandidato(ev.getCandidato().getNombre());
                dto.setTipoDocumento(ev.getCandidato().getTipoDocumento());
                dto.setNroDocumento(ev.getCandidato().getNroDocumento());
            }
            String estado = ev.getCuestionario() != null ? ev.getCuestionario().getEstado() : ev.getEstado();
            dto.setEstado(estado);
            if (ev.getFechaFinalizacion() != null) {
                dto.setFechaFinalizacion(sdf.format(ev.getFechaFinalizacion()));
            }
            return dto;
        }).collect(Collectors.toList());
    }

    /**
     * Recupera las entidades {@link Evaluacion} asociadas a un puesto.
     *
     * @param p instancia de {@link Puesto}
     * @return lista de {@link Evaluacion}
     */
    public List<Evaluacion> obtenerEvaluacionesDePuesto(Puesto p) {
        return daoFactory.getEvaluacionDAO().buscarPorPuesto(p);
    }

    /**
     * Emite y persiste el Orden de Merito para un puesto y un subconjunto de evaluaciones
     * (o todas si la lista de identificadores es nula o vacia), retornando el reporte
     * estructurado en {@link OrdenMeritoDTO} (Pasos 6 a 10 del CU028).
     *
     * @param codigoPuesto codigo identificador del puesto
     * @param idsEvaluaciones identificadores de las evaluaciones seleccionadas (vacio o {@code null} implica TODAS)
     * @param emisor nombre o identificador del consultor que emite el reporte
     * @return {@link OrdenMeritoDTO} con aprobados ordenados por puntaje, no aprobados y resto agrupado por estado
     * @exception NegocioException si el puesto no tiene evaluaciones
     */
    @Transactional
    public OrdenMeritoDTO emitirOrdenMerito(String codigoPuesto, List<Integer> idsEvaluaciones, String emisor) {
        Puesto puesto = obtenerPuestoValido(codigoPuesto);
        List<Evaluacion> todas = daoFactory.getEvaluacionDAO().buscarPorPuesto(puesto);
        if (todas.isEmpty()) {
            throw new NegocioException("El puesto seleccionado no posee evaluaciones para emitir el orden de merito.");
        }

        List<Evaluacion> seleccionadas;
        if (idsEvaluaciones == null || idsEvaluaciones.isEmpty()) {
            seleccionadas = todas;
        } else {
            seleccionadas = new ArrayList<>();
            for (Integer idEval : idsEvaluaciones) {
                Evaluacion ev = daoFactory.getEvaluacionDAO().buscarPorId(idEval);
                if (ev != null && ev.getPuesto() != null
                        && ev.getPuesto().getCodigo().equalsIgnoreCase(puesto.getCodigo())) {
                    seleccionadas.add(ev);
                }
            }
            if (seleccionadas.isEmpty()) {
                throw new NegocioException("Debe seleccionar al menos una evaluacion valida del puesto.");
            }
        }

        OrdenMerito orden = generarOrdenMerito(puesto, seleccionadas, emisor);
        return convertirAOrdenMeritoDTO(orden);
    }

    /**
     * Genera y persiste la entidad {@link OrdenMerito} a partir del puesto y las evaluaciones recibidas.
     *
     * @param puesto puesto evaluado
     * @param evaluaciones evaluaciones a incluir en el orden de merito
     * @return entidad {@link OrdenMerito} persistida
     */
    @Transactional
    public OrdenMerito generarOrdenMerito(Puesto puesto, List<Evaluacion> evaluaciones) {
        return generarOrdenMerito(puesto, evaluaciones, "CONSULTOR");
    }

    private OrdenMerito generarOrdenMerito(Puesto puesto, List<Evaluacion> evaluaciones, String emisor) {
        Puesto puestoFresco = obtenerPuestoValido(puesto.getCodigo());
        List<ResultadoEvaluacion> aprobados = new ArrayList<>();
        List<ResultadoEvaluacion> noAlcanzaron = new ArrayList<>();
        List<Evaluacion> noCompletas = new ArrayList<>();

        clasificarCandidatos(evaluaciones, aprobados, noAlcanzaron, noCompletas);
        ordenarAprobadosPorPuntaje(aprobados);
        ordenarAprobadosPorPuntaje(noAlcanzaron);
        agruparRestoPorEstado(noCompletas);

        OrdenMerito orden = crearOrdenMerito(puestoFresco, evaluaciones, aprobados, noAlcanzaron, noCompletas, emisor);
        daoFactory.getOrdenMeritoDAO().guardar(orden);
        return orden;
    }

    private void clasificarCandidatos(List<Evaluacion> evaluaciones,
                                      List<ResultadoEvaluacion> aprobados,
                                      List<ResultadoEvaluacion> noAlcanzaron,
                                      List<Evaluacion> noCompletas) {
        for (Evaluacion evRef : evaluaciones) {
            Evaluacion ev = daoFactory.getEvaluacionDAO().buscarPorId(evRef.getIdEvaluacion());
            if (ev == null) {
                continue;
            }
            String estado = ev.getCuestionario() != null ? ev.getCuestionario().getEstado() : ev.getEstado();
            if ("Completo".equalsIgnoreCase(estado)) {
                ResultadoEvaluacion res = daoFactory.getResultadoEvaluacionDAO()
                        .buscarPorEvaluacion(ev.getIdEvaluacion());
                if (res == null) {
                    res = new ResultadoEvaluacion(ev);
                    res.calcularResultado();
                    daoFactory.getResultadoEvaluacionDAO().guardar(res);
                } else {
                    res.setEvaluacion(ev);
                }

                if (res.isAprobado()) {
                    aprobados.add(res);
                } else {
                    noAlcanzaron.add(res);
                }
            } else {
                noCompletas.add(ev);
            }
        }
    }

    private void ordenarAprobadosPorPuntaje(List<ResultadoEvaluacion> lista) {
        lista.sort(Comparator.comparingDouble(ResultadoEvaluacion::getPuntajeTotal).reversed());
    }

    private void agruparRestoPorEstado(List<Evaluacion> resto) {
        resto.sort(ordenDelResto());
    }

    /** Criterio del resto de los candidatos: agrupados por estado y, dentro de cada estado, por apellido. */
    private static Comparator<Evaluacion> ordenDelResto() {
        return Comparator.comparing((Evaluacion ev) -> {
            String estado = ev.getCuestionario() != null ? ev.getCuestionario().getEstado() : ev.getEstado();
            return estado != null ? estado : "";
        }).thenComparing(ev -> ev.getCandidato() != null ? ev.getCandidato().getApellido() : "");
    }

    private OrdenMerito crearOrdenMerito(Puesto puesto,
                                         List<Evaluacion> evaluacionesIncluidas,
                                         List<ResultadoEvaluacion> aprobados,
                                         List<ResultadoEvaluacion> noAlcanzaron,
                                         List<Evaluacion> noCompletas,
                                         String emisor) {
        OrdenMerito orden = new OrdenMerito();
        orden.setFechaEmision(new Date());
        orden.setHoraEmision(LocalTime.now());
        orden.setEmisor(emisor != null && !emisor.isBlank() ? emisor : "CONSULTOR");
        orden.setPuesto(puesto);
        orden.setEmpresa(puesto.getEmpresa());
        orden.setCandidatosAprobados(aprobados);
        orden.setCandidatosNoAlcanzaron(noAlcanzaron);
        orden.setEvaluacionesIncluidas(evaluacionesIncluidas);

        List<Candidato> incompletos = noCompletas.stream()
                .map(Evaluacion::getCandidato)
                .collect(Collectors.toList());
        orden.setCandidatosIncompletos(incompletos);
        return orden;
    }

    private OrdenMeritoDTO convertirAOrdenMeritoDTO(OrdenMerito orden) {
        OrdenMeritoDTO dto = new OrdenMeritoDTO();
        dto.setIdOrden(orden.getIdOrden());
        dto.setFechaEmision(LocalDate.now().format(FORMATO_FECHA));
        dto.setHoraEmision(orden.getHoraEmision().format(FORMATO_HORA));
        dto.setEmisor(orden.getEmisor());
        if (orden.getPuesto() != null) {
            dto.setCodigoPuesto(orden.getPuesto().getCodigo());
            dto.setPuesto(orden.getPuesto().getNombre());
        }
        if (orden.getEmpresa() != null) {
            dto.setEmpresa(orden.getEmpresa().getNombre());
        }

        int pos = 1;
        for (ResultadoEvaluacion re : orden.getCandidatosAprobados()) {
            OrdenMeritoItemDTO item = construirItemDTO(re.getEvaluacion(), re.getPuntajeTotal(), pos++);
            dto.getAprobados().add(item);
        }

        for (ResultadoEvaluacion re : orden.getCandidatosNoAlcanzaron()) {
            OrdenMeritoItemDTO item = construirItemDTO(re.getEvaluacion(), re.getPuntajeTotal(), null);
            dto.getNoAlcanzaron().add(item);
        }

        List<Integer> idsYaListados = new ArrayList<>();
        orden.getCandidatosAprobados().forEach(r -> idsYaListados.add(r.getEvaluacion().getIdEvaluacion()));
        orden.getCandidatosNoAlcanzaron().forEach(r -> idsYaListados.add(r.getEvaluacion().getIdEvaluacion()));

        List<Evaluacion> resto = new ArrayList<>();
        for (Evaluacion ev : orden.getEvaluacionesIncluidas()) {
            if (!idsYaListados.contains(ev.getIdEvaluacion())) {
                resto.add(ev);
            }
        }
        resto.sort(ordenDelResto());
        for (Evaluacion ev : resto) {
            dto.getRestoPorEstado().add(construirItemDTO(ev, null, null));
        }
        return dto;
    }

    private OrdenMeritoItemDTO construirItemDTO(Evaluacion ev, Double puntajeTotal, Integer posicion) {
        OrdenMeritoItemDTO item = new OrdenMeritoItemDTO();
        item.setPosicion(posicion);
        if (ev.getCandidato() != null) {
            item.setNroCandidato(ev.getCandidato().getNroCandidato());
            item.setTipoDocumento(ev.getCandidato().getTipoDocumento());
            item.setNroDocumento(ev.getCandidato().getNroDocumento());
            item.setApellido(ev.getCandidato().getApellido());
            item.setNombre(ev.getCandidato().getNombre());
        }
        Cuestionario cuest = ev.getCuestionario();
        String estado = cuest != null ? cuest.getEstado() : ev.getEstado();
        item.setEstado(estado);

        if ("Completo".equalsIgnoreCase(estado)) {
            item.setPuntajeTotal(puntajeTotal);
        } else {
            item.setPuntajeTotal(null);
        }

        if (cuest != null) {
            if (cuest.getFechaInicio() != null) {
                item.setFechaInicio(cuest.getFechaInicio().format(FORMATO_FECHA_HORA));
            }
            if (cuest.getFechaFin() != null) {
                item.setFechaFin(cuest.getFechaFin().format(FORMATO_FECHA_HORA));
            }
            if (cuest.getUltimoIngreso() != null) {
                item.setUltimoIngreso(cuest.getUltimoIngreso().format(FORMATO_FECHA_HORA));
            }
            item.setCantidadAccesos(cuest.getCantidadAccesos());
        }
        return item;
    }

    private Puesto obtenerPuestoValido(String codigoPuesto) {
        if (codigoPuesto == null || codigoPuesto.trim().isEmpty()) {
            throw new NegocioException("Debe seleccionar un puesto valido.");
        }
        Puesto puesto = daoFactory.getPuestoDAO().buscarPorCodigo(codigoPuesto.trim());
        if (puesto == null) {
            throw new NegocioException("No se encontro el puesto con codigo: " + codigoPuesto);
        }
        return puesto;
    }
}