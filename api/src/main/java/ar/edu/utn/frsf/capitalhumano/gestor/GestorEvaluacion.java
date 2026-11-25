package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.dto.CandidatoCuestionarioDTO;
import ar.edu.utn.frsf.capitalhumano.dto.CandidatoGestionDTO;
import ar.edu.utn.frsf.capitalhumano.dto.ItemRespuestaDTO;
import ar.edu.utn.frsf.capitalhumano.dto.PreguntaCuestionarioDTO;
import ar.edu.utn.frsf.capitalhumano.dto.PreguntaDTO;
import ar.edu.utn.frsf.capitalhumano.exception.AccesoDenegadoException;
import ar.edu.utn.frsf.capitalhumano.exception.NegocioException;
import ar.edu.utn.frsf.capitalhumano.model.Candidato;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Cuestionario;
import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.ItemRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.Pregunta;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import ar.edu.utn.frsf.capitalhumano.model.RespuestaCompletada;
import ar.edu.utn.frsf.capitalhumano.model.ResultadoEvaluacion;
import jakarta.annotation.PostConstruct;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Controlador de negocio (Singleton) responsable de orquestar la generacion de evaluaciones
 * y claves de acceso (CU025), asi como la autenticacion del candidato, el armado dinamico
 * por bloques, el control de tiempos/accesos, el registro parcial de respuestas y el calculo
 * de resultados al completar el cuestionario (CU026).
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Evaluacion
 * @see Cuestionario
 * @see ResultadoEvaluacion
 * @see DAOFactory
 */
@Service
public class GestorEvaluacion {

    private static final String LETRAS_CLAVE = "ABCDEFGHJKLMNPQRSTUVWXYZ";
    private static final String DIGITOS_CLAVE = "23456789";
    private static final String CARACTERES_CLAVE = LETRAS_CLAVE + DIGITOS_CLAVE;
    private static final int LONGITUD_CLAVE = 8;
    private static final SecureRandom RANDOM = new SecureRandom();

    private static GestorEvaluacion instancia;

    private final DAOFactory daoFactory;
    private final GestorCandidato gestorCandidato;
    private final GestorPuesto gestorPuesto;
    private final GestorCompetencia gestorCompetencia;
    private final GestorPregunta gestorPregunta;

    @Value("${cuestionario.instrucciones:Lea atentamente cada pregunta antes de responder.}")
    private String instruccionesPorDefecto = "Lea atentamente cada pregunta antes de responder.";

    @Value("${cuestionario.tiempo.limite.minutos:45}")
    private int tiempoLimiteMinutos = 45;

    @Value("${cuestionario.preguntas.por.bloque:3}")
    private int preguntasPorBloque = 3;

    @Value("${cuestionario.maximo.accesos:3}")
    private int maximoAccesos = 3;

    @Value("${cuestionario.tiempo.expiracion.activo.horas:72}")
    private int horasExpiracionActivo = 72;

    /**
     * Constructor con inyeccion de {@link DAOFactory} y los gestores colaboradores.
     *
     * @param daoFactory fabrica de objetos de acceso a datos
     * @param gestorCandidato gestor de candidatos
     * @param gestorPuesto gestor de puestos
     * @param gestorCompetencia gestor de competencias y factores
     * @param gestorPregunta gestor de preguntas
     */
    public GestorEvaluacion(DAOFactory daoFactory,
                            GestorCandidato gestorCandidato,
                            GestorPuesto gestorPuesto,
                            GestorCompetencia gestorCompetencia,
                            GestorPregunta gestorPregunta) {
        this.daoFactory = daoFactory;
        this.gestorCandidato = gestorCandidato;
        this.gestorPuesto = gestorPuesto;
        this.gestorCompetencia = gestorCompetencia;
        this.gestorPregunta = gestorPregunta;
    }

    /**
     * Registra la instancia unica administrada por Spring para compatibilidad con {@link #getInstancia()}.
     */
    @PostConstruct
    private void initSingleton() {
        instancia = this;
    }

    /**
     * Obtiene la instancia unica de {@link GestorEvaluacion} (Patron Singleton).
     *
     * @return instancia unica del gestor
     */
    public static GestorEvaluacion getInstancia() {
        return instancia;
    }

