package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.CandidatoDAO;
import ar.edu.utn.frsf.capitalhumano.dao.CuestionarioDAO;
import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.dao.EmpresaDAO;
import ar.edu.utn.frsf.capitalhumano.dao.EvaluacionDAO;
import ar.edu.utn.frsf.capitalhumano.dao.ResultadoEvaluacionDAO;
import ar.edu.utn.frsf.capitalhumano.dto.CandidatoCuestionarioDTO;
import ar.edu.utn.frsf.capitalhumano.dto.CandidatoGestionDTO;
import ar.edu.utn.frsf.capitalhumano.dto.ItemRespuestaDTO;
import ar.edu.utn.frsf.capitalhumano.exception.AccesoDenegadoException;
import ar.edu.utn.frsf.capitalhumano.exception.NegocioException;
import ar.edu.utn.frsf.capitalhumano.model.Candidato;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Cuestionario;
import ar.edu.utn.frsf.capitalhumano.model.Empresa;
import ar.edu.utn.frsf.capitalhumano.model.Evaluacion;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.ItemRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.Pregunta;
import ar.edu.utn.frsf.capitalhumano.model.Puesto;
import ar.edu.utn.frsf.capitalhumano.model.RespuestaCompletada;
import ar.edu.utn.frsf.capitalhumano.model.ResultadoEvaluacion;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.apache.poi.ss.usermodel.Sheet;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.ByteArrayInputStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de {@link GestorEvaluacion} (CU025 - Evaluar a Candidatos y CU026 - Completar Cuestionario).
 * Los DAO y los gestores colaboradores se reemplazan por mocks: no se usa la base de datos.
 */
@DisplayName("GestorEvaluacion")
class GestorEvaluacionTest {

    private static final String ALFABETO_CLAVE = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";

    private CandidatoDAO candidatoDAO;
    private EvaluacionDAO evaluacionDAO;
    private CuestionarioDAO cuestionarioDAO;
    private ResultadoEvaluacionDAO resultadoDAO;
    private EmpresaDAO empresaDAO;
    private GestorCandidato gestorCandidato;
    private GestorPuesto gestorPuesto;
    private GestorCompetencia gestorCompetencia;
    private GestorPregunta gestorPregunta;
    private GestorEvaluacion gestor;

    private Empresa techSolutions;
    private Puesto devSr;
    private Candidato perez;
    private Candidato gomez;

    @BeforeEach
    void preparar() {
        candidatoDAO = mock(CandidatoDAO.class);
        evaluacionDAO = mock(EvaluacionDAO.class);
        cuestionarioDAO = mock(CuestionarioDAO.class);
        resultadoDAO = mock(ResultadoEvaluacionDAO.class);
        empresaDAO = mock(EmpresaDAO.class);
        DAOFactory daoFactory = mock(DAOFactory.class);
        when(daoFactory.getCandidatoDAO()).thenReturn(candidatoDAO);
        when(daoFactory.getEvaluacionDAO()).thenReturn(evaluacionDAO);
        when(daoFactory.getCuestionarioDAO()).thenReturn(cuestionarioDAO);
        when(daoFactory.getResultadoEvaluacionDAO()).thenReturn(resultadoDAO);
        when(daoFactory.getEmpresaDAO()).thenReturn(empresaDAO);

        gestorCandidato = mock(GestorCandidato.class);
        gestorPuesto = mock(GestorPuesto.class);
        gestorCompetencia = mock(GestorCompetencia.class);
        gestorPregunta = mock(GestorPregunta.class);
        gestor = new GestorEvaluacion(daoFactory, gestorCandidato, gestorPuesto, gestorCompetencia, gestorPregunta);

        techSolutions = new Empresa(1, "TECHSOLUTIONS S.A.");
        devSr = new Puesto("DEV-SR", "DESARROLLADOR FULLSTACK SENIOR", "", techSolutions);
        perez = new Candidato(7, "JUAN", "PEREZ", "DNI", "34555666", null, "juan@mail.com");
        gomez = new Candidato(8, "ANA", "GOMEZ", "DNI", "35111222", null, null);

        when(gestorPuesto.obtenerPuesto("DEV-SR")).thenReturn(devSr);
        when(empresaDAO.buscarPorId(1)).thenReturn(techSolutions);
        when(gestorCandidato.obtenerCandidato(7)).thenReturn(perez);
        when(gestorCandidato.obtenerCandidato(8)).thenReturn(gomez);
    }

    // ------------------------------------------------------------------ datos de prueba

    private static OpcionRespuesta siNo() {
        return new OpcionRespuesta(5, "SI / NO", List.of(new ItemRespuesta(1, "SI", 10), new ItemRespuesta(2, "NO", 0)));
    }

