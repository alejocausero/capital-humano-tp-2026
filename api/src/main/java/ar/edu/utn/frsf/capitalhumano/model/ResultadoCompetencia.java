package ar.edu.utn.frsf.capitalhumano.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Desglosa el resultado alcanzado por un candidato en una {@link Competencia} especifica,
 * comparando el puntaje obtenido frente al puntaje minimo requerido por el puesto.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see ResultadoEvaluacion
 * @see Competencia
 */
public class ResultadoCompetencia {

    private Competencia competencia;
    private double puntajeRequerido;
    private double puntajeObtenido;
    private double diferencia;
    private boolean aprobado;
    private List<RespuestaCompletada> respuestasCompetencia;

    /**
     * Constructor por defecto de ResultadoCompetencia.
     */
    public ResultadoCompetencia() {
        this.respuestasCompetencia = new ArrayList<>();
    }

    /**
     * Constructor parametrizado para inicializar el calculo de una competencia.
     *
     * @param competencia competencia evaluada
     * @param puntajeRequerido puntaje minimo exigido por el puesto
     * @param respuestasCompetencia respuestas del cuestionario correspondientes a esta competencia
     */
    public ResultadoCompetencia(Competencia competencia, double puntajeRequerido,
                                List<RespuestaCompletada> respuestasCompetencia) {
        this.competencia = competencia;
        this.puntajeRequerido = puntajeRequerido;
        this.respuestasCompetencia = respuestasCompetencia != null ? respuestasCompetencia : new ArrayList<>();
    }

    /**
     * Obtiene la competencia medida.
     *
     * @return instancia de {@link Competencia}
     */
    public Competencia getCompetencia() {
        return competencia;
    }

    /**
     * Establece la competencia medida.
     *
     * @param competencia instancia de {@link Competencia}
     */
    public void setCompetencia(Competencia competencia) {
        this.competencia = competencia;
    }

    /**
     * Obtiene el puntaje minimo requerido por el puesto para esta competencia.
     *
     * @return puntaje requerido
     */
    public double getPuntajeRequerido() {
        return puntajeRequerido;
    }

    /**
     * Establece el puntaje minimo requerido para esta competencia.
     *
     * @param puntajeRequerido puntaje requerido
     */
    public void setPuntajeRequerido(double puntajeRequerido) {
        this.puntajeRequerido = puntajeRequerido;
    }

    /**
     * Obtiene el puntaje calculado obtenido por el candidato en la competencia.
     *
     * @return puntaje obtenido
     */
    public double getPuntajeObtenido() {
        return puntajeObtenido;
    }

    /**
     * Establece el puntaje obtenido por el candidato en la competencia.
     *
     * @param puntajeObtenido puntaje obtenido
     */
    public void setPuntajeObtenido(double puntajeObtenido) {
        this.puntajeObtenido = puntajeObtenido;
    }

    /**
     * Obtiene la diferencia aritmetica entre el puntaje obtenido y el requerido.
     *
     * @return diferencia ({@code puntajeObtenido - puntajeRequerido})
     */
    public double getDiferencia() {
        return diferencia;
    }

    /**
     * Establece la diferencia entre puntaje obtenido y requerido.
     *
     * @param diferencia valor de diferencia
     */
    public void setDiferencia(double diferencia) {
        this.diferencia = diferencia;
    }

    /**
     * Indica si el candidato alcanzo o supero la ponderacion minima requerida.
     *
     * @return {@code true} si {@code puntajeObtenido >= puntajeRequerido}; {@code false} en caso contrario
     */
    public boolean isAprobado() {
        return aprobado;
    }

    /**
     * Establece si la competencia fue aprobada.
     *
     * @param aprobado indicador de aprobacion
     */
    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
    }

    /**
     * Calcula el puntaje obtenido en la competencia aplicando el algoritmo oficial del sistema:
     * suma las ponderaciones de las respuestas por cada factor, divide cada total de factor por 2,
     * promedia los totales de los factores evaluados y determina la diferencia y aprobacion.
     */
    public void calcular() {
        if (respuestasCompetencia == null || respuestasCompetencia.isEmpty()) {
            this.puntajeObtenido = 0.0;
            this.diferencia = redondear(-this.puntajeRequerido);
            this.aprobado = this.puntajeObtenido >= this.puntajeRequerido;
            return;
        }

        Map<Integer, Double> sumaPorFactor = new HashMap<>();
        for (RespuestaCompletada rc : respuestasCompetencia) {
            if (rc.getPregunta() != null && rc.getPregunta().getFactor() != null
                    && rc.getItemSeleccionado() != null) {
                int idFactor = rc.getPregunta().getFactor().getIdFactor();
                double ponderacion = rc.getItemSeleccionado().getPonderacion();
                sumaPorFactor.merge(idFactor, ponderacion, Double::sum);
            }
        }

        if (sumaPorFactor.isEmpty()) {
            this.puntajeObtenido = 0.0;
        } else {
            double sumaTotalesFactores = 0.0;
            for (double sumaFactor : sumaPorFactor.values()) {
                double totalFactor = sumaFactor / 2.0;
                sumaTotalesFactores += totalFactor;
            }
            this.puntajeObtenido = redondear(sumaTotalesFactores / sumaPorFactor.size());
        }

        this.diferencia = redondear(this.puntajeObtenido - this.puntajeRequerido);
        this.aprobado = this.puntajeObtenido >= this.puntajeRequerido;
    }

    private double redondear(double valor) {
        return BigDecimal.valueOf(valor).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }
}