    /**
     * Inicia el proceso de evaluacion para una lista de numeros de candidato sobre un puesto
     * y empresa determinados, validando elegibilidad, evaluabilidad de competencias y generando
     * claves aleatorias de 8 caracteres (CU025).
     *
     * @param nrosCandidatos lista de numeros identificadores de candidatos seleccionados
     * @param codigoPuesto codigo del puesto a evaluar
     * @param idEmpresa identificador de la empresa solicitante
     * @return lista de {@link CandidatoGestionDTO} con sus claves de ingreso generadas
     * @exception NegocioException si faltan datos, algun candidato tiene cuestionario activo o el puesto no es evaluable
     */
    @Transactional
    public List<CandidatoGestionDTO> iniciarEvaluacion(List<Integer> nrosCandidatos,
                                                       String codigoPuesto,
                                                       int idEmpresa) {
        if (nrosCandidatos == null || nrosCandidatos.isEmpty()) {
            throw new NegocioException("Debe seleccionar al menos un candidato para evaluar.");
        }
        Puesto puesto = gestorPuesto.obtenerPuesto(codigoPuesto);
        Empresa empresa = idEmpresa > 0
                ? daoFactory.getEmpresaDAO().buscarPorId(idEmpresa)
                : puesto.getEmpresa();
        if (empresa == null) {
            throw new NegocioException("Debe seleccionar una empresa valida para la evaluacion.");
        }

        gestorCompetencia.validarCompetenciasEvaluables(puesto);

        List<Candidato> candidatos = new ArrayList<>();
        List<String> candidatosConActivo = new ArrayList<>();
        for (Integer nro : nrosCandidatos) {
            Candidato c = gestorCandidato.obtenerCandidato(nro);
            if (gestorCandidato.tieneCuestionarioActivo(c)) {
                candidatosConActivo.add(c.getApellido() + ", " + c.getNombre());
            }
            candidatos.add(c);
        }

        if (!candidatosConActivo.isEmpty()) {
            throw new NegocioException(
                    "Los siguientes candidatos poseen cuestionarios activos o en proceso y no pueden ser evaluados nuevamente: "
                            + String.join("; ", candidatosConActivo));
        }

        List<CandidatoGestionDTO> resultado = new ArrayList<>();
        for (Candidato c : candidatos) {
            Evaluacion ev = iniciarEvaluacion(List.of(c), puesto, empresa);
            CandidatoGestionDTO dto = new CandidatoGestionDTO();
            dto.setNroCandidato(c.getNroCandidato());
            dto.setApellido(c.getApellido());
            dto.setNombre(c.getNombre());
            dto.setTipoDocumento(c.getTipoDocumento());
            dto.setNroDocumento(c.getNroDocumento());
            dto.setEmail(c.getEmail());
            dto.setEstadoCuestionario("Activo");
            dto.setClaveIngreso(ev.getCuestionario().getClaveIngreso());
            resultado.add(dto);
        }
        return resultado;
    }

    /**
     * Genera y persiste la evaluacion y el cuestionario en estado "Activo" para los candidatos
     * indicados sobre el puesto y empresa recibidos (CU025).
     *
     * @param candidatos lista de entidades {@link Candidato} a evaluar
     * @param puesto entidad {@link Puesto} evaluada
     * @param empresa entidad {@link Empresa} solicitante
     * @return ultima {@link Evaluacion} generada
     * @exception NegocioException si la lista de candidatos esta vacia o el puesto no es evaluable
     */
    @Transactional
    public Evaluacion iniciarEvaluacion(List<Candidato> candidatos, Puesto puesto, Empresa empresa) {
        if (candidatos == null || candidatos.isEmpty()) {
            throw new NegocioException("Debe indicar al menos un candidato.");
        }
        Puesto puestoFresco = gestorPuesto.obtenerPuesto(puesto.getCodigo());
        gestorCompetencia.validarCompetenciasEvaluables(puestoFresco);

        Evaluacion ultimaEvaluacion = null;
        for (Candidato candRef : candidatos) {
            Candidato cand = gestorCandidato.obtenerCandidato(candRef.getNroCandidato());
            if (gestorCandidato.tieneCuestionarioActivo(cand)) {
                throw new NegocioException("El candidato " + cand.getApellido() + ", " + cand.getNombre()
                        + " ya posee un cuestionario activo o en proceso.");
            }

            String clave = generarClaveAleatoria();
            cand.setClaveIngreso(clave);
            daoFactory.getCandidatoDAO().actualizar(cand);

            Evaluacion ev = new Evaluacion();
            ev.setEstado("Activo");
            ev.setCandidato(cand);
            ev.setPuesto(puestoFresco);
            ev.setEmpresa(empresa != null ? empresa : puestoFresco.getEmpresa());
            daoFactory.getEvaluacionDAO().guardar(ev);

            Cuestionario cuest = new Cuestionario();
            cuest.setInstrucciones(instruccionesPorDefecto);
            cuest.setTiempoLimite(tiempoLimiteMinutos);
            LocalDateTime creacion = LocalDateTime.now();
            cuest.cambiarEstado("Activo", creacion);
            cuest.setClaveIngreso(clave);
            cuest.setFechaCreacion(creacion);
            cuest.setCantidadAccesos(0);
            daoFactory.getCuestionarioDAO().guardar(cuest, ev.getIdEvaluacion());

            ev.setCuestionario(cuest);
            ultimaEvaluacion = ev;
        }
        return ultimaEvaluacion;
    }