    private static Pregunta pregunta(int id, Factor factor) {
        Pregunta p = new Pregunta();
        p.setIdPregunta(id);
        p.setNombre("P" + id);
        p.setTextoPregunta("PREGUNTA " + id + "?");
        p.setFactor(factor);
        p.setOpcionDeRespuesta(siNo());
        return p;
    }

    /** Evaluacion de PEREZ sobre DEV-SR con su cuestionario en el estado indicado, registrada en el DAO. */
    private Evaluacion evaluacion(int id, String estadoCuestionario) {
        Cuestionario cuest = new Cuestionario();
        cuest.setIdCuestionario(id * 10);
        cuest.setEstado(estadoCuestionario);
        cuest.setClaveIngreso("ABCD1234");
        cuest.setInstrucciones("LEA ATENTAMENTE");
        cuest.setTiempoLimite(45);
        cuest.setFechaCreacion(LocalDateTime.now().minusHours(1));
        Evaluacion ev = new Evaluacion();
        ev.setIdEvaluacion(id);
        ev.setEstado(estadoCuestionario);
        ev.setCandidato(perez);
        ev.setPuesto(devSr);
        ev.setEmpresa(techSolutions);
        ev.setCuestionario(cuest);
        when(evaluacionDAO.buscarPorId(id)).thenReturn(ev);
        return ev;
    }

    /** Cuestionario "En Proceso" con las preguntas repartidas en bloques de 3, iniciado hace 10 minutos. */
    private Evaluacion enProceso(int id, int cantidadPreguntas) {
        Evaluacion ev = evaluacion(id, "En Proceso");
        Cuestionario cuest = ev.getCuestionario();
        Factor f = new Factor(1, "FACTOR", new Competencia(1, "COMPETENCIA"));
        List<Pregunta> preguntas = new ArrayList<>();
        Map<Integer, Integer> bloques = new HashMap<>();
        for (int i = 1; i <= cantidadPreguntas; i++) {
            preguntas.add(pregunta(i, f));
            bloques.put(i, (i - 1) / 3 + 1);
        }
        cuest.setPreguntas(preguntas);
        cuest.setBloquePorPregunta(bloques);
        cuest.setFechaInicio(LocalDateTime.now().minusMinutes(10));
        cuest.setCantidadAccesos(1);
        return ev;
    }

    private static List<ItemRespuestaDTO> respuestas(int... idsPregunta) {
        List<ItemRespuestaDTO> lista = new ArrayList<>();
        for (int id : idsPregunta) {
            ItemRespuestaDTO r = new ItemRespuestaDTO(1, "SI");
            r.setIdPregunta(id);
            lista.add(r);
        }
        return lista;
    }

    // ------------------------------------------------------------------ CU025

    @Nested
    @DisplayName("Evaluar a candidatos (CU025)")
    class EvaluarCandidatos {

        @Test
        @DisplayName("sin candidatos informa el error")
        void sinCandidatos() {
            assertThrows(NegocioException.class, () -> gestor.iniciarEvaluacion(List.<Integer>of(), "DEV-SR", 1));
            assertThrows(NegocioException.class, () -> gestor.iniciarEvaluacion((List<Integer>) null, "DEV-SR", 1));
            assertThrows(NegocioException.class, () -> gestor.iniciarEvaluacion(List.<Candidato>of(), devSr, techSolutions));
        }

        @Test
        @DisplayName("genera una clave de 8 caracteres por candidato y crea evaluacion y cuestionario Activos")
        void generaClaves() {
            List<CandidatoGestionDTO> resultado = gestor.iniciarEvaluacion(List.of(7, 8), "DEV-SR", 1);

            assertEquals(2, resultado.size());
            for (CandidatoGestionDTO dto : resultado) {
                String clave = dto.getClaveIngreso();
                assertEquals(8, clave.length());
                assertTrue(clave.chars().allMatch(ch -> ALFABETO_CLAVE.indexOf(ch) >= 0),
                        "la clave solo usa caracteres que no se confunden (sin 0, O, 1, I): " + clave);
                assertEquals("Activo", dto.getEstadoCuestionario());
            }
            assertEquals("PEREZ", resultado.get(0).getApellido());
            assertEquals("juan@mail.com", resultado.get(0).getEmail());
            assertEquals(perez.getClaveIngreso(), resultado.get(0).getClaveIngreso());

            verify(candidatoDAO).actualizar(perez);
            verify(candidatoDAO).actualizar(gomez);

            ArgumentCaptor<Evaluacion> evaluaciones = ArgumentCaptor.forClass(Evaluacion.class);
            verify(evaluacionDAO, times(2)).guardar(evaluaciones.capture());
            Evaluacion ev = evaluaciones.getAllValues().get(0);
            assertEquals("Activo", ev.getEstado());
            assertSame(devSr, ev.getPuesto());
            assertSame(techSolutions, ev.getEmpresa());

            ArgumentCaptor<Cuestionario> cuestionarios = ArgumentCaptor.forClass(Cuestionario.class);
            verify(cuestionarioDAO, times(2)).guardar(cuestionarios.capture(), anyInt());
            Cuestionario c = cuestionarios.getAllValues().get(0);
            assertEquals("Activo", c.getEstado());
            assertEquals(45, c.getTiempoLimite());
            assertEquals(0, c.getCantidadAccesos());
            assertNotNull(c.getFechaCreacion());
            assertEquals(perez.getClaveIngreso(), c.getClaveIngreso());
        }

