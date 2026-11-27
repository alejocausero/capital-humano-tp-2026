package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.dao.EmpresaDAO;
import ar.edu.utn.frsf.capitalhumano.dao.EvaluacionDAO;
import ar.edu.utn.frsf.capitalhumano.dao.OrdenMeritoDAO;
import ar.edu.utn.frsf.capitalhumano.dao.PuestoDAO;
import ar.edu.utn.frsf.capitalhumano.dao.ResultadoEvaluacionDAO;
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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de {@link GestorOrdenMerito} (CU028 - Emitir Orden de Merito).
 * Los DAO se reemplazan por mocks: no se usa la base de datos.
 */
@DisplayName("GestorOrdenMerito")
class GestorOrdenMeritoTest {

    private PuestoDAO puestoDAO;
    private EvaluacionDAO evaluacionDAO;
    private ResultadoEvaluacionDAO resultadoDAO;
    private OrdenMeritoDAO ordenMeritoDAO;
    private EmpresaDAO empresaDAO;
    private GestorOrdenMerito gestor;

    private Empresa techSolutions;
    private Puesto devSr;

    @BeforeEach
    void preparar() {
        puestoDAO = mock(PuestoDAO.class);
        evaluacionDAO = mock(EvaluacionDAO.class);
        resultadoDAO = mock(ResultadoEvaluacionDAO.class);
        ordenMeritoDAO = mock(OrdenMeritoDAO.class);
        empresaDAO = mock(EmpresaDAO.class);
        DAOFactory daoFactory = mock(DAOFactory.class);
        when(daoFactory.getPuestoDAO()).thenReturn(puestoDAO);
        when(daoFactory.getEvaluacionDAO()).thenReturn(evaluacionDAO);
        when(daoFactory.getResultadoEvaluacionDAO()).thenReturn(resultadoDAO);
        when(daoFactory.getOrdenMeritoDAO()).thenReturn(ordenMeritoDAO);
        when(daoFactory.getEmpresaDAO()).thenReturn(empresaDAO);
        gestor = new GestorOrdenMerito(daoFactory);

        techSolutions = new Empresa(1, "TECHSOLUTIONS S.A.");
        devSr = new Puesto("DEV-SR", "DESARROLLADOR FULLSTACK SENIOR", "", techSolutions);
        when(puestoDAO.buscarPorCodigo("DEV-SR")).thenReturn(devSr);
    }

    // ------------------------------------------------------------------ datos de prueba

    /** Crea una evaluacion del puesto DEV-SR y la deja disponible en el DAO por su id. */
    private Evaluacion evaluacion(int id, String apellido, String estado) {
        Candidato c = new Candidato(id, "NOMBRE" + id, apellido, "DNI", "3000000" + id, null, null);
        Cuestionario cuest = new Cuestionario();
        cuest.setEstado(estado);
        cuest.setFechaInicio(LocalDateTime.of(2026, 11, 10, 10, 0));
        cuest.setUltimoIngreso(LocalDateTime.of(2026, 11, 10, 10, 30));
        if ("Completo".equals(estado)) {
            cuest.setFechaFin(LocalDateTime.of(2026, 11, 10, 11, 30));
        }
        cuest.setCantidadAccesos(2);
        Evaluacion ev = new Evaluacion();
        ev.setIdEvaluacion(id);
        ev.setEstado(estado);
        ev.setCandidato(c);
        ev.setPuesto(devSr);
        ev.setEmpresa(techSolutions);
        ev.setCuestionario(cuest);
        when(evaluacionDAO.buscarPorId(id)).thenReturn(ev);
        return ev;
    }

    /** Registra en el DAO el resultado ya calculado de una evaluacion completa. */
    private void resultado(Evaluacion ev, double puntaje, boolean aprobado) {
        ResultadoEvaluacion r = new ResultadoEvaluacion(ev);
        r.setPuntajeTotal(puntaje);
        r.setAprobado(aprobado);
        when(resultadoDAO.buscarPorEvaluacion(ev.getIdEvaluacion())).thenReturn(r);
    }

    private static List<String> apellidos(List<OrdenMeritoItemDTO> items) {
        return items.stream().map(OrdenMeritoItemDTO::getApellido).collect(Collectors.toList());
    }

    // ------------------------------------------------------------------ busqueda de puestos

    @Nested
    @DisplayName("Buscar puestos (pasos 3 y 4)")
    class BuscarPuestos {

        @Test
        @DisplayName("sin criterios informa el error")
        void sinCriterios() {
            NegocioException ex = assertThrows(NegocioException.class,
                    () -> gestor.buscarPuestosConEvaluaciones(" ", null, (Integer) null));
            assertTrue(ex.getMessage().contains("al menos un criterio"));
            verifyNoInteractions(puestoDAO);
        }

