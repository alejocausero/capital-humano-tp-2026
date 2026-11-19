package ar.edu.utn.frsf.capitalhumano.model;

/**
 * Representa la respuesta seleccionada por un candidato para una {@link Pregunta}
 * especifica dentro de un {@link Cuestionario}.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see Cuestionario
 * @see Pregunta
 * @see ItemRespuesta
 */
public class RespuestaCompletada {

    private Pregunta pregunta;
    private ItemRespuesta itemSeleccionado;

    /**
     * Constructor por defecto de RespuestaCompletada.
     */
    public RespuestaCompletada() {
    }

    /**
     * Constructor parametrizado de RespuestaCompletada.
     *
     * @param pregunta pregunta respondida por el candidato
     * @param itemSeleccionado alternativa elegida por el candidato
     */
    public RespuestaCompletada(Pregunta pregunta, ItemRespuesta itemSeleccionado) {
        this.pregunta = pregunta;
        this.itemSeleccionado = itemSeleccionado;
    }

    /**
     * Obtiene la pregunta asociada a esta respuesta.
     *
     * @return instancia de {@link Pregunta}
     */
    public Pregunta getPregunta() {
        return pregunta;
    }

    /**
     * Establece la pregunta asociada a esta respuesta.
     *
     * @param pregunta instancia de {@link Pregunta} a asignar
     */
    public void setPregunta(Pregunta pregunta) {
        this.pregunta = pregunta;
    }

    /**
     * Obtiene el item de respuesta seleccionado por el candidato.
     *
     * @return instancia de {@link ItemRespuesta} seleccionada
     */
    public ItemRespuesta getItemSeleccionado() {
        return itemSeleccionado;
    }

    /**
     * Establece el item de respuesta seleccionado por el candidato.
     *
     * @param i instancia de {@link ItemRespuesta} elegida
     */
    public void setItemSeleccionado(ItemRespuesta i) {
        this.itemSeleccionado = i;
    }
}