        @Test
        @DisplayName("toda clave tiene 8 caracteres con al menos una letra y al menos un digito")
        void claveConLetrasYDigitos() {
            for (int i = 0; i < 10_000; i++) {
                String clave = gestor.generarClaveAleatoria();
                assertEquals(8, clave.length());
                assertTrue(clave.chars().anyMatch(Character::isLetter), "sin letras: " + clave);
                assertTrue(clave.chars().anyMatch(Character::isDigit), "sin digitos: " + clave);
                assertTrue(clave.chars().allMatch(ch -> ALFABETO_CLAVE.indexOf(ch) >= 0), clave);
            }
        }

        @Test
        @DisplayName("las claves generadas varian entre llamadas")
        void clavesAleatorias() {
            Set<String> claves = new HashSet<>();
            for (int i = 0; i < 20; i++) {
                claves.add(gestor.iniciarEvaluacion(List.of(7), "DEV-SR", 1).get(0).getClaveIngreso());
            }
            assertTrue(claves.size() > 15, "se esperaban claves distintas, se obtuvieron " + claves.size());
        }

        @Test
        @DisplayName("sin empresa usa la empresa del puesto")
        void empresaDelPuesto() {
            gestor.iniciarEvaluacion(List.of(7), "DEV-SR", 0);
            verify(evaluacionDAO).guardar(argThat(ev -> ev.getEmpresa() == techSolutions));
            verifyNoInteractions(empresaDAO);
        }

        @Test
        @DisplayName("sin empresa valida informa el error")
        void sinEmpresa() {
            when(empresaDAO.buscarPorId(99)).thenReturn(null);
            assertThrows(NegocioException.class, () -> gestor.iniciarEvaluacion(List.of(7), "DEV-SR", 99));
        }

        @Test
        @DisplayName("candidatos con cuestionario activo o en proceso disparan el flujo 6.A")
        void candidatoConCuestionarioActivo() {
            when(gestorCandidato.tieneCuestionarioActivo(gomez)).thenReturn(true);

            NegocioException ex = assertThrows(NegocioException.class,
                    () -> gestor.iniciarEvaluacion(List.of(7, 8), "DEV-SR", 1));
            assertTrue(ex.getMessage().contains("GOMEZ, ANA"));
            verify(evaluacionDAO, never()).guardar(any());
            verify(candidatoDAO, never()).actualizar(any());
        }

        @Test
        @DisplayName("el control de cuestionario activo tambien se aplica al iniciar con entidades")
        void candidatoActivoConEntidades() {
            when(gestorCandidato.tieneCuestionarioActivo(perez)).thenReturn(true);
            assertThrows(NegocioException.class, () -> gestor.iniciarEvaluacion(List.of(perez), devSr, techSolutions));
        }

        @Test
        @DisplayName("un puesto con competencias no evaluables dispara el flujo 9.A")
        void competenciasNoEvaluables() {
            doThrow(new NegocioException("Competencias no evaluables: LIDERAZGO AGIL"))
                    .when(gestorCompetencia).validarCompetenciasEvaluables(devSr);

            NegocioException ex = assertThrows(NegocioException.class,
                    () -> gestor.iniciarEvaluacion(List.of(7), "DEV-SR", 1));
            assertTrue(ex.getMessage().contains("LIDERAZGO AGIL"));
            verify(evaluacionDAO, never()).guardar(any());
        }

        @Test
        @DisplayName("exporta un Excel .xls con un renglon por candidato")
        void exportarExcel() throws Exception {
            CandidatoGestionDTO dto = new CandidatoGestionDTO();
            dto.setNroCandidato(7);
            dto.setApellido("PEREZ");
            dto.setNombre("JUAN");
            dto.setTipoDocumento("DNI");
            dto.setNroDocumento("34555666");
            dto.setClaveIngreso("ABCD1234");
            CandidatoGestionDTO incompleto = new CandidatoGestionDTO();
            incompleto.setNroCandidato(8);

            byte[] archivo = gestor.exportarCandidatosExcel(List.of(dto, incompleto), "DEV-SR");

            try (HSSFWorkbook libro = new HSSFWorkbook(new ByteArrayInputStream(archivo))) {
                Sheet hoja = libro.getSheet("Candidatos a Evaluar");
                assertEquals("Clave de Ingreso", hoja.getRow(0).getCell(5).getStringCellValue());
                assertEquals("PEREZ", hoja.getRow(1).getCell(1).getStringCellValue());
                assertEquals("ABCD1234", hoja.getRow(1).getCell(5).getStringCellValue());
                assertEquals("DEV-SR", hoja.getRow(1).getCell(6).getStringCellValue());
                assertEquals("", hoja.getRow(2).getCell(1).getStringCellValue());
                assertEquals(2, hoja.getLastRowNum());
            }
            assertTrue(gestor.exportarCandidatosExcel(null, null).length > 0);
        }

