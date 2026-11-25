package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.dto.ItemRespuestaDTO;
import ar.edu.utn.frsf.capitalhumano.dto.PreguntaDTO;
import ar.edu.utn.frsf.capitalhumano.exception.NegocioException;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.ItemRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.Pregunta;
import ar.edu.utn.frsf.capitalhumano.model.RegistroAuditoria;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Controlador de negocio (Singleton) encargado de la gestion, busqueda, validacion,
 * alta, baja, modificacion y generacion asistida por IA de {@link Pregunta}
 * para los casos de uso CU020, CU021, CU022, CU023 y CU033.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Pregunta
 * @see PreguntaDTO
 * @see GestorCompetencia
 * @see DAOFactory
 */
@Service
public class GestorPregunta {

    private static final double SUMA_PONDERACIONES_REQUERIDA = 10.0;
    private static final double TOLERANCIA_DECIMALES = 0.001;
    private static final String ENTIDAD_AUDITORIA = "PREGUNTA";

    private static GestorPregunta instancia;
    private final DAOFactory daoFactory;
    private final GestorCompetencia gestorCompetencia;

    /**
     * Constructor con inyeccion de {@link DAOFactory} y {@link GestorCompetencia}.
     *
     * @param daoFactory fabrica de objetos de acceso a datos
     * @param gestorCompetencia gestor encargado de resolver competencias, factores y opciones
     */
    public GestorPregunta(DAOFactory daoFactory, GestorCompetencia gestorCompetencia) {
        this.daoFactory = daoFactory;
        this.gestorCompetencia = gestorCompetencia;
    }

    /**
     * Registra la instancia unica administrada por Spring para compatibilidad con {@link #getInstancia()}.
     */
    @PostConstruct
    private void initSingleton() {
        instancia = this;
    }

    /**
     * Obtiene la instancia unica de {@link GestorPregunta} (Patron Singleton).
     *
     * @return instancia unica del gestor
     */
    public static GestorPregunta getInstancia() {
        return instancia;
    }

    /**
     * Busca preguntas aplicando los criterios ingresados desde la interfaz de gestion (CU020).
     * Exige que se haya completado al menos un criterio de filtrado y resuelve las entidades
     * directamente por identificador.
     *
     * @param idCompetencia identificador de competencia (opcional)
     * @param idFactor identificador de factor (opcional)
     * @param nombre filtro parcial por nombre de pregunta (opcional)
     * @return lista de {@link PreguntaDTO} coincidentes
     * @exception NegocioException si no se ingreso ningun criterio de busqueda o el ID es invalido
     */
    public List<PreguntaDTO> buscarPreguntas(Integer idCompetencia, Integer idFactor, String nombre) {
        boolean tieneComp = idCompetencia != null && idCompetencia > 0;
        boolean tieneFact = idFactor != null && idFactor > 0;
        boolean tieneNombre = nombre != null && !nombre.trim().isEmpty();

        if (!tieneComp && !tieneFact && !tieneNombre) {
            throw new NegocioException("Debe ingresar al menos un criterio de busqueda (Competencia, Factor o Nombre).");
        }

        Competencia competencia = tieneComp ? gestorCompetencia.obtenerCompetenciaPorId(idCompetencia) : null;
        Factor factor = tieneFact ? gestorCompetencia.obtenerFactorPorId(idFactor) : null;

        if (competencia != null && factor != null
                && factor.getCompetencia().getIdCompetencia() != competencia.getIdCompetencia()) {
            throw new NegocioException("El factor seleccionado no pertenece a la competencia indicada.");
        }

        List<Pregunta> encontradas = buscarPreguntas(competencia, factor, nombre);
        return armarListaDTO(encontradas);
    }

    /**
     * Busca entidades {@link Pregunta} filtrando por competencia, factor y nombre parcial.
     *
     * @param competencia entidad {@link Competencia} (puede ser {@code null})
     * @param factor entidad {@link Factor} (puede ser {@code null})
     * @param nombre filtro parcial por nombre (puede ser {@code null})
     * @return lista de {@link Pregunta} coincidentes
     */
    public List<Pregunta> buscarPreguntas(Competencia competencia, Factor factor, String nombre) {
        return daoFactory.getPreguntaDAO().buscarPorCriterios(competencia, factor, nombre);
    }

