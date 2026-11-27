package ar.edu.utn.frsf.capitalhumano.controller;

import ar.edu.utn.frsf.capitalhumano.dto.CandidatoCuestionarioDTO;
import ar.edu.utn.frsf.capitalhumano.dto.CandidatoGestionDTO;
import ar.edu.utn.frsf.capitalhumano.dto.ItemRespuestaDTO;
import ar.edu.utn.frsf.capitalhumano.dto.MensajeDTO;
import ar.edu.utn.frsf.capitalhumano.gestor.GestorCandidato;
import ar.edu.utn.frsf.capitalhumano.gestor.GestorCompetencia;
import ar.edu.utn.frsf.capitalhumano.gestor.GestorEvaluacion;
import ar.edu.utn.frsf.capitalhumano.gestor.GestorPuesto;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST que expone los flujos de Evaluar a Candidatos (CU025)
 * y Completar Cuestionario (CU026).
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see GestorEvaluacion
 * @see GestorCandidato
 */
@RestController
@RequestMapping("/api/evaluaciones")
@Tag(name = "Evaluaciones y Cuestionarios (CU025 / CU026)", description = "Asignacion de evaluaciones, exportacion Excel y resolucion de cuestionarios")
public class EvaluacionController {

    private final GestorCandidato gestorCandidato;
    /** Encabezado con el token de sesion que recibe el candidato al autenticarse (CU026). */
    static final String ENCABEZADO_TOKEN = "X-Token-Cuestionario";

    private final GestorEvaluacion gestorEvaluacion;
    private final GestorPuesto gestorPuesto;
    private final GestorCompetencia gestorCompetencia;

    /**
     * Constructor con inyeccion de los gestores participantes en CU025 y CU026.
     *
     * @param gestorCandidato gestor de candidatos
     * @param gestorEvaluacion gestor de evaluaciones y cuestionarios
     * @param gestorPuesto gestor de puestos
     * @param gestorCompetencia gestor de competencias
     */
    public EvaluacionController(GestorCandidato gestorCandidato,
                                GestorEvaluacion gestorEvaluacion,
                                GestorPuesto gestorPuesto,
                                GestorCompetencia gestorCompetencia) {
        this.gestorCandidato = gestorCandidato;
        this.gestorEvaluacion = gestorEvaluacion;
        this.gestorPuesto = gestorPuesto;
        this.gestorCompetencia = gestorCompetencia;
    }