        @Test
        @DisplayName("el nombre del archivo sigue el formato aaaa-mm-dd-hh-mm-Funcion.xls")
        void nombreArchivo() {
            assertTrue(gestor.generarNombreArchivoExcel("Dev Sr/2").matches("\\d{4}-\\d{2}-\\d{2}-\\d{2}-\\d{2}-Dev_Sr_2\\.xls"));
            assertTrue(gestor.generarNombreArchivoExcel(null).endsWith("-Evaluacion.xls"));
        }

        @Test
        @DisplayName("obtenerCandidatosEvaluados filtra por empresa")
        void candidatosEvaluadosPorEmpresa() {
            Evaluacion propia = evaluacion(1, "Activo");
            Evaluacion otraEmpresa = evaluacion(2, "Activo");
            otraEmpresa.setEmpresa(new Empresa(2, "OTRA"));
            when(evaluacionDAO.buscarPorPuesto(devSr)).thenReturn(List.of(propia, otraEmpresa));

            assertEquals(List.of(propia), gestor.obtenerCandidatosEvaluados(devSr, techSolutions));
            assertEquals(2, gestor.obtenerCandidatosEvaluados(devSr, null).size());
        }
    }

    // ------------------------------------------------------------------ CU026: ingreso

    @Nested
    @DisplayName("Ingreso al cuestionario (CU026)")
    class Ingreso {

        @Test
        @DisplayName("con datos incompletos o inexistentes informa datos invalidos")
        void datosInvalidos() {
            assertThrows(NegocioException.class, () -> gestor.autenticarCandidato("DNI", "", "ABCD1234"));
            assertThrows(NegocioException.class, () -> gestor.autenticarCandidato(null, "1", "ABCD1234"));
            assertThrows(NegocioException.class, () -> gestor.autenticarCandidato("DNI", "1", null));
            when(candidatoDAO.buscarPorDocumento("DNI", "1")).thenReturn(null);
            assertThrows(NegocioException.class, () -> gestor.autenticarCandidato("DNI", "1", "ABCD1234"));
        }

        @Test
        @DisplayName("con campos en blanco informa datos invalidos sin consultar la base")
        void camposEnBlanco() {
            assertThrows(NegocioException.class, () -> gestor.autenticarCandidato("  ", "34555666", "ABCD1234"));
            assertThrows(NegocioException.class, () -> gestor.autenticarCandidato("DNI", null, "ABCD1234"));
            assertThrows(NegocioException.class, () -> gestor.autenticarCandidato("DNI", "34555666", "   "));
            verifyNoInteractions(candidatoDAO);
        }

        @Test
        @DisplayName("ignora las evaluaciones del candidato que no tienen cuestionario")
        void evaluacionSinCuestionario() {
            Evaluacion sinCuestionario = evaluacion(1, "Activo");
            sinCuestionario.setCuestionario(null);
            Evaluacion vigente = evaluacion(2, "Activo");
            when(candidatoDAO.buscarPorDocumento("DNI", "34555666")).thenReturn(perez);
            when(evaluacionDAO.buscarPorCandidato(perez)).thenReturn(List.of(sinCuestionario, vigente));

            CandidatoCuestionarioDTO dto = gestor.autenticarCandidato("DNI", "34555666", "ABCD1234");

            assertEquals(2, dto.getIdEvaluacion());
        }

        @Test
        @DisplayName("con clave incorrecta o cuestionario no vigente informa datos invalidos")
        void claveIncorrecta() {
            Evaluacion completa = evaluacion(1, "Completo");
            when(candidatoDAO.buscarPorDocumento("DNI", "34555666")).thenReturn(perez);
            when(evaluacionDAO.buscarPorCandidato(perez)).thenReturn(List.of(completa));

            assertThrows(NegocioException.class, () -> gestor.autenticarCandidato("DNI", "34555666", "OTRACLAV"));
            NegocioException ex = assertThrows(NegocioException.class,
                    () -> gestor.autenticarCandidato("DNI", "34555666", "ABCD1234"));
            assertTrue(ex.getMessage().contains("no son validos"));
        }