    /**
     * Genera un archivo Excel (.xls) con la nomina de candidatos evaluados y sus claves de ingreso
     * conforme a lo requerido en los pasos 13 a 17 del CU025.
     *
     * @param candidatos lista de {@link CandidatoGestionDTO} con claves generadas
     * @param nombreFuncion nombre del puesto o funcion evaluada
     * @return arreglo de bytes correspondiente al libro Excel binario (.xls)
     * @exception NegocioException si ocurre un error al construir el archivo Excel
     */
    public byte[] exportarCandidatosExcel(List<CandidatoGestionDTO> candidatos, String nombreFuncion) {
        try (Workbook workbook = new HSSFWorkbook();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Candidatos a Evaluar");

            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Nro Candidato");
            header.createCell(1).setCellValue("Apellido");
            header.createCell(2).setCellValue("Nombre");
            header.createCell(3).setCellValue("Tipo Documento");
            header.createCell(4).setCellValue("Nro Documento");
            header.createCell(5).setCellValue("Clave de Ingreso");
            header.createCell(6).setCellValue("Puesto / Funcion");

            int rowIdx = 1;
            if (candidatos != null) {
                for (CandidatoGestionDTO c : candidatos) {
                    Row row = sheet.createRow(rowIdx++);
                    row.createCell(0).setCellValue(c.getNroCandidato());
                    row.createCell(1).setCellValue(c.getApellido() != null ? c.getApellido() : "");
                    row.createCell(2).setCellValue(c.getNombre() != null ? c.getNombre() : "");
                    row.createCell(3).setCellValue(c.getTipoDocumento() != null ? c.getTipoDocumento() : "");
                    row.createCell(4).setCellValue(c.getNroDocumento() != null ? c.getNroDocumento() : "");
                    row.createCell(5).setCellValue(c.getClaveIngreso() != null ? c.getClaveIngreso() : "");
                    row.createCell(6).setCellValue(nombreFuncion != null ? nombreFuncion : "");
                }
            }

            for (int i = 0; i <= 6; i++) {
                sheet.autoSizeColumn(i);
            }
            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new NegocioException("Error al generar el archivo Excel de candidatos.", ex);
        }
    }

    /**
     * Construye el nombre estandarizado del archivo Excel del CU025:
     * {@code aaaa-mm-dd-hh-mm-NombreFuncion.xls}.
     *
     * @param nombreFuncion nombre del puesto o funcion
     * @return nombre de archivo formateado
     */
    public String generarNombreArchivoExcel(String nombreFuncion) {
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm"));
        String funcionLimpia = (nombreFuncion != null ? nombreFuncion.trim() : "Evaluacion")
                .replaceAll("[^a-zA-Z0-9_-]", "_");
        return timestamp + "-" + funcionLimpia + ".xls";
    }

    /**
     * Recupera una entidad {@link Evaluacion} por su identificador unico.
     *
     * @param id identificador numerico de la evaluacion
     * @return instancia de {@link Evaluacion}
     * @exception NegocioException si la evaluacion no existe
     */
    public Evaluacion obtenerEvaluacion(int id) {
        Evaluacion ev = daoFactory.getEvaluacionDAO().buscarPorId(id);
        if (ev == null) {
            throw new NegocioException("No se encontro la evaluacion solicitada.");
        }
        return ev;
    }

    /**
     * Obtiene las evaluaciones registradas para un puesto y empresa determinados.
     *
     * @param puesto puesto consultado
     * @param empresa empresa consultada
     * @return lista de {@link Evaluacion} coincidentes
     */
    public List<Evaluacion> obtenerCandidatosEvaluados(Puesto puesto, Empresa empresa) {
        return daoFactory.getEvaluacionDAO().buscarPorPuesto(puesto).stream()
                .filter(e -> empresa == null || (e.getEmpresa() != null
                        && e.getEmpresa().getIdEmpresa() == empresa.getIdEmpresa()))
                .collect(Collectors.toList());
    }

