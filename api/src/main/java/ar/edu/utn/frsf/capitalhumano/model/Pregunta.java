package ar.edu.utn.frsf.capitalhumano.model;

/**
 * Representa una pregunta cerrada de seleccion unica asociada a un {@link Factor}
 * y vinculada a una {@link OpcionRespuesta} con ponderaciones especificas que suman 10 puntos.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Factor
 * @see OpcionRespuesta
 */
public class Pregunta {

    private int idPregunta;
    private String nombre;
    private String textoPregunta;
    private String descripcion;
    private Factor factor;
    private OpcionRespuesta opcionDeRespuesta;

    /**
     * Constructor por defecto de la entidad Pregunta.
     */
    public Pregunta() {
    }

    /**
     * Constructor parametrizado de la entidad Pregunta.
     *
     * @param idPregunta identificador unico de la pregunta
     * @param nombre nombre corto identificatorio de la pregunta
     * @param textoPregunta enunciado completo que visualiza el candidato
     * @param descripcion aclaracion o nota opcional de la pregunta
     * @param factor factor al cual pertenece la pregunta
     * @param opcionDeRespuesta conjunto de opciones y ponderaciones asociadas
     */
    public Pregunta(int idPregunta, String nombre, String textoPregunta, String descripcion,
                    Factor factor, OpcionRespuesta opcionDeRespuesta) {
        this.idPregunta = idPregunta;
        this.nombre = nombre;
        this.textoPregunta = textoPregunta;
        this.descripcion = descripcion;
        this.factor = factor;
        this.opcionDeRespuesta = opcionDeRespuesta;
    }

    /**
     * Obtiene el identificador unico de la pregunta.
     *
     * @return identificador numerico de la pregunta
     */
    public int getIdPregunta() {
        return idPregunta;
    }

    /**
     * Establece el identificador unico de la pregunta.
     *
     * @param idPregunta identificador numerico a asignar
     */
    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    /**
     * Obtiene el nombre corto de la pregunta.
     *
     * @return nombre de la pregunta
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Establece el nombre corto de la pregunta.
     *
     * @param nombre nuevo nombre de la pregunta
     */
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    /**
     * Obtiene el enunciado completo de la pregunta.
     *
     * @return texto de la pregunta
     */
    public String getTextoPregunta() {
        return textoPregunta;
    }

    /**
     * Establece el enunciado completo de la pregunta.
     *
     * @param texto nuevo texto de la pregunta
     */
    public void setTextoPregunta(String texto) {
        this.textoPregunta = texto;
    }

    /**
     * Obtiene la descripcion opcional de la pregunta.
     *
     * @return descripcion de la pregunta
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Establece la descripcion opcional de la pregunta.
     *
     * @param desc nueva descripcion de la pregunta
     */
    public void setDescripcion(String desc) {
        this.descripcion = desc;
    }

    /**
     * Obtiene el factor al que pertenece la pregunta.
     *
     * @return instancia de {@link Factor} asociada
     */
    public Factor getFactor() {
        return factor;
    }

    /**
     * Establece el factor al que pertenece la pregunta.
     *
     * @param f instancia de {@link Factor} a asociar
     */
    public void setFactor(Factor f) {
        this.factor = f;
    }

    /**
     * Obtiene la opcion de respuesta vinculada a la pregunta.
     *
     * @return instancia de {@link OpcionRespuesta}
     */
    public OpcionRespuesta getOpcionDeRespuesta() {
        return opcionDeRespuesta;
    }

    /**
     * Establece la opcion de respuesta vinculada a la pregunta.
     *
     * @param o instancia de {@link OpcionRespuesta} a asociar
     */
    public void setOpcionDeRespuesta(OpcionRespuesta o) {
        this.opcionDeRespuesta = o;
    }
}