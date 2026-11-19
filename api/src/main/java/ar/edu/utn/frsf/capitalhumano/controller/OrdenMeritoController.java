package ar.edu.utn.frsf.capitalhumano.controller;

import ar.edu.utn.frsf.capitalhumano.dto.EvaluacionDTO;
import ar.edu.utn.frsf.capitalhumano.dto.OrdenMeritoDTO;
import ar.edu.utn.frsf.capitalhumano.dto.PuestoDTO;
import ar.edu.utn.frsf.capitalhumano.gestor.GestorOrdenMerito;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Controlador REST que expone el flujo completo del caso de uso
 * CU028 (Emitir Orden de Merito).
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see GestorOrdenMerito
 * @see OrdenMeritoDTO
 */
@RestController
@RequestMapping("/api/orden-merito")
@Tag(name = "Orden de Merito (CU028)", description = "Busqueda de puestos evaluados y emision del reporte de Orden de Merito")
public class OrdenMeritoController {

    private final GestorOrdenMerito gestorOrdenMerito;

    /**
     * Constructor con inyeccion de {@link GestorOrdenMerito}.
     *
     * @param gestorOrdenMerito controlador de negocio de orden de merito
     */
    public OrdenMeritoController(GestorOrdenMerito gestorOrdenMerito) {
        this.gestorOrdenMerito = gestorOrdenMerito;
    }

    /**
     * Busca puestos que coincidan con al menos un criterio de filtrado (codigo, nombre o empresa)
     * e informa cantidad de candidatos y evaluaciones completas (Pasos 3 y 4 del CU028).
     *
     * @param codigo filtro parcial por codigo de puesto (opcional)
     * @param nombre filtro parcial por nombre de puesto (opcional)
     * @param idEmpresa identificador de empresa (opcional)
     * @return respuesta HTTP 200 con la lista de {@link PuestoDTO}
     */
    @GetMapping("/puestos")
    @Operation(summary = "Buscar puestos con evaluaciones (CU028)", description = "Filtra puestos exigiendo al menos un criterio y muestra cantidad de candidatos y evaluaciones completas")
    public ResponseEntity<List<PuestoDTO>> buscarPuestos(
            @RequestParam(required = false) String codigo,
            @RequestParam(required = false) String nombre,
            @RequestParam(required = false) Integer idEmpresa) {
        return ResponseEntity.ok(gestorOrdenMerito.buscarPuestosConEvaluaciones(codigo, nombre, idEmpresa));
    }

    /**
     * Recupera las evaluaciones registradas para un puesto especifico para que el consultor
     * seleccione cuales incluir o elija TODAS (Pasos 5 y 6 del CU028).
     *
     * @param codigoPuesto codigo identificador del puesto
     * @return respuesta HTTP 200 con la lista de {@link EvaluacionDTO} del puesto
     */
    @GetMapping("/puestos/{codigoPuesto}/evaluaciones")
    @Operation(summary = "Listar evaluaciones de un puesto (CU028)", description = "Obtiene las evaluaciones asociadas al puesto seleccionado")
    public ResponseEntity<List<EvaluacionDTO>> obtenerEvaluacionesDePuesto(@PathVariable String codigoPuesto) {
        return ResponseEntity.ok(gestorOrdenMerito.obtenerEvaluacionesDePuestoDTO(codigoPuesto));
    }

    /**
     * Emite y persiste el Orden de Merito para el puesto y evaluaciones seleccionadas
     * (o todas si la lista esta vacia), retornando los candidatos aprobados ordenados
     * por puntaje, los no aprobados y el resto agrupado por estado (Pasos 6 a 10 del CU028).
     *
     * @param request codigo de puesto, lista opcional de evaluaciones y nombre del emisor
     * @return respuesta HTTP 201 con {@link OrdenMeritoDTO} listo para visualizar e imprimir
     */
    @PostMapping("/emitir")
    @Operation(summary = "Emitir Orden de Merito (CU028)", description = "Genera y persiste el orden de merito clasificando aprobados, no aprobados e incompletos")
    public ResponseEntity<OrdenMeritoDTO> emitirOrdenMerito(@RequestBody EmitirOrdenMeritoRequest request) {
        OrdenMeritoDTO reporte = gestorOrdenMerito.emitirOrdenMerito(
                request.getCodigoPuesto(),
                request.getIdsEvaluaciones(),
                request.getEmisor());
        return ResponseEntity.status(HttpStatus.CREATED).body(reporte);
    }

    /**
     * Cuerpo de peticion para emitir un Orden de Merito en el CU028.
     *
     * @author Caraballo, Lucas
     * @author Causero, Alejo
     * @author Diaz, Daniela
     * @author Faccioli, Dafne
     * @version 1.0
     */
    public static class EmitirOrdenMeritoRequest {
        private String codigoPuesto;
        private List<Integer> idsEvaluaciones;
        private String emisor;

        /**
         * Obtiene el codigo del puesto evaluado.
         *
         * @return codigo del puesto
         */
        public String getCodigoPuesto() {
            return codigoPuesto;
        }

        /**
         * Establece el codigo del puesto evaluado.
         *
         * @param codigoPuesto codigo del puesto
         */
        public void setCodigoPuesto(String codigoPuesto) {
            this.codigoPuesto = codigoPuesto;
        }

        /**
         * Obtiene los identificadores de evaluaciones seleccionadas (vacio implica TODAS).
         *
         * @return lista de identificadores de evaluacion
         */
        public List<Integer> getIdsEvaluaciones() {
            return idsEvaluaciones;
        }

        /**
         * Establece los identificadores de evaluaciones seleccionadas.
         *
         * @param idsEvaluaciones lista de identificadores de evaluacion
         */
        public void setIdsEvaluaciones(List<Integer> idsEvaluaciones) {
            this.idsEvaluaciones = idsEvaluaciones;
        }

        /**
         * Obtiene el nombre del consultor emisor.
         *
         * @return nombre del emisor
         */
        public String getEmisor() {
            return emisor;
        }

        /**
         * Establece el nombre del consultor emisor.
         *
         * @param emisor nombre del emisor
         */
        public void setEmisor(String emisor) {
            this.emisor = emisor;
        }
    }
}