    /**
     * Busca candidatos filtrando por apellido, nombre y/o numero de candidato (Paso 3 del CU025).
     *
     * @param apellido filtro parcial por apellido (opcional)
     * @param nombre filtro parcial por nombre (opcional)
     * @param nroCandidato numero exacto de candidato (opcional)
     * @return respuesta HTTP 200 con la lista de {@link CandidatoGestionDTO}
     */
    @GetMapping("/candidatos")
    @Operation(summary = "Buscar candidatos (CU025)", description = "Busca candidatos e informa el estado actual de su cuestionario")
    public ResponseEntity<List<CandidatoGestionDTO>> buscarCandidatos(
            @RequestParam(required = false) String apellido,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false, defaultValue = "0") int nroCandidato) {
        return ResponseEntity.ok(gestorCandidato.buscarCandidatos(apellido, nombre, nroCandidato));
    }

    /**
     * Valida que todas las competencias de un puesto cumplan las condiciones minimas
     * para poder ser evaluadas (Paso 9 / Flujo 9.A del CU025).
     *
     * @param codigoPuesto codigo identificador del puesto
     * @return respuesta HTTP 200 con {@link MensajeDTO} si el puesto es evaluable
     */
    @GetMapping("/validar-puesto/{codigoPuesto}")
    @Operation(summary = "Validar evaluabilidad de puesto (CU025)", description = "Verifica que cada competencia tenga factores con al menos 2 preguntas")
    public ResponseEntity<MensajeDTO> validarPuestoEvaluable(@PathVariable String codigoPuesto) {
        Puesto puesto = gestorPuesto.obtenerPuesto(codigoPuesto);
        gestorCompetencia.validarCompetenciasEvaluables(puesto);
        return ResponseEntity.ok(new MensajeDTO(
                HttpStatus.OK.value(),
                true,
                "El puesto cumple con todas las condiciones para ser evaluado."));
    }

    /**
     * Genera las evaluaciones y cuestionarios en estado Activo con clave aleatoria de 8 caracteres
     * para los candidatos seleccionados (Pasos 11 a 13 del CU025).
     *
     * @param request datos de candidatos seleccionados, puesto y empresa
     * @return respuesta HTTP 201 con la nomina de candidatos y claves generadas
     */
    @PostMapping("/iniciar")
    @Operation(summary = "Iniciar evaluacion de candidatos (CU025)", description = "Genera evaluaciones, cuestionarios Activos y claves de 8 caracteres")
    public ResponseEntity<List<CandidatoGestionDTO>> iniciarEvaluacion(@RequestBody IniciarEvaluacionRequest request) {
        List<CandidatoGestionDTO> generados = gestorEvaluacion.iniciarEvaluacion(
                request.getNrosCandidatos(),
                request.getCodigoPuesto(),
                request.getIdEmpresa());
        return ResponseEntity.status(HttpStatus.CREATED).body(generados);
    }

    /**
     * Exporta la nomina de candidatos evaluados y sus claves de ingreso a un archivo Excel (.xls)
     * con el nombre estandarizado {@code aaaa-mm-dd-hh-mm-NombreFuncion.xls} (Pasos 14 a 17 del CU025).
     *
     * @param request lista de candidatos evaluados y nombre de la funcion
     * @return respuesta HTTP 200 con el binario Excel adjunto
     */
    @PostMapping("/exportar-excel")
    @Operation(summary = "Exportar claves a Excel (.xls) (CU025)", description = "Descarga el archivo .xls con candidatos y claves generadas")
    public ResponseEntity<byte[]> exportarExcel(@RequestBody ExportarExcelRequest request) {
        byte[] archivo = gestorEvaluacion.exportarCandidatosExcel(
                request.getCandidatos(), request.getNombreFuncion());
        String nombreArchivo = gestorEvaluacion.generarNombreArchivoExcel(request.getNombreFuncion());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombreArchivo + "\"")
                .contentType(MediaType.parseMediaType("application/vnd.ms-excel"))
                .body(archivo);
    }

    /**
     * Autentica al candidato por tipo de documento, numero de documento y clave de ingreso
     * e inicia o retoma su cuestionario vigente (CU001 / CU026).
     *
     * @param request credenciales de acceso del candidato
     * @return respuesta HTTP 200 con {@link CandidatoCuestionarioDTO}
     */
    @PostMapping("/cuestionario/autenticar")
    @Operation(summary = "Autenticar candidato para cuestionario (CU026)", description = "Valida documento y clave de 8 caracteres y prepara el cuestionario")
    public ResponseEntity<CandidatoCuestionarioDTO> autenticarCandidato(
            @RequestBody AutenticarCandidatoRequest request) {
        return ResponseEntity.ok(gestorEvaluacion.autenticarCandidato(
                request.getTipoDocumento(),
                request.getNroDocumento(),
                request.getClave()));
    }

    /**
     * Obtiene el estado actual o bloque pendiente del cuestionario de una evaluacion.
     *
     * @param idEvaluacion identificador de la evaluacion
     * @return respuesta HTTP 200 con {@link CandidatoCuestionarioDTO}
     */
    @GetMapping("/{idEvaluacion}/cuestionario")
    @Operation(summary = "Obtener estado del cuestionario (CU026)", description = "Verifica plazos y devuelve instrucciones o bloque pendiente")
    public ResponseEntity<CandidatoCuestionarioDTO> obtenerCuestionario(
            @PathVariable int idEvaluacion,
            @RequestHeader(value = ENCABEZADO_TOKEN, required = false) String token) {
        gestorEvaluacion.validarSesionCandidato(idEvaluacion, token);
        return ResponseEntity.ok(gestorEvaluacion.prepararIngresoCuestionario(idEvaluacion));
    }

    /**
     * Registra la aceptacion de instrucciones y construye dinamicamente el cuestionario
     * seleccionando 2 preguntas aleatorias por factor agrupadas en bloques (Pasos 2 a 4 del CU026).
     *
     * @param idEvaluacion identificador de la evaluacion
     * @return respuesta HTTP 200 con el primer bloque de preguntas
     */
    @PostMapping("/{idEvaluacion}/cuestionario/aceptar-instrucciones")
    @Operation(summary = "Aceptar instrucciones y armar cuestionario (CU026)", description = "Genera las preguntas aleatorias por factor, las agrupa en bloques y pasa a En Proceso")
    public ResponseEntity<CandidatoCuestionarioDTO> aceptarInstrucciones(
            @PathVariable int idEvaluacion,
            @RequestHeader(value = ENCABEZADO_TOKEN, required = false) String token) {
        gestorEvaluacion.validarSesionCandidato(idEvaluacion, token);
        return ResponseEntity.ok(gestorEvaluacion.armarCuestionario(idEvaluacion));
    }

    /**
     * Guarda las respuestas de un bloque del wizard y avanza al siguiente bloque o finaliza
     * calculando los resultados por factor y competencia (Pasos 5 a 9 del CU026).
     *
     * @param idEvaluacion identificador de la evaluacion
     * @param request numero de bloque y lista de respuestas seleccionadas
     * @return respuesta HTTP 200 con el siguiente bloque o estado Completo
     */
    @PostMapping("/{idEvaluacion}/cuestionario/responder-bloque")
    @Operation(summary = "Responder bloque del wizard (CU026)", description = "Valida que todas las preguntas del bloque esten respondidas, persiste y avanza o finaliza")
    public ResponseEntity<CandidatoCuestionarioDTO> responderBloque(
            @PathVariable int idEvaluacion,
            @RequestHeader(value = ENCABEZADO_TOKEN, required = false) String token,
            @RequestBody ResponderBloqueRequest request) {
        gestorEvaluacion.validarSesionCandidato(idEvaluacion, token);
        return ResponseEntity.ok(gestorEvaluacion.responderBloque(
                idEvaluacion,
                request.getBloque(),
                request.getRespuestas()));
    }

    /**
     * Cuerpo de peticion para iniciar evaluaciones en el CU025.
     *
     * @author Caraballo, Lucas
     * @author Causero, Alejo
     * @author Diaz, Daniela
     * @author Faccioli, Dafne
     * @version 1.0
     */
    public static class IniciarEvaluacionRequest {
        private List<Integer> nrosCandidatos;
        private String codigoPuesto;
        private int idEmpresa;

        /**
         * Obtiene los numeros de candidatos seleccionados.
         *
         * @return lista de numeros de candidato
         */
        public List<Integer> getNrosCandidatos() {
            return nrosCandidatos;
        }

        /**
         * Establece los numeros de candidatos seleccionados.
         *
         * @param nrosCandidatos lista de numeros de candidato
         */
        public void setNrosCandidatos(List<Integer> nrosCandidatos) {
            this.nrosCandidatos = nrosCandidatos;
        }

        /**
         * Obtiene el codigo del puesto a evaluar.
         *
         * @return codigo del puesto
         */
        public String getCodigoPuesto() {
            return codigoPuesto;
        }

        /**
         * Establece el codigo del puesto a evaluar.
         *
         * @param codigoPuesto codigo del puesto
         */
        public void setCodigoPuesto(String codigoPuesto) {
            this.codigoPuesto = codigoPuesto;
        }

        /**
         * Obtiene el identificador de la empresa solicitante.
         *
         * @return identificador de la empresa
         */
        public int getIdEmpresa() {
            return idEmpresa;
        }

        /**
         * Establece el identificador de la empresa solicitante.
         *
         * @param idEmpresa identificador de la empresa
         */
        public void setIdEmpresa(int idEmpresa) {
            this.idEmpresa = idEmpresa;
        }
    }

    /**
     * Cuerpo de peticion para exportar la nomina de candidatos y claves a Excel.
     *
     * @author Caraballo, Lucas
     * @author Causero, Alejo
     * @author Diaz, Daniela
     * @author Faccioli, Dafne
     * @version 1.0
     */
    public static class ExportarExcelRequest {
        private List<CandidatoGestionDTO> candidatos;
        private String nombreFuncion;

        /**
         * Obtiene la lista de candidatos a exportar.
         *
         * @return lista de {@link CandidatoGestionDTO}
         */
        public List<CandidatoGestionDTO> getCandidatos() {
            return candidatos;
        }

        /**
         * Establece la lista de candidatos a exportar.
         *
         * @param candidatos lista de {@link CandidatoGestionDTO}
         */
        public void setCandidatos(List<CandidatoGestionDTO> candidatos) {
            this.candidatos = candidatos;
        }

        /**
         * Obtiene el nombre de la funcion o puesto evaluado.
         *
         * @return nombre de la funcion
         */
        public String getNombreFuncion() {
            return nombreFuncion;
        }

        /**
         * Establece el nombre de la funcion o puesto evaluado.
         *
         * @param nombreFuncion nombre de la funcion
         */
        public void setNombreFuncion(String nombreFuncion) {
            this.nombreFuncion = nombreFuncion;
        }
    }

    /**
     * Cuerpo de peticion para autenticar a un candidato en el modulo de cuestionario.
     *
     * @author Caraballo, Lucas
     * @author Causero, Alejo
     * @author Diaz, Daniela
     * @author Faccioli, Dafne
     * @version 1.0
     */
    public static class AutenticarCandidatoRequest {
        private String tipoDocumento;
        private String nroDocumento;
        private String clave;

        /**
         * Obtiene el tipo de documento del candidato.
         *
         * @return tipo de documento
         */
        public String getTipoDocumento() {
            return tipoDocumento;
        }

        /**
         * Establece el tipo de documento del candidato.
         *
         * @param tipoDocumento tipo de documento
         */
        public void setTipoDocumento(String tipoDocumento) {
            this.tipoDocumento = tipoDocumento;
        }

        /**
         * Obtiene el numero de documento del candidato.
         *
         * @return numero de documento
         */
        public String getNroDocumento() {
            return nroDocumento;
        }

        /**
         * Establece el numero de documento del candidato.
         *
         * @param nroDocumento numero de documento
         */
        public void setNroDocumento(String nroDocumento) {
            this.nroDocumento = nroDocumento;
        }

        /**
         * Obtiene la clave de ingreso alfanumerica.
         *
         * @return clave de ingreso
         */
        public String getClave() {
            return clave;
        }

        /**
         * Establece la clave de ingreso alfanumerica.
         *
         * @param clave clave de ingreso
         */
        public void setClave(String clave) {
            this.clave = clave;
        }
    }

    /**
     * Cuerpo de peticion para enviar las respuestas de un bloque del wizard.
     *
     * @author Caraballo, Lucas
     * @author Causero, Alejo
     * @author Diaz, Daniela
     * @author Faccioli, Dafne
     * @version 1.0
     */
    public static class ResponderBloqueRequest {
        private int bloque;
        private List<ItemRespuestaDTO> respuestas;

        /**
         * Obtiene el numero de bloque confirmado.
         *
         * @return numero de bloque
         */
        public int getBloque() {
            return bloque;
        }

        /**
         * Establece el numero de bloque confirmado.
         *
         * @param bloque numero de bloque
         */
        public void setBloque(int bloque) {
            this.bloque = bloque;
        }

        /**
         * Obtiene las respuestas seleccionadas en el bloque.
         *
         * @return lista de {@link ItemRespuestaDTO}
         */
        public List<ItemRespuestaDTO> getRespuestas() {
            return respuestas;
        }

        /**
         * Establece las respuestas seleccionadas en el bloque.
         *
         * @param respuestas lista de {@link ItemRespuestaDTO}
         */
        public void setRespuestas(List<ItemRespuestaDTO> respuestas) {
            this.respuestas = respuestas;
        }
    }
}