        @Test
        @DisplayName("informa la cantidad de candidatos y de evaluaciones completas de cada puesto")
        void conteos() {
            Evaluacion a = evaluacion(1, "MARTINEZ", "Completo");
            Evaluacion b = evaluacion(2, "RODRIGUEZ", "Activo");
            when(empresaDAO.buscarPorId(1)).thenReturn(techSolutions);
            when(puestoDAO.buscar(null, null, techSolutions)).thenReturn(List.of(devSr));
            when(evaluacionDAO.buscarPorPuesto(devSr)).thenReturn(List.of(a, b));
            when(evaluacionDAO.buscarCompletasPorPuesto(devSr)).thenReturn(List.of(a));

            List<PuestoDTO> puestos = gestor.buscarPuestosConEvaluaciones(null, null, 1);

            assertEquals(1, puestos.size());
            PuestoDTO p = puestos.get(0);
            assertEquals("DEV-SR", p.getCodigo());
            assertEquals("TECHSOLUTIONS S.A.", p.getEmpresa());
            assertEquals(2, p.getCantidadCandidatos());
            assertEquals(1, p.getEvaluacionesCompletas());
        }

        @Test
        @DisplayName("un candidato evaluado dos veces para el mismo puesto se cuenta una sola vez")
        void candidatosDistintos() {
            Evaluacion primera = evaluacion(1, "MARTINEZ", "Incompleto");
            Evaluacion segunda = evaluacion(2, "MARTINEZ", "Completo");
            segunda.setCandidato(primera.getCandidato());
            when(puestoDAO.buscar("DEV-SR", null, null)).thenReturn(List.of(devSr));
            when(evaluacionDAO.buscarPorPuesto(devSr)).thenReturn(List.of(primera, segunda));
            when(evaluacionDAO.buscarCompletasPorPuesto(devSr)).thenReturn(List.of(segunda));

            PuestoDTO p = gestor.buscarPuestosConEvaluaciones("DEV-SR", null, (Integer) null).get(0);

            assertEquals(1, p.getCantidadCandidatos());
            assertEquals(1, p.getEvaluacionesCompletas());
        }

        @Test
        @DisplayName("busca por nombre del puesto, aunque el puesto no tenga empresa")
        void porNombre() {
            Puesto sinEmpresa = new Puesto("QA-JR", "TESTER JUNIOR", "", null);
            when(puestoDAO.buscar(null, "TESTER", null)).thenReturn(List.of(sinEmpresa));
            when(evaluacionDAO.buscarPorPuesto(sinEmpresa)).thenReturn(List.of());
            when(evaluacionDAO.buscarCompletasPorPuesto(sinEmpresa)).thenReturn(List.of());

            List<PuestoDTO> puestos = gestor.buscarPuestosConEvaluaciones(null, "TESTER", (Integer) null);

            assertEquals(1, puestos.size());
            assertEquals("QA-JR", puestos.get(0).getCodigo());
            assertNull(puestos.get(0).getEmpresa());
            assertEquals(0, puestos.get(0).getCantidadCandidatos());
            verifyNoInteractions(empresaDAO);
        }

        @Test
        @DisplayName("una empresa con id 0 no cuenta como criterio")
        void empresaCero() {
            assertThrows(NegocioException.class, () -> gestor.buscarPuestosConEvaluaciones("", "", 0));
            verifyNoInteractions(puestoDAO);
        }

        @Test
        @DisplayName("la busqueda por codigo no consulta empresas")
        void porCodigo() {
            when(puestoDAO.buscar("DEV", null, null)).thenReturn(List.of());
            assertTrue(gestor.buscarPuestosConEvaluaciones("DEV", null, (Integer) null).isEmpty());
            verifyNoInteractions(empresaDAO);
            assertTrue(gestor.buscarPuestosConEvaluaciones("DEV", null, (Empresa) null).isEmpty());
        }
    }

    // ------------------------------------------------------------------ evaluaciones del puesto

    @Nested
    @DisplayName("Evaluaciones del puesto (pasos 5 y 6)")
    class EvaluacionesDelPuesto {

        @Test
        @DisplayName("un puesto sin evaluaciones dispara el flujo 6.A")
        void sinEvaluaciones() {
            when(evaluacionDAO.buscarPorPuesto(devSr)).thenReturn(List.of());
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.obtenerEvaluacionesDePuestoDTO("DEV-SR"));
            assertTrue(ex.getMessage().contains("no posee evaluaciones"));
        }

        @Test
        @DisplayName("un codigo inexistente o vacio informa el error")
        void puestoInvalido() {
            assertThrows(NegocioException.class, () -> gestor.obtenerEvaluacionesDePuestoDTO("NO-EXISTE"));
            assertThrows(NegocioException.class, () -> gestor.obtenerEvaluacionesDePuestoDTO("  "));
            assertThrows(NegocioException.class, () -> gestor.obtenerEvaluacionesDePuestoDTO(null));
        }