    /**
     * Autentica a un candidato mediante su tipo de documento, numero de documento y clave de ingreso
     * (CU001 / precondicion CU026), verificando que posea un cuestionario vigente.
     *
     * @param tipoDocumento tipo de documento del candidato
     * @param nroDocumento numero de documento del candidato
     * @param clave clave de ingreso de 8 caracteres
     * @return {@link CandidatoCuestionarioDTO} con el estado inicial o bloque pendiente del cuestionario
     * @exception NegocioException si las credenciales son invalidas o el cuestionario expiro
     */
    @Transactional(noRollbackFor = NegocioException.class)
    public CandidatoCuestionarioDTO autenticarCandidato(String tipoDocumento, String nroDocumento, String clave) {
        if (tipoDocumento == null || tipoDocumento.isBlank()
                || nroDocumento == null || nroDocumento.isBlank()
                || clave == null || clave.isBlank()) {
            throw new NegocioException("Los datos ingresados no son validos o no existe un cuestionario para el Candidato.");
        }

        Candidato candidato = daoFactory.getCandidatoDAO()
                .buscarPorDocumento(tipoDocumento.trim(), nroDocumento.trim());
        if (candidato == null) {
            throw new NegocioException("Los datos ingresados no son validos o no existe un cuestionario para el Candidato.");
        }

        List<Evaluacion> evaluaciones = daoFactory.getEvaluacionDAO().buscarPorCandidato(candidato);
        Evaluacion evalVigente = evaluaciones.stream()
                .filter(ev -> ev.getCuestionario() != null
                        && clave.trim().equalsIgnoreCase(ev.getCuestionario().getClaveIngreso())
                        && ("Activo".equalsIgnoreCase(ev.getCuestionario().getEstado())
                        || "En Proceso".equalsIgnoreCase(ev.getCuestionario().getEstado())))
                .findFirst()
                .orElse(null);

        if (evalVigente == null) {
            throw new NegocioException("Los datos ingresados no son validos o no existe un cuestionario para el Candidato.");
        }

        CandidatoCuestionarioDTO dto = prepararIngresoCuestionario(evalVigente.getIdEvaluacion());

        // Se emite un token de sesion: los pedidos siguientes sobre el cuestionario lo tienen que presentar.
        String token = generarTokenSesion();
        daoFactory.getCuestionarioDAO().actualizarTokenSesion(evalVigente.getCuestionario().getIdCuestionario(),
                hashToken(token));
        dto.setTokenSesion(token);
        return dto;
    }

    /**
     * Verifica que el pedido sobre el cuestionario venga del candidato que se autentico (CU026):
     * el token recibido tiene que coincidir con el de la ultima autenticacion de ese cuestionario.
     * Sin esta verificacion, cualquiera podria responder el cuestionario de otro candidato
     * conociendo solo el identificador de la evaluacion.
     *
     * @param idEvaluacion identificador de la evaluacion sobre la que se opera
     * @param token token de sesion recibido en el encabezado {@code X-Token-Cuestionario}
     * @exception AccesoDenegadoException si el token falta o no corresponde al cuestionario
     */
    public void validarSesionCandidato(int idEvaluacion, String token) {
        Evaluacion ev = daoFactory.getEvaluacionDAO().buscarPorId(idEvaluacion);
        String hashGuardado = ev != null && ev.getCuestionario() != null ? ev.getCuestionario().getHashTokenSesion() : null;
        if (token == null || token.isBlank() || hashGuardado == null
                || !MessageDigest.isEqual(hashToken(token.trim()).getBytes(StandardCharsets.US_ASCII),
                hashGuardado.getBytes(StandardCharsets.US_ASCII))) {
            throw new AccesoDenegadoException(
                    "La sesion del cuestionario no es valida o expiro. Vuelva a ingresar con su documento y clave.");
        }
    }

    /**
     * Autentica a un candidato exclusivamente mediante su clave de ingreso.
     *
     * @param clave clave alfanumerica de ingreso
     * @return instancia de {@link Candidato} autenticada
     * @exception NegocioException si la clave no corresponde a ningun candidato
     */
    public Candidato autenticarCandidatoPorClave(String clave) {
        Candidato c = daoFactory.getCandidatoDAO().buscarPorClaveIngreso(clave);
        if (c == null) {
            throw new NegocioException("La clave de ingreso no es valida.");
        }
        return c;
    }

