package ar.edu.utn.frsf.capitalhumano.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas del algoritmo (3) del CU026 para el puntaje de los factores y competencias:
 * por cada factor se suman las ponderaciones elegidas y se dividen por 2; el total de la competencia
 * es el promedio de los totales de los factores evaluados.
 */
@DisplayName("ResultadoCompetencia: calculo del puntaje de una competencia")
class ResultadoCompetenciaTest {

    private final Competencia liderazgo = new Competencia(1, "LIDERAZGO");
    private final Factor comunicacion = new Factor(10, "COMUNICACION", liderazgo);
    private final Factor delegacion = new Factor(11, "DELEGACION", liderazgo);

    private RespuestaCompletada respuesta(Factor factor, double ponderacion) {
        Pregunta pregunta = new Pregunta();
        pregunta.setFactor(factor);
        return new RespuestaCompletada(pregunta, new ItemRespuesta(1, "OPCION", ponderacion));
    }

    @Test
    @DisplayName("un factor: suma de sus dos respuestas dividida 2")
    void unFactor() {
        ResultadoCompetencia r = new ResultadoCompetencia(liderazgo, 6,
                List.of(respuesta(comunicacion, 8), respuesta(comunicacion, 6)));
        r.calcular();

        assertEquals(7.0, r.getPuntajeObtenido());
        assertEquals(1.0, r.getDiferencia());
        assertTrue(r.isAprobado());
    }

    @Test
    @DisplayName("varios factores: promedio de los totales de cada factor")
    void variosFactores() {
        // COMUNICACION: (10 + 6) / 2 = 8 ; DELEGACION: (4 + 3) / 2 = 3.5 ; competencia: (8 + 3.5) / 2 = 5.75
        ResultadoCompetencia r = new ResultadoCompetencia(liderazgo, 6, List.of(
                respuesta(comunicacion, 10), respuesta(delegacion, 4),
                respuesta(comunicacion, 6), respuesta(delegacion, 3)));
        r.calcular();

        assertEquals(5.75, r.getPuntajeObtenido());
        assertEquals(-0.25, r.getDiferencia());
        assertFalse(r.isAprobado());
    }

    @Test
    @DisplayName("alcanzar exactamente el puntaje requerido aprueba")
    void igualAlRequerido() {
        ResultadoCompetencia r = new ResultadoCompetencia(liderazgo, 5,
                List.of(respuesta(comunicacion, 5), respuesta(comunicacion, 5)));
        r.calcular();

        assertEquals(5.0, r.getPuntajeObtenido());
        assertEquals(0.0, r.getDiferencia());
        assertTrue(r.isAprobado());
    }

    @Test
    @DisplayName("redondea a dos decimales")
    void redondeo() {
        // Tres factores con totales 1, 1 y 1.5 -> 3.5 / 3 = 1.1666... -> 1.17
        Factor tercero = new Factor(12, "MOTIVACION", liderazgo);
        ResultadoCompetencia r = new ResultadoCompetencia(liderazgo, 1, List.of(
                respuesta(comunicacion, 1), respuesta(comunicacion, 1),
                respuesta(delegacion, 1), respuesta(delegacion, 1),
                respuesta(tercero, 1), respuesta(tercero, 2)));
        r.calcular();

        assertEquals(1.17, r.getPuntajeObtenido());
        assertEquals(0.17, r.getDiferencia());
    }

    @Test
    @DisplayName("sin respuestas el puntaje es 0 y la diferencia es el requerido en negativo")
    void sinRespuestas() {
        ResultadoCompetencia vacio = new ResultadoCompetencia(liderazgo, 4, new ArrayList<>());
        vacio.calcular();
        assertEquals(0.0, vacio.getPuntajeObtenido());
        assertEquals(-4.0, vacio.getDiferencia());
        assertFalse(vacio.isAprobado());

        ResultadoCompetencia nulo = new ResultadoCompetencia(liderazgo, 0, null);
        nulo.calcular();
        assertEquals(0.0, nulo.getPuntajeObtenido());
        assertTrue(nulo.isAprobado(), "con requerido 0, un puntaje 0 alcanza");
    }

    @Test
    @DisplayName("ignora respuestas sin pregunta, sin factor o sin opcion elegida")
    void respuestasIncompletas() {
        RespuestaCompletada sinOpcion = respuesta(comunicacion, 0);
        sinOpcion.setItemSeleccionado(null);
        RespuestaCompletada sinFactor = respuesta(null, 9);
        RespuestaCompletada sinPregunta = new RespuestaCompletada(null, new ItemRespuesta(1, "X", 9));

        ResultadoCompetencia soloInvalidas = new ResultadoCompetencia(liderazgo, 2, List.of(sinOpcion, sinFactor, sinPregunta));
        soloInvalidas.calcular();
        assertEquals(0.0, soloInvalidas.getPuntajeObtenido());
        assertEquals(-2.0, soloInvalidas.getDiferencia());

        ResultadoCompetencia mezcla = new ResultadoCompetencia(liderazgo, 2,
                List.of(respuesta(comunicacion, 4), respuesta(comunicacion, 4), sinOpcion, sinFactor));
        mezcla.calcular();
        assertEquals(4.0, mezcla.getPuntajeObtenido());
    }
}
