package ar.edu.utn.frsf.capitalhumano.controller;

import ar.edu.utn.frsf.capitalhumano.dto.MensajeDTO;
import ar.edu.utn.frsf.capitalhumano.dto.PreguntaDTO;
import ar.edu.utn.frsf.capitalhumano.gestor.GestorPregunta;
import ar.edu.utn.frsf.capitalhumano.model.Pregunta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST que expone las operaciones de gestion y alta de preguntas
 * correspondientes a los casos de uso CU020 (Gestionar Preguntas),
 * CU021 (Dar de Alta Pregunta), CU022 (Modificar Pregunta), CU023 (Dar de baja Pregunta)
 * y CU033 (Generar Pregunta con IA).
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see GestorPregunta
 * @see PreguntaDTO
 */
@RestController
@RequestMapping("/api/preguntas")
@Tag(name = "Preguntas (CU020 / CU021)", description = "Gestion, busqueda, alta y generacion asistida por IA de preguntas")
public class PreguntaController {

    /** Usuario que se registra en la auditoria mientras no exista el CU001 (Autenticar usuario). */
    static final String USUARIO_SIN_AUTENTICACION = "CONSULTOR";

    private final GestorPregunta gestorPregunta;

    /**
     * Constructor con inyeccion de {@link GestorPregunta}.
     *
     * @param gestorPregunta controlador de negocio de preguntas
     */
    public PreguntaController(GestorPregunta gestorPregunta) {
        this.gestorPregunta = gestorPregunta;
    }

    /**
     * Busca preguntas filtrando por al menos un criterio: competencia, factor o nombre parcial (CU020).
     *
     * @param idCompetencia identificador de competencia (opcional)
     * @param idFactor identificador de factor (opcional)
     * @param nombre texto parcial contenido en el nombre de la pregunta (opcional)
     * @return respuesta HTTP 200 con la lista de {@link PreguntaDTO} coincidentes
     */
    @GetMapping
    @Operation(summary = "Buscar preguntas (CU020)", description = "Filtra preguntas exigiendo al menos un criterio de busqueda")
    public ResponseEntity<List<PreguntaDTO>> buscarPreguntas(
            @RequestParam(required = false) Integer idCompetencia,
            @RequestParam(required = false) Integer idFactor,
            @RequestParam(required = false) String nombre) {
        return ResponseEntity.ok(gestorPregunta.buscarPreguntas(idCompetencia, idFactor, nombre));
    }

    /**
     * Obtiene el detalle completo de una pregunta por su identificador unico.
     *
     * @param id identificador numerico de la pregunta
     * @return respuesta HTTP 200 con el {@link PreguntaDTO} encontrado
     */
    @GetMapping("/{id}")
    @Operation(summary = "Obtener pregunta por ID", description = "Recupera una pregunta con sus items y ponderaciones")
    public ResponseEntity<PreguntaDTO> obtenerPregunta(@PathVariable int id) {
        return ResponseEntity.ok(gestorPregunta.obtenerPreguntaDTO(id));
    }

    /**
     * Da de alta una nueva pregunta validando campos obligatorios, suma de ponderaciones igual a 10
     * y ausencia de duplicados por nombre y texto (CU021).
     *
     * @param preguntaDTO datos de la pregunta a registrar
     * @return respuesta HTTP 201 (Created) con la pregunta persistida
     */
    @PostMapping
    @Operation(summary = "Dar de alta pregunta (CU021)", description = "Registra una nueva pregunta validando ponderaciones (suma=10) y duplicados")
    public ResponseEntity<PreguntaDTO> altaPregunta(@RequestBody PreguntaDTO preguntaDTO) {
        PreguntaDTO creada = gestorPregunta.altaPregunta(preguntaDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(creada);
    }

    /**
     * Modifica una pregunta existente (CU022). La competencia y el factor no se pueden cambiar.
     *
     * @param id identificador de la pregunta a modificar
     * @param preguntaDTO datos modificados de la pregunta
     * @return respuesta HTTP 200 con {@link MensajeDTO} "La operación ha culminado con éxito"
     */
    @PutMapping("/{id}")
    @Operation(summary = "Modificar pregunta (CU022)", description = "Actualiza nombre, texto, descripcion, opcion de respuesta y ponderaciones")
    public ResponseEntity<MensajeDTO> modificarPregunta(@PathVariable int id, @RequestBody PreguntaDTO preguntaDTO) {
        gestorPregunta.modificarPregunta(id, preguntaDTO);
        return ResponseEntity.ok(new MensajeDTO(HttpStatus.OK.value(), true, "La operación ha culminado con éxito"));
    }

    /**
     * Genera una propuesta autocompletada de pregunta mediante servicio de IA (CU033).
     *
     * @param idCompetencia identificador de competencia
     * @param idFactor identificador de factor
     * @return respuesta HTTP 200 con {@link PreguntaDTO} sugerido
     */
    @PostMapping("/generar-ia")
    @Operation(summary = "Generar pregunta con IA (CU033)", description = "Autocompleta nombre, texto y descripcion para una competencia y factor")
    public ResponseEntity<PreguntaDTO> generarConIA(
            @RequestParam int idCompetencia,
            @RequestParam int idFactor) {
        return ResponseEntity.ok(gestorPregunta.generarPreguntaConIADTO(idCompetencia, idFactor));
    }

    /**
     * Realiza la baja logica de una pregunta seleccionada en la grilla (CU020 / CU023).
     *
     * @param id identificador de la pregunta a eliminar
     * @return respuesta HTTP 200 con {@link MensajeDTO} de confirmacion
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar pregunta", description = "Elimina logicamente una pregunta del catalogo")
    public ResponseEntity<MensajeDTO> eliminarPregunta(@PathVariable int id) {
        // Provisorio hasta implementar el CU001: no hay usuario autenticado, se registra el perfil.
        // Con el CU001, el usuario sale de la sesion del consultor.
        Pregunta eliminada = gestorPregunta.bajaPregunta(id, USUARIO_SIN_AUTENTICACION);
        return ResponseEntity.ok(new MensajeDTO(HttpStatus.OK.value(), true,
                "Los datos de la pregunta " + eliminada.getNombre() + " han sido eliminados del sistema."));
    }
}