    /**
     * Evalua las precondiciones de tiempo y cantidad de accesos al ingresar al CU026:
     * - Si estaba "Activo" y supero el plazo permitido -> pasa a "Sin Contestar".
     * - Si estaba "En Proceso" y supero el tiempo limite o el maximo de accesos -> pasa a "Incompleto".
     * - Si esta "En Proceso" y vigente -> incrementa accesos y posiciona en el bloque pendiente.
     * - Si esta "Activo" y vigente -> devuelve las instrucciones para su aceptacion.
     *
     * @param idEvaluacion identificador de la evaluacion
     * @return {@link CandidatoCuestionarioDTO} listo para la interfaz
     * @exception NegocioException si el cuestionario expiro o supero el limite de accesos
     */
    @Transactional(noRollbackFor = NegocioException.class)
    public CandidatoCuestionarioDTO prepararIngresoCuestionario(int idEvaluacion) {
        Evaluacion ev = obtenerEvaluacion(idEvaluacion);
        Cuestionario cuest = ev.getCuestionario();
        if (cuest == null) {
            throw new NegocioException("La evaluacion no posee un cuestionario asociado.");
        }

        LocalDateTime ahora = LocalDateTime.now();

        if ("Activo".equalsIgnoreCase(cuest.getEstado())) {
            if (cuest.getFechaCreacion() != null
                    && Duration.between(cuest.getFechaCreacion(), ahora).toHours() >= horasExpiracionActivo) {
                tiempoAgotado(ev);
                throw new NegocioException("El cuestionario supero el tiempo maximo permitido en estado Activo y quedo Sin Contestar.");
            }
            return construirCuestionarioDTO(ev, 1);
        }

        if ("En Proceso".equalsIgnoreCase(cuest.getEstado())) {
            if (superoTiempoLimite(cuest, ahora)) {
                tiempoAgotado(ev);
                throw new NegocioException("Se ha superado el tiempo maximo para completar el cuestionario. El mismo quedo en estado Incompleto.");
            }
            if (cuest.getCantidadAccesos() >= maximoAccesos) {
                tiempoAgotado(ev);
                throw new NegocioException("Se ha superado la cantidad maxima de accesos permitidos. El cuestionario quedo en estado Incompleto.");
            }
            cuest.setCantidadAccesos(cuest.getCantidadAccesos() + 1);
            cuest.setUltimoIngreso(ahora);
            daoFactory.getCuestionarioDAO().actualizar(cuest);

            int bloquePendiente = calcularBloquePendiente(cuest);
            return construirCuestionarioDTO(ev, bloquePendiente);
        }

        throw new NegocioException("El cuestionario no se encuentra disponible para ser respondido (estado actual: " + cuest.getEstado() + ").");
    }

    /**
     * Construye dinamicamente el cuestionario al aceptar las instrucciones (Paso 3 del CU026):
     * selecciona 2 preguntas aleatorias por cada factor de cada competencia del puesto,
     * las mezcla aleatoriamente, las agrupa en bloques y cambia el estado a "En Proceso".
     *
     * @param idEvaluacion identificador de la evaluacion
     * @return {@link CandidatoCuestionarioDTO} posicionado en el bloque 1
     * @exception NegocioException si el cuestionario no esta en estado Activo o no hay preguntas suficientes
     */
    @Transactional(noRollbackFor = NegocioException.class)
    public CandidatoCuestionarioDTO armarCuestionario(int idEvaluacion) {
        Evaluacion ev = obtenerEvaluacion(idEvaluacion);
        Cuestionario cuest = ev.getCuestionario();
        if (cuest == null) {
            throw new NegocioException("No existe cuestionario asociado a la evaluacion.");
        }
        if ("En Proceso".equalsIgnoreCase(cuest.getEstado()) && !cuest.getPreguntas().isEmpty()) {
            return prepararIngresoCuestionario(idEvaluacion);
        }

        LocalDateTime ahora = LocalDateTime.now();
        if (cuest.getFechaCreacion() != null
                && Duration.between(cuest.getFechaCreacion(), ahora).toHours() >= horasExpiracionActivo) {
            tiempoAgotado(ev);
            throw new NegocioException("El cuestionario supero el tiempo maximo permitido en estado Activo y quedo Sin Contestar.");
        }

        Puesto puesto = gestorPuesto.obtenerPuesto(ev.getPuesto().getCodigo());
        gestorCompetencia.validarCompetenciasEvaluables(puesto);

        List<Competencia> competencias = gestorCompetencia.obtenerCompetenciasPorPuesto(puesto.getCodigo());
        List<Pregunta> preguntasSeleccionadas = new ArrayList<>();

        for (Competencia comp : competencias) {
            List<Factor> factores = gestorCompetencia.obtenerFactoresPorCompetencia(comp);
            for (Factor factor : factores) {
                List<Pregunta> disponibles = gestorPregunta.buscarPreguntas(comp, factor, null);
                if (disponibles.size() >= 2) {
                    preguntasSeleccionadas.addAll(seleccionarPreguntasAleatorias(disponibles, 2));
                }
            }
        }

        if (preguntasSeleccionadas.isEmpty()) {
            throw new NegocioException("No se encontraron suficientes preguntas activas para armar el cuestionario.");
        }

        ordenarPreguntasAleatoriamente(preguntasSeleccionadas);
        Map<Integer, Integer> mapaBloques = agruparEnBloques(preguntasSeleccionadas);

        cuest.setPreguntas(preguntasSeleccionadas);
        cuest.setBloquePorPregunta(mapaBloques);
        cuest.cambiarEstado("En Proceso", ahora);
        cuest.setFechaInicio(ahora);
        cuest.setUltimoIngreso(ahora);
        cuest.setCantidadAccesos(1);

        ev.setEstado("En Proceso");
        daoFactory.getCuestionarioDAO().actualizar(cuest);
        daoFactory.getEvaluacionDAO().actualizar(ev);

        return construirCuestionarioDTO(ev, 1);
    }