        @Test
        @DisplayName("un cuestionario Activo muestra las instrucciones (clave sin distinguir mayusculas)")
        void ingresoActivo() {
            Evaluacion ev = evaluacion(1, "Activo");
            when(candidatoDAO.buscarPorDocumento("DNI", "34555666")).thenReturn(perez);
            when(evaluacionDAO.buscarPorCandidato(perez)).thenReturn(List.of(ev));

            CandidatoCuestionarioDTO dto = gestor.autenticarCandidato(" DNI ", " 34555666 ", "abcd1234");

            assertEquals("Activo", dto.getEstadoCuestionario());
            assertEquals("LEA ATENTAMENTE", dto.getInstrucciones());
            assertEquals(1, dto.getBloqueActual());
            assertEquals(45 * 60L, dto.getTiempoRestanteSegundos());
            assertEquals("PEREZ", dto.getApellido());
            assertEquals("DESARROLLADOR FULLSTACK SENIOR", dto.getPuesto());
        }

        @Test
        @DisplayName("un cuestionario Activo vencido pasa a Sin Contestar (flujo 1.B)")
        void activoVencido() {
            Evaluacion ev = evaluacion(1, "Activo");
            ev.getCuestionario().setFechaCreacion(LocalDateTime.now().minusHours(73));

            assertThrows(NegocioException.class, () -> gestor.prepararIngresoCuestionario(1));
            assertEquals("Sin Contestar", ev.getCuestionario().getEstado());
            assertEquals("Sin Contestar", ev.getEstado());
            assertNotNull(ev.getCuestionario().getFechaCambioEstado(), "registra la fecha y hora del cambio de estado");
            assertNull(ev.getCuestionario().getUltimoIngreso(), "el candidato nunca ingreso: no hay ultimo ingreso");
            verify(cuestionarioDAO).actualizar(ev.getCuestionario());
            verify(evaluacionDAO).actualizar(ev);
        }

        @Test
        @DisplayName("En Proceso retoma en el primer bloque sin responder y suma un acceso (flujo 1.C)")
        void retomaEnProceso() {
            Evaluacion ev = enProceso(1, 6);
            Cuestionario cuest = ev.getCuestionario();
            for (Pregunta p : cuest.getPreguntas().subList(0, 3)) {
                cuest.agregarRespuesta(new RespuestaCompletada(p, p.getOpcionDeRespuesta().getItems().get(0)));
            }

            CandidatoCuestionarioDTO dto = gestor.prepararIngresoCuestionario(1);

            assertEquals(2, dto.getBloqueActual());
            assertEquals(2, dto.getTotalBloques());
            assertEquals(List.of(4, 5, 6), dto.getPreguntas().stream().map(p -> p.getIdPregunta()).collect(Collectors.toList()));
            assertEquals(2, cuest.getCantidadAccesos());
            assertNotNull(cuest.getUltimoIngreso());
            assertTrue(dto.getTiempoRestanteSegundos() > 0 && dto.getTiempoRestanteSegundos() <= 35 * 60L);
            verify(cuestionarioDAO).actualizar(cuest);
        }

        @Test
        @DisplayName("En Proceso con todas las preguntas respondidas queda en el ultimo bloque")
        void enProcesoTodoRespondido() {
            Evaluacion ev = enProceso(1, 6);
            Cuestionario cuest = ev.getCuestionario();
            for (Pregunta p : cuest.getPreguntas()) {
                cuest.agregarRespuesta(new RespuestaCompletada(p, p.getOpcionDeRespuesta().getItems().get(0)));
            }

            CandidatoCuestionarioDTO dto = gestor.prepararIngresoCuestionario(1);

            assertEquals(2, dto.getBloqueActual());
            assertEquals(2, dto.getTotalBloques());
            assertEquals("En Proceso", cuest.getEstado());
        }

        @Test
        @DisplayName("En Proceso sin fecha de inicio no vence y conserva el tiempo completo")
        void enProcesoSinFechaInicio() {
            Evaluacion ev = enProceso(1, 3);
            ev.getCuestionario().setFechaInicio(null);

            CandidatoCuestionarioDTO dto = gestor.prepararIngresoCuestionario(1);

            assertEquals("En Proceso", ev.getCuestionario().getEstado());
            assertEquals(45 * 60L, dto.getTiempoRestanteSegundos());
        }

        @Test
        @DisplayName("En Proceso con el tiempo vencido pasa a Incompleto")
        void enProcesoTiempoVencido() {
            Evaluacion ev = enProceso(1, 3);
            LocalDateTime ultimoIngreso = LocalDateTime.now().minusMinutes(30);
            ev.getCuestionario().setFechaInicio(LocalDateTime.now().minusMinutes(50));
            ev.getCuestionario().setUltimoIngreso(ultimoIngreso);

            assertThrows(NegocioException.class, () -> gestor.prepararIngresoCuestionario(1));
            assertEquals("Incompleto", ev.getCuestionario().getEstado());
            assertEquals(ultimoIngreso, ev.getCuestionario().getUltimoIngreso(), "el vencimiento no pisa el ultimo ingreso");
            assertTrue(ev.getCuestionario().getFechaCambioEstado().isAfter(ultimoIngreso));
        }

