package ar.edu.utn.frsf.capitalhumano.model;

/**
 * Representa un factor componente de una {@link Competencia}, al cual se asocian
 * las preguntas de evaluacion.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Competencia
 * @see Pregunta
 */
public class Factor {

    private int idFactor;
    private String nombre;
    private Competencia competencia;

    /**
     * Constructor por defecto de la entidad Factor.
     */
    public Factor() {
    }

    /**
     * Constructor parametrizado de la entidad Factor.
     *
     * @param idFactor identificador unico del factor
     * @param nombre nombre descriptivo del factor
     * @param competencia competencia a la cual pertenece el factor
     */
    public Factor(int idFactor, String nombre, Competencia competencia) {
        this.idFactor = idFactor;
        this.nombre = nombre;
        this.competencia = competencia;
    }

    /**
     * Obtiene el identificador unico del factor.
     *
     * @return identificador numerico del factor
     */
    public int getIdFactor() {
        return idFactor;
    }

    /**
     * Establece el identificador unico del factor.
     *
     * @param idFactor identificador numerico a asignar
     */
    public void setIdFactor(int idFactor) {
        this.idFactor = idFactor;
    }

    /**
     * Obtiene el nombre del factor.
     *
     * @return nombre del factor
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre del factor.
     *
     * @param nombre nuevo nombre del factor
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene la competencia padre del factor.
     *
     * @return instancia de {@link Competencia} asociada
     */
    public Competencia getCompetencia() {
        return competencia;
    }

    /**
     * Establece la competencia padre del factor.
     *
     * @param competencia instancia de {@link Competencia} a asociar
     */
    public void setCompetencia(Competencia competencia) {
        this.competencia = competencia;
    }
}