    /**
     * Registra las respuestas de un bloque del wizard, valida que no falten preguntas en ese bloque
     * y, si se trata del ultimo bloque, finaliza la evaluacion y calcula los resultados (Pasos 5 a 8 del CU026).
     *
     * @param idEvaluacion identificador de la evaluacion
     * @param bloque numero de bloque que el candidato esta confirmando
     * @param respuestasBloque lista de respuestas seleccionadas en el bloque
     * @return {@link CandidatoCuestionarioDTO} con el siguiente bloque o con estado "Completo" si finalizo
     * @exception NegocioException si se agoto el tiempo o quedaron preguntas sin responder en el bloque
     */
    @Transactional(noRollbackFor = NegocioException.class)
    public CandidatoCuestionarioDTO responderBloque(int idEvaluacion,
                                                    int bloque,
                                                    List<ItemRespuestaDTO> respuestasBloque) {
        Evaluacion ev = obtenerEvaluacion(idEvaluacion);
        Cuestionario cuest = ev.getCuestionario();
        if (cuest == null || !"En Proceso".equalsIgnoreCase(cuest.getEstado())) {
            throw new NegocioException("El cuestionario no se encuentra en estado En Proceso.");
        }

        LocalDateTime ahora = LocalDateTime.now();
        if (superoTiempoLimite(cuest, ahora)) {
            tiempoAgotado(ev);
            throw new NegocioException("Se agoto el tiempo limite durante la resolucion. El cuestionario quedo Incompleto.");
        }

        // Solo se acepta el bloque pendiente: un bloque confirmado no se puede volver a responder
        // ni se puede saltear un bloque (descripcion del problema y paso 4 del CU026).
        int bloquePendiente = calcularBloquePendiente(cuest);
        if (hayPreguntasSinResponder(cuest).isEmpty() || bloque != bloquePendiente) {
            throw new NegocioException("El bloque " + bloque + " no es el bloque pendiente del cuestionario (bloque pendiente: "
                    + bloquePendiente + "). Las respuestas de un bloque confirmado no se pueden modificar.");
        }

        List<Pregunta> preguntasDelBloque = cuest.getPreguntas().stream()
                .filter(p -> cuest.getBloquePorPregunta().getOrDefault(p.getIdPregunta(), 1) == bloque)
                .collect(Collectors.toList());

        Map<Integer, Integer> ordenPorPregunta = new HashMap<>();
        if (respuestasBloque != null) {
            for (ItemRespuestaDTO dto : respuestasBloque) {
                if (dto.getIdPregunta() > 0 && dto.getOrden() > 0) {
                    ordenPorPregunta.put(dto.getIdPregunta(), dto.getOrden());
                }
            }
        }

        // Flujo 6.A: se informa que preguntas faltan, con la letra que tienen en pantalla dentro del bloque (A, B, C...).
        List<String> faltantes = new ArrayList<>();
        for (int i = 0; i < preguntasDelBloque.size(); i++) {
            if (!ordenPorPregunta.containsKey(preguntasDelBloque.get(i).getIdPregunta())) {
                faltantes.add(String.valueOf((char) ('A' + i % 26)));
            }
        }
        if (!faltantes.isEmpty()) {
            throw new NegocioException(
                    "Debe responder todas las preguntas del bloque antes de continuar. Preguntas sin responder: "
                            + String.join(", ", faltantes) + ".");
        }

        List<RespuestaCompletada> nuevasRespuestas = new ArrayList<>();
        for (Pregunta p : preguntasDelBloque) {
            int ordenElegido = ordenPorPregunta.get(p.getIdPregunta());
            ItemRespuesta item = p.getOpcionDeRespuesta().getItems().stream()
                    .filter(it -> it.getOrden() == ordenElegido)
                    .findFirst()
                    .orElseThrow(() -> new NegocioException("La opcion seleccionada no es valida para la pregunta."));
            nuevasRespuestas.add(new RespuestaCompletada(p, item));
        }

        completarCuestionario(ev, nuevasRespuestas);

        int totalBloques = calcularTotalBloques(cuest);
        if (bloque < totalBloques) {
            return construirCuestionarioDTO(ev, bloque + 1);
        }

        // Control final: el cuestionario solo pasa a Completo si todas sus preguntas tienen respuesta.
        if (!hayPreguntasSinResponder(cuest).isEmpty()) {
            throw new NegocioException("El cuestionario tiene preguntas sin responder y no puede finalizarse.");
        }
        finalizarEvaluacion(ev);
        CandidatoCuestionarioDTO finalizado = construirCuestionarioDTO(ev, totalBloques);
        finalizado.setPreguntas(List.of());
        return finalizado;
    }