        @Test
        @DisplayName("En Proceso con el maximo de accesos pasa a Incompleto")
        void enProcesoMaximoAccesos() {
            Evaluacion ev = enProceso(1, 3);
            ev.getCuestionario().setCantidadAccesos(3);

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.prepararIngresoCuestionario(1));
            assertTrue(ex.getMessage().contains("accesos"));
            assertEquals("Incompleto", ev.getCuestionario().getEstado());
        }

        @Test
        @DisplayName("un cuestionario terminado o sin cuestionario no se puede responder")
        void noDisponible() {
            evaluacion(1, "Completo");
            assertThrows(NegocioException.class, () -> gestor.prepararIngresoCuestionario(1));
            evaluacion(2, "Activo").setCuestionario(null);
            assertThrows(NegocioException.class, () -> gestor.prepararIngresoCuestionario(2));
            when(evaluacionDAO.buscarPorId(3)).thenReturn(null);
            assertThrows(NegocioException.class, () -> gestor.prepararIngresoCuestionario(3));
        }

        @Test
        @DisplayName("al autenticar emite un token de sesion y guarda solo su hash")
        void emiteTokenDeSesion() {
            Evaluacion ev = evaluacion(1, "Activo");
            when(candidatoDAO.buscarPorDocumento("DNI", "34555666")).thenReturn(perez);
            when(evaluacionDAO.buscarPorCandidato(perez)).thenReturn(List.of(ev));

            CandidatoCuestionarioDTO dto = gestor.autenticarCandidato("DNI", "34555666", "ABCD1234");

            assertNotNull(dto.getTokenSesion());
            assertTrue(dto.getTokenSesion().length() >= 40, "token con al menos 256 bits de azar");
            ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
            verify(cuestionarioDAO).actualizarTokenSesion(eq(10), hash.capture());
            assertEquals(GestorEvaluacion.hashToken(dto.getTokenSesion()), hash.getValue());
            assertNotEquals(dto.getTokenSesion(), hash.getValue(), "en la base no se guarda el token en claro");
        }

        @Test
        @DisplayName("solo el token de la ultima autenticacion permite operar sobre el cuestionario")
        void validaTokenDeSesion() {
            Evaluacion ev = evaluacion(1, "En Proceso");
            ev.getCuestionario().setHashTokenSesion(GestorEvaluacion.hashToken("token-valido"));

            assertDoesNotThrow(() -> gestor.validarSesionCandidato(1, "token-valido"));
            assertThrows(AccesoDenegadoException.class, () -> gestor.validarSesionCandidato(1, "otro-token"));
            assertThrows(AccesoDenegadoException.class, () -> gestor.validarSesionCandidato(1, null));
            assertThrows(AccesoDenegadoException.class, () -> gestor.validarSesionCandidato(1, " "));
            assertThrows(AccesoDenegadoException.class, () -> gestor.validarSesionCandidato(2, "token-valido"),
                    "el token de una evaluacion no sirve para otra");

            ev.getCuestionario().setHashTokenSesion(null);
            assertThrows(AccesoDenegadoException.class, () -> gestor.validarSesionCandidato(1, "token-valido"),
                    "sin autenticacion previa no hay sesion");
        }

