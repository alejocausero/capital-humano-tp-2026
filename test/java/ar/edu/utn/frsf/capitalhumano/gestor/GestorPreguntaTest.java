package ar.edu.utn.frsf.capitalhumano.gestor;

import ar.edu.utn.frsf.capitalhumano.dao.AuditoriaDAO;
import ar.edu.utn.frsf.capitalhumano.dao.DAOFactory;
import ar.edu.utn.frsf.capitalhumano.dao.PreguntaDAO;
import ar.edu.utn.frsf.capitalhumano.dto.ItemRespuestaDTO;
import ar.edu.utn.frsf.capitalhumano.dto.PreguntaDTO;
import ar.edu.utn.frsf.capitalhumano.exception.NegocioException;
import ar.edu.utn.frsf.capitalhumano.model.Competencia;
import ar.edu.utn.frsf.capitalhumano.model.Factor;
import ar.edu.utn.frsf.capitalhumano.model.ItemRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.OpcionRespuesta;
import ar.edu.utn.frsf.capitalhumano.model.Pregunta;
import ar.edu.utn.frsf.capitalhumano.model.RegistroAuditoria;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de {@link GestorPregunta} (CU020, CU021, CU023 y CU033).
 * Los DAO y el {@link GestorCompetencia} se reemplazan por mocks: no se usa la base de datos.
 */
@DisplayName("GestorPregunta")
class GestorPreguntaTest {

    private PreguntaDAO preguntaDAO;
    private AuditoriaDAO auditoriaDAO;
    private GestorCompetencia gestorCompetencia;
    private GestorPregunta gestor;

    private Competencia gestionProyectos;
    private Competencia liderazgo;
    private Factor alcance;
    private Factor factorDeOtraCompetencia;
    private OpcionRespuesta verdaderoFalso;

    @BeforeEach
    void preparar() {
        preguntaDAO = mock(PreguntaDAO.class);
        DAOFactory daoFactory = mock(DAOFactory.class);
        when(daoFactory.getPreguntaDAO()).thenReturn(preguntaDAO);
        auditoriaDAO = mock(AuditoriaDAO.class);
        when(daoFactory.getAuditoriaDAO()).thenReturn(auditoriaDAO);
        gestorCompetencia = mock(GestorCompetencia.class);
        gestor = new GestorPregunta(daoFactory, gestorCompetencia);

        gestionProyectos = new Competencia(1, "GESTION DE PROYECTOS");
        liderazgo = new Competencia(2, "LIDERAZGO");
        alcance = new Factor(10, "GESTION DEL ALCANCE", gestionProyectos);
        factorDeOtraCompetencia = new Factor(20, "COMUNICACION", liderazgo);
        verdaderoFalso = new OpcionRespuesta(5, "VERDADERO / FALSO", List.of(
                new ItemRespuesta(1, "VERDADERO", 0), new ItemRespuesta(2, "FALSO", 0)));

        when(gestorCompetencia.obtenerCompetenciaPorId(1)).thenReturn(gestionProyectos);
        when(gestorCompetencia.obtenerFactorPorId(10)).thenReturn(alcance);
        when(gestorCompetencia.obtenerFactorPorId(20)).thenReturn(factorDeOtraCompetencia);
        when(gestorCompetencia.obtenerOpcionRespuestaPorId(5)).thenReturn(verdaderoFalso);
    }

    // ------------------------------------------------------------------ datos de prueba

    private PreguntaDTO altaValida() {
        PreguntaDTO dto = new PreguntaDTO();
        dto.setIdCompetencia(1);
        dto.setIdFactor(10);
        dto.setIdOpcionRespuesta(5);
        dto.setNombre("  wbs alcance ");
        dto.setTextoPregunta("la wbs forma parte del alcance?");
        dto.setDescripcion("pregunta de prueba");
        dto.setItems(items(7, 3));
        return dto;
    }

    private static List<ItemRespuestaDTO> items(double... ponderaciones) {
        List<ItemRespuestaDTO> lista = new ArrayList<>();
        for (int i = 0; i < ponderaciones.length; i++) {
            ItemRespuestaDTO it = new ItemRespuestaDTO(i + 1, "ITEM " + (i + 1));
            it.setPonderacion(ponderaciones[i]);
            lista.add(it);
        }
        return lista;
    }