    /**
     * Incorpora respuestas completadas al cuestionario y las persiste en base de datos.
     *
     * @param e evaluacion en curso
     * @param respuestas lista de {@link RespuestaCompletada} a registrar
     */
    @Transactional
    public void completarCuestionario(Evaluacion e, List<RespuestaCompletada> respuestas) {
        Cuestionario cuest = e.getCuestionario();
        for (RespuestaCompletada rc : respuestas) {
            cuest.agregarRespuesta(rc);
        }
        cuest.setUltimoIngreso(LocalDateTime.now());
        daoFactory.getCuestionarioDAO().actualizar(cuest);
    }

    /**
     * Marca el cuestionario y la evaluacion como "Completo", ejecuta el calculo de puntajes
     * por factor y competencia mediante {@link ResultadoEvaluacion} y persiste los resultados (Paso 8 del CU026).
     *
     * @param e evaluacion completada
     */
    @Transactional
    public void finalizarEvaluacion(Evaluacion e) {
        Cuestionario cuest = e.getCuestionario();
        LocalDateTime ahora = LocalDateTime.now();

        cuest.cambiarEstado("Completo", ahora);
        cuest.setFechaFin(ahora);
        cuest.setUltimoIngreso(ahora);

        e.setEstado("Completo");
        e.setFechaFinalizacion(new Date());

        ResultadoEvaluacion resultado = new ResultadoEvaluacion(e);
        resultado.calcularResultado();

        daoFactory.getResultadoEvaluacionDAO().guardar(resultado);
        daoFactory.getCuestionarioDAO().actualizar(cuest);
        daoFactory.getEvaluacionDAO().actualizar(e);
    }

    /**
     * Actualiza el estado del cuestionario y la evaluacion cuando vence el plazo permitido:
     * "Sin Contestar" si nunca se inicio (estaba Activo) o "Incompleto" si estaba En Proceso.
     *
     * @param e evaluacion vencida
     */
    @Transactional
    public void tiempoAgotado(Evaluacion e) {
        if (e == null || e.getCuestionario() == null) {
            return;
        }
        Cuestionario cuest = e.getCuestionario();
        String nuevoEstado = "Activo".equalsIgnoreCase(cuest.getEstado()) ? "Sin Contestar" : "Incompleto";
        // Se registra la fecha y hora del cambio de estado (CU026 1.A.1 y 1.B.1, CU032).
        // El ultimo ingreso no se toca: el CU028 lo informa y el candidato no ingreso en este momento.
        cuest.cambiarEstado(nuevoEstado, LocalDateTime.now());
        e.setEstado(nuevoEstado);

        daoFactory.getCuestionarioDAO().actualizar(cuest);
        daoFactory.getEvaluacionDAO().actualizar(e);
    }

    /**
     * Devuelve la lista de preguntas del cuestionario que aun no registran respuesta.
     *
     * @param c cuestionario a inspeccionar
     * @return lista de {@link Pregunta} sin responder
     */
    public List<Pregunta> hayPreguntasSinResponder(Cuestionario c) {
        if (c == null) {
            return List.of();
        }
        Set<Integer> respondidas = c.getRespuestas().stream()
                .map(r -> r.getPregunta().getIdPregunta())
                .collect(Collectors.toSet());
        return c.getPreguntas().stream()
                .filter(p -> !respondidas.contains(p.getIdPregunta()))
                .collect(Collectors.toList());
    }

    private List<Pregunta> seleccionarPreguntasAleatorias(List<Pregunta> preguntas, int cantidad) {
        List<Pregunta> copia = new ArrayList<>(preguntas);
        Collections.shuffle(copia, RANDOM);
        return copia.subList(0, Math.min(cantidad, copia.size()));
    }

    private void ordenarPreguntasAleatoriamente(List<Pregunta> preguntas) {
        Collections.shuffle(preguntas, RANDOM);
    }

    private Map<Integer, Integer> agruparEnBloques(List<Pregunta> preguntas) {
        int tamBloque = preguntasPorBloque > 0 ? preguntasPorBloque : 3;
        Map<Integer, Integer> bloques = new HashMap<>();
        for (int i = 0; i < preguntas.size(); i++) {
            int nroBloque = (i / tamBloque) + 1;
            bloques.put(preguntas.get(i).getIdPregunta(), nroBloque);
        }
        return bloques;
    }

    private boolean superoTiempoLimite(Cuestionario cuest, LocalDateTime ahora) {
        if (cuest.getFechaInicio() == null) {
            return false;
        }
        long segundosTranscurridos = Duration.between(cuest.getFechaInicio(), ahora).getSeconds();
        return segundosTranscurridos > (cuest.getTiempoLimite() * 60L);
    }

    private long calcularSegundosRestantes(Cuestionario cuest) {
        if (cuest.getFechaInicio() == null) {
            return cuest.getTiempoLimite() * 60L;
        }
        long transcurridos = Duration.between(cuest.getFechaInicio(), LocalDateTime.now()).getSeconds();
        return Math.max(0L, (cuest.getTiempoLimite() * 60L) - transcurridos);
    }

