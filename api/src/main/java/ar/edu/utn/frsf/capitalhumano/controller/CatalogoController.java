package ar.edu.utn.frsf.capitalhumano.controller;

import ar.edu.utn.frsf.capitalhumano.dto.PuestoDTO;
import ar.edu.utn.frsf.capitalhumano.gestor.GestorCompetencia;
import ar.edu.utn.frsf.capitalhumano.gestor.GestorPuesto;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST encargado de proveer los datos maestros del sistema
 * (empresas, puestos, competencias, factores y opciones de respuesta)
 * para poblar los selectores de las pantallas de los CUs.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see GestorCompetencia
 * @see GestorPuesto
 */
@RestController
@RequestMapping("/api/catalogos")
@Tag(name = "Catalogos Maestros", description = "Consultas de Empresas, Puestos, Competencias, Factores y Opciones de Respuesta")
public class CatalogoController {

    private final GestorCompetencia gestorCompetencia;
    private final GestorPuesto gestorPuesto;

    /**
     * Constructor con inyeccion de los gestores de competencias y puestos.
     *
     * @param gestorCompetencia gestor de competencias, factores y opciones
     * @param gestorPuesto gestor de puestos y empresas
     */
    public CatalogoController(GestorCompetencia gestorCompetencia, GestorPuesto gestorPuesto) {
        this.gestorCompetencia = gestorCompetencia;
        this.gestorPuesto = gestorPuesto;
    }

    /**
     * Lista todas las empresas registradas en el sistema.
     *
     * @return respuesta HTTP 200 con la lista de {@link Empresa}
     */
    @GetMapping("/empresas")
    @Operation(summary = "Listar empresas", description = "Obtiene todas las empresas clientes registradas")
    public ResponseEntity<List<Empresa>> listarEmpresas() {
        return ResponseEntity.ok(gestorPuesto.obtenerEmpresas());
    }

    /**
     * Lista todos los puestos activos junto con sus competencias y ponderaciones minimas.
     *
     * @return respuesta HTTP 200 con la lista de {@link PuestoDTO}
     */
    @GetMapping("/puestos")
    @Operation(summary = "Listar puestos", description = "Obtiene todos los puestos activos y sus competencias requeridas")
    public ResponseEntity<List<PuestoDTO>> listarPuestos() {
        return ResponseEntity.ok(gestorPuesto.obtenerPuestos());
    }

    /**
     * Obtiene el detalle de un puesto especifico por su codigo.
     *
     * @param codigo codigo identificador del puesto
     * @return respuesta HTTP 200 con el {@link PuestoDTO} correspondiente
     */
    @GetMapping("/puestos/{codigo}")
    @Operation(summary = "Obtener puesto por codigo", description = "Devuelve el detalle y competencias de un puesto")
    public ResponseEntity<PuestoDTO> obtenerPuesto(@PathVariable String codigo) {
        return ResponseEntity.ok(gestorPuesto.obtenerPuestoDTO(codigo));
    }

    /**
     * Lista todas las competencias tecnicas y actitudinales disponibles.
     *
     * @return respuesta HTTP 200 con la lista de {@link Competencia}
     */
    @GetMapping("/competencias")
    @Operation(summary = "Listar competencias", description = "Obtiene todas las competencias del catalogo")
    public ResponseEntity<List<Competencia>> listarCompetencias() {
        return ResponseEntity.ok(gestorCompetencia.obtenerCompetencias());
    }

    /**
     * Lista los factores pertenecientes a una competencia especifica.
     *
     * @param idCompetencia identificador de la competencia padre
     * @return respuesta HTTP 200 con la lista de {@link Factor} asociados
     */
    @GetMapping("/competencias/{idCompetencia}/factores")
    @Operation(summary = "Listar factores por competencia", description = "Obtiene los factores asociados a una competencia")
    public ResponseEntity<List<Factor>> listarFactoresPorCompetencia(@PathVariable int idCompetencia) {
        Competencia comp = gestorCompetencia.obtenerCompetenciaPorId(idCompetencia);
        return ResponseEntity.ok(gestorCompetencia.obtenerFactoresPorCompetencia(comp));
    }

    /**
     * Lista todas las plantillas de opciones de respuesta con sus items ordenados.
     *
     * @return respuesta HTTP 200 con la lista de {@link OpcionRespuesta}
     */
    @GetMapping("/opciones-respuesta")
    @Operation(summary = "Listar opciones de respuesta", description = "Obtiene las opciones de respuesta configurables y sus items")
    public ResponseEntity<List<OpcionRespuesta>> listarOpcionesRespuesta() {
        return ResponseEntity.ok(gestorCompetencia.obtenerOpcionesRespuesta());
    }
}