    private Pregunta pregunta(int id, String nombre) {
        Pregunta p = new Pregunta();
        p.setIdPregunta(id);
        p.setNombre(nombre);
        p.setTextoPregunta("TEXTO " + nombre);
        p.setFactor(alcance);
        p.setOpcionDeRespuesta(verdaderoFalso);
        return p;
    }

    // ------------------------------------------------------------------ CU020

    @Nested
    @DisplayName("Buscar preguntas (CU020)")
    class Buscar {

        @Test
        @DisplayName("sin ningun criterio informa el error del flujo 4.A")
        void sinCriteriosFalla() {
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.buscarPreguntas((Integer) null, (Integer) null, "  "));
            assertTrue(ex.getMessage().contains("al menos un criterio"));
            verifyNoInteractions(preguntaDAO);
        }

        @Test
        @DisplayName("por competencia resuelve la entidad por id y devuelve DTO completos")
        void porCompetencia() {
            when(preguntaDAO.buscarPorCriterios(gestionProyectos, null, null))
                    .thenReturn(List.of(pregunta(100, "WBS"), pregunta(101, "LINEA BASE")));

            List<PreguntaDTO> resultado = gestor.buscarPreguntas(1, null, null);

            assertEquals(2, resultado.size());
            PreguntaDTO primera = resultado.get(0);
            assertEquals(100, primera.getIdPregunta());
            assertEquals("GESTION DE PROYECTOS", primera.getCompetencia());
            assertEquals("GESTION DEL ALCANCE", primera.getFactor());
            assertEquals(5, primera.getIdOpcionRespuesta());
            assertEquals(2, primera.getItems().size());
            verify(gestorCompetencia).obtenerCompetenciaPorId(1);
            verify(gestorCompetencia, never()).obtenerCompetencias();
        }

        @Test
        @DisplayName("solo por nombre no consulta competencias ni factores")
        void soloPorNombre() {
            when(preguntaDAO.buscarPorCriterios(null, null, "WBS")).thenReturn(List.of());

            assertTrue(gestor.buscarPreguntas(0, 0, "WBS").isEmpty());
            verifyNoInteractions(gestorCompetencia);
        }

        @Test
        @DisplayName("rechaza un factor que no pertenece a la competencia elegida")
        void factorDeOtraCompetencia() {
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.buscarPreguntas(1, 20, null));
            assertTrue(ex.getMessage().contains("no pertenece"));
        }

        @Test
        @DisplayName("acepta un factor que pertenece a la competencia elegida")
        void factorDeLaMismaCompetencia() {
            when(preguntaDAO.buscarPorCriterios(gestionProyectos, alcance, null))
                    .thenReturn(List.of(pregunta(100, "WBS")));

            List<PreguntaDTO> resultado = gestor.buscarPreguntas(1, 10, null);

            assertEquals(1, resultado.size());
            assertEquals("GESTION DEL ALCANCE", resultado.get(0).getFactor());
        }

        @Test
        @DisplayName("obtenerPregunta informa si el id no existe")
        void obtenerInexistente() {
            when(preguntaDAO.buscarPorId(99)).thenReturn(null);
            assertThrows(NegocioException.class, () -> gestor.obtenerPregunta(99));
        }

        @Test
        @DisplayName("obtenerPreguntaDTO convierte la pregunta encontrada")
        void obtenerDTO() {
            when(preguntaDAO.buscarPorId(100)).thenReturn(pregunta(100, "WBS"));
            assertEquals("WBS", gestor.obtenerPreguntaDTO(100).getNombre());
        }
    }

    // ------------------------------------------------------------------ CU021

    @Nested
    @DisplayName("Dar de alta pregunta (CU021)")
    class Alta {

        @Test
        @DisplayName("guarda la pregunta en mayusculas con los items ponderados")
        void altaCorrecta() {
            when(preguntaDAO.existeDuplicada(any(), any(), any(), any())).thenReturn(false);

            PreguntaDTO creada = gestor.altaPregunta(altaValida());

            ArgumentCaptor<Pregunta> guardada = ArgumentCaptor.forClass(Pregunta.class);
            verify(preguntaDAO).guardar(guardada.capture());
            Pregunta p = guardada.getValue();
            assertEquals("WBS ALCANCE", p.getNombre());
            assertEquals("LA WBS FORMA PARTE DEL ALCANCE?", p.getTextoPregunta());
            assertEquals("PREGUNTA DE PRUEBA", p.getDescripcion());
            assertSame(alcance, p.getFactor());
            assertEquals(7.0, p.getOpcionDeRespuesta().getItems().get(0).getPonderacion());
            assertEquals(3.0, p.getOpcionDeRespuesta().getItems().get(1).getPonderacion());
            assertEquals("WBS ALCANCE", creada.getNombre());
        }

        @Test
        @DisplayName("la descripcion es opcional")
        void sinDescripcion() {
            PreguntaDTO dto = altaValida();
            dto.setDescripcion(null);
            gestor.altaPregunta(dto);
            verify(preguntaDAO).guardar(argThat(p -> p.getDescripcion() == null));
        }

        @Test
        @DisplayName("rechaza ponderaciones que no suman 10")
        void sumaDistintaDeDiez() {
            PreguntaDTO dto = altaValida();
            dto.setItems(items(6, 3));
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(dto));
            assertTrue(ex.getMessage().contains("exactamente 10"));
            verify(preguntaDAO, never()).guardar(any());
        }

        @Test
        @DisplayName("acepta decimales que suman 10 dentro de la tolerancia")
        void sumaConDecimales() {
            PreguntaDTO dto = altaValida();
            dto.setItems(items(3.3333, 6.6667));
            assertDoesNotThrow(() -> gestor.altaPregunta(dto));
        }

        @Test
        @DisplayName("rechaza ponderaciones negativas")
        void ponderacionNegativa() {
            PreguntaDTO dto = altaValida();
            dto.setItems(items(12, -2));
            assertThrows(NegocioException.class, () -> gestor.altaPregunta(dto));
        }

        @Test
        @DisplayName("exige ponderar todos los items de la opcion de respuesta")
        void cantidadDeItemsDistinta() {
            PreguntaDTO dto = altaValida();
            dto.setItems(items(10));
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(dto));
            assertTrue(ex.getMessage().contains("no coincide"));
        }

        @Test
        @DisplayName("exige que los items tengan ponderacion")
        void sinItems() {
            PreguntaDTO dto = altaValida();
            dto.setItems(List.of());
            assertThrows(NegocioException.class, () -> gestor.altaPregunta(dto));
        }

        @Test
        @DisplayName("informa el item cuyo orden no fue ponderado")
        void ordenSinPonderar() {
            PreguntaDTO dto = altaValida();
            List<ItemRespuestaDTO> conOrdenErroneo = items(5, 5);
            conOrdenErroneo.get(1).setOrden(9);
            dto.setItems(conOrdenErroneo);
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(dto));
            assertTrue(ex.getMessage().contains("orden 2"));
        }

        @Test
        @DisplayName("rechaza un duplicado por nombre o texto en la misma competencia y factor")
        void duplicada() {
            when(preguntaDAO.existeDuplicada(eq(gestionProyectos), eq(alcance), eq("WBS ALCANCE"),
                    eq("LA WBS FORMA PARTE DEL ALCANCE?"))).thenReturn(true);
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(altaValida()));
            assertTrue(ex.getMessage().contains("Ya existe"));
            verify(preguntaDAO, never()).guardar(any());
        }

        @Test
        @DisplayName("lista todos los campos obligatorios faltantes")
        void camposObligatorios() {
            PreguntaDTO vacia = new PreguntaDTO();
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(vacia));
            assertTrue(ex.getMessage().contains("Competencia"));
            assertTrue(ex.getMessage().contains("Factor"));
            assertTrue(ex.getMessage().contains("Nombre de Pregunta"));
            assertTrue(ex.getMessage().contains("Texto de Pregunta"));
            assertTrue(ex.getMessage().contains("Opcion de Respuesta"));
        }

        @Test
        @DisplayName("considera faltantes el nombre y el texto en blanco o nulos")
        void nombreYTextoVaciosONulos() {
            PreguntaDTO enBlanco = altaValida();
            enBlanco.setNombre("   ");
            enBlanco.setTextoPregunta("   ");
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(enBlanco));
            assertTrue(ex.getMessage().contains("Nombre de Pregunta"));
            assertTrue(ex.getMessage().contains("Texto de Pregunta"));
            assertFalse(ex.getMessage().contains("Competencia"));

            PreguntaDTO nulos = altaValida();
            nulos.setNombre(null);
            nulos.setTextoPregunta(null);
            ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(nulos));
            assertTrue(ex.getMessage().contains("Nombre de Pregunta"));
            assertTrue(ex.getMessage().contains("Texto de Pregunta"));
            verify(preguntaDAO, never()).guardar(any());
        }

        @Test
        @DisplayName("exige ponderaciones aunque la lista de items no venga")
        void itemsNulos() {
            PreguntaDTO dto = altaValida();
            dto.setItems(null);
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(dto));
            assertTrue(ex.getMessage().contains("ponderaciones"));
        }

        @Test
        @DisplayName("rechaza datos nulos")
        void datosNulos() {
            assertThrows(NegocioException.class, () -> gestor.altaPregunta((PreguntaDTO) null));
        }

        @Test
        @DisplayName("flujo 2.B: informa todos los campos que exceden su longitud en un solo mensaje")
        void todasLasLongitudes() {
            PreguntaDTO dto = altaValida();
            dto.setNombre("N".repeat(101));
            dto.setTextoPregunta("T".repeat(501));
            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.altaPregunta(dto));
            assertTrue(ex.getMessage().contains("Nombre de Pregunta (maximo 100 caracteres), Texto de Pregunta (maximo 500 caracteres)"));
        }

        @Test
        @DisplayName("controla la longitud maxima del nombre, el texto y la descripcion")
        void longitudes() {
            PreguntaDTO nombreLargo = altaValida();
            nombreLargo.setNombre("N".repeat(101));
            assertThrows(NegocioException.class, () -> gestor.altaPregunta(nombreLargo));

            PreguntaDTO textoLargo = altaValida();
            textoLargo.setTextoPregunta("T".repeat(501));
            assertThrows(NegocioException.class, () -> gestor.altaPregunta(textoLargo));

            PreguntaDTO descripcionLarga = altaValida();
            descripcionLarga.setDescripcion("D".repeat(501));
            assertThrows(NegocioException.class, () -> gestor.altaPregunta(descripcionLarga));
        }

        @Test
        @DisplayName("rechaza un factor que no corresponde a la competencia")
        void factorIncorrecto() {
            PreguntaDTO dto = altaValida();
            dto.setIdFactor(20);
            assertThrows(NegocioException.class, () -> gestor.altaPregunta(dto));
        }

        @Test
        @DisplayName("existePreguntaDuplicada devuelve false si la pregunta no tiene factor")
        void duplicadaSinFactor() {
            assertFalse(gestor.existePreguntaDuplicada(null));
            assertFalse(gestor.existePreguntaDuplicada(new Pregunta()));
            verifyNoInteractions(preguntaDAO);
        }

        @Test
        @DisplayName("modificarPregunta delega la actualizacion en el DAO")
        void modificar() {
            Pregunta p = pregunta(100, "WBS");
            gestor.modificarPregunta(p);
            verify(preguntaDAO).actualizar(p);
        }
    }

    // ------------------------------------------------------------------ CU023

    @Nested
    @DisplayName("Modificar pregunta (CU022)")
    class Modificar {

        private Pregunta existente;

        @BeforeEach
        void prepararPreguntaExistente() {
            existente = pregunta(7, "WBS ALCANCE");
            existente.setDescripcion("DESCRIPCION ORIGINAL");
            when(preguntaDAO.buscarPorId(7)).thenReturn(existente);
        }

        private PreguntaDTO cambios() {
            PreguntaDTO dto = new PreguntaDTO();
            dto.setNombre(" wbs alcance v2 ");
            dto.setTextoPregunta("la wbs define el alcance?");
            dto.setDescripcion("  ");
            dto.setIdOpcionRespuesta(5);
            dto.setItems(items(4, 6));
            return dto;
        }

        @Test
        @DisplayName("actualiza en mayusculas, con las ponderaciones nuevas y sin descripcion si viene en blanco")
        void modificaLaPregunta() {
            PreguntaDTO resultado = gestor.modificarPregunta(7, cambios());

            ArgumentCaptor<Pregunta> captor = ArgumentCaptor.forClass(Pregunta.class);
            verify(preguntaDAO).actualizar(captor.capture());
            Pregunta guardada = captor.getValue();
            assertEquals(7, guardada.getIdPregunta());
            assertEquals("WBS ALCANCE V2", guardada.getNombre());
            assertEquals("LA WBS DEFINE EL ALCANCE?", guardada.getTextoPregunta());
            assertNull(guardada.getDescripcion());
            assertEquals(List.of(4.0, 6.0), guardada.getOpcionDeRespuesta().getItems().stream()
                    .map(ItemRespuesta::getPonderacion).toList());
            assertEquals("WBS ALCANCE V2", resultado.getNombre());
        }

        @Test
        @DisplayName("la competencia y el factor son de solo lectura: ignora los que mande el cliente")
        void competenciaYFactorDeSoloLectura() {
            PreguntaDTO dto = cambios();
            dto.setIdCompetencia(2);
            dto.setIdFactor(20);

            gestor.modificarPregunta(7, dto);

            ArgumentCaptor<Pregunta> captor = ArgumentCaptor.forClass(Pregunta.class);
            verify(preguntaDAO).actualizar(captor.capture());
            assertSame(alcance, captor.getValue().getFactor());
            verify(gestorCompetencia, never()).obtenerFactorPorId(anyInt());
        }

        @Test
        @DisplayName("controla duplicados excluyendo a la propia pregunta")
        void duplicadoExcluyeLaPropia() {
            gestor.modificarPregunta(7, cambios());

            verify(preguntaDAO).existeNombreEnFactor(alcance, "WBS ALCANCE V2", 7);
            verify(preguntaDAO).existeTextoEnFactor(alcance, "LA WBS DEFINE EL ALCANCE?", 7);
        }

        @Test
        @DisplayName("2.C: aclara que el nombre ya existe y no guarda")
        void nombreDuplicado() {
            when(preguntaDAO.existeNombreEnFactor(any(), anyString(), anyInt())).thenReturn(true);

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.modificarPregunta(7, cambios()));
            assertTrue(ex.getMessage().contains("con el mismo nombre para"));
            verify(preguntaDAO, never()).actualizar(any());
        }

        @Test
        @DisplayName("2.C: aclara que el texto de la pregunta ya existe")
        void textoDuplicado() {
            when(preguntaDAO.existeTextoEnFactor(any(), anyString(), anyInt())).thenReturn(true);

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.modificarPregunta(7, cambios()));
            assertTrue(ex.getMessage().contains("con la misma pregunta para"));
        }

        @Test
        @DisplayName("2.C: aclara cuando se repiten el nombre y el texto")
        void nombreYTextoDuplicados() {
            when(preguntaDAO.existeNombreEnFactor(any(), anyString(), anyInt())).thenReturn(true);
            when(preguntaDAO.existeTextoEnFactor(any(), anyString(), anyInt())).thenReturn(true);

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.modificarPregunta(7, cambios()));
            assertTrue(ex.getMessage().contains("el mismo nombre y la misma pregunta"));
        }

        @Test
        @DisplayName("2.A: lista TODAS las omisiones juntas")
        void todasLasOmisiones() {
            PreguntaDTO dto = new PreguntaDTO();
            dto.setNombre(" ");

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.modificarPregunta(7, dto));
            assertTrue(ex.getMessage().contains("Nombre de Pregunta, Pregunta, Opcion de Respuesta"));
            verify(preguntaDAO, never()).actualizar(any());
        }

        @Test
        @DisplayName("2.B: lista TODOS los campos que exceden su longitud, junto con las omisiones")
        void todasLasLongitudes() {
            PreguntaDTO dto = cambios();
            dto.setNombre("N".repeat(101));
            dto.setTextoPregunta(" ");
            dto.setDescripcion("D".repeat(501));

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.modificarPregunta(7, dto));
            assertTrue(ex.getMessage().contains("obligatorios: Pregunta."));
            assertTrue(ex.getMessage().contains("Nombre de Pregunta (maximo 100 caracteres), Descripcion (maximo 500 caracteres)"));
        }

        @Test
        @DisplayName("rechaza ponderaciones que no suman 10")
        void sumaDistintaDeDiez() {
            PreguntaDTO dto = cambios();
            dto.setItems(items(4, 4));

            NegocioException ex = assertThrows(NegocioException.class, () -> gestor.modificarPregunta(7, dto));
            assertTrue(ex.getMessage().contains("exactamente 10"));
            verify(preguntaDAO, never()).actualizar(any());
        }

        @Test
        @DisplayName("informa si la pregunta no existe")
        void preguntaInexistente() {
            assertThrows(NegocioException.class, () -> gestor.modificarPregunta(99, cambios()));
            verify(preguntaDAO, never()).actualizar(any());
        }

        @Test
        @DisplayName("rechaza datos nulos")
        void datosNulos() {
            assertThrows(NegocioException.class, () -> gestor.modificarPregunta(7, null));
        }
    }

    @Nested
    @DisplayName("Dar de baja pregunta (CU023)")
    class Baja {

        @Test
        @DisplayName("elimina la pregunta encontrada y registra la auditoria con usuario, fecha y hora")
        void bajaCorrecta() {
            Pregunta p = pregunta(100, "WBS");
            when(preguntaDAO.buscarPorId(100)).thenReturn(p);

            assertSame(p, gestor.bajaPregunta(100, "jperez"));

            verify(preguntaDAO).eliminar(p);
            ArgumentCaptor<RegistroAuditoria> registro = ArgumentCaptor.forClass(RegistroAuditoria.class);
            verify(auditoriaDAO).registrar(registro.capture());
            assertEquals("JPEREZ", registro.getValue().getUsuario());
            assertEquals(RegistroAuditoria.ACCION_BAJA, registro.getValue().getAccion());
            assertEquals("PREGUNTA", registro.getValue().getEntidad());
            assertEquals("100", registro.getValue().getIdEntidad());
            assertNotNull(registro.getValue().getFechaHora());
        }

        @Test
        @DisplayName("sin usuario no da de baja: la auditoria es obligatoria")
        void bajaSinUsuario() {
            when(preguntaDAO.buscarPorId(100)).thenReturn(pregunta(100, "WBS"));
            assertThrows(NegocioException.class, () -> gestor.bajaPregunta(100, null));
            assertThrows(NegocioException.class, () -> gestor.bajaPregunta(100, " "));
            verify(preguntaDAO, never()).eliminar(any());
            verifyNoInteractions(auditoriaDAO);
        }

        @Test
        @DisplayName("no elimina nada si la pregunta no existe")
        void bajaInexistente() {
            when(preguntaDAO.buscarPorId(7)).thenReturn(null);
            assertThrows(NegocioException.class, () -> gestor.bajaPregunta(7, "jperez"));
            verify(preguntaDAO, never()).eliminar(any());
            verifyNoInteractions(auditoriaDAO);
        }
    }

    // ------------------------------------------------------------------ CU033

    @Nested
    @DisplayName("Generar pregunta con IA (CU033)")
    class GenerarConIA {

        @Test
        @DisplayName("propone una pregunta en mayusculas para la competencia y el factor")
        void generaPropuesta() {
            when(gestorCompetencia.obtenerOpcionesRespuesta()).thenReturn(List.of(verdaderoFalso));

            PreguntaDTO propuesta = gestor.generarPreguntaConIADTO(1, 10);

            assertTrue(propuesta.getNombre().contains("GESTION DEL ALCANCE"));
            assertTrue(propuesta.getTextoPregunta().contains("GESTION DE PROYECTOS"));
            assertEquals(propuesta.getTextoPregunta(), propuesta.getTextoPregunta().toUpperCase());
            assertEquals(1, propuesta.getIdCompetencia());
            assertEquals(10, propuesta.getIdFactor());
            assertEquals(5, propuesta.getIdOpcionRespuesta());
            verify(preguntaDAO, never()).guardar(any());
        }

        @Test
        @DisplayName("sin opciones de respuesta cargadas deja la opcion vacia")
        void sinOpciones() {
            when(gestorCompetencia.obtenerOpcionesRespuesta()).thenReturn(List.of());
            Pregunta p = gestor.generarPreguntaConIA(gestionProyectos, alcance);
            assertNull(p.getOpcionDeRespuesta());
        }

        @Test
        @DisplayName("exige competencia y factor")
        void sinCompetenciaOFactor() {
            assertThrows(NegocioException.class, () -> gestor.generarPreguntaConIADTO(0, 10));
            assertThrows(NegocioException.class, () -> gestor.generarPreguntaConIADTO(1, 0));
        }
    }
}