    private int calcularTotalBloques(Cuestionario cuest) {
        return cuest.getBloquePorPregunta().values().stream()
                .max(Comparator.naturalOrder())
                .orElse(1);
    }

    private int calcularBloquePendiente(Cuestionario cuest) {
        Set<Integer> respondidas = new HashSet<>();
        for (RespuestaCompletada rc : cuest.getRespuestas()) {
            if (rc.getPregunta() != null) {
                respondidas.add(rc.getPregunta().getIdPregunta());
            }
        }
        for (Pregunta p : cuest.getPreguntas()) {
            if (!respondidas.contains(p.getIdPregunta())) {
                return cuest.getBloquePorPregunta().getOrDefault(p.getIdPregunta(), 1);
            }
        }
        return calcularTotalBloques(cuest);
    }

    private CandidatoCuestionarioDTO construirCuestionarioDTO(Evaluacion ev, int bloqueActual) {
        Cuestionario cuest = ev.getCuestionario();
        Candidato cand = ev.getCandidato();

        CandidatoCuestionarioDTO dto = new CandidatoCuestionarioDTO();
        dto.setIdEvaluacion(ev.getIdEvaluacion());
        dto.setIdCuestionario(cuest.getIdCuestionario());
        dto.setNroCandidato(cand.getNroCandidato());
        dto.setNombre(cand.getNombre());
        dto.setApellido(cand.getApellido());
        dto.setPuesto(ev.getPuesto() != null ? ev.getPuesto().getNombre() : "");
        dto.setEmpresa(ev.getEmpresa() != null ? ev.getEmpresa().getNombre() : "");
        dto.setInstrucciones(cuest.getInstrucciones());
        dto.setTiempoLimite(cuest.getTiempoLimite());
        dto.setTiempoRestanteSegundos(calcularSegundosRestantes(cuest));
        dto.setEstadoCuestionario(cuest.getEstado());
        dto.setBloqueActual(bloqueActual);
        dto.setTotalBloques(calcularTotalBloques(cuest));

        List<PreguntaCuestionarioDTO> pregsDTO = new ArrayList<>();
        int orden = 1;
        for (Pregunta p : cuest.getPreguntas()) {
            int bloquePreg = cuest.getBloquePorPregunta().getOrDefault(p.getIdPregunta(), 1);
            if (bloquePreg == bloqueActual) {
                PreguntaCuestionarioDTO pDto = new PreguntaCuestionarioDTO();
                pDto.setIdPregunta(p.getIdPregunta());
                pDto.setOrdenPregunta(orden++);
                pDto.setBloque(bloquePreg);
                pDto.setTextoPregunta(p.getTextoPregunta());
                if (p.getOpcionDeRespuesta() != null) {
                    List<ItemRespuestaDTO> ops = p.getOpcionDeRespuesta().getItems().stream()
                            .map(it -> {
                                ItemRespuestaDTO iDto = new ItemRespuestaDTO(it.getOrden(), it.getDescripcion());
                                iDto.setIdPregunta(p.getIdPregunta());
                                return iDto;
                            })
                            .collect(Collectors.toList());
                    pDto.setOpciones(ops);
                }
                pregsDTO.add(pDto);
            }
        }
        dto.setPreguntas(pregsDTO);
        return dto;
    }

    /**
     * Genera la clave de ingreso del candidato (requerimiento especial del CU025): 8 caracteres
     * aleatorios con al menos una letra y al menos un digito. Se excluyen los caracteres que se
     * confunden al leerlos (0, O, 1, I).
     *
     * @return clave aleatoria de 8 caracteres con letras y digitos
     */
    private String generarTokenSesion() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    /**
     * Calcula el hash SHA-256 (hexadecimal) de un token de sesion. En la base solo se guarda el hash.
     *
     * @param token token de sesion en claro
     * @return hash hexadecimal de 64 caracteres
     */
    static String hashToken(String token) {
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 no disponible en la JVM", ex);
        }
    }

    String generarClaveAleatoria() {
        List<Character> caracteres = new ArrayList<>(LONGITUD_CLAVE);
        caracteres.add(LETRAS_CLAVE.charAt(RANDOM.nextInt(LETRAS_CLAVE.length())));
        caracteres.add(DIGITOS_CLAVE.charAt(RANDOM.nextInt(DIGITOS_CLAVE.length())));
        for (int i = 2; i < LONGITUD_CLAVE; i++) {
            caracteres.add(CARACTERES_CLAVE.charAt(RANDOM.nextInt(CARACTERES_CLAVE.length())));
        }
        Collections.shuffle(caracteres, RANDOM);
        StringBuilder sb = new StringBuilder(LONGITUD_CLAVE);
        caracteres.forEach(sb::append);
        return sb.toString();
    }
}