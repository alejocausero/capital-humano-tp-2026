package ar.edu.utn.frsf.capitalhumano.dto;

/**
 * Objeto de transferencia de datos que representa el desglose comparativo por competencia
 * entre el puntaje requerido por el puesto y el puntaje obtenido por el candidato.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 */
public class ResultadoComparativoDTO {

    private String nombreCompetencia;
    private double puntajeRequerido;
    private double puntajeObtenido;
    private double diferencia;
    private boolean aprobado;

    /**
     * Constructor por defecto de ResultadoComparativoDTO.
     */
    public ResultadoComparativoDTO() {
    }

    /**
     * Obtiene el nombre de la competencia evaluada.
     *
     * @return nombre de la competencia
     */
    public String getNombreCompetencia() {
        return nombreCompetencia;
    }

    /**
     * Establece el nombre de la competencia evaluada.
     *
     * @param nombreCompetencia nombre de la competencia
     */
    public void setNombreCompetencia(String nombreCompetencia) {
        this.nombreCompetencia = nombreCompetencia;
    }

    /**
     * Obtiene el puntaje minimo requerido por el puesto.
     *
     * @return puntaje requerido
     */
    public double getPuntajeRequerido() {
        return puntajeRequerido;
    }

    /**
     * Establece el puntaje minimo requerido por el puesto.
     *
     * @param puntajeRequerido puntaje requerido
     */
    public void setPuntajeRequerido(double puntajeRequerido) {
        this.puntajeRequerido = puntajeRequerido;
    }

    /**
     * Obtiene el puntaje obtenido por el candidato.
     *
     * @return puntaje obtenido
     */
    public double getPuntajeObtenido() {
        return puntajeObtenido;
    }

    /**
     * Establece el puntaje obtenido por el candidato.
     *
     * @param puntajeObtenido puntaje obtenido
     */
    public void setPuntajeObtenido(double puntajeObtenido) {
        this.puntajeObtenido = puntajeObtenido;
    }

    /**
     * Obtiene la diferencia entre el puntaje obtenido y el requerido.
     *
     * @return diferencia numerica
     */
    public double getDiferencia() {
        return diferencia;
    }

    /**
     * Establece la diferencia entre el puntaje obtenido y el requerido.
     *
     * @param diferencia diferencia numerica
     */
    public void setDiferencia(double diferencia) {
        this.diferencia = diferencia;
    }

    /**
     * Indica si la competencia fue aprobada.
     *
     * @return {@code true} si aprobo; {@code false} en caso contrario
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
}