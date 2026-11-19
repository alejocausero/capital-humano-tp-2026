package ar.edu.utn.frsf.capitalhumano.dto;

/**
 * Objeto de transferencia de datos que representa un item de respuesta tanto en la
 * configuracion de preguntas (CU021) como en la presentacion y envio de respuestas (CU026).
 *
 * @author Caraballo, Lucas
 * @author Causero, Alejo
 * @author Diaz, Daniela
 * @author Faccioli, Dafne
 * @version 1.0
 * @see PreguntaDTO
 * @see PreguntaCuestionarioDTO
 */
public class ItemRespuestaDTO {

    private int idPregunta;
    private int orden;
    private String descripcion;
    private double ponderacion;

    /**
     * Constructor por defecto de ItemRespuestaDTO.
     */
    public ItemRespuestaDTO() {
    }

    /**
     * Constructor parametrizado para visualizacion de alternativas al candidato.
     *
     * @param orden numero de orden de la alternativa
     * @param descripcion texto visible de la alternativa
     */
    public ItemRespuestaDTO(int orden, String descripcion) {
        this.orden = orden;
        this.descripcion = descripcion;
    }

    /**
     * Obtiene el identificador de la pregunta asociada (utilizado al responder el cuestionario).
     *
     * @return identificador de la pregunta
     */
    public int getIdPregunta() {
        return idPregunta;
    }

    /**
     * Establece el identificador de la pregunta asociada.
     *
     * @param idPregunta identificador de la pregunta
     */
    public void setIdPregunta(int idPregunta) {
        this.idPregunta = idPregunta;
    }

    /**
     * Obtiene el numero de orden del item de respuesta.
     *
     * @return numero de orden
     */
    public int getOrden() {
        return orden;
    }

    /**
     * Establece el numero de orden del item de respuesta.
     *
     * @param orden numero de orden
     */
    public void setOrden(int orden) {
        this.orden = orden;
    }

    /**
     * Obtiene la descripcion textual de la alternativa.
     *
     * @return descripcion del item
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Establece la descripcion textual de la alternativa.
     *
     * @param descripcion descripcion del item
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    /**
     * Obtiene la ponderacion asignada al item para la pregunta en edicion.
     *
     * @return ponderacion numerica
     */
    public double getPonderacion() {
        return ponderacion;
    }

    /**
     * Establece la ponderacion asignada al item.
     *
     * @param ponderacion ponderacion numerica
     */
    public void setPonderacion(double ponderacion) {
        this.ponderacion = ponderacion;
    }
}