        @Test
        @DisplayName("devuelve los datos del candidato y el estado del cuestionario")
        void listaEvaluaciones() {
            Evaluacion completa = evaluacion(1, "MARTINEZ", "Completo");
            completa.setFechaFinalizacion(new Date());
            Evaluacion sinCuestionario = evaluacion(2, "SOSA", "Activo");
            sinCuestionario.setCuestionario(null);
            when(evaluacionDAO.buscarPorPuesto(devSr)).thenReturn(List.of(completa, sinCuestionario));

            List<EvaluacionDTO> lista = gestor.obtenerEvaluacionesDePuestoDTO("DEV-SR");

            assertEquals(2, lista.size());
            assertEquals("MARTINEZ", lista.get(0).getApellidoCandidato());
            assertEquals("Completo", lista.get(0).getEstado());
            assertNotNull(lista.get(0).getFechaFinalizacion());
            assertEquals("Activo", lista.get(1).getEstado());
            assertNull(lista.get(1).getFechaFinalizacion());
        }
    }

    // ------------------------------------------------------------------ emision

    @Nested
    @DisplayName("Emitir orden de merito (pasos 7 a 10)")
    class Emitir {

        private Evaluacion martinez, lopez, sosa, rodriguez, fernandez, ruiz;

        @BeforeEach
        void evaluacionesDelPuesto() {
            martinez = evaluacion(1, "MARTINEZ", "Completo");
            lopez = evaluacion(2, "LOPEZ", "Completo");
            sosa = evaluacion(3, "SOSA", "Completo");
            rodriguez = evaluacion(4, "RODRIGUEZ", "Activo");
            fernandez = evaluacion(5, "FERNANDEZ", "En Proceso");
            ruiz = evaluacion(6, "RUIZ", "Incompleto");
            resultado(martinez, 8.4, true);
            resultado(lopez, 9.1, true);
            resultado(sosa, 5.2, false);
            when(evaluacionDAO.buscarPorPuesto(devSr))
                    .thenReturn(List.of(martinez, lopez, sosa, rodriguez, fernandez, ruiz));
        }

        @Test
        @DisplayName("con TODAS ordena aprobados por puntaje, separa a los que no alcanzaron y agrupa el resto")
        void todas() {
            OrdenMeritoDTO orden = gestor.emitirOrdenMerito("DEV-SR", List.of(), "CONSULTOR");

            assertEquals(List.of("LOPEZ", "MARTINEZ"), apellidos(orden.getAprobados()));
            assertEquals(1, orden.getAprobados().get(0).getPosicion());
            assertEquals(2, orden.getAprobados().get(1).getPosicion());
            assertEquals(9.1, orden.getAprobados().get(0).getPuntajeTotal());

            assertEquals(List.of("SOSA"), apellidos(orden.getNoAlcanzaron()));
            assertNull(orden.getNoAlcanzaron().get(0).getPosicion());

            // el resto se agrupa por estado (alfabetico) y dentro de cada estado por apellido
            assertEquals(List.of("RODRIGUEZ", "FERNANDEZ", "RUIZ"), apellidos(orden.getRestoPorEstado()));
            assertTrue(orden.getRestoPorEstado().stream().allMatch(i -> i.getPuntajeTotal() == null));

            assertEquals("DEV-SR", orden.getCodigoPuesto());
            assertEquals("TECHSOLUTIONS S.A.", orden.getEmpresa());
            assertEquals("CONSULTOR", orden.getEmisor());
            assertNotNull(orden.getHoraEmision());
        }

        @Test
        @DisplayName("persiste la orden emitida con sus tres grupos")
        void persiste() {
            gestor.emitirOrdenMerito("DEV-SR", null, null);

            ArgumentCaptor<OrdenMerito> captor = ArgumentCaptor.forClass(OrdenMerito.class);
            verify(ordenMeritoDAO).guardar(captor.capture());
            OrdenMerito guardada = captor.getValue();
            assertEquals(2, guardada.getCandidatosAprobados().size());
            assertEquals(1, guardada.getCandidatosNoAlcanzaron().size());
            assertEquals(3, guardada.getCandidatosIncompletos().size());
            assertEquals(6, guardada.getEvaluacionesIncluidas().size());
            assertEquals("CONSULTOR", guardada.getEmisor());
        }

        @Test
        @DisplayName("con una seleccion solo incluye las evaluaciones elegidas")
        void seleccion() {
            OrdenMeritoDTO orden = gestor.emitirOrdenMerito("DEV-SR", List.of(1, 4), "ANA");

            assertEquals(List.of("MARTINEZ"), apellidos(orden.getAprobados()));
            assertTrue(orden.getNoAlcanzaron().isEmpty());
            assertEquals(List.of("RODRIGUEZ"), apellidos(orden.getRestoPorEstado()));
            assertEquals("ANA", orden.getEmisor());
        }

        @Test
        @DisplayName("ignora evaluaciones de otro puesto e informa si no queda ninguna valida")
        void seleccionDeOtroPuesto() {
            Evaluacion ajena = evaluacion(50, "GOMEZ", "Completo");
            ajena.setPuesto(new Puesto("PM-IT", "PROJECT MANAGER", "", techSolutions));

            NegocioException ex = assertThrows(NegocioException.class,
                    () -> gestor.emitirOrdenMerito("DEV-SR", List.of(50, 999), "CONSULTOR"));
            assertTrue(ex.getMessage().contains("al menos una evaluacion"));
            verify(ordenMeritoDAO, never()).guardar(any());
        }

        @Test
        @DisplayName("si una evaluacion completa no tiene resultado guardado lo calcula y lo guarda")
        void calculaResultadoFaltante() {
            when(resultadoDAO.buscarPorEvaluacion(1)).thenReturn(null);

            OrdenMeritoDTO orden = gestor.emitirOrdenMerito("DEV-SR", List.of(1), "CONSULTOR");

            verify(resultadoDAO).guardar(any(ResultadoEvaluacion.class));
            // sin competencias en el puesto el resultado calculado no aprueba
            assertEquals(List.of("MARTINEZ"), apellidos(orden.getNoAlcanzaron()));
        }

        @Test
        @DisplayName("incluye fechas y cantidad de accesos de cada candidato")
        void datosDelCuestionario() {
            OrdenMeritoDTO orden = gestor.emitirOrdenMerito("DEV-SR", List.of(1), "CONSULTOR");
            OrdenMeritoItemDTO item = orden.getAprobados().get(0);
            assertEquals("10/11/2026 10:00", item.getFechaInicio());
            assertEquals("10/11/2026 11:30", item.getFechaFin());
            assertEquals("10/11/2026 10:30", item.getUltimoIngreso());
            assertEquals(2, item.getCantidadAccesos());
        }

        @Test
        @DisplayName("generarOrdenMerito usa CONSULTOR como emisor por defecto")
        void generarConEmisorPorDefecto() {
            OrdenMerito orden = gestor.generarOrdenMerito(devSr, List.of(martinez, rodriguez));
            assertEquals("CONSULTOR", orden.getEmisor());
            assertEquals(1, orden.getCandidatosAprobados().size());
            assertEquals(1, orden.getCandidatosIncompletos().size());
        }

        @Test
        @DisplayName("el resto se agrupa por estado y por apellido aunque las evaluaciones lleguen desordenadas")
        void restoDesordenado() {
            Evaluacion zapata = evaluacion(7, "ZAPATA", "Activo");
            Evaluacion acosta = evaluacion(8, "ACOSTA", "Activo");
            when(evaluacionDAO.buscarPorPuesto(devSr))
                    .thenReturn(List.of(ruiz, zapata, fernandez, rodriguez, acosta));

            OrdenMeritoDTO orden = gestor.emitirOrdenMerito("DEV-SR", List.of(), "CONSULTOR");

            assertEquals(List.of("ACOSTA", "RODRIGUEZ", "ZAPATA", "FERNANDEZ", "RUIZ"),
                    apellidos(orden.getRestoPorEstado()));
        }

        @Test
        @DisplayName("con el emisor en blanco usa CONSULTOR")
        void emisorEnBlanco() {
            OrdenMeritoDTO orden = gestor.emitirOrdenMerito("DEV-SR", List.of(1), "   ");
            assertEquals("CONSULTOR", orden.getEmisor());
        }

        @Test
        @DisplayName("saltea una evaluacion que ya no existe en la base de datos")
        void evaluacionInexistente() {
            Evaluacion borrada = new Evaluacion();
            borrada.setIdEvaluacion(99);   // el DAO devuelve null para este id

            OrdenMerito orden = gestor.generarOrdenMerito(devSr, List.of(martinez, borrada));

            assertEquals(1, orden.getCandidatosAprobados().size());
            assertTrue(orden.getCandidatosNoAlcanzaron().isEmpty());
            assertTrue(orden.getCandidatosIncompletos().isEmpty());
        }

        @Test
        @DisplayName("un puesto sin evaluaciones no se puede emitir")
        void puestoSinEvaluaciones() {
            when(evaluacionDAO.buscarPorPuesto(devSr)).thenReturn(List.of());
            assertThrows(NegocioException.class, () -> gestor.emitirOrdenMerito("DEV-SR", List.of(), "CONSULTOR"));
        }
    }
}
