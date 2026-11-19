package ar.edu.utn.frsf.capitalhumano.model;

/**
 * Representa la asociacion entre un {@link Puesto} y una {@link Competencia},
 * definiendo la ponderacion minima requerida para aprobar dicha competencia.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Puesto
 * @see Competencia
 */
public class CaracteristicaPuesto {

    private Competencia competencia;
    private double ponderacion;

    /**
     * Constructor por defecto de CaracteristicaPuesto.
     */
    public CaracteristicaPuesto() {
    }

    /**
     * Constructor parametrizado de CaracteristicaPuesto.
     *
     * @param competencia competencia evaluada en el puesto
     * @param ponderacion puntaje minimo requerido en la escala de 0 a 10
     */
    public CaracteristicaPuesto(Competencia competencia, double ponderacion) {
        this.competencia = competencia;
        this.ponderacion = ponderacion;
    }

    /**
     * Obtiene la competencia asociada.
     *
     * @return instancia de {@link Competencia}
     */
    public Competencia getCompetencia() {
        return competencia;
    }

    /**
     * Establece la competencia asociada.
     *
     * @param competencia instancia de {@link Competencia} a asignar
     */
    public void setCompetencia(Competencia competencia) {
        this.competencia = competencia;
    }

    /**
     * Obtiene la ponderacion minima requerida para la competencia.
     *
     * @return valor numerico de la ponderacion requerida
     */
    public double getPonderacion() {
        return ponderacion;
    }

    /**
     * Establece la ponderacion minima requerida para la competencia.
     *
     * @param p nueva ponderacion requerida
     */
    public void setPonderacion(double p) {
        this.ponderacion = p;
    }
}