    /**
     * Obtiene una entidad {@link Pregunta} por su identificador unico.
     *
     * @param id identificador numerico de la pregunta
     * @return instancia de {@link Pregunta}
     * @exception NegocioException si la pregunta no existe
     */
    public Pregunta obtenerPregunta(int id) {
        Pregunta p = daoFactory.getPreguntaDAO().buscarPorId(id);
        if (p == null) {
            throw new NegocioException("No se encontro la pregunta con identificador: " + id);
        }
        return p;
    }

    /**
     * Obtiene una pregunta en formato {@link PreguntaDTO} por su identificador unico.
     *
     * @param id identificador numerico de la pregunta
     * @return instancia de {@link PreguntaDTO}
     * @exception NegocioException si la pregunta no existe
     */
    public PreguntaDTO obtenerPreguntaDTO(int id) {
        return convertirADTO(obtenerPregunta(id));
    }

    /**
     * Registra una nueva pregunta en el sistema validando datos obligatorios, longitudes,
     * normalizacion a mayusculas, suma de ponderaciones igual a 10 y ausencia de duplicados (CU021).
     *
     * @param dto datos de la nueva pregunta provenientes de la capa de presentacion
     * @return {@link PreguntaDTO} persistido con su identificador generado
     * @exception NegocioException si alguna validacion de formato, ponderacion o duplicidad falla
     */
    @Transactional
    public PreguntaDTO altaPregunta(PreguntaDTO dto) {
        validarDatosAlta(dto);

        Competencia competencia = gestorCompetencia.obtenerCompetenciaPorId(dto.getIdCompetencia());
        Factor factor = gestorCompetencia.obtenerFactorPorId(dto.getIdFactor());
        if (factor.getCompetencia().getIdCompetencia() != competencia.getIdCompetencia()) {
            throw new NegocioException("El factor seleccionado no corresponde a la competencia elegida.");
        }

        OpcionRespuesta plantilla = gestorCompetencia.obtenerOpcionRespuestaPorId(dto.getIdOpcionRespuesta());
        List<ItemRespuesta> itemsPonderados = construirYValidarItemsPonderados(plantilla, dto.getItems());

        String nombreNormalizado = dto.getNombre().trim().toUpperCase();
        String textoNormalizado = dto.getTextoPregunta().trim().toUpperCase();
        String descNormalizada = dto.getDescripcion() != null ? dto.getDescripcion().trim().toUpperCase() : null;

        OpcionRespuesta opcionConfigurada = new OpcionRespuesta(
                plantilla.getIdOpcion(), plantilla.getNombre(), itemsPonderados);
        opcionConfigurada.setDescripcion(plantilla.getDescripcion());

        Pregunta nuevaPregunta = new Pregunta();
        nuevaPregunta.setNombre(nombreNormalizado);
        nuevaPregunta.setTextoPregunta(textoNormalizado);
        nuevaPregunta.setDescripcion(descNormalizada);
        nuevaPregunta.setFactor(factor);
        nuevaPregunta.setOpcionDeRespuesta(opcionConfigurada);

        if (existePreguntaDuplicada(nuevaPregunta)) {
            throw new NegocioException(
                    "Ya existe una pregunta registrada con el mismo nombre o enunciado para la competencia y factor seleccionados.");
        }

        altaPregunta(nuevaPregunta);
        return convertirADTO(nuevaPregunta);
    }

    /**
     * Persiste una entidad {@link Pregunta} ya validada en la base de datos.
     *
     * @param p entidad {@link Pregunta} a guardar
     */
    @Transactional
    public void altaPregunta(Pregunta p) {
        daoFactory.getPreguntaDAO().guardar(p);
    }