        @Test
        @DisplayName("autenticacion solo por clave")
        void porClave() {
            when(candidatoDAO.buscarPorClaveIngreso("ABCD1234")).thenReturn(perez);
            assertSame(perez, gestor.autenticarCandidatoPorClave("ABCD1234"));
            assertThrows(NegocioException.class, () -> gestor.autenticarCandidatoPorClave("XXXX0000"));
        }
    }

    // ------------------------------------------------------------------ CU026: armado

    @Nested
    @DisplayName("Armado del cuestionario (CU026 paso 3)")
    class Armado {

        private Competencia comp;
        private Factor f1, f2, f3;

        @BeforeEach
        void catalogo() {
            comp = new Competencia(1, "GESTION DE PROYECTOS");
            f1 = new Factor(1, "ALCANCE", comp);
            f2 = new Factor(2, "TIEMPO", comp);
            f3 = new Factor(3, "COSTOS", comp);
            when(gestorCompetencia.obtenerCompetenciasPorPuesto("DEV-SR")).thenReturn(List.of(comp));
            when(gestorCompetencia.obtenerFactoresPorCompetencia(comp)).thenReturn(List.of(f1, f2, f3));
            when(gestorPregunta.buscarPreguntas(comp, f1, null)).thenReturn(List.of(pregunta(11, f1), pregunta(12, f1), pregunta(13, f1)));
            when(gestorPregunta.buscarPreguntas(comp, f2, null)).thenReturn(List.of(pregunta(21, f2), pregunta(22, f2)));
            when(gestorPregunta.buscarPreguntas(comp, f3, null)).thenReturn(List.of(pregunta(31, f3)));
        }

        @Test
        @DisplayName("elige 2 preguntas por factor, las agrupa en bloques de 3 y pasa a En Proceso")
        void armaCuestionario() {
            Evaluacion ev = evaluacion(1, "Activo");

            CandidatoCuestionarioDTO dto = gestor.armarCuestionario(1);

            Cuestionario cuest = ev.getCuestionario();
            assertEquals(4, cuest.getPreguntas().size(), "2 del factor ALCANCE + 2 de TIEMPO; COSTOS tiene solo 1");
            assertEquals(2, cuest.getPreguntas().stream().filter(p -> p.getFactor() == f1).count());
            assertTrue(cuest.getPreguntas().stream().noneMatch(p -> p.getFactor() == f3));
            assertEquals(Set.of(1, 2), new HashSet<>(cuest.getBloquePorPregunta().values()));
            assertEquals("En Proceso", cuest.getEstado());
            assertEquals("En Proceso", ev.getEstado());
            assertEquals(1, cuest.getCantidadAccesos());
            assertNotNull(cuest.getFechaInicio());
            assertEquals(1, dto.getBloqueActual());
            assertEquals(2, dto.getTotalBloques());
            assertEquals(3, dto.getPreguntas().size());
            assertEquals(2, dto.getPreguntas().get(0).getOpciones().size());
            verify(gestorCompetencia).validarCompetenciasEvaluables(devSr);
            verify(cuestionarioDAO).actualizar(cuest);
            verify(evaluacionDAO).actualizar(ev);
        }

        @Test
        @DisplayName("si la configuracion de preguntas por bloque es 0 usa bloques de 3")
        void bloquesPorDefecto() {
            ReflectionTestUtils.setField(gestor, "preguntasPorBloque", 0);
            Evaluacion ev = evaluacion(1, "Activo");

            CandidatoCuestionarioDTO dto = gestor.armarCuestionario(1);

            assertEquals(Set.of(1, 2), new HashSet<>(ev.getCuestionario().getBloquePorPregunta().values()));
            assertEquals(3, dto.getPreguntas().size());
        }

        @Test
        @DisplayName("sin preguntas suficientes informa el error")
        void sinPreguntas() {
            evaluacion(1, "Activo");
            when(gestorCompetencia.obtenerFactoresPorCompetencia(comp)).thenReturn(List.of(f3));
            assertThrows(NegocioException.class, () -> gestor.armarCuestionario(1));
        }

        @Test
        @DisplayName("si ya estaba armado retoma el cuestionario existente")
        void yaArmado() {
            Evaluacion ev = enProceso(1, 3);
            gestor.armarCuestionario(1);
            assertEquals(2, ev.getCuestionario().getCantidadAccesos());
            verifyNoInteractions(gestorPregunta);
        }

        @Test
        @DisplayName("un cuestionario vencido o inexistente no se arma")
        void vencidoOInexistente() {
            Evaluacion vencido = evaluacion(1, "Activo");
            vencido.getCuestionario().setFechaCreacion(LocalDateTime.now().minusDays(4));
            assertThrows(NegocioException.class, () -> gestor.armarCuestionario(1));
            assertEquals("Sin Contestar", vencido.getCuestionario().getEstado());

            evaluacion(2, "Activo").setCuestionario(null);
            assertThrows(NegocioException.class, () -> gestor.armarCuestionario(2));
        }
    }

    // ------------------------------------------------------------------ CU026: respuestas

    @Nested
    @DisplayName("Responder bloques (CU026 pasos 5 a 8)")
    class Responder {

        @Test
        @DisplayName("un bloque intermedio guarda las respuestas y avanza al siguiente")
        void bloqueIntermedio() {
            Evaluacion ev = enProceso(1, 6);

            CandidatoCuestionarioDTO dto = gestor.responderBloque(1, 1, respuestas(1, 2, 3));

            assertEquals(2, dto.getBloqueActual());
            assertEquals(3, ev.getCuestionario().getRespuestas().size());
            assertEquals("En Proceso", ev.getCuestionario().getEstado());
            verify(cuestionarioDAO).actualizar(ev.getCuestionario());
            verify(resultadoDAO, never()).guardar(any());
        }

        @Test
        @DisplayName("el ultimo bloque completa la evaluacion y guarda el resultado")
        void ultimoBloque() {
            Evaluacion ev = enProceso(1, 3);

            CandidatoCuestionarioDTO dto = gestor.responderBloque(1, 1, respuestas(1, 2, 3));

            assertEquals("Completo", dto.getEstadoCuestionario());
            assertTrue(dto.getPreguntas().isEmpty());
            assertEquals("Completo", ev.getEstado());
            assertNotNull(ev.getFechaFinalizacion());
            assertNotNull(ev.getCuestionario().getFechaFin());
            verify(resultadoDAO).guardar(any(ResultadoEvaluacion.class));
            verify(evaluacionDAO).actualizar(ev);
        }

        @Test
        @DisplayName("con preguntas sin responder informa el error del flujo 6.A")
        void preguntasSinResponder() {
            Evaluacion ev = enProceso(1, 3);
            List<ItemRespuestaDTO> incompletas = respuestas(1, 2);
            ItemRespuestaDTO sinOpcion = new ItemRespuestaDTO(0, "");
            sinOpcion.setIdPregunta(3);
            incompletas.add(sinOpcion);

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 1, incompletas));
            assertTrue(ex.getMessage().endsWith("Preguntas sin responder: C."), ex.getMessage());
            assertTrue(ev.getCuestionario().getRespuestas().isEmpty());
            assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 1, null));
        }

        @Test
        @DisplayName("informa todas las preguntas que faltan responder, con su letra en el bloque")
        void variasSinResponder() {
            enProceso(1, 3);
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 1, respuestas(2)));
            assertTrue(ex.getMessage().endsWith("Preguntas sin responder: A, C."), ex.getMessage());
        }

        @Test
        @DisplayName("no permite saltear bloques ni completar el cuestionario desde el ultimo bloque")
        void noSalteaBloques() {
            Evaluacion ev = enProceso(1, 6);

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 2, respuestas(4, 5, 6)));
            assertTrue(ex.getMessage().contains("bloque pendiente: 1"), ex.getMessage());
            assertTrue(ev.getCuestionario().getRespuestas().isEmpty());
            assertEquals("En Proceso", ev.getCuestionario().getEstado());
            verify(resultadoDAO, never()).guardar(any());
            verify(cuestionarioDAO, never()).actualizar(any());
        }

        @Test
        @DisplayName("no permite volver a responder un bloque ya confirmado")
        void noReescribeBloques() {
            Evaluacion ev = enProceso(1, 6);
            gestor.responderBloque(1, 1, respuestas(1, 2, 3));

            List<ItemRespuestaDTO> cambiadas = respuestas(1, 2, 3);
            cambiadas.forEach(r -> r.setOrden(2));
            assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 1, cambiadas));

            assertTrue(ev.getCuestionario().getRespuestas().stream()
                    .allMatch(r -> r.getItemSeleccionado().getOrden() == 1), "las respuestas del bloque 1 no cambian");
        }

        @Test
        @DisplayName("con todas las preguntas respondidas no acepta mas bloques")
        void todoRespondido() {
            Evaluacion ev = enProceso(1, 3);
            for (Pregunta p : ev.getCuestionario().getPreguntas()) {
                ev.getCuestionario().agregarRespuesta(new RespuestaCompletada(p, p.getOpcionDeRespuesta().getItems().get(0)));
            }
            assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 1, respuestas(1, 2, 3)));
            verify(resultadoDAO, never()).guardar(any());
        }

        @Test
        @DisplayName("rechaza una opcion que no pertenece a la pregunta")
        void opcionInvalida() {
            enProceso(1, 3);
            List<ItemRespuestaDTO> r = respuestas(1, 2, 3);
            r.get(0).setOrden(9);
            assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 1, r));
        }

        @Test
        @DisplayName("si se agoto el tiempo el cuestionario queda Incompleto")
        void tiempoAgotado() {
            Evaluacion ev = enProceso(1, 3);
            ev.getCuestionario().setFechaInicio(LocalDateTime.now().minusMinutes(46));

            assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 1, respuestas(1, 2, 3)));
            assertEquals("Incompleto", ev.getCuestionario().getEstado());
        }

        @Test
        @DisplayName("solo se responde un cuestionario En Proceso")
        void noEnProceso() {
            evaluacion(1, "Activo");
            assertThrows(NegocioException.class, () -> gestor.responderBloque(1, 1, respuestas(1)));
        }

        @Test
        @DisplayName("tiempoAgotado ignora evaluaciones sin cuestionario")
        void tiempoAgotadoSinCuestionario() {
            assertDoesNotThrow(() -> gestor.tiempoAgotado(null));
            assertDoesNotThrow(() -> gestor.tiempoAgotado(new Evaluacion()));
            verifyNoInteractions(cuestionarioDAO);
        }

        @Test
        @DisplayName("hayPreguntasSinResponder devuelve las preguntas pendientes")
        void preguntasPendientes() {
            Evaluacion ev = enProceso(1, 3);
            Cuestionario cuest = ev.getCuestionario();
            Pregunta primera = cuest.getPreguntas().get(0);
            cuest.agregarRespuesta(new RespuestaCompletada(primera, primera.getOpcionDeRespuesta().getItems().get(0)));

            assertEquals(List.of(2, 3), gestor.hayPreguntasSinResponder(cuest).stream()
                    .map(Pregunta::getIdPregunta).collect(Collectors.toList()));
            assertTrue(gestor.hayPreguntasSinResponder(null).isEmpty());
        }
    }
}
