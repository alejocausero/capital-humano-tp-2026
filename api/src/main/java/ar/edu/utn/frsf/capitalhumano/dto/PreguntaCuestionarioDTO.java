package ar.edu.utn.frsf.capitalhumano.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de transferencia de datos que representa una pregunta dentro de un bloque
 * del wizard de resolucion de cuestionario (CU026), sin exponer ponderaciones internas.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see CandidatoCuestionarioDTO
 * @see ItemRespuestaDTO
 */
public class PreguntaCuestionarioDTO {

    private int idPregunta;
    private int ordenPregunta;
    private int bloque;
    private String textoPregunta;
    private List<ItemRespuestaDTO> opciones;

    /**
     * Constructor por defecto que inicializa la lista de opciones vacia.
     */
    public PreguntaCuestionarioDTO() {
        this.opciones = new ArrayList<>();
    }

    /**
     * Obtiene el identificador de la pregunta.
     *
     * @return identificador de la pregunta
     */
    public int getIdPregunta() {
        return idPregunta;
    }

    /**
     * Establece el identificador de la pregunta.
     *
     * @param idPregunta identificador de la pregunta
     */
    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    /**
     * Obtiene el numero de orden de la pregunta dentro del cuestionario.
     *
     * @return orden de presentacion
     */
    public int getOrdenPregunta() {
        return ordenPregunta;
    }

    /**
     * Establece el numero de orden de la pregunta dentro del cuestionario.
     *
     * @param ordenPregunta orden de presentacion
     */
    public void setOrdenPregunta(int ordenPregunta) {
        this.ordenPregunta = ordenPregunta;
    }

    /**
     * Obtiene el numero de bloque del wizard al que pertenece la pregunta.
     *
     * @return numero de bloque
     */
    public int getBloque() {
        return bloque;
    }

    /**
     * Establece el numero de bloque del wizard al que pertenece la pregunta.
     *
     * @param bloque numero de bloque
     */
    public void setBloque(int bloque) {
        this.bloque = bloque;
    }

    /**
     * Obtiene el enunciado de la pregunta.
     *
     * @return texto de la pregunta
     */
    public String getTextoPregunta() {
        return textoPregunta;
    }

    /**
     * Establece el enunciado de la pregunta.
     *
     * @param textoPregunta texto de la pregunta
     */
    public void setTextoPregunta(String textoPregunta) {
        this.textoPregunta = textoPregunta;
    }

    /**
     * Obtiene las alternativas de respuesta disponibles para la pregunta.
     *
     * @return lista de {@link ItemRespuestaDTO}
     */
    public List<ItemRespuestaDTO> getOpciones() {
        return opciones;
    }

    /**
     * Establece las alternativas de respuesta disponibles para la pregunta.
     *
     * @param opciones lista de {@link ItemRespuestaDTO}
     */
    public void setOpciones(List<ItemRespuestaDTO> opciones) {
        this.opciones = opciones != null ? opciones : new ArrayList<>();
    }
}