    /**
     * Modifica los datos de una pregunta existente (CU022).
     * La competencia y el factor son de solo lectura: se conservan los de la pregunta guardada aunque el DTO
     * traiga otros. Se validan TODAS las omisiones y TODAS las longitudes excedidas juntas (flujos 2.A y 2.B),
     * la suma de ponderaciones igual a 10 y que ninguna otra pregunta del factor tenga el mismo nombre o
     * el mismo texto (flujo 2.C), aclarando cual de las dos validaciones no se supero.
     * Los cuestionarios ya armados no cambian: guardan su propia copia de la pregunta.
     *
     * @param idPregunta identificador de la pregunta a modificar
     * @param dto datos modificados provenientes de la capa de presentacion
     * @return {@link PreguntaDTO} con la pregunta modificada
     * @exception NegocioException si la pregunta no existe o alguna validacion falla
     */
    @Transactional
    public PreguntaDTO modificarPregunta(int idPregunta, PreguntaDTO dto) {
        Pregunta pregunta = obtenerPregunta(idPregunta);
        validarDatosModificacion(dto);

        OpcionRespuesta plantilla = gestorCompetencia.obtenerOpcionRespuestaPorId(dto.getIdOpcionRespuesta());
        List<ItemRespuesta> itemsPonderados = construirYValidarItemsPonderados(plantilla, dto.getItems());
        OpcionRespuesta opcionConfigurada = new OpcionRespuesta(
                plantilla.getIdOpcion(), plantilla.getNombre(), itemsPonderados);
        opcionConfigurada.setDescripcion(plantilla.getDescripcion());

        String nombre = dto.getNombre().trim().toUpperCase();
        String texto = dto.getTextoPregunta().trim().toUpperCase();
        String descripcion = dto.getDescripcion() != null && !dto.getDescripcion().isBlank()
                ? dto.getDescripcion().trim().toUpperCase() : null;

        boolean nombreRepetido = daoFactory.getPreguntaDAO().existeNombreEnFactor(pregunta.getFactor(), nombre, idPregunta);
        boolean textoRepetido = daoFactory.getPreguntaDAO().existeTextoEnFactor(pregunta.getFactor(), texto, idPregunta);
        if (nombreRepetido || textoRepetido) {
            String cual = nombreRepetido && textoRepetido ? "el mismo nombre y la misma pregunta"
                    : nombreRepetido ? "el mismo nombre" : "la misma pregunta";
            throw new NegocioException("Ya existe una pregunta con " + cual
                    + " para la competencia y el factor de esta pregunta.");
        }

        pregunta.setNombre(nombre);
        pregunta.setTextoPregunta(texto);
        pregunta.setDescripcion(descripcion);
        pregunta.setOpcionDeRespuesta(opcionConfigurada);
        modificarPregunta(pregunta);
        return convertirADTO(pregunta);
    }

    /**
     * Actualiza una pregunta existente en el sistema.
     *
     * @param p entidad {@link Pregunta} con los datos modificados
     */
    @Transactional
    public void modificarPregunta(Pregunta p) {
        daoFactory.getPreguntaDAO().actualizar(p);
    }

    /**
     * Realiza la baja logica de una pregunta a partir de su identificador y deja el registro de
     * auditoria con el usuario y la fecha y hora de la eliminacion (requerimiento especial del CU023).
     * La baja y la auditoria se hacen en la misma transaccion: no hay baja sin registro.
     *
     * @param idPregunta identificador de la pregunta a eliminar
     * @param usuario usuario que realiza la baja
     * @return la pregunta dada de baja
     * @exception NegocioException si la pregunta no existe o no se indico el usuario
     */
    @Transactional
    public Pregunta bajaPregunta(int idPregunta, String usuario) {
        if (usuario == null || usuario.isBlank()) {
            throw new NegocioException("No se pudo identificar al usuario que realiza la baja.");
        }
        Pregunta p = obtenerPregunta(idPregunta);
        bajaPregunta(p);
        daoFactory.getAuditoriaDAO().registrar(new RegistroAuditoria(
                usuario.trim().toUpperCase(), RegistroAuditoria.ACCION_BAJA, ENTIDAD_AUDITORIA,
                String.valueOf(p.getIdPregunta()), "Baja de la pregunta " + p.getNombre()));
        return p;
    }

    /**
     * Realiza la baja logica de una entidad {@link Pregunta}.
     *
     * @param p entidad {@link Pregunta} a eliminar
     */
    @Transactional
    public void bajaPregunta(Pregunta p) {
        daoFactory.getPreguntaDAO().eliminar(p);
    }

    /**
     * Verifica si ya existe una pregunta activa con el mismo nombre o texto dentro
     * de la misma competencia y factor.
     *
     * @param p instancia de {@link Pregunta} a verificar
     * @return {@code true} si existe duplicado; {@code false} en caso contrario
     */
    public boolean existePreguntaDuplicada(Pregunta p) {
        if (p == null || p.getFactor() == null || p.getFactor().getCompetencia() == null) {
            return false;
        }
        return daoFactory.getPreguntaDAO().existeDuplicada(
                p.getFactor().getCompetencia(),
                p.getFactor(),
                p.getNombre(),
                p.getTextoPregunta());
    }

    /**
     * Genera una propuesta de pregunta asistida para la competencia y factor indicados (CU033).
     *
     * @param competencia competencia seleccionada
     * @param factor factor seleccionado
     * @return instancia de {@link Pregunta} autocompletada con ponderacion inicial valida
     */
    public Pregunta generarPreguntaConIA(Competencia competencia, Factor factor) {
        List<OpcionRespuesta> opciones = gestorCompetencia.obtenerOpcionesRespuesta();
        OpcionRespuesta opcionBase = opciones.isEmpty() ? null : opciones.get(0);

        Pregunta sugerida = new Pregunta();
        sugerida.setNombre(("PREGUNTA EVALUACION " + factor.getNombre()).toUpperCase());
        sugerida.setTextoPregunta(("INDIQUE SU GRADO DE ACUERDO RESPECTO A LA APLICACION DE PRACTICAS CLAVE EN "
                + factor.getNombre() + " DENTRO DE " + competencia.getNombre() + "?").toUpperCase());
        sugerida.setDescripcion(("GENERADA AUTOMATICAMENTE PARA " + competencia.getNombre()).toUpperCase());
        sugerida.setFactor(factor);
        sugerida.setOpcionDeRespuesta(opcionBase);
        return sugerida;
    }

    /**
     * Genera una propuesta de pregunta asistida en formato {@link PreguntaDTO} (CU033).
     *
     * @param idCompetencia identificador de competencia
     * @param idFactor identificador de factor
     * @return {@link PreguntaDTO} con campos sugeridos listos para revisar y guardar
     * @exception NegocioException si faltan parametros o no existen en el catalogo
     */
    public PreguntaDTO generarPreguntaConIADTO(int idCompetencia, int idFactor) {
        if (idCompetencia <= 0 || idFactor <= 0) {
            throw new NegocioException("Debe seleccionar Competencia y Factor para generar una pregunta con IA.");
        }
        Competencia comp = gestorCompetencia.obtenerCompetenciaPorId(idCompetencia);
        Factor fact = gestorCompetencia.obtenerFactorPorId(idFactor);
        return convertirADTO(generarPreguntaConIA(comp, fact));
    }

    private void validarDatosAlta(PreguntaDTO dto) {
        if (dto == null) {
            throw new NegocioException("Los datos de la pregunta son obligatorios.");
        }
        List<String> errores = new ArrayList<>();
        if (dto.getIdCompetencia() <= 0) {
            errores.add("Competencia");
        }
        if (dto.getIdFactor() <= 0) {
            errores.add("Factor");
        }
        if (dto.getNombre() == null || dto.getNombre().trim().isEmpty()) {
            errores.add("Nombre de Pregunta");
        } else if (dto.getNombre().trim().length() > 120) {
            throw new NegocioException("El Nombre de Pregunta excede la longitud maxima permitida (120 caracteres).");
        }
        if (dto.getTextoPregunta() == null || dto.getTextoPregunta().trim().isEmpty()) {
            errores.add("Texto de Pregunta");
        } else if (dto.getTextoPregunta().trim().length() > 500) {
            throw new NegocioException("El Texto de Pregunta excede la longitud maxima permitida (500 caracteres).");
        }
        if (dto.getDescripcion() != null && dto.getDescripcion().trim().length() > 500) {
            throw new NegocioException("La Descripcion excede la longitud maxima permitida (500 caracteres).");
        }
        if (dto.getIdOpcionRespuesta() <= 0) {
            errores.add("Opcion de Respuesta");
        }
        if (!errores.isEmpty()) {
            throw new NegocioException("Faltan completar los siguientes campos obligatorios: " + String.join(", ", errores));
        }
    }

    /**
     * Validaciones del CU022: junta TODAS las omisiones (2.A) y TODOS los campos que exceden su longitud
     * (2.B) en un solo mensaje. La competencia y el factor no se validan porque son de solo lectura.
     */
    private void validarDatosModificacion(PreguntaDTO dto) {
        if (dto == null) {
            throw new NegocioException("Los datos de la pregunta son obligatorios.");
        }
        List<String> omitidos = new ArrayList<>();
        List<String> largos = new ArrayList<>();
        revisarCampo(dto.getNombre(), "Nombre de Pregunta", 120, true, omitidos, largos);
        revisarCampo(dto.getTextoPregunta(), "Pregunta", 500, true, omitidos, largos);
        revisarCampo(dto.getDescripcion(), "Descripcion", 500, false, omitidos, largos);
        if (dto.getIdOpcionRespuesta() <= 0) {
            omitidos.add("Opcion de Respuesta");
        }

        List<String> partes = new ArrayList<>();
        if (!omitidos.isEmpty()) {
            partes.add("Faltan completar los siguientes campos obligatorios: " + String.join(", ", omitidos) + ".");
        }
        if (!largos.isEmpty()) {
            partes.add("Los siguientes campos exceden su longitud maxima: " + String.join(", ", largos) + ".");
        }
        if (!partes.isEmpty()) {
            throw new NegocioException(String.join(" ", partes));
        }
    }

    private static void revisarCampo(String valor, String campo, int maximo, boolean obligatorio,
                                     List<String> omitidos, List<String> largos) {
        if (valor == null || valor.isBlank()) {
            if (obligatorio) {
                omitidos.add(campo);
            }
        } else if (valor.trim().length() > maximo) {
            largos.add(campo + " (maximo " + maximo + " caracteres)");
        }
    }

    private List<ItemRespuesta> construirYValidarItemsPonderados(OpcionRespuesta plantilla, List<ItemRespuestaDTO> itemsDTO) {
        if (itemsDTO == null || itemsDTO.isEmpty()) {
            throw new NegocioException("Debe asignar las ponderaciones de los items de la opcion de respuesta.");
        }
        if (itemsDTO.size() != plantilla.getItems().size()) {
            throw new NegocioException("La cantidad de items ponderados no coincide con la opcion de respuesta seleccionada.");
        }

        Map<Integer, Double> ponderacionPorOrden = new HashMap<>();
        double suma = 0.0;
        for (ItemRespuestaDTO itemDTO : itemsDTO) {
            if (itemDTO.getPonderacion() < 0) {
                throw new NegocioException("Las ponderaciones de las opciones deben ser mayores o iguales a 0.");
            }
            ponderacionPorOrden.put(itemDTO.getOrden(), itemDTO.getPonderacion());
            suma += itemDTO.getPonderacion();
        }

        if (Math.abs(suma - SUMA_PONDERACIONES_REQUERIDA) > TOLERANCIA_DECIMALES) {
            throw new NegocioException(
                    "La suma de las ponderaciones de los items debe ser exactamente 10 puntos (suma actual: " + suma + ").");
        }

        List<ItemRespuesta> resultado = new ArrayList<>();
        for (ItemRespuesta base : plantilla.getItems()) {
            Double peso = ponderacionPorOrden.get(base.getOrden());
            if (peso == null) {
                throw new NegocioException("Falta definir la ponderacion para el item de orden " + base.getOrden());
            }
            resultado.add(new ItemRespuesta(base.getOrden(), base.getDescripcion(), peso));
        }
        return resultado;
    }

    private List<PreguntaDTO> armarListaDTO(List<Pregunta> preguntas) {
        return preguntas.stream().map(this::convertirADTO).collect(Collectors.toList());
    }

    private PreguntaDTO convertirADTO(Pregunta p) {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setIdPregunta(p.getIdPregunta());
        dto.setNombre(p.getNombre());
        dto.setTextoPregunta(p.getTextoPregunta());
        dto.setDescripcion(p.getDescripcion());
        if (p.getFactor() != null) {
            dto.setIdFactor(p.getFactor().getIdFactor());
            dto.setFactor(p.getFactor().getNombre());
            if (p.getFactor().getCompetencia() != null) {
                dto.setIdCompetencia(p.getFactor().getCompetencia().getIdCompetencia());
                dto.setCompetencia(p.getFactor().getCompetencia().getNombre());
            }
        }
        if (p.getOpcionDeRespuesta() != null) {
            dto.setIdOpcionRespuesta(p.getOpcionDeRespuesta().getIdOpcion());
            dto.setOpcionRespuesta(p.getOpcionDeRespuesta().getNombre());
            List<ItemRespuestaDTO> itemsDTO = p.getOpcionDeRespuesta().getItems().stream()
                    .map(it -> {
                        ItemRespuestaDTO iDto = new ItemRespuestaDTO(it.getOrden(), it.getDescripcion());
                        iDto.setIdPregunta(p.getIdPregunta());
                        iDto.setPonderacion(it.getPonderacion());
                        return iDto;
                    })
                    .collect(Collectors.toList());
            dto.setItems(itemsDTO);
        }
        return dto;
    }
}