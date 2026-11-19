package ar.edu.utn.frsf.capitalhumano.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * Objeto de transferencia de datos para la gestion, consulta y alta de preguntas
 * en los casos de uso CU020 y CU021.
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see ItemRespuestaDTO
 */
public class PreguntaDTO {

    private int idPregunta;
    private String nombre;
    private String textoPregunta;
    private String descripcion;
    private int idCompetencia;
    private String competencia;
    private int idFactor;
    private String factor;
    private int idOpcionRespuesta;
    private String opcionRespuesta;
    private List<ItemRespuestaDTO> items;

    /**
     * Constructor por defecto que inicializa la lista de items vacia.
     */
    public PreguntaDTO() {
        this.items = new ArrayList<>();
    }

    /**
     * Obtiene el identificador unico de la pregunta.
     *
     * @return identificador de la pregunta
     */
    public int getIdPregunta() {
        return idPregunta;
    }

    /**
     * Establece el identificador unico de la pregunta.
     *
     * @param idPregunta identificador de la pregunta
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
     * @param nombre nombre de la pregunta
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
     * @param textoPregunta texto de la pregunta
     */
    public void setTextoPregunta(String textoPregunta) {
        this.textoPregunta = textoPregunta;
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
     * @param descripcion descripcion de la pregunta
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene el identificador de la competencia asociada.
     *
     * @return identificador de competencia
     */
    public int getIdCompetencia() {
        return idCompetencia;
    }

    /**
     * Establece el identificador de la competencia asociada.
     *
     * @param idCompetencia identificador de competencia
     */
    public void setIdCompetencia(int idCompetencia) {
        this.idCompetencia = idCompetencia;
    }

    /**
     * Obtiene el nombre de la competencia asociada.
     *
     * @return nombre de la competencia
     */
    public String getCompetencia() {
        return competencia;
    }

    /**
     * Establece el nombre de la competencia asociada.
     *
     * @param competencia nombre de la competencia
     */
    public void setCompetencia(String competencia) {
        this.competencia = competencia;
    }

    /**
     * Obtiene el identificador del factor asociado.
     *
     * @return identificador del factor
     */
    public int getIdFactor() {
        return idFactor;
    }

    /**
     * Establece el identificador del factor asociado.
     *
     * @param idFactor identificador del factor
     */
    public void setIdFactor(int idFactor) {
        this.idFactor = idFactor;
    }

    /**
     * Obtiene el nombre del factor asociado.
     *
     * @return nombre del factor
     */
    public String getFactor() {
        return factor;
    }

    /**
     * Establece el nombre del factor asociado.
     *
     * @param factor nombre del factor
     */
    public void setFactor(String factor) {
        this.factor = factor;
    }

    /**
     * Obtiene el identificador de la plantilla de opcion de respuesta seleccionada.
     *
     * @return identificador de opcion de respuesta
     */
    public int getIdOpcionRespuesta() {
        return idOpcionRespuesta;
    }

    /**
     * Establece el identificador de la plantilla de opcion de respuesta seleccionada.
     *
     * @param idOpcionRespuesta identificador de opcion de respuesta
     */
    public void setIdOpcionRespuesta(int idOpcionRespuesta) {
        this.idOpcionRespuesta = idOpcionRespuesta;
    }

    /**
     * Obtiene el nombre de la opcion de respuesta seleccionada.
     *
     * @return nombre de la opcion de respuesta
     */
    public String getOpcionRespuesta() {
        return opcionRespuesta;
    }

    /**
     * Establece el nombre de la opcion de respuesta seleccionada.
     *
     * @param opcionRespuesta nombre de la opcion de respuesta
     */
    public void setOpcionRespuesta(String opcionRespuesta) {
        this.opcionRespuesta = opcionRespuesta;
    }

    /**
     * Obtiene los items con sus ponderaciones configuradas para la pregunta.
     *
     * @return lista de {@link ItemRespuestaDTO}
     */
    public List<ItemRespuestaDTO> getItems() {
        return items;
    }

    /**
     * Establece los items con sus ponderaciones configuradas para la pregunta.
     *
     * @param items lista de {@link ItemRespuestaDTO}
     */
    public void setItems(List<ItemRespuestaDTO> items) {
        this.items = items != null ? items : new ArrayList<>();
    }
}