package ar.edu.utn.frsf.capitalhumano.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Consolida el resultado global obtenido por un candidato en una {@link Evaluacion},
 * agrupando los desgloses de {@link ResultadoCompetencia}, el puntaje total y la condicion de aprobacion.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Evaluacion
 * @see ResultadoCompetencia
 * @see ResultadoCompetencia#calcular()
 */
public class ResultadoEvaluacion {

    private int idResultado;
    private Evaluacion evaluacion;
    private List<ResultadoCompetencia> resultadosPorCompetencia;
    private boolean aprobado;
    private double puntajeTotal;

    /**
     * Constructor por defecto de ResultadoEvaluacion.
     */
    public ResultadoEvaluacion() {
        this.resultadosPorCompetencia = new ArrayList<>();
    }

    /**
     * Constructor parametrizado asociado a una evaluacion.
     *
     * @param evaluacion evaluacion completa a analizar
     */
    public ResultadoEvaluacion(Evaluacion evaluacion) {
        this.evaluacion = evaluacion;
        this.resultadosPorCompetencia = new ArrayList<>();
    }

    /**
     * Obtiene el identificador unico del resultado persistido.
     *
     * @return identificador numerico del resultado
     */
    public int getIdResultado() {
        return idResultado;
    }

    /**
     * Establece el identificador unico del resultado persistido.
     *
     * @param idResultado identificador numerico a asignar
     */
    public void setIdResultado(int idResultado) {
        this.idResultado = idResultado;
    }

    /**
     * Obtiene la evaluacion analizada.
     *
     * @return instancia de {@link Evaluacion}
     */
    public Evaluacion getEvaluacion() {
        return evaluacion;
    }

    /**
     * Establece la evaluacion analizada.
     *
     * @param evaluacion instancia de {@link Evaluacion}
     */
    public void setEvaluacion(Evaluacion evaluacion) {
        this.evaluacion = evaluacion;
    }

    /**
     * Obtiene la lista de resultados desglosados por competencia.
     *
     * @return lista de {@link ResultadoCompetencia}
     */
    public List<ResultadoCompetencia> getResultadosPorCompetencia() {
        return resultadosPorCompetencia;
    }

    /**
     * Establece la lista de resultados desglosados por competencia.
     *
     * @param resultadosPorCompetencia lista de {@link ResultadoCompetencia}
     */
    public void setResultadosPorCompetencia(List<ResultadoCompetencia> resultadosPorCompetencia) {
        this.resultadosPorCompetencia = resultadosPorCompetencia != null
                ? resultadosPorCompetencia : new ArrayList<>();
    }

    /**
     * Indica si el candidato aprobo todas las competencias requeridas por el puesto.
     *
     * @return {@code true} si todas las competencias fueron aprobadas; {@code false} en caso contrario
     */
    public boolean isAprobado() {
        return aprobado;
    }

    /**
     * Establece la condicion global de aprobacion de la evaluacion.
     *
     * @param aprobado {@code true} si aprobo todas las competencias
     */
    public void setAprobado(boolean aprobado) {
        this.aprobado = aprobado;
    }

    /**
     * Obtiene el puntaje total consolidado del candidato.
     *
     * @return puntaje total promedio
     */
    public double getPuntajeTotal() {
        return puntajeTotal;
    }

    /**
     * Establece el puntaje total consolidado del candidato.
     *
     * @param puntajeTotal puntaje total a asignar
     */
    public void setPuntajeTotal(double puntajeTotal) {
        this.puntajeTotal = puntajeTotal;
    }

    /**
     * Ejecuta el calculo integral de resultados por cada competencia requerida en el puesto
     * de la evaluacion, determina el puntaje total global y verifica si se alcanzaron
     * todas las ponderaciones minimas exigidas.
     */
    public void calcularResultado() {
        if (evaluacion == null || evaluacion.getPuesto() == null || evaluacion.getCuestionario() == null) {
            return;
        }

        List<RespuestaCompletada> todasLasRespuestas = evaluacion.getCuestionario().getRespuestas();
        List<ResultadoCompetencia> calculados = new ArrayList<>();

        for (CaracteristicaPuesto carac : evaluacion.getPuesto().getCaracteristicas()) {
            Competencia comp = carac.getCompetencia();
            List<RespuestaCompletada> respComp = todasLasRespuestas.stream()
                    .filter(r -> r.getPregunta() != null
                            && r.getPregunta().getFactor() != null
                            && r.getPregunta().getFactor().getCompetencia() != null
                            && r.getPregunta().getFactor().getCompetencia().getIdCompetencia() == comp.getIdCompetencia())
                    .collect(Collectors.toList());

            ResultadoCompetencia rc = new ResultadoCompetencia(comp, carac.getPonderacion(), respComp);
            rc.calcular();
            calculados.add(rc);
        }

        this.resultadosPorCompetencia = calculados;

        if (calculados.isEmpty()) {
            this.puntajeTotal = 0.0;
            this.aprobado = false;
        } else {
            double suma = calculados.stream().mapToDouble(ResultadoCompetencia::getPuntajeObtenido).sum();
            this.puntajeTotal = BigDecimal.valueOf(suma / calculados.size())
                    .setScale(2, RoundingMode.HALF_UP)
                    .doubleValue();
            this.aprobado = calculados.stream().allMatch(ResultadoCompetencia::isAprobado);
        }
    }
}