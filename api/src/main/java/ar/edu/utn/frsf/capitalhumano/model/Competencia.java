package ar.edu.utn.frsf.capitalhumano.model;

/**
 * Representa una competencia tecnica o actitudinal evaluable dentro del sistema.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Factor
 * @see CaracteristicaPuesto
 */
public class Competencia {

    private int idCompetencia;
    private String nombre;

    /**
     * Constructor por defecto de la entidad Competencia.
     */
    public Competencia() {
    }

    /**
     * Constructor parametrizado de la entidad Competencia.
     *
     * @param idCompetencia identificador unico de la competencia
     * @param nombre nombre descriptivo de la competencia
     */
    public Competencia(int idCompetencia, String nombre) {
        this.idCompetencia = idCompetencia;
        this.nombre = nombre;
    }

    /**
     * Obtiene el identificador unico de la competencia.
     *
     * @return identificador numerico de la competencia
     */
    public int getIdCompetencia() {
        return idCompetencia;
    }

    /**
     * Establece el identificador unico de la competencia.
     *
     * @param idCompetencia identificador numerico a asignar
     */
    public void setIdCompetencia(int idCompetencia) {
        this.idCompetencia = idCompetencia;
    }

    /**
     * Obtiene el nombre de la competencia.
     *
     * @return nombre de la competencia
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre de la competencia.
     *
     * @param nombre nuevo nombre